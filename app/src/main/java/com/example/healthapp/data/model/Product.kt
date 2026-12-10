package com.example.healthapp.data.model

import android.system.Int64Ref
import com.google.firebase.firestore.DocumentId

data class Product( @DocumentId val id : String="", val name: String="",
                   val description: String="", var price: Double=0.0,
                   val imageBase64: String="", val stock : Int=0,val forSale : Boolean=false)

