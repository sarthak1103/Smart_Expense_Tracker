package com.smartexpensetracker.presentation.components

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/**
 * Reusable date picker component for selecting dates
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DatePickerComponent(
    selectedDate: LocalDate,
    onDateSelected: (LocalDate) -> Unit,
    modifier: Modifier = Modifier
) {
    var showDatePicker by remember { mutableStateOf(false) }
    
    // Quick date options
    val today = LocalDate.now()
    val yesterday = today.minusDays(1)
    val thisWeek = today.minusDays(7)
    
    Column(modifier = modifier) {
        // Quick date buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            QuickDateButton(
                text = "Today",
                isSelected = selectedDate == today,
                onClick = { onDateSelected(today) },
                modifier = Modifier.weight(1f)
            )
            
            QuickDateButton(
                text = "Yesterday", 
                isSelected = selectedDate == yesterday,
                onClick = { onDateSelected(yesterday) },
                modifier = Modifier.weight(1f)
            )
            
            QuickDateButton(
                text = "This Week",
                isSelected = selectedDate == thisWeek,
                onClick = { onDateSelected(thisWeek) },
                modifier = Modifier.weight(1f)
            )
        }
        
        Spacer(modifier = Modifier.height(12.dp))
        
        // Custom date picker button
        OutlinedButton(
            onClick = { showDatePicker = true },
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(
                imageVector = Icons.Default.CalendarToday,
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (selectedDate == today) {
                    "Today"
                } else if (selectedDate == yesterday) {
                    "Yesterday"
                } else {
                    selectedDate.format(DateTimeFormatter.ofPattern("MMM dd, yyyy"))
                }
            )
        }
    }
    
    // Date picker dialog (simplified for now)
    if (showDatePicker) {
        DatePickerDialog(
            selectedDate = selectedDate,
            onDateSelected = { date ->
                onDateSelected(date)
                showDatePicker = false
            },
            onDismiss = { showDatePicker = false }
        )
    }
}

@Composable
private fun QuickDateButton(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (isSelected) {
        Button(
            onClick = onClick,
            modifier = modifier
        ) {
            Text(text)
        }
    } else {
        OutlinedButton(
            onClick = onClick,
            modifier = modifier
        ) {
            Text(text)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DatePickerDialog(
    selectedDate: LocalDate,
    onDateSelected: (LocalDate) -> Unit,
    onDismiss: () -> Unit
) {
    // For now, we'll create a simple dialog with preset options
    // In a production app, you'd use the Material3 DatePicker
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Select Date") },
        text = {
            Column {
                val dates = listOf(
                    LocalDate.now() to "Today",
                    LocalDate.now().minusDays(1) to "Yesterday",
                    LocalDate.now().minusDays(2) to "2 days ago",
                    LocalDate.now().minusDays(3) to "3 days ago",
                    LocalDate.now().minusDays(7) to "1 week ago",
                    LocalDate.now().minusDays(14) to "2 weeks ago",
                    LocalDate.now().minusDays(30) to "1 month ago"
                )
                
                dates.forEach { (date, label) ->
                    TextButton(
                        onClick = { onDateSelected(date) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(label)
                            Text(
                                text = date.format(DateTimeFormatter.ofPattern("MMM dd")),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
