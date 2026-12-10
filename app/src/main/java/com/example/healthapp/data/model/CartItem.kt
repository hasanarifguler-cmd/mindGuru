package com.example.healthapp.data.model

import retrofit2.http.GET
import kotlin.reflect.KProperty

data class CartItem (var product: Product, var quantity: Int=1,
                ){
    val total : Double get()  =product.price*quantity
}


