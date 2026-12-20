package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.BookingEntity
import com.example.ui.components.BpCard
import com.example.ui.components.BpEmptyState
import com.example.ui.components.BpPill
import com.example.ui.components.BpPrimaryButton
import com.example.ui.components.BpSectionTitle
import com.example.ui.components.BpTextField
import com.example.ui.theme.JetBrainsMonoFontFamily
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

private val statusFilters = listOf("All", "Pending", "Confirmed", "Completed")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingsScreen(
    bookings: List<BookingEntity>,
    onAddBooking: (
        customer: String,
        service: String,
        date: String,
        time: String,
        deposit: String,
        notes: String
    ) -> Unit,
    onCycleStatus: (BookingEntity) -> Unit,
    onDeleteBooking: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var showForm by remember { mutableStateOf(bookings.isEmpty()) }
    var selectedFilter by remember { mutableStateOf("All") }

    var customer by remember { mutableStateOf("") }
    var service by remember { mutableStateOf("") }
    var date by remember { mutableStateOf("") }
    var time by remember { mutableStateOf("") }
    var deposit by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }

    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }

    val filteredBookings = remember(bookings, selectedFilter) {
        if (selectedFilter == "All") bookings
        else bookings.filter { it.status == selectedFilter }
    }

    if (showDatePicker) {
        val state = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        state.selectedDateMillis?.let { millis ->
                            val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
                                timeZone = TimeZone.getTimeZone("UTC")
                            }
                            date = fmt.format(Date(millis))
                        }
                        showDatePicker = false
                    }
                ) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
            }
        ) {
            DatePicker(state = state)
        }
    }

    if (showTimePicker) {
        val timeState = rememberTimePickerState(is24Hour = true)
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            title = { Text("Select time") },
            text = { TimePicker(state = timeState) },
            confirmButton = {
                TextButton(
                    onClick = {
                        time = String.format(Locale.US, "%02d:%02d", timeState.hour, timeState.minute)
                        showTimePicker = false
                    }
                ) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) { Text("Cancel") }
            }
        )
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                BpSectionTitle(
                    title = stringResource(R.string.bookings_title),
                    actionLabel = if (showForm) "Hide form" else "+ New booking",
                    onActionClick = { showForm = !showForm }
                )
            }

            item {
                AnimatedVisibility(visible = showForm) {
                    BpCard {
                        Column(verticalArrangement = Arrangement.spacedBy(11.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "New booking request",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                IconButton(onClick = { showForm = false }) {
                                    Icon(
                                        imageVector = Icons.Outlined.Close,
                                        contentDescription = "Close booking form"
                                    )
                                }
                            }
                            BpTextField(
                                label = "Customer name *",
                                value = customer,
                                onValueChange = { customer = it },
                                placeholder = "Customer name",
                                testTag = "booking_customer_input"
                            )
                            BpTextField(
                                label = "Service / booking details *",
                                value = service,
                                onValueChange = { service = it },
                                placeholder = "Haircut, appointment, product pickup...",
                                testTag = "booking_service_input"
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { showDatePicker = true }
                                ) {
                                    BpTextField(
                                        label = "Date *",
                                        value = date,
                                        onValueChange = {},
                                        readOnly = true,
                                        placeholder = "YYYY-MM-DD",
                                        trailingIcon = {
                                            IconButton(onClick = { showDatePicker = true }) {
                                                Icon(
                                                    imageVector = Icons.Outlined.CalendarMonth,
                                                    contentDescription = "Pick date",
                                                    tint = MaterialTheme.colorScheme.primary
                                                )
                                            }
                                        },
                                        testTag = "booking_date_input"
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { showTimePicker = true }
                                ) {
                                    BpTextField(
                                        label = "Time *",
                                        value = time,
                                        onValueChange = {},
                                        readOnly = true,
                                        placeholder = "HH:MM",
                                        trailingIcon = {
                                            IconButton(onClick = { showTimePicker = true }) {
                                                Icon(
                                                    imageVector = Icons.Outlined.Schedule,
                                                    contentDescription = "Pick time",
                                                    tint = MaterialTheme.colorScheme.primary
                                                )
                                            }
                                        },
                                        testTag = "booking_time_input"
                                    )
                                }
                            }
                            BpTextField(
                                label = "Deposit amount and currency",
                                value = deposit,
                                onValueChange = { deposit = it },
                                placeholder = "e.g. UGX 10,000",
                                testTag = "booking_deposit_input"
                            )
                            BpTextField(
                                label = "Additional notes",
                                value = notes,
                                onValueChange = { notes = it },
                                placeholder = "Optional details",
                                singleLine = false,
                                minLines = 2,
                                testTag = "booking_notes_input"
                            )
                            BpPrimaryButton(
                                text = "Submit booking request",
                                icon = Icons.Outlined.Add,
                                onClick = {
                                    onAddBooking(customer, service, date, time, deposit, notes)
                                    if (customer.isNotBlank() && service.isNotBlank() && date.isNotBlank() && time.isNotBlank()) {
                                        customer = ""
                                        service = ""
                                        date = ""
                                        time = ""
                                        deposit = ""
                                        notes = ""
                                        showForm = false
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "booking_submit_button"
                            )
                        }
                    }
                }
            }

            // Filter Chips
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    statusFilters.forEach { filter ->
                        FilterChip(
                            selected = selectedFilter == filter,
                            onClick = { selectedFilter = filter },
                            label = {
                                Text(
                                    text = if (filter == "All") "All (${bookings.size})" else filter,
                                    style = MaterialTheme.typography.labelMedium
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                            ),
                            modifier = Modifier.minimumInteractiveComponentSize()
                        )
                    }
                }
            }

            if (filteredBookings.isEmpty()) {
                item {
                    BpCard {
                        BpEmptyState(
                            title = stringResource(R.string.bookings_empty_title),
                            subtitle = stringResource(R.string.bookings_empty_sub),
                            imageRes = R.drawable.img_empty_bookings,
                            actionLabel = if (!showForm) stringResource(R.string.bookings_add) else null,
                            onActionClick = { showForm = true }
                        )
                    }
                }
            } else {
                items(filteredBookings, key = { it.id }) { booking ->
                    BookingCard(
                        booking = booking,
                        onCycleStatus = { onCycleStatus(booking) },
                        onDelete = { onDeleteBooking(booking.id) }
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(10.dp)) }
        }
    }
}

@Composable
private fun BookingCard(
    booking: BookingEntity,
    onCycleStatus: () -> Unit,
    onDelete: () -> Unit
) {
    val (statusBg, statusText, statusBorder) = when (booking.status) {
        BookingEntity.STATUS_CONFIRMED -> Triple(
            MaterialTheme.colorScheme.secondaryContainer,
            MaterialTheme.colorScheme.onSecondaryContainer,
            MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f)
        )
        BookingEntity.STATUS_COMPLETED -> Triple(
            MaterialTheme.colorScheme.primaryContainer,
            MaterialTheme.colorScheme.onPrimaryContainer,
            MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
        )
        else -> Triple(
            MaterialTheme.colorScheme.tertiaryContainer,
            MaterialTheme.colorScheme.onTertiaryContainer,
            MaterialTheme.colorScheme.tertiary.copy(alpha = 0.5f)
        )
    }

    BpCard(contentPadding = PaddingValues(14.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = booking.service,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Person,
                        contentDescription = "Customer",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = booking.customer,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(20.dp))
                    .clickable(onClick = onCycleStatus)
                    .testTag("booking_status_toggle_${booking.id}"),
                contentAlignment = Alignment.Center
            ) {
                BpPill(
                    text = booking.status,
                    containerColor = statusBg,
                    contentColor = statusText,
                    borderColor = statusBorder
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CalendarMonth,
                        contentDescription = "Date and time",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "${booking.date}  ${booking.time}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = JetBrainsMonoFontFamily
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
            if (booking.deposit.isNotBlank()) {
                Text(
                    text = "Deposit: ${booking.deposit}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
            } else {
                Spacer(modifier = Modifier.weight(1f))
            }
            IconButton(
                onClick = onDelete,
                modifier = Modifier.testTag("booking_delete_${booking.id}")
            ) {
                Icon(
                    imageVector = Icons.Outlined.DeleteOutline,
                    contentDescription = "Delete booking",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }

        if (booking.notes.isNotBlank()) {
            Spacer(modifier = Modifier.height(6.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerLowest)
                    .padding(10.dp)
            ) {
                Text(
                    text = booking.notes,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
