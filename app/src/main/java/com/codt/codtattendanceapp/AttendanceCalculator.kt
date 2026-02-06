package com.codt.codtattendanceapp

import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.toJavaLocalDateTime
import java.time.Duration

object AttendanceCalculator {

    fun calculateSummary(
        logs: List<AttendanceDateUI>
    ): Pair<Long, Long> {

        val sorted = logs.sortedBy { it.attendanceDateTime }

        var lastIn: LocalDateTime? = null
        var lastOut: LocalDateTime? = null

        var workMinutes = 0L
        var breakMinutes = 0L

        for (log in sorted) {
            when (log.attendance_type) {

                "Check_In" -> {
                    if (lastOut != null) {
                        breakMinutes += Duration.between(
                            lastOut!!.toJavaLocalDateTime(),
                            log.attendanceDateTime.toJavaLocalDateTime()
                        ).toMinutes().coerceAtLeast(0)
                    }
                    lastIn = log.attendanceDateTime
                    lastOut = null
                }

                "Check_Out" -> {
                    if (lastIn != null) {
                        workMinutes += Duration.between(
                            lastIn!!.toJavaLocalDateTime(),
                            log.attendanceDateTime.toJavaLocalDateTime()
                        ).toMinutes().coerceAtLeast(0)
                    }
                    lastOut = log.attendanceDateTime
                    lastIn = null
                }
            }
        }

        return workMinutes to breakMinutes
    }

    data class Session(
        val checkIn: LocalDateTime,
        val checkOut: LocalDateTime?,
        val minutes: Long
    )

    fun calculateSessions(
        logs: List<AttendanceDateUI>
    ): Pair<List<Session>, Long> {

        val sorted = logs.sortedBy { it.attendanceDateTime }

        val sessions = mutableListOf<Session>()
        var lastIn: LocalDateTime? = null
        var totalMinutes = 0L

        for (log in sorted) {
            when (log.attendance_type) {

                "Check_In" -> lastIn = log.attendanceDateTime

                "Check_Out" -> {
                    if (lastIn != null) {
                        val mins = Duration.between(
                            lastIn!!.toJavaLocalDateTime(),
                            log.attendanceDateTime.toJavaLocalDateTime()
                        ).toMinutes().coerceAtLeast(0)

                        sessions.add(
                            Session(lastIn!!, log.attendanceDateTime, mins)
                        )
                        totalMinutes += mins
                        lastIn = null
                    }
                }
            }
        }

        if (lastIn != null) {
            sessions.add(Session(lastIn!!, null, 0))
        }

        return sessions to totalMinutes
    }
}
