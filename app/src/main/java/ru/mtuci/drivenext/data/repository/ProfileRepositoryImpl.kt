package ru.mtuci.drivenext.data.repository

import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import ru.mtuci.drivenext.data.local.ImageReader
import ru.mtuci.drivenext.data.network.SupabaseDataApi
import ru.mtuci.drivenext.data.network.SupabaseErrors
import ru.mtuci.drivenext.domain.model.AppResult
import ru.mtuci.drivenext.domain.model.AuthSession
import ru.mtuci.drivenext.domain.model.Gender
import ru.mtuci.drivenext.domain.model.RegistrationForm
import ru.mtuci.drivenext.domain.model.UserProfile
import ru.mtuci.drivenext.domain.repository.ProfileRepository
import java.io.IOException

/**
 * Фото кладутся в Storage (bucket «documents», папка = id пользователя),
 * анкета — в таблицу public.users. Скрипт создания: supabase/setup.sql.
 */
class ProfileRepositoryImpl(
    private val api: SupabaseDataApi,
    private val imageReader: ImageReader,
    private val tokenHelper: TokenHelper
) : ProfileRepository {

    override suspend fun createProfile(session: AuthSession, form: RegistrationForm): AppResult<Unit> = try {
        val avatarPath = form.avatarUri?.let { upload(session, it, "avatar") }
        val licensePath = upload(session, form.licensePhotoUri, "driver_license")
        val passportPath = upload(session, form.passportPhotoUri, "passport")

        val row = JSONObject()
            .put("id", session.userId)
            .put("email", form.email.trim())
            .put("last_name", form.lastName.trim())
            .put("first_name", form.firstName.trim())
            .put("middle_name", form.middleName?.trim()?.ifBlank { null } ?: JSONObject.NULL)
            .put("birth_date", form.birthDate.toString()) // ISO yyyy-MM-dd для типа date
            .put("gender", if (form.gender == Gender.MALE) "male" else "female")
            .put("license_number", form.licenseNumber.trim())
            .put("license_issue_date", form.licenseIssueDate.toString())
            .put("avatar_path", avatarPath ?: JSONObject.NULL)
            .put("license_photo_path", licensePath)
            .put("passport_photo_path", passportPath)

        val response = api.upsert(USERS_TABLE, row, session.accessToken)
        if (response.isSuccessful) AppResult.Success(Unit)
        else AppResult.Error(SupabaseErrors.message(response))
    } catch (e: UploadException) {
        AppResult.Error(e.message ?: "Не удалось загрузить фото.")
    } catch (e: IOException) {
        AppResult.Error(SupabaseErrors.NETWORK_ERROR)
    } catch (e: SecurityException) {
        AppResult.Error("Нет доступа к выбранной фотографии. Выберите её ещё раз.")
    }

    override suspend fun getProfile(): AppResult<UserProfile> = try {
        when (val row = loadRow()) {
            is AppResult.Success -> {
                val json = row.data
                AppResult.Success(
                    UserProfile(
                        firstName = json.optString("first_name"),
                        lastName = json.optString("last_name"),
                        middleName = json.optStringOrNull("middle_name"),
                        email = json.optString("email"),
                        avatarPath = json.optStringOrNull("avatar_path"),
                        createdAt = json.optStringOrNull("created_at")?.take(10),
                        licenseNumber = json.optStringOrNull("license_number")
                    )
                )
            }
            is AppResult.Error -> row
        }
    } catch (e: IOException) {
        AppResult.Error(SupabaseErrors.NETWORK_ERROR)
    } catch (e: JSONException) {
        AppResult.Error("Сервер вернул некорректный ответ.")
    }

    override suspend fun getAvatar(path: String): ByteArray? = try {
        val session = tokenHelper.session()
        if (session == null) null else api.downloadFile(BUCKET, path, session.accessToken)
    } catch (e: IOException) {
        null
    }

    override suspend fun updateAvatar(uri: String): AppResult<String> = try {
        val session = tokenHelper.session() ?: throw UploadException("Сессия истекла. Войдите в аккаунт заново.")
        val path = upload(session, uri, "avatar")

        // PATCH через HttpURLConnection не работает, поэтому берём строку целиком,
        // меняем avatar_path и отправляем обратно через upsert
        when (val row = loadRow()) {
            is AppResult.Error -> row
            is AppResult.Success -> {
                val json = row.data.put("avatar_path", path)
                val response = tokenHelper.request { api.upsert(USERS_TABLE, json, it.accessToken) }
                if (response != null && response.isSuccessful) AppResult.Success(path)
                else AppResult.Error(response?.let { SupabaseErrors.message(it) } ?: "Не удалось сохранить фото.")
            }
        }
    } catch (e: UploadException) {
        AppResult.Error(e.message ?: "Не удалось загрузить фото.")
    } catch (e: IOException) {
        AppResult.Error(SupabaseErrors.NETWORK_ERROR)
    } catch (e: SecurityException) {
        AppResult.Error("Нет доступа к выбранной фотографии. Выберите её ещё раз.")
    }

    /** Строка текущего пользователя из таблицы users. */
    private suspend fun loadRow(): AppResult<JSONObject> {
        val response = tokenHelper.request { session ->
            api.select(USERS_TABLE, "select=*&id=eq.${session.userId}", session.accessToken)
        } ?: return AppResult.Error("Сессия истекла. Войдите в аккаунт заново.")
        if (!response.isSuccessful) return AppResult.Error(SupabaseErrors.message(response))
        val array = JSONArray(response.body)
        if (array.length() == 0) return AppResult.Error("Анкета пользователя не найдена.")
        return AppResult.Success(array.getJSONObject(0))
    }

    private fun JSONObject.optStringOrNull(key: String): String? =
        if (isNull(key)) null else optString(key).ifBlank { null }

    private suspend fun upload(session: AuthSession, uri: String, name: String): String {
        val image = imageReader.read(uri)
        val path = "${session.userId}/$name.${image.extension}"
        val response = api.uploadFile(BUCKET, path, image.bytes, image.mimeType, session.accessToken)
        if (!response.isSuccessful) {
            throw UploadException("Не удалось загрузить фото: ${SupabaseErrors.message(response)}")
        }
        return path
    }

    private class UploadException(message: String) : Exception(message)

    private companion object {
        const val USERS_TABLE = "users"
        const val BUCKET = "documents"
    }
}
