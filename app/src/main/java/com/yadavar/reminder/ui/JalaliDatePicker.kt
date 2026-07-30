package com.yadavar.reminder.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.yadavar.reminder.data.Task
import com.yadavar.reminder.util.JalaliCalendar

@Composable
fun JalaliDatePicker(
    selected: JalaliCalendar.Date,
    onSelected: (JalaliCalendar.Date) -> Unit,
    modifier: Modifier = Modifier
) {
    var viewYear by remember(selected.year, selected.month) { mutableStateOf(selected.year) }
    var viewMonth by remember(selected.year, selected.month) { mutableStateOf(selected.month) }

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(onClick = {
                if (viewMonth == 1) {
                    viewMonth = 12
                    viewYear--
                } else viewMonth--
            }) {
                // RTL: right arrow = previous month visually on the right
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "ماه قبل")
            }
            Text(
                "${JalaliCalendar.MONTH_NAMES[viewMonth - 1]} $viewYear",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            IconButton(onClick = {
                if (viewMonth == 12) {
                    viewMonth = 1
                    viewYear++
                } else viewMonth++
            }) {
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "ماه بعد")
            }
        }

        Spacer(Modifier.height(4.dp))

        Row(Modifier.fillMaxWidth()) {
            Task.DAY_LABELS.forEach { label ->
                Text(
                    label,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(Modifier.height(4.dp))

        val firstWeekday = JalaliCalendar.weekdayIndex(JalaliCalendar.Date(viewYear, viewMonth, 1))
        val daysCount = JalaliCalendar.daysInMonth(viewYear, viewMonth)
        val cells = firstWeekday + daysCount
        val rows = (cells + 6) / 7
        var day = 1

        repeat(rows) {
            Row(Modifier.fillMaxWidth()) {
                repeat(7) { col ->
                    val cellIndex = it * 7 + col
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                            .padding(2.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        if (cellIndex >= firstWeekday && day <= daysCount) {
                            val thisDay = day
                            val isSelected = selected.year == viewYear &&
                                selected.month == viewMonth &&
                                selected.day == thisDay
                            val today = JalaliCalendar.today()
                            val isToday = today.year == viewYear &&
                                today.month == viewMonth &&
                                today.day == thisDay
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .clip(CircleShape)
                                    .background(
                                        when {
                                            isSelected -> MaterialTheme.colorScheme.primary
                                            isToday -> MaterialTheme.colorScheme.primaryContainer
                                            else -> MaterialTheme.colorScheme.surface
                                        }
                                    )
                                    .clickable {
                                        onSelected(JalaliCalendar.Date(viewYear, viewMonth, thisDay))
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    "$thisDay",
                                    color = when {
                                        isSelected -> MaterialTheme.colorScheme.onPrimary
                                        isToday -> MaterialTheme.colorScheme.onPrimaryContainer
                                        else -> MaterialTheme.colorScheme.onSurface
                                    },
                                    fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                            day++
                        }
                    }
                }
            }
        }
    }
}
