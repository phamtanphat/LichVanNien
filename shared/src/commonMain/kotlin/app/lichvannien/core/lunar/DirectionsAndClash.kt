package app.lichvannien.core.lunar

enum class LucNhamPalace(
    val nameVi: String,
    val isAuspicious: Boolean,
    val summaryVi: String,
) {
    DAI_AN("Đại An", true, "Bình an, mọi việc thuận lợi"),
    LUU_LIEN("Lưu Liên", false, "Chậm trễ, khó thành"),
    TOC_HY("Tốc Hỷ", true, "Tin vui đến nhanh, tốt lành"),
    XICH_KHAU("Xích Khẩu", false, "Dễ tranh cãi, thị phi"),
    TIEU_CAT("Tiểu Cát", true, "Cát lành, gặp quý nhân"),
    KHONG_VONG("Không Vong", false, "Hao tổn, nên thận trọng"),
}

/**
 * 6-palace Tiểu Lục Nhâm (Khổng Minh Lục Diệu) for Day and all 12 Hours.
 */
object LucNham {
    private val PALACES = LucNhamPalace.entries

    fun forDay(lunarMonth: Int, lunarDay: Int): LucNhamPalace {
        val idx = ((lunarMonth + lunarDay - 2) % 6 + 6) % 6
        return PALACES[idx]
    }

    fun forHour(lunarMonth: Int, lunarDay: Int, hourChiIndex: Int): LucNhamPalace {
        val idx = ((lunarMonth + lunarDay + hourChiIndex - 2) % 6 + 6) % 6
        return PALACES[idx]
    }
}

data class DirectionsAndClashInfo(
    val hyThan: String,
    val taiThan: String,
    val lucHopChi: String,
    val tamHopChis: List<String>,
    val clashingAges: List<String>,
)

data class TrucAdvice(
    val suitable: List<String>,
    val taboo: List<String>,
)

/**
 * Auspicious travel directions (Hỷ Thần / Tài Thần), harmonious branches (Lục Hợp / Tam Hợp),
 * clashing Can-Chi ages (Tuổi Xung), and 12-Trực Nên/Kỵ guidance.
 */
object DirectionsAndClash {
    // Hỷ Thần by dayCan (0=Giáp .. 9=Quý)
    private val HY_THAN_BY_CAN = listOf(
        "Đông Bắc", "Tây Bắc", "Tây Nam", "Chính Nam", "Đông Nam",
        "Đông Bắc", "Tây Bắc", "Tây Nam", "Chính Nam", "Đông Nam",
    )

    // Tài Thần by dayCan (0=Giáp .. 9=Quý)
    private val TAI_THAN_BY_CAN = listOf(
        "Đông Nam", "Đông Nam", "Chính Đông", "Chính Đông", "Chính Bắc",
        "Chính Nam", "Tây Nam", "Tây Nam", "Chính Tây", "Tây Bắc",
    )

    // Lục Hợp partner Chi index for 0=Tý .. 11=Hợi
    private val LUC_HOP_BY_CHI = intArrayOf(1, 0, 11, 10, 9, 8, 7, 6, 5, 4, 3, 2)

    // Tam Hợp groups (triads)
    private val TAM_HOP_GROUPS = listOf(
        listOf(8, 0, 4), // Thân - Tý - Thìn
        listOf(5, 9, 1), // Tỵ - Dậu - Sửu
        listOf(2, 6, 10), // Dần - Ngọ - Tuất
        listOf(11, 3, 7), // Hợi - Mão - Mùi
    )

    fun evaluate(dayCanChi: CanChiPair): DirectionsAndClashInfo {
        val can = dayCanChi.canIndex
        val chi = dayCanChi.chiIndex
        val lucHop = CanChi.CHI[LUC_HOP_BY_CHI[chi]]
        val tamHop = TAM_HOP_GROUPS
            .first { chi in it }
            .filter { it != chi }
            .map { CanChi.CHI[it] }

        val oppChi = (chi + 6) % 12
        val clashAges = listOf(
            CanChiPair((can + 4) % 10, oppChi).label,
            CanChiPair((can + 8) % 10, oppChi).label,
            CanChiPair((can + 6) % 10, (chi + 2) % 12).label,
            CanChiPair((can + 6) % 10, (chi + 8) % 12).label,
        ).distinct()

        return DirectionsAndClashInfo(
            hyThan = HY_THAN_BY_CAN[can],
            taiThan = TAI_THAN_BY_CAN[can],
            lucHopChi = lucHop,
            tamHopChis = tamHop,
            clashingAges = clashAges,
        )
    }

    fun adviceForTruc(trucName: String): TrucAdvice = TRUC_ADVICE[trucName] ?: DEFAULT_ADVICE

    private val DEFAULT_ADVICE = TrucAdvice(
        suitable = listOf("Tế tự", "Cầu phúc", "Giao dịch nhẹ"),
        taboo = listOf("Động thổ lớn", "Kiện tụng"),
    )

    private val TRUC_ADVICE: Map<String, TrucAdvice> = mapOf(
        "Kiến" to TrucAdvice(
            suitable = listOf("Xuất hành", "Nhậm chức", "Gặp gỡ", "Khởi sự nhỏ"),
            taboo = listOf("Động thổ", "Đào giếng", "Chôn cất"),
        ),
        "Trừ" to TrucAdvice(
            suitable = listOf("Tế tự", "Cầu phúc", "Chữa bệnh", "Dọn dẹp nhà cửa"),
            taboo = listOf("Khai trương", "Ký kết lớn", "Đi xa"),
        ),
        "Mãn" to TrucAdvice(
            suitable = listOf("Cầu tài", "Khai trương", "Cưới hỏi", "Nhập kho"),
            taboo = listOf("Chôn cất", "Kiện tụng", "Nhậm chức"),
        ),
        "Bình" to TrucAdvice(
            suitable = listOf("Sửa chữa đường sá", "Tu tạo nhỏ", "Cầu an"),
            taboo = listOf("Khai trương lớn", "Cưới hỏi", "Đào ao"),
        ),
        "Định" to TrucAdvice(
            suitable = listOf("Cưới hỏi", "Ký hợp đồng", "Giao dịch", "Nhập học"),
            taboo = listOf("Kiện tụng", "Xuất hành xa", "Chữa bệnh"),
        ),
        "Chấp" to TrucAdvice(
            suitable = listOf("Xây dựng", "Gieo trồng", "Tế tự", "Bắt đầu dự án"),
            taboo = listOf("Chuyển nhà", "Khai trương", "Xuất tiền lớn"),
        ),
        "Phá" to TrucAdvice(
            suitable = listOf("Phá dỡ công trình cũ", "Chữa bệnh"),
            taboo = listOf("Cưới hỏi", "Khai trương", "Ký kết", "Động thổ"),
        ),
        "Nguy" to TrucAdvice(
            suitable = listOf("Tế tự", "Cầu an", "Lập giường"),
            taboo = listOf("Leo cao", "Đi thuyền", "Xuất hành xa", "Động thổ"),
        ),
        "Thành" to TrucAdvice(
            suitable = listOf("Khai trương", "Cưới hỏi", "Nhập trạch", "Ký kết", "Xuất hành"),
            taboo = listOf("Kiện tụng", "Tranh chấp"),
        ),
        "Thu" to TrucAdvice(
            suitable = listOf("Thu hoạch", "Nhập kho", "Cầu tài", "Cưới hỏi"),
            taboo = listOf("Xuất hành xa", "Chôn cất", "Mở cửa hàng mới"),
        ),
        "Khai" to TrucAdvice(
            suitable = listOf("Khai trương", "Động thổ", "Nhập trạch", "Cưới hỏi", "Xuất hành"),
            taboo = listOf("Chôn cất", "Phá dỡ"),
        ),
        "Bế" to TrucAdvice(
            suitable = listOf("Đắp đê", "Lấp hố", "Tu bổ tường rào", "Nghỉ ngơi"),
            taboo = listOf("Khai trương", "Cưới hỏi", "Xuất hành", "Chữa mắt"),
        ),
    )
}
