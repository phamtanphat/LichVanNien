package app.lichvannien.core.fengshui

import app.lichvannien.core.lunar.IsoDate
import app.lichvannien.data.staticdata.ResourceByteReader
import app.lichvannien.data.staticdata.StaticContentRepository
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.json.Json

interface ChonNgayDataSource {
    suspend fun getTasks(): List<ViecChonNgay>
    suspend fun scanAuspiciousDays(
        taskId: String,
        startDate: IsoDate,
        dayCount: Int,
        ownerBirthYear: Int? = null,
        hideHardTaboos: Boolean = false,
    ): List<ScoredDayCandidate>
}

class NgayHopTuoiUseCase(
    private val reader: ResourceByteReader,
    private val staticContent: StaticContentRepository,
    private val json: Json = StaticContentRepository.DefaultJson,
) : ChonNgayDataSource {

    private val mutex = Mutex()
    private var cachedCatalog: ChonNgayCatalog? = null

    override suspend fun getTasks(): List<ViecChonNgay> = loadCatalog().viec

    override suspend fun scanAuspiciousDays(
        taskId: String,
        startDate: IsoDate,
        dayCount: Int,
        ownerBirthYear: Int?,
        hideHardTaboos: Boolean,
    ): List<ScoredDayCandidate> {
        val tasks = getTasks()
        val task = tasks.firstOrNull { it.id == taskId } ?: tasks.firstOrNull() ?: return emptyList()
        val goodStars = staticContent.getGoodStarsByLunarMonth()
        val badStars = staticContent.getBadStarsByLunarMonth()
        return ChonNgayEngine.scanWindow(
            task = task,
            startDate = startDate,
            dayCount = dayCount,
            goodStarsByMonth = goodStars,
            badStarsByMonth = badStars,
            ownerBirthYear = ownerBirthYear,
            hideHardTaboos = hideHardTaboos,
        )
    }

    private suspend fun loadCatalog(): ChonNgayCatalog = mutex.withLock {
        cachedCatalog ?: run {
            val raw = reader.readBytes("chon_ngay.json").decodeToString()
            json.decodeFromString<ChonNgayCatalog>(raw).also { cachedCatalog = it }
        }
    }
}
