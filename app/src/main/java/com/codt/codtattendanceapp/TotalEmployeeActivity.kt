package com.codt.codtattendanceapp

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.CheckBox
import android.widget.CompoundButton
import android.widget.ImageView
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Columns
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext



class TotalEmployeeActivity: AppCompatActivity() {
    private lateinit var adapter: TotalEmployeeAdapter
    private lateinit var cbActive: RadioButton
    private lateinit var cbDeactive: RadioButton
    private lateinit var cbPending: RadioButton
    private lateinit var cbAll: RadioButton
    private lateinit var rgStatus: RadioGroup
    private val allEmployeeList = mutableListOf<AllEmployee>()
    private val filteredList = mutableListOf<AllEmployee>()
    private lateinit var rvEmployee: RecyclerView
    private lateinit var tvActiveEmp: TextView
    private lateinit var tvAllEmp: TextView
    private lateinit var tvPendingEmp: TextView
    private lateinit var tvDeactiveEmp: TextView
    private lateinit var ivBackIcon: ImageView
    private lateinit var tvEmpty: TextView
    private lateinit var repository: EmployeeRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_total_employees)

        rvEmployee=findViewById(R.id.rvallemp)
        rgStatus=findViewById(R.id.rgStatus)
        cbAll=findViewById(R.id.cball)
        cbActive=findViewById(R.id.cbactive)
        cbDeactive=findViewById(R.id.cbdeactive)
        cbPending=findViewById(R.id.cbpending)
        ivBackIcon=findViewById(R.id.ivbackIcon)
        tvAllEmp=findViewById(R.id.tvallemp)
        tvActiveEmp=findViewById(R.id.tvactiveemp)
        tvPendingEmp=findViewById(R.id.tvpendingemp)
        tvDeactiveEmp=findViewById(R.id.tvdeactiveemp)
        tvEmpty=findViewById(R.id.tvempty)

        cbAll.buttonTintList =
            ContextCompat.getColorStateList(this, R.color.bg_radio_button)

        cbActive.buttonTintList =
            ContextCompat.getColorStateList(this, R.color.bg_radio_button)

        cbPending.buttonTintList =
            ContextCompat.getColorStateList(this, R.color.bg_radio_button)

        cbDeactive.buttonTintList =
            ContextCompat.getColorStateList(this, R.color.bg_radio_button)

        cbAll.isChecked = true
        rgStatus.setOnCheckedChangeListener { _, checkedId ->

            filteredList.clear()

            when (checkedId) {

                R.id.cball -> {
                    filteredList.addAll(allEmployeeList)
                }

                R.id.cbactive -> {
                    filteredList.addAll(
                        allEmployeeList.filter {
                            it.employeestatus.equals("Active", true)
                        }
                    )
                }

                R.id.cbpending -> {
                    filteredList.addAll(
                        allEmployeeList.filter {
                            it.employeestatus.equals("Pending", true)
                        }
                    )
                }

                R.id.cbdeactive -> {
                    filteredList.addAll(
                        allEmployeeList.filter {
                            it.employeestatus.equals("Deactive", true)
                        }
                    )
                }
            }

            adapter.notifyDataSetChanged()
            if (filteredList.isEmpty()) {
                rvEmployee.visibility = View.GONE
                tvEmpty.visibility = View.VISIBLE

                tvEmpty.text = when (checkedId) {
                    R.id.cbactive -> "No active employees found"
                    R.id.cbpending -> "No pending employees found"
                    R.id.cbdeactive -> "No deactive employees found"
                    else -> "No employees found"
                }

            } else {
                rvEmployee.visibility = View.VISIBLE
                tvEmpty.visibility = View.GONE
            }
        }

        repository= EmployeeRepository()

        lifecycleScope.launch {
            val allCount =  withContext(Dispatchers.IO){
                repository.getEmployeeNumber()
            }
            tvAllEmp.text = allCount.toString()
            Log.e("Total Registered Employees ===", "${allCount.toString()}", )
        }
        lifecycleScope.launch {
            val activeCount =  withContext(Dispatchers.IO){
                repository.getActiveEmployee()
            }
            tvActiveEmp.text = activeCount.toString()
            Log.e("Active Employee====", "${activeCount.toString()} ", )
        }
        lifecycleScope.launch {
            val pendingCount =  withContext(Dispatchers.IO){
                repository.getPendingEmployee()
            }
            tvPendingEmp.text = pendingCount.toString()
            Log.e("Pending Employees ===", "${pendingCount.toString()}", )
        }
        lifecycleScope.launch {
            val deactiveCount =  withContext(Dispatchers.IO){
                repository.getDeactiveEmployee()
            }
            tvDeactiveEmp.text = deactiveCount.toString()
            Log.e("Deactive Employee====", "${deactiveCount.toString()} ", )
        }

        rvEmployee.layoutManager= LinearLayoutManager(this)

        adapter= TotalEmployeeAdapter(filteredList)
        rvEmployee.adapter=adapter
        fetchAllEmployees()

        ivBackIcon.setOnClickListener {
            finish()
        }
    }

    private fun fetchAllEmployees(){
        lifecycleScope.launch {
            try {
                var allEmp= SupabaseClient.client.postgrest
                    .from("employee")
                    .select{ Columns.list("employee_name","employee_id","profile_image_url","department","employee_email","employee_status","joined_date") }
                    .decodeList<AllEmployee>()

                allEmployeeList.clear()
                allEmployeeList.addAll(allEmp)

                filteredList.clear()
                filteredList.addAll(allEmployeeList)
                adapter.notifyDataSetChanged()
            }catch (e: Exception){
                e.printStackTrace()
            }
        }
    }


}