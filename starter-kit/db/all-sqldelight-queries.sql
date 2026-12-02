-- ============================================================================
-- Lịch Vạn Niên — Toàn bộ SQLDelight Queries & Migrations tham khảo
-- Tổng số câu lệnh SQL duy nhất: 299
-- ============================================================================
replace called on unplaced item;

-- ----

Select AM or PM;

-- ----

Select a.m. or p.m.;

-- ----

Create eager instances ...;

-- ----

with qualifier ';

-- ----

SELECT EXISTS(SELECT 1 FROM event)
    OR EXISTS(SELECT 1 FROM event_meta)
    OR EXISTS(SELECT 1 FROM day_note)
    OR EXISTS(SELECT 1 FROM event_category WHERE is_builtin = 0 OR updated_at > 0)
    OR EXISTS(SELECT 1 FROM family_member)
    OR EXISTS(SELECT 1 FROM family_relation)
    OR EXISTS(SELECT 1 FROM family_tree)
    OR EXISTS(SELECT 1 FROM family_self)
    OR EXISTS(SELECT 1 FROM family_member_field)
    OR EXISTS(SELECT 1 FROM prayer)
    OR EXISTS(SELECT 1 FROM acquaintance)
    OR EXISTS(SELECT 1 FROM todo)
    OR EXISTS(SELECT 1 FROM event_checklist_item)
    OR EXISTS(SELECT 1 FROM checklist_item_meta)
    OR EXISTS(SELECT 1 FROM plan_template)
    OR EXISTS(SELECT 1 FROM item_people);

-- ----

DELETE FROM event;

-- ----

DELETE FROM event_meta;

-- ----

DELETE FROM event_nudge;

-- ----

DELETE FROM event_month_day;

-- ----

DELETE FROM event_countdown;

-- ----

DELETE FROM event_reminder_alarm;

-- ----

DELETE FROM event_auto_reminders;

-- ----

DELETE FROM day_note;

-- ----

DELETE FROM event_category;

-- ----

DELETE FROM family_member;

-- ----

DELETE FROM family_relation;

-- ----

DELETE FROM family_tree;

-- ----

DELETE FROM family_self;

-- ----

DELETE FROM family_member_field;

-- ----

DELETE FROM prayer;

-- ----

DELETE FROM acquaintance;

-- ----

DELETE FROM todo;

-- ----

DELETE FROM event_checklist_item;

-- ----

DELETE FROM checklist_item_meta;

-- ----

DELETE FROM plan_template;

-- ----

DELETE FROM plan_template_event;

-- ----

DELETE FROM item_people;

-- ----

SELECT acquaintance.id, acquaintance.name, acquaintance.birth_date, acquaintance.birth_time, acquaintance.gender, acquaintance.sort_order, acquaintance.updated_at, acquaintance.deleted FROM acquaintance WHERE deleted = 0 ORDER BY sort_order, id;

-- ----

SELECT max(updated_at) AS latest FROM acquaintance;

-- ----

SELECT max(sort_order) AS latest FROM acquaintance WHERE deleted = 0;

-- ----

INSERT OR REPLACE INTO acquaintance (id, name, birth_date, birth_time, gender, sort_order, updated_at, deleted)
VALUES (?, ?, ?, ?, ?, ?, ?, ?);

-- ----

UPDATE acquaintance SET deleted = 1, name = '', birth_date = '', birth_time = NULL, gender = 'UNKNOWN', updated_at = ?
WHERE id = ? AND deleted = 0;

-- ----

SELECT acquaintance.id, acquaintance.name, acquaintance.birth_date, acquaintance.birth_time, acquaintance.gender, acquaintance.sort_order, acquaintance.updated_at, acquaintance.deleted FROM acquaintance WHERE id = ?;

-- ----

SELECT acquaintance.id, acquaintance.name, acquaintance.birth_date, acquaintance.birth_time, acquaintance.gender, acquaintance.sort_order, acquaintance.updated_at, acquaintance.deleted FROM acquaintance WHERE updated_at > ?;

-- ----

SELECT calendar_source.id, calendar_source.url, calendar_source.name, calendar_source.floating_zone, calendar_source.enabled, calendar_source.revision, calendar_source.raw_content, calendar_source.last_refresh, calendar_source.deleted FROM calendar_source WHERE deleted = 0 ORDER BY name, id;

-- ----

SELECT imported_occurrence.source_id, imported_occurrence.uid, imported_occurrence.recurrence_id, imported_occurrence.title, imported_occurrence.location, imported_occurrence.notes, imported_occurrence.start_utc, imported_occurrence.end_utc, imported_occurrence.is_all_day, imported_occurrence.reminder_minutes, imported_occurrence.start_civil_date, imported_occurrence.end_civil_date, imported_occurrence.alarm_json, calendar_source.url AS source_url FROM imported_occurrence
JOIN calendar_source ON calendar_source.id = source_id
WHERE calendar_source.deleted = 0 AND calendar_source.enabled = 1
ORDER BY start_utc, uid, recurrence_id;

-- ----

INSERT INTO calendar_source(id, url, name, floating_zone) VALUES (?, ?, ?, ?);

-- ----

UPDATE calendar_source SET url = ?, name = ?, floating_zone = ?,
  revision = revision + 1, raw_content = NULL, last_refresh = NULL
WHERE id = ? AND deleted = 0;

-- ----

UPDATE calendar_source SET floating_zone = ?, revision = revision + 1
WHERE id = ? AND deleted = 0 AND floating_zone != ?;

-- ----

UPDATE calendar_source SET name = ?, revision = revision + 1 WHERE id = ? AND deleted = 0;

-- ----

UPDATE calendar_source SET enabled = ?, revision = revision + 1 WHERE id = ? AND deleted = 0;

-- ----

UPDATE calendar_source SET deleted = 1, enabled = 0, revision = revision + 1,
  raw_content = NULL WHERE id = ? AND deleted = 0;

-- ----

UPDATE calendar_source SET raw_content = ?, last_refresh = ?, revision = revision + 1
WHERE id = ? AND deleted = 0;

-- ----

DELETE FROM imported_occurrence WHERE source_id = ?;

-- ----

DELETE FROM calendar_cache_window WHERE source_id = ?;

-- ----

INSERT OR IGNORE INTO calendar_cache_window(source_id, from_utc, to_utc) VALUES (?, ?, ?);

-- ----

INSERT OR REPLACE INTO imported_occurrence(source_id, uid, recurrence_id, title, location, notes,
  start_utc, end_utc, is_all_day, reminder_minutes, start_civil_date, end_civil_date, alarm_json)
VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?);

-- ----

SELECT calendar_source.id, calendar_source.url, calendar_source.name, calendar_source.floating_zone, calendar_source.enabled, calendar_source.revision, calendar_source.raw_content, calendar_source.last_refresh, calendar_source.deleted FROM calendar_source WHERE id = ?;

-- ----

SELECT count(*) FROM calendar_cache_window
WHERE source_id = ? AND from_utc <= ? AND to_utc >= ?;

-- ----

SELECT imported_occurrence.source_id, imported_occurrence.uid, imported_occurrence.recurrence_id, imported_occurrence.title, imported_occurrence.location, imported_occurrence.notes, imported_occurrence.start_utc, imported_occurrence.end_utc, imported_occurrence.is_all_day, imported_occurrence.reminder_minutes, imported_occurrence.start_civil_date, imported_occurrence.end_civil_date, imported_occurrence.alarm_json, calendar_source.url AS source_url FROM imported_occurrence
JOIN calendar_source ON calendar_source.id = source_id
WHERE calendar_source.deleted = 0 AND source_id = ?
ORDER BY start_utc, uid, recurrence_id;

-- ----

SELECT imported_occurrence.source_id, imported_occurrence.uid, imported_occurrence.recurrence_id, imported_occurrence.title, imported_occurrence.location, imported_occurrence.notes, imported_occurrence.start_utc, imported_occurrence.end_utc, imported_occurrence.is_all_day, imported_occurrence.reminder_minutes, imported_occurrence.start_civil_date, imported_occurrence.end_civil_date, imported_occurrence.alarm_json, calendar_source.url AS source_url FROM imported_occurrence
JOIN calendar_source ON calendar_source.id = source_id
WHERE calendar_source.deleted = 0 AND calendar_source.enabled = 1
  AND start_utc < ? AND (end_utc > ? OR (start_utc = end_utc AND start_utc >= ?))
ORDER BY start_utc, uid, recurrence_id;

-- ----

SELECT m.item_id, m.offset_days, m.assignee, m.prayer_id, m.updated_at, m.deleted FROM checklist_item_meta m JOIN event_checklist_item i ON i.id = m.item_id
WHERE m.deleted = 0 AND i.deleted = 0;

-- ----

SELECT max(updated_at) AS latest FROM checklist_item_meta;

-- ----

INSERT OR REPLACE INTO checklist_item_meta (item_id, offset_days, assignee, prayer_id, updated_at, deleted)
VALUES (?, ?, ?, ?, ?, ?);

-- ----

SELECT checklist_item_meta.item_id, checklist_item_meta.offset_days, checklist_item_meta.assignee, checklist_item_meta.prayer_id, checklist_item_meta.updated_at, checklist_item_meta.deleted FROM checklist_item_meta WHERE item_id = ?;

-- ----

SELECT checklist_item_meta.item_id, checklist_item_meta.offset_days, checklist_item_meta.assignee, checklist_item_meta.prayer_id, checklist_item_meta.updated_at, checklist_item_meta.deleted FROM checklist_item_meta WHERE updated_at > ?;

-- ----

SELECT event_checklist_item.id, event_checklist_item.event_id, event_checklist_item.text, event_checklist_item.sort_order, event_checklist_item.done_for, event_checklist_item.updated_at, event_checklist_item.deleted FROM event_checklist_item WHERE deleted = 0 ORDER BY event_id, sort_order, id;

-- ----

SELECT max(updated_at) AS latest FROM event_checklist_item;

-- ----

INSERT OR REPLACE INTO event_checklist_item (id, event_id, text, sort_order, done_for, updated_at, deleted)
VALUES (?, ?, ?, ?, ?, ?, ?);

-- ----

UPDATE event_checklist_item SET deleted = 1, updated_at = ? WHERE id = ? AND deleted = 0;

-- ----

SELECT event_checklist_item.id, event_checklist_item.event_id, event_checklist_item.text, event_checklist_item.sort_order, event_checklist_item.done_for, event_checklist_item.updated_at, event_checklist_item.deleted FROM event_checklist_item WHERE event_id = ? AND deleted = 0 ORDER BY sort_order, id;

-- ----

SELECT event_checklist_item.id, event_checklist_item.event_id, event_checklist_item.text, event_checklist_item.sort_order, event_checklist_item.done_for, event_checklist_item.updated_at, event_checklist_item.deleted FROM event_checklist_item WHERE id = ?;

-- ----

SELECT event_checklist_item.id, event_checklist_item.event_id, event_checklist_item.text, event_checklist_item.sort_order, event_checklist_item.done_for, event_checklist_item.updated_at, event_checklist_item.deleted FROM event_checklist_item WHERE updated_at > ?;

-- ----

SELECT max(sort_order) AS latest FROM event_checklist_item WHERE event_id = ? AND deleted = 0;

-- ----

SELECT day_note.id, day_note.date_key, day_note.content, day_note.updated_at, day_note.deleted, day_note.format FROM day_note WHERE deleted = 0 AND content != '' ORDER BY updated_at DESC, id;

-- ----

SELECT count(*) FROM day_note WHERE deleted = 0 AND content != '';

-- ----

INSERT OR REPLACE INTO day_note (id, date_key, content, updated_at, deleted, format)
VALUES (?, ?, ?, ?, ?, ?);

-- ----

SELECT day_note.id, day_note.date_key, day_note.content, day_note.updated_at, day_note.deleted, day_note.format FROM day_note WHERE id = ?;

-- ----

SELECT day_note.id, day_note.date_key, day_note.content, day_note.updated_at, day_note.deleted, day_note.format FROM day_note WHERE date_key = ? AND deleted = 0 AND content != '' ORDER BY updated_at DESC, id;

-- ----

SELECT day_note.id, day_note.date_key, day_note.content, day_note.updated_at, day_note.deleted, day_note.format FROM day_note WHERE updated_at > ?;

-- ----

SELECT event_category.id, event_category.name, event_category.color_argb, event_category.sort_order, event_category.is_builtin, event_category.updated_at, event_category.deleted FROM event_category WHERE deleted = 0 ORDER BY sort_order, name;

-- ----

SELECT count(*) FROM event_category;

-- ----

INSERT OR REPLACE INTO event_category(id, name, color_argb, sort_order, is_builtin, updated_at, deleted)
VALUES (?, ?, ?, ?, ?, ?, ?);

-- ----

UPDATE event_category SET deleted = 1, updated_at = ? WHERE id = ? AND is_builtin = 0;

-- ----

SELECT event_category.id, event_category.name, event_category.color_argb, event_category.sort_order, event_category.is_builtin, event_category.updated_at, event_category.deleted FROM event_category WHERE id = ?;

-- ----

SELECT event_category.id, event_category.name, event_category.color_argb, event_category.sort_order, event_category.is_builtin, event_category.updated_at, event_category.deleted FROM event_category WHERE is_builtin = 0 AND updated_at > ?;

-- ----

SELECT event_meta_full.event_id, event_meta_full.repeat_nth, event_meta_full.reminders, event_meta_full.anniversary, event_meta_full.updated_at, event_meta_full.deleted, event_meta_full.nudge_days, event_meta_full.month_day, event_meta_full.countdown, event_meta_full.auto_reminders, event_meta_full.reminder_alarm FROM event_meta_full WHERE deleted = 0;

-- ----

SELECT max(updated_at) AS latest FROM event_meta;

-- ----

INSERT OR REPLACE INTO event_nudge (event_id, days) VALUES (?, ?);

-- ----

DELETE FROM event_nudge WHERE event_id = ?;

-- ----

DELETE FROM event_nudge WHERE event_id IN;

-- ----

INSERT OR REPLACE INTO event_month_day (event_id, day) VALUES (?, ?);

-- ----

DELETE FROM event_month_day WHERE event_id = ?;

-- ----

DELETE FROM event_month_day WHERE event_id IN;

-- ----

INSERT OR REPLACE INTO event_countdown (event_id) VALUES (?);

-- ----

DELETE FROM event_countdown WHERE event_id = ?;

-- ----

DELETE FROM event_countdown WHERE event_id IN;

-- ----

INSERT OR REPLACE INTO event_auto_reminders (event_id, reminders) VALUES (?, ?);

-- ----

DELETE FROM event_auto_reminders WHERE event_id = ?;

-- ----

DELETE FROM event_auto_reminders WHERE event_id IN;

-- ----

INSERT OR REPLACE INTO event_reminder_alarm (event_id) VALUES (?);

-- ----

DELETE FROM event_reminder_alarm WHERE event_id = ?;

-- ----

DELETE FROM event_reminder_alarm WHERE event_id IN;

-- ----

INSERT OR REPLACE INTO event_meta (event_id, repeat_nth, reminders, anniversary, updated_at, deleted)
VALUES (?, ?, ?, ?, ?, ?);

-- ----

DELETE FROM event_meta WHERE event_id IN;

-- ----

SELECT event_meta_full.event_id, event_meta_full.repeat_nth, event_meta_full.reminders, event_meta_full.anniversary, event_meta_full.updated_at, event_meta_full.deleted, event_meta_full.nudge_days, event_meta_full.month_day, event_meta_full.countdown, event_meta_full.auto_reminders, event_meta_full.reminder_alarm FROM event_meta_full WHERE event_id = ?;

-- ----

SELECT event_meta_full.event_id, event_meta_full.repeat_nth, event_meta_full.reminders, event_meta_full.anniversary, event_meta_full.updated_at, event_meta_full.deleted, event_meta_full.nudge_days, event_meta_full.month_day, event_meta_full.countdown, event_meta_full.auto_reminders, event_meta_full.reminder_alarm FROM event_meta_full WHERE updated_at > ?;

-- ----

SELECT event.id, event.title, event.location, event.notes, event.is_all_day, event.start_utc, event.end_utc, event.is_lunar, event.lunar_day, event.lunar_month, event.lunar_leap, event.repeat_rule, event.reminder_min, event.category_id, event.system_event_id, event.updated_at, event.deleted, event.member_id, event.all_day_date, event.repeat_days, event.repeat_until_days, event.excluded_occurrences, event.series_id, event.original_occurrence FROM event WHERE deleted = 0 ORDER BY start_utc;

-- ----

SELECT event.id, event.title, event.location, event.notes, event.is_all_day, event.start_utc, event.end_utc, event.is_lunar, event.lunar_day, event.lunar_month, event.lunar_leap, event.repeat_rule, event.reminder_min, event.category_id, event.system_event_id, event.updated_at, event.deleted, event.member_id, event.all_day_date, event.repeat_days, event.repeat_until_days, event.excluded_occurrences, event.series_id, event.original_occurrence FROM event WHERE deleted = 0 AND is_lunar = 1;

-- ----

SELECT count(*) FROM event WHERE deleted = 0;

-- ----

INSERT OR REPLACE INTO event(
    id, title, location, notes, is_all_day, start_utc, end_utc,
    is_lunar, lunar_day, lunar_month, lunar_leap,
    repeat_rule, reminder_min, category_id, system_event_id, updated_at, deleted,
    member_id, all_day_date, repeat_days, repeat_until_days,
    excluded_occurrences, series_id, original_occurrence
) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?);

-- ----

UPDATE event SET deleted = 1, updated_at = ? WHERE id = ?;

-- ----

UPDATE event SET deleted = 1, updated_at = ? WHERE series_id;

-- ----

DELETE FROM event WHERE deleted = 1 AND updated_at < ?;

-- ----

SELECT event.id, event.title, event.location, event.notes, event.is_all_day, event.start_utc, event.end_utc, event.is_lunar, event.lunar_day, event.lunar_month, event.lunar_leap, event.repeat_rule, event.reminder_min, event.category_id, event.system_event_id, event.updated_at, event.deleted, event.member_id, event.all_day_date, event.repeat_days, event.repeat_until_days, event.excluded_occurrences, event.series_id, event.original_occurrence FROM event WHERE id = ?;

-- ----

SELECT event.id, event.title, event.location, event.notes, event.is_all_day, event.start_utc, event.end_utc, event.is_lunar, event.lunar_day, event.lunar_month, event.lunar_leap, event.repeat_rule, event.reminder_min, event.category_id, event.system_event_id, event.updated_at, event.deleted, event.member_id, event.all_day_date, event.repeat_days, event.repeat_until_days, event.excluded_occurrences, event.series_id, event.original_occurrence FROM event
WHERE deleted = 0 AND start_utc >= ? AND start_utc < ?
ORDER BY start_utc;

-- ----

SELECT event.id, event.title, event.location, event.notes, event.is_all_day, event.start_utc, event.end_utc, event.is_lunar, event.lunar_day, event.lunar_month, event.lunar_leap, event.repeat_rule, event.reminder_min, event.category_id, event.system_event_id, event.updated_at, event.deleted, event.member_id, event.all_day_date, event.repeat_days, event.repeat_until_days, event.excluded_occurrences, event.series_id, event.original_occurrence FROM event WHERE updated_at > ?;

-- ----

SELECT id FROM event WHERE deleted = 1 AND updated_at < ?;

-- ----

SELECT COUNT(*) FROM event WHERE category_id;

-- ----

SELECT event.id, event.title, event.location, event.notes, event.is_all_day, event.start_utc, event.end_utc, event.is_lunar, event.lunar_day, event.lunar_month, event.lunar_leap, event.repeat_rule, event.reminder_min, event.category_id, event.system_event_id, event.updated_at, event.deleted, event.member_id, event.all_day_date, event.repeat_days, event.repeat_until_days, event.excluded_occurrences, event.series_id, event.original_occurrence FROM event WHERE member_id;

-- ----

SELECT event.id, event.title, event.location, event.notes, event.is_all_day, event.start_utc, event.end_utc, event.is_lunar, event.lunar_day, event.lunar_month, event.lunar_leap, event.repeat_rule, event.reminder_min, event.category_id, event.system_event_id, event.updated_at, event.deleted, event.member_id, event.all_day_date, event.repeat_days, event.repeat_until_days, event.excluded_occurrences, event.series_id, event.original_occurrence FROM event WHERE series_id;

-- ----

SELECT family_member_field.id, family_member_field.member_id, family_member_field.tree_id, family_member_field.section, family_member_field.preset, family_member_field.label, family_member_field.value, family_member_field.date, family_member_field.lunar, family_member_field.sort_order, family_member_field.updated_at, family_member_field.deleted FROM family_member_field ORDER BY member_id, section, sort_order, id;

-- ----

SELECT family_self.tree_id, family_self.member_id, family_self.updated_at, family_self.deleted FROM family_self ORDER BY tree_id;

-- ----

SELECT family_tree.id, family_tree.name, family_tree.sort_order, family_tree.updated_at, family_tree.deleted FROM family_tree ORDER BY sort_order, id;

-- ----

SELECT max(sort_order) AS latest_order FROM family_tree;

-- ----

SELECT family_member.id, family_member.name, family_member.birth_date, family_member.death_date, family_member.notes, family_member.updated_at, family_member.deleted, family_member.birth_name, family_member.home_name, family_member.gender, family_member.sort_order, family_member.location, family_member.tree_id, family_member.deceased, family_member.birth_time, family_member.death_time FROM family_member ORDER BY name, id;

-- ----

SELECT family_relation.id, family_relation.from_id, family_relation.to_id, family_relation.kind, family_relation.updated_at, family_relation.deleted, family_relation.tree_id FROM family_relation ORDER BY id;

-- ----

SELECT max(stamp) AS latest_stamp FROM (
  SELECT updated_at AS stamp FROM family_member
  UNION ALL SELECT updated_at AS stamp FROM family_relation
  UNION ALL SELECT updated_at AS stamp FROM family_tree
  UNION ALL SELECT updated_at AS stamp FROM family_self
  UNION ALL SELECT updated_at AS stamp FROM family_member_field
);

-- ----

SELECT max(sort_order) AS latest_order FROM family_member;

-- ----

INSERT OR REPLACE INTO family_member_field (id, member_id, tree_id, section, preset, label, value, date, lunar,
  sort_order, updated_at, deleted)
VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?);

-- ----

UPDATE family_member_field SET deleted = 1, updated_at = ? WHERE deleted = 0 AND member_id = ?;

-- ----

UPDATE family_member_field SET deleted = 1, updated_at = ?
WHERE deleted = 0 AND member_id IN (SELECT id FROM family_member WHERE tree_id = ?);

-- ----

INSERT OR REPLACE INTO family_self (tree_id, member_id, updated_at, deleted) VALUES (?, ?, ?, ?);

-- ----

UPDATE family_self SET deleted = 1, updated_at = ? WHERE deleted = 0 AND member_id = ?;

-- ----

UPDATE family_self SET deleted = 1, updated_at = ? WHERE deleted = 0 AND tree_id = ?;

-- ----

INSERT OR REPLACE INTO family_tree (id, name, sort_order, updated_at, deleted)
VALUES (?, ?, ?, ?, ?);

-- ----

UPDATE family_tree SET deleted = 1, updated_at = ? WHERE id = ?;

-- ----

UPDATE family_member SET deleted = 1, updated_at = ? WHERE deleted = 0 AND tree_id = ?;

-- ----

UPDATE family_relation SET deleted = 1, updated_at = ? WHERE deleted = 0 AND tree_id = ?;

-- ----

INSERT OR REPLACE INTO family_member (id, name, birth_date, death_date, notes, updated_at,
  deleted, birth_name, home_name, gender, sort_order, location, tree_id, deceased, birth_time, death_time)
VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?);

-- ----

INSERT OR REPLACE INTO family_relation (id, from_id, to_id, kind, updated_at, deleted, tree_id)
VALUES (?, ?, ?, ?, ?, ?, ?);

-- ----

UPDATE family_member SET deleted = 1, updated_at = ? WHERE id = ?;

-- ----

UPDATE family_relation SET deleted = 1, updated_at = ? WHERE id = ?;

-- ----

UPDATE family_relation SET deleted = 1, updated_at = ?
WHERE deleted = 0 AND (from_id = ? OR to_id = ?);

-- ----

SELECT family_member_field.id, family_member_field.member_id, family_member_field.tree_id, family_member_field.section, family_member_field.preset, family_member_field.label, family_member_field.value, family_member_field.date, family_member_field.lunar, family_member_field.sort_order, family_member_field.updated_at, family_member_field.deleted FROM family_member_field WHERE id = ?;

-- ----

SELECT family_member_field.id, family_member_field.member_id, family_member_field.tree_id, family_member_field.section, family_member_field.preset, family_member_field.label, family_member_field.value, family_member_field.date, family_member_field.lunar, family_member_field.sort_order, family_member_field.updated_at, family_member_field.deleted FROM family_member_field WHERE member_id = ? AND deleted = 0 ORDER BY section, sort_order, id;

-- ----

SELECT family_member_field.id, family_member_field.member_id, family_member_field.tree_id, family_member_field.section, family_member_field.preset, family_member_field.label, family_member_field.value, family_member_field.date, family_member_field.lunar, family_member_field.sort_order, family_member_field.updated_at, family_member_field.deleted FROM family_member_field WHERE updated_at > ?;

-- ----

SELECT family_self.tree_id, family_self.member_id, family_self.updated_at, family_self.deleted FROM family_self WHERE tree_id = ?;

-- ----

SELECT family_self.tree_id, family_self.member_id, family_self.updated_at, family_self.deleted FROM family_self WHERE updated_at > ?;

-- ----

SELECT family_tree.id, family_tree.name, family_tree.sort_order, family_tree.updated_at, family_tree.deleted FROM family_tree WHERE id = ?;

-- ----

SELECT family_tree.id, family_tree.name, family_tree.sort_order, family_tree.updated_at, family_tree.deleted FROM family_tree WHERE updated_at > ?;

-- ----

SELECT family_member.id, family_member.name, family_member.birth_date, family_member.death_date, family_member.notes, family_member.updated_at, family_member.deleted, family_member.birth_name, family_member.home_name, family_member.gender, family_member.sort_order, family_member.location, family_member.tree_id, family_member.deceased, family_member.birth_time, family_member.death_time FROM family_member WHERE id = ?;

-- ----

SELECT family_relation.id, family_relation.from_id, family_relation.to_id, family_relation.kind, family_relation.updated_at, family_relation.deleted, family_relation.tree_id FROM family_relation WHERE id = ?;

-- ----

SELECT family_member.id, family_member.name, family_member.birth_date, family_member.death_date, family_member.notes, family_member.updated_at, family_member.deleted, family_member.birth_name, family_member.home_name, family_member.gender, family_member.sort_order, family_member.location, family_member.tree_id, family_member.deceased, family_member.birth_time, family_member.death_time FROM family_member WHERE updated_at > ?;

-- ----

SELECT family_relation.id, family_relation.from_id, family_relation.to_id, family_relation.kind, family_relation.updated_at, family_relation.deleted, family_relation.tree_id FROM family_relation WHERE updated_at > ?;

-- ----

SELECT item_people.owner_key, item_people.people, item_people.updated_at, item_people.deleted FROM item_people WHERE deleted = 0 ORDER BY updated_at DESC;

-- ----

INSERT OR REPLACE INTO item_people (owner_key, people, updated_at, deleted)
VALUES (?, ?, ?, ?);

-- ----

SELECT item_people.owner_key, item_people.people, item_people.updated_at, item_people.deleted FROM item_people WHERE owner_key = ?;

-- ----

SELECT item_people.owner_key, item_people.people, item_people.updated_at, item_people.deleted FROM item_people WHERE updated_at > ?;

-- ----

SELECT plan_template_event.template_id, plan_template_event.event FROM plan_template_event;

-- ----

INSERT OR REPLACE INTO plan_template_event (template_id, event) VALUES (?, ?);

-- ----

DELETE FROM plan_template_event WHERE template_id = ?;

-- ----

SELECT event FROM plan_template_event WHERE template_id = ?;

-- ----

SELECT plan_template.id, plan_template.name, plan_template.items, plan_template.hidden, plan_template.sort_order, plan_template.updated_at, plan_template.deleted FROM plan_template WHERE deleted = 0 ORDER BY sort_order, id;

-- ----

SELECT max(updated_at) AS latest FROM plan_template;

-- ----

SELECT max(sort_order) AS latest FROM plan_template WHERE deleted = 0;

-- ----

INSERT OR REPLACE INTO plan_template (id, name, items, hidden, sort_order, updated_at, deleted)
VALUES (?, ?, ?, ?, ?, ?, ?);

-- ----

SELECT plan_template.id, plan_template.name, plan_template.items, plan_template.hidden, plan_template.sort_order, plan_template.updated_at, plan_template.deleted FROM plan_template WHERE id = ?;

-- ----

SELECT plan_template.id, plan_template.name, plan_template.items, plan_template.hidden, plan_template.sort_order, plan_template.updated_at, plan_template.deleted FROM plan_template WHERE updated_at > ?;

-- ----

SELECT prayer.id, prayer.title, prayer.body, prayer.occasion, prayer.sort_order, prayer.updated_at, prayer.deleted FROM prayer WHERE deleted = 0 ORDER BY sort_order, id;

-- ----

SELECT max(updated_at) AS latest FROM prayer;

-- ----

SELECT max(sort_order) AS latest FROM prayer WHERE deleted = 0;

-- ----

INSERT OR REPLACE INTO prayer (id, title, body, occasion, sort_order, updated_at, deleted)
VALUES (?, ?, ?, ?, ?, ?, ?);

-- ----

UPDATE prayer SET deleted = 1, title = '', body = '', updated_at = ? WHERE id = ? AND deleted = 0;

-- ----

SELECT prayer.id, prayer.title, prayer.body, prayer.occasion, prayer.sort_order, prayer.updated_at, prayer.deleted FROM prayer WHERE id = ?;

-- ----

SELECT prayer.id, prayer.title, prayer.body, prayer.occasion, prayer.sort_order, prayer.updated_at, prayer.deleted FROM prayer WHERE updated_at > ?;

-- ----

SELECT sync_state.target, sync_state.last_sync_utc, sync_state.last_error, sync_state.cursor FROM sync_state;

-- ----

INSERT OR REPLACE INTO sync_state(target, last_sync_utc, last_error, cursor)
VALUES (?, ?, ?, ?);

-- ----

UPDATE sync_state SET cursor = NULL WHERE target != 'system_calendar';

-- ----

SELECT sync_state.target, sync_state.last_sync_utc, sync_state.last_error, sync_state.cursor FROM sync_state WHERE target = ?;

-- ----

SELECT count(*) FROM tarot_draw;

-- ----

SELECT MAX(julian_day) AS ngay FROM tarot_draw;

-- ----

INSERT OR REPLACE INTO tarot_draw(id, julian_day, kieu_trai, vi_tri, slug, reversed, drawn_at)
VALUES (?, ?, ?, ?, ?, ?, ?);

-- ----

DELETE FROM tarot_draw;

-- ----

DELETE FROM tarot_draw WHERE kieu_trai BETWEEN ? AND ?;

-- ----

SELECT tarot_draw.id, tarot_draw.julian_day, tarot_draw.kieu_trai, tarot_draw.vi_tri, tarot_draw.slug, tarot_draw.reversed, tarot_draw.drawn_at FROM tarot_draw ORDER BY julian_day DESC, kieu_trai, vi_tri LIMIT ?;

-- ----

SELECT tarot_draw.id, tarot_draw.julian_day, tarot_draw.kieu_trai, tarot_draw.vi_tri, tarot_draw.slug, tarot_draw.reversed, tarot_draw.drawn_at FROM tarot_draw WHERE julian_day = ? ORDER BY kieu_trai, vi_tri;

-- ----

SELECT tarot_draw.id, tarot_draw.julian_day, tarot_draw.kieu_trai, tarot_draw.vi_tri, tarot_draw.slug, tarot_draw.reversed, tarot_draw.drawn_at FROM tarot_draw WHERE kieu_trai BETWEEN ? AND ?
ORDER BY julian_day DESC, kieu_trai, vi_tri LIMIT ?;

-- ----

SELECT count(*) FROM tarot_draw WHERE kieu_trai BETWEEN ? AND ?;

-- ----

SELECT todo.id, todo.title, todo.notes, todo.is_all_day, todo.due_utc, todo.all_day_date, todo.is_lunar, todo.lunar_day, todo.lunar_month, todo.lunar_leap, todo.repeat_rule, todo.repeat_days, todo.repeat_until_days, todo.reminder_min, todo.category_id, todo.done_for, todo.updated_at, todo.deleted, todo.excluded_occurrences FROM todo WHERE deleted = 0 ORDER BY due_utc, id;

-- ----

SELECT max(updated_at) AS latest FROM todo;

-- ----

INSERT OR REPLACE INTO todo (id, title, notes, is_all_day, due_utc, all_day_date, is_lunar, lunar_day, lunar_month,
  lunar_leap, repeat_rule, repeat_days, repeat_until_days, reminder_min, category_id, done_for, updated_at, deleted,
  excluded_occurrences)
VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?);

-- ----

UPDATE todo SET deleted = 1, title = '', notes = NULL, updated_at = ? WHERE id = ? AND deleted = 0;

-- ----

UPDATE todo SET done_for = ?, updated_at = ? WHERE id = ? AND deleted = 0;

-- ----

SELECT todo.id, todo.title, todo.notes, todo.is_all_day, todo.due_utc, todo.all_day_date, todo.is_lunar, todo.lunar_day, todo.lunar_month, todo.lunar_leap, todo.repeat_rule, todo.repeat_days, todo.repeat_until_days, todo.reminder_min, todo.category_id, todo.done_for, todo.updated_at, todo.deleted, todo.excluded_occurrences FROM todo WHERE id = ?;

-- ----

SELECT todo.id, todo.title, todo.notes, todo.is_all_day, todo.due_utc, todo.all_day_date, todo.is_lunar, todo.lunar_day, todo.lunar_month, todo.lunar_leap, todo.repeat_rule, todo.repeat_days, todo.repeat_until_days, todo.reminder_min, todo.category_id, todo.done_for, todo.updated_at, todo.deleted, todo.excluded_occurrences FROM todo WHERE updated_at > ?;

-- ----

CREATE TABLE acquaintance (
  id TEXT NOT NULL PRIMARY KEY,
  name TEXT NOT NULL,
  birth_date TEXT NOT NULL,
  birth_time TEXT DEFAULT NULL,
  gender TEXT NOT NULL DEFAULT 'UNKNOWN',
  sort_order INTEGER NOT NULL DEFAULT 0,
  updated_at INTEGER NOT NULL,
  deleted INTEGER NOT NULL DEFAULT 0
);

-- ----

CREATE TABLE calendar_source (
  id TEXT NOT NULL PRIMARY KEY,
  url TEXT NOT NULL,
  name TEXT NOT NULL,
  floating_zone TEXT NOT NULL,
  enabled INTEGER NOT NULL DEFAULT 1,
  revision INTEGER NOT NULL DEFAULT 1,
  raw_content TEXT,
  last_refresh INTEGER,
  deleted INTEGER NOT NULL DEFAULT 0
);

-- ----

CREATE TABLE imported_occurrence (
  source_id TEXT NOT NULL REFERENCES calendar_source(id),
  uid TEXT NOT NULL,
  recurrence_id TEXT NOT NULL,
  title TEXT NOT NULL,
  location TEXT,
  notes TEXT,
  start_utc INTEGER NOT NULL,
  end_utc INTEGER NOT NULL,
  is_all_day INTEGER NOT NULL,
  reminder_minutes INTEGER,
  start_civil_date TEXT,
  end_civil_date TEXT,
  alarm_json TEXT,
  PRIMARY KEY(source_id, uid, recurrence_id)
);

-- ----

CREATE TABLE calendar_cache_window (
  source_id TEXT NOT NULL REFERENCES calendar_source(id),
  from_utc INTEGER NOT NULL,
  to_utc INTEGER NOT NULL,
  PRIMARY KEY(source_id, from_utc, to_utc)
);

-- ----

CREATE TABLE event_checklist_item (
  id TEXT NOT NULL PRIMARY KEY,
  event_id TEXT NOT NULL,
  text TEXT NOT NULL,
  sort_order INTEGER NOT NULL DEFAULT 0,
  done_for TEXT DEFAULT NULL,
  updated_at INTEGER NOT NULL,
  deleted INTEGER NOT NULL DEFAULT 0
);

-- ----

CREATE TABLE checklist_item_meta (
  item_id TEXT NOT NULL PRIMARY KEY,
  offset_days INTEGER DEFAULT NULL,
  assignee TEXT DEFAULT NULL,
  prayer_id TEXT DEFAULT NULL,
  updated_at INTEGER NOT NULL,
  deleted INTEGER NOT NULL DEFAULT 0
);

-- ----

CREATE TABLE day_note (
    id         TEXT    NOT NULL PRIMARY KEY,
    date_key   TEXT    NOT NULL,
    content    TEXT    NOT NULL,
    updated_at INTEGER NOT NULL,
    deleted    INTEGER NOT NULL DEFAULT 0,
    -- `fmt` v1 (chuỗi JSON) khớp `content`; NULL = ghi chú trơn, máy chưa từng có định dạng (26.sqm).
    format     TEXT DEFAULT NULL
);

-- ----

CREATE TABLE event (
    id              TEXT    NOT NULL PRIMARY KEY,  -- UUID, để đồng bộ cloud
    title           TEXT    NOT NULL,
    location        TEXT,
    notes           TEXT,
    is_all_day      INTEGER NOT NULL DEFAULT 0,
    start_utc       INTEGER NOT NULL,              -- epoch millis
    end_utc         INTEGER,
    -- Sự kiện lặp theo ÂM lịch (giỗ, rằm): giữ ngày âm gốc, mỗi năm tính lại ngày dương.
    is_lunar        INTEGER NOT NULL DEFAULT 0,
    lunar_day       INTEGER,
    lunar_month     INTEGER,
    lunar_leap      INTEGER,
    repeat_rule     TEXT    NOT NULL DEFAULT 'NONE',
    reminder_min    INTEGER,                       -- phút trước sự kiện; NULL = không nhắc
    category_id     TEXT,
    system_event_id TEXT,                          -- ID bên lịch hệ thống; NULL nếu chưa sync
    updated_at      INTEGER NOT NULL,              -- last-write-wins khi đồng bộ
    deleted         INTEGER NOT NULL DEFAULT 0,    -- xoá mềm, để đồng bộ được việc xoá
    -- Người trong gia phả mà sự kiện thuộc về; NULL = sự kiện người dùng tự tạo.
    -- Thêm ở migration 11. Xem KDoc `Event.memberId`.
    member_id       TEXT    DEFAULT NULL,
    -- Ngày bắt đầu (ISO) của mục cả ngày theo lịch lúc tạo; NULL = bản ghi cũ. Thêm ở migration 13.
    --
    --  **`DROP COLUMN` cột cuối KHÔNG chạy được**  SQLite parse lại một chuỗi kết bằng
    -- `,\n)` và đổ với *"incomplete input"*. Test cần dựng lại trạng thái trước migration
    -- thì **tạo lại bảng** (`CREATE TABLE  AS SELECT`), xem
    -- `FamilyRepositoryTest.migrationAddsFamilyTablesWithoutChangingExistingEvents`.
    all_day_date    TEXT    DEFAULT NULL,
    -- Mặt nạ thứ lặp của sự kiện hằng tuần, bit i = ngày bắt đầu + i; NULL = thứ của ngày bắt đầu. Thêm ở migration 20.
    repeat_days     INTEGER DEFAULT NULL,
    -- Ngày cuối còn lặp = ngày bắt đầu + số ngày này; NULL = không giới hạn. Thêm ở migration 21.
    repeat_until_days INTEGER DEFAULT NULL,
    -- Khoá các lần đã bỏ khỏi chuỗi, nối bằng dấu phẩy; NULL = không bỏ lần nào. Thêm ở migration 27.
    excluded_occurrences TEXT DEFAULT NULL,
    -- Chuỗi lặp mà sự kiện này thay một lần của nó, và khoá lần ấy. Thêm ở migration 27.
    series_id       TEXT    DEFAULT NULL,
    original_occurrence TEXT DEFAULT NULL
);

-- ----

CREATE TABLE event_category (
    id          TEXT    NOT NULL PRIMARY KEY,
    name        TEXT    NOT NULL,
    color_argb  INTEGER NOT NULL,
    sort_order  INTEGER NOT NULL DEFAULT 0,
    is_builtin  INTEGER NOT NULL DEFAULT 0,
    updated_at  INTEGER NOT NULL DEFAULT 0,
    deleted     INTEGER NOT NULL DEFAULT 0
);

-- ----

CREATE TABLE event_meta (
  event_id TEXT NOT NULL PRIMARY KEY,
  repeat_nth INTEGER DEFAULT NULL,
  reminders TEXT DEFAULT NULL,
  anniversary INTEGER NOT NULL DEFAULT 0,
  updated_at INTEGER NOT NULL,
  deleted INTEGER NOT NULL DEFAULT 0
);

-- ----

CREATE TABLE event_nudge (
  event_id TEXT NOT NULL PRIMARY KEY,
  days INTEGER NOT NULL
);

-- ----

CREATE TABLE event_month_day (
  event_id TEXT NOT NULL PRIMARY KEY,
  day INTEGER NOT NULL
);

-- ----

CREATE TABLE event_countdown (
  event_id TEXT NOT NULL PRIMARY KEY
);

-- ----

CREATE TABLE event_auto_reminders (
  event_id TEXT NOT NULL PRIMARY KEY,
  reminders TEXT NOT NULL
);

-- ----

CREATE TABLE event_reminder_alarm (
  event_id TEXT NOT NULL PRIMARY KEY
);

-- ----

CREATE TABLE family_member (
  id TEXT NOT NULL PRIMARY KEY,
  name TEXT NOT NULL,
  birth_date TEXT,
  death_date TEXT,
  notes TEXT NOT NULL DEFAULT '',
  updated_at INTEGER NOT NULL,
  deleted INTEGER NOT NULL DEFAULT 0
  ,birth_name TEXT NOT NULL DEFAULT ''
  ,home_name TEXT NOT NULL DEFAULT ''
  ,gender TEXT NOT NULL DEFAULT 'UNKNOWN'
  ,sort_order INTEGER NOT NULL DEFAULT 0
  ,location TEXT NOT NULL DEFAULT ''
  ,tree_id TEXT NOT NULL DEFAULT ''
  ,deceased INTEGER NOT NULL DEFAULT 0
  ,birth_time TEXT DEFAULT NULL
  ,death_time TEXT DEFAULT NULL
);

-- ----

CREATE TABLE family_relation (
  id TEXT NOT NULL PRIMARY KEY,
  from_id TEXT NOT NULL,
  to_id TEXT NOT NULL,
  kind TEXT NOT NULL,
  updated_at INTEGER NOT NULL,
  deleted INTEGER NOT NULL DEFAULT 0
  ,tree_id TEXT NOT NULL DEFAULT ''
);

-- ----

CREATE TABLE family_tree (
  id TEXT NOT NULL PRIMARY KEY,
  name TEXT NOT NULL DEFAULT '',
  sort_order INTEGER NOT NULL DEFAULT 0,
  updated_at INTEGER NOT NULL,
  deleted INTEGER NOT NULL DEFAULT 0
);

-- ----

CREATE TABLE family_self (
  tree_id TEXT NOT NULL PRIMARY KEY,
  member_id TEXT NOT NULL,
  updated_at INTEGER NOT NULL,
  deleted INTEGER NOT NULL DEFAULT 0
);

-- ----

CREATE TABLE family_member_field (
  id TEXT NOT NULL PRIMARY KEY,
  member_id TEXT NOT NULL,
  tree_id TEXT NOT NULL DEFAULT '',
  section TEXT NOT NULL,
  preset TEXT NOT NULL DEFAULT '',
  label TEXT NOT NULL DEFAULT '',
  value TEXT NOT NULL DEFAULT '',
  date TEXT DEFAULT NULL,
  lunar INTEGER NOT NULL DEFAULT 0,
  sort_order INTEGER NOT NULL DEFAULT 0,
  updated_at INTEGER NOT NULL,
  deleted INTEGER NOT NULL DEFAULT 0
);

-- ----

CREATE TABLE item_people (
  owner_key TEXT NOT NULL PRIMARY KEY,
  people TEXT NOT NULL DEFAULT '[]',
  updated_at INTEGER NOT NULL,
  deleted INTEGER NOT NULL DEFAULT 0
);

-- ----

CREATE TABLE plan_template (
  id TEXT NOT NULL PRIMARY KEY,
  name TEXT NOT NULL,
  items TEXT NOT NULL DEFAULT '[]',
  hidden INTEGER NOT NULL DEFAULT 0,
  sort_order INTEGER NOT NULL DEFAULT 0,
  updated_at INTEGER NOT NULL,
  deleted INTEGER NOT NULL DEFAULT 0
);

-- ----

CREATE TABLE plan_template_event (
  template_id TEXT NOT NULL PRIMARY KEY,
  event TEXT NOT NULL
);

-- ----

CREATE TABLE prayer (
  id TEXT NOT NULL PRIMARY KEY,
  title TEXT NOT NULL,
  body TEXT NOT NULL,
  occasion TEXT NOT NULL DEFAULT '',
  sort_order INTEGER NOT NULL DEFAULT 0,
  updated_at INTEGER NOT NULL,
  deleted INTEGER NOT NULL DEFAULT 0
);

-- ----

CREATE TABLE sync_state (
    target          TEXT    NOT NULL PRIMARY KEY,  -- 'system_calendar' | '<loại>:<uid>' | '<loại>-full:<uid>'
    last_sync_utc   INTEGER,
    last_error      TEXT,
    cursor          TEXT
);

-- ----

CREATE TABLE tarot_draw (
    -- `<ngày Julius>:<kiểu trải>:<vị trí>`  một lá là một dòng. Khoá gộp ba phần thay vì id
    -- tự tăng: rút lại đúng lá ấy trong cùng ngày là **ghi đè**, không phải thêm dòng mới.
    id         TEXT    NOT NULL PRIMARY KEY,
    julian_day INTEGER NOT NULL,
    -- 1 = tarot một lá  3 = tarot ba lá  101 / 103 = bói bài tây.
    --  **Dải `1xx` là cách phân biệt HAI BỘ BÀI trong cùng một bảng.** Chủ dự án chốt
    -- 13/09/2026 rằng lịch sử hai bên phải tách; tách bằng **truy vấn**, không bằng bảng
    -- thứ hai  dữ liệu đã ghi vẫn đọc được, và không cần migration.
    kieu_trai  INTEGER NOT NULL,
    vi_tri     INTEGER NOT NULL,          -- 0-based; trải ba lá là quá khứ/hiện tại/tương lai
    slug       TEXT    NOT NULL,          -- khớp `LaBai.slug`, ví dụ `major_03_empress`
    reversed   INTEGER NOT NULL DEFAULT 0,
    drawn_at   INTEGER NOT NULL           -- epoch millis, để sắp trong cùng một ngày
);

-- ----

CREATE TABLE todo (
  id TEXT NOT NULL PRIMARY KEY,
  title TEXT NOT NULL,
  notes TEXT DEFAULT NULL,
  is_all_day INTEGER NOT NULL DEFAULT 1,
  due_utc INTEGER NOT NULL,
  all_day_date TEXT DEFAULT NULL,
  is_lunar INTEGER NOT NULL DEFAULT 0,
  lunar_day INTEGER DEFAULT NULL,
  lunar_month INTEGER DEFAULT NULL,
  lunar_leap INTEGER NOT NULL DEFAULT 0,
  repeat_rule TEXT NOT NULL DEFAULT 'NONE',
  repeat_days INTEGER DEFAULT NULL,
  repeat_until_days INTEGER DEFAULT NULL,
  reminder_min INTEGER DEFAULT NULL,
  category_id TEXT DEFAULT NULL,
  done_for TEXT DEFAULT NULL,
  updated_at INTEGER NOT NULL,
  deleted INTEGER NOT NULL DEFAULT 0,
  excluded_occurrences TEXT DEFAULT NULL
);

-- ----

CREATE VIEW event_meta_full AS
SELECT m.*, n.days AS nudge_days, d.day AS month_day, CASE WHEN c.event_id IS NULL THEN 0 ELSE 1 END AS countdown,
  a.reminders AS auto_reminders, CASE WHEN r.event_id IS NULL THEN 0 ELSE 1 END AS reminder_alarm FROM event_meta m
LEFT JOIN event_nudge n ON n.event_id = m.event_id
LEFT JOIN event_month_day d ON d.event_id = m.event_id
LEFT JOIN event_countdown c ON c.event_id = m.event_id
LEFT JOIN event_auto_reminders a ON a.event_id = m.event_id
LEFT JOIN event_reminder_alarm r ON r.event_id = m.event_id;

-- ----

CREATE UNIQUE INDEX calendar_source_url_idx ON calendar_source(url) WHERE deleted = 0;

-- ----

CREATE INDEX imported_occurrence_start_idx ON imported_occurrence(start_utc, end_utc);

-- ----

CREATE INDEX checklist_event_idx ON event_checklist_item(event_id) WHERE deleted = 0;

-- ----

CREATE INDEX day_note_date ON day_note(date_key);

-- ----

CREATE INDEX event_start_idx ON event(start_utc) WHERE deleted = 0;

-- ----

CREATE INDEX event_lunar_idx ON event(lunar_month, lunar_day) WHERE is_lunar = 1 AND deleted = 0;

-- ----

CREATE INDEX event_sync_idx  ON event(updated_at);

-- ----

CREATE INDEX event_member_idx ON event(member_id) WHERE member_id IS NOT NULL AND deleted = 0;

-- ----

CREATE INDEX event_series_idx ON event(series_id) WHERE series_id IS NOT NULL AND deleted = 0;

-- ----

CREATE INDEX family_field_member_idx ON family_member_field(member_id) WHERE deleted = 0;

-- ----

CREATE INDEX tarot_draw_day_idx ON tarot_draw(julian_day DESC);

-- ----

CREATE TABLE day_note (
    date_key   TEXT    NOT NULL PRIMARY KEY,
    content    TEXT    NOT NULL,
    updated_at INTEGER NOT NULL,
    deleted    INTEGER NOT NULL DEFAULT 0
);

-- ----

CREATE TABLE tarot_draw (
    id         TEXT    NOT NULL PRIMARY KEY,
    julian_day INTEGER NOT NULL,
    kieu_trai  INTEGER NOT NULL,
    vi_tri     INTEGER NOT NULL,
    slug       TEXT    NOT NULL,
    reversed   INTEGER NOT NULL DEFAULT 0,
    drawn_at   INTEGER NOT NULL
);

-- ----

ALTER TABLE event_category ADD COLUMN updated_at INTEGER NOT NULL DEFAULT 0;

-- ----

ALTER TABLE event_category ADD COLUMN deleted    INTEGER NOT NULL DEFAULT 0;

-- ----

CREATE TABLE imported_occurrence (
  source_id TEXT NOT NULL REFERENCES calendar_source(id),
  uid TEXT NOT NULL,
  recurrence_id TEXT NOT NULL,
  title TEXT NOT NULL,
  location TEXT,
  notes TEXT,
  start_utc INTEGER NOT NULL,
  end_utc INTEGER NOT NULL,
  is_all_day INTEGER NOT NULL,
  reminder_minutes INTEGER,
  PRIMARY KEY(source_id, uid, recurrence_id)
);

-- ----

ALTER TABLE imported_occurrence ADD COLUMN start_civil_date TEXT;

-- ----

ALTER TABLE imported_occurrence ADD COLUMN end_civil_date TEXT;

-- ----

DELETE FROM imported_occurrence;

-- ----

DELETE FROM calendar_cache_window;

-- ----

ALTER TABLE imported_occurrence ADD COLUMN alarm_json TEXT;

-- ----

CREATE TABLE family_member (
  id TEXT NOT NULL PRIMARY KEY,
  name TEXT NOT NULL,
  birth_date TEXT,
  death_date TEXT,
  notes TEXT NOT NULL DEFAULT '',
  updated_at INTEGER NOT NULL,
  deleted INTEGER NOT NULL DEFAULT 0
);

-- ----

CREATE TABLE family_relation (
  id TEXT NOT NULL PRIMARY KEY,
  from_id TEXT NOT NULL,
  to_id TEXT NOT NULL,
  kind TEXT NOT NULL,
  updated_at INTEGER NOT NULL,
  deleted INTEGER NOT NULL DEFAULT 0
);

-- ----

ALTER TABLE family_member ADD COLUMN birth_name TEXT NOT NULL DEFAULT '';

-- ----

ALTER TABLE family_member ADD COLUMN home_name TEXT NOT NULL DEFAULT '';

-- ----

ALTER TABLE family_member ADD COLUMN gender TEXT NOT NULL DEFAULT 'UNKNOWN';

-- ----

ALTER TABLE family_member ADD COLUMN sort_order INTEGER NOT NULL DEFAULT 0;

-- ----

ALTER TABLE family_member ADD COLUMN location TEXT NOT NULL DEFAULT '';

-- ----

UPDATE family_member SET sort_order = 1 + (
  SELECT count(*) FROM family_member AS older
  WHERE older.updated_at < family_member.updated_at
     OR (older.updated_at = family_member.updated_at AND older.id < family_member.id)
);

-- ----

ALTER TABLE family_member ADD COLUMN tree_id TEXT NOT NULL DEFAULT '';

-- ----

ALTER TABLE family_relation ADD COLUMN tree_id TEXT NOT NULL DEFAULT '';

-- ----

INSERT INTO family_tree (id, name, sort_order, updated_at, deleted)
SELECT '', '', 0, coalesce((SELECT max(updated_at) FROM family_member), 0), 0
WHERE EXISTS (SELECT 1 FROM family_member WHERE deleted = 0);

-- ----

UPDATE family_tree SET sort_order = 0 WHERE id = '' AND sort_order != 0;

-- ----

ALTER TABLE event ADD COLUMN member_id TEXT DEFAULT NULL;

-- ----

ALTER TABLE family_member ADD COLUMN deceased INTEGER NOT NULL DEFAULT 0;

-- ----

ALTER TABLE event ADD COLUMN all_day_date TEXT DEFAULT NULL;

-- ----

ALTER TABLE family_member ADD COLUMN birth_time TEXT DEFAULT NULL;

-- ----

ALTER TABLE family_member ADD COLUMN death_time TEXT DEFAULT NULL;

-- ----

CREATE TABLE day_note_moi (
    id         TEXT    NOT NULL PRIMARY KEY,
    date_key   TEXT    NOT NULL,
    content    TEXT    NOT NULL,
    updated_at INTEGER NOT NULL,
    deleted    INTEGER NOT NULL DEFAULT 0
);

-- ----

INSERT INTO day_note_moi (id, date_key, content, updated_at, deleted)
SELECT date_key, date_key, content, updated_at, deleted FROM day_note;

-- ----

DROP TABLE day_note;

-- ----

ALTER TABLE day_note_moi RENAME TO day_note;

-- ----

DELETE FROM sync_state WHERE target = 'notes';

-- ----

ALTER TABLE event ADD COLUMN repeat_days INTEGER DEFAULT NULL;

-- ----

ALTER TABLE event ADD COLUMN repeat_until_days INTEGER DEFAULT NULL;

-- ----

CREATE TABLE IF NOT EXISTS acquaintance (
  id TEXT NOT NULL PRIMARY KEY,
  name TEXT NOT NULL,
  birth_date TEXT NOT NULL,
  birth_time TEXT DEFAULT NULL,
  gender TEXT NOT NULL DEFAULT 'UNKNOWN',
  sort_order INTEGER NOT NULL DEFAULT 0,
  updated_at INTEGER NOT NULL,
  deleted INTEGER NOT NULL DEFAULT 0
);

-- ----

CREATE TABLE IF NOT EXISTS todo (
  id TEXT NOT NULL PRIMARY KEY,
  title TEXT NOT NULL,
  notes TEXT DEFAULT NULL,
  is_all_day INTEGER NOT NULL DEFAULT 1,
  due_utc INTEGER NOT NULL,
  all_day_date TEXT DEFAULT NULL,
  is_lunar INTEGER NOT NULL DEFAULT 0,
  lunar_day INTEGER DEFAULT NULL,
  lunar_month INTEGER DEFAULT NULL,
  lunar_leap INTEGER NOT NULL DEFAULT 0,
  repeat_rule TEXT NOT NULL DEFAULT 'NONE',
  repeat_days INTEGER DEFAULT NULL,
  repeat_until_days INTEGER DEFAULT NULL,
  reminder_min INTEGER DEFAULT NULL,
  category_id TEXT DEFAULT NULL,
  done_for TEXT DEFAULT NULL,
  updated_at INTEGER NOT NULL,
  deleted INTEGER NOT NULL DEFAULT 0
);

-- ----

CREATE TABLE IF NOT EXISTS checklist_item_meta (
  item_id TEXT NOT NULL PRIMARY KEY,
  offset_days INTEGER DEFAULT NULL,
  assignee TEXT DEFAULT NULL,
  prayer_id TEXT DEFAULT NULL,
  updated_at INTEGER NOT NULL,
  deleted INTEGER NOT NULL DEFAULT 0
);

-- ----

CREATE TABLE IF NOT EXISTS plan_template (
  id TEXT NOT NULL PRIMARY KEY,
  name TEXT NOT NULL,
  items TEXT NOT NULL DEFAULT '[]',
  hidden INTEGER NOT NULL DEFAULT 0,
  sort_order INTEGER NOT NULL DEFAULT 0,
  updated_at INTEGER NOT NULL,
  deleted INTEGER NOT NULL DEFAULT 0
);

-- ----

CREATE TABLE IF NOT EXISTS item_people (
  owner_key TEXT NOT NULL PRIMARY KEY,
  people TEXT NOT NULL DEFAULT '[]',
  updated_at INTEGER NOT NULL,
  deleted INTEGER NOT NULL DEFAULT 0
);

-- ----

CREATE TABLE day_note_v27 (
    id         TEXT    NOT NULL PRIMARY KEY,
    date_key   TEXT    NOT NULL,
    content    TEXT    NOT NULL,
    updated_at INTEGER NOT NULL,
    deleted    INTEGER NOT NULL DEFAULT 0,
    format     TEXT DEFAULT NULL
);

-- ----

INSERT INTO day_note_v27 (id, date_key, content, updated_at, deleted)
SELECT id, date_key, content, updated_at, deleted FROM day_note;

-- ----

DROP INDEX IF EXISTS day_note_date;

-- ----

ALTER TABLE day_note_v27 RENAME TO day_note;

-- ----

CREATE TABLE event_v28 (
    id              TEXT    NOT NULL PRIMARY KEY,
    title           TEXT    NOT NULL,
    location        TEXT,
    notes           TEXT,
    is_all_day      INTEGER NOT NULL DEFAULT 0,
    start_utc       INTEGER NOT NULL,
    end_utc         INTEGER,
    is_lunar        INTEGER NOT NULL DEFAULT 0,
    lunar_day       INTEGER,
    lunar_month     INTEGER,
    lunar_leap      INTEGER,
    repeat_rule     TEXT    NOT NULL DEFAULT 'NONE',
    reminder_min    INTEGER,
    category_id     TEXT,
    system_event_id TEXT,
    updated_at      INTEGER NOT NULL,
    deleted         INTEGER NOT NULL DEFAULT 0,
    member_id       TEXT    DEFAULT NULL,
    all_day_date    TEXT    DEFAULT NULL,
    repeat_days     INTEGER DEFAULT NULL,
    repeat_until_days INTEGER DEFAULT NULL,
    excluded_occurrences TEXT DEFAULT NULL,
    series_id       TEXT    DEFAULT NULL,
    original_occurrence TEXT DEFAULT NULL
);

-- ----

INSERT INTO event_v28 (
    id, title, location, notes, is_all_day, start_utc, end_utc, is_lunar, lunar_day, lunar_month, lunar_leap,
    repeat_rule, reminder_min, category_id, system_event_id, updated_at, deleted, member_id, all_day_date,
    repeat_days, repeat_until_days
)
SELECT
    id, title, location, notes, is_all_day, start_utc, end_utc, is_lunar, lunar_day, lunar_month, lunar_leap,
    repeat_rule, reminder_min, category_id, system_event_id, updated_at, deleted, member_id, all_day_date,
    repeat_days, repeat_until_days
FROM event;

-- ----

DROP INDEX IF EXISTS event_start_idx;

-- ----

DROP INDEX IF EXISTS event_lunar_idx;

-- ----

DROP INDEX IF EXISTS event_sync_idx;

-- ----

DROP INDEX IF EXISTS event_member_idx;

-- ----

DROP TABLE event;

-- ----

ALTER TABLE event_v28 RENAME TO event;

-- ----

CREATE TABLE IF NOT EXISTS event_meta (
  event_id TEXT NOT NULL PRIMARY KEY,
  repeat_nth INTEGER DEFAULT NULL,
  reminders TEXT DEFAULT NULL,
  anniversary INTEGER NOT NULL DEFAULT 0,
  updated_at INTEGER NOT NULL,
  deleted INTEGER NOT NULL DEFAULT 0
);

-- ----

CREATE TABLE IF NOT EXISTS plan_template_event (
  template_id TEXT NOT NULL PRIMARY KEY,
  event TEXT NOT NULL
);

-- ----

CREATE TABLE IF NOT EXISTS event_nudge (
  event_id TEXT NOT NULL PRIMARY KEY,
  days INTEGER NOT NULL
);

-- ----

CREATE VIEW IF NOT EXISTS event_meta_full AS
SELECT m.*, n.days AS nudge_days FROM event_meta m LEFT JOIN event_nudge n ON n.event_id = m.event_id;

-- ----

CREATE TABLE IF NOT EXISTS event_month_day (
  event_id TEXT NOT NULL PRIMARY KEY,
  day INTEGER NOT NULL
);

-- ----

DROP VIEW IF EXISTS event_meta_full;

-- ----

CREATE VIEW event_meta_full AS
SELECT m.*, n.days AS nudge_days, d.day AS month_day FROM event_meta m
LEFT JOIN event_nudge n ON n.event_id = m.event_id
LEFT JOIN event_month_day d ON d.event_id = m.event_id;

-- ----

CREATE TABLE IF NOT EXISTS event_countdown (
  event_id TEXT NOT NULL PRIMARY KEY
);

-- ----

CREATE VIEW event_meta_full AS
SELECT m.*, n.days AS nudge_days, d.day AS month_day, CASE WHEN c.event_id IS NULL THEN 0 ELSE 1 END AS countdown FROM event_meta m
LEFT JOIN event_nudge n ON n.event_id = m.event_id
LEFT JOIN event_month_day d ON d.event_id = m.event_id
LEFT JOIN event_countdown c ON c.event_id = m.event_id;

-- ----

CREATE TABLE IF NOT EXISTS event_auto_reminders (
  event_id TEXT NOT NULL PRIMARY KEY,
  reminders TEXT NOT NULL
);

-- ----

CREATE VIEW event_meta_full AS
SELECT m.*, n.days AS nudge_days, d.day AS month_day, CASE WHEN c.event_id IS NULL THEN 0 ELSE 1 END AS countdown,
  a.reminders AS auto_reminders FROM event_meta m
LEFT JOIN event_nudge n ON n.event_id = m.event_id
LEFT JOIN event_month_day d ON d.event_id = m.event_id
LEFT JOIN event_countdown c ON c.event_id = m.event_id
LEFT JOIN event_auto_reminders a ON a.event_id = m.event_id;

-- ----

CREATE TABLE IF NOT EXISTS event_reminder_alarm (
  event_id TEXT NOT NULL PRIMARY KEY
);

-- ----

CREATE TABLE todo_v36 (
  id TEXT NOT NULL PRIMARY KEY,
  title TEXT NOT NULL,
  notes TEXT DEFAULT NULL,
  is_all_day INTEGER NOT NULL DEFAULT 1,
  due_utc INTEGER NOT NULL,
  all_day_date TEXT DEFAULT NULL,
  is_lunar INTEGER NOT NULL DEFAULT 0,
  lunar_day INTEGER DEFAULT NULL,
  lunar_month INTEGER DEFAULT NULL,
  lunar_leap INTEGER NOT NULL DEFAULT 0,
  repeat_rule TEXT NOT NULL DEFAULT 'NONE',
  repeat_days INTEGER DEFAULT NULL,
  repeat_until_days INTEGER DEFAULT NULL,
  reminder_min INTEGER DEFAULT NULL,
  category_id TEXT DEFAULT NULL,
  done_for TEXT DEFAULT NULL,
  updated_at INTEGER NOT NULL,
  deleted INTEGER NOT NULL DEFAULT 0,
  excluded_occurrences TEXT DEFAULT NULL
);

-- ----

INSERT INTO todo_v36 (
  id, title, notes, is_all_day, due_utc, all_day_date, is_lunar, lunar_day, lunar_month, lunar_leap, repeat_rule,
  repeat_days, repeat_until_days, reminder_min, category_id, done_for, updated_at, deleted
)
SELECT
  id, title, notes, is_all_day, due_utc, all_day_date, is_lunar, lunar_day, lunar_month, lunar_leap, repeat_rule,
  repeat_days, repeat_until_days, reminder_min, category_id, done_for, updated_at, deleted
FROM todo;

-- ----

DROP TABLE todo;

-- ----

ALTER TABLE todo_v36 RENAME TO todo;

-- ----

With sincerity even a simple offering suffices  no blame.;

-- ----

With the Ten of Spades, something has truly ended, with nothing left to cling to. Such an ending may hurt, but having touched bottom, there is no further down to go.

It is often the close of a long worry, an argument with no way out, a story with nothing left to say.

Ten completes a full cycle; once it has closed, the space it leaves is where a new stage can begin.;

-- ----

With deepest sympathy to your family. May your loved one rest in eternal peace.;

-- ----

INSERT OR REPLACE INTO event(id, title, location, notes, is_all_day, start_utc, end_utc, is_lunar, lunar_day, lunar_month, lunar_leap, repeat_rule, reminder_min, category_id, system_event_id, updated_at, deleted, member_id, all_day_date, repeat_days, repeat_until_days) VALUES (;

-- ----

INSERT OR REPLACE INTO todo(id, title, notes, is_all_day, due_utc, all_day_date, is_lunar, lunar_day, lunar_month, lunar_leap, repeat_rule, repeat_days, repeat_until_days, reminder_min, category_id, done_for, updated_at, deleted) VALUES (;

-- ----

SELECT count(*) FROM event WHERE id = ';
