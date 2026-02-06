package com.codt.codtattendanceapp

import AttendanceDateAdapter
import android.content.Intent
import android.os.Bundle
import android.view.MotionEvent
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.google.android.material.datepicker.MaterialDatePicker
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.coroutines.launch
import kotlinx.datetime.toJavaLocalDateTime
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.Duration
//import kotlinx.datetime.toJavaLocalDateTime


class AttendanceDateActivity : AppCompatActivity() {
    private var fullDateList = listOf<AttendanceDateUI>()
    private lateinit var adapter: AttendanceDateAdapter
    private lateinit var rvAttendanceDate: RecyclerView
    private lateinit var ivEmpProfile: ImageView
    private lateinit var tvEmpName: TextView
    private lateinit var tvEmpId: TextView
    private lateinit var tvEmpDepartment: TextView
    private lateinit var tvEmpEmail: TextView
    private lateinit var tvToday: TextView
    private lateinit var tvThisWeek: TextView
    private lateinit var tvThisMonth: TextView
    private lateinit var tvCustomRange: TextView
    private lateinit var cvFilterLayout: CardView
    private var selectedFilter = DateFilter.TODAY
    private lateinit var tvNoDataFound: CardView
    private var startDate: LocalDate? = null
    private var endDate: LocalDate? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_attendance_date)

        val empId = intent.getIntExtra("employee_id", -1)

        rvAttendanceDate = findViewById(R.id.rvattendancedate)
        ivEmpProfile = findViewById(R.id.ivProfilePhoto)
        tvEmpName = findViewById(R.id.tvEmpName)
        tvEmpId = findViewById(R.id.tvEmpId)
        tvEmpDepartment = findViewById(R.id.tvEmpDepartment)
        tvEmpEmail = findViewById(R.id.tvEmpEmail)
        tvNoDataFound=findViewById(R.id.tvNoData)

        tvToday=findViewById<TextView>(R.id.tvtoday)
        tvThisWeek=findViewById<TextView>(R.id.tvthisweek)
        tvThisMonth=findViewById<TextView>(R.id.tvthismonth)
        tvCustomRange=findViewById<TextView>(R.id.tvrange)

        var tvApply=findViewById<Button>(R.id.tvapply)
        var tvFilter=findViewById<CardView>(R.id.tvfilter)
        var tvFilterType=findViewById<TextView>(R.id.tvfiltertype)
        cvFilterLayout=findViewById<CardView>(R.id.cvfilterlayout)
        var tvBack=findViewById<TextView>(R.id.tvdateback)
        var ivBackArrow=findViewById<ImageView>(R.id.ivbackIcon)

        tvBack.setOnClickListener {
            finish()
        }
        ivBackArrow.setOnClickListener {
            finish()
        }

        rvAttendanceDate.layoutManager = LinearLayoutManager(this)

        adapter = AttendanceDateAdapter(emptyList()) { item ->
            val intent = Intent(
                this@AttendanceDateActivity,
                AttendanceHistoryActivity::class.java
            )
            intent.putExtra("employee_id", empId)
            intent.putExtra(
                "attendance_date",
                item.attendanceDateTime
                    .toJavaLocalDateTime()
                    .toLocalDate()
                    .toString()
            )
            historyLauncher.launch(intent)
        }

        rvAttendanceDate.adapter = adapter
        adapter.showShimmer()

        selectedFilter= DateFilter.THIS_WEEK
        highlightSelected(tvThisWeek)

        tvToday.setOnClickListener {
            selectedFilter = DateFilter.TODAY
            highlightSelected(tvToday)
            tvFilterType.text = getFilterText(selectedFilter)
        }
        tvThisWeek.setOnClickListener {
            selectedFilter= DateFilter.THIS_WEEK
            highlightSelected(tvThisWeek)
            tvFilterType.text=getFilterText(selectedFilter)
        }
        tvThisMonth.setOnClickListener {
            selectedFilter= DateFilter.THIS_MONTH
            highlightSelected(tvThisMonth)
            tvFilterType.text=getFilterText(selectedFilter)
        }
        tvCustomRange.setOnClickListener {
            selectedFilter = DateFilter.CUSTOM
            highlightSelected(tvCustomRange)
            tvFilterType.text=getFilterText(selectedFilter)
            showDateRangePicker()
        }

        tvFilter.setOnClickListener {
            if (cvFilterLayout.visibility==View.VISIBLE){
                cvFilterLayout.visibility= View.GONE
            }else{
                cvFilterLayout.visibility= View.VISIBLE
            }
        }

        tvApply.setOnTouchListener { v, event ->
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
        tvApply.setOnClickListener {

            applyDateFilter()

            cvFilterLayout.visibility = View.GONE
        }

        loadEmployeeDetails(empId)
        loadAttendanceDates(empId)
    }

    private fun loadAttendanceDates(empId: Int) {
        lifecycleScope.launch {

            val logs = SupabaseClient.client.postgrest
                .from("attendance_logs")
                .select {
                    filter { eq("employee_id", empId) }
                    order("attendance_time", Order.ASCENDING)
                }
                .decodeList<AttendanceDateUI>()

            fullDateList =
                logs.groupBy {
                    it.attendanceDateTime
                        .toJavaLocalDateTime()
                        .toLocalDate()
                }
                    .map { (_, logsForDate) ->

//                        val (_, totalMinutes) =
//                            AttendanceCalculator.calculate(logsForDate)
//
//                        val base = logsForDate.first()
//
//                        base.copy(totalWorkingMinutes = totalMinutes)
                        val (workMinutes, breakMinutes) =
                            AttendanceCalculator.calculateSummary(logsForDate)

                        val base = logsForDate.first()

                        base.copy(
                            totalWorkingMinutes = workMinutes,
                            totalBreakMinutes = breakMinutes
                        )

                    }
                    .sortedByDescending { it.attendanceDateTime }

            adapter = AttendanceDateAdapter(fullDateList) { item ->
                val intent = Intent(
                    this@AttendanceDateActivity,
                    AttendanceHistoryActivity::class.java
                )
                intent.putExtra("employee_id", empId)
                intent.putExtra(
                    "attendance_date",
                    item.attendanceDateTime
                        .toJavaLocalDateTime()
                        .toLocalDate()
                        .toString()
                )
                historyLauncher.launch(intent)
            }

            rvAttendanceDate.adapter = adapter
            applyDateFilter()
        }
    }
    private fun loadEmployeeDetails(empId: Int) {
        lifecycleScope.launch {
            val emp = SupabaseClient.client.postgrest
                .from("employee")
                .select {
                    filter { eq("employee_id", empId) }
                }
                .decodeSingle<Employee>()

            tvEmpName.text = emp.employeename
            tvEmpId.text = "ID ${emp.employeeid.toString()}"
            tvEmpDepartment.text = emp.department
            tvEmpEmail.text = emp.email

            Glide.with(this@AttendanceDateActivity)
                .load(emp.profileimage)
                .placeholder(R.drawable.blueuser)
                .into(ivEmpProfile)
        }
    }
    private fun applyDateFilter() {

        val today = LocalDate.now()

        val filtered = when (selectedFilter) {

            DateFilter.TODAY -> {
                fullDateList.filter {
                    it.attendanceDateTime.toJavaLocalDateTime().toLocalDate() == today
                }
            }

            DateFilter.THIS_WEEK -> {
                val startOfWeek = today.with(DayOfWeek.MONDAY)
                val endOfWeek = today.with(DayOfWeek.SUNDAY)

                fullDateList.filter {
                    val date = it.attendanceDateTime.toJavaLocalDateTime().toLocalDate()
                    date in startOfWeek..endOfWeek
                }
            }

            DateFilter.THIS_MONTH -> {
                val startOfMonth = today.withDayOfMonth(1)
                val endOfMonth = today.withDayOfMonth(today.lengthOfMonth())

                fullDateList.filter {
                    val date = it.attendanceDateTime.toJavaLocalDateTime().toLocalDate()
                    date in startOfMonth..endOfMonth
                }
            }

            DateFilter.CUSTOM -> {
                if (startDate == null || endDate == null) emptyList()
                else fullDateList.filter {
                    val date = it.attendanceDateTime.toJavaLocalDateTime().toLocalDate()
                    date in startDate!!..endDate!!
                }
            }
        }
        if (filtered.isEmpty()) {
            tvNoDataFound.visibility = View.VISIBLE
            rvAttendanceDate.visibility = View.GONE
        } else {
            tvNoDataFound.visibility = View.GONE
            rvAttendanceDate.visibility = View.VISIBLE
        }

        adapter.updateList(filtered)
    }
    private fun getFilterText(filter: DateFilter): String {
        return when (filter) {
            DateFilter.TODAY -> "Today"
            DateFilter.THIS_WEEK -> "This Week"
            DateFilter.THIS_MONTH -> "This Month"
            DateFilter.CUSTOM -> "Custom Range"
        }
    }


    private fun showDateRangePicker() {

        val picker = MaterialDatePicker.Builder
            .dateRangePicker()
            .setTitleText("Select Date Range")
            .build()

        picker.show(supportFragmentManager, "DATE_RANGE_PICKER")

        picker.addOnPositiveButtonClickListener { selection ->

            val startMillis = selection.first
            val endMillis = selection.second

            startDate = Instant.ofEpochMilli(startMillis)
                .atZone(ZoneId.systemDefault())
                .toLocalDate()

            endDate = Instant.ofEpochMilli(endMillis)
                .atZone(ZoneId.systemDefault())
                .toLocalDate()
        }
    }

    private fun highlightSelected(selected: TextView) {

        val all = listOf(tvToday, tvThisWeek, tvThisMonth, tvCustomRange)

        all.forEach {
            it.background = getDrawable(R.drawable.bg_filter_unselected)
            it.setTextColor(getColor(R.color.black))
        }

        selected.background = getDrawable(R.drawable.bg_filter_selected)
        selected.setTextColor(getColor(R.color.black))
    }

    private val historyLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->

            if (result.resultCode == RESULT_OK && result.data != null) {

                val date = LocalDate.parse(
                    result.data!!.getStringExtra("attendance_date")!!
                )
                val minutes = result.data!!.getLongExtra("total_minutes", 0)

                fullDateList = fullDateList.map {
                    if (it.attendanceDateTime.toJavaLocalDateTime().toLocalDate() == date) {
                        it.copy(totalWorkingMinutes = minutes)
                    } else it
                }

                adapter.updateList(fullDateList)

                val showFilter = result.data!!.getBooleanExtra("show_filter", false)
                if (showFilter) {
                    cvFilterLayout.visibility = View.VISIBLE
                    applyDateFilter()
                }
            }
        }

}
