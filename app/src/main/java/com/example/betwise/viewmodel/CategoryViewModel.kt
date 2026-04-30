package com.example.betwise.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import com.example.betwise.data.CategoryEntity
import com.example.betwise.data.CategoryRepository
import com.example.betwise.data.CategoryWithSessions
import kotlinx.coroutines.launch

class CategoryViewModel(private val repository: CategoryRepository) : ViewModel() {

    // All categories for the main screen
    val allCategories = repository.allCategories.asLiveData()

    // Data for the selected category details
    private val _selectedCategoryData = mutableStateOf<CategoryWithSessions?>(null)
    val selectedCategoryData: State<CategoryWithSessions?> = _selectedCategoryData

    fun selectCategory(categoryId: Int) {
        viewModelScope.launch {
            _selectedCategoryData.value = repository.getCategoryWithSessions(categoryId)
        }
    }

    fun addCategory(name: String, description: String, imageUri: String) {
        viewModelScope.launch {
            repository.addCategory(
                CategoryEntity(
                    name = name,
                    description = description,
                    imageUri = imageUri
                )
            )
        }
    }
}