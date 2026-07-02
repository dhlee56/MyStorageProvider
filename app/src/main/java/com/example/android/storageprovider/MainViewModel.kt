package com.example.android.storageprovider

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MainViewModel : ViewModel() {

    // Backing property to avoid state updates from the View
    private val _items = MutableStateFlow<List<String>>(emptyList())

    // Read-only StateFlow exposed to the UI
    val items: StateFlow<List<String>> = _items.asStateFlow()

    init {
        loadInitialData()
    }

    private fun loadInitialData() {
        viewModelScope.launch {
            // Simulate data fetch
            _items.value = listOf()
        }
    }

    fun addItem(newItem: String) {
        // Create a new list instance to trigger state updates correctly
        _items.value += newItem
    }

    fun removeItem(itemToRemove: String) {
        _items.value -= itemToRemove
    }
}
