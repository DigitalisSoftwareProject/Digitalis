package com.example.myapplication.persistence.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
import com.example.myapplication.model.DataObject


@Dao
interface DataObjectDao {
    //Definieren von Anfragen an die interne Datenbank (als Funktionen)
    @Query("SELECT * FROM objects")
    fun findAllDataObjects(): Flow<List<DataObject>>

    @Query("Select * FROM objects WHERE dataObjectId = :id")
    fun findDataObjectById(id: Long): Flow<DataObject>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(dataobjects: List<DataObject>)

    @Query("DELETE FROM objects")
    suspend fun deleteAll()

    //Noch unlar ob das Sinn macht

    @Query("SELECT * FROM objects WHERE dataObjectId = :id")
    fun observeById(id: Long): Flow<DataObject?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(obj: DataObject)
}