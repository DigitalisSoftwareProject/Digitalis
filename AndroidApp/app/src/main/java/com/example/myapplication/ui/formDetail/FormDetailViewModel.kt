package com.example.myapplication.ui.formDetail

import android.R.attr.name
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.myapplication.DigitalisApplication
import com.example.myapplication.data.DataObjectRepository
import com.example.myapplication.data.FormRepository
import com.example.myapplication.data.TokenManager
import com.example.myapplication.model.DataObject
import com.example.myapplication.model.DataObjectAttribute
import com.example.myapplication.model.Form
import com.example.myapplication.model.SendDataObject
import com.example.myapplication.model.SendDataObjectAttributes
import com.example.myapplication.model.Status
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import com.example.myapplication.network.NetworkModule
import com.example.myapplication.ui.navigation.AppDestination

class FormDetailViewModel(
    savedStateHandle: SavedStateHandle,
    //übergabe des Repos
    private val formRepository: FormRepository,
    private val dataObjectRepository: DataObjectRepository,
    private val tokenManager: TokenManager
) : ViewModel() {

    //User name
    private val currentUsername = tokenManager.getUsername() ?: "unknown"
    //der name des Forms
    private val formName: String = savedStateHandle[AppDestination.FormDetailDestination.ARG_ID] ?: ""
    private val _isSyncing = MutableStateFlow(false)

    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

    private val _saveSuccess = MutableStateFlow(false)
    val saveSuccess: StateFlow<Boolean> = _saveSuccess.asStateFlow()

    private val _saveError = MutableStateFlow<String?>(null)
    val saveError: StateFlow<String?> = _saveError.asStateFlow()


    private val _uiState = MutableStateFlow(FormDetailScreenUiState(forms = emptyList()))
    val uiState: StateFlow<FormDetailScreenUiState> = _uiState.asStateFlow()

    init {
        loadSpecificForm()
    }

    private fun loadSpecificForm() {
        viewModelScope.launch {
            formRepository.getFormByName(formName).collectLatest { form ->
                val forms = if (form != null) listOf(form) else emptyList()
                _uiState.value = FormDetailScreenUiState(forms = forms)
            }
        }
    }

    fun saveFormData(attributeValues: Map<String, String>) {
        viewModelScope.launch {
            _isSaving.value = true
            _saveError.value = null

            try {
                val form = _uiState.value.forms.firstOrNull()
                if (form == null) {
                    _saveError.value = "Formular nicht gefunden"
                    return@launch
                }

                // Validate required fields
                val missingFields = form.attributeList
                    .filter { it.required && attributeValues[it.name].isNullOrBlank() }
                    .map { it.name }

                if (missingFields.isNotEmpty()) {
                    _saveError.value = "Bitte alle Pflichtfelder ausfüllen: ${missingFields.joinToString(", ")}"
                    return@launch
                }

                // Create ObjectAttributes from form data
                val objectAttributes = form.attributeList.mapIndexed { index, attribute ->
                    SendDataObjectAttributes(
                        name = attribute.name,
                        attributevalue = attributeValues[attribute.name] ?: "",
                        attributeType = attribute.type
                    )
                }

                // Create DataObject
                val dataObject = SendDataObject(
                    creationDate = System.currentTimeMillis(),
                    objectAttributes = objectAttributes,
                    status = Status.OPEN
                )

                // Save to backend via repository
                // Note: You'll need to add this method to your repository
                dataObjectRepository.createDataObject(formName, currentUsername, dataObject)

                _saveSuccess.value = true
            } catch (e: Exception) {
                _saveError.value = "Fehler beim Speichern: ${e.message}"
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
        fun createFactory(formName: String): ViewModelProvider.Factory {
            return viewModelFactory {
                initializer {
                    val application = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as DigitalisApplication
                    val savedStateHandle = createSavedStateHandle().apply {
                        set(AppDestination.FormDetailDestination.ARG_ID, formName)
                    }
                    FormDetailViewModel(
                        savedStateHandle = savedStateHandle,
                        formRepository = application.container.formRepository,
                        dataObjectRepository = application.container.dataObjectRepository,
                        tokenManager = NetworkModule.provideTokenManager(application.applicationContext)
                    )
                }
            }
        }
    }
}

data class FormDetailScreenUiState(
    val forms: List<Form>
)
