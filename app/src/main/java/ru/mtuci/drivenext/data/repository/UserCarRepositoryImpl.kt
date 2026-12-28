package ru.mtuci.drivenext.data.repository

import org.json.JSONArray
import org.json.JSONObject
import ru.mtuci.drivenext.data.local.ImageReader
import ru.mtuci.drivenext.data.network.HttpResponse
import ru.mtuci.drivenext.data.network.SupabaseDataApi
import ru.mtuci.drivenext.data.network.SupabaseErrors
import ru.mtuci.drivenext.domain.model.AppResult
import ru.mtuci.drivenext.domain.model.UserCar
import ru.mtuci.drivenext.domain.repository.UserCarRepository
import java.io.IOException

/**
 * Лаба 5. Данные машины — в таблице public.user_cars (скрипт supabase/lab5_user_cars.sql),
 * фото — в Storage, папка <id пользователя>/cars/<id машины>.
 */
class UserCarRepositoryImpl(
    private val api: SupabaseDataApi,
    private val imageReader: ImageReader,
    private val tokenHelper: TokenHelper
) : UserCarRepository {

    override suspend fun saveCar(car: UserCar): AppResult<Unit> = try {
        sendRow(car, photoPaths = null)
    } catch (e: IOException) {
        AppResult.Error(SupabaseErrors.NETWORK_ERROR)
    }

    override suspend fun savePhotos(car: UserCar, photoUris: List<String>): AppResult<Unit> {
        // Сначала читаем все фото, чтобы не путать ошибку чтения файла с ошибкой сети
        val images = try {
            photoUris.map { imageReader.readCompressed(it) }
        } catch (e: IOException) {
            return AppResult.Error(PHOTO_READ_ERROR)
        } catch (e: SecurityException) {
            return AppResult.Error(PHOTO_READ_ERROR)
        }

        return try {
            val paths = mutableListOf<String>()
            images.forEachIndexed { index, image ->
                var path = ""
                val response = tokenHelper.request { session ->
                    path = "${session.userId}/cars/${car.id}/photo_${index + 1}.${image.extension}"
                    api.uploadFile(BUCKET, path, image.bytes, image.mimeType, session.accessToken)
                }
                val result = response.toResult()
                if (result is AppResult.Error) return result
                paths.add(path)
            }
            sendRow(car, paths)
        } catch (e: IOException) {
            AppResult.Error(SupabaseErrors.NETWORK_ERROR)
        }
    }

    /** Отправляет строку таблицы. photoPaths = null — колонку с фото не трогаем. */
    private suspend fun sendRow(car: UserCar, photoPaths: List<String>?): AppResult<Unit> =
        tokenHelper.request { session ->
            val row = JSONObject()
                .put("id", car.id)
                .put("owner_id", session.userId)
                .put("address", car.address)
                .put("year", car.year)
                .put("brand", car.brand)
                .put("model", car.model)
                .put("transmission", car.transmission)
                .put("mileage", car.mileage)
                .put("description", car.description)
            if (photoPaths != null) row.put("photo_paths", JSONArray(photoPaths))
            api.upsert(TABLE, row, session.accessToken)
        }.toResult()

    /** null — пользователь не вошёл (нет сессии). */
    private fun HttpResponse?.toResult(): AppResult<Unit> = when {
        this == null -> AppResult.Error("Сессия истекла. Войдите в аккаунт заново.")
        isSuccessful -> AppResult.Success(Unit)
        else -> AppResult.Error(SupabaseErrors.message(this))
    }

    private companion object {
        const val TABLE = "user_cars"
        const val BUCKET = "documents"
        const val PHOTO_READ_ERROR = "Не удалось прочитать фотографию. Удалите её и выберите ещё раз."
    }
}
