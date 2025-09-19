package com.example.myapplication.data
import kotlinx.coroutines.flow.Flow

import com.example.myapplication.persistence.dao.ObjectDao
import com.example.myapplication.network.api.ObjectService
import com.example.myapplication.model.Attribute
import com.example.myapplication.model.Form
import com.example.myapplication.model.Object
import kotlinx.coroutines.flow.flowOf

interface ObjectRepository {
    fun getAllObjects(): Flow<List<Object>>
    fun getObjectById(id: Int): Flow<Object?>
}

class DefaultObjectRepository(
    private val ObjectDao: ObjectDao,
    private val ObjectService: ObjectService
) : ObjectRepository {
    override fun getAllObjects() = ObjectDao.findAllObjects()

    override fun getObjectById(id: Int) = ObjectDao.findObjectById(id)

    companion object {
        private const val TAG = "DefaultObjectRepository"
    }
}



//für tests

class FakeObjectRepository : ObjectRepository {
    private val allObjects = listOf(
        Object(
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
                Pair("Name", "Bello"),
                Pair("Alter", 5)
            )
        ),
        Object(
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
                Pair("Name", "Max"),
                Pair("Alter", 7)
            )
        )
    )
    override fun getAllObjects(): Flow<List<Object>> = flowOf(allObjects)
    override fun getObjectById(id: Int): Flow<Object?> {
        // Finde das Objekt in der Liste, das die gegebene Id hat.
        // `find` gibt das erste passende Element oder null zurück.
        val foundObject = allObjects.find { it.objectId == id }
        // Verpacke das gefundene Objekt (oder null) in einen Flow.
        return flowOf(foundObject)
    }
}