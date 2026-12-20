package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.BpUiState
import com.example.ui.components.BpCard
import com.example.ui.components.BpNoticeBanner
import com.example.ui.components.BpPill
import com.example.ui.components.BpPrimaryButton
import com.example.ui.components.BpSecondaryButton
import com.example.ui.components.BpSectionTitle
import com.example.ui.navigation.BpNavRoutes
import com.example.ui.theme.JetBrainsMonoFontFamily

@Composable
fun HomeScreen(
    uiState: BpUiState,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val activeAccount = uiState.activeAccount
    val displayName = activeAccount?.name?.takeIf { it.isNotBlank() }
        ?: stringResource(R.string.home_default_name)
    val displaySub = when {
        uiState.businessProfile.name.isNotBlank() -> uiState.businessProfile.name
        !activeAccount?.businessName.isNullOrBlank() -> activeAccount!!.businessName
        activeAccount != null -> "${activeAccount.accountType} • ${activeAccount.country}"
        else -> stringResource(R.string.home_default_sub)
    }
    val initials = displayName
        .split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercaseChar().toString() }
        .ifBlank { "BP" }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 860.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Hero Banner
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    border = BorderStroke(1.dp, Color(0xFF34526B)),
                    color = Color(0xFF163B42),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Image(
                            painter = painterResource(id = R.drawable.img_hero_banner),
                            contentDescription = "BP Business hero banner",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.matchParentSize()
                        )
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(
                                            Color(0xD90E262E),
                                            Color(0xA6162644),
                                            Color(0x66271C3F)
                                        )
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp)
                        ) {
                            BpPill(
                                text = stringResource(R.string.hero_badge),
                                containerColor = Color(0x4027D69A),
                                contentColor = Color(0xFFB9F6DF),
                                borderColor = Color(0x7327D69A)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = stringResource(R.string.hero_title),
                                style = MaterialTheme.typography.displaySmall,
                                color = Color(0xFFEDF4FF)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = stringResource(R.string.hero_subtitle),
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFFD0E0F0)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            BpPrimaryButton(
                                text = if (activeAccount == null) {
                                    stringResource(R.string.hero_cta)
                                } else {
                                    stringResource(R.string.hero_cta_manage)
                                },
                                onClick = { onNavigate(BpNavRoutes.ACCOUNT) },
                                testTag = "home_hero_cta"
                            )
                        }
                    }
                }
            }

            // Adaptive 2x2 / 4-column metric grid
            item {
                BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                    val isWide = maxWidth >= 600.dp
                    val metrics = listOf(
                        HomeMetric(
                            title = stringResource(R.string.metric_business_title),
                            value = if (uiState.businessProfile.name.isNotBlank()) "LIVE" else "SETUP",
                            subtitle = if (uiState.businessProfile.name.isNotBlank()) {
                                uiState.businessProfile.category
                            } else {
                                stringResource(R.string.metric_business_sub)
                            },
                            icon = Icons.Outlined.Storefront,
                            accent = MaterialTheme.colorScheme.primary,
                            route = BpNavRoutes.BUSINESS,
                            testTag = "metric_business_card"
                        ),
                        HomeMetric(
                            title = stringResource(R.string.metric_bookings_title),
                            value = uiState.bookings.size.toString(),
                            subtitle = stringResource(R.string.metric_bookings_sub),
                            icon = Icons.Outlined.EventAvailable,
                            accent = MaterialTheme.colorScheme.secondary,
                            route = BpNavRoutes.BOOKINGS,
                            testTag = "metric_bookings_card"
                        ),
                        HomeMetric(
                            title = stringResource(R.string.metric_store_title),
                            value = uiState.products.size.toString(),
                            subtitle = stringResource(R.string.metric_store_sub),
                            icon = Icons.Outlined.ShoppingBag,
                            accent = MaterialTheme.colorScheme.tertiary,
                            route = BpNavRoutes.STORE,
                            testTag = "metric_store_card"
                        ),
                        HomeMetric(
                            title = stringResource(R.string.metric_community_title),
                            value = uiState.posts.size.toString(),
                            subtitle = stringResource(R.string.metric_community_sub),
                            icon = Icons.Outlined.ChatBubbleOutline,
                            accent = Color(0xFFA78BFA),
                            route = BpNavRoutes.CHAT,
                            testTag = "metric_community_card"
                        )
                    )

                    if (isWide) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            metrics.forEach { metric ->
                                HomeMetricCard(
                                    metric = metric,
                                    onClick = { onNavigate(metric.route) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                HomeMetricCard(
                                    metric = metrics[0],
                                    onClick = { onNavigate(metrics[0].route) },
                                    modifier = Modifier.weight(1f)
                                )
                                HomeMetricCard(
                                    metric = metrics[1],
                                    onClick = { onNavigate(metrics[1].route) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                HomeMetricCard(
                                    metric = metrics[2],
                                    onClick = { onNavigate(metrics[2].route) },
                                    modifier = Modifier.weight(1f)
                                )
                                HomeMetricCard(
                                    metric = metrics[3],
                                    onClick = { onNavigate(metrics[3].route) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }

            // Notice banner
            item {
                BpNoticeBanner(text = stringResource(R.string.wallet_demo_notice))
            }

            // Quick Actions
            item {
                BpSectionTitle(title = stringResource(R.string.quick_actions))
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    BpPrimaryButton(
                        text = stringResource(R.string.action_new_booking),
                        icon = Icons.Outlined.Add,
                        onClick = { onNavigate(BpNavRoutes.BOOKINGS) },
                        modifier = Modifier.weight(1f),
                        testTag = "quick_new_booking"
                    )
                    BpSecondaryButton(
                        text = stringResource(R.string.nav_store),
                        icon = Icons.Outlined.ShoppingBag,
                        onClick = { onNavigate(BpNavRoutes.STORE) },
                        modifier = Modifier.weight(0.85f),
                        testTag = "quick_open_store"
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    BpSecondaryButton(
                        text = stringResource(R.string.action_wallet),
                        icon = Icons.Outlined.AccountBalanceWallet,
                        onClick = { onNavigate(BpNavRoutes.WALLET) },
                        modifier = Modifier.weight(1f),
                        testTag = "quick_open_wallet"
                    )
                    BpSecondaryButton(
                        text = stringResource(R.string.nav_account),
                        onClick = { onNavigate(BpNavRoutes.ACCOUNT) },
                        modifier = Modifier.weight(1f),
                        testTag = "quick_open_account"
                    )
                }
            }

            // Business account summary card
            item {
                BpSectionTitle(title = stringResource(R.string.home_business_account))
                Spacer(modifier = Modifier.height(6.dp))
                BpCard(
                    modifier = Modifier
                        .clip(RoundedCornerShape(18.dp))
                        .clickable { onNavigate(BpNavRoutes.ACCOUNT) }
                        .testTag("home_account_summary_card")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(RoundedCornerShape(15.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = initials,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = displayName,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = displaySub,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
                            contentDescription = "Open account",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(10.dp)) }
        }
    }
}

private data class HomeMetric(
    val title: String,
    val value: String,
    val subtitle: String,
    val icon: ImageVector,
    val accent: Color,
    val route: String,
    val testTag: String
)

@Composable
private fun HomeMetricCard(
    metric: HomeMetric,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag(metric.testTag),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.85f))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = metric.title,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .background(metric.accent.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = metric.icon,
                        contentDescription = metric.title,
                        tint = metric.accent,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = metric.value,
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = metric.subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
