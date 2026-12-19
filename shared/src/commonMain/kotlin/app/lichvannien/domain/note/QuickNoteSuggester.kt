package app.lichvannien.domain.note

import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.core.lunar.LunarCalendar
import app.lichvannien.data.notes.MemoryTag
import app.lichvannien.ui.tools.ToolRegistry

/**
 * Generates contextual Vietnamese quick-writing prompt chips tailored to the
 * current Lunar phase and selected MemoryTag.
 */
object QuickNoteSuggester {

    fun suggest(
        tag: MemoryTag,
        date: IsoDate,
        currentText: String,
    ): List<String> {
        val lunar = LunarCalendar.solarToLunar(date)
        val candidates = mutableListOf<String>()

        when {
            lunar.month == 1 && lunar.day in 1..5 -> {
                candidates += "Không khí đầu xuân năm mới…"
                candidates += "Điều ước gửi năm mới…"
            }

            lunar.day == 1 -> candidates += "Mùng 1 đầu tháng thanh tịnh…"
            lunar.day == 15 -> candidates += "Ngày Rằm an yên bên gia đình…"
        }

        candidates += when (tag) {
            MemoryTag.KY_UC -> listOf(
                "Hôm nay điều đáng nhớ nhất là…",
                "Gặp lại người thân và câu chuyện…",
                "Khoảnh khắc nhẹ nhàng trong ngày…",
            )

            MemoryTag.GIAC_MO -> listOf(
                "Đêm qua mơ thấy…",
                "Cảm giác khi tỉnh dậy…",
                "Khung cảnh nổi bật trong giấc mơ…",
            )

            MemoryTag.BIET_ON -> listOf(
                "Hôm nay biết ơn vì…",
                "Một lời cảm ơn gửi tới…",
                "Điều nhỏ bé làm mình mỉm cười…",
            )

            MemoryTag.Y_TUONG -> listOf(
                "Ý tưởng mới nảy ra…",
                "Bước đầu tiên cần làm ngay…",
                "Dự định cho tuần tới…",
            )
        }

        val foldedCurrent = ToolRegistry.foldVietnamese(currentText)
        return candidates
            .distinct()
            .filterNot { prompt ->
                val key = ToolRegistry.foldVietnamese(prompt).take(16)
                key.isNotEmpty() && foldedCurrent.contains(key)
            }
            .take(5)
    }
}
