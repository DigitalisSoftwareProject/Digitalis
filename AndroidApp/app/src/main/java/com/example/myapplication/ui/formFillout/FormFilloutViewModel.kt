package com.example.myapplication.ui.formFillout.FormFilloutViewModel

import com.example.myapplication.data.DataObjectRepository
import com.example.myapplication.model.DataObject
import kotlinx.coroutines.flow.MutableStateFlow


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.myapplication.DigitalisApplication
import com.example.myapplication.data.FormRepository
import com.example.myapplication.model.Form
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException




class FormFilloutViewModel (
    //übergabe des Repositorys
    private val formFilloutRepository : FormRepository
) : ViewModel() {
    private val _isSyncing = MutableStateFlow(false)
    private val formFlow = formFilloutRepository.getAllForms()

    val uiState: StateFlow<FormFilloutScreenUiState> =
        combine(formFlow, _isSyncing) { forms, syncing ->
            FormFilloutScreenUiState(
                forms = forms,
                isSyncing = syncing
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(TIMEOUT_MILLIS),
            initialValue = FormFilloutScreenUiState()
        )

    companion object {
        private const val TIMEOUT_MILLIS = 5_000L

        val Factory = viewModelFactory {
            initializer {

                val application = this[AndroidViewModelFactory.APPLICATION_KEY] as DigitalisApplication
                val formFilloutRepository = application.container.formRepository
                FormFilloutViewModel(formFilloutRepository)
            }
        }
    }
}

//Initialer UI state for ShowDataScreen
data class FormFilloutScreenUiState(
    val forms: List<Form> = emptyList(),
    val isSyncing: Boolean = false
)