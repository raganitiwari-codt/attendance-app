package com.codt.codtattendanceapp

import kotlinx.serialization.Serializable

@Serializable
data class ProfileImage (
    val employee_id: String,
    val face_embedding: List<Double>
)