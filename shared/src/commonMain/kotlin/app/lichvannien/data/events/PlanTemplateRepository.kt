package app.lichvannien.data.events

import app.lichvannien.data.staticdata.ResourceByteReader
import app.lichvannien.data.staticdata.StaticContentRepository
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.Serializable

@Serializable
data class PlanTemplateEventDefaults(
    val repeat: String? = null,
    val reminders: List<Int> = emptyList(),
    val category: String? = null,
    val nudgeDays: Int? = null,
    val anniversary: Boolean = false,
)

@Serializable
data class PlanTemplateTask(
    val textVi: String,
    val textEn: String = "",
    val daysBefore: Int = 0,
    val prayer: String? = null,
)

@Serializable
data class PlanTemplateEntry(
    val slug: String,
    val nameVi: String,
    val nameEn: String = "",
    val dayPickTasks: List<String> = emptyList(),
    val event: PlanTemplateEventDefaults = PlanTemplateEventDefaults(),
    val tasks: List<PlanTemplateTask> = emptyList(),
)

interface PlanTemplateDataSource {
    suspend fun getAllTemplates(): List<PlanTemplateEntry>
}

class PlanTemplateRepository(
    private val reader: ResourceByteReader,
) : PlanTemplateDataSource {

    private val mutex = Mutex()
    private var cache: List<PlanTemplateEntry>? = null

    override suspend fun getAllTemplates(): List<PlanTemplateEntry> = mutex.withLock {
        cache ?: run {
            val raw = reader.readBytes("plan_templates.json").decodeToString()
            StaticContentRepository.DefaultJson.decodeFromString<List<PlanTemplateEntry>>(raw)
                .also { cache = it }
        }
    }
}
