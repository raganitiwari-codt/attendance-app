package com.codt.codtattendanceapp

import kotlinx.serialization.Serializable

@Serializable
data class AttendanceWithEmployee(
    val employee: Employee,
    val attendance_time: String?,
    val attendance_type: String?

)