package app.lichvannien.ui.tools

enum class ToolCategory(val titleVi: String) {
    CALENDAR("Lịch & Tra cứu"),
    EVENTS_NOTES("Sự kiện & Ghi chép"),
    CULTURE("Văn hóa & Văn khấn"),
    FENG_SHUI("Phong thủy & Xem tuổi"),
    DIVINATION("Tử vi & Huyền học"),
    FAMILY_CARDS("Gia phả & Thiệp"),
}

enum class ToolAction {
    OPEN_CONVERTER,
    OPEN_HOLIDAYS,
    OPEN_HOURS,
    OPEN_WEEK,
    OPEN_YEAR,
    OPEN_ALARM_CLOCK,
    OPEN_NOTES,
    OPEN_MEMORY,
    OPEN_EVENT_IMPORT,
    OPEN_CALENDAR_SOURCES,
    OPEN_IMPORTED_EVENTS,
    OPEN_QUOTES,
    OPEN_GREETINGS,
    OPEN_KNOWLEDGE,
    OPEN_VAN_KHAN,
    OPEN_VAN_TE,
    OPEN_LOI_PHAT_DAY,
    OPEN_XEM_TUOI,
    OPEN_CHON_NGAY,
    OPEN_LAM_NHA,
    UPCOMING,
}

enum class ToolIconKey {
    SWAP,
    BOOKMARK,
    CLOCK,
    CALENDAR,
    COMPASS,
    BOOK,
    SPARKLES,
    PALETTE,
    EVENTS,
}

data class ToolEntry(
    val id: String,
    val titleVi: String,
    val shortLabelVi: String,
    val subtitleVi: String,
    val category: ToolCategory,
    val iconKey: ToolIconKey,
    val action: ToolAction,
    val keywords: String,
) {
    val isAvailable: Boolean
        get() = action != ToolAction.UPCOMING
}

object ToolRegistry {

    val allTools: List<ToolEntry> = listOf(
        ToolEntry(
            id = "convert",
            titleVi = "Đổi ngày Dương – Âm & Tính ngày",
            shortLabelVi = "Đổi ngày",
            subtitleVi = "Chuyển lịch Âm Dương, khoảng cách ngày và năm Can Chi",
            category = ToolCategory.CALENDAR,
            iconKey = ToolIconKey.SWAP,
            action = ToolAction.OPEN_CONVERTER,
            keywords = "doi ngay am duong tinh khoang cach can chi nam sinh",
        ),
        ToolEntry(
            id = "hours",
            titleVi = "Tra cứu Giờ Hoàng Đạo",
            shortLabelVi = "Giờ tốt",
            subtitleVi = "12 canh giờ Tý – Hợi và giờ Hoàng Đạo gần nhất",
            category = ToolCategory.CALENDAR,
            iconKey = ToolIconKey.CLOCK,
            action = ToolAction.OPEN_HOURS,
            keywords = "gio hoang dao gio tot hac dao 12 canh gio",
        ),
        ToolEntry(
            id = "holidays",
            titleVi = "74 Ngày lễ & Đếm ngược",
            shortLabelVi = "Ngày lễ",
            subtitleVi = "Lễ Tết Việt Nam Âm & Dương lịch kèm ghim đếm ngược",
            category = ToolCategory.CALENDAR,
            iconKey = ToolIconKey.BOOKMARK,
            action = ToolAction.OPEN_HOLIDAYS,
            keywords = "ngay le tet dem nguoc trung thu vu lan quoc khanh",
        ),
        ToolEntry(
            id = "week",
            titleVi = "Lịch Tuần Âm – Dương",
            shortLabelVi = "Lịch tuần",
            subtitleVi = "Xem 7 ngày song song Dương lịch, Âm lịch và Hoàng Đạo",
            category = ToolCategory.CALENDAR,
            iconKey = ToolIconKey.CALENDAR,
            action = ToolAction.OPEN_WEEK,
            keywords = "lich tuan 7 ngay thu hai chu nhat",
        ),
        ToolEntry(
            id = "year",
            titleVi = "Tổng quan 12 Tháng (Lịch Năm)",
            shortLabelVi = "Lịch năm",
            subtitleVi = "Lưới 12 tháng, ngày Tết Nguyên Đán và tháng nhuận",
            category = ToolCategory.CALENDAR,
            iconKey = ToolIconKey.CALENDAR,
            action = ToolAction.OPEN_YEAR,
            keywords = "lich nam 12 thang tet nguyen dan thang nhuan",
        ),
        ToolEntry(
            id = "alarm-clock",
            titleVi = "Báo thức Âm · Dương",
            shortLabelVi = "Báo thức",
            subtitleVi = "Nhắc chuông theo thứ hoặc Mùng 1 & Rằm Âm lịch",
            category = ToolCategory.EVENTS_NOTES,
            iconKey = ToolIconKey.CLOCK,
            action = ToolAction.OPEN_ALARM_CLOCK,
            keywords = "bao thuc chuong mung 1 ram am lich",
        ),
        ToolEntry(
            id = "daily-notes",
            titleVi = "Sổ Ghi chú theo ngày",
            shortLabelVi = "Ghi chú",
            subtitleVi = "Ghi chép định dạng phong phú gắn theo từng ngày Dương – Âm",
            category = ToolCategory.EVENTS_NOTES,
            iconKey = ToolIconKey.EVENTS,
            action = ToolAction.OPEN_NOTES,
            keywords = "so ghi chu nhat ky viet ngay",
        ),
        ToolEntry(
            id = "memory",
            titleVi = "Sổ Ký ức & Ghi nhanh",
            shortLabelVi = "Ký ức",
            subtitleVi = "Lưu cảm xúc, giấc mơ, điều biết ơn và phân tích ngoại tuyến",
            category = ToolCategory.EVENTS_NOTES,
            iconKey = ToolIconKey.SPARKLES,
            action = ToolAction.OPEN_MEMORY,
            keywords = "so ky uc ghi nhanh giac mo biet on y tuong",
        ),
        ToolEntry(
            id = "ics-import",
            titleVi = "Nhập lịch iCalendar (.ics)",
            shortLabelVi = "Nhập .ics",
            subtitleVi = "Nhập sự kiện từ tệp .ics hoặc liên kết webcal với kiểm tra an toàn",
            category = ToolCategory.EVENTS_NOTES,
            iconKey = ToolIconKey.EVENTS,
            action = ToolAction.OPEN_EVENT_IMPORT,
            keywords = "nhap lich ics icalendar webcal dong bo su kien",
        ),
        ToolEntry(
            id = "calendar-sources",
            titleVi = "Nguồn lịch ngoài & 7 Lịch Lễ",
            shortLabelVi = "Nguồn lịch",
            subtitleVi = "Đăng ký lịch HTTPS/webcal, 7 lịch ngày lễ khu vực và lịch thiết bị",
            category = ToolCategory.EVENTS_NOTES,
            iconKey = ToolIconKey.CALENDAR,
            action = ToolAction.OPEN_CALENDAR_SOURCES,
            keywords = "nguon lich ngoai icloud dong bo calendar contract eventkit",
        ),
        ToolEntry(
            id = "imported-events",
            titleVi = "Sự kiện Lịch ngoài đã nhập",
            shortLabelVi = "Lịch đã nhập",
            subtitleVi = "Duyệt sự kiện từ nguồn .ics và sao chép vào Sự kiện cá nhân",
            category = ToolCategory.EVENTS_NOTES,
            iconKey = ToolIconKey.EVENTS,
            action = ToolAction.OPEN_IMPORTED_EVENTS,
            keywords = "su kien lich ngoai da nhap sao chep ics",
        ),
        ToolEntry(
            id = "van-khan",
            titleVi = "Văn khấn cổ truyền",
            shortLabelVi = "Văn khấn",
            subtitleVi = "Bài khấn Mùng 1, Rằm, Giao thừa, Gia tiên & Tân gia",
            category = ToolCategory.CULTURE,
            iconKey = ToolIconKey.BOOK,
            action = ToolAction.OPEN_VAN_KHAN,
            keywords = "van khan co truyen cung gio ram mung 1 giao thua",
        ),
        ToolEntry(
            id = "van-te",
            titleVi = "Văn tế cổ truyền & Đọc giọng Việt",
            shortLabelVi = "Văn tế",
            subtitleVi = "Bài văn tế ngày giỗ, tiết lệ kèm chú thích và đọc thành tiếng",
            category = ToolCategory.CULTURE,
            iconKey = ToolIconKey.BOOK,
            action = ToolAction.OPEN_VAN_TE,
            keywords = "van te co truyen doc giong viet tts ngay gio tiet le",
        ),
        ToolEntry(
            id = "loi-phat-day",
            titleVi = "Lời Phật Dạy · Kinh Pháp Cú",
            shortLabelVi = "Pháp Cú",
            subtitleVi = "Kệ chiêm nghiệm hằng ngày, lịch Ngày Trai và đọc thành tiếng",
            category = ToolCategory.CULTURE,
            iconKey = ToolIconKey.BOOK,
            action = ToolAction.OPEN_LOI_PHAT_DAY,
            keywords = "loi phat day kinh phap cu dhammapada ngay trai an chay",
        ),
        ToolEntry(
            id = "quotes-knowledge",
            titleVi = "Danh ngôn & Ca dao Việt",
            shortLabelVi = "Danh ngôn",
            subtitleVi = "Kho ca dao, tục ngữ, châm ngôn Việt và bản Thư Pháp Giấy Dó",
            category = ToolCategory.CULTURE,
            iconKey = ToolIconKey.BOOK,
            action = ToolAction.OPEN_QUOTES,
            keywords = "danh ngon ca dao tuc ngu thu phap van hoa",
        ),
        ToolEntry(
            id = "loi-chuc",
            titleVi = "Kho Lời chúc & Câu đối Tết",
            shortLabelVi = "Lời chúc",
            subtitleVi = "Lời chúc Tết, mừng thọ, khai trương, tân gia, Vu Lan và câu đối",
            category = ToolCategory.CULTURE,
            iconKey = ToolIconKey.BOOK,
            action = ToolAction.OPEN_GREETINGS,
            keywords = "loi chuc tet mung tho khai truong tan gia cuoi hoi cau doi",
        ),
        ToolEntry(
            id = "kien-thuc",
            titleVi = "Kiến thức Lịch pháp & Phong tục",
            shortLabelVi = "Kiến thức",
            subtitleVi = "Giải thích 24 Tiết khí, điểm Sóc, Trung khí, Can Chi và phong tục Việt",
            category = ToolCategory.CULTURE,
            iconKey = ToolIconKey.BOOK,
            action = ToolAction.OPEN_KNOWLEDGE,
            keywords = "kien thuc lich phap thien van 24 tiet khi soc vong trung khi can chi phong tuc",
        ),
        ToolEntry(
            id = "auspicious-date",
            titleVi = "Chọn ngày lành theo việc",
            shortLabelVi = "Chọn ngày",
            subtitleVi = "Tìm ngày tốt cưới hỏi, khai trương, động thổ, xuất hành",
            category = ToolCategory.FENG_SHUI,
            iconKey = ToolIconKey.COMPASS,
            action = ToolAction.OPEN_CHON_NGAY,
            keywords = "chon ngay tot khai truong cuoi hoi dong tho xuat hanh",
        ),
        ToolEntry(
            id = "xem-tuoi",
            titleVi = "Xem tuổi hợp (Đôi & Nhóm)",
            shortLabelVi = "Xem tuổi",
            subtitleVi = "Đối chiếu Ngũ hành Nạp Âm, Cung Phi, Địa Chi và ma trận nhóm 3–6 người",
            category = ToolCategory.FENG_SHUI,
            iconKey = ToolIconKey.COMPASS,
            action = ToolAction.OPEN_XEM_TUOI,
            keywords = "xem tuoi hop vo chong lam an nhom cung phi nap am",
        ),
        ToolEntry(
            id = "lam-nha",
            titleVi = "Xem tuổi làm nhà",
            shortLabelVi = "Làm nhà",
            subtitleVi = "Đối chiếu Tam Tai, Kim Lâu, Hoang Ốc và gợi ý mượn tuổi",
            category = ToolCategory.FENG_SHUI,
            iconKey = ToolIconKey.COMPASS,
            action = ToolAction.OPEN_LAM_NHA,
            keywords = "xem tuoi lam nha kim lau hoang oc tam tai muon tuoi",
        ),
        ToolEntry(
            id = "lo-ban-compass",
            titleVi = "Thước Lỗ Ban & La bàn Bát Trạch",
            shortLabelVi = "Lỗ Ban",
            subtitleVi = "Thước 52.2 / 42.9 / 38.8 cm và la bàn phong thủy",
            category = ToolCategory.FENG_SHUI,
            iconKey = ToolIconKey.COMPASS,
            action = ToolAction.UPCOMING,
            keywords = "thuoc lo ban la ban bat trach phong thuy huong nha",
        ),
        ToolEntry(
            id = "tu-vi-cuu-dieu",
            titleVi = "Lá số Tử Vi & Sao Cửu Diệu",
            shortLabelVi = "Tử Vi",
            subtitleVi = "An sao 12 cung Tử Vi và hạn sao chiếu mệnh hằng năm",
            category = ToolCategory.DIVINATION,
            iconKey = ToolIconKey.SPARKLES,
            action = ToolAction.UPCOMING,
            keywords = "la so tu vi 12 cung cuu dieu sao han tu vi",
        ),
        ToolEntry(
            id = "tarot-iching",
            titleVi = "Tarot, Kinh Dịch & Thần số học",
            shortLabelVi = "Kinh Dịch",
            subtitleVi = "Gieo quẻ 64 quẻ Dịch, trải bài 78 lá Tarot và giải mộng",
            category = ToolCategory.DIVINATION,
            iconKey = ToolIconKey.SPARKLES,
            action = ToolAction.UPCOMING,
            keywords = "tarot kinh dich 64 que than so hoc giai mong",
        ),
        ToolEntry(
            id = "family-tree",
            titleVi = "Cây Gia phả 3 miền",
            shortLabelVi = "Gia phả",
            subtitleVi = "Sơ đồ dòng họ và tra cứu xưng hô Bắc – Trung – Nam",
            category = ToolCategory.FAMILY_CARDS,
            iconKey = ToolIconKey.EVENTS,
            action = ToolAction.UPCOMING,
            keywords = "cay gia pha dong ho xung ho 3 mien",
        ),
        ToolEntry(
            id = "card-studio",
            titleVi = "Xưởng tạo Thiệp & Đếm ngược",
            shortLabelVi = "Tạo thiệp",
            subtitleVi = "Thiết kế thiệp chúc Tết, thiệp mừng và ảnh sự kiện",
            category = ToolCategory.FAMILY_CARDS,
            iconKey = ToolIconKey.PALETTE,
            action = ToolAction.UPCOMING,
            keywords = "xuong tao thiep chuc tet anh su kien",
        ),
    )

    private val byId: Map<String, ToolEntry> = allTools.associateBy { it.id }

    fun findById(id: String): ToolEntry? = byId[id]

    fun filter(query: String): List<ToolEntry> {
        val normalizedQuery = foldVietnamese(query)
        if (normalizedQuery.isEmpty()) return allTools
        val tokens = normalizedQuery.split(' ').filter { it.isNotEmpty() }
        return allTools.filter { entry ->
            val haystack = buildString {
                append(foldVietnamese(entry.titleVi))
                append(' ')
                append(foldVietnamese(entry.shortLabelVi))
                append(' ')
                append(foldVietnamese(entry.subtitleVi))
                append(' ')
                append(foldVietnamese(entry.category.titleVi))
                append(' ')
                append(entry.keywords)
            }
            tokens.all { haystack.contains(it) }
        }
    }

    fun foldVietnamese(input: String): String {
        if (input.isBlank()) return ""
        val sb = StringBuilder(input.length)
        var lastWasSpace = true
        for (rawChar in input) {
            val lower = rawChar.lowercaseChar()
            if (lower.code in 0x0300..0x036F || lower.code in 0x1DC0..0x1DFF) {
                continue
            }
            val folded = VIETNAMESE_CHAR_MAP[lower] ?: lower
            if (folded.isLetterOrDigit()) {
                sb.append(folded)
                lastWasSpace = false
            } else if (!lastWasSpace) {
                sb.append(' ')
                lastWasSpace = true
            }
        }
        return sb.toString().trim()
    }

    private val VIETNAMESE_CHAR_MAP: Map<Char, Char> = buildMap {
        "àáạảãâầấậẩẫăằắặẳẵ".forEach { put(it, 'a') }
        "èéẹẻẽêềếệểễ".forEach { put(it, 'e') }
        "ìíịỉĩ".forEach { put(it, 'i') }
        "òóọỏõôồốộổỗơờớợởỡ".forEach { put(it, 'o') }
        "ùúụủũưừứựửữ".forEach { put(it, 'u') }
        "ỳýỵỷỹ".forEach { put(it, 'y') }
        put('đ', 'd')
    }
}
