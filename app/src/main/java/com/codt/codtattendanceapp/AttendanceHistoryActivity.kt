package com.codt.codtattendanceapp

import AttendanceDateAdapter
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.google.android.material.datepicker.MaterialDatePicker
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.coroutines.launch
import kotlinx.datetime.toJavaLocalDateTime
import kotlinx.datetime.toLocalDate
import kotlinx.datetime.toLocalDateTime
import kotlinx.datetime.toLocalTime
import java.time.DayOfWeek
import java.time.Instant
import java.time.ZoneId
import kotlin.collections.filter
import kotlin.math.log


class
AttendanceHistoryActivity : AppCompatActivity() {

//    private var fullHistoryList = listOf<AttendanceUI>()
//    private var selectedDateTotalMinutes: Long = 0
    private lateinit var rvhistory: RecyclerView
   // private lateinit var attendanceDateAdapter: AttendanceDateAdapter
    private lateinit var adapter: AttendanceHistoryAdapter
    private lateinit var tvName: TextView
    private lateinit var tvId: TextView
    private lateinit var tvDepartment: TextView
    private lateinit var ivProfile: ImageView
    private lateinit var tvEmail: TextView
    private lateinit var tvBack: TextView
    private lateinit var ivLeftBack: ImageView
    private val list = mutableListOf<AttendanceUI>()
    private lateinit var selectedDate: LocalDate
    private var totalMinutes: Long = 0L
    private var empId: Int = -1
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_attendance_history)

        empId = intent.getIntExtra("employee_id", -1)
        selectedDate = intent.getStringExtra("attendance_date")
            ?.let { LocalDate.parse(it) }
            ?: run {
                finish()
                return
            }

        tvName=findViewById<TextView>(R.id.tvname)
        tvId=findViewById<TextView>(R.id.tvid)
        tvDepartment=findViewById<TextView>(R.id.tvdepartment)
        tvEmail=findViewById<TextView>(R.id.tvemail)
        ivProfile=findViewById<ImageView>(R.id.ivprofilePhoto)
        tvBack=findViewById<TextView>(R.id.tvback)
        ivLeftBack=findViewById<ImageView>(R.id.ivleftback)
        rvhistory = findViewById(R.id.rvattendancehistory)

        rvhistory.layoutManager = LinearLayoutManager(this)

        adapter = AttendanceHistoryAdapter { minutes ->
            totalMinutes = minutes
        }
        rvhistory.adapter = adapter

        loadEmployeeDetails(empId)
        loadAttendanceHistory(empId,selectedDate)

        ivLeftBack.setOnClickListener {
            finishWithResult()
        }
        tvBack.setOnClickListener {
            finishWithResult()
        }
    }
    private fun loadEmployeeDetails(empId:Int){
        lifecycleScope.launch {
            val emp= SupabaseClient.client.postgrest
                .from("employee")
                .select{
                    filter { eq("employee_id",empId) }
                }
                .decodeSingle<Employee>()
            tvName.text=emp.employeename
            tvId.text="ID ${ emp.employeeid.toString() }"
            tvDepartment.text=emp.department
            tvEmail.text=emp.email

            Glide.with(this@AttendanceHistoryActivity)
                .load(emp.profileimage)
                .into(ivProfile)
        }
    }
    private fun loadAttendanceHistory(empId: Int, date: LocalDate) {
        lifecycleScope.launch {
            val currentDate = LocalDate.parse(date.toString())
            val logs = SupabaseClient.client
                .postgrest
                .from("attendance_logs")
                .select(Columns.list("attendance_time", "attendance_type", "employee_id")) {
                    filter { eq("employee_id", empId) }
                }
                .decodeList<AttendanceDateUI>()
            Log.e("Attendance Logs-----", "${logs} ", )
            val response = logs.filter {
                Log.e("Attendance responseTemp.filter ===", "${it.attendanceDateTime.toJavaLocalDateTime()}", )
                val dateTime = LocalDateTime.parse(it.attendanceDateTime.toString())
                dateTime.date == currentDate

            }

           // if (response.isEmpty()) return@launch

            Log.e("Filtered Date===", "${response} ", )
            val (sessions, total) = AttendanceCalculator.calculateSessions(response)
            totalMinutes = total

            Log.e("Total Minutes", "${totalMinutes} ", )
            val uiSessions = sessions.map { session ->
                AttendanceDateUI(
                    attendance_time = session.checkIn.toString(),
                    employee_id = empId,
                    attendance_type = "Session",
                    checkInTime = session.checkIn.toJavaLocalDateTime().toLocalTime().toString(),
                    checkOutTime = session.checkOut?.let {
                        it.toJavaLocalDateTime()
                            .toLocalTime()
                            .toString()
                    } ?: "NA",
                    workingHours = String.format("%02d:%02d", session.minutes / 60, session.minutes % 60)
                )
            }

            Log.e("UI SESSIONS", "$uiSessions")
            adapter.submitSessions(uiSessions)
        }
    }

    private fun finishWithResult() {
        val intent = Intent().apply {
            putExtra("attendance_date", selectedDate.toString())
            putExtra("total_minutes", totalMinutes)
            putExtra("show_filter",true)
        }
        setResult(RESULT_OK, intent)
        finish()
    }
}
