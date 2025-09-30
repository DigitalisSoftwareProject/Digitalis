package com.example.myapplication.data

import kotlinx.coroutines.flow.Flow
import com.example.myapplication.model.Attribute
import com.example.myapplication.model.Form
import com.example.myapplication.model.ValueType
import com.example.myapplication.network.api.FormService
import com.example.myapplication.persistence.dao.FormDao
import kotlinx.coroutines.flow.flowOf

interface FormRepository {
    fun getAllForms(): Flow<List<Form>>
    fun getFormById(id: Long): Flow<Form?>
    suspend fun syncAll()
}

class DefaultFormRepository(
    private val FormDao: FormDao,
    private val FormService: FormService
) : FormRepository {
    override fun getAllForms() = FormDao.findAllForms()
    override fun getFormById(id: Long) = FormDao.findFormById(id)

    override suspend fun syncAll() {
        //test
    }

    companion object {
        private const val TAG = "DefaultFormRepository"
    }
}

class EmptyFormRepository : FormRepository {
    override fun getAllForms() = flowOf(emptyList<Form>())
    override fun getFormById(id: Long) = flowOf(null)
    override suspend fun syncAll() {
        //not implemented
    }

    private fun notImplemented(): Nothing = throw NotImplementedError("Not used in preview")
}