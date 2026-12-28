package ru.mtuci.drivenext.presentation.cars

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Handler
import android.os.Looper
import android.util.LruCache
import android.widget.ImageView
import androidx.core.content.ContextCompat
import ru.mtuci.drivenext.R
import java.io.File
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.Executors

/**
 * Простая загрузка картинок машин по ссылке (без Glide/Coil).
 * Порядок поиска: память → assets (фото тестовых машин лежат в приложении) → файл в кэше → интернет.
 * Если ссылки нет или загрузка не удалась — показывается иконка машины.
 */
object CarImageLoader {

    private const val MAX_ATTEMPTS = 5
    private const val HTTP_TOO_MANY_REQUESTS = 429

    private val cache = LruCache<String, Bitmap>(30)

    // Один поток: если качать несколько картинок сразу, Википедия отвечает ошибкой 429
    private val executor = Executors.newSingleThreadExecutor()
    private val mainHandler = Handler(Looper.getMainLooper())

    fun load(imageView: ImageView, url: String?) {
        // tag нужен, чтобы при прокрутке картинка не попала в чужую (переиспользованную) ячейку
        imageView.tag = url
        if (url == null) {
            showPlaceholder(imageView)
            return
        }
        val cached = cache.get(url)
        if (cached != null) {
            showBitmap(imageView, cached)
            return
        }
        showPlaceholder(imageView)
        val context = imageView.context.applicationContext
        val name = "cars/${url.hashCode()}.img"
        val file = File(context.cacheDir, name)
        executor.execute {
            // Пока задача ждала очереди, картинку могла загрузить другая ячейка
            val bitmap = cache.get(url) ?: readAsset(context, name) ?: readFile(file) ?: download(url, file)
            if (bitmap != null) {
                cache.put(url, bitmap)
                mainHandler.post { if (imageView.tag == url) showBitmap(imageView, bitmap) }
            }
        }
    }

    private fun readAsset(context: Context, name: String): Bitmap? = try {
        context.assets.open(name).use { BitmapFactory.decodeStream(it) }
    } catch (e: IOException) {
        null // такой картинки в приложении нет
    }

    private fun readFile(file: File): Bitmap? =
        if (file.exists()) BitmapFactory.decodeFile(file.path) else null

    /** Скачивает картинку и сохраняет её в файл. При ответе 429 ждёт и пробует ещё раз. */
    private fun download(url: String, file: File): Bitmap? {
        for (attempt in 1..MAX_ATTEMPTS) {
            try {
                val connection = URL(url).openConnection() as HttpURLConnection
                connection.connectTimeout = 10_000
                connection.readTimeout = 10_000
                // Википедия отклоняет запросы без нормального User-Agent
                connection.setRequestProperty("User-Agent", "DriveNext/1.0 (student lab project)")
                try {
                    if (connection.responseCode == HTTP_TOO_MANY_REQUESTS) {
                        // Сервер сам говорит, сколько секунд подождать
                        val seconds = connection.getHeaderField("Retry-After")?.toLongOrNull() ?: 1L
                        Thread.sleep(seconds.coerceIn(1, 15) * 1000)
                    } else {
                        val bytes = connection.inputStream.use { it.readBytes() }
                        val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size) ?: return null
                        file.parentFile?.mkdirs()
                        file.writeBytes(bytes)
                        return bitmap
                    }
                } finally {
                    connection.disconnect()
                }
            } catch (e: Exception) {
                return null
            }
        }
        return null
    }

    private fun showBitmap(imageView: ImageView, bitmap: Bitmap) {
        imageView.clearColorFilter()
        imageView.scaleType = ImageView.ScaleType.CENTER_CROP
        imageView.setPadding(0, 0, 0, 0)
        imageView.setImageBitmap(bitmap)
    }

    private fun showPlaceholder(imageView: ImageView) {
        val padding = (16 * imageView.resources.displayMetrics.density).toInt()
        imageView.scaleType = ImageView.ScaleType.FIT_CENTER
        imageView.setPadding(padding, padding, padding, padding)
        imageView.setImageResource(R.drawable.ic_car)
        imageView.setColorFilter(ContextCompat.getColor(imageView.context, R.color.nav_inactive))
    }
}
