package com.example.myapplication.data

import com.example.myapplication.network.api.FormService
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class ApiNameRepository(
    private val formService: FormService
) : NameRepository {

    // Cache für die Namen
    private val nameCache = mutableListOf<String>()

    override fun getAllNames(): Flow<List<String>> = flow {
        try {
            // API-Call zu getAllForms()
            val forms = formService.getAllForms()

            // Extrahiere die formName aus jedem Form-Objekt
            val names = forms.map { form -> form.formName }

            // Cache aktualisieren
            nameCache.clear()
            nameCache.addAll(names)

            // Namen zurückgeben
            emit(names)
        } catch (e: Exception) {
            // Bei Fehler Cache zurückgeben (falls vorhanden)
            emit(nameCache.toList())
        }
    }

    override fun getNameById(id: Int): Flow<String?> = flow {
        try {
            if (id in 0 until nameCache.size) {
                emit(nameCache[id])
            } else {
                // Fallback: Versuche über API zu laden
                val forms = formService.getAllForms()
                val name = forms.getOrNull(id)?.formName
                emit(name)
            }
        } catch (e: Exception) {
            emit(null)
        }
    }

    override suspend fun addName(name: String) {
        // Da es ein API-Repository ist, können wir hier keine Namen hinzufügen
        // Diese Methode bleibt leer oder wirft eine UnsupportedOperationException
        // throw UnsupportedOperationException("Namen können nicht über API hinzugefügt werden")
    }

    // Optional: Zusätzliche Methode um einen spezifischen Form zu holen
    suspend fun getFormByName(formName: String): com.example.myapplication.model.Form? {
        return try {
            val forms = formService.getAllForms()
            forms.find { it.formName == formName }
        } catch (e: Exception) {
            null
        }
    }
}

// Fallback: Behalte das FakeRepository für Tests/Development
class FakeNameRepository : NameRepository {

    private val allNames = mutableListOf(
        "HundeReg",
        "BikeReg"
    )

    override fun getAllNames(): Flow<List<String>> {
        return kotlinx.coroutines.flow.flowOf(allNames.toList())
    }

    override fun getNameById(id: Int): Flow<String?> {
        val name = if (id in 0 until allNames.size) {
            allNames[id]
        } else {
            null
        }
        return kotlinx.coroutines.flow.flowOf(name)
    }

    override suspend fun addName(name: String) {
        if (!allNames.contains(name)) {
            allNames.add(name)
        }
    }
}