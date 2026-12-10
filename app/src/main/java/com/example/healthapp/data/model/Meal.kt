package com.example.healthapp.data.model

import androidx.annotation.StringRes
import com.google.firebase.firestore.DocumentId

data class Meal(@DocumentId  val id : String="", val type: String="", val name: String="", val calories : Int=0, val userId: String="", val date: String="", val imageUrl: String=""){}
