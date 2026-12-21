package app.lichvannien.data.culture

import app.lichvannien.data.staticdata.ResourceByteReader
import app.lichvannien.data.staticdata.StaticContentRepository
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.Serializable

@Serializable
data class VanTeEntryDto(
    val id: String,
    val title: String,
    val body: String,
    val notes: List<String> = emptyList(),
)

data class VanTeOration(
    val id: String,
    val title: String,
    val body: String,
    val stanzas: List<String>,
    val notes: List<String>,
)

interface VanTeDataSource {
    suspend fun getAllOrations(): List<VanTeOration>
}

class VanTeRepository(
    private val reader: ResourceByteReader,
) : VanTeDataSource {

    private val mutex = Mutex()
    private var cache: List<VanTeOration>? = null

    override suspend fun getAllOrations(): List<VanTeOration> = mutex.withLock {
        cache ?: run {
            val raw = reader.readBytes("van_te.json").decodeToString()
            StaticContentRepository.DefaultJson.decodeFromString<List<VanTeEntryDto>>(raw)
                .map { dto ->
                    val stanzas = splitStanzas(dto.body)
                    VanTeOration(
                        id = dto.id,
                        title = dto.title,
                        body = dto.body,
                        stanzas = stanzas,
                        notes = dto.notes,
                    )
                }
                .also { cache = it }
        }
    }

    companion object {
        fun splitStanzas(body: String): List<String> =
            body.split("\n\n")
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .ifEmpty { listOf(body.trim()).filter { it.isNotEmpty() } }
    }
}
