package com.codt.codtattendanceapp

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.google.android.material.imageview.ShapeableImageView
import kotlinx.datetime.toJavaLocalDate
import kotlinx.datetime.toJavaLocalDateTime
import kotlinx.datetime.toLocalDate
import kotlinx.datetime.toLocalDateTime
import java.time.format.DateTimeFormatter

class TotalEmployeeAdapter (
    private val list: MutableList<AllEmployee>
) : RecyclerView.Adapter<TotalEmployeeAdapter.TE>() {

    inner class TE(view: View) : RecyclerView.ViewHolder(view) {
        val ivProfile: ShapeableImageView = view.findViewById(R.id.ivshowProfile)
        val tvName: TextView = view.findViewById(R.id.tvshowName)
        val tvId: TextView = view.findViewById(R.id.tvshowId)
        val tvStatus: TextView = view.findViewById(R.id.tvshowstatus)
        val tvDept: TextView = view.findViewById(R.id.tvshowDepartment)
        val tvEmail: TextView = view.findViewById(R.id.tvshowEmail)
        val tvJoined: TextView = view.findViewById(R.id.tvshowjoineddate)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TE {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.employee_item, parent, false)
        return TE(view)
    }

    override fun onBindViewHolder(holder: TE, position: Int) {
        val emp=list[position]

        Glide.with(holder.ivProfile.context)
            .load(emp.profileimage)
            .placeholder(R.drawable.blueuser)
            .into(holder.ivProfile)

        holder.tvName.text=emp.employeename
        holder.tvId.text="ID : ${ emp.employeeid.toString() }"
        holder.tvStatus.text=emp.employeestatus
        holder.tvDept.text=emp.department
        holder.tvEmail.text=emp.email
        val formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy")
        holder.tvJoined.text = emp.joined_date.toLocalDate().toJavaLocalDate().format(formatter)

        if (emp.employeestatus=="Active"){
            holder.tvStatus.text = "Active"
            holder.tvStatus.setBackgroundResource(R.drawable.bg_active)
        }else if (emp.employeestatus=="Pending"){
            holder.tvStatus.text = "Pending"
            holder.tvStatus.setBackgroundResource(R.drawable.bg_pending)
        }else{
            holder.tvStatus.text = "Deactive"
            holder.tvStatus.setBackgroundResource(R.drawable.bg_deactive)
        }
    }
    override fun getItemCount(): Int = list.size
    fun updateData(newList: List<AllEmployee>){
        list.clear()
        list.addAll(newList)
        notifyDataSetChanged()
    }
}