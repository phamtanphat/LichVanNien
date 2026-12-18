package app.lichvannien.data.events

import app.lichvannien.db.LichVanNienDb
import kotlin.time.Clock
import kotlin.time.ExperimentalTime
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

data class AcquaintanceModel(
    val id: String,
    val name: String,
    val birthDate: String,
    val gender: String = "UNKNOWN",
)

class AcquaintanceRepository(
    private val db: LichVanNienDb,
) {
    fun listAll(): List<AcquaintanceModel> =
        db.familyAndPeopleQueries.allAcquaintances().executeAsList().map { row ->
            AcquaintanceModel(
                id = row.id,
                name = row.name,
                birthDate = row.birth_date,
                gender = row.gender,
            )
        }

    @OptIn(ExperimentalTime::class)
    fun upsert(model: AcquaintanceModel) {
        val now = Clock.System.now().toEpochMilliseconds()
        db.familyAndPeopleQueries.insertAcquaintance(
            id = model.id,
            name = model.name.trim(),
            birth_date = model.birthDate,
            birth_time = null,
            gender = model.gender,
            sort_order = 0L,
            updated_at = now,
            deleted = 0L,
        )
    }
}

class ItemPeopleRepository(
    private val db: LichVanNienDb,
) {
    fun getPeopleIds(ownerKey: String): List<String> {
        val raw = db.familyAndPeopleQueries.itemPeopleForOwner(ownerKey).executeAsOneOrNull()?.people
            ?: return emptyList()
        return runCatching { Json.decodeFromString<List<String>>(raw) }.getOrDefault(emptyList())
    }

    @OptIn(ExperimentalTime::class)
    fun setPeopleIds(ownerKey: String, peopleIds: List<String>) {
        val now = Clock.System.now().toEpochMilliseconds()
        val encoded = Json.encodeToString(peopleIds.distinct())
        db.familyAndPeopleQueries.upsertItemPeople(
            owner_key = ownerKey,
            people = encoded,
            updated_at = now,
            deleted = 0L,
        )
    }

    fun copyPeople(fromOwnerKey: String, toOwnerKey: String) {
        val ids = getPeopleIds(fromOwnerKey)
        if (ids.isNotEmpty()) {
            setPeopleIds(toOwnerKey, ids)
        }
    }
}
