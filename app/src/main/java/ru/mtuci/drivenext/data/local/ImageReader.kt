package ru.mtuci.drivenext.data.local

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import ru.mtuci.drivenext.common.PhotoDecoder
import java.io.ByteArrayOutputStream
import java.io.IOException

/** Читает выбранную фотографию по Uri через ContentResolver. */
class ImageReader(context: Context) {

    private val resolver = context.applicationContext.contentResolver

    data class Image(val bytes: ByteArray, val mimeType: String, val extension: String)

    @Throws(IOException::class)
    fun read(uriString: String): Image {
        val uri = Uri.parse(uriString)
        val mime = resolver.getType(uri) ?: "image/jpeg"
        val bytes = resolver.openInputStream(uri)?.use { it.readBytes() }
            ?: throw IOException("Не удалось открыть файл $uriString")
        val extension = when (mime) {
            "image/png" -> "png"
            "image/webp" -> "webp"
            "image/heic", "image/heif" -> "heic"
            else -> "jpg"
        }
        return Image(bytes, mime, extension)
    }

    /** Лаба 5: уменьшает и сжимает фото в JPEG, чтобы пять снимков быстро загрузились на сервер. */
    @Throws(IOException::class)
    suspend fun readCompressed(uriString: String): Image = withContext(Dispatchers.IO) {
        val bitmap = PhotoDecoder.decode(resolver, Uri.parse(uriString), MAX_SIDE)
        val output = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, output)
        Image(output.toByteArray(), "image/jpeg", "jpg")
    }

    private companion object {
        const val MAX_SIDE = 1600
        const val JPEG_QUALITY = 85
    }
}
