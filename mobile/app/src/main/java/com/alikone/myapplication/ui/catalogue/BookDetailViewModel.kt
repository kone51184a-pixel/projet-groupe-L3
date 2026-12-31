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

class BookDetailViewModel(
    private val repository: LibraryRepository,
    private val livreId: Long,
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<Livre>>(UiState.Loading)
    val uiState: StateFlow<UiState<Livre>> = _uiState.asStateFlow()

    init {
        load()
    }

    fun retry() {
        load()
    }

    private fun load() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            when (val result = repository.getLivre(livreId)) {
                is ApiResult.Success -> _uiState.value = UiState.Success(result.data)
                is ApiResult.Error -> _uiState.value = UiState.Error(
                    result.message.ifBlank { "Impossible de charger ce livre." }
                )
            }
        }
    }
}
