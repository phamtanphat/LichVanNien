package app.lichvannien.domain.ics

data class SuggestedFeed(
    val id: String,
    val regionCode: String,
    val nameVi: String,
    val subtitleVi: String,
    val url: String,
)

/**
 * 7 curated regional public holiday iCalendar feeds (HTTPS-only).
 */
object SuggestedFeeds {
    val all: List<SuggestedFeed> = listOf(
        SuggestedFeed(
            id = "icloud-vn",
            regionCode = "VN",
            nameVi = "Ngày lễ Việt Nam",
            subtitleVi = "Lịch nghỉ lễ chính thức Việt Nam (iCloud)",
            url = "https://calendars.icloud.com/holidays/vn_vi.ics",
        ),
        SuggestedFeed(
            id = "icloud-jp",
            regionCode = "JP",
            nameVi = "Ngày lễ Nhật Bản",
            subtitleVi = "Các ngày lễ quốc gia Nhật Bản",
            url = "https://calendars.icloud.com/holidays/jp_ja.ics",
        ),
        SuggestedFeed(
            id = "icloud-kr",
            regionCode = "KR",
            nameVi = "Ngày lễ Hàn Quốc",
            subtitleVi = "Các ngày lễ chính thức Hàn Quốc",
            url = "https://calendars.icloud.com/holidays/kr_ko.ics",
        ),
        SuggestedFeed(
            id = "icloud-us",
            regionCode = "US",
            nameVi = "Ngày lễ Hoa Kỳ",
            subtitleVi = "Federal & public holidays (US)",
            url = "https://calendars.icloud.com/holidays/us_en.ics",
        ),
        SuggestedFeed(
            id = "icloud-sg",
            regionCode = "SG",
            nameVi = "Ngày lễ Singapore",
            subtitleVi = "Public holidays Singapore",
            url = "https://calendars.icloud.com/holidays/sg_en.ics",
        ),
        SuggestedFeed(
            id = "icloud-tw",
            regionCode = "TW",
            nameVi = "Ngày lễ Đài Loan",
            subtitleVi = "Lịch ngày lễ Đài Loan",
            url = "https://calendars.icloud.com/holidays/tw_zh.ics",
        ),
        SuggestedFeed(
            id = "icloud-cn",
            regionCode = "CN",
            nameVi = "Ngày lễ Trung Quốc",
            subtitleVi = "Lịch ngày lễ Trung Quốc đại lục",
            url = "https://calendars.icloud.com/holidays/cn_zh.ics",
        ),
    )
}
