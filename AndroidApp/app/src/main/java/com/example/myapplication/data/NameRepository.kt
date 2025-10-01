package com.example.myapplication.data

import kotlinx.coroutines.flow.Flow

interface NameRepository {
    fun getAllNames(): Flow<List<String>>
    fun getNameById(id: Int): Flow<String?>
    suspend fun addName(name: String)
}

