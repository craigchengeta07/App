package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.CampusData
import com.example.ui.CampusUiState
import com.example.ui.components.CampusPillBadge
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.HighlightedHeadline
import com.example.ui.components.MenuFoodImage
import com.example.ui.components.QuantityStepper
import com.example.ui.theme.CampusThemeExtras
import com.example.ui.theme.MonoFontFamily

@Composable
fun MenuScreen(
    uiState: CampusUiState,
    onSearchChange: (String) -> Unit,
    onSelectOutlet: (String?) -> Unit,
    onSelectCategory: (String) -> Unit,
    onToggleFavoritesFilter: () -> Unit,
    onClearFilters: () -> Unit,
    onAddToCart: (CampusData.MenuItem) -> Unit,
    onUpdateQty: (String, Int) -> Unit,
    onToggleFavorite: (CampusData.MenuItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val filter = uiState.menuFilter
    val filteredItems = remember(
        filter.searchQuery,
        filter.selectedOutletId,
        filter.selectedCategory,
        filter.favoritesOnly,
        uiState.favoriteIds
    ) {
        uiState.filteredMenuItems
    }
    val cartQtyMap = remember(uiState.cartLines) {
        uiState.cartLines.associate { it.item.id to it.quantity }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(
            top = 12.dp,
            bottom = if (uiState.cartItemCount > 0) 112.dp else 28.dp
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Header + Search
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                HighlightedHeadline(
                    prefix = "Campus ",
                    highlighted = "menu.",
                    style = MaterialTheme.typography.displayMedium
                )
                OutlinedTextField(
                    value = filter.searchQuery,
                    onValueChange = onSearchChange,
                    placeholder = {
                        Text("Search sadza, burgers, coffee, or outlet...")
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = "Search menu"
                        )
                    },
                    trailingIcon = {
                        if (filter.searchQuery.isNotEmpty()) {
                            IconButton(
                                onClick = { onSearchChange("") },
                                modifier = Modifier.testTag("clear_search_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Clear search"
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(50),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = CampusThemeExtras.colors.cardBorder
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("menu_search_input")
                )
            }
        }

        // Outlet Filter Row
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
            ) {
                item {
                    val selected = filter.selectedOutletId == null
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectOutlet(null) },
                        label = { Text("All outlets") },
                        shape = RoundedCornerShape(50),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.secondary,
                            selectedLabelColor = MaterialTheme.colorScheme.onSecondary
                        ),
                        modifier = Modifier.testTag("filter_outlet_all")
                    )
                }
                items(CampusData.outlets, key = { it.id }) { outlet ->
                    val selected = filter.selectedOutletId == outlet.id
                    FilterChip(
                        selected = selected,
                        onClick = {
                            onSelectOutlet(if (selected) null else outlet.id)
                        },
                        label = { Text("${outlet.indexLabel} · ${outlet.shortName}") },
                        shape = RoundedCornerShape(50),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.secondary,
                            selectedLabelColor = MaterialTheme.colorScheme.onSecondary
                        ),
                        modifier = Modifier.testTag("filter_outlet_${outlet.id}")
                    )
                }
            }
        }

        // Category + Favourites Filter Row
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
            ) {
                item {
                    FilterChip(
                        selected = filter.favoritesOnly,
                        onClick = onToggleFavoritesFilter,
                        leadingIcon = {
                            Icon(
                                imageVector = if (filter.favoritesOnly) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        label = { Text("Favourites (${uiState.favoriteIds.size})") },
                        shape = RoundedCornerShape(50),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                            selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier.testTag("filter_favorites")
                    )
                }
                items(CampusData.categories, key = { it }) { cat ->
                    val selected = !filter.favoritesOnly && filter.selectedCategory == cat
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectCategory(cat) },
                        label = { Text(cat) },
                        shape = RoundedCornerShape(50),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                        ),
                        modifier = Modifier.testTag("filter_category_${cat.lowercase().replace(" ", "_")}")
                    )
                }
            }
        }

        // Result count row
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${filteredItems.size} item${if (filteredItems.size == 1) "" else "s"} available",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = MonoFontFamily,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
                if (filter.searchQuery.isNotEmpty() || filter.selectedOutletId != null ||
                    filter.selectedCategory != "All" || filter.favoritesOnly
                ) {
                    Text(
                        text = "Reset filters",
                        style = MaterialTheme.typography.labelLarge.copy(
                            color = MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier
                            .clickable(onClick = onClearFilters)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                            .testTag("reset_filters_button")
                    )
                }
            }
        }

        // Empty state or Food Cards
        if (filteredItems.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 680.dp)
                        .padding(horizontal = 20.dp)
                ) {
                    EmptyStateCard(
                        icon = if (filter.favoritesOnly) Icons.Rounded.FavoriteBorder else Icons.Rounded.SearchOff,
                        title = if (filter.favoritesOnly) "No favourites saved yet" else "No matching meals found",
                        description = if (filter.favoritesOnly) {
                            "Tap the heart on any dish or drink to save it here for quick reordering."
                        } else {
                            "Try another search word or clear the active outlet and category filters."
                        },
                        actionLabel = "Show full menu",
                        onActionClick = onClearFilters
                    )
                }
            }
        } else {
            items(filteredItems, key = { it.id }) { item ->
                MenuFoodCard(
                    item = item,
                    quantityInCart = cartQtyMap[item.id] ?: 0,
                    isFavorite = uiState.favoriteIds.contains(item.id),
                    onAdd = { onAddToCart(item) },
                    onUpdateQty = { qty -> onUpdateQty(item.id, qty) },
                    onToggleFav = { onToggleFavorite(item) },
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
private fun MenuFoodCard(
    item: CampusData.MenuItem,
    quantityInCart: Int,
    isFavorite: Boolean,
    onAdd: () -> Unit,
    onUpdateQty: (Int) -> Unit,
    onToggleFav: () -> Unit,
    modifier: Modifier = Modifier
) {
    val outlet = remember(item.outletId) { CampusData.outletById(item.outletId) }
    val extras = CampusThemeExtras.colors

    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, extras.cardBorder),
        modifier = modifier.testTag("menu_card_${item.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.Top
            ) {
                Box(modifier = Modifier.width(112.dp)) {
                    MenuFoodImage(
                        imageRes = item.imageRes,
                        contentDescription = item.name,
                        aspectRatioValue = 1f,
                        cornerRadius = 18.dp,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (item.badgeText != null) {
                        CampusPillBadge(
                            text = item.badgeText,
                            containerColor = MaterialTheme.colorScheme.secondary,
                            contentColor = MaterialTheme.colorScheme.onSecondary,
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(6.dp)
                        )
                    }
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = outlet?.shortName?.uppercase().orEmpty(),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = MonoFontFamily,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                ),
                                maxLines = 1
                            )
                            Text(
                                text = "· ${item.category}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                        IconButton(
                            onClick = onToggleFav,
                            modifier = Modifier.testTag("fav_button_${item.id}")
                        ) {
                            Icon(
                                imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                contentDescription = "Toggle favourite for ${item.name}",
                                tint = if (isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                    Text(
                        text = item.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = item.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = CampusData.formatUsd(item.priceUsd),
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    CampusPillBadge(
                        text = "~${item.prepMinutes}m",
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        icon = Icons.Rounded.Schedule
                    )
                }
                if (quantityInCart == 0) {
                    Button(
                        onClick = onAdd,
                        shape = RoundedCornerShape(50),
                        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
                        modifier = Modifier.testTag("add_cart_${item.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Add to cart")
                    }
                } else {
                    QuantityStepper(
                        quantity = quantityInCart,
                        onDecrease = { onUpdateQty(quantityInCart - 1) },
                        onIncrease = { onUpdateQty(quantityInCart + 1) }
                    )
                }
            }
        }
    }
}
