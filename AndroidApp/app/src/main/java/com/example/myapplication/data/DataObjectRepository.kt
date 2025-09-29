package com.example.myapplication.data

import android.util.Log
import com.example.myapplication.model.Attribute
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

import com.example.myapplication.persistence.dao.DataObjectDao
import com.example.myapplication.network.api.DataObjectService
import com.example.myapplication.model.DataObject

interface DataObjectRepository {
    // Funktionen die das Repository hat, wie man Daten empfangen/schicken kann
    //Alle öffentlichen Objekte
    fun getAllDataObjects(): Flow<List<DataObject>>
    //Ein Objekt nach der Id
    fun getDataObjectById(id: Long): Flow<DataObject?>

    //Alle meine Objekte
    fun getDataObjectsByUserName(name: String): Flow<List<DataObject>>
    suspend fun syncAll()
}

// Repository in dem die DataObjects gespeichert werden
class DefaultDataObjectRepository(
    private val dataObjectDao: DataObjectDao,
    private val dataObjectService: DataObjectService
) : DataObjectRepository {

    companion object {
        private const val TAG = "DefaultDataObjectRepository"
    }

    // Funktion ruft DAO um alle DataObjects aus der lokalen Datenbank aufzurufen
    override fun getAllDataObjects() = dataObjectDao.findAllDataObjects()

    // Funktion ruft DAO um ein DataObject nach der dataObjectId aus der lokalen Datenbank aufzurufen
    override fun getDataObjectById(id: Long) = dataObjectDao.findDataObjectById(id)

    override fun getDataObjectsByUserName(name: String) = dataObjectDao.findAllMyDataObjects(name)

    override suspend fun syncAll() {
        withContext(Dispatchers.IO) {
            try {
                Log.d(TAG, "Syncing all data objects...")
                val networkDataObjects = dataObjectService.getAllNetworkDataObjects()
                Log.d(TAG, "Fetched ${networkDataObjects.size} data objects from the server.")

                dataObjectDao.deleteAll()
                dataObjectDao.insertAll(networkDataObjects)
                Log.d(TAG, "Data objects synced successfully.")
            } catch (e: Exception) {
                Log.e(TAG, "Error syncing data objects: ${e.message}", e)
                throw e
            }
        }
    }
}

//Todo why?
class EmptyDataObjectRepository : DataObjectRepository {
    override fun getAllDataObjects() = flowOf(emptyList<DataObject>())
    override fun getDataObjectById(id: Long) = flowOf(null)
    override fun getDataObjectsByUserName(name: String) = flowOf(emptyList<DataObject>())
    override suspend fun syncAll() {
        // not implemented
    }
}