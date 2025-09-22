package com.example.myapplication.persistence.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Update
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow
import com.example.myapplication.model.DataObject


@Dao
interface DataObjectDao {
    //Definieren von Anfragen an die interne Datenbank (als Funktionen)
    @Query("SELECT * FROM objects")
    fun findAllDataObjects(): Flow<List<DataObject>>

    @Query("Select * FROM objects WHERE dataObjectId = :id")
    fun findDataObjectById(id: Int): Flow<DataObject>

    @Query("SELECT * FROM objects WHERE needsSyncUpdate = 1")
    suspend fun findPendingUpdates(): List<DataObject>
}