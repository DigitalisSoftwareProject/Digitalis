package com.example.myapplication.persistence.dao

import androidx.room.Dao
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

import com.example.myapplication.model.Object



@Dao
interface ObjectDao {
    //Definieren von Anfragen an eine Datenbank (als Funktionen)
    @Query("SELECT * FROM objects")
    fun findAllObjects(): Flow<List<Object>>

    @Query("Select * FROM objects WHERE objectId = :id")
    fun findObjectById(id: Int): Flow<Object>
}