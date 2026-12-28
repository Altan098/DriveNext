package ru.mtuci.drivenext.presentation.bookings

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch
import ru.mtuci.drivenext.R
import ru.mtuci.drivenext.databinding.ActivityBookingDetailsBinding
import ru.mtuci.drivenext.domain.model.Booking
import ru.mtuci.drivenext.domain.model.BookingPrice
import ru.mtuci.drivenext.presentation.base.NetworkAwareActivity
import ru.mtuci.drivenext.presentation.cars.CarImageLoader
import ru.mtuci.drivenext.presentation.common.Formatters
import ru.mtuci.drivenext.presentation.common.setVisible
import ru.mtuci.drivenext.presentation.common.showErrorDialog

/** Экран «Детальная информация о бронировании». */
class BookingDetailsActivity : NetworkAwareActivity() {

    private lateinit var binding: ActivityBookingDetailsBinding
    private val viewModel: BookingDetailsViewModel by viewModels { BookingDetailsViewModel.Factory }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityBookingDetailsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.toolbar.titleText.setText(R.string.booking_details_title)
        binding.toolbar.backButton.setOnClickListener { finish() } // назад без изменений
        binding.errorView.retryButton.setOnClickListener { viewModel.load() }
        binding.cancelButton.setOnClickListener { confirmCancel() }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch { viewModel.state.collect { render(it) } }
                launch { viewModel.isCancelling.collect { binding.loading.root.setVisible(it) } }
                launch {
                    viewModel.events.collect { event ->
                        when (event) {
                            BookingDetailsEvent.Cancelled -> {
                                Toast.makeText(this@BookingDetailsActivity, R.string.booking_cancelled, Toast.LENGTH_SHORT).show()
                                finish() // возвращаемся к списку, он обновится сам (Flow из Room)
                            }
                            is BookingDetailsEvent.ShowError -> showErrorDialog(event.message)
                        }
                    }
                }
            }
        }
    }

    private fun render(state: BookingDetailsUiState) {
        binding.progress.setVisible(state is BookingDetailsUiState.Loading)
        binding.errorView.root.setVisible(state is BookingDetailsUiState.Error)
        binding.content.setVisible(state is BookingDetailsUiState.Success)
        val booking = (state as? BookingDetailsUiState.Success)?.booking
        binding.cancelButton.setVisible(booking?.isActive() == true)
        if (booking != null) showBooking(booking)
    }

    private fun showBooking(booking: Booking) {
        binding.numberText.text = getString(R.string.booking_number, Formatters.bookingNumber(booking.id))
        binding.statusText.text = booking.status
        binding.modelText.text = booking.model
        binding.brandText.text = booking.brand
        binding.pricePerDayText.text = getString(R.string.price_per_day, Formatters.money(booking.pricePerDay))
        binding.addressText.text = booking.address
        binding.periodText.text =
            "${Formatters.fullDate(booking.startDate)} — ${Formatters.fullDate(booking.endDate)}"
        binding.driverText.text = booking.driverName
        binding.licenseText.text = booking.licenseNumber
        val days = BookingPrice.daysBetween(booking.startDate, booking.endDate)
        binding.rentLabel.text = getString(R.string.booking_rent, days)
        binding.rentText.text = getString(R.string.money, Formatters.money(booking.rentCost))
        binding.insuranceText.text = getString(R.string.money, Formatters.money(booking.insuranceCost))
        binding.totalText.text = getString(R.string.money, Formatters.money(booking.total))
        CarImageLoader.load(binding.carImage, booking.imageUrl)
    }

    private fun confirmCancel() {
        MaterialAlertDialogBuilder(this)
            .setMessage(R.string.booking_cancel_confirm)
            .setPositiveButton(R.string.yes) { _, _ -> viewModel.onCancelConfirmed() }
            .setNegativeButton(R.string.no, null)
            .show()
    }

    companion object {
        fun newIntent(context: Context, bookingId: Long): Intent =
            Intent(context, BookingDetailsActivity::class.java)
                .putExtra(BookingDetailsViewModel.KEY_BOOKING_ID, bookingId)
    }
}
