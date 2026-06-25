package com.foodtracker.app.ui.screens.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.foodtracker.app.data.repository.FoodRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ProfileUiState(
    val userName: String = "Гурман",
    val itemCount: Int = 0,
    val showClearDialog: Boolean = false,
    val dataCleared: Boolean = false
)

class ProfileViewModel(
    private val repository: FoodRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        loadCount()
    }

    fun updateUserName(name: String) {
        _uiState.value = _uiState.value.copy(userName = name)
    }

    fun showClearDialog() {
        _uiState.value = _uiState.value.copy(showClearDialog = true)
    }

    fun dismissClearDialog() {
        _uiState.value = _uiState.value.copy(showClearDialog = false)
    }

    fun clearAllData() {
        viewModelScope.launch {
            repository.deleteAll()
            _uiState.value = _uiState.value.copy(
                showClearDialog = false,
                dataCleared = true,
                itemCount = 0
            )
        }
    }

    fun resetDataCleared() {
        _uiState.value = _uiState.value.copy(dataCleared = false)
    }

    private fun loadCount() {
        viewModelScope.launch {
            val count = repository.getCount()
            _uiState.value = _uiState.value.copy(itemCount = count)
        }
    }

    class Factory(private val repository: FoodRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ProfileViewModel(repository) as T
        }
    }
}
