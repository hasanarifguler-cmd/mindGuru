package com.example.healthapp.data.model

import com.google.firebase.firestore.DocumentId

class Order (@DocumentId val id : String="", val userId: String="", val userName: String="",
             val items:List<OrderItem> = emptyList(), val totalPrice: Double=0.0, val status: String="Beklemede",
             val createdAt: Long= 0L
)
