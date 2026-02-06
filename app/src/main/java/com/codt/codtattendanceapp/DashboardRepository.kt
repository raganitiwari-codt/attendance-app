//package com.codt.codtattendanceapp
//
//import io.github.jan.supabase.postgrest.postgrest
//import io.github.jan.supabase.postgrest.query.Columns
//import java.nio.file.Files.list
//
//object DashboardRepository {
//
//        val list= SupabaseClient.client
//            .postgrest["attendance_logs"]
//            .select(
//                Columns.raw(
//                    """
//                attendance_time,
//                attendance_type,
//                employee:employee_id (
//                    employee_id,
//                    employee_name,
//                    profile_image_url,
//                    department
//                )
//                """
//                )
//            )
//            .decodeList<AttendanceWithEmployee>()
//
//    val todayList = list.filter {
//        DateTimeUtils.isToday(it.attendance_time)
//    }
//
//}
