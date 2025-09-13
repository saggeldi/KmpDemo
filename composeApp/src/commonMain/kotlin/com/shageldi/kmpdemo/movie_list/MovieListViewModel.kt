package com.shageldi.kmpdemo.movie_list

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class MovieListViewModel: ViewModel() {
    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    fun updateData(newData: String) {
        _uiState.value = _uiState.value.copy(data = newData)
    }
}


data class UiState(
    val data: String = "",
    val isLoading: Boolean = false,
    val error: String? = null
)