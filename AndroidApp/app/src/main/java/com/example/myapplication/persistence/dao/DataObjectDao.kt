package com.example.myapplication.persistence.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
import com.example.myapplication.model.DataObject
import com.example.myapplication.model.User


@Dao
interface DataObjectDao {
    //Definieren von Anfragen an die interne Datenbank (als Funktionen)
    @Query("SELECT * FROM objects WHERE state = 'oeffentlich'")
    fun findAllDataObjects(): Flow<List<DataObject>>

    @Query("Select * FROM objects WHERE dataObjectId = :id")
    fun findDataObjectById(id: Long): Flow<DataObject>

    @Query("Select * FROM objects WHERE userName = :name")
    fun findAllMyDataObjects(name: String): Flow<List<DataObject>>


    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(dataobjects: List<DataObject>)

    @Query("DELETE FROM objects")
    suspend fun deleteAll()
}