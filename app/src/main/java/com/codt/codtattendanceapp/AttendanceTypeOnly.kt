package com.codt.codtattendanceapp

import kotlinx.datetime.LocalDateTime
import kotlinx.serialization.Serializable

@Serializable
data class AttendanceTypeOnly(
    val attendance_type: String
)
