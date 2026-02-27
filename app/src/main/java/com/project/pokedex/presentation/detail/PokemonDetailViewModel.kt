package com.project.pokedex.presentation.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.project.pokedex.data.Graph
import com.project.pokedex.domain.model.PokemonDetailDomainModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PokemonDetailUiState(
    val isLoading: Boolean = false,
    val detail: PokemonDetailDomainModel? = null,
    val errorMessage: String? = null
)

class PokemonDetailViewModel(
    private val repository: com.project.pokedex.domain.repository.Repository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _state = MutableStateFlow(PokemonDetailUiState())
    val state = _state.asStateFlow()

    private val pokemonName: String =
        savedStateHandle.get<String>("name").orEmpty()

    init {
        loadDetail()
    }

    private fun loadDetail() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val result = repository.getPokemonDetail(pokemonName)
                _state.update { it.copy(isLoading = false, detail = result) }
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = e.message ?: "Gagal memuat detail"
                    )
                }
            }
        }
    }
}
class PokemonDetailViewModelFactory(
    private val pokemonName: String
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(PokemonDetailViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return PokemonDetailViewModel(
                repository = Graph.repository,
                savedStateHandle = SavedStateHandle(mapOf("name" to pokemonName))
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}


