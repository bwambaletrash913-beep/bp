package com.example.ui.screens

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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.BusinessProfileEntity
import com.example.ui.components.BpCard
import com.example.ui.components.BpDropdownField
import com.example.ui.components.BpPrimaryButton
import com.example.ui.components.BpSecondaryButton
import com.example.ui.components.BpSectionTitle
import com.example.ui.components.BpTextField
import com.example.ui.theme.JetBrainsMonoFontFamily

private val businessCategories = listOf(
    "Beauty & salon",
    "Retail / shop",
    "Food & restaurant",
    "Digital services",
    "Other services"
)

@Composable
fun BusinessScreen(
    profile: BusinessProfileEntity,
    productCount: Int,
    onSave: (BusinessProfileEntity) -> Unit,
    onShare: (BusinessProfileEntity) -> Unit,
    buildShareText: (BusinessProfileEntity) -> String,
    onCopied: () -> Unit,
    onOpenStore: () -> Unit,
    modifier: Modifier = Modifier
) {
    var name by remember { mutableStateOf(profile.name) }
    var category by remember { mutableStateOf(profile.category.ifBlank { businessCategories.first() }) }
    var desc by remember { mutableStateOf(profile.description) }
    var price by remember { mutableStateOf(profile.price) }
    var whatsapp by remember { mutableStateOf(profile.whatsapp) }
    var telegram by remember { mutableStateOf(profile.telegram) }
    var facebook by remember { mutableStateOf(profile.facebook) }

    LaunchedEffect(profile) {
        name = profile.name
        category = profile.category.ifBlank { businessCategories.first() }
        desc = profile.description
        price = profile.price
        whatsapp = profile.whatsapp
        telegram = profile.telegram
        facebook = profile.facebook
    }

    val currentDraft = BusinessProfileEntity(
        id = 1,
        name = name,
        category = category,
        description = desc,
        price = price,
        whatsapp = whatsapp,
        telegram = telegram,
        facebook = facebook
    )
    val clipboard = LocalClipboardManager.current

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                BpSectionTitle(
                    title = stringResource(R.string.business_title),
                    actionLabel = "Store ($productCount)",
                    onActionClick = onOpenStore
                )
            }

            item {
                BpCard {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        BpTextField(
                            label = "Business name",
                            value = name,
                            onValueChange = { name = it },
                            placeholder = "Your business name",
                            testTag = "biz_name_input"
                        )
                        BpDropdownField(
                            label = "Business category",
                            selected = category,
                            options = businessCategories,
                            onOptionSelected = { category = it },
                            testTag = "biz_category_dropdown"
                        )
                        BpTextField(
                            label = "Services and description",
                            value = desc,
                            onValueChange = { desc = it },
                            placeholder = "Describe your products and services",
                            singleLine = false,
                            minLines = 3,
                            testTag = "biz_desc_input"
                        )
                        BpTextField(
                            label = "Price (any amount / currency)",
                            value = price,
                            onValueChange = { price = it },
                            placeholder = "e.g. UGX 20,000 or price on request",
                            testTag = "biz_price_input"
                        )
                        BpTextField(
                            label = "WhatsApp link or number",
                            value = whatsapp,
                            onValueChange = { whatsapp = it },
                            placeholder = "+256... or https://wa.me/...",
                            testTag = "biz_whatsapp_input"
                        )
                        BpTextField(
                            label = "Telegram group link",
                            value = telegram,
                            onValueChange = { telegram = it },
                            placeholder = "https://t.me/yourgroup",
                            testTag = "biz_telegram_input"
                        )
                        BpTextField(
                            label = "Facebook page link",
                            value = facebook,
                            onValueChange = { facebook = it },
                            placeholder = "https://facebook.com/yourpage",
                            testTag = "biz_facebook_input"
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        BpPrimaryButton(
                            text = stringResource(R.string.business_save),
                            icon = Icons.Outlined.Save,
                            onClick = { onSave(currentDraft) },
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "biz_save_button"
                        )
                    }
                }
            }

            // Online Store Shortcut Card
            item {
                BpCard(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Online store catalog",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "$productCount item${if (productCount == 1) "" else "s"} listed",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        BpSecondaryButton(
                            text = "Open store",
                            icon = Icons.Outlined.ShoppingBag,
                            onClick = onOpenStore,
                            testTag = "biz_open_store_button"
                        )
                    }
                }
            }

            // Share Card
            item {
                BpCard {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = stringResource(R.string.business_share_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = stringResource(R.string.business_share_sub),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = MaterialTheme.colorScheme.surfaceContainerLowest,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = buildShareText(currentDraft),
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = JetBrainsMonoFontFamily
                                ),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp)
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            BpPrimaryButton(
                                text = stringResource(R.string.business_share_btn),
                                icon = Icons.Outlined.Share,
                                onClick = { onShare(currentDraft) },
                                modifier = Modifier.weight(1f),
                                testTag = "biz_share_button"
                            )
                            BpSecondaryButton(
                                text = stringResource(R.string.business_copy_btn),
                                icon = Icons.Outlined.ContentCopy,
                                onClick = {
                                    clipboard.setText(AnnotatedString(buildShareText(currentDraft)))
                                    onCopied()
                                },
                                modifier = Modifier.weight(1f),
                                testTag = "biz_copy_button"
                            )
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(10.dp)) }
        }
    }
}
