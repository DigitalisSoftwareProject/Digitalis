package com.example.myapplication.ui.dataObjects

import com.example.myapplication.data.FakeDataObjectRepository
import com.example.myapplication.data.EmptyDataObjectRepository

import com.example.myapplication.data.DataObjectRepository
import com.example.myapplication.model.DataObject
import kotlinx.coroutines.flow.MutableStateFlow


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.myapplication.DigitalisApplication
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException




class ShowDataObjectsViewModel (
    private val dataObjectRepository : DataObjectRepository
) : ViewModel() {
    private val _isSyncing = MutableStateFlow(false)
    private val dataObjectsFlow = dataObjectRepository.getAllDataObjects()

    val uiState: StateFlow<ShowDataObjectsScreenUiState> =
        combine(dataObjectsFlow, _isSyncing) { dataObjects, syncing ->
            ShowDataObjectsScreenUiState(
                dataObjects = dataObjects,
                isSyncing = syncing
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(TIMEOUT_MILLIS),
            initialValue = ShowDataObjectsScreenUiState()
        )

    fun synchronizeDataObjects() {
        if(_isSyncing.value) return

        viewModelScope.launch {
            _isSyncing.value = true
            try{
                dataObjectRepository.syncAll() //implement
            } catch(e: CancellationException) {
                throw e //always throw this exeption
            } catch(e: Exception) {
                //handle other exeptions
            } finally {
                _isSyncing.value = false
            }
        }
    }

    companion object {
        private const val TIMEOUT_MILLIS = 5_000L

        val Factory = viewModelFactory {
            initializer {
                val application = this[AndroidViewModelFactory.APPLICATION_KEY] as DigitalisApplication
                val dataObjectRepository = application.container.dataObjectRepository
                ShowDataObjectsViewModel(dataObjectRepository)
            }
        }
    }
}

//UI state for ShowDataScreen
data class ShowDataObjectsScreenUiState(
    val dataObjects: List<DataObject> = emptyList(),
    val isSyncing: Boolean = false
)

object PreviewShowDataObjectsViewModel {
    val factoryWithDataObjects = viewModelFactory {
        initializer { ShowDataObjectsViewModel(FakeDataObjectRepository()) }
    }
    val factoryEmpty = viewModelFactory {
        initializer { ShowDataObjectsViewModel(EmptyDataObjectRepository()) }
    }
}