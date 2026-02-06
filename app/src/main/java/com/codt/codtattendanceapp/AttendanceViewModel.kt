//import androidx.lifecycle.LiveData
//import androidx.lifecycle.MutableLiveData
//import androidx.lifecycle.ViewModel
//import com.codt.codtattendanceapp.AttendanceEvent
//import com.codt.codtattendanceapp.AttendanceUI
//import kotlinx.datetime.toJavaLocalDateTime
//import java.time.format.DateTimeFormatter
//import java.time.format.TextStyle
//import java.util.Locale
//
//
//class AttendanceViewModel : ViewModel() {
//
//    private val timeFormatter = DateTimeFormatter.ofPattern("hh:mm a")
//
//    private val _attendanceHistory = MutableLiveData<List<AttendanceUI>>()
//    val attendanceHistory: LiveData<List<AttendanceUI>> = _attendanceHistory
//
//    fun convertAttendance(events: List<AttendanceEvent>) {
//
//        val result = events
//            .groupBy { it.attendance_time.toJavaLocalDateTime()}
//            .map { (date, event) ->
//
//                val checkIn = event
//                    .filter { it.attendance_type == "Check_In" }
//                    .minByOrNull { it.attendance_time }
//                    ?.attendance_time
//                    ?.toJavaLocalDateTime()
//
//                val checkOut = event
//                    .filter { it.attendance_type == "Check_Out" }
//                    .maxByOrNull { it.attendance_time }
//                    ?.attendance_time
//                    ?.toJavaLocalDateTime()
//
//                AttendanceUI(
//                    date = date.toString(),
//                    day = date.dayOfWeek.getDisplayName(
//                        TextStyle.SHORT,
//                        Locale.ENGLISH
//                    ),
//                    checkInTime = checkIn?.format(timeFormatter) ?: "-----",
//                    checkOutTime = checkOut?.format(timeFormatter) ?: "-----"
//                )
//            }
//            .sortedByDescending { it.date }
//
//        _attendanceHistory.postValue(result)
//    }
//
//
//    fun setAttendanceHistory(list: List<AttendanceUI>) {
//        _attendanceHistory.postValue(list)
//    }
//}
