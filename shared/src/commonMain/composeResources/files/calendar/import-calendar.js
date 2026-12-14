ICAL.TimezoneService.register('Etc/UTC', ICAL.Timezone.utcTimezone);
var calendarDeviceZone = null;

function calendarTimezones(content, floatingZone, reminderZone) {
    var root = new ICAL.Component(ICAL.parse(content));
    var defined = Object.create(null);
    root.getAllSubcomponents('vtimezone').forEach(function (zone) {
        defined[zone.getFirstPropertyValue('tzid')] = true;
    });
    var needed = Object.create(null);
    needed[root.getFirstPropertyValue('x-wr-timezone') || floatingZone] = true;
    if (reminderZone) needed[reminderZone] = true;
    function visit(component) {
        component.getAllProperties().forEach(function (property) {
            var name = property.getParameter('tzid');
            if (name) needed[name] = true;
        });
        component.getAllSubcomponents().forEach(visit);
    }
    visit(root);
    return Object.keys(needed).filter(function (name) {
        return !defined[name] && !ICAL.TimezoneService.has(name);
    });
}

function registerCalendarTimezone(content, expected) {
    var root = new ICAL.Component(ICAL.parse(content));
    var zones = root.getAllSubcomponents('vtimezone');
    if (zones.length !== 1 || zones[0].getFirstPropertyValue('tzid') !== expected) {
        throw new Error('Invalid bundled timezone');
    }
    ICAL.TimezoneService.register(expected, new ICAL.Timezone(zones[0]));
}

function registerCalendarDeviceTimezone(content, expected) {
    var root = new ICAL.Component(ICAL.parse(content));
    var zones = root.getAllSubcomponents('vtimezone');
    if (zones.length !== 1 || zones[0].getFirstPropertyValue('tzid') !== expected) {
        throw new Error('Invalid device timezone');
    }
    calendarDeviceZone = new ICAL.Timezone(zones[0]);
}

function readCalendar(content, from, to, floatingZone, maximum, reminderZone) {
    var parsed = ICAL.parse(content);
    if (parsed[0] !== 'vcalendar') throw new Error('Expected VCALENDAR');
    function validateTime(value) {
        if (value.slice(0, 4) === '0000' || ICAL.Time.fromString(value).toString() !== value) {
            throw new Error('Invalid civil date or time');
        }
    }
    function validateComponent(component) {
        component[1].forEach(function (property) {
            property.slice(3).forEach(function (value) {
                if (property[2] === 'date' || property[2] === 'date-time') validateTime(value);
                if (property[2] === 'period') value.forEach(function (part) {
                    if (part.charAt(0) !== 'P') validateTime(part);
                });
            });
        });
        component[2].forEach(validateComponent);
    }
    validateComponent(parsed);
    var root = new ICAL.Component(parsed);
    if (root.getFirstPropertyValue('version') !== '2.0') throw new Error('Unsupported calendar version');
    floatingZone = root.getFirstPropertyValue('x-wr-timezone') || floatingZone;
    var zones = root.getAllSubcomponents('vtimezone');
    zones.forEach(function (component) {
        var zone = new ICAL.Timezone(component);
        ICAL.TimezoneService.register(zone.tzid, zone);
    });
    function requireZone(name) {
        if (name && name !== 'UTC' && name !== 'Etc/UTC' && !ICAL.TimezoneService.has(name)) {
            throw new Error('Missing timezone definition: ' + name);
        }
    }
    requireZone(floatingZone);
    var floating = ICAL.TimezoneService.get(floatingZone) || ICAL.Timezone.utcTimezone;
    var reminderFrom = from;
    var reminderTo = to;
    var deviceZone = reminderZone && calendarDeviceZone;
    var components = root.getAllSubcomponents('vevent');
    function durationEnd(start, duration) {
        var end = start.clone();
        if (end.zone === ICAL.Timezone.localTimezone) end.zone = floating;
        var nominal = duration.clone();
        nominal.hours = nominal.minutes = nominal.seconds = 0;
        end.addDuration(nominal);
        var accurate = duration.hours * 3600 + duration.minutes * 60 + duration.seconds;
        if (!accurate) return end;
        var utc = new ICAL.Time();
        utc.fromUnixTime(millis(end) / 1000 + (duration.isNegative ? -accurate : accurate));
        return utc.convertToZone(end.zone);
    }
    function eventEnd(detail) {
        var component = detail.item.component;
        var duration = component.getFirstPropertyValue('duration');
        if (duration) return durationEnd(detail.startDate, duration);
        if (component.hasProperty('dtend') && !detail.startDate.isDate) {
            var seconds = (millis(detail.item.endDate) - millis(detail.item.startDate)) / 1000;
            var utc = new ICAL.Time();
            utc.fromUnixTime(millis(detail.startDate) / 1000 + seconds);
            return utc.convertToZone(detail.startDate.zone === ICAL.Timezone.localTimezone ? floating : detail.startDate.zone);
        }
        return detail.endDate;
    }
    if (components.length > maximum) throw new Error('Too many events');
    // Bản sao giống hệt (trừ dấu thời gian và số phiên bản) của cùng một VEVENT chỉ giữ một; UID trùng mà khác nội dung vẫn là lỗi.
    var volatileProperties = ['dtstamp', 'last-modified', 'created', 'sequence'];
    var fingerprints = Object.create(null);
    components = components.filter(function (component) {
        var json = component.toJSON();
        var print = JSON.stringify([json[1].filter(function (property) {
            return volatileProperties.indexOf(property[0]) < 0;
        }), json[2]]);
        if (fingerprints[print]) return false;
        fingerprints[print] = true;
        return true;
    });
    var masters = Object.create(null);
    var periodEnds = Object.create(null);
    var rangeExceptions = Object.create(null);
    var exceptions = [];
    components.forEach(function (component) {
        var uid = component.getFirstPropertyValue('uid');
        if (!uid || !component.getFirstProperty('dtstart')) throw new Error('Missing event identity or start');
        ['dtstart', 'dtend', 'recurrence-id', 'exdate', 'rdate'].forEach(function (key) {
            component.getAllProperties(key).forEach(function (property) {
                requireZone(property.getParameter('tzid'));
            });
        });
        var ends = periodEnds[uid] || (periodEnds[uid] = Object.create(null));
        component.getAllProperties('rdate').forEach(function (property) {
            if (property.type !== 'period') return;
            var periods = property.getValues();
            periods.forEach(function (period) {
                ends[period.start.toString()] = period.duration ? durationEnd(period.start, period.duration) : period.getEnd();
            });
            var replacement = ['rdate', property.toJSON()[1], 'date-time'].concat(
                periods.map(function (period) { return period.start.toString(); }));
            component.removeProperty(property);
            component.addProperty(new ICAL.Property(replacement));
        });
        if (component.hasProperty('rdate') && !component.hasProperty('rrule') &&
            !component.hasProperty('recurrence-id')) {
            var first = component.getFirstProperty('dtstart').toJSON();
            component.addProperty(new ICAL.Property(['rdate'].concat(first.slice(1))));
        }
        var event = new ICAL.Event(component);
        if (event.isRecurrenceException()) exceptions.push(event);
        else {
            if (masters[uid]) throw new Error('Duplicate event UID');
            masters[uid] = event;
        }
    });
    exceptions.forEach(function (event) {
        if (!masters[event.uid]) throw new Error('Orphan recurrence exception');
        masters[event.uid].relateException(event);
        if (event.modifiesFuture()) {
            (rangeExceptions[event.uid] || (rangeExceptions[event.uid] = [])).push(event);
        }
    });
    function millis(time) {
        var resolved = time.clone();
        if (resolved.zone === ICAL.Timezone.localTimezone) resolved.zone = floating;
        return resolved.toUnixTime() * 1000;
    }
    function alarmMillis(time) {
        if (!time.isDate || !deviceZone) return millis(time);
        var local = time.clone();
        local.zone = deviceZone;
        return local.toUnixTime() * 1000;
    }
    if (reminderZone) {
        components.forEach(function (component) {
            var event = new ICAL.Event(component);
            var start = alarmMillis(event.startDate);
            var end = alarmMillis(eventEnd({item: event, startDate: event.startDate, endDate: event.endDate}));
            component.getAllSubcomponents('valarm').forEach(function (alarm) {
                var trigger = alarm.getFirstPropertyValue('trigger');
                var property = alarm.getFirstProperty('trigger');
                if (trigger instanceof ICAL.Duration) {
                    var spans = [0];
                    if (property.getParameter('related') === 'END') {
                        spans = [end - start];
                        Object.keys(periodEnds[event.uid] || {}).forEach(function (slot) {
                            spans.push(millis(periodEnds[event.uid][slot]) - millis(ICAL.Time.fromString(slot)));
                        });
                    }
                    spans.forEach(function (span) {
                        var offset = trigger.toSeconds() * 1000 + span;
                        from = Math.min(from, reminderFrom - Math.max(0, offset) - 2 * 86400000);
                        to = Math.max(to, reminderTo - Math.min(0, offset) + 2 * 86400000);
                    });
                } else if (trigger instanceof ICAL.Time) {
                    var at = millis(trigger);
                    if (at >= reminderFrom && at < reminderTo) {
                        from = Math.min(from, millis(event.startDate) - 2 * 86400000);
                        to = Math.max(to, millis(event.startDate) + 2 * 86400000);
                    }
                }
            });
        });
    }
    var occurrences = [];
    var steps = 0;
    var seen = Object.create(null);
    function appendOccurrence(uid, slot, detail) {
        var key = uid + '\u0000' + slot.toString();
        if (seen[key]) return;
        seen[key] = true;
        detail.endDate = detail.item === masters[uid] && periodEnds[uid][slot.toString()] || eventEnd(detail);
        var start = millis(detail.startDate);
        var end = millis(detail.endDate);
        if (end < start) throw new Error('Event ends before it starts');
        if (start >= to || end <= from && (end !== start || start < from)) return;
        var component = detail.item.component;
        if (component.getFirstPropertyValue('status') === 'CANCELLED') return;
        var reminder = null;
        var selectedAlarm = null;
        var reminderTime = null;
        component.getAllSubcomponents('valarm').forEach(function (alarm) {
            var trigger = alarm.getFirstPropertyValue('trigger');
            var property = alarm.getFirstProperty('trigger');
            var target = null;
            if (trigger instanceof ICAL.Duration) {
                var alarmTime = (property.getParameter('related') === 'END' ? detail.endDate : detail.startDate).clone();
                if (alarmTime.isDate && deviceZone) alarmTime.zone = deviceZone;
                else if (alarmTime.zone === ICAL.Timezone.localTimezone) alarmTime.zone = floating;
                alarmTime.isDate = false;
                target = millis(durationEnd(alarmTime, trigger));
            } else if (trigger instanceof ICAL.Time) target = millis(trigger);
            if (target !== null) {
                var minutes = Math.ceil((start - target) / 60000);
                if (reminderTime === null || target < reminderTime) {
                    reminderTime = target;
                    reminder = minutes;
                    selectedAlarm = trigger instanceof ICAL.Duration ?
                        {triggerSeconds: trigger.toSeconds(), relatedToEnd: property.getParameter('related') === 'END',
                            duration: trigger.toString(), resolvedUtc: reminderZone ? target : null} :
                        {absoluteUtc: target};
                }
            }
        });
        if (reminderZone && (reminderTime === null || reminderTime < reminderFrom || reminderTime >= reminderTo)) return;
        occurrences.push({uid: uid, recurrenceId: slot.toString(),
            title: component.getFirstPropertyValue('summary') || '',
            location: component.getFirstPropertyValue('location') || null,
            notes: component.getFirstPropertyValue('description') || null,
            startUtc: start, endUtc: end, isAllDay: detail.startDate.isDate,
            reminderMinutes: reminder,
            alarm: selectedAlarm,
            startCivilDate: detail.startDate.isDate ? detail.startDate.toString() : null,
            endCivilDate: detail.endDate.isDate ? detail.endDate.toString() : null});
        if (occurrences.length > maximum) throw new Error('Too many occurrences');
    }
    Object.keys(masters).forEach(function (uid) {
        var master = masters[uid];
        if (master.component.getFirstPropertyValue('status') === 'CANCELLED') return;
        var horizon = to;
        (rangeExceptions[uid] || []).forEach(function (exception) {
            var original = exception.recurrenceId.clone();
            var shifted = exception.startDate.clone();
            original.zone = shifted.zone = ICAL.Timezone.utcTimezone;
            var backShift = (original.toUnixTime() - shifted.toUnixTime()) * 1000;
            horizon = Math.max(horizon, to + Math.max(0, backShift) + 2 * 86400000);
        });
        var iterator = master.iterator();
        var occurrence;
        while ((occurrence = iterator.next())) {
            if (++steps > 200000) throw new Error('Recurrence expansion limit');
            if (millis(occurrence) >= horizon) break;
            var detail = master.getOccurrenceDetails(occurrence);
            appendOccurrence(uid, occurrence, detail);
            if (!master.isRecurring()) break;
        }
    });
    exceptions.forEach(function (event) {
        var master = masters[event.uid];
        if (master.component.getFirstPropertyValue('status') !== 'CANCELLED') {
            appendOccurrence(event.uid, event.recurrenceId, master.getOccurrenceDetails(event.recurrenceId));
        }
    });
    occurrences.sort(function (a, b) { return a.startUtc - b.startUtc || a.uid.localeCompare(b.uid); });
    return {name: root.getFirstPropertyValue('x-wr-calname') || null, occurrences: occurrences};
}
