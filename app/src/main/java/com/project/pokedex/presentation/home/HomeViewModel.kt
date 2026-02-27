package com.project.pokedex.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.project.pokedex.data.Graph
import com.project.pokedex.domain.model.PokemonDomainModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HomeUiState(
    val pokemons: List<PokemonDomainModel> = emptyList(),
    val isLoading: Boolean = false,
    val endReached: Boolean = false,
    val searchQuery: String = "",
    val errorMessage: String? = null
)

class HomeViewModel(
    private val repository: com.project.pokedex.domain.repository.Repository
) : ViewModel() {

    private val _state = MutableStateFlow(HomeUiState())
    val state = _state.asStateFlow()

    private var currentOffset = 0
    private val pageSize = 10
    private var isRequestInProgress = false

    init {
        loadMore()
    }

    fun onSearchQueryChange(value: String) {
        _state.update { it.copy(searchQuery = value) }
    }

    fun loadMore() {
        if (isRequestInProgress || state.value.endReached) return
        isRequestInProgress = true
        _state.update { it.copy(isLoading = true, errorMessage = null) }

        viewModelScope.launch {
            try {
                val result = repository.getPokemonList(offset = currentOffset)
                val isEnd = result.isEmpty()
                currentOffset += pageSize
                _state.update { current ->
                    current.copy(
                        pokemons = current.pokemons + result,
                        isLoading = false,
                        endReached = isEnd
                    )
                }
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = e.message ?: "Gagal memuat data"
                    )
                }
            } finally {
                isRequestInProgress = false
            }
        }
    }
}

class HomeViewModelFactory : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(HomeViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return HomeViewModel(Graph.repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}


