package com.codt.codtattendanceapp

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.time.LocalDateTime

@Serializable
data class Employee (
    @SerialName("employee_id")
    val employeeid: Int,
    @SerialName("employee_name")
    val employeename: String,
    @SerialName("profile_image_url")
    val profileimage: String,
    @SerialName("department")
    val department: String?=null,
    @SerialName("employee_email")
    val email: String,
    val attendance_logs: List<AttendanceLog> = emptyList()

)

@Serializable
data class AllEmployee(
    @SerialName("employee_id")
    val employeeid: Int,
    @SerialName("employee_name")
    val employeename: String,
    @SerialName("profile_image_url")
    val profileimage: String,
    @SerialName("department")
    val department: String,
    @SerialName("employee_email")
    val email: String,
    @SerialName("joined_date")
    val joined_date: String,
    @SerialName("employee_status")
    val employeestatus: String
)

