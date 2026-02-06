package com.codt.codtattendanceapp

import android.R.attr.order
import android.util.Log
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.postgrest.query.Count
import io.github.jan.supabase.postgrest.query.Order
import io.github.jan.supabase.postgrest.query.PostgrestQueryBuilder
import io.github.jan.supabase.postgrest.result.PostgrestResult
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalTime
import kotlinx.datetime.toJavaLocalTime
import kotlinx.datetime.toLocalDate
import kotlinx.serialization.Serializable
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlin.math.log


class EmployeeRepository {

    suspend fun login(
        email: String,
        password: String
    ): Boolean {
        val admins = SupabaseClient.client
            .postgrest
            .from("employee")
            .select {
                filter { eq("employee_email", email) }
            }
            .decodeList<Admin>()
        val admin = admins.firstOrNull() ?: return false
        val hashedPassword = md5(password + admin.salt_key)
        return admin.password == hashedPassword
    }

    suspend fun getEmployeeNumber(): Int {
        val empNumber = SupabaseClient.client
            .postgrest
            .from("employee")
            .select()
            .decodeList<Admin>()
        return empNumber.size
    }

    suspend fun getPresentToday():Int{
        val logs = SupabaseClient.client
            .postgrest
            .from("attendance_logs")
            .select(Columns.raw("employee_id,attendance_time,attendance_type"))
            .decodeList<AttendanceLog>()

        val today = LocalDate.now(ZoneId.of("Asia/Kolkata"))

        return logs
            .filter { log ->
                log.attendance_time
                    ?.let {
                        LocalDateTime.parse(it)
                            .toLocalDate()
                    } == today
            }
            .map { it.employee_id }
            .distinct()
            .count()
        }

    suspend fun getEmployeeDetail(empId: Int): Employee? {
        return try {
            Log.d("SUPABASE", "Fetching employee id = $empId")
            SupabaseClient.client.postgrest
                .from("employee")
                .select {
                    filter { eq("employee_id", empId) }
                }
                .decodeSingleOrNull<Employee>()
        } catch (e: Exception) {
            Log.e("SUPABASE_ERROR", e.message ?: "Error fetching employee", e)
            null
        }
    }
    fun getCurrentDate():String{

    val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")

    val current = LocalDateTime.now().format(formatter)
    return current
}
    suspend fun getlateEntities(): Int {

        fun startOfToday(): String =
            LocalDate.now()
                .atStartOfDay(ZoneId.systemDefault())
                .toInstant()
                .toString()

        fun startOfTomorrow(): String =
            LocalDate.now()
                .plusDays(1)
                .atStartOfDay(ZoneId.systemDefault())
                .toInstant()
                .toString()

        val result = SupabaseClient.client.postgrest
            .from("attendance_logs")
            .select(Columns.list("employee_id", "attendance_time", "attendance_type")) {
                filter {
                    eq("attendance_type", "Check_In")
                    gte("attendance_time", startOfToday())
                    lt("attendance_time", startOfTomorrow())
                }
            }
            .decodeList<AttendanceLog>()

        Log.e("Result-------", "getlateEntities: ", )
        Log.e("Result========", result.toString())

        val startTime= SupabaseClient.client.postgrest
            .from("setting")
            .select(Columns.list("setting_key")){
                filter {eq("setting_id","1")
                }
            }
            .decodeSingle<SettingLog>()
        val officeStartTime = kotlinx.datetime.LocalTime.parse(
            startTime.setting_key.substringAfter("=")
        ).toJavaLocalTime()

        val lateEmployees = result
            .groupBy { it.employee_id }
            .mapNotNull { (_, logs) ->
                logs.minByOrNull {
                    LocalDateTime.parse(it.attendance_time!!)
                }
            }
            .filter {
                LocalDateTime
                    .parse(it.attendance_time!!)
                    .toLocalTime()
                    .isAfter(officeStartTime)
                    //.isAfter(java.time.LocalTime.of(10, 0))
            }

        Log.e("Late Employees", lateEmployees.toString())

        return lateEmployees.size
    }

    suspend fun getActiveEmployee():Int{
        val empNum= SupabaseClient.client
            .postgrest
            .from("employee")
            .select{
                filter {
                    eq("employee_status","Active")
                }
            }
            .decodeList<AllEmployee>()
        return empNum.size
    }
    suspend fun getDeactiveEmployee():Int{
        val empNum= SupabaseClient.client
            .postgrest
            .from("employee")
            .select{
                filter {
                    eq("employee_status","Deactive")
                }
            }
            .decodeList<AllEmployee>()
        return empNum.size
    }
    suspend fun getPendingEmployee():Int{
        val empNum= SupabaseClient.client
            .postgrest
            .from("employee")
            .select{
                filter {
                    eq("employee_status","Pending")
                }
            }
            .decodeList<AllEmployee>()
        return empNum.size
    }

}
