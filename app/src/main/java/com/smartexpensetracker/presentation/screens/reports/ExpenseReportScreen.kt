package com.smartexpensetracker.presentation.screens.reports

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.smartexpensetracker.presentation.components.charts.BarChart
import com.smartexpensetracker.presentation.components.charts.PieChart
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/**
 * Expense Report Screen - Analytics and insights dashboard
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpenseReportScreen(
    modifier: Modifier = Modifier,
    viewModel: ExpenseReportViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(scrollState),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Date Range Selector
        DateRangeSelector(
            selectedStartDate = uiState.selectedStartDate,
            selectedEndDate = uiState.selectedEndDate,
            onDateRangeSelected = viewModel::updateDateRange,
            onPredefinedRangeSelected = viewModel::setPredefinedRange,
            modifier = Modifier.fillMaxWidth()
        )

        // Summary Cards
        if (!uiState.isLoading && uiState.hasData()) {
            SummaryCards(
                totalExpenses = uiState.totalExpenses,
                totalCount = uiState.totalCount,
                averageDailySpend = uiState.averageDailySpend,
                topCategory = uiState.topCategory?.displayName ?: "N/A",
                modifier = Modifier.fillMaxWidth()
            )
        }

        // Charts Section
        when {
            uiState.isLoading -> {
                LoadingState(modifier = Modifier.fillMaxWidth())
            }
            !uiState.hasData() -> {
                EmptyReportState(modifier = Modifier.fillMaxWidth())
            }
            else -> {
                // Daily Trends Chart
                BarChart(
                    data = uiState.dailyTotals,
                    modifier = Modifier.fillMaxWidth()
                )

                // Category Breakdown Chart
                PieChart(
                    data = uiState.categoryTotals,
                    modifier = Modifier.fillMaxWidth()
                )

                // Export Section
                ExportSection(
                    isExporting = uiState.isExporting,
                    onExportPdf = viewModel::exportToPdf,
                    onExportCsv = viewModel::exportToCsv,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }

    // Success message
    if (uiState.exportSuccess) {
        LaunchedEffect(uiState.exportSuccess) {
            // In a real app, you'd show a snackbar here
        }
    }

    // Error handling
    uiState.error?.let { error ->
        LaunchedEffect(error) {
            // In a real app, you'd show a snackbar here
            viewModel.dismissError()
        }
    }
}

@Composable
private fun DateRangeSelector(
    selectedStartDate: LocalDate,
    selectedEndDate: LocalDate,
    onDateRangeSelected: (LocalDate, LocalDate) -> Unit,
    onPredefinedRangeSelected: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "Report Period",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Current date range display
            Text(
                text = "${selectedStartDate.format(DateTimeFormatter.ofPattern("MMM dd"))} - ${selectedEndDate.format(DateTimeFormatter.ofPattern("MMM dd, yyyy"))}",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Quick range buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                QuickRangeButton(
                    text = "7 Days",
                    isSelected = selectedEndDate.minusDays(6) == selectedStartDate,
                    onClick = { onPredefinedRangeSelected(7) },
                    modifier = Modifier.weight(1f)
                )

                QuickRangeButton(
                    text = "30 Days",
                    isSelected = selectedEndDate.minusDays(29) == selectedStartDate,
                    onClick = { onPredefinedRangeSelected(30) },
                    modifier = Modifier.weight(1f)
                )

                QuickRangeButton(
                    text = "90 Days",
                    isSelected = selectedEndDate.minusDays(89) == selectedStartDate,
                    onClick = { onPredefinedRangeSelected(90) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun QuickRangeButton(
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

@Composable
private fun SummaryCards(
    totalExpenses: Double,
    totalCount: Int,
    averageDailySpend: Double,
    topCategory: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        SummaryCard(
            title = "Total Spent",
            value = "₹${String.format("%.2f", totalExpenses)}",
            icon = "💰",
            modifier = Modifier.weight(1f)
        )

        SummaryCard(
            title = "Expenses",
            value = totalCount.toString(),
            icon = "📝",
            modifier = Modifier.weight(1f)
        )
    }

    Spacer(modifier = Modifier.height(8.dp))

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        SummaryCard(
            title = "Daily Average",
            value = "₹${String.format("%.2f", averageDailySpend)}",
            icon = "📊",
            modifier = Modifier.weight(1f)
        )

        SummaryCard(
            title = "Top Category",
            value = topCategory,
            icon = "🏆",
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun SummaryCard(
    title: String,
    value: String,
    icon: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
        )
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = icon,
                style = MaterialTheme.typography.headlineSmall
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center
            )
            Text(
                text = title,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun ExportSection(
    isExporting: Boolean,
    onExportPdf: () -> Unit,
    onExportCsv: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "Export Options",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = onExportPdf,
                    enabled = !isExporting,
                    modifier = Modifier.weight(1f)
                ) {
                    if (isExporting) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.PictureAsPdf,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("PDF")
                }

                OutlinedButton(
                    onClick = onExportCsv,
                    enabled = !isExporting,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.TableChart,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("CSV")
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Export report data for external analysis",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun LoadingState(modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                CircularProgressIndicator()
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Generating report...",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun EmptyReportState(modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "📈",
                    style = MaterialTheme.typography.displayMedium
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "No data for selected period",
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Try selecting a different date range or add some expenses",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
