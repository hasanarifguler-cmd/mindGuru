package com.example.healthapp.data.model




data class User(val userid: String="", val firstName: String="", val lastName: String="", val email: String="",
                val role: String="User", val password: String="", val active: Boolean=true, val createdAt: Long= 0L
) {



}


