package com.codt.codtattendanceapp

import android.app.AlertDialog
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.MotionEvent
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.ImageView
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale


class DashboardActivity: AppCompatActivity() {
    private lateinit var adapter: AttendanceAdapter
    private var fullAttendanceList = listOf<AttendanceWithEmployee>()
    private var selectedDepartment = "All Departments"
    private var selectedStatus = "All Status"
    private var currentFilteredList = listOf<AttendanceWithEmployee>()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_attendance)

        var rvattendance=findViewById<RecyclerView>(R.id.rvattendance)
        var ivArrow=findViewById<ImageView>(R.id.ivarrow)
        var ivRightShieft=findViewById<ImageView>(R.id.ivrightshieft)
        var tvLogout=findViewById<TextView>(R.id.tvlogout)
        var tvApplyFilter=findViewById<Button>(R.id.tvapplyfilter)
        var cvFilter=findViewById<CardView>(R.id.cvfilter)
        var cvFilterItem=findViewById<CardView>(R.id.cvfilterItem)
        var spDepartment=findViewById<Spinner>(R.id.spdepartments)
        var spStatus=findViewById<Spinner>(R.id.spstatus)
        var tvCurrentDate=findViewById<TextView>(R.id.tvcurrentdate)
        var cvExport=findViewById<CardView>(R.id.cvexport)
        var cvAllEmployee=findViewById<CardView>(R.id.cvallemployee)

        ivRightShieft.setOnClickListener {
            startActivity(Intent(this, TotalEmployeeActivity::class.java))
        }
        cvAllEmployee.setOnClickListener {
            startActivity(Intent(this, TotalEmployeeActivity::class.java))
        }

        cvExport.setOnClickListener {
            if (currentFilteredList.isEmpty()) {
                Toast.makeText(this, "No data to export", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            AlertDialog.Builder(this)
                .setTitle("Confirm Export")
                .setMessage("Are you sure you want to download?")
                .setPositiveButton("Confirm") { dialog, _ ->
                    dialog.dismiss()
                    Toast.makeText(this, "Downloading...", Toast.LENGTH_SHORT).show()
                    exportAttendanceToCSV(currentFilteredList)
                }
                .setNegativeButton("Cancle") { dialog, _ ->
                    dialog.dismiss()
                }
                .show()
        }

        val today = LocalDate.now()
        val formatter = DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.ENGLISH)
        val formattedDate = today.format(formatter)
        val dayOfWeek = today.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.ENGLISH)
        tvCurrentDate.text="$dayOfWeek  $formattedDate"

        val departmentItem=arrayListOf("All Departments","Human Resource","Software Engineer","Web Developer","Android Developer","Quality Assurance","Designer")
        val departmentAdapter= ArrayAdapter(this,android.R.layout.simple_spinner_item,departmentItem)
        departmentAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spDepartment.adapter=departmentAdapter
        spDepartment.onItemSelectedListener=object : AdapterView.OnItemSelectedListener{
            override fun onItemSelected(
                parent: AdapterView<*>?,
                view: View?,
                position: Int,
                id: Long
            ) {
                selectedDepartment=departmentItem[position]
                Log.e("Selected Department", "${selectedDepartment}", )
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
        val statusItem=arrayListOf("All Status","Present","Absent","Late")
        val statusAdapter= ArrayAdapter(this,android.R.layout.simple_spinner_item,statusItem)
        statusAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spStatus.adapter=statusAdapter
        spStatus.onItemSelectedListener=object : AdapterView.OnItemSelectedListener{
            override fun onItemSelected(
                parent: AdapterView<*>?,
                view: View?,
                position: Int,
                id: Long
            ) {
                selectedStatus=statusItem[position]
                Log.e("Selected Department", "${selectedStatus}", )
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }


        cvFilter.setOnClickListener {
            if (cvFilterItem.visibility== View.VISIBLE){
                cvFilterItem.visibility= View.GONE
            }else{
                cvFilterItem.visibility= View.VISIBLE
            }
        }
        tvApplyFilter.setOnTouchListener { v, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    v.scaleX = 0.95f
                    v.scaleY = 0.95f
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    v.scaleX = 1f
                    v.scaleY = 1f
                }
            }
            false
        }
        tvApplyFilter.setOnClickListener {
            val filteredList = fullAttendanceList.filter { item ->

                val departmentMatch =
                    selectedDepartment == "All Departments" ||
                            item.employee.department
                                ?.trim()
                                ?.equals(selectedDepartment, ignoreCase = true) == true

                val itemStatus = getStatus(item)

                val statusMatch =
                    selectedStatus == "All Status" ||
                            itemStatus == selectedStatus

                departmentMatch && statusMatch
            }

            adapter.submitList(filteredList)
            currentFilteredList = filteredList
            cvFilterItem.visibility = View.GONE

        }

        adapter= AttendanceAdapter{ employee ->
            val intent = Intent(this, AttendanceDateActivity::class.java)
            intent.putExtra("employee_id", employee.employeeid)
            startActivity(intent)
        }
        rvattendance.layoutManager= LinearLayoutManager(this)
        rvattendance.adapter=adapter


        val repository= EmployeeRepository()
        val allEmp=findViewById<TextView>(R.id.tvallemp)
        val totalPresent=findViewById<TextView>(R.id.tvpresenttoday)
        val totalAbsent=findViewById<TextView>(R.id.tvabsentemp)
        val lateEntities=findViewById<TextView>(R.id.tvlateclock)

        lifecycleScope.launch {
            val count = withContext(Dispatchers.IO) {
                repository.getEmployeeNumber()
            }
            allEmp.text = count.toString()
        }

        lifecycleScope.launch {
            val count = withContext(Dispatchers.IO) {
                repository.getPresentToday()
            }
            totalPresent.text = count.toString()
            Log.e("Total Present Today ==========", "${count.toString()} ", )
        }

        lifecycleScope.launch {
            val count = withContext(Dispatchers.IO) {
                repository.getlateEntities()
            }
            lateEntities.text = count.toString()
            Log.e("Total late Entries Today ==========", "${count.toString()} ", )
        }

        lifecycleScope.launch {
            val allemp = withContext(Dispatchers.IO) {
                repository.getEmployeeNumber()
            }
            val present=withContext(Dispatchers.IO){
                repository.getPresentToday()
            }
            totalAbsent.text=(allemp - present).toString()
            Log.e("Total Absent====", "${totalAbsent} ", )
        }

        lifecycleScope.launch {
            fullAttendanceList = getAttendanceForToday()
            currentFilteredList = fullAttendanceList
            adapter.submitList(fullAttendanceList)
        }

        ivArrow.setOnClickListener {
           logoutUser()
        }
        tvLogout.setOnClickListener {
           logoutUser()
        }

    }
    suspend fun getAttendanceForToday(): List<AttendanceWithEmployee> {

        val employees = SupabaseClient.client
            .postgrest["employee"]
            .select()
            .decodeList<Employee>()

        val todayAttendance = SupabaseClient.client
            .postgrest["attendance_logs"]
            .select()
            .decodeList<AttendanceLog>()
            .filter {
                DateTimeUtils.isToday(it.attendance_time)
            }

        val latestAttendanceMap = todayAttendance
            .groupBy { it.employee_id }
            .mapValues { entry ->
                entry.value.maxByOrNull {
                    java.time.LocalDateTime.parse(it.attendance_time)
                }
            }

        return employees.map { emp ->
            val attendance = latestAttendanceMap[emp.employeeid]
            AttendanceWithEmployee(
                employee = emp,
                attendance_time = attendance?.attendance_time,
                attendance_type = attendance?.attendance_type
            )
        }
    }
    private fun getStatus(item: AttendanceWithEmployee): String {
        return when {
            item.attendance_time == null -> "Absent"
            item.attendance_type?.equals("LATE", ignoreCase = true) == true -> "Late"
            else -> "Present"
        }
    }
    private fun exportAttendanceToCSV(attendanceList: List<AttendanceWithEmployee>) {
        if (attendanceList.isEmpty()) {
            Toast.makeText(this, "No attendance data to export", Toast.LENGTH_SHORT).show()
            return
        }
        val csvHeader = "Employee ID,Name,Department,Attendance Status,Time\n"
        val csvBody = attendanceList.joinToString("\n") { item ->
            val emp = item.employee
            val status = getStatus(item)
            val time = item.attendance_time?.toString() ?: ""
            "${emp.employeeid},${emp.employeename},${emp.department},$status,$time"
        }
        val csvContent = csvHeader + csvBody

        val fileName = "Attendance_${SimpleDateFormat("yyyyMMdd", Locale.getDefault()).format(System.currentTimeMillis())}.csv"

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
            val resolver = contentResolver
            val contentValues = android.content.ContentValues().apply {
                put(android.provider.MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                put(android.provider.MediaStore.MediaColumns.MIME_TYPE, "text/csv")
                put(android.provider.MediaStore.MediaColumns.RELATIVE_PATH, "Download")
            }

            val uri: Uri? = resolver.insert(android.provider.MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues)
            if (uri != null) {
                resolver.openOutputStream(uri)?.use { it.write(csvContent.toByteArray()) }
                Toast.makeText(this, "$fileName Downloaded", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Downloading Failed", Toast.LENGTH_SHORT).show()
            }

        } else {
            val downloadsFolder = android.os.Environment.getExternalStoragePublicDirectory(android.os.Environment.DIRECTORY_DOWNLOADS)
            val file = java.io.File(downloadsFolder, fileName)
            java.io.FileOutputStream(file).use { it.write(csvContent.toByteArray()) }
            Toast.makeText(this, "$fileName Downloaded", Toast.LENGTH_SHORT).show()
        }
    }
    private fun logoutUser() {

        val prefs = getSharedPreferences("USER_SESSION", MODE_PRIVATE)
        prefs.edit().clear().apply()

        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)

        finish()
    }
}