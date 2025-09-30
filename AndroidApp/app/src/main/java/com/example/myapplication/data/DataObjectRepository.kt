package com.example.myapplication.data

import android.util.Log
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

import com.example.myapplication.persistence.dao.DataObjectDao
import com.example.myapplication.network.api.DataObjectService
import com.example.myapplication.model.DataObject
import kotlinx.coroutines.flow.first
import com.example.myapplication.model.DataValue

interface DataObjectRepository {
    // Funktionen die das Repository hat, wie man Daten empfangen/schicken kann
    fun getAllDataObjects(): Flow<List<DataObject>>
    fun getDataObjectById(id: Long): Flow<DataObject?>
    suspend fun syncAll()
}

// Repository in dem die DataObjects gespeichert werden
class DefaultDataObjectRepository(
    private val dataObjectDao: DataObjectDao,
    private val dataObjectService: DataObjectService
) : DataObjectRepository, FormEditRepository{

    companion object {
        private const val TAG = "DefaultDataObjectRepository"
    }

    // Funktion ruft DAO um alle DataObjects aus der lokalen Datenbank aufzurufen
    override fun getAllDataObjects() = dataObjectDao.findAllDataObjects()


    // Funktion ruft DAO um ein DataObject nach der dataObjectId aus der lokalen Datenbank aufzurufen
    override fun getDataObjectById(id: Long) = dataObjectDao.findDataObjectById(id)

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
    // --- NEU: einzelnes Objekt synchronisieren ---
    override suspend fun synchronizeObject(id: Long) {
        withContext(Dispatchers.IO) {
            val remote = dataObjectService.getDataObjectsById(id) // <— Service-Methode
            dataObjectDao.upsert(remote)                                 // <— DAO-Methode
        }
    }
    // --- NEU: Werte speichern (optimistisches Update + Push) ---
    override suspend fun saveValues(id: Long, values: List<DataValue>) {
        withContext(Dispatchers.IO) {
            val current: DataObject =
                dataObjectDao.findDataObjectById(id).first() ?: return@withContext
            val merged = current.copy(values = values)

            // 1) lokal sofort aktualisieren (optimistisch)
            dataObjectDao.upsert(merged)

            // 2) ans Backend pushen
            dataObjectService.updateValues(id, values)
        }
    }
}

/*
// Für Tests, hardcodierte Objekte
class FakeDataObjectRepository : DataObjectRepository {
    private val allDataObjects = listOf(
        DataObject(
            dataObjectId = 1,
            userName = "HansTest",
            form = Form(
                formId = 1,
                formName = "Hund",
                description = "Ein Hund",
                attributeList = listOf(
                    Attribute(name = "Name", ValueType.StringValue(""), required = true),
                    Attribute(name = "Alter", ValueType.StringValue(""), required = true)
                )
            ),
            values = listOf(
                Pair("Name", "Bello".toValueType()),
                Pair("Alter", 5.toValueType())
            )
        ),
        DataObject(
            dataObjectId = 2,
            userName = "PeterTest",
            form = Form(
                formId = 1,
                formName = "Hund",
                description = "Ein Hund",
                attributeList = listOf(
                    Attribute(name = "Name", ValueType.StringValue(""), required = true),
                    Attribute(name = "Alter", ValueType.StringValue(""), required = true)
                )
            ),
            values = listOf(
                Pair("Name", "Max".toValueType()),
                Pair("Alter", 7.toValueType())
            )
        )
    )

    override fun getAllDataObjects(): Flow<List<DataObject>> = flowOf(allDataObjects)

    override fun getDataObjectById(id: Long): Flow<DataObject?> {
        // Finde das Objekt in der Liste, das die gegebene Id hat.
        // `find` gibt das erste passende Element oder null zurück.
        val foundObject = allDataObjects.find { it.dataObjectId == id }
        // Verpacke das gefundene Objekt (oder null) in einen Flow.
        return flowOf(foundObject)
    }

    override suspend fun syncAll() {}
}
*/

class EmptyDataObjectRepository : DataObjectRepository {
    override fun getAllDataObjects() = flowOf(emptyList<DataObject>())
    override fun getDataObjectById(id: Long) = flowOf(null)
    override suspend fun syncAll() {
        // not implemented
    }
}