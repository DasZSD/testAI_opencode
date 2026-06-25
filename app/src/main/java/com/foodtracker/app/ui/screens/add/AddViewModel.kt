package com.foodtracker.app.ui.screens.add

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.foodtracker.app.data.db.FoodItemEntity
import com.foodtracker.app.data.repository.FoodRepository
import com.foodtracker.app.util.ImageUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AddUiState(
    val imageUri: Uri? = null,
    val title: String = "",
    val description: String = "",
    val calories: String = "",
    val proteins: String = "",
    val fats: String = "",
    val carbs: String = "",
    val ingredients: String = "",
    val shopName: String = "",
    val price: String = "",
    val isSaving: Boolean = false,
    val saveSuccess: Boolean = false,
    val titleError: Boolean = false
)

class AddViewModel(private val repository: FoodRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(AddUiState())
    val uiState: StateFlow<AddUiState> = _uiState.asStateFlow()

    fun updateImageUri(uri: Uri?) {
        _uiState.value = _uiState.value.copy(imageUri = uri)
    }

    fun updateTitle(value: String) {
        _uiState.value = _uiState.value.copy(title = value, titleError = false)
    }

    fun updateDescription(value: String) {
        _uiState.value = _uiState.value.copy(description = value)
    }

    fun updateCalories(value: String) {
        _uiState.value = _uiState.value.copy(calories = value)
    }

    fun updateProteins(value: String) {
        _uiState.value = _uiState.value.copy(proteins = value)
    }

    fun updateFats(value: String) {
        _uiState.value = _uiState.value.copy(fats = value)
    }

    fun updateCarbs(value: String) {
        _uiState.value = _uiState.value.copy(carbs = value)
    }

    fun updateIngredients(value: String) {
        _uiState.value = _uiState.value.copy(ingredients = value)
    }

    fun updateShopName(value: String) {
        _uiState.value = _uiState.value.copy(shopName = value)
    }

    fun updatePrice(value: String) {
        _uiState.value = _uiState.value.copy(price = value)
    }

    fun resetState() {
        _uiState.value = AddUiState()
    }

    fun save(context: Context) {
        val state = _uiState.value

        if (state.title.isBlank()) {
            _uiState.value = state.copy(titleError = true)
            return
        }

        _uiState.value = state.copy(isSaving = true)

        viewModelScope.launch {
            val imagePath = state.imageUri?.let {
                ImageUtils.saveImageToInternalStorage(context, it)
            }

            val entity = FoodItemEntity(
                imagePath = imagePath,
                title = state.title.trim(),
                description = state.description.trim().ifBlank { null },
                calories = state.calories.toFloatOrNull(),
                proteins = state.proteins.toFloatOrNull(),
                fats = state.fats.toFloatOrNull(),
                carbs = state.carbs.toFloatOrNull(),
                ingredients = state.ingredients.trim().ifBlank { null },
                shopName = state.shopName.trim().ifBlank { null },
                price = state.price.toFloatOrNull()
            )

            repository.insert(entity)
            _uiState.value = _uiState.value.copy(isSaving = false, saveSuccess = true)
        }
    }

    class Factory(private val repository: FoodRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return AddViewModel(repository) as T
        }
    }
}
