package com.codt.codtattendanceapp

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter


object DateTimeUtils {

        fun isToday(time: String?): Boolean {
            val date = LocalDateTime.parse(time)
                .toLocalDate()
            return date == LocalDate.now()
        }
        fun formatForUI(time: String): String {
        val formatter = DateTimeFormatter.ofPattern("hh:mm a")
        return LocalDateTime.parse(time).format(formatter)
        }
    }


