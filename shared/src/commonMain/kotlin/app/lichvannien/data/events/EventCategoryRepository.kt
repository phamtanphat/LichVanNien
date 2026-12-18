package app.lichvannien.data.events

import app.lichvannien.db.LichVanNienDb
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

data class EventCategoryModel(
    val id: String,
    val name: String,
    val colorArgb: Long,
    val sortOrder: Int,
    val isBuiltin: Boolean,
)

interface EventCategoryDataSource {
    suspend fun listCategories(): List<EventCategoryModel>
}

class EventCategoryRepository(
    private val db: LichVanNienDb,
) : EventCategoryDataSource {

    @OptIn(ExperimentalTime::class)
    override suspend fun listCategories(): List<EventCategoryModel> {
        var rows = db.eventQueries.allActiveCategories().executeAsList()
        if (rows.isEmpty()) {
            val now = Clock.System.now().toEpochMilliseconds()
            DEFAULT_CATEGORIES.forEach { cat ->
                db.eventQueries.insertCategory(
                    id = cat.id,
                    name = cat.name,
                    color_argb = cat.colorArgb,
                    sort_order = cat.sortOrder.toLong(),
                    is_builtin = 1L,
                    updated_at = now,
                    deleted = 0L,
                )
            }
            rows = db.eventQueries.allActiveCategories().executeAsList()
        }
        return rows.map { row ->
            EventCategoryModel(
                id = row.id,
                name = row.name,
                colorArgb = row.color_argb,
                sortOrder = row.sort_order.toInt(),
                isBuiltin = row.is_builtin != 0L,
            )
        }
    }

    companion object {
        val DEFAULT_CATEGORIES: List<EventCategoryModel> = listOf(
            EventCategoryModel("gia-dinh", "Gia đình", 0xFFC84630L, 0, true),
            EventCategoryModel("ngay-gio", "Ngày giỗ", 0xFF8C5E2AL, 1, true),
            EventCategoryModel("sinh-nhat", "Sinh nhật", 0xFF2E7D63L, 2, true),
            EventCategoryModel("viec-hy", "Việc hỷ", 0xFFD93829L, 3, true),
            EventCategoryModel("cong-viec", "Công việc", 0xFF3E5C76L, 4, true),
            EventCategoryModel("le-tet", "Lễ Tết", 0xFFB8860BL, 5, true),
        )
    }
}
