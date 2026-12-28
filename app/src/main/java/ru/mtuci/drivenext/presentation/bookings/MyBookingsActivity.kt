package ru.mtuci.drivenext.presentation.bookings

import android.os.Bundle
import androidx.activity.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import kotlinx.coroutines.launch
import ru.mtuci.drivenext.R
import ru.mtuci.drivenext.databinding.ActivityMyBookingsBinding
import ru.mtuci.drivenext.presentation.Navigator
import ru.mtuci.drivenext.presentation.base.NetworkAwareActivity
import ru.mtuci.drivenext.presentation.common.setVisible

/** Экран «Мои бронирования»: активные и завершённые. */
class MyBookingsActivity : NetworkAwareActivity() {

    private val viewModel: MyBookingsViewModel by viewModels { MyBookingsViewModel.Factory }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val binding = ActivityMyBookingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.toolbar.titleText.setText(R.string.bookings_title)
        binding.toolbar.backButton.setOnClickListener { finish() }

        val adapter = BookingsAdapter(onActiveClick = { booking ->
            startActivity(Navigator.bookingDetails(this, booking.id))
        })
        binding.recyclerView.layoutManager = LinearLayoutManager(this)
        binding.recyclerView.adapter = adapter

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.items.collect { items ->
                    if (items == null) return@collect // ещё читаем из базы
                    adapter.submitList(items)
                    binding.emptyText.setVisible(items.isEmpty())
                }
            }
        }
    }
}
