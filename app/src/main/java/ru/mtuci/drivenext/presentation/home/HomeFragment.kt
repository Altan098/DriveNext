package ru.mtuci.drivenext.presentation.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.SearchView
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import kotlinx.coroutines.launch
import ru.mtuci.drivenext.R
import ru.mtuci.drivenext.databinding.FragmentHomeBinding
import ru.mtuci.drivenext.presentation.Navigator
import ru.mtuci.drivenext.presentation.cars.CarAdapter
import ru.mtuci.drivenext.presentation.cars.CarsUiState
import ru.mtuci.drivenext.presentation.common.setVisible
import ru.mtuci.drivenext.presentation.common.showErrorDialog

/** Вкладка «Главная»: поиск и список доступных автомобилей. */
class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private val viewModel: HomeViewModel by viewModels { HomeViewModel.Factory }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val adapter = CarAdapter(
            onBookClick = { car -> startActivity(Navigator.booking(requireContext(), car)) },
            onDetailsClick = { car -> startActivity(Navigator.carDetails(requireContext(), car)) }
        )
        binding.recyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerView.adapter = adapter

        binding.searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                binding.searchView.clearFocus() // прячем клавиатуру
                viewModel.search(query.orEmpty())
                return true
            }

            override fun onQueryTextChange(newText: String?): Boolean = false
        })

        binding.errorView.retryButton.setOnClickListener { viewModel.loadCars() }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.state.collect { state ->
                        binding.progress.setVisible(state is CarsUiState.Loading)
                        binding.errorView.root.setVisible(state is CarsUiState.Error)
                        binding.recyclerView.setVisible(state is CarsUiState.Success)
                        if (state is CarsUiState.Success) adapter.submitList(state.cars)
                    }
                }
                launch {
                    viewModel.isSearching.collect { binding.searchLoading.root.setVisible(it) }
                }
                launch {
                    viewModel.events.collect { event ->
                        when (event) {
                            is HomeEvent.OpenSearchResults ->
                                startActivity(Navigator.searchResults(requireContext(), event.query))
                            HomeEvent.SearchError ->
                                requireContext().showErrorDialog(getString(R.string.error_search))
                        }
                    }
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
