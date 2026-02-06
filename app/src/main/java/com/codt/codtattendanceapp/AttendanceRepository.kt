package com.codt.codtattendanceapp

import android.os.Build
import android.util.Log
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.postgrest.query.Order
import java.text.SimpleDateFormat
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Date
import java.util.Locale
import kotlin.math.log


object AttendanceRepository {
    suspend fun insertAttendance(
    employeeId: Int,
    attendanceType: String
    ) {
        val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")

        val current = LocalDateTime.now().format(formatter)

        val log = AttendanceLog(
            employee_id = employeeId,
            attendance_time = current,
            attendance_type = attendanceType,
        )

        SupabaseClient.client
            .postgrest["attendance_logs"]
            .insert(log)
}

}

suspend fun getLatestAttendanceType(employeeId: Int): String? {
    val today = LocalDate.now()
    val startOfDay = today.atStartOfDay()
    val endOfDay = today.plusDays(1).atStartOfDay()
    Log.e("start date---------------", "$startOfDay", )
    Log.e("end date-----------------", "$endOfDay", )
    val result = SupabaseClient.client
        .postgrest["attendance_logs"]
        .select(Columns.list("attendance_type")) {
            filter {
                eq("employee_id", employeeId)
                gte("attendance_time", startOfDay.toString())
                lt("attendance_time", endOfDay.toString())
            }
            order("attendance_time", Order.DESCENDING)
            //order("attendance_log_id", Order.DESCENDING)
            limit(1)
        }
        .decodeList<AttendanceTypeOnly>()
    Log.e("start date************", "$startOfDay", )
    Log.e("end date #############", "$endOfDay", )
    return result.firstOrNull()?.attendance_type
}






