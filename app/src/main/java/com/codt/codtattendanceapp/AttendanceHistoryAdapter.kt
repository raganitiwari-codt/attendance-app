package com.codt.codtattendanceapp

import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import androidx.room.util.copy
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.isoDayNumber
import kotlinx.datetime.toJavaLocalDateTime
import kotlinx.datetime.toLocalDate
import kotlinx.datetime.toLocalDateTime
import kotlinx.datetime.toLocalTime
import java.time.DayOfWeek
import java.time.Duration
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale



class AttendanceHistoryAdapter(
    private val onTotalCalculated: (Long) -> Unit
): RecyclerView.Adapter<AttendanceHistoryAdapter.VH>() {

    private val list = mutableListOf<AttendanceDateUI>()
    inner class VH(view: View) : RecyclerView.ViewHolder(view) {
        val tvDate: TextView = view.findViewById(R.id.tvdate)
        val tvDay: TextView = view.findViewById(R.id.tvday)
        val tvInType: TextView = view.findViewById(R.id.tvInType)
        val tvInTime: TextView = view.findViewById(R.id.tvInTime)
        val tvOutType: TextView = view.findViewById(R.id.tvOutType)
        val tvOutTime: TextView = view.findViewById(R.id.tvOutTime)
        val tvWorkedHour: TextView=view.findViewById(R.id.tvworkedtime)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.history_item, parent, false)
        return VH(view)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = list[position]

        val formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy")
        val dateTime = LocalDateTime.parse(item.attendanceDateTime.toString())
        holder.tvDate.text=dateTime.toJavaLocalDateTime().format(formatter)
        //holder.tvDate.text = dateTime.date.toString()
        val javaDayOfWeek: DayOfWeek = DayOfWeek.of(dateTime.dayOfWeek.isoDayNumber)
        holder.tvDay.text = javaDayOfWeek.getDisplayName(TextStyle.SHORT, Locale.ENGLISH)

        holder.tvInTime.text = item.checkInTime ?: "00:00:00"
        holder.tvOutTime.text = item.checkOutTime ?: "NA"
        holder.tvInType.text="Check-In"
        holder.tvOutType.text="Check-Out"
        holder.tvWorkedHour.text = item.workingHours ?: "00:00"

    }

    override fun getItemCount(): Int = list.size
    fun submitSessions(sessions: List<AttendanceDateUI>) {
        list.clear()
        list.addAll(sessions)

        val totalMinutes = sessions.sumOf {
            it.workingHours
                ?.split(":")
                ?.let { (h, m) -> h.toLong() * 60 + m.toLong() }
                ?: 0
        }

        onTotalCalculated(totalMinutes)
        notifyDataSetChanged()
    }
}
