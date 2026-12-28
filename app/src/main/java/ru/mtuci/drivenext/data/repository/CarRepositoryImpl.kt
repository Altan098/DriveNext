package ru.mtuci.drivenext.data.repository

import android.net.Uri
import org.json.JSONArray
import org.json.JSONException
import ru.mtuci.drivenext.data.network.SupabaseDataApi
import ru.mtuci.drivenext.data.network.SupabaseErrors
import ru.mtuci.drivenext.domain.model.AppResult
import ru.mtuci.drivenext.domain.model.Car
import ru.mtuci.drivenext.domain.repository.CarRepository
import java.io.IOException

/** Машины хранятся в таблице public.cars (скрипт supabase/lab3_cars.sql). */
class CarRepositoryImpl(
    private val api: SupabaseDataApi,
    private val tokenHelper: TokenHelper
) : CarRepository {

    override suspend fun getCars(): AppResult<List<Car>> = load("select=*&order=id")

    override suspend fun searchCars(query: String): AppResult<List<Car>> {
        // Запятые и скобки ломают синтаксис фильтра or=(...), поэтому убираем их
        val text = query.replace(Regex("[,()*]"), " ").trim()
        if (text.isEmpty()) return getCars()
        val filter = Uri.encode("(brand.ilike.*$text*,model.ilike.*$text*)")
        return load("select=*&order=id&or=$filter")
    }

    override suspend fun getCar(id: Long): AppResult<Car> =
        when (val result = load("select=*&id=eq.$id")) {
            is AppResult.Success ->
                result.data.firstOrNull()?.let { AppResult.Success(it) } ?: AppResult.Error("Автомобиль не найден.")
            is AppResult.Error -> result
        }

    private suspend fun load(query: String): AppResult<List<Car>> = try {
        val response = tokenHelper.request { session -> api.select(TABLE, query, session.accessToken) }
        when {
            response == null -> AppResult.Error("Сессия истекла. Войдите в аккаунт заново.")
            response.isSuccessful -> AppResult.Success(parseCars(response.body))
            else -> AppResult.Error(SupabaseErrors.message(response))
        }
    } catch (e: IOException) {
        AppResult.Error(SupabaseErrors.NETWORK_ERROR)
    } catch (e: JSONException) {
        AppResult.Error("Сервер вернул некорректный ответ.")
    }

    private fun parseCars(body: String): List<Car> {
        val array = JSONArray(body)
        val cars = mutableListOf<Car>()
        for (i in 0 until array.length()) {
            val obj = array.getJSONObject(i)
            cars.add(
                Car(
                    id = obj.getLong("id"),
                    brand = obj.getString("brand"),
                    model = obj.getString("model"),
                    pricePerDay = obj.getInt("price_per_day"),
                    transmission = obj.optString("transmission"),
                    fuel = obj.optString("fuel"),
                    seats = obj.optInt("seats", 5),
                    imageUrl = if (obj.isNull("image_url")) null else obj.optString("image_url").ifBlank { null },
                    // колонки address может не быть, если не выполнен lab4_cars_address.sql
                    address = if (obj.isNull("address")) null else obj.optString("address").ifBlank { null }
                )
            )
        }
        return cars
    }

    private companion object {
        const val TABLE = "cars"
    }
}
