package ru.mtuci.drivenext.presentation

import android.content.Context
import android.content.Intent
import androidx.core.app.TaskStackBuilder
import ru.mtuci.drivenext.domain.model.Car
import ru.mtuci.drivenext.domain.model.StartDestination
import ru.mtuci.drivenext.presentation.addcar.AddCarActivity
import ru.mtuci.drivenext.presentation.addcar.AddCarSuccessActivity
import ru.mtuci.drivenext.presentation.addcar.BecomeLandlordActivity
import ru.mtuci.drivenext.presentation.auth.AuthChoiceActivity
import ru.mtuci.drivenext.presentation.booking.BookingActivity
import ru.mtuci.drivenext.presentation.booking.BookingSuccessActivity
import ru.mtuci.drivenext.presentation.bookings.BookingDetailsActivity
import ru.mtuci.drivenext.presentation.bookings.MyBookingsActivity
import ru.mtuci.drivenext.presentation.details.CarDetailsActivity
import ru.mtuci.drivenext.presentation.main.MainActivity
import ru.mtuci.drivenext.presentation.noconnection.NoConnectionActivity
import ru.mtuci.drivenext.presentation.login.LoginActivity
import ru.mtuci.drivenext.presentation.onboarding.OnboardingActivity
import ru.mtuci.drivenext.presentation.profile.ProfileActivity
import ru.mtuci.drivenext.presentation.search.SearchResultsActivity

/** Сопоставляет доменный StartDestination с конкретным экраном (Activity). */
object Navigator {
    fun intentFor(context: Context, destination: StartDestination): Intent = when (destination) {
        StartDestination.NO_CONNECTION -> NoConnectionActivity.newIntent(context, resumeStartFlow = true)
        StartDestination.ONBOARDING -> Intent(context, OnboardingActivity::class.java)
        StartDestination.LOGIN -> Intent(context, AuthChoiceActivity::class.java)
        StartDestination.MAIN -> mainClearingStack(context)
    }

    /** Главный экран с очисткой стека навигации (назад на вход/регистрацию не вернуться). */
    fun mainClearingStack(context: Context): Intent =
        Intent(context, MainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)

    fun authChoiceClearingStack(context: Context): Intent =
        Intent(context, AuthChoiceActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)

    /** Экран входа в аккаунт с очисткой стека (после «Выйти из профиля»). */
    fun loginClearingStack(context: Context): Intent =
        Intent(context, LoginActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)

    // Лаба 3
    fun searchResults(context: Context, query: String): Intent = SearchResultsActivity.newIntent(context, query)

    fun profile(context: Context): Intent = Intent(context, ProfileActivity::class.java)

    // Лаба 4
    fun booking(context: Context, car: Car): Intent = BookingActivity.newIntent(context, car.id)

    fun carDetails(context: Context, car: Car): Intent = CarDetailsActivity.newIntent(context, car.id)

    /** «Удачной поездки» с очисткой стека навигации (после «Продолжить» на оформлении аренды). */
    fun bookingSuccessClearingStack(context: Context): Intent =
        Intent(context, BookingSuccessActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)

    fun myBookings(context: Context): Intent = Intent(context, MyBookingsActivity::class.java)

    /** Стек «Главный экран → Мои бронирования»: стек очищается, а «Назад» с бронирований ведёт на главный. */
    fun myBookingsOverMain(context: Context): TaskStackBuilder =
        TaskStackBuilder.create(context)
            .addNextIntent(Intent(context, MainActivity::class.java))
            .addNextIntent(myBookings(context))

    fun bookingDetails(context: Context, bookingId: Long): Intent = BookingDetailsActivity.newIntent(context, bookingId)

    // Лаба 5
    fun becomeLandlord(context: Context): Intent = Intent(context, BecomeLandlordActivity::class.java)

    fun addCar(context: Context): Intent = Intent(context, AddCarActivity::class.java)

    /** «Ваш автомобиль добавлен» с очисткой стека (после «Далее» на экране фотографий). */
    fun addCarSuccessClearingStack(context: Context): Intent =
        Intent(context, AddCarSuccessActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
}
