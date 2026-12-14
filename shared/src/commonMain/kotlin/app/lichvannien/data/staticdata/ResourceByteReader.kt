package app.lichvannien.data.staticdata

import app.lichvannien.shared.generated.resources.Res
import org.jetbrains.compose.resources.ExperimentalResourceApi

/**
 * Abstraction over reading raw bytes from `composeResources/files/<path>`.
 * Runtime uses Compose Multiplatform `Res.readBytes`; unit tests can inject a direct filesystem reader.
 */
fun interface ResourceByteReader {
    suspend fun readBytes(relativePath: String): ByteArray
}

@OptIn(ExperimentalResourceApi::class)
class ComposeResourceByteReader : ResourceByteReader {
    override suspend fun readBytes(relativePath: String): ByteArray {
        val normalized = relativePath.trimStart('/')
        return Res.readBytes("files/$normalized")
    }
}
