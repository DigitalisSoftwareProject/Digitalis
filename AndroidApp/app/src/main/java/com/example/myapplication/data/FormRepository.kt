package com.example.myapplication.data
import kotlinx.coroutines.flow.Flow

import com.example.myapplication.model.Attribute
import com.example.myapplication.model.Form
import com.example.myapplication.model.ValueType
import com.example.myapplication.network.api.FormService
import com.example.myapplication.persistence.dao.FormDao
import kotlinx.coroutines.flow.flowOf

interface FormRepository {

    //funktionen die das Repository hat, wie man daten empfangen schicken kann
    fun getAllForms(): Flow<List<Form>>
    fun getFormById(id: Long): Flow<Form?>
    suspend fun syncAll()
}


//Repository in dem die DatenObjecte gespeichert werden
class DefaultFormRepository(
    private val FormDao: FormDao,
    private val FormService: FormService
) : FormRepository {
    //Funktion ruft Dao um alle Forms aus der lokaler Datenbank aufzurufen
    override fun getAllForms() = FormDao.findAllForms()
    //Funktion ruft Dao um ein Form, nach der FormId aus der lokaler Datenbank aufzurufen
    override fun getFormById(id: Long) = FormDao.findFormById(id)

    override suspend fun syncAll() {
        //test
    }




    companion object {
        private const val TAG = "DefaultFormRepository"
    }
}




//für tests, hardgecodete Forms
class FakeFormRepository : FormRepository {
    private val allForms = listOf(
        Form(
            formId = 1 ,
            formName = "Hund",
            description = "Ein Hund",
            attributeList = listOf(
                Attribute(name = "Name", ValueType.StringValue(""),  required = true),
                Attribute(name = "Alter", ValueType.IntValue(0), required = true)
            )
        ),
        Form(
            formId = 2 ,
            formName = "Pferd",
            description = "Ein Pferd",
            attributeList = listOf(
                Attribute(name = "Name", ValueType.StringValue(""), required = true),
                Attribute(name = "Alter", ValueType.IntValue(0), required = true),
                Attribute(name = "Gewicht", ValueType.IntValue(0), required = false)
            )

        )
    )
    override fun getAllForms(): Flow<List<Form>> = flowOf(allForms)
    override fun getFormById(id: Long): Flow<Form?> {
        // Finde das Form in der Liste, das die gegebene Id hat.
        // `find` gibt das erste passende Element oder null zurück.
        val foundObject = allForms.find { it.formId == id }
        // Verpacke das gefundene Objekt (oder null) in einen Flow.
        return flowOf(foundObject)
    }

    override suspend fun syncAll() {}
}

class EmptyFormRepository : FormRepository {
    override fun getAllForms() = flowOf(emptyList<Form>())
    override fun getFormById(id: Long) = flowOf(null)
    override suspend fun syncAll() {
        //not implemented
    }

    private fun notImplemented(): Nothing = throw NotImplementedError("Not used in preview")

}