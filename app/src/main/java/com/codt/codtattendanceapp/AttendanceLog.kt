package com.codt.codtattendanceapp

import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.toLocalDateTime
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AttendanceLog (
    val employee_id: Int,
    val attendance_time: String?,
    val attendance_type: String?=null,
    val created_at: String?=null
)
//@Serializable
//data class AttendanceDateUI(
//    @SerialName("attendance_time")
//    val attendanceDateTime: LocalDateTime,
//    val employee_id: Int,
//    val attendance_type: String?=null,
//    val totalWorkingMinutes: Long = 0L
//)

@Serializable
data class AttendanceDateUI(

    @SerialName("attendance_time")
    val attendance_time: String,

    val attendance_type: String,
    val employee_id: Int,
    val totalWorkingMinutes: Long = 0L,
    val checkInTime: String? = "00:00:00",
    val checkOutTime: String? = "00:00:00",
    val workingHours: String? = "00:00",
    val totalBreakMinutes: Long = 0L
) {
    val attendanceDateTime: LocalDateTime
        get() = attendance_time.toLocalDateTime()
}
data class Session(
    val checkIn: LocalDateTime,
    val checkOut: LocalDateTime?,
    val minutes: Long
)

@Serializable
data class SettingLog(
    val setting_key: String
)



