package ru.mtuci.drivenext.presentation.common

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File

/**
 * Создаёт пустой файл в кэше приложения и возвращает его content:// Uri через FileProvider.
 * Камера (другое приложение) запишет снимок именно туда.
 */
object CameraUriFactory {
    fun create(context: Context): Uri {
        val dir = File(context.cacheDir, "camera").apply { mkdirs() }
        val file = File.createTempFile("photo_", ".jpg", dir)
        return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    }
}
