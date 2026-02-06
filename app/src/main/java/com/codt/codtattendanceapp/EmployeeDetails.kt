package com.codt.codtattendanceapp

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class EmployeeDetails(
    val employee_id: Int,
    val profile_image_url: String? = null,
    val face_embedding: String? = null
)

