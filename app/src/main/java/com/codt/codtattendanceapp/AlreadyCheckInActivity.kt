package com.codt.codtattendanceapp

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.coroutines.launch
import kotlinx.datetime.toLocalDate
import kotlinx.datetime.toLocalTime
import java.text.SimpleDateFormat
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter



class AlreadyCheckInActivity: AppCompatActivity(){
    private val empRepository= EmployeeRepository()
    private lateinit var empName: TextView
    private lateinit var emp_id: TextView
    private lateinit var empProfile: ImageView
    private lateinit var checkinDate: TextView
    private lateinit var checkInTime: TextView



    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_already_check_in)

        empName=findViewById<TextView>(R.id.tvCheckedName)
        emp_id=findViewById<TextView>(R.id.tvCheckedId)
        checkInTime=findViewById<TextView>(R.id.tvcheckinTime)
        checkinDate=findViewById<TextView>(R.id.tvcheckinDate)
        var checkinSign=findViewById<ImageView>(R.id.ivCheckinImg)
        var tvCheckinMsg=findViewById<TextView>(R.id.tvCheckinStatus)
        var tvgreeting=findViewById<TextView>(R.id.tvCheckinGreeting)
        empProfile=findViewById<ImageView>(R.id.ivempImg)



        val empId=intent.getIntExtra("employee_id",-1)
        Log.e("Employee Id", "Emp ${empId}")

        if (empId == -1) {
            empName.text = "Invalid employee"
            return
        }

        lifecycleScope.launch {
            Log.d("UI", "Calling repo with empId = $empId")
            try {
                val emp = empRepository.getEmployeeDetail(empId)
                if (emp == null) {
                    Log.e("UI", "Employee not found")
                    empName.text = "Employee not found"
                    emp_id.text = empId.toString()
                    return@launch
                }
                Log.d("UI", "Employee name = ${emp.employeename}")
                checkinSign.setImageResource(R.drawable.error)
                tvCheckinMsg.text="Attendance Already Marked!"
                tvgreeting.text="Your attendance for today has been already recorded"

                Log.e("EmployeeName======", "${emp.employeename} ", )

                empName.text = emp.employeename
                emp_id.text =emp.employeeid.toString()
                Glide.with(this@AlreadyCheckInActivity)
                    .load(emp.profileimage)
                    .placeholder(R.drawable.user)
                    .into(empProfile)

            } catch (e: Exception) {
                Log.e("UI_ERROR", e.message ?: "Unknown error", e)
                //empName.text = "Error"
                //emp_id.text = empId.toString()
            }
        }

        lifecycleScope.launch {
            try {
                val empAttendance = attendanceDetails(empId)

                if (empAttendance == null) {
                    Log.e("UI", "Attendance not found")
                    checkinDate.text = "Attendance date not found"
                    checkInTime.text = "Attendance time not found"
                    return@launch
                }
                Log.e("AttendanceTime======", "${empAttendance.attendance_time}", )

               val a= LocalDateTime.parse(empAttendance.attendance_time)
                //val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
                //val dateTime = LocalDateTime.parse(empAttendance.attendance_time, formatter)
                checkinDate.text = a.toLocalDate().toString()
                checkInTime.text =a.toLocalTime().toString()

                Log.e("Checkin date-------", "${empAttendance.attendance_time.toLocalDate().toString()}", )
                Log.e("Checkin Time-------", "${empAttendance.attendance_time.toLocalTime().toString()}", )

            } catch (e: Exception) {
                Log.e("UI_ERROR", e.message ?: "Unknown error", e)
//                empName.text = "Error"
//                emp_id.text = empId.toString()
            }
        }


        Handler(Looper.getMainLooper()).postDelayed({
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }, 4000)
    }

    private suspend fun attendanceDetails(empId: Int): AttendanceTime? {
        return try {
            SupabaseClient.client
                .postgrest
                .from("attendance_logs")
                .select(Columns.list("attendance_time")) {
                    filter { eq("employee_id", empId) }
                    order("attendance_time", Order.DESCENDING)
                    limit(1)
                }
                .decodeList<AttendanceTime>()
                .firstOrNull()

        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

}