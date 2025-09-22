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

import com.example.myapplication.persistence.dao.DataObjectDao
import com.example.myapplication.model.DataObject
import com.example.myapplication.model.Form
import com.example.myapplication.model.Attribute
import com.example.myapplication.model.ValueType


//Typeconvertes damit die Daten in die Datenbank geschrieben werden können (benötigt für alle datentypen die genutzt werden)
class Converters {
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    @TypeConverter
    fun formToString(form: Form): String = json.encodeToString(form)

    @TypeConverter
    fun stringToForm(s: String): Form = json.decodeFromString(s)

    @TypeConverter
    fun attributeListToString(a: List<Attribute>): String = json.encodeToString(a)

    @TypeConverter
    fun stringToAttributeList(s: String): List<Attribute> = json.decodeFromString(s)

    @TypeConverter
    fun valuesToString(values: List<Pair<String, ValueType>>): String = json.encodeToString(values)

    @TypeConverter
    fun stringToValues(s: String): List<Pair<String, ValueType>> = json.decodeFromString(s)
}


//definition der Datenbank
@Database(
    entities = [DataObject::class],
    version = 1,
    exportSchema = false
)


@TypeConverters(Converters::class)
abstract class DataObjectDatabase : RoomDatabase() {
    abstract fun dataObjectDao(): DataObjectDao

    companion object {
        @Volatile
        private var INSTANCE: DataObjectDatabase? = null

        fun getDatabase(context: Context): DataObjectDatabase {
            return INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    DataObjectDatabase::class.java,
                    "dataObject_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}