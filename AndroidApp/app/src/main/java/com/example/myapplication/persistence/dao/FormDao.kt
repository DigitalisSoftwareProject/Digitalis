package com.example.myapplication.persistence.dao

import androidx.room.Dao
import androidx.room.Query
import com.example.myapplication.model.Form
import kotlinx.coroutines.flow.Flow

@Dao
interface FormDao {
    @Query("SELECT * FROM forms")
    fun findAllForms(): Flow<List<Form>>

    @Query("SELECT * FROM forms WHERE formId = :id")
    fun findFormById(id: Long): Flow<Form>

}