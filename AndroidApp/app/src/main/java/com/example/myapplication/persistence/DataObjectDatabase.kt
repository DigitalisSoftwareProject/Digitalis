package com.example.myapplication.persistence

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import kotlinx.serialization.json.Json

import com.example.myapplication.persistence.dao.DataObjectDao
import com.example.myapplication.model.DataObject
import com.example.myapplication.model.Form
import com.example.myapplication.model.Attribute
import com.example.myapplication.model.DataValue
import com.example.myapplication.model.ValueType
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken



//Typeconvertes damit die Daten in die Datenbank geschrieben werden können (benötigt für alle datentypen die genutzt werden)
class Converters {
    private val gson = Gson()

    @TypeConverter
    fun formToString(form: Form): String = gson.toJson(form)

    @TypeConverter
    fun stringToForm(s: String): Form = gson.fromJson(s, Form::class.java)

    @TypeConverter
    fun attributeListToString(a: List<Attribute>): String = gson.toJson(a)

    @TypeConverter
    fun stringToAttributeList(s: String): List<Attribute> {
        return gson.fromJson(s, object : TypeToken<List<Attribute>>() {}.type)
    }

    @TypeConverter
    fun fromDataValueList(value: List<DataValue>): String {
        return gson.toJson(value)
    }

    @TypeConverter
    fun toDataValueList(value: String): List<DataValue> {
        return gson.fromJson(value, object : TypeToken<List<DataValue>>() {}.type)
    }
}


//definition der Datenbank
@Database(
    entities = [DataObject::class],
    version = 2,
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