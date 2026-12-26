package com.alikone.myapplication.ui.catalogue

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.alikone.myapplication.data.ApiResult
import com.alikone.myapplication.data.LibraryRepository
import com.alikone.myapplication.data.Livre
import com.alikone.myapplication.ui.common.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class CatalogueViewModel(private val repository: LibraryRepository) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<List<Livre>>>(UiState.Loading)
    val uiState: StateFlow<UiState<List<Livre>>> = _uiState.asStateFlow()

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    init {
        loadLivres()
    }

    fun onQueryChange(value: String) {
        _query.value = value
    }

    fun clearQuery() {
        _query.value = ""
    }

    fun refresh() {
        loadLivres()
    }

    private fun loadLivres() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            when (val result = repository.getLivres()) {
                is ApiResult.Success -> _uiState.value = UiState.Success(result.data)
                is ApiResult.Error -> _uiState.value = UiState.Error(
                    result.message.ifBlank { "Impossible de charger le catalogue." }
                )
            }
        }
    }
}
