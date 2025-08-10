package com.smartexpensetracker.presentation.screens.entry

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.smartexpensetracker.domain.entities.ExpenseCategory
import com.smartexpensetracker.presentation.components.CategoryDropdown
import com.smartexpensetracker.presentation.components.LoadingButton

/**
 * Expense Entry Screen - Main screen for adding new expenses
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpenseEntryScreen(
    modifier: Modifier = Modifier,
    viewModel: ExpenseEntryViewModel = hiltViewModel()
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
        // Total Spent Today Card
        TotalSpentTodayCard(
            totalAmount = uiState.totalSpentToday,
            modifier = Modifier.fillMaxWidth()
        )

        // Form Fields
        ExpenseEntryForm(
            uiState = uiState,
            onTitleChange = viewModel::updateTitle,
            onAmountChange = viewModel::updateAmount,
            onCategoryChange = viewModel::updateCategory,
            onNotesChange = viewModel::updateNotes,
            onReceiptImageChange = viewModel::updateReceiptImage,
            modifier = Modifier.fillMaxWidth()
        )

        // Submit Button
        LoadingButton(
            onClick = viewModel::submitExpense,
            isLoading = uiState.isLoading,
            enabled = !uiState.isLoading,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
        ) {
            Text("Add Expense")
        }

        // Error Message
        uiState.errors.generalError?.let { error ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
            ) {
                Text(
                    text = error,
                    modifier = Modifier.padding(16.dp),
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        // Success Message with Animation
        AnimatedVisibility(
            visible = uiState.showSuccessMessage,
            enter = scaleIn(animationSpec = tween(300)) + fadeIn(),
            exit = scaleOut(animationSpec = tween(300)) + fadeOut()
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF4CAF50))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Expense added successfully!",
                        color = Color.White,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Composable
private fun TotalSpentTodayCard(
    totalAmount: Double,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Total Spent Today",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "₹${String.format("%.2f", totalAmount)}",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ExpenseEntryForm(
    uiState: com.smartexpensetracker.presentation.states.ExpenseEntryUiState,
    onTitleChange: (String) -> Unit,
    onAmountChange: (String) -> Unit,
    onCategoryChange: (ExpenseCategory) -> Unit,
    onNotesChange: (String) -> Unit,
    onReceiptImageChange: (String?) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Title Field
        OutlinedTextField(
            value = uiState.title,
            onValueChange = onTitleChange,
            label = { Text("Title *") },
            placeholder = { Text("Enter expense title") },
            modifier = Modifier.fillMaxWidth(),
            isError = uiState.errors.titleError != null,
            supportingText = {
                uiState.errors.titleError?.let { error ->
                    Text(
                        text = error,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            singleLine = true
        )

        // Amount Field
        OutlinedTextField(
            value = uiState.amount,
            onValueChange = onAmountChange,
            label = { Text("Amount (₹) *") },
            placeholder = { Text("0.00") },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            isError = uiState.errors.amountError != null,
            supportingText = {
                uiState.errors.amountError?.let { error ->
                    Text(
                        text = error,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            singleLine = true,
            leadingIcon = {
                Text(
                    text = "₹",
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(start = 12.dp)
                )
            }
        )

        // Category Dropdown
        CategoryDropdown(
            selectedCategory = uiState.selectedCategory,
            onCategorySelected = onCategoryChange,
            modifier = Modifier.fillMaxWidth()
        )

        // Notes Field
        OutlinedTextField(
            value = uiState.notes,
            onValueChange = onNotesChange,
            label = { Text("Notes (Optional)") },
            placeholder = { Text("Add any additional notes...") },
            modifier = Modifier.fillMaxWidth(),
            maxLines = 3,
            isError = uiState.errors.notesError != null,
            supportingText = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    uiState.errors.notesError?.let { error ->
                        Text(
                            text = error,
                            color = MaterialTheme.colorScheme.error
                        )
                    } ?: Spacer(modifier = Modifier.width(1.dp))
                    
                    Text(
                        text = "${uiState.notes.length}/100",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        )

        // Receipt Image Section
        ReceiptImageSection(
            imagePath = uiState.receiptImagePath,
            onImageSelected = onReceiptImageChange,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun ReceiptImageSection(
    imagePath: String?,
    onImageSelected: (String?) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            text = "Receipt Image (Optional)",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        OutlinedButton(
            onClick = { 
                // TODO: Implement image picker
                // For now, just simulate image selection
                onImageSelected(if (imagePath == null) "mock_receipt_path" else null)
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(
                imageVector = Icons.Default.PhotoCamera,
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (imagePath == null) "Add Receipt Photo" else "Remove Receipt Photo"
            )
        }
        
        if (imagePath != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Receipt photo added ✓",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF4CAF50),
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
