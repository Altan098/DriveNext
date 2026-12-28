package ru.mtuci.drivenext.common

import android.content.ContentResolver
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import java.io.IOException

/**
 * Читает фото по Uri в уменьшенном виде. Снимок с камеры может быть 12 Мп и больше,
 * пять таких картинок целиком не поместятся в память.
 * ImageDecoder сам учитывает поворот снимка из EXIF. Вызывать не из главного потока.
 */
object PhotoDecoder {

    @Throws(IOException::class)
    fun decode(resolver: ContentResolver, uri: Uri, maxSide: Int): Bitmap {
        val source = ImageDecoder.createSource(resolver, uri)
        return ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
            val side = maxOf(info.size.width, info.size.height)
            decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
            decoder.setTargetSampleSize(maxOf(1, side / maxSide))
        }
    }
}
