package com.example.myapplication.data

import android.util.Log
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import com.example.myapplication.network.api.DataObjectService
import com.example.myapplication.model.DataObject
import com.example.myapplication.model.SendDataObject

interface DataObjectRepository {
    fun getAllDataObjects(): Flow<List<DataObject>>
    fun getDataObjectById(id: Long): Flow<DataObject?>
    fun getMyDataObjects(): Flow<List<DataObject>>
    suspend fun createDataObject(formName: String, userName: String, dataObject: SendDataObject)
    suspend fun updateDataObject(oldId: Long, dataObject: SendDataObject)
}

// Repository that gets data directly from API
class DefaultDataObjectRepository(
    private val dataObjectService: DataObjectService
) : DataObjectRepository {

    companion object {
        private const val TAG = "DefaultDataObjectRepository"
    }

    override fun getAllDataObjects(): Flow<List<DataObject>> = flow {
        try {
            Log.d(TAG, "Fetching all data objects from API...")
            val dataObjects = dataObjectService.getAllDataObjects()
            Log.d(TAG, "Fetched ${dataObjects.size} data objects.")
            emit(dataObjects)
        } catch (e: Exception) {
            Log.e(TAG, "Error fetching data objects: ${e.message}", e)
            emit(emptyList())
        }
    }

    override fun getDataObjectById(id: Long): Flow<DataObject?> = flow {
        try {
            Log.d(TAG, "Fetching data object with id: $id")
            val dataObject = dataObjectService.getDataObjectById(id)
            emit(dataObject)
        } catch (e: Exception) {
            Log.e(TAG, "Error fetching data object: ${e.message}", e)
            emit(null)
        }
    }

    override fun getMyDataObjects(): Flow<List<DataObject>> = flow {
        try {
            Log.d(TAG, "Fetching data objects for user")
            val dataObjects = dataObjectService.getMyDataObjects()
            emit(dataObjects)
        } catch (e: Exception) {
            Log.e(TAG, "Error fetching user data objects: ${e.message}", e)
            emit(emptyList())
        }
    }

    override suspend fun createDataObject(formName: String, userName: String, dataObject: SendDataObject) {
        try {
            Log.d(TAG, "Creating new data object for form: $formName")
            dataObjectService.createDataObject(formName, userName, dataObject)
        } catch (e: Exception) {
            Log.e(TAG, "Error creating data object: ${e.message}", e)
            throw e
        }
    }

    override suspend fun updateDataObject(oldId: Long, dataObject: SendDataObject) {
        try {
            Log.d(TAG, "Creating revision for data object with id: $oldId")
            dataObjectService.updateDataObject(oldId, dataObject)
        } catch (e: Exception) {
            Log.e(TAG, "Error creating revision: ${e.message}", e)
            throw e
        }
    }
}

class EmptyDataObjectRepository : DataObjectRepository {
    override fun getAllDataObjects() = flowOf(emptyList<DataObject>())
    override fun getDataObjectById(id: Long) = flowOf(null)
    override fun getMyDataObjects() = flowOf(emptyList<DataObject>())
    override suspend fun createDataObject(
        formName: String,
        userName: String,
        dataObject: SendDataObject
    ) {
        TODO("Not yet implemented")
    }
    override suspend fun updateDataObject(oldId: Long, dataObject: SendDataObject) {
        throw NotImplementedError("Empty repository")
    }
}