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

interface DataObjectRepository {
    fun getAllDataObjects(): Flow<List<DataObject>>
    fun getDataObjectById(id: Int): Flow<DataObject?>
}


//Repository in dem die DatenObjecte gespeichert werden
class DefaultDataObjectRepository(
    private val DataObjectDao: DataObjectDao,
    private val DataObjectService: DataObjectService
) : DataObjectRepository {
    override fun getAllDataObjects() = DataObjectDao.findAllDataObjects()

    override fun getDataObjectById(id: Int) = DataObjectDao.findDataObjectById(id)

    companion object {
        private const val TAG = "DefaultDataObjectRepository"
    }
}




//für tests, hardgecodete Objecte
class FakeDataObjectRepository : DataObjectRepository {
    private val allDataObjects = listOf(
        DataObject(
            objectId = 1 ,
            userName = "Hans",
            form = Form(
                formId = 1,
                formName = "Hund",
                description = "Ein Hund",
                attributeList = listOf(
                    Attribute(name = "Name", required = true),
                    Attribute(name = "Alter", required = true)
                )
            ),
            values = listOf(
                Pair("Name", "Bello".toValueType()),
                Pair("Alter", 5.toValueType())
            )
        ),
        DataObject(
            objectId = 2 ,
            userName = "Peter",
            form = Form(
                formId = 1,
                formName = "Hund",
                description = "Ein Hund",
                attributeList = listOf(
                    Attribute(name = "Name", required = true),
                    Attribute(name = "Alter", required = true)
                )
            ),
            values = listOf(
                Pair("Name", "Max".toValueType()),
                Pair("Alter", 7.toValueType())
            )
        )
    )
    override fun getAllDataObjects(): Flow<List<DataObject>> = flowOf(allDataObjects)
    override fun getDataObjectById(id: Int): Flow<DataObject?> {
        // Finde das Objekt in der Liste, das die gegebene Id hat.
        // `find` gibt das erste passende Element oder null zurück.
        val foundObject = allDataObjects.find { it.objectId == id }
        // Verpacke das gefundene Objekt (oder null) in einen Flow.
        return flowOf(foundObject)
    }
}