package com.example.myapplication.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

class FakeNameRepository : NameRepository {

    //Ich denke hier könnte man das Backend verbinden um die Namen von den Meldeformualren zu bekommen
    private val allNames = mutableListOf(
        "HundeReg",
        "BikeReg"
    )

    override fun getAllNames(): Flow<List<String>> {
        return flowOf(allNames.toList())
    }

    override fun getNameById(id: Int): Flow<String?> {
        val name = if (id in 0 until allNames.size) {
            allNames[id]
        } else {
            null
        }
        return flowOf(name)
    }

    override suspend fun addName(name: String) {
        if (!allNames.contains(name)) {
            allNames.add(name)
        }
    }
}