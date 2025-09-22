package com.example.fitness.model


data class User(
    val userId: String ="",
    val email: String ="",
    val photoUrl: String=""
    )
data class UserData(
    val userId: String="",
    val name: String="",
    val age: Int=0,
    val weight: Float?=null, // in kg
    val height: Float?=null  // in cm
)
