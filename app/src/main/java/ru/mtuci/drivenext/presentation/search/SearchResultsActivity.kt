package ru.mtuci.drivenext.presentation.search

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.SearchView
import androidx.activity.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import kotlinx.coroutines.launch
import ru.mtuci.drivenext.R
import ru.mtuci.drivenext.databinding.ActivitySearchResultsBinding
import ru.mtuci.drivenext.presentation.Navigator
import ru.mtuci.drivenext.presentation.base.NetworkAwareActivity
import ru.mtuci.drivenext.presentation.cars.CarAdapter
import ru.mtuci.drivenext.presentation.cars.CarsUiState
import ru.mtuci.drivenext.presentation.common.setVisible

/** Экран «Результаты поиска». Запрос приходит с «Главной» через extras. */
class SearchResultsActivity : NetworkAwareActivity() {

    private val viewModel: SearchResultsViewModel by viewModels { SearchResultsViewModel.Factory }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val binding = ActivitySearchResultsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val adapter = CarAdapter(
            onBookClick = { car -> startActivity(Navigator.booking(this, car)) },
            onDetailsClick = { car -> startActivity(Navigator.carDetails(this, car)) }
        )
        binding.recyclerView.layoutManager = LinearLayoutManager(this)
        binding.recyclerView.adapter = adapter

        binding.backButton.setOnClickListener { finish() }
        binding.errorView.errorText.setText(R.string.error_search)
        binding.errorView.retryButton.setOnClickListener { viewModel.retry() }

        // Сначала ставим текст, потом вешаем слушатель, чтобы не запустить лишний поиск
        binding.searchView.setQuery(viewModel.query, false)
        binding.searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                binding.searchView.clearFocus()
                viewModel.onQuerySubmitted(query.orEmpty())
                return true
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                viewModel.onQueryChanged(newText.orEmpty())
                return true
            }
        })

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.state.collect { state ->
                    binding.progress.setVisible(state is CarsUiState.Loading)
                    binding.errorView.root.setVisible(state is CarsUiState.Error)
                    binding.recyclerView.setVisible(state is CarsUiState.Success)
                    binding.emptyText.setVisible(state is CarsUiState.Success && state.cars.isEmpty())
                    if (state is CarsUiState.Success) adapter.submitList(state.cars)
                }
            }
        }
    }

    companion object {
        fun newIntent(context: Context, query: String): Intent =
            Intent(context, SearchResultsActivity::class.java)
                .putExtra(SearchResultsViewModel.KEY_QUERY, query)
    }
}
