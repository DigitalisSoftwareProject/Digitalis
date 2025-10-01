package com.example.myapplication.model

import java.sql.Date


//not Used currently, needs to be implemented incldung Service, Repo
data class Notification (
   val notificationId: Long,
   val content: String,
   val read: Boolean,
   val creationDate: Date
)
