package com.example.myapplication.data

import android.util.Log
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import com.example.myapplication.network.api.DataObjectService
import com.example.myapplication.model.DataObject

interface DataObjectRepository {
    fun getAllDataObjects(): Flow<List<DataObject>>
    fun getDataObjectById(id: Long): Flow<DataObject?>
    fun getDataObjectsByUserName(name: String): Flow<List<DataObject>>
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

    override fun getDataObjectsByUserName(name: String): Flow<List<DataObject>> = flow {
        try {
            Log.d(TAG, "Fetching data objects for user: $name")
            val dataObjects = dataObjectService.getDataObjectsByUserName(name)
            emit(dataObjects)
        } catch (e: Exception) {
            Log.e(TAG, "Error fetching user data objects: ${e.message}", e)
            emit(emptyList())
        }
    }
}

class EmptyDataObjectRepository : DataObjectRepository {
    override fun getAllDataObjects() = flowOf(emptyList<DataObject>())
    override fun getDataObjectById(id: Long) = flowOf(null)
    override fun getDataObjectsByUserName(name: String) = flowOf(emptyList<DataObject>())
}