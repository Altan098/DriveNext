package ru.mtuci.drivenext.presentation.bookings

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import ru.mtuci.drivenext.R
import ru.mtuci.drivenext.databinding.ItemBookingBinding
import ru.mtuci.drivenext.databinding.ItemBookingHeaderBinding
import ru.mtuci.drivenext.domain.model.Booking
import ru.mtuci.drivenext.presentation.cars.CarImageLoader
import ru.mtuci.drivenext.presentation.common.Formatters
import ru.mtuci.drivenext.presentation.common.setVisible

/**
 * Адаптер с двумя типами ячеек (viewType): заголовок раздела и карточка бронирования.
 */
class BookingsAdapter(
    private val onActiveClick: (Booking) -> Unit
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    class HeaderHolder(val binding: ItemBookingHeaderBinding) : RecyclerView.ViewHolder(binding.root)
    class BookingHolder(val binding: ItemBookingBinding) : RecyclerView.ViewHolder(binding.root)

    private var items: List<BookingListItem> = emptyList()

    fun submitList(newItems: List<BookingListItem>) {
        items = newItems
        notifyDataSetChanged()
    }

    /** По типу элемента выбираем, какую ячейку создать. */
    override fun getItemViewType(position: Int): Int = when (items[position]) {
        is BookingListItem.Header -> TYPE_HEADER
        is BookingListItem.Item -> TYPE_BOOKING
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return if (viewType == TYPE_HEADER) {
            HeaderHolder(ItemBookingHeaderBinding.inflate(inflater, parent, false))
        } else {
            BookingHolder(ItemBookingBinding.inflate(inflater, parent, false))
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (val item = items[position]) {
            is BookingListItem.Header -> {
                (holder as HeaderHolder).binding.headerText.setText(
                    if (item.active) R.string.bookings_active else R.string.bookings_completed
                )
            }
            is BookingListItem.Item -> bindBooking(holder as BookingHolder, item)
        }
    }

    private fun bindBooking(holder: BookingHolder, item: BookingListItem.Item) {
        val b = holder.binding
        val booking = item.booking
        val context = b.root.context
        b.titleText.text = "${booking.brand} ${booking.model}"
        // Активное: дата и время начала; завершённое: дата окончания
        b.dateText.text = if (item.active) {
            context.getString(R.string.booking_starts, Formatters.fullDate(booking.startDate), Booking.PICKUP_TIME)
        } else {
            context.getString(R.string.booking_finished, Formatters.fullDate(booking.endDate))
        }
        CarImageLoader.load(b.carImage, booking.imageUrl)

        // Нажимать можно только на активные бронирования
        b.arrow.setVisible(item.active)
        b.root.alpha = if (item.active) 1f else 0.6f
        if (item.active) {
            b.root.setOnClickListener { onActiveClick(booking) }
        } else {
            b.root.setOnClickListener(null)
            b.root.isClickable = false
        }
    }

    override fun getItemCount(): Int = items.size

    private companion object {
        const val TYPE_HEADER = 0
        const val TYPE_BOOKING = 1
    }
}
