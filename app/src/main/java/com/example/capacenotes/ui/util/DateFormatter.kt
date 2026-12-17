package com.example.capacenotes.ui.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object DateFormatter {

    fun formatShortDate(timestamp: Long): String {
        val formatter = SimpleDateFormat("MMM dd", Locale.getDefault())
        return formatter.format(Date(timestamp))
    }

    fun formatEditedTimestamp(timestamp: Long): String {
        val datePart = SimpleDateFormat("MMM d, yyyy", Locale.getDefault()).format(Date(timestamp))
        val timePart = SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date(timestamp))
        return "Edited $datePart • $timePart"
    }
}
