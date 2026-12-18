package app.lichvannien.data.events

import app.lichvannien.db.LichVanNienDb
import kotlin.random.Random
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

data class ChecklistItemModel(
    val id: String,
    val eventId: String,
    val text: String,
    val sortOrder: Int,
    val doneFor: String?,
    val offsetDays: Int? = null,
    val assignee: String? = null,
    val prayerId: String? = null,
) {
    fun isDoneForOccurrence(occurrenceIso: String): Boolean = doneFor == occurrenceIso
}

data class ChecklistDraftItem(
    val text: String,
    val offsetDays: Int? = null,
    val prayerId: String? = null,
)

interface ChecklistDataSource {
    suspend fun listForEvent(eventId: String): List<ChecklistItemModel>
    suspend fun replaceForEvent(eventId: String, items: List<ChecklistDraftItem>)
    suspend fun toggleDone(itemId: String, occurrenceIso: String)
    suspend fun copyChecklist(fromEventId: String, toEventId: String)
}

class ChecklistRepository(
    private val db: LichVanNienDb,
) : ChecklistDataSource {

    override suspend fun listForEvent(eventId: String): List<ChecklistItemModel> =
        db.eventQueries.checklistItemsForEvent(eventId).executeAsList().map { row ->
            val meta = db.eventQueries.checklistMetaForItem(row.id).executeAsOneOrNull()
            ChecklistItemModel(
                id = row.id,
                eventId = row.event_id,
                text = row.text,
                sortOrder = row.sort_order.toInt(),
                doneFor = row.done_for,
                offsetDays = meta?.offset_days?.toInt(),
                assignee = meta?.assignee,
                prayerId = meta?.prayer_id,
            )
        }

    @OptIn(ExperimentalTime::class)
    override suspend fun replaceForEvent(eventId: String, items: List<ChecklistDraftItem>) {
        val now = Clock.System.now().toEpochMilliseconds()
        db.transaction {
            db.eventQueries.softDeleteChecklistForEvent(updatedAt = now, eventId = eventId)
            items.forEachIndexed { index, draft ->
                val clean = draft.text.trim()
                if (clean.isNotEmpty()) {
                    val itemId = "chk_${now}_${index}_${Random.nextInt(1000, 9999)}"
                    db.eventQueries.insertChecklistItem(
                        id = itemId,
                        event_id = eventId,
                        text = clean,
                        sort_order = index.toLong(),
                        done_for = null,
                        updated_at = now,
                        deleted = 0L,
                    )
                    if (draft.offsetDays != null || draft.prayerId != null) {
                        db.eventQueries.insertChecklistItemMeta(
                            item_id = itemId,
                            offset_days = draft.offsetDays?.toLong(),
                            assignee = null,
                            prayer_id = draft.prayerId,
                            updated_at = now,
                            deleted = 0L,
                        )
                    }
                }
            }
        }
    }

    @OptIn(ExperimentalTime::class)
    override suspend fun toggleDone(itemId: String, occurrenceIso: String) {
        val now = Clock.System.now().toEpochMilliseconds()
        val current = db.eventQueries.checklistItemById(itemId).executeAsOneOrNull()
        val nextDone = if (current?.done_for == occurrenceIso) null else occurrenceIso
        db.eventQueries.updateChecklistItemDoneFor(
            doneFor = nextDone,
            updatedAt = now,
            id = itemId,
        )
    }

    override suspend fun copyChecklist(fromEventId: String, toEventId: String) {
        val existing = listForEvent(fromEventId)
        if (existing.isEmpty()) return
        replaceForEvent(
            eventId = toEventId,
            items = existing.map {
                ChecklistDraftItem(
                    text = it.text,
                    offsetDays = it.offsetDays,
                    prayerId = it.prayerId,
                )
            },
        )
    }
}
