package com.example.myapplication.ui.formFillout

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.ApiNameRepository
import com.example.myapplication.data.NameRepository
import com.example.myapplication.network.api.FormService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

class NameViewModel(
    formService: FormService
) : ViewModel() {

    private val repository: NameRepository = ApiNameRepository(formService)

    private val _names = MutableStateFlow<List<String>>(emptyList())
    val names: StateFlow<List<String>> = _names.asStateFlow()

    private val _selectedName = MutableStateFlow<String?>(null)
    val selectedName: StateFlow<String?> = _selectedName.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    init {
        loadNames()
    }

    private fun loadNames() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null

            try {
                Log.d("NameViewModel", "🔵 Starte loadNames()")

                repository.getAllNames()
                    .catch { exception ->
                        Log.e("NameViewModel", "❌ Flow Error: ${exception.message}", exception)
                        _error.value = "Fehler beim Laden: ${exception.message}"
                        _isLoading.value = false
                    }
                    .collect { nameList ->
                        Log.d("NameViewModel", "✅ Namen empfangen: $nameList")
                        _names.value = nameList
                        _isLoading.value = false
                    }
            } catch (e: Exception) {
                Log.e("NameViewModel", "❌ Kritischer Fehler: ${e.message}", e)
                _error.value = "Kritischer Fehler: ${e.message}"
                _isLoading.value = false
            }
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

    fun clearError() {
        _error.value = null
    }
}