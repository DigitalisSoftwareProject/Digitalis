package com.example.myapplication.ui.dataObjects

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.DataObjectRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import com.example.myapplication.data.FakeDataObjectRepository
import com.example.myapplication.model.DataObject
import com.example.myapplication.ui.navigation.AppDestination

class DataObjectDetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val dataObjectRepository: DataObjectRepository
    //private val dataObjectRepository: FakeDataObjectRepository
) : ViewModel() {

    private val dataObjectId: Long = savedStateHandle[AppDestination.DataObjectDetailDestination.ARG_ID] ?: -1

    private val _uiState = MutableStateFlow(DataObjectDetailScreenUiState(dataObjects = emptyList()))
    val uiState: StateFlow<DataObjectDetailScreenUiState> = _uiState.asStateFlow()

    init {
        loadSpecificDataObject()
    }

    private fun loadSpecificDataObject() {
        viewModelScope.launch {
            dataObjectRepository.getDataObjectById(dataObjectId).collectLatest { dataObject ->
                val dataObjects = if (dataObject != null) listOf(dataObject) else emptyList()
                _uiState.value = DataObjectDetailScreenUiState(dataObjects = dataObjects)
            }
        }
    }



    companion object {
        fun createFactory(dataObjectId: Long): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    val savedStateHandle = SavedStateHandle().apply {
                        set(AppDestination.DataObjectDetailDestination.ARG_ID, dataObjectId)
                    }
                    //val repository = com.example.myapplication.data.FakeDataObjectRepository()
                    val repository = com.example.myapplication.data.DataObjectRepository()
                    return DataObjectDetailViewModel(savedStateHandle, repository) as T
                }
            }
        }
    }
}

// Update the UI State to match what your Composable expects
data class DataObjectDetailScreenUiState(
    val dataObjects: List<DataObject>
)
