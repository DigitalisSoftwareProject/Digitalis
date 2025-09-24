package com.example.myapplication.data
import kotlinx.coroutines.flow.Flow

import com.example.myapplication.persistence.dao.DataObjectDao
import com.example.myapplication.network.api.DataObjectService
import com.example.myapplication.model.Attribute
import com.example.myapplication.model.DataObject
import com.example.myapplication.model.Form
import kotlinx.coroutines.flow.flowOf
import com.example.myapplication.model.ValueType
import com.example.myapplication.model.toValueType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

interface DataObjectRepository {

    //funktionen die das Repository hat, wie man daten empfangen schicken kann
    fun getAllDataObjects(): Flow<List<DataObject>>
    fun getDataObjectById(id: Long): Flow<DataObject?>
    suspend fun syncAll()
}


//Repository in dem die DatenObjecte gespeichert werden
class DefaultDataObjectRepository(
    private val DataObjectDao: DataObjectDao,
    private val DataObjectService: DataObjectService
) : DataObjectRepository {
    //Funktion ruft Dao um alle DatenObjekte aus der lokaler Datenbank aufzurufen
    override fun getAllDataObjects() = DataObjectDao.findAllDataObjects()
    //Funktion ruft Dao um ein DatenObjekt, nach der dataObjectId aus der lokaler Datenbank aufzurufen
    override fun getDataObjectById(id: Long) = DataObjectDao.findDataObjectById(id)

    //
    override suspend fun syncAll() {
        withContext(Dispatchers.IO) {
            //finde alle DatenObjekte die ein Update brauchen
            val pending = DataObjectDao.findPendingUpdates()
            pending.forEach { dataObject ->
                //update alle DatenObjekte die ein Update brauchen
                DataObjectService.updateDataObject(
                    dataObjectId = dataObject.dataObjectId,
                    userName = dataObject.userName,
                    form = dataObject.form,
                    values = dataObject.values
                )
            }
        }
    }



    companion object {
        private const val TAG = "DefaultDataObjectRepository"
    }
}




//für tests, hardgecodete Objecte
class FakeDataObjectRepository : DataObjectRepository {
    private val allDataObjects = listOf(
        DataObject(
            dataObjectId = 1 ,
            userName = "HansTest",
            form = Form(
                formId = 1,
                formName = "Hund",
                description = "Ein Hund",
                attributeList = listOf(
                    Attribute(name = "Name", ValueType.StringValue(""), required = true),
                    Attribute(name = "Alter", ValueType.StringValue(""),required = true)
                )
            ),
            values = listOf(
                Pair("Name", "Bello".toValueType()),
                Pair("Alter", 5.toValueType())
            )
        ),
        DataObject(
            dataObjectId = 2 ,
            userName = "PeterTest",
            form = Form(
                formId = 1,
                formName = "Hund",
                description = "Ein Hund",
                attributeList = listOf(
                    Attribute(name = "Name", ValueType.StringValue(""),required = true),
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

class EmptyDataObjectRepository : DataObjectRepository {
    override fun getAllDataObjects() = flowOf(emptyList<DataObject>())
    override fun getDataObjectById(id: Long) = flowOf(null)
    override suspend fun syncAll() {
        //not implemented
    }

    private fun notImplemented(): Nothing = throw NotImplementedError("Not used in preview")

}