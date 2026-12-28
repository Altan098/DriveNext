package ru.mtuci.drivenext.presentation.cars

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import ru.mtuci.drivenext.R
import ru.mtuci.drivenext.databinding.ItemCarBinding
import ru.mtuci.drivenext.domain.model.Car

/** ViewHolder хранит ссылки на элементы карточки. */
class CarViewHolder(val binding: ItemCarBinding) : RecyclerView.ViewHolder(binding.root)

/** Адаптер списка автомобилей (используется на «Главной» и в «Результатах поиска»). */
class CarAdapter(
    private val onBookClick: (Car) -> Unit,
    private val onDetailsClick: (Car) -> Unit
) : RecyclerView.Adapter<CarViewHolder>() {

    private var items: List<Car> = emptyList()

    fun submitList(newItems: List<Car>) {
        items = newItems
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CarViewHolder {
        val binding = ItemCarBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return CarViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CarViewHolder, position: Int) {
        val car = items[position]
        val b = holder.binding
        b.modelText.text = car.model
        b.brandText.text = car.brand
        b.priceText.text = b.root.context.getString(R.string.car_price, car.pricePerDay)
        b.transmissionText.text = car.transmission
        b.fuelText.text = car.fuel
        CarImageLoader.load(b.carImage, car.imageUrl)

        b.bookButton.setOnClickListener { onBookClick(car) }
        b.detailsButton.setOnClickListener { onDetailsClick(car) }
    }

    override fun getItemCount(): Int = items.size
}
