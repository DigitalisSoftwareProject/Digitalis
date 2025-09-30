package com.example.myapplication.data
import android.util.Log
import com.example.myapplication.model.DataObject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

import com.example.myapplication.model.Form
import com.example.myapplication.network.api.FormService
import kotlinx.coroutines.flow.flow

interface FormRepository {

    //funktionen die das Repository hat, wie man daten empfangen schicken kann
    fun getAllForms(): Flow<List<Form>>
    fun getFormByName(name: String): Flow<Form?>
}


//Repository that gets data directly from API
class DefaultFormRepository(
    private val FormService: FormService
) : FormRepository {

    companion object{
        private const val TAG = "DefaultFormRepository"
    }

    override fun getAllForms(): Flow<List<Form>> = flow {
        try {
            Log.d(DefaultFormRepository.Companion.TAG, "Fetching all forms from API...")
            val forms = FormService.getAllForms()
            Log.d(DefaultFormRepository.Companion.TAG, "Fetched ${forms.size} forms.")
            emit(forms)
        } catch (e: Exception) {
            Log.e(DefaultFormRepository.Companion.TAG, "Error fetching forms: ${e.message}", e)
            emit(emptyList())
        }
    }

    override fun getFormByName(name: String): Flow<Form?> = flow {
        try {
            Log.d(DefaultFormRepository.Companion.TAG, "Fetching form with name")
            val form = FormService.getFormByName(name)
            emit(form)
        } catch (e: Exception) {
            Log.e(DefaultFormRepository.Companion.TAG, "Error fetching form: ${e.message}", e)
            emit(null)
        }
    }
}

class EmptyFormRepository : FormRepository {
    override fun getAllForms() = flowOf(emptyList<Form>())
    override fun getFormByName(name: String) = flowOf(null)
}