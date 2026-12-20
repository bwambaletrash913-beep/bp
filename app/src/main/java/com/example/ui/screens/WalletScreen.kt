package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.ArrowDownward
import androidx.compose.material.icons.outlined.ArrowUpward
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.WalletRequestEntity
import com.example.ui.components.BpCard
import com.example.ui.components.BpDropdownField
import com.example.ui.components.BpNoticeBanner
import com.example.ui.components.BpPill
import com.example.ui.components.BpPrimaryButton
import com.example.ui.components.BpSecondaryButton
import com.example.ui.components.BpSectionTitle
import com.example.ui.components.BpTextField
import com.example.ui.theme.JetBrainsMonoFontFamily
import java.text.DecimalFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val walletCurrencies = listOf("UGX", "USD", "EUR", "GBP", "JPY")
private val paymentMethods = listOf("MTN Mobile Money", "Airtel Money", "Other")

@Composable
fun WalletScreen(
    requests: List<WalletRequestEntity>,
    onSubmitRequest: (
        kind: String,
        amountText: String,
        currency: String,
        method: String,
        destination: String
    ) -> Unit,
    onDeleteRequest: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var tabIndex by remember { mutableIntStateOf(0) } // 0 = Deposit, 1 = Payout
    var amount by remember { mutableStateOf("") }
    var currency by remember { mutableStateOf(walletCurrencies.first()) }
    var method by remember { mutableStateOf(paymentMethods.first()) }
    var destination by remember { mutableStateOf("") }

    val dateFormatter = remember { SimpleDateFormat("MMM d, HH:mm", Locale.getDefault()) }
    val numberFormat = remember { DecimalFormat("#,##0.##") }

    val depositCount = remember(requests) { requests.count { it.kind == "Deposit" } }
    val payoutCount = remember(requests) { requests.count { it.kind == "Payout" } }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(13.dp)
        ) {
            item {
                BpSectionTitle(title = stringResource(R.string.wallet_title))
            }

            // Luxury Obsidian & Emerald Wallet Card
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    border = BorderStroke(1.dp, Color(0xFF335954)),
                    color = Color(0xFF0F1A2B),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Image(
                            painter = painterResource(id = R.drawable.img_wallet_card),
                            contentDescription = "BP Demo wallet card",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.matchParentSize()
                        )
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(
                                            Color(0xD90B1320),
                                            Color(0x880B1320),
                                            Color(0x330B1320)
                                        )
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = stringResource(R.string.wallet_balance_label),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color(0xFFC2D4E6)
                                )
                                Icon(
                                    imageVector = Icons.Outlined.AccountBalanceWallet,
                                    contentDescription = "Wallet icon",
                                    tint = Color(0xFF27D69A),
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "UGX 0",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 32.sp,
                                color = Color(0xFFEDF4FF)
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            BpPill(
                                text = stringResource(R.string.wallet_demo_badge),
                                containerColor = Color(0x40F6C453),
                                contentColor = Color(0xFFFFE7A7),
                                borderColor = Color(0x80F6C453)
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = stringResource(R.string.wallet_balance_note),
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFB5C7DA)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                                Text(
                                    text = "Deposits logged: $depositCount",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFFB9F6DF)
                                )
                                Text(
                                    text = "Payouts logged: $payoutCount",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFFD5E8FF)
                                )
                            }
                        }
                    }
                }
            }

            item {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = tabIndex == 0,
                        onClick = { tabIndex = 0 },
                        shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                        modifier = Modifier.testTag("wallet_tab_deposit")
                    ) {
                        Text(stringResource(R.string.wallet_deposit_tab))
                    }
                    SegmentedButton(
                        selected = tabIndex == 1,
                        onClick = { tabIndex = 1 },
                        shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                        modifier = Modifier.testTag("wallet_tab_payout")
                    ) {
                        Text(stringResource(R.string.wallet_payout_tab))
                    }
                }
            }

            item {
                BpCard {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = if (tabIndex == 0) "Deposit request (Demo)" else "Withdrawal / payout request (Demo)",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        BpTextField(
                            label = "Amount *",
                            value = amount,
                            onValueChange = { input ->
                                amount = input.filter { it.isDigit() || it == '.' }
                            },
                            placeholder = "Enter amount",
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            testTag = "wallet_amount_input"
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            BpDropdownField(
                                label = "Currency",
                                selected = currency,
                                options = walletCurrencies,
                                onOptionSelected = { currency = it },
                                modifier = Modifier.weight(0.9f),
                                testTag = "wallet_currency_dropdown"
                            )
                            BpDropdownField(
                                label = "Payment method",
                                selected = method,
                                options = paymentMethods,
                                onOptionSelected = { method = it },
                                modifier = Modifier.weight(1.3f),
                                testTag = "wallet_method_dropdown"
                            )
                        }

                        if (tabIndex == 1) {
                            BpTextField(
                                label = "Destination phone or account (do not enter PIN)",
                                value = destination,
                                onValueChange = { destination = it },
                                placeholder = "+256...",
                                testTag = "wallet_destination_input"
                            )
                            BpNoticeBanner(text = stringResource(R.string.wallet_pin_warning))
                            BpSecondaryButton(
                                text = stringResource(R.string.wallet_payout_btn),
                                icon = Icons.Outlined.ArrowUpward,
                                onClick = {
                                    onSubmitRequest("Payout", amount, currency, method, destination)
                                    if ((amount.toDoubleOrNull() ?: 0.0) > 0.0) {
                                        amount = ""
                                        destination = ""
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "wallet_payout_submit"
                            )
                        } else {
                            BpPrimaryButton(
                                text = stringResource(R.string.wallet_deposit_btn),
                                icon = Icons.Outlined.ArrowDownward,
                                onClick = {
                                    onSubmitRequest("Deposit", amount, currency, method, "")
                                    if ((amount.toDoubleOrNull() ?: 0.0) > 0.0) {
                                        amount = ""
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "wallet_deposit_submit"
                            )
                        }
                    }
                }
            }

            item {
                BpSectionTitle(title = "${stringResource(R.string.wallet_log_title)} (${requests.size})")
            }

            if (requests.isEmpty()) {
                item {
                    BpCard {
                        Text(
                            text = stringResource(R.string.wallet_log_empty),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                items(requests, key = { it.id }) { req ->
                    val isDeposit = req.kind == "Deposit"
                    BpCard(contentPadding = PaddingValues(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        if (isDeposit) MaterialTheme.colorScheme.primaryContainer
                                        else MaterialTheme.colorScheme.secondaryContainer
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (isDeposit) Icons.Outlined.ArrowDownward else Icons.Outlined.ArrowUpward,
                                    contentDescription = req.kind,
                                    tint = if (isDeposit) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${req.kind}: ${req.currency} ${numberFormat.format(req.amount)}",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontFamily = JetBrainsMonoFontFamily
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${req.method} • ${dateFormatter.format(Date(req.createdAt))}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (req.destination.isNotBlank()) {
                                    Text(
                                        text = "To: ${req.destination}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            BpPill(
                                text = "DEMO",
                                containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                                contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                                borderColor = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.45f)
                            )
                            IconButton(onClick = { onDeleteRequest(req.id) }) {
                                Icon(
                                    imageVector = Icons.Outlined.DeleteOutline,
                                    contentDescription = "Delete request",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(10.dp)) }
        }
    }
}
