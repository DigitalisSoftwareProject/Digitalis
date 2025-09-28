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
import com.example.myapplication.model.DataValue
import com.example.myapplication.model.Status
import com.example.myapplication.model.Form
import com.example.myapplication.model.ValueType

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
                    Attribute(name = "Alter", ValueType.IntValue(0), required = true)
                )
            ),
            values = listOf(
                DataValue("Name", "Bello"),
                DataValue("Alter", 8)
            ),
            status = Status.OPEN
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
                    Attribute(name = "Alter", ValueType.IntValue(0), required = true)
                )
            ),
            values = listOf(
                DataValue("Name", "Peters Hund"),
                DataValue("Alter", 4)
            ),
            status = Status.OPEN
        ),
        DataObject(
            dataObjectId = 3,
            userName = "user",
            form = Form(
                formId = 1,
                formName = "Hund",
                description = "Ein Hund",
                attributeList = listOf(
                    Attribute(name = "Name", ValueType.StringValue(""), required = true),
                    Attribute(name = "Alter", ValueType.IntValue(0), required = true)
                )
            ),
            values = listOf(
                DataValue("Name", "User Hund"),
                DataValue("Alter", 12)
            ),
            status = Status.OPEN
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

    override fun getDataObjectsByUserName(name: String): Flow<List<DataObject>> {
        val foundObjects = allDataObjects.filter {it.userName == name}
        return flowOf(foundObjects)
    }

    override suspend fun syncAll() {}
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