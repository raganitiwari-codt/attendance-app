package com.codt.codtattendanceapp

import kotlinx.serialization.Serializable

@Serializable
data class Admin(
    val employee_email: String,
    val password: String,
    val salt_key: String?
)