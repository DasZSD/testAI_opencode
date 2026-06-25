package com.foodtracker.app.ui.screens.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.foodtracker.app.data.db.FoodItemEntity
import com.foodtracker.app.data.repository.FoodRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class DetailUiState(
    val item: FoodItemEntity? = null,
    val isLoading: Boolean = true
)

class DetailViewModel(private val repository: FoodRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(DetailUiState())
    val uiState: StateFlow<DetailUiState> = _uiState.asStateFlow()

    fun loadItem(id: Int) {
        viewModelScope.launch {
            _uiState.value = DetailUiState(isLoading = true)
            val item = repository.getById(id)
            _uiState.value = DetailUiState(item = item, isLoading = false)
        }
    }

    class Factory(private val repository: FoodRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return DetailViewModel(repository) as T
        }
    }
}
