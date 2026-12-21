package app.lichvannien.core.fengshui

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.intOrNull

@Serializable
data class ChonNgayCatalog(
    @SerialName("_nguon") val source: String = "",
    val viec: List<ViecChonNgay> = emptyList(),
)

@Serializable
data class ViecChonNgay(
    val id: String,
    val han: String = "",
    val viet: String,
    val nen: List<DieuKienNgay> = emptyList(),
    val kieng: List<DieuKienNgay> = emptyList(),
) {
    val shortTitleVi: String
        get() = SHORT_TITLES[id] ?: viet

    companion object {
        private val SHORT_TITLES = mapOf(
            "gia-thu" to "Cưới hỏi",
            "khai-truong" to "Khai trương",
            "dong-tho" to "Động thổ",
            "dung-cot" to "Dựng cột",
            "nhap-trach" to "Nhập trạch",
            "xuat-hanh" to "Xuất hành",
            "ky-hop-dong" to "Ký hợp đồng",
            "cau-tai" to "Cầu tài",
            "an-sang" to "An sàng",
            "te-tu" to "Tế tự",
            "an-tang" to "An táng",
            "trong-trot" to "Trồng trọt",
        )
    }
}

@Serializable
data class DieuKienNgay(
    val k: String,
    val v: JsonElement,
    val ten: String = "",
) {
    fun asStringOrNull(): String? = (v as? JsonPrimitive)?.takeIf { it.isString }?.content

    fun asIntOrNull(): Int? = (v as? JsonPrimitive)?.intOrNull

    fun asIntList(): List<Int> = when (v) {
        is JsonArray -> v.mapNotNull { (it as? JsonPrimitive)?.intOrNull }
        is JsonPrimitive -> listOfNotNull(v.intOrNull)
        else -> emptyList()
    }
}
