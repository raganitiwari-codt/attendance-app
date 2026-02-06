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
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class CheckInActivity: AppCompatActivity(){
    private val empRepository= EmployeeRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_checkin)

        var empName=findViewById<TextView>(R.id.tvCheckedName)
        var emp_id=findViewById<TextView>(R.id.tvCheckedId)
        var checkInTime=findViewById<TextView>(R.id.tvcheckinTime)
        var checkinDate=findViewById<TextView>(R.id.tvcheckinDate)
        var checkinSign=findViewById<ImageView>(R.id.ivCheckinImg)
        var tvCheckinMsg=findViewById<TextView>(R.id.tvCheckinStatus)
        var tvgreeting=findViewById<TextView>(R.id.tvCheckinGreeting)
        var empProfile=findViewById<ImageView>(R.id.ivempImg)



        val empId=intent.getIntExtra("employee_id",-1)
        Log.e("Employee Id", "Emp ${empId}")

        if (empId == -1) {
            empName.text = "Invalid employee"
            return
        }

        val now = Date()
        val timeFormat = SimpleDateFormat("hh:mm a", Locale.getDefault())
        val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())

        checkInTime.text = timeFormat.format(now)
        checkinDate.text = dateFormat.format(now)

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
                checkinSign.setImageResource(R.drawable.check)
                tvCheckinMsg.text="Check-In Successful"
                tvgreeting.text="Welcome Back!"

                Glide.with(this@CheckInActivity)
                    .load(emp.profileimage)
                    .placeholder(R.drawable.user)
                    .into(empProfile)

                empName.text = emp.employeename
                emp_id.text =emp.employeeid.toString()

            } catch (e: Exception) {
                Log.e("UI_ERROR", e.message ?: "Unknown error", e)
                empName.text = "Error"
                emp_id.text = empId.toString()
            }
        }

        Handler(Looper.getMainLooper()).postDelayed({
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }, 3000)
    }

}