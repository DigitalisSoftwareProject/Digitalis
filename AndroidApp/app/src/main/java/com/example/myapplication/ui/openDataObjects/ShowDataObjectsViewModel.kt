package com.example.myapplication.ui.openDataObjects

import com.example.myapplication.data.DataObjectRepository
import com.example.myapplication.model.DataObject
import kotlinx.coroutines.flow.MutableStateFlow


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.myapplication.DigitalisApplication
import com.example.myapplication.data.FakeDataObjectRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException




class ShowDataObjectsViewModel (
    //übergabe des Repositorys
    private val dataObjectRepository : DataObjectRepository
    //private val dataObjectRepository : FakeDataObjectRepository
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

    //Funktion die die DatenObjekte vom Repository zur Activity synchronisiert
    fun synchronizeDataObjects() {
        if(_isSyncing.value) return

        viewModelScope.launch {
            _isSyncing.value = true
            try{
                dataObjectRepository.syncAll()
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

                val application = this[AndroidViewModelFactory.APPLICATION_KEY] as DigitalisApplication             //uncomment for actual Repository
                val dataObjectRepository = application.container.dataObjectRepository
                ShowDataObjectsViewModel(dataObjectRepository)

                //val fakeDataObjectRepository = FakeDataObjectRepository()
                //ShowDataObjectsViewModel(fakeDataObjectRepository)
            }
        }
    }
}

//Initialer UI state for ShowDataScreen
data class ShowDataObjectsScreenUiState(
    val dataObjects: List<DataObject> = emptyList(),
    val isSyncing: Boolean = false
)