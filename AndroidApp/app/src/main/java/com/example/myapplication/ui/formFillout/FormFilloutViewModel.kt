package com.example.myapplication.ui.formFillout

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.FakeNameRepository
import com.example.myapplication.data.NameRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class FormFilloutViewModel(
    private val repository: NameRepository = FakeNameRepository()
) : ViewModel() {

    private val _names = MutableStateFlow<List<String>>(emptyList())
    val names: StateFlow<List<String>> = _names.asStateFlow()

    private val _selectedName = MutableStateFlow<String?>(null)
    val selectedName: StateFlow<String?> = _selectedName.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    init {
        loadNames()
    }

    private fun loadNames() {
        viewModelScope.launch {
            _isLoading.value = true
            repository.getAllNames().collect { nameList ->
                _names.value = nameList
                _isLoading.value = false
            }
        }
    }

    fun addName(name: String) {
        viewModelScope.launch {
            repository.addName(name)
            loadNames() // Liste aktualisieren
        }
    }

    fun selectName(name: String) {
        _selectedName.value = name
    }

    fun refreshNames() {
        loadNames()
    }

    fun getSpecificName(id: Int) {
        viewModelScope.launch {
            repository.getNameById(id).collect { name ->
                name?.let {
                    _selectedName.value = it
                }
            }
        }
    }
}