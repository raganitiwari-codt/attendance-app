package com.codt.codtattendanceapp

import kotlinx.serialization.Serializable

@Serializable
data class EmployeeFace(
    val employee_id: Int,
    val profile_image_url: String
)