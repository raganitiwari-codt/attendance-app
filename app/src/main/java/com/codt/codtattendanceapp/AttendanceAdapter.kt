package com.codt.codtattendanceapp

import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.DiffUtil

import com.bumptech.glide.Glide

class AttendanceAdapter (
    private val onItemClick: (Employee) -> Unit
):
    ListAdapter<AttendanceWithEmployee, AttendanceAdapter.ViewHolder>(Diff()) {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val cardClick=view.findViewById<CardView>(R.id.cvClick)
        val img = view.findViewById<ImageView>(R.id.ivempprofile)
        val name = view.findViewById<TextView>(R.id.tvempname)
        val id = view.findViewById<TextView>(R.id.tvempid)
        val department=view.findViewById<TextView>(R.id.tvempdept)
        val type = view.findViewById<TextView>(R.id.tvattendancetype)
        val time = view.findViewById<TextView>(R.id.tvattendancetime)
        val ivCheckType=view.findViewById<ImageView>(R.id.ivcheck)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.attendance_item, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
       val item=getItem(position)
        val employee=item.employee

        holder.name.text = item.employee.employeename
        holder.id.text = "ID : ${item.employee.employeeid}"
        holder.department.text=item.employee.department
       // holder.type.text = item.attendance_type
        Log.e("Type<<<<<<<", "${item.attendance_type}: ")

        holder.type.text = item.attendance_type ?: "-----------"

        holder.time.text = item.attendance_time?.let {
            DateTimeUtils.formatForUI(it)
        } ?: "-----------"
        Glide.with(holder.img.context)
            .load(item.employee.profileimage)
            .placeholder(R.drawable.blueuser)
            .into(holder.img)

        if (item.attendance_type=="Check_In"){
            holder.ivCheckType.setImageResource(R.drawable.greensign)
        }else{
            holder.ivCheckType.setImageResource(R.drawable.redsign)
        }
        holder.cardClick.setOnClickListener {
            onItemClick(employee)
        }
    }

    class Diff : DiffUtil.ItemCallback<AttendanceWithEmployee>() {
        override fun areItemsTheSame(a: AttendanceWithEmployee, b: AttendanceWithEmployee) =
            a.attendance_time == b.attendance_time
        override fun areContentsTheSame(a: AttendanceWithEmployee, b: AttendanceWithEmployee) =
            a == b

    }
}
