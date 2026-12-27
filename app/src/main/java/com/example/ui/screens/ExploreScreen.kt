package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.Product
import com.example.data.model.ProductCatalog
import com.example.ui.components.CurrencyFormatter
import com.example.ui.components.EmptyState3D
import com.example.ui.components.ProductCard3D
import com.example.ui.theme.MomoBlush
import com.example.ui.theme.MomoMagenta
import com.example.ui.viewmodel.CatalogFilterState
import com.example.ui.viewmodel.SortOption

@Composable
fun ExploreScreen(
    filterState: CatalogFilterState,
    products: List<Product>,
    favoriteIds: Set<String>,
    onQueryChange: (String) -> Unit,
    onCategorySelect: (String) -> Unit,
    onBrandSelect: (String) -> Unit,
    onPriceRangeChange: (Long, Long) -> Unit,
    onSortSelect: (SortOption) -> Unit,
    onResetFilters: () -> Unit,
    onProductClick: (Product) -> Unit,
    onFavoriteToggle: (Product) -> Unit,
    onAddToCart: (Product) -> Unit
) {
    var showAdvancedFilter by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Top Search & Filter Bar
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = filterState.query,
                        onValueChange = onQueryChange,
                        placeholder = { Text("ຄົ້ນຫາຊື່ສິນຄ້າ, ຍີ່ຫໍ້...") },
                        leadingIcon = {
                            Icon(Icons.Rounded.Search, contentDescription = null, tint = MomoMagenta)
                        },
                        trailingIcon = {
                            if (filterState.query.isNotEmpty()) {
                                IconButton(onClick = { onQueryChange("") }) {
                                    Icon(Icons.Rounded.Close, contentDescription = "ລຶບຄຳຄົ້ນຫາ")
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MomoMagenta,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("explore_search_input")
                    )
                    IconButton(
                        onClick = { showAdvancedFilter = !showAdvancedFilter },
                        modifier = Modifier.testTag("toggle_filter_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.FilterList,
                            contentDescription = "ຕົວກອງຂັ້ນສູງ",
                            tint = if (showAdvancedFilter) MomoMagenta else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                // Category Chips
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(ProductCatalog.categories, key = { it.id }) { cat ->
                        val selected = filterState.selectedCategoryId == cat.id
                        FilterChip(
                            selected = selected,
                            onClick = { onCategorySelect(cat.id) },
                            label = { Text(cat.name) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MomoMagenta,
                                selectedLabelColor = Color.White
                            ),
                            modifier = Modifier.testTag("cat_chip_${cat.id}")
                        )
                    }
                }

                if (showAdvancedFilter) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "ຍີ່ຫໍ້",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(ProductCatalog.brands, key = { it }) { brand ->
                                val selected = filterState.selectedBrand == brand
                                FilterChip(
                                    selected = selected,
                                    onClick = { onBrandSelect(brand) },
                                    label = { Text(brand) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MomoBlush,
                                        selectedLabelColor = MomoMagenta
                                    )
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "ຊ່ວງລາຄາ (ກີບ)",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${CurrencyFormatter.formatVnd(filterState.minPrice)} - ${CurrencyFormatter.formatVnd(filterState.maxPrice)}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MomoMagenta,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        RangeSlider(
                            value = (filterState.minPrice / 1_000_000f)..(filterState.maxPrice / 1_000_000f),
                            onValueChange = { range ->
                                onPriceRangeChange(
                                    (range.start * 1_000_000L).toLong(),
                                    (range.endInclusive * 1_000_000L).toLong()
                                )
                            },
                            valueRange = 0f..35f,
                            colors = SliderDefaults.colors(
                                thumbColor = MomoMagenta,
                                activeTrackColor = MomoMagenta
                            )
                        )

                        Text(
                            text = "ຈັດລຽງຕາມ",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(SortOption.entries, key = { it.name }) { opt ->
                                val selected = filterState.sortOption == opt
                                FilterChip(
                                    selected = selected,
                                    onClick = { onSortSelect(opt) },
                                    label = { Text(opt.label) }
                                )
                            }
                        }
                    }
                }

                // Result summary & quick reset
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${products.size} ລາຍການທີ່ພົບ",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Medium
                    )
                    TextButton(onClick = onResetFilters) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.size(4.dp))
                        Text("ລ້າງຕົວກອງ")
                    }
                }
            }
        }

        if (products.isEmpty()) {
            EmptyState3D(
                icon = Icons.Rounded.SearchOff,
                title = "ບໍ່ພົບສິນຄ້າ",
                subtitle = "ລອງໃຊ້ຄຳຄົ້ນຫາອື່ນ, ປ່ຽນຍີ່ຫໍ້ ຫຼື ຂະຫຍາຍຊ່ວງລາຄາ.",
                actionLabel = "ລ້າງຕົວກອງ",
                onAction = onResetFilters
            )
        } else {
            val rows = products.chunked(2)
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(rows) { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        pair.forEach { product ->
                            ProductCard3D(
                                product = product,
                                isFavorite = favoriteIds.contains(product.id),
                                onProductClick = { onProductClick(product) },
                                onFavoriteClick = { onFavoriteToggle(product) },
                                onAddToCart = { onAddToCart(product) },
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
