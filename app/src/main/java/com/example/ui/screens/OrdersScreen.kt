package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CampusData
import com.example.data.OrderRecord
import com.example.ui.CampusUiState
import com.example.ui.components.AnimatedOrderStatusTracker
import com.example.ui.components.CampusPillBadge
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.HighlightedHeadline
import com.example.ui.components.QrCodeCanvas
import com.example.ui.components.SectionHeader
import com.example.ui.theme.CampusThemeExtras
import com.example.ui.theme.MonoFontFamily
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun OrdersScreen(
    uiState: CampusUiState,
    onBrowseMenu: () -> Unit,
    onAdvanceStatus: (OrderRecord) -> Unit,
    onReorder: (OrderRecord) -> Unit,
    modifier: Modifier = Modifier
) {
    val activeOrders = uiState.activeOrders
    val pastOrders = uiState.pastOrders

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(
            top = 12.dp,
            bottom = if (uiState.cartItemCount > 0) 112.dp else 28.dp
        ),
        verticalArrangement = Arrangement.spacedBy(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Header
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                HighlightedHeadline(
                    prefix = "Your ",
                    highlighted = "orders.",
                    style = MaterialTheme.typography.displayMedium
                )
                Text(
                    text = "Active pre-orders update automatically every few seconds to simulate kitchen prep.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Active Orders Section
        item {
            SectionHeader(
                indexLabel = "01",
                title = "Active pickup",
                subtitle = if (activeOrders.isNotEmpty()) {
                    "Flash your QR code or 4-digit PIN at the express counter"
                } else {
                    "No orders in progress right now"
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
                    .padding(horizontal = 20.dp)
            )
        }

        if (activeOrders.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 680.dp)
                        .padding(horizontal = 20.dp)
                ) {
                    EmptyStateCard(
                        icon = Icons.Rounded.ReceiptLong,
                        title = "No live order yet",
                        description = "Pre-order a meal from Mai Josh Canteen, Library Kiosk, or Tuckshop to get your instant QR code and pickup PIN.",
                        actionLabel = "Browse menu",
                        onActionClick = onBrowseMenu
                    )
                }
            }
        } else {
            items(activeOrders, key = { it.orderId }) { order ->
                ActiveOrderCard(
                    order = order,
                    onAdvanceStatus = { onAdvanceStatus(order) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 680.dp)
                        .padding(horizontal = 20.dp)
                )
            }
        }

        // Past Orders / History Section
        item {
            SectionHeader(
                indexLabel = "02",
                title = "Order history",
                subtitle = "Saved on this device · tap reorder to refill your cart",
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
                    .padding(horizontal = 20.dp)
            )
        }

        if (pastOrders.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 680.dp)
                        .padding(horizontal = 20.dp)
                ) {
                    EmptyStateCard(
                        icon = Icons.Rounded.Schedule,
                        title = "History is empty",
                        description = "Collected orders will appear here for quick one-tap reordering."
                    )
                }
            }
        } else {
            items(pastOrders, key = { it.orderId }) { order ->
                HistoryOrderCard(
                    order = order,
                    onReorder = { onReorder(order) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 680.dp)
                        .padding(horizontal = 20.dp)
                )
            }
        }
    }
}

@Composable
private fun ActiveOrderCard(
    order: OrderRecord,
    onAdvanceStatus: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extras = CampusThemeExtras.colors
    val isReady = order.status == CampusData.OrderStatus.READY
    val bannerColor by animateColorAsState(
        targetValue = if (isReady) extras.successContainer else MaterialTheme.colorScheme.primaryContainer,
        label = "active_banner_color"
    )
    val bannerTextColor by animateColorAsState(
        targetValue = if (isReady) extras.success else MaterialTheme.colorScheme.onPrimaryContainer,
        label = "active_banner_text_color"
    )

    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(26.dp),
        border = BorderStroke(
            width = if (isReady) 1.5.dp else 1.dp,
            color = if (isReady) extras.success else extras.cardBorder
        ),
        modifier = modifier.testTag("active_order_${order.orderId}")
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header row: Order ID + Status badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = order.orderId,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = order.outletName,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                CampusPillBadge(
                    text = order.status.label.uppercase(),
                    containerColor = bannerColor,
                    contentColor = bannerTextColor
                )
            }

            // QR Code + Collection PIN Hero Box
            Surface(
                color = extras.surfaceElevated,
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, extras.cardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    QrCodeCanvas(
                        payload = "${order.orderId}|${order.collectionPin}|${order.outletId}",
                        sizeDp = 122.dp
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "COLLECTION PIN",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = MonoFontFamily,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                        Text(
                            text = order.collectionPin,
                            style = MaterialTheme.typography.displayMedium.copy(
                                fontFamily = MonoFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 4.sp
                            ),
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Pickup: ${order.pickupTime}",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${order.paymentMethod} (simulated)",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Animated 4-stage tracker
            AnimatedOrderStatusTracker(currentStatus = order.status)

            // Status note banner
            Surface(
                color = bannerColor,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = order.status.shortNote,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = bannerTextColor,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            HorizontalDivider(color = extras.cardBorder)

            // Items list
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                order.items.forEach { line ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${line.quantity}× ${line.name}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = CampusData.formatUsd(line.unitPrice * line.quantity),
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontFamily = MonoFontFamily
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                if (order.note.isNotBlank()) {
                    Text(
                        text = "Note: ${order.note}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Total (incl. US$0.10 fee)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = CampusData.formatUsd(order.total),
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                OutlinedButton(
                    onClick = onAdvanceStatus,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    modifier = Modifier.testTag("simulate_next_${order.orderId}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.FastForward,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isReady) "Mark collected" else "Next stage",
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@Composable
private fun HistoryOrderCard(
    order: OrderRecord,
    onReorder: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extras = CampusThemeExtras.colors
    val dateLabel = remember(order.createdAt) {
        SimpleDateFormat("d MMM · HH:mm", Locale.US).format(Date(order.createdAt))
    }

    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, extras.cardBorder),
        modifier = modifier.testTag("history_order_${order.orderId}")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = order.orderId,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (order.isSample) {
                        CampusPillBadge(
                            text = "SAMPLE",
                            containerColor = extras.warningContainer,
                            contentColor = extras.warning
                        )
                    } else {
                        CampusPillBadge(
                            text = "COLLECTED",
                            containerColor = extras.successContainer,
                            contentColor = extras.success
                        )
                    }
                }
                Text(
                    text = dateLabel,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Storefront,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "${order.outletName} · ${order.paymentMethod}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Text(
                text = order.items.joinToString(" · ") { "${it.quantity}× ${it.name}" },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "PIN ${order.collectionPin}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = MonoFontFamily,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                    Text(
                        text = CampusData.formatUsd(order.total),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Button(
                    onClick = onReorder,
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.secondary,
                        contentColor = MaterialTheme.colorScheme.onSecondary
                    ),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
                    modifier = Modifier.testTag("reorder_${order.orderId}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Replay,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Reorder")
                }
            }
        }
    }
}
