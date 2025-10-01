package com.example.myapplication.ui.revision

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.myapplication.DigitalisApplication
import com.example.myapplication.data.DataObjectRepository
import com.example.myapplication.data.TokenManager
import com.example.myapplication.model.DataObject
import com.example.myapplication.model.DataObjectAttribute
import com.example.myapplication.model.SendDataObject
import com.example.myapplication.model.SendDataObjectAttributes
import com.example.myapplication.model.Status
import com.example.myapplication.network.NetworkModule
import com.example.myapplication.ui.navigation.AppDestination
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class RevisionViewModel(
    savedStateHandle: SavedStateHandle,
    private val dataObjectRepository: DataObjectRepository,
    private val tokenManager: TokenManager
) : ViewModel() {

    private val currentUsername = tokenManager.getUsername() ?: "unknown"
    private val oldDataObjectId: Long = savedStateHandle[AppDestination.RevisionDestination.ARG_ID] ?: 0

    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

    private val _saveSuccess = MutableStateFlow(false)
    val saveSuccess: StateFlow<Boolean> = _saveSuccess.asStateFlow()

    private val _saveError = MutableStateFlow<String?>(null)
    val saveError: StateFlow<String?> = _saveError.asStateFlow()

    private val _uiState = MutableStateFlow(RevisionScreenUiState())
    val uiState: StateFlow<RevisionScreenUiState> = _uiState.asStateFlow()

    init {
        loadOldDataObject()
    }

    private fun loadOldDataObject() {
        viewModelScope.launch {
            dataObjectRepository.getDataObjectById(oldDataObjectId).collectLatest { dataObject ->
                _uiState.value = RevisionScreenUiState(oldDataObject = dataObject)
            }
        }
    }

    fun saveRevision(attributeValues: Map<String, String>) {
        viewModelScope.launch {
            _isSaving.value = true
            _saveError.value = null

            try {
                val oldDataObject = _uiState.value.oldDataObject
                if (oldDataObject == null) {
                    _saveError.value = "Altes Datenobjekt nicht gefunden"
                    return@launch
                }

                // Validate required fields based on old object's attributes
                val missingFields = oldDataObject.objectAttributes
                    .filter { it.name.isNotEmpty() && attributeValues[it.name].isNullOrBlank() }
                    .map { it.name }

                if (missingFields.isNotEmpty()) {
                    _saveError.value = "Bitte alle Pflichtfelder ausfüllen: ${missingFields.joinToString(", ")}"
                    return@launch
                }

                // Create new ObjectAttributes from form data
                val newObjectAttributes = oldDataObject.objectAttributes.map { oldAttribute ->
                    SendDataObjectAttributes(
                        name = oldAttribute.name,
                        attributevalue = attributeValues[oldAttribute.name]
                            ?: oldAttribute.attributevalue,
                        attributeType = oldAttribute.attributeType
                    )
                }

                // Create new DataObject as revision
                val newDataObject = SendDataObject(
                    creationDate = System.currentTimeMillis(),
                    objectAttributes = newObjectAttributes,
                    status = Status.OPEN
                )

                // Save revision via repository
                dataObjectRepository.updateDataObject(oldDataObjectId, newDataObject)

                _saveSuccess.value = true
            } catch (e: Exception) {
                _saveError.value = "Fehler beim Speichern der Revision: ${e.message}"
                e.printStackTrace() // Add this to see the full error in logcat
            } finally {
                _isSaving.value = false
            }
        }
    }

    fun resetSaveState() {
        _saveSuccess.value = false
        _saveError.value = null
    }

    fun getCurrentUsername(): String = currentUsername

    companion object {
        fun createFactory(oldDataObjectId: Long): ViewModelProvider.Factory {
            return viewModelFactory {
                initializer {
                    val application = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as DigitalisApplication
                    val savedStateHandle = createSavedStateHandle().apply {
                        set(AppDestination.RevisionDestination.ARG_ID, oldDataObjectId)
                    }
                    RevisionViewModel(
                        savedStateHandle = savedStateHandle,
                        dataObjectRepository = application.container.dataObjectRepository,
                        tokenManager = NetworkModule.provideTokenManager(application.applicationContext)
                    )
                }
            }
        }
    }
}

data class RevisionScreenUiState(
    val oldDataObject: DataObject? = null
)