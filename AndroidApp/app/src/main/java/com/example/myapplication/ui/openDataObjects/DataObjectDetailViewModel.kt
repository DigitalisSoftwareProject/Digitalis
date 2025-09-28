package com.example.myapplication.ui.openDataObjects

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.myapplication.DigitalisApplication
import com.example.myapplication.data.DataObjectRepository
import com.example.myapplication.data.FakeDataObjectRepository
import com.example.myapplication.data.TokenManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import com.example.myapplication.model.DataObject
import com.example.myapplication.network.NetworkModule
import com.example.myapplication.ui.navigation.AppDestination
import kotlin.coroutines.cancellation.CancellationException

class DataObjectDetailViewModel(
    savedStateHandle: SavedStateHandle,
    //übergabe des Repos
    private val dataObjectRepository: DataObjectRepository,
    //private val dataObjectRepository: FakeDataObjectRepository,
    private val tokenManager: TokenManager
) : ViewModel() {

    //User name
    private val currentUsername = tokenManager.getUsername() ?: "unknown"

    //die Id des Objektes
    private val dataObjectId: Long = savedStateHandle[AppDestination.DataObjectDetailDestination.ARG_ID] ?: -1
    private val _isSyncing = MutableStateFlow(false)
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

    fun getCurrentUsername(): String = currentUsername



    companion object {
        fun createFactory(dataObjectId: Long): ViewModelProvider.Factory {
            return viewModelFactory {
                initializer {
                    val application = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as DigitalisApplication
                    val savedStateHandle = createSavedStateHandle().apply {
                        set(AppDestination.DataObjectDetailDestination.ARG_ID, dataObjectId)
                    }
                    DataObjectDetailViewModel(
                        savedStateHandle = savedStateHandle,
                        dataObjectRepository = application.container.dataObjectRepository,
                        //dataObjectRepository = FakeDataObjectRepository(),
                        tokenManager = NetworkModule.provideTokenManager(application.applicationContext)
                    )
                }
            }
        }
    }
}

// Update the UI State to match what your Composable expects
data class DataObjectDetailScreenUiState(
    val dataObjects: List<DataObject>
)
