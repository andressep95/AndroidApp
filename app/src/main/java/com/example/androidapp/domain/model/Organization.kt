package com.example.androidapp.domain.model

data class Organization(
    val id: Long,
    val rut: String,
    val name: String,
    val address: String,
    val phone: String,
    val email: String,
)
