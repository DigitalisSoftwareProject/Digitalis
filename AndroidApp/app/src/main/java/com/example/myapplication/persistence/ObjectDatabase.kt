package com.example.myapplication.persistence

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import kotlinx.serialization.json.Json

import kotlinx.serialization.encodeToString
import kotlinx.serialization.decodeFromString

import com.example.myapplication.persistence.dao.ObjectDao
import com.example.myapplication.model.Form
import com.example.myapplication.model.Attribute

@Database(entities = [Object::class], version = 1, exportSchema = true)
@TypeConverters(Converters::class)
abstract class ObjectDatabase : RoomDatabase() {
    abstract fun objectDao(): ObjectDao

    companion object {
        private var INSTANCE: ObjectDatabase? = null

        fun getDatabase(context: Context): ObjectDatabase {
            return INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(context, ObjectDatabase::class.java, "object_database")
                    .build()
                    .also { INSTANCE = it }

            }
        }
    }
}

class Converters {
    private val json = Json { ignoreUnknownKeys = true }

    //Converter von Form zu String und umgekehrt
    @TypeConverter
    fun formToString(form: Form): String = json.encodeToString(form)
    @TypeConverter
    fun stringToForm(s: String): Form = json.decodeFromString(s)


    //Converter von Attributes zu String und umgekehrt
    @TypeConverter
    fun attributeToString(a: List<Attribute>): String = json.encodeToString(a)
    @TypeConverter
    fun stringToAttribute(s: String): List<Attribute> = json.decodeFromString(s)

    //Converter von valueToString
    @TypeConverter
    fun valuesToString(values: List<Pair<String, Any>>): String = json.encodeToString(values)
    @TypeConverter
    fun stringToValues(s: String): List<Pair<String, Any>> = json.decodeFromString(s)

}