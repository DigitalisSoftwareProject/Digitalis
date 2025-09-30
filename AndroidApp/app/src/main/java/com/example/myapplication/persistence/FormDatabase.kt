package com.example.myapplication.persistence

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import com.example.myapplication.model.Attribute
import com.example.myapplication.model.Form
import com.example.myapplication.persistence.dao.FormDao
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

// UMBENANNT von "Convertes" zu "FormConverters" (und nutzt jetzt Gson!)
class FormConverters {
    private val gson = Gson()

    @TypeConverter
    fun attributeListToString(a: List<Attribute>): String = gson.toJson(a)

    @TypeConverter
    fun stringToAttributeList(s: String): List<Attribute> {
        return gson.fromJson(s, object : TypeToken<List<Attribute>>() {}.type)
    }
}

@Database(
    entities = [Form::class],
    version = 1,
    exportSchema = false
)

@TypeConverters(FormConverters::class)  // GEÄNDERT: Nutze FormConverters statt Converters
abstract class FormDatabase : RoomDatabase() {
    abstract fun FormDao(): FormDao

    companion object {
        @Volatile
        private var INSTANCE: FormDatabase? = null

        fun getDatabase(context: Context): FormDatabase {
            return INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    FormDatabase::class.java,
                    "form_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}