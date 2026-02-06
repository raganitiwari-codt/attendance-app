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
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class CheckOutActivity: AppCompatActivity() {
    private var empRepository= EmployeeRepository()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_checkout)

        var empName=findViewById<TextView>(R.id.tvempName)
        var emp_id=findViewById<TextView>(R.id.tvCheckoutId)
        var checkOutTime=findViewById<TextView>(R.id.tvcheckoutTime)
        var checkOutDate=findViewById<TextView>(R.id.tvcheckoutDate)
        var empProfile=findViewById<ImageView>(R.id.ivprofile)
        var checkoutSign=findViewById<ImageView>(R.id.ivCheckoutImg)
        var checkoutMsg=findViewById<TextView>(R.id.tvCheckoutStatus)
        var tvgreeting=findViewById<TextView>(R.id.tvCheckoutGreeting)

        val empId=intent.getIntExtra("employee_id",-1)
        Log.e("Employee Id", "Emp ${empId}")

        if (empId == -1) {
            empName.text = "Invalid employee"
            return
        }

        val now = Date()
        val timeFormat = SimpleDateFormat("hh:mm a", Locale.getDefault())
        val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())

        checkOutTime.text = timeFormat.format(now)
        checkOutDate.text = dateFormat.format(now)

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
                checkoutSign.setImageResource(R.drawable.check)
                checkoutMsg.text="Check-Out Successful"
                tvgreeting.text="Have a great day!"

                Glide.with(this@CheckOutActivity)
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