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
import com.example.myapplication.data.TokenManager
import com.example.myapplication.network.NetworkModule
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException




class ShowMyDataObjectsViewModel (
    //übergabe des Repositorys
    private val dataObjectRepository : DataObjectRepository,
    private val tokenManager: TokenManager
) : ViewModel() {
    private val _isSyncing = MutableStateFlow(false)

    // Get username from the logged-in user
    private val currentUsername = tokenManager.getUsername() ?: "unknown"
    //Get all my dataObjects
    private val dataObjectsFlow = dataObjectRepository.getAllMyDataObjects(currentUsername)

    val uiState: StateFlow<ShowMyDataObjectsScreenUiState> =
        combine(dataObjectsFlow, _isSyncing) { dataObjects, syncing ->
            ShowMyDataObjectsScreenUiState(
                dataObjects = dataObjects,
                isSyncing = syncing
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(TIMEOUT_MILLIS),
            initialValue = ShowMyDataObjectsScreenUiState()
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

                val application = this[AndroidViewModelFactory.APPLICATION_KEY] as DigitalisApplication
                val dataObjectRepository = application.container.dataObjectRepository
                val tokenManager = NetworkModule.provideTokenManager(application.applicationContext)
                ShowMyDataObjectsViewModel(dataObjectRepository, tokenManager)

                //val fakeDataObjectRepository = FakeDataObjectRepository()
                //ShowMyDataObjectsViewModel(fakeDataObjectRepository, tokenManager)
            }
        }
    }
}

//Initialer UI state for ShowDataScreen
data class ShowMyDataObjectsScreenUiState(
    val dataObjects: List<DataObject> = emptyList(),
    val isSyncing: Boolean = false
)