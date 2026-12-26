package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material.icons.filled.ViewAgenda
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.Category
import com.example.data.model.Listing
import com.example.data.model.OwnerProfile
import com.example.data.model.ProductCondition
import com.example.data.model.SearchFilters
import com.example.data.model.SearchSortKey
import com.example.data.repository.IranCitiesData
import com.example.data.util.formatCompactToman
import com.example.data.util.toPersianDigits
import com.example.ui.components.ListingGridCard
import com.example.ui.components.ListingHorizontalCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    categories: List<Category>,
    filteredListings: List<Listing>,
    owners: Map<String, OwnerProfile>,
    favorites: Set<String>,
    filters: SearchFilters,
    onUpdateFilters: ((SearchFilters) -> SearchFilters) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onSelectListing: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var showFilterSheet by remember { mutableStateOf(false) }
    var showCitySheet by remember { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxSize()) {
        // Search Header
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "جستجوی آگهی‌ها",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold
            )

            OutlinedTextField(
                value = filters.query,
                onValueChange = { q -> onUpdateFilters { it.copy(query = q) } },
                placeholder = { Text("جستجو در عنوان، برند یا محله…") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                trailingIcon = {
                    if (filters.query.isNotEmpty()) {
                        IconButton(onClick = { onUpdateFilters { it.copy(query = "") } }) {
                            Icon(Icons.Filled.Close, contentDescription = "پاک کردن")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("search_screen_input")
            )

            // City + Filter + Grid/List Controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = { showCitySheet = true },
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier.testTag("search_city_picker_btn")
                ) {
                    Icon(Icons.Filled.LocationOn, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(filters.city, style = MaterialTheme.typography.labelMedium)
                }

                OutlinedButton(
                    onClick = { showFilterSheet = true },
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier.testTag("search_filter_btn")
                ) {
                    Icon(Icons.Filled.FilterList, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("فیلتر و مرتب‌سازی", style = MaterialTheme.typography.labelMedium)
                }

                Spacer(Modifier.weight(1f))

                IconButton(
                    onClick = { onUpdateFilters { it.copy(isListMode = !it.isListMode) } },
                    modifier = Modifier.testTag("search_view_mode_btn")
                ) {
                    Icon(
                        imageVector = if (filters.isListMode) Icons.Filled.GridView else Icons.Filled.ViewAgenda,
                        contentDescription = "تغییر نما"
                    )
                }
            }
        }

        // Category Chips
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                FilterChip(
                    selected = filters.categoryId == "all",
                    onClick = { onUpdateFilters { it.copy(categoryId = "all") } },
                    label = { Text("همه") }
                )
            }
            items(categories, key = { it.id }) { cat ->
                FilterChip(
                    selected = filters.categoryId == cat.id,
                    onClick = { onUpdateFilters { it.copy(categoryId = cat.id) } },
                    label = { Text("${cat.shortName} (${toPersianDigits(cat.count)})") }
                )
            }
        }

        // Result count bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${toPersianDigits(filteredListings.size)} آگهی پیدا شد",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "مرتب‌سازی: ${filters.sortBy.labelFa}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary
            )
        }

        // Results
        if (filteredListings.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.SearchOff,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(56.dp)
                    )
                    Text("آگهی‌ای با این فیلترها پیدا نشد", style = MaterialTheme.typography.titleMedium)
                    TextButton(onClick = { onUpdateFilters { SearchFilters() } }) {
                        Text("پاک کردن همه فیلترها")
                    }
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                if (filters.isListMode) {
                    items(filteredListings, key = { it.id }) { listing ->
                        ListingHorizontalCard(
                            listing = listing,
                            owner = owners[listing.ownerId],
                            isFavorite = listing.id in favorites,
                            onToggleFavorite = { onToggleFavorite(listing.id) },
                            onClick = { onSelectListing(listing.id) }
                        )
                    }
                } else {
                    val rows = filteredListings.chunked(2)
                    items(rows) { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            pair.forEach { listing ->
                                ListingGridCard(
                                    listing = listing,
                                    owner = owners[listing.ownerId],
                                    isFavorite = listing.id in favorites,
                                    onToggleFavorite = { onToggleFavorite(listing.id) },
                                    onClick = { onSelectListing(listing.id) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (pair.size == 1) {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }

    // City Picker Sheet
    if (showCitySheet) {
        ModalBottomSheet(
            onDismissRequest = { showCitySheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 24.dp)
            ) {
                Text(
                    "انتخاب شهر",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
                LazyColumn(modifier = Modifier.height(340.dp)) {
                    items(IranCitiesData.CITY_FILTER_NAMES) { cityName ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onUpdateFilters { it.copy(city = cityName) }
                                    showCitySheet = false
                                }
                                .padding(vertical = 12.dp, horizontal = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = cityName,
                                style = MaterialTheme.typography.bodyLarge,
                                color = if (filters.city == cityName) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                fontWeight = if (filters.city == cityName) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }
            }
        }
    }

    // Advanced Filter Sheet
    if (showFilterSheet) {
        ModalBottomSheet(
            onDismissRequest = { showFilterSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text("فیلترها و مرتب‌سازی", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)

                Text("مرتب‌سازی", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(SearchSortKey.entries) { sort ->
                        FilterChip(
                            selected = filters.sortBy == sort,
                            onClick = { onUpdateFilters { it.copy(sortBy = sort) } },
                            label = { Text(sort.labelFa) }
                        )
                    }
                }

                Text("وضعیت کالا", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = filters.condition == null,
                            onClick = { onUpdateFilters { it.copy(condition = null) } },
                            label = { Text("همه") }
                        )
                    }
                    items(ProductCondition.entries) { cond ->
                        FilterChip(
                            selected = filters.condition == cond,
                            onClick = { onUpdateFilters { it.copy(condition = cond) } },
                            label = { Text(cond.labelFa) }
                        )
                    }
                }

                Column {
                    Text(
                        "حداکثر اجاره روزانه: ${formatCompactToman(filters.maxPrice)}",
                        style = MaterialTheme.typography.titleSmall
                    )
                    Slider(
                        value = filters.maxPrice.toFloat(),
                        onValueChange = { v -> onUpdateFilters { it.copy(maxPrice = v.toLong()) } },
                        valueRange = 200_000f..10_000_000f
                    )
                }

                Column {
                    Text(
                        "حداکثر ودیعه: ${formatCompactToman(filters.maxDeposit)}",
                        style = MaterialTheme.typography.titleSmall
                    )
                    Slider(
                        value = filters.maxDeposit.toFloat(),
                        onValueChange = { v -> onUpdateFilters { it.copy(maxDeposit = v.toLong()) } },
                        valueRange = 1_000_000f..60_000_000f
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("فقط مالکان احراز هویت‌شده", style = MaterialTheme.typography.bodyMedium)
                    Switch(
                        checked = filters.verifiedOnly,
                        onCheckedChange = { checked -> onUpdateFilters { it.copy(verifiedOnly = checked) } }
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            onUpdateFilters { SearchFilters() }
                            showFilterSheet = false
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("بازنشانی")
                    }
                    Button(
                        onClick = { showFilterSheet = false },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("اعمال فیلتر")
                    }
                }
            }
        }
    }
}
