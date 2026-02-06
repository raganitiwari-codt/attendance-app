package com.codt.codtattendanceapp

import kotlinx.datetime.LocalDateTime
import kotlinx.serialization.Serializable
import java.time.LocalDate
@Serializable
data class AttendanceUI(
    val attendance_time: String,
    val attendance_type: String,
    var checkInTime: String? = null,
    var checkOutTime: String? = null,
    var workingHours: String? = null

)
@Serializable
data class Attendance(
    val date: LocalDateTime,
    var checkInTime: String? = null,
    var checkOutTime: String? = null
)
@Serializable
data class PresentCount(
    val count: Int
)
enum class DateFilter {
    TODAY,
    THIS_WEEK,
    THIS_MONTH,
    CUSTOM
}
@Serializable
data class AttendanceTime(
    val attendance_time: String,
    //var checkin_time: String
)
