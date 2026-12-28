package ru.mtuci.drivenext.data.network

import android.net.Uri
import org.json.JSONObject

/** Таблицы (PostgREST) и файловое хранилище (Storage) Supabase. */
class SupabaseDataApi(private val client: SupabaseClient) {

    /** Вставка или обновление строки таблицы (upsert по первичному ключу). */
    suspend fun upsert(table: String, row: JSONObject, accessToken: String): HttpResponse = client.request(
        method = "POST",
        path = "/rest/v1/$table",
        accessToken = accessToken,
        body = row.toString().toByteArray(Charsets.UTF_8),
        headers = mapOf("Prefer" to "resolution=merge-duplicates,return=minimal")
    )

    /** Чтение строк таблицы. query — параметры PostgREST, например "select=*&order=id". */
    suspend fun select(table: String, query: String, accessToken: String): HttpResponse = client.request(
        method = "GET",
        path = "/rest/v1/$table?$query",
        accessToken = accessToken
    )

    /** Скачивание файла из закрытого bucket (нужен токен пользователя). */
    suspend fun downloadFile(bucket: String, path: String, accessToken: String): ByteArray? =
        client.downloadBytes("/storage/v1/object/authenticated/$bucket/${Uri.encode(path, "/")}", accessToken)

    /** Загрузка файла в bucket; x-upsert позволяет перезаписать файл при повторной попытке. */
    suspend fun uploadFile(
        bucket: String,
        path: String,
        bytes: ByteArray,
        mimeType: String,
        accessToken: String
    ): HttpResponse = client.request(
        method = "POST",
        path = "/storage/v1/object/$bucket/${Uri.encode(path, "/")}",
        accessToken = accessToken,
        body = bytes,
        contentType = mimeType,
        headers = mapOf("x-upsert" to "true")
    )
}
