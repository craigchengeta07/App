package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.RestaurantMenu
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.RestaurantMenu
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.CampusData
import com.example.ui.BannerAction
import com.example.ui.CampusTab
import com.example.ui.CampusUiState
import com.example.ui.CampusViewModel
import com.example.ui.screens.AboutScreen
import com.example.ui.screens.CartCheckoutScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MenuScreen
import com.example.ui.screens.OrdersScreen
import com.example.ui.theme.CampusOrderingTheme
import com.example.ui.theme.CampusThemeExtras
import com.example.ui.theme.MonoFontFamily

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: CampusViewModel = viewModel()
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            LaunchedEffect(uiState.isDarkMode) {
                if (uiState.isDarkMode) {
                    enableEdgeToEdge(
                        statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
                        navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                    )
                } else {
                    enableEdgeToEdge(
                        statusBarStyle = SystemBarStyle.light(
                            android.graphics.Color.TRANSPARENT,
                            android.graphics.Color.TRANSPARENT
                        ),
                        navigationBarStyle = SystemBarStyle.light(
                            android.graphics.Color.TRANSPARENT,
                            android.graphics.Color.TRANSPARENT
                        )
                    )
                }
            }

            CampusOrderingTheme(darkTheme = uiState.isDarkMode) {
                CampusOrderingApp(
                    uiState = uiState,
                    viewModel = viewModel
                )
            }
        }
    }
}

@Composable
private fun CampusOrderingApp(
    uiState: CampusUiState,
    viewModel: CampusViewModel
) {
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.events.collect { banner ->
            val result = snackbarHostState.showSnackbar(
                message = banner.text,
                actionLabel = banner.actionLabel,
                duration = SnackbarDuration.Short
            )
            if (result == SnackbarResult.ActionPerformed) {
                when (banner.actionType) {
                    BannerAction.OPEN_CART -> viewModel.openCart()
                    BannerAction.OPEN_ORDERS -> viewModel.selectTab(CampusTab.ORDERS)
                    BannerAction.NONE -> Unit
                }
            }
        }
    }

    // Back from secondary tabs goes cleanly back to Home
    BackHandler(enabled = !uiState.isCartOpen && uiState.currentTab != CampusTab.HOME) {
        viewModel.selectTab(CampusTab.HOME)
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isExpanded = maxWidth >= 600.dp

        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            snackbarHost = {
                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier.padding(
                        bottom = if (uiState.cartItemCount > 0 && !uiState.isCartOpen) 72.dp else 8.dp
                    )
                )
            },
            bottomBar = {
                if (!isExpanded && !uiState.isCartOpen) {
                    CampusBottomBar(
                        currentTab = uiState.currentTab,
                        activeOrderCount = uiState.activeOrders.size,
                        onSelectTab = viewModel::selectTab
                    )
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = innerPadding.calculateBottomPadding())
            ) {
                Row(modifier = Modifier.fillMaxSize()) {
                    if (isExpanded && !uiState.isCartOpen) {
                        CampusSideRail(
                            currentTab = uiState.currentTab,
                            activeOrderCount = uiState.activeOrders.size,
                            onSelectTab = viewModel::selectTab
                        )
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .statusBarsPadding()
                    ) {
                        CampusTopHeader(
                            isDarkMode = uiState.isDarkMode,
                            cartCount = uiState.cartItemCount,
                            onBrandClick = { viewModel.selectTab(CampusTab.HOME) },
                            onToggleTheme = viewModel::toggleDarkMode,
                            onOpenCart = viewModel::openCart
                        )

                        Box(modifier = Modifier.weight(1f)) {
                            AnimatedContent(
                                targetState = uiState.currentTab,
                                transitionSpec = { fadeIn() togetherWith fadeOut() },
                                label = "tab_content"
                            ) { tab ->
                                when (tab) {
                                    CampusTab.HOME -> HomeScreen(
                                        uiState = uiState,
                                        onExploreMenu = viewModel::openMenuBrowseAll,
                                        onOutletClick = viewModel::openOutletMenu,
                                        onViewOrders = { viewModel.selectTab(CampusTab.ORDERS) },
                                        onAddToCart = { viewModel.addToCart(it) },
                                        onUpdateQty = viewModel::updateQuantity,
                                        onToggleFavorite = viewModel::toggleFavorite
                                    )

                                    CampusTab.MENU -> MenuScreen(
                                        uiState = uiState,
                                        onSearchChange = viewModel::updateSearchQuery,
                                        onSelectOutlet = viewModel::selectOutletFilter,
                                        onSelectCategory = viewModel::selectCategoryFilter,
                                        onToggleFavoritesFilter = viewModel::toggleFavoritesFilter,
                                        onClearFilters = viewModel::clearMenuFilters,
                                        onAddToCart = { viewModel.addToCart(it) },
                                        onUpdateQty = viewModel::updateQuantity,
                                        onToggleFavorite = viewModel::toggleFavorite
                                    )

                                    CampusTab.ORDERS -> OrdersScreen(
                                        uiState = uiState,
                                        onBrowseMenu = viewModel::openMenuBrowseAll,
                                        onAdvanceStatus = viewModel::simulateAdvanceOrder,
                                        onReorder = viewModel::reorder
                                    )

                                    CampusTab.ABOUT -> AboutScreen(
                                        uiState = uiState,
                                        onToggleDarkMode = viewModel::toggleDarkMode,
                                        onContactNameChange = viewModel::updateContactName,
                                        onContactEmailChange = viewModel::updateContactEmail,
                                        onContactSubjectSelect = viewModel::updateContactSubject,
                                        onContactMessageChange = viewModel::updateContactMessage,
                                        onContactSubmit = viewModel::submitContactForm,
                                        onDismissConfirmation = viewModel::dismissContactConfirmation
                                    )
                                }
                            }

                            // Floating Cart pill bar when items are in cart
                            androidx.compose.animation.AnimatedVisibility(
                                visible = uiState.cartItemCount > 0 && !uiState.isCartOpen,
                                enter = slideInVertically { it } + fadeIn(),
                                exit = slideOutVertically { it } + fadeOut(),
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .padding(horizontal = 20.dp, vertical = 14.dp)
                            ) {
                                FloatingCartBar(
                                    itemCount = uiState.cartItemCount,
                                    totalUsd = uiState.cartTotal,
                                    onClick = viewModel::openCart
                                )
                            }
                        }
                    }
                }
            }
        }

        // Full-screen animated Cart & Checkout Overlay
        AnimatedVisibility(
            visible = uiState.isCartOpen,
            enter = slideInVertically(initialOffsetY = { it / 2 }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it / 2 }) + fadeOut()
        ) {
            CartCheckoutScreen(
                uiState = uiState,
                onClose = viewModel::closeCart,
                onBrowseMenu = viewModel::openMenuBrowseAll,
                onUpdateQty = viewModel::updateQuantity,
                onRemoveItem = viewModel::removeFromCart,
                onClearCart = viewModel::clearCart,
                onPickupTimeSelect = viewModel::updatePickupTime,
                onPaymentMethodSelect = viewModel::selectPaymentMethod,
                onNameChange = viewModel::updateCustomerName,
                onPhoneChange = viewModel::updateCustomerPhone,
                onNoteChange = viewModel::updateOrderNote,
                onSubmitOrder = viewModel::submitOrder
            )
        }
    }
}

@Composable
private fun CampusTopHeader(
    isDarkMode: Boolean,
    cartCount: Int,
    onBrandClick: () -> Unit,
    onToggleTheme: () -> Unit,
    onOpenCart: () -> Unit
) {
    val extras = CampusThemeExtras.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 18.dp, end = 10.dp, top = 8.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .clip(RoundedCornerShape(14.dp))
                .clickable(onClick = onBrandClick)
                .padding(horizontal = 4.dp, vertical = 4.dp)
                .testTag("brand_logo_button")
        ) {
            Surface(
                color = MaterialTheme.colorScheme.primary,
                shape = RoundedCornerShape(11.dp),
                modifier = Modifier.size(34.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "CO",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                    )
                }
            }
            Column {
                Text(
                    text = CampusData.APP_NAME,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.ExtraBold
                    ),
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "HIT CAMPUS · BELVEDERE",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = MonoFontFamily,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
                onClick = onToggleTheme,
                modifier = Modifier.testTag("header_theme_toggle")
            ) {
                Icon(
                    imageVector = if (isDarkMode) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                    contentDescription = "Toggle dark mode",
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }

            Box(contentAlignment = Alignment.Center) {
                IconButton(
                    onClick = onOpenCart,
                    modifier = Modifier.testTag("header_cart_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ShoppingBag,
                        contentDescription = "Open cart",
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }
                if (cartCount > 0) {
                    Surface(
                        color = MaterialTheme.colorScheme.primary,
                        contentColor = Color.White,
                        shape = CircleShape,
                        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.background),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .offset(x = (-6).dp, y = 6.dp)
                            .size(20.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = if (cartCount > 9) "9+" else cartCount.toString(),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = MonoFontFamily,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FloatingCartBar(
    itemCount: Int,
    totalUsd: Double,
    onClick: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.secondary,
        contentColor = MaterialTheme.colorScheme.onSecondary,
        shape = RoundedCornerShape(50),
        shadowElevation = 10.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .testTag("floating_cart_bar")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.primary,
                    contentColor = Color.White,
                    shape = CircleShape,
                    modifier = Modifier.size(28.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = itemCount.toString(),
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = MonoFontFamily,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }
                Text(
                    text = "View cart & checkout",
                    style = MaterialTheme.typography.labelLarge
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = CampusData.formatUsd(totalUsd),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold
                    )
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

private fun tabIcon(tab: CampusTab, selected: Boolean): ImageVector = when (tab) {
    CampusTab.HOME -> if (selected) Icons.Rounded.Home else Icons.Outlined.Home
    CampusTab.MENU -> if (selected) Icons.Rounded.RestaurantMenu else Icons.Outlined.RestaurantMenu
    CampusTab.ORDERS -> if (selected) Icons.Rounded.ReceiptLong else Icons.Outlined.ReceiptLong
    CampusTab.ABOUT -> if (selected) Icons.Rounded.Info else Icons.Outlined.Info
}

@Composable
private fun CampusBottomBar(
    currentTab: CampusTab,
    activeOrderCount: Int,
    onSelectTab: (CampusTab) -> Unit
) {
    val extras = CampusThemeExtras.colors
    Surface(
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, extras.cardBorder)
    ) {
        NavigationBar(
            containerColor = MaterialTheme.colorScheme.surface,
            tonalElevation = 0.dp,
            windowInsets = WindowInsets.navigationBars
        ) {
            CampusTab.entries.forEach { tab ->
                val selected = currentTab == tab
                NavigationBarItem(
                    selected = selected,
                    onClick = { onSelectTab(tab) },
                    icon = {
                        Box {
                            Icon(
                                imageVector = tabIcon(tab, selected),
                                contentDescription = tab.label
                            )
                            if (tab == CampusTab.ORDERS && activeOrderCount > 0) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .offset(x = 4.dp, y = (-2).dp)
                                        .size(9.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primary)
                                )
                            }
                        }
                    },
                    label = {
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            )
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    modifier = Modifier.testTag("nav_${tab.name.lowercase()}")
                )
            }
        }
    }
}

@Composable
private fun CampusSideRail(
    currentTab: CampusTab,
    activeOrderCount: Int,
    onSelectTab: (CampusTab) -> Unit
) {
    NavigationRail(
        containerColor = MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .fillMaxHeight()
            .statusBarsPadding()
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        Spacer(modifier = Modifier.height(16.dp))
        CampusTab.entries.forEach { tab ->
            val selected = currentTab == tab
            NavigationRailItem(
                selected = selected,
                onClick = { onSelectTab(tab) },
                icon = {
                    Box {
                        Icon(
                            imageVector = tabIcon(tab, selected),
                            contentDescription = tab.label
                        )
                        if (tab == CampusTab.ORDERS && activeOrderCount > 0) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .offset(x = 4.dp, y = (-2).dp)
                                    .size(9.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary)
                            )
                        }
                    }
                },
                label = { Text(tab.label) },
                colors = NavigationRailItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                ),
                modifier = Modifier.testTag("rail_${tab.name.lowercase()}")
            )
        }
    }
}
