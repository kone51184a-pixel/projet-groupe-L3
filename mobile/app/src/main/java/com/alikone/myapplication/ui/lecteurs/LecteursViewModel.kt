package com.alikone.myapplication.ui.lecteurs

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.alikone.myapplication.data.ApiResult
import com.alikone.myapplication.data.Lecteur
import com.alikone.myapplication.data.LibraryRepository
import com.alikone.myapplication.ui.common.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class LecteursViewModel(private val repository: LibraryRepository) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<List<Lecteur>>>(UiState.Loading)
    val uiState: StateFlow<UiState<List<Lecteur>>> = _uiState.asStateFlow()

    init {
        loadLecteurs()
    }

    fun refresh() {
        loadLecteurs()
    }

    private fun loadLecteurs() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            when (val result = repository.getLecteurs()) {
                is ApiResult.Success -> _uiState.value = UiState.Success(result.data)
                is ApiResult.Error -> _uiState.value = UiState.Error(
                    result.message.ifBlank { "Impossible de charger la liste des lecteurs." }
                )
            }
        }
    }
}
