
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.codt.codtattendanceapp.AttendanceDateUI
import com.codt.codtattendanceapp.R
import kotlinx.datetime.toJavaLocalDateTime
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

private const val VIEW_TYPE_SHIMMER = 0
private const val VIEW_TYPE_DATA = 1
class AttendanceDateAdapter(
    private var list: List<AttendanceDateUI>,
    private val onItemClick: (AttendanceDateUI) -> Unit
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {
    private var isLoading = true
    private val shimmerItemCount = 6

    inner class ShimmerViewHolder(view: View) : RecyclerView.ViewHolder(view)

    inner class VH(view: View) : RecyclerView.ViewHolder(view) {
        val cvDate: CardView = view.findViewById(R.id.cvAttendanceDate)
        val tvAttendanceDate: TextView = view.findViewById(R.id.tvDate)
        val tvAttendanceDay: TextView = view.findViewById(R.id.tvAttendanceDay)
        var tvTotalWorkingHour: TextView=view.findViewById(R.id.tvworkinghour)
        var ivTick: ImageView=view.findViewById(R.id.ivtick)
        var tvTotalBreakTime: TextView=view.findViewById(R.id.tvbreaktime)
        var ivBreakIcon: ImageView=view.findViewById(R.id.ivbreakIcon)
    }

    override fun getItemViewType(position: Int): Int {
        return if (isLoading) VIEW_TYPE_SHIMMER else VIEW_TYPE_DATA
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder{

        return if (viewType == VIEW_TYPE_SHIMMER) {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.date_item_shimmer, parent, false)
            ShimmerViewHolder(view)
        } else {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.date_item, parent, false)
            VH(view)
        }
    }
    override fun getItemCount(): Int {
        return if (isLoading) shimmerItemCount else list.size
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {

        if (holder is VH) {
            val item = list[position]
            val dateTime = item.attendanceDateTime.toJavaLocalDateTime()
            val formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy")
            holder.tvAttendanceDate.text = dateTime.toLocalDate().format(formatter)
            holder.tvAttendanceDay.text =
                dateTime.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.ENGLISH)

            val hours = item.totalWorkingMinutes / 60
            val minutes = item.totalWorkingMinutes % 60
            holder.tvTotalWorkingHour.text = String.format("%02d:%02d", hours, minutes)

            if (item.totalWorkingMinutes >= 9 * 60) {
                holder.ivTick.visibility = View.VISIBLE
                holder.ivTick.setImageResource(R.drawable.greensign)
            } else {
                holder.ivTick.visibility = View.VISIBLE
                holder.ivTick.setImageResource(R.drawable.redsign)
            }

            val breakHrs = item.totalBreakMinutes / 60
            val breakMin = item.totalBreakMinutes % 60
            holder.tvTotalBreakTime.text =
                String.format("%02d:%02d", breakHrs, breakMin)

//            if (item.totalBreakMinutes > 1 * 60) {
//                holder.ivBreakIcon.visibility = View.VISIBLE
//                holder.ivBreakIcon.setImageResource(R.drawable.redpause)
//            } else {
//                holder.ivBreakIcon.visibility = View.VISIBLE
//                holder.ivBreakIcon.setImageResource(R.drawable.greenpause)
//            }

            holder.cvDate.setOnClickListener {
                onItemClick(item)
            }
        }
    }
    fun showShimmer() {
        isLoading = true
        notifyDataSetChanged()
    }
    fun updateList(newList: List<AttendanceDateUI>) {
        isLoading=false
        list = newList
        notifyDataSetChanged()
    }

    //override fun getItemCount(): Int = list.size

}
