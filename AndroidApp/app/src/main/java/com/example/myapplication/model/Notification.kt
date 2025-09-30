package com.example.myapplication.model

import java.sql.Date


//not Used currently, needs to be implemented incldung Service, Repo
data class Notification (
   val notificationId: Long,
   val content: String,
   val read: Boolean,
   val creationDate: Date
){
    //Gibt die Natification zurück und ändert den Status auf read
    // Müssen wir aber noch gucken wie wir das genau machen woollen

    fun markAsRead(): Notification {
        if (this.read) {
            return this
        }
        return this.copy(read = true)
    }
}
