package app.lichvannien.core.lunar

enum class FiveElement(val labelVi: String) {
    KIM("Kim"),
    MOC("Mộc"),
    THUY("Thủy"),
    HOA("Hỏa"),
    THO("Thổ"),
}

data class NapAmEntry(
    val pairIndex: Int,
    val nameVi: String,
    val meaningVi: String,
    val element: FiveElement,
)

/**
 * 60-cycle Ngũ Hành Nạp Âm lookup (30 traditional Vietnamese pairs covering all 60 Can-Chi combinations).
 */
object NapAm {
    private val ENTRIES: List<NapAmEntry> = listOf(
        NapAmEntry(0, "Hải Trung Kim", "Vàng trong biển", FiveElement.KIM),
        NapAmEntry(1, "Lư Trung Hỏa", "Lửa trong lò", FiveElement.HOA),
        NapAmEntry(2, "Đại Lâm Mộc", "Cây rừng lớn", FiveElement.MOC),
        NapAmEntry(3, "Lộ Bàng Thổ", "Đất ven đường", FiveElement.THO),
        NapAmEntry(4, "Kiếm Phong Kim", "Vàng mũi kiếm", FiveElement.KIM),
        NapAmEntry(5, "Sơn Đầu Hỏa", "Lửa trên núi", FiveElement.HOA),
        NapAmEntry(6, "Giản Hạ Thủy", "Nước khe suối", FiveElement.THUY),
        NapAmEntry(7, "Thành Đầu Thổ", "Đất trên thành", FiveElement.THO),
        NapAmEntry(8, "Bạch Lạp Kim", "Vàng sáp ong", FiveElement.KIM),
        NapAmEntry(9, "Dương Liễu Mộc", "Gỗ cây dương", FiveElement.MOC),
        NapAmEntry(10, "Tuyền Trung Thủy", "Nước trong suối", FiveElement.THUY),
        NapAmEntry(11, "Ốc Thượng Thổ", "Đất nóc nhà", FiveElement.THO),
        NapAmEntry(12, "Tích Lịch Hỏa", "Lửa sấm sét", FiveElement.HOA),
        NapAmEntry(13, "Tùng Bách Mộc", "Gỗ tùng bách", FiveElement.MOC),
        NapAmEntry(14, "Trường Lưu Thủy", "Nước chảy dài", FiveElement.THUY),
        NapAmEntry(15, "Sa Trung Kim", "Vàng trong cát", FiveElement.KIM),
        NapAmEntry(16, "Sơn Hạ Hỏa", "Lửa dưới núi", FiveElement.HOA),
        NapAmEntry(17, "Bình Địa Mộc", "Cây đồng bằng", FiveElement.MOC),
        NapAmEntry(18, "Bích Thượng Thổ", "Đất tò vò", FiveElement.THO),
        NapAmEntry(19, "Kim Bạch Kim", "Vàng pha bạc", FiveElement.KIM),
        NapAmEntry(20, "Phú Đăng Hỏa", "Lửa đèn to", FiveElement.HOA),
        NapAmEntry(21, "Thiên Hà Thủy", "Nước trên trời", FiveElement.THUY),
        NapAmEntry(22, "Đại Trạch Thổ", "Đất nền nhà", FiveElement.THO),
        NapAmEntry(23, "Thoa Xuyến Kim", "Vàng trang sức", FiveElement.KIM),
        NapAmEntry(24, "Tang Đố Mộc", "Gỗ cây dâu", FiveElement.MOC),
        NapAmEntry(25, "Đại Khê Thủy", "Nước khe lớn", FiveElement.THUY),
        NapAmEntry(26, "Sa Trung Thổ", "Đất pha cát", FiveElement.THO),
        NapAmEntry(27, "Thiên Thượng Hỏa", "Lửa trên trời", FiveElement.HOA),
        NapAmEntry(28, "Thạch Lựu Mộc", "Gỗ cây lựu đá", FiveElement.MOC),
        NapAmEntry(29, "Đại Hải Thủy", "Nước biển lớn", FiveElement.THUY),
    )

    /**
     * Returns the 0..59 sexagenary index for a valid Can-Chi pair (same parity).
     */
    fun sexagenaryIndex(canIndex: Int, chiIndex: Int): Int {
        val c = ((canIndex % 10) + 10) % 10
        val z = ((chiIndex % 12) + 12) % 12
        val diff = ((c - z) % 10 + 10) % 10
        return (z + (diff / 2) * 12) % 60
    }

    fun forSexagenaryIndex(index: Int): NapAmEntry {
        val normalized = ((index % 60) + 60) % 60
        return ENTRIES[normalized / 2]
    }

    fun forCanChi(pair: CanChiPair): NapAmEntry =
        forSexagenaryIndex(sexagenaryIndex(pair.canIndex, pair.chiIndex))
}
