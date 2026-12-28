package ru.mtuci.drivenext.presentation.booking

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.core.util.Pair
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.google.android.material.datepicker.CalendarConstraints
import com.google.android.material.datepicker.DateValidatorPointForward
import com.google.android.material.datepicker.MaterialDatePicker
import kotlinx.coroutines.launch
import ru.mtuci.drivenext.R
import ru.mtuci.drivenext.databinding.ActivityBookingBinding
import ru.mtuci.drivenext.presentation.Navigator
import ru.mtuci.drivenext.presentation.base.NetworkAwareActivity
import ru.mtuci.drivenext.presentation.cars.CarImageLoader
import ru.mtuci.drivenext.presentation.common.Formatters
import ru.mtuci.drivenext.presentation.common.setVisible
import ru.mtuci.drivenext.presentation.common.showErrorDialog
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

/** Экран «Оформление аренды»: машина, даты, адрес, расчёт стоимости и кнопка «Продолжить». */
class BookingActivity : NetworkAwareActivity() {

    private lateinit var binding: ActivityBookingBinding
    private val viewModel: BookingViewModel by viewModels { BookingViewModel.Factory }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityBookingBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.toolbar.titleText.setText(R.string.booking_title)
        binding.toolbar.backButton.setOnClickListener { finish() }
        binding.errorView.retryButton.setOnClickListener { viewModel.load() }
        binding.datesBlock.setOnClickListener { openDateRangePicker() }
        binding.continueButton.setOnClickListener { viewModel.onContinueClicked() }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch { viewModel.state.collect { render(it) } }
                launch {
                    viewModel.events.collect { event ->
                        when (event) {
                            BookingEvent.BookingCreated -> {
                                // Следующий шаг и очистка стека навигации (по ТЗ)
                                startActivity(Navigator.bookingSuccessClearingStack(this@BookingActivity))
                                finish()
                            }
                            is BookingEvent.ShowError -> showErrorDialog(event.message)
                        }
                    }
                }
            }
        }
    }

    private fun render(state: BookingUiState) {
        binding.progress.setVisible(state.isLoading)
        binding.errorView.root.setVisible(state.isError)
        binding.content.setVisible(state.car != null)
        binding.loading.root.setVisible(state.isSaving)
        binding.continueButton.isEnabled = state.car != null && !state.isSaving

        binding.startDateText.text = Formatters.shortDate(state.startDate)
        binding.endDateText.text = Formatters.shortDate(state.endDate)

        val car = state.car ?: return
        binding.modelText.text = car.model
        binding.brandText.text = car.brand
        binding.pricePerDayText.text = getString(R.string.price_per_day, Formatters.money(car.pricePerDay))
        binding.addressText.text = car.address ?: "—"
        CarImageLoader.load(binding.carImage, car.imageUrl)

        val price = state.price ?: return
        binding.rentLabel.text = getString(R.string.booking_rent, price.days)
        binding.rentText.text = getString(R.string.money, Formatters.money(price.rentCost))
        binding.insuranceText.text = getString(R.string.money, Formatters.money(price.insuranceCost))
        binding.totalText.text = getString(R.string.money, Formatters.money(price.total))
        binding.depositText.text = getString(R.string.money, Formatters.money(price.deposit))
    }

    /** Календарь выбора периода: начало и конец аренды, только с сегодняшнего дня. */
    private fun openDateRangePicker() {
        val state = viewModel.state.value
        val picker = MaterialDatePicker.Builder.dateRangePicker()
            .setTitleText(R.string.booking_pick_dates)
            .setSelection(Pair(state.startDate.toUtcMillis(), state.endDate.toUtcMillis()))
            .setCalendarConstraints(
                CalendarConstraints.Builder()
                    .setValidator(DateValidatorPointForward.from(LocalDate.now().toUtcMillis()))
                    .build()
            )
            .build()
        picker.addOnPositiveButtonClickListener { selection ->
            val start = selection.first ?: return@addOnPositiveButtonClickListener
            val end = selection.second ?: start
            viewModel.onDatesPicked(start.toLocalDate(), end.toLocalDate())
        }
        picker.show(supportFragmentManager, "date_range")
    }

    // Календарь работает с миллисекундами полуночи в UTC
    private fun LocalDate.toUtcMillis(): Long = atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
    private fun Long.toLocalDate(): LocalDate = Instant.ofEpochMilli(this).atZone(ZoneOffset.UTC).toLocalDate()

    companion object {
        fun newIntent(context: Context, carId: Long): Intent =
            Intent(context, BookingActivity::class.java).putExtra(BookingViewModel.KEY_CAR_ID, carId)
    }
}
