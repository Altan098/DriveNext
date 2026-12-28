package ru.mtuci.drivenext.presentation.details

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.launch
import ru.mtuci.drivenext.R
import ru.mtuci.drivenext.databinding.ActivityCarDetailsBinding
import ru.mtuci.drivenext.domain.model.Car
import ru.mtuci.drivenext.presentation.Navigator
import ru.mtuci.drivenext.presentation.base.NetworkAwareActivity
import ru.mtuci.drivenext.presentation.cars.CarImageLoader
import ru.mtuci.drivenext.presentation.common.Formatters
import ru.mtuci.drivenext.presentation.common.setVisible
import ru.mtuci.drivenext.presentation.common.showErrorDialog

/** Экран «Детали»: информация о машине, «сердце» (избранное) и кнопка «Забронировать». */
class CarDetailsActivity : NetworkAwareActivity() {

    private lateinit var binding: ActivityCarDetailsBinding
    private val viewModel: CarDetailsViewModel by viewModels { CarDetailsViewModel.Factory }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCarDetailsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.toolbar.titleText.setText(R.string.details_title)
        binding.toolbar.backButton.setOnClickListener { finish() }
        binding.toolbar.actionButton.setVisible(true)
        binding.toolbar.actionButton.contentDescription = getString(R.string.cd_favorite)
        binding.toolbar.actionButton.setOnClickListener { viewModel.onFavoriteClicked() }
        binding.errorView.retryButton.setOnClickListener { viewModel.loadCar() }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch { viewModel.state.collect { render(it) } }
                launch { viewModel.isFavorite.collect { renderFavorite(it) } }
                launch {
                    viewModel.events.collect { event ->
                        when (event) {
                            is CarDetailsEvent.FavoriteChanged -> {
                                val text = if (event.added) R.string.favorite_added else R.string.favorite_removed
                                Toast.makeText(this@CarDetailsActivity, text, Toast.LENGTH_SHORT).show()
                            }
                            CarDetailsEvent.FavoriteError -> showErrorDialog(getString(R.string.error_favorite))
                        }
                    }
                }
            }
        }
    }

    private fun render(state: CarDetailsUiState) {
        binding.progress.setVisible(state is CarDetailsUiState.Loading)
        binding.errorView.root.setVisible(state is CarDetailsUiState.Error)
        binding.content.setVisible(state is CarDetailsUiState.Success)
        binding.bottomBar.setVisible(state is CarDetailsUiState.Success)
        if (state is CarDetailsUiState.Success) showCar(state.car)
    }

    private fun showCar(car: Car) {
        binding.modelText.text = car.model
        binding.brandText.text = car.brand
        binding.transmissionText.text = car.transmission
        binding.fuelText.text = car.fuel
        binding.seatsText.text = car.seats.toString()
        binding.addressText.text = car.address ?: "—"
        binding.priceText.text = getString(R.string.price_per_day, Formatters.money(car.pricePerDay))
        CarImageLoader.load(binding.carImage, car.imageUrl)
        binding.bookButton.setOnClickListener { startActivity(Navigator.booking(this, car)) }
    }

    /** Закрашенное красное сердце — в избранном, контур — нет. */
    private fun renderFavorite(isFavorite: Boolean) {
        val button = binding.toolbar.actionButton
        button.setImageResource(if (isFavorite) R.drawable.ic_favorite else R.drawable.ic_favorite_border)
        button.setColorFilter(
            ContextCompat.getColor(this, if (isFavorite) R.color.favorite_active else R.color.text_secondary)
        )
    }

    companion object {
        fun newIntent(context: Context, carId: Long): Intent =
            Intent(context, CarDetailsActivity::class.java).putExtra(CarDetailsViewModel.KEY_CAR_ID, carId)
    }
}
