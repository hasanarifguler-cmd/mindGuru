package com.example.healthapp.ui.navigation

import com.example.healthapp.data.model.Meal

object Routes {
    //Giriş Ekranları
    const val LOGIN = "login"
    const val REGISTER  =  "register"
    const val RESET_PASSWORD = "reset_password"
// User Ekranları
    const val TODAY =  "today"
    const val ROUTINES ="routines"
    const val MEAL  ="meal"
    const val STORE = "store"
    const val PROFILE = "profile"
    const val CART ="cart"
    const val PRODUCT_DETAIL ="product/{id}"
//Admin Ekranları
    const val ADMIN_PRODUCTS ="admin_products"
    const val ADMIN_ORDERS ="admin_order"
    const val ADMIN_USERS="admin_users"



}