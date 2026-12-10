package com.example.healthapp.data.model

import java.sql.Time
import com.google.firebase.firestore.DocumentId
data class Routine (
    @DocumentId
   val id: String="",
    val userId: String="",
    val title: String="",
    val category: String="general",
    val reminderTime: String="",
    val completedDates: List<String> =emptyList()
)
