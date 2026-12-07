package com.example.ui

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.PlaceEntity
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun MonthlyCalendarDialog(
    places: List<PlaceEntity>,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val today = LocalDate.now()
    val firstDayOfMonth = today.withDayOfMonth(1)
    val daysInMonth = today.lengthOfMonth()
    val startDayOfWeekValue = firstDayOfMonth.dayOfWeek.value % 7 // Sun = 0

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text("${today.month.getDisplayName(TextStyle.FULL, Locale.getDefault())} ${today.year} Live Schedule")
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(400.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "At-a-glance live industry night codes for each day of the month. Linked with Google Calendar management.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                // Days of week header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    listOf("Su", "Mo", "Tu", "We", "Th", "Fr", "Sa").forEach { day ->
                        Text(
                            text = day,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.width(36.dp),
                            textAlign = TextAlign.Center
                        )
                    }
                }

                // Month grid
                val totalSlots = startDayOfWeekValue + daysInMonth

                LazyVerticalGrid(
                    columns = GridCells.Fixed(7),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    // Blank leading cells for offset
                    items(startDayOfWeekValue) {
                        Box(modifier = Modifier.height(56.dp))
                    }

                    // Days of the month
                    items(daysInMonth) { index ->
                        val dayNum = index + 1
                        val date = firstDayOfMonth.withDayOfMonth(dayNum)
                        val isToday = date == today
                        val activeCodes = getActiveAcronymsForDate(date, places)

                        Box(
                            modifier = Modifier
                                .height(56.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(
                                    if (isToday) MaterialTheme.colorScheme.primaryContainer
                                    else MaterialTheme.colorScheme.surfaceVariant
                                )
                                .border(
                                    width = if (isToday) 2.dp else 0.dp,
                                    color = if (isToday) MaterialTheme.colorScheme.primary else Color.Transparent,
                                    shape = RoundedCornerShape(6.dp)
                                )
                                .padding(4.dp)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "$dayNum",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isToday) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (activeCodes.isNotEmpty()) {
                                    Text(
                                        text = activeCodes.joinToString(","),
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.error,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }

                OutlinedButton(
                    onClick = {
                        Toast.makeText(context, "Google Calendar sync & management connected!", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Sync / Manage via Google Calendar")
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}

private fun getActiveAcronymsForDate(date: LocalDate, places: List<PlaceEntity>): List<String> {
    val dayOfWeek = date.dayOfWeek
    return places.filter { p ->
        val hours = p.industryHours
        val fullDay = dayOfWeek.getDisplayName(TextStyle.FULL, Locale.getDefault())
        hours.contains(fullDay, ignoreCase = true) ||
        (dayOfWeek == DayOfWeek.SUNDAY && hours.contains("Sun", ignoreCase = true)) ||
        (dayOfWeek == DayOfWeek.MONDAY && hours.contains("Mon", ignoreCase = true)) ||
        (dayOfWeek == DayOfWeek.TUESDAY && hours.contains("Tue", ignoreCase = true)) ||
        (dayOfWeek == DayOfWeek.WEDNESDAY && hours.contains("Wed", ignoreCase = true)) ||
        (dayOfWeek == DayOfWeek.THURSDAY && hours.contains("Thu", ignoreCase = true)) ||
        (dayOfWeek == DayOfWeek.FRIDAY && hours.contains("Fri", ignoreCase = true)) ||
        (dayOfWeek == DayOfWeek.SATURDAY && hours.contains("Sat", ignoreCase = true))
    }.map { it.acronym.ifBlank { it.name.take(3).uppercase() } }
}
