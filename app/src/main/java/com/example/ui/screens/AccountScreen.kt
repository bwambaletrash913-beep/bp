package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AccountEntity
import com.example.ui.components.BpCard
import com.example.ui.components.BpDropdownField
import com.example.ui.components.BpNoticeBanner
import com.example.ui.components.BpPill
import com.example.ui.components.BpPrimaryButton
import com.example.ui.components.BpSecondaryButton
import com.example.ui.components.BpSectionTitle
import com.example.ui.components.BpTextField
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

private val countryOptions = listOf("Uganda", "Kenya", "Tanzania", "Rwanda", "Other")
private val accountTypeOptions = listOf(
    "Personal account",
    "Business account",
    "Service provider",
    "Online seller"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountScreen(
    activeAccount: AccountEntity?,
    onRegister: (
        name: String,
        businessName: String,
        contact: String,
        password: String,
        dob: String,
        country: String,
        accountType: String,
        location: String
    ) -> Unit,
    onSignIn: (contact: String, password: String) -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    var modeIndex by remember { mutableIntStateOf(0) } // 0 = Register, 1 = Sign In

    // Register fields
    var name by remember { mutableStateOf("") }
    var business by remember { mutableStateOf("") }
    var contact by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var dob by remember { mutableStateOf("") }
    var showDobPicker by remember { mutableStateOf(false) }
    var country by remember { mutableStateOf(countryOptions.first()) }
    var accountType by remember { mutableStateOf(accountTypeOptions.first()) }
    var location by remember { mutableStateOf("") }

    // Sign in fields
    var signInContact by remember { mutableStateOf("") }
    var signInPassword by remember { mutableStateOf("") }
    var showSignInPassword by remember { mutableStateOf(false) }

    if (showDobPicker) {
        val datePickerState = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { showDobPicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
                                timeZone = TimeZone.getTimeZone("UTC")
                            }
                            dob = fmt.format(Date(millis))
                        }
                        showDobPicker = false
                    }
                ) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDobPicker = false }) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                BpSectionTitle(title = stringResource(R.string.account_title))
            }

            if (activeAccount != null) {
                item {
                    ActiveAccountCard(
                        account = activeAccount,
                        onSignOut = onSignOut
                    )
                }
            }

            item {
                BpNoticeBanner(text = stringResource(R.string.account_local_note))
            }

            item {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = modeIndex == 0,
                        onClick = { modeIndex = 0 },
                        shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                        modifier = Modifier.testTag("account_tab_register")
                    ) {
                        Text(stringResource(R.string.account_register_title))
                    }
                    SegmentedButton(
                        selected = modeIndex == 1,
                        onClick = { modeIndex = 1 },
                        shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                        modifier = Modifier.testTag("account_tab_signin")
                    ) {
                        Text(stringResource(R.string.account_signin_title))
                    }
                }
            }

            item {
                BpCard {
                    if (modeIndex == 0) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text(
                                text = "Create your BP account",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            BpTextField(
                                label = "Full name *",
                                value = name,
                                onValueChange = { name = it },
                                placeholder = "Enter your name",
                                testTag = "account_name_input"
                            )
                            BpTextField(
                                label = "Business or display name",
                                value = business,
                                onValueChange = { business = it },
                                placeholder = "Business name",
                                testTag = "account_business_input"
                            )
                            BpTextField(
                                label = "Email or phone number *",
                                value = contact,
                                onValueChange = { contact = it },
                                placeholder = "Email or phone",
                                testTag = "account_contact_input"
                            )
                            BpTextField(
                                label = "Password (min 6 characters) *",
                                value = password,
                                onValueChange = { password = it },
                                placeholder = "At least 6 characters",
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                                trailingIcon = {
                                    IconButton(onClick = { showPassword = !showPassword }) {
                                        Icon(
                                            imageVector = if (showPassword) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                                            contentDescription = if (showPassword) "Hide password" else "Show password"
                                        )
                                    }
                                },
                                testTag = "account_password_input"
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { showDobPicker = true }
                            ) {
                                BpTextField(
                                    label = "Date of birth",
                                    value = dob,
                                    onValueChange = {},
                                    readOnly = true,
                                    placeholder = "Select date of birth",
                                    trailingIcon = {
                                        IconButton(onClick = { showDobPicker = true }) {
                                            Icon(
                                                imageVector = Icons.Outlined.CalendarMonth,
                                                contentDescription = "Pick date of birth",
                                                tint = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    },
                                    testTag = "account_dob_input"
                                )
                            }
                            BpDropdownField(
                                label = "Country",
                                selected = country,
                                options = countryOptions,
                                onOptionSelected = { country = it },
                                testTag = "account_country_dropdown"
                            )
                            BpDropdownField(
                                label = "Account type",
                                selected = accountType,
                                options = accountTypeOptions,
                                onOptionSelected = { accountType = it },
                                testTag = "account_type_dropdown"
                            )
                            BpTextField(
                                label = "Location",
                                value = location,
                                onValueChange = { location = it },
                                placeholder = "Town, district, country",
                                testTag = "account_location_input"
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            BpPrimaryButton(
                                text = "Create BP account",
                                onClick = {
                                    onRegister(
                                        name,
                                        business,
                                        contact,
                                        password,
                                        dob,
                                        country,
                                        accountType,
                                        location
                                    )
                                },
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "account_register_button"
                            )
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text(
                                text = "Sign in to an existing local account",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            BpTextField(
                                label = "Email or phone number",
                                value = signInContact,
                                onValueChange = { signInContact = it },
                                placeholder = "Email or phone",
                                testTag = "signin_contact_input"
                            )
                            BpTextField(
                                label = "Password",
                                value = signInPassword,
                                onValueChange = { signInPassword = it },
                                placeholder = "Your password",
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                visualTransformation = if (showSignInPassword) VisualTransformation.None else PasswordVisualTransformation(),
                                trailingIcon = {
                                    IconButton(onClick = { showSignInPassword = !showSignInPassword }) {
                                        Icon(
                                            imageVector = if (showSignInPassword) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                                            contentDescription = if (showSignInPassword) "Hide password" else "Show password"
                                        )
                                    }
                                },
                                testTag = "signin_password_input"
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            BpPrimaryButton(
                                text = "Sign in",
                                onClick = { onSignIn(signInContact, signInPassword) },
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "signin_submit_button"
                            )
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(10.dp)) }
        }
    }
}

@Composable
private fun ActiveAccountCard(
    account: AccountEntity,
    onSignOut: () -> Unit
) {
    BpCard(
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.Person,
                    contentDescription = "Account avatar",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(26.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = account.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = account.contact,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            BpPill(text = account.accountType)
        }
        Spacer(modifier = Modifier.height(12.dp))
        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Public,
                    contentDescription = "Country",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = account.country,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            if (account.location.isNotBlank()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.LocationOn,
                        contentDescription = "Location",
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = account.location,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        BpSecondaryButton(
            text = stringResource(R.string.account_signout),
            icon = Icons.AutoMirrored.Outlined.Logout,
            onClick = onSignOut,
            modifier = Modifier.fillMaxWidth(),
            testTag = "account_signout_button"
        )
    }
}
