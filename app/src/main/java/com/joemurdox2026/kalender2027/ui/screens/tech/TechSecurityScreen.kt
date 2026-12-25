package com.joemurdox2026.kalender2027.ui.screens.tech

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.joemurdox2026.kalender2027.domain.model.TechCategory
import com.joemurdox2026.kalender2027.domain.model.TechSecurityItem
import com.joemurdox2026.kalender2027.domain.model.UrgencyLevel
import com.joemurdox2026.kalender2027.ui.FeedUiState
import com.joemurdox2026.kalender2027.ui.theme.CardWhite
import com.joemurdox2026.kalender2027.ui.theme.DarkText
import com.joemurdox2026.kalender2027.ui.theme.GoldBright
import com.joemurdox2026.kalender2027.ui.theme.GoldPrimary
import com.joemurdox2026.kalender2027.ui.theme.GoldSoftBg
import com.joemurdox2026.kalender2027.ui.theme.GoldTextDark
import com.joemurdox2026.kalender2027.ui.theme.MutedText
import com.joemurdox2026.kalender2027.ui.theme.NavyPrimary
import com.joemurdox2026.kalender2027.ui.theme.NavySecondary
import com.joemurdox2026.kalender2027.ui.theme.ScreenBackground
import com.joemurdox2026.kalender2027.ui.theme.SubtleBorder
import com.joemurdox2026.kalender2027.ui.theme.UrgencyHigh
import com.joemurdox2026.kalender2027.ui.theme.UrgencyHighBg
import com.joemurdox2026.kalender2027.ui.theme.UrgencyInfo
import com.joemurdox2026.kalender2027.ui.theme.UrgencyInfoBg
import com.joemurdox2026.kalender2027.ui.theme.UrgencyMedium
import com.joemurdox2026.kalender2027.ui.theme.UrgencyMediumBg
import com.joemurdox2026.kalender2027.util.DateUtils
import com.joemurdox2026.kalender2027.util.SafeUrlHelper

@Composable
fun TechSecurityScreen(
    selectedMonth: Int,
    state: FeedUiState<TechSecurityItem>,
    selectedFilter: TechCategory,
    onFilterSelected: (TechCategory) -> Unit,
    onRefresh: () -> Unit
) {
    val context = LocalContext.current
    val monthLabel = "${DateUtils.monthName(selectedMonth)} 2027"
    val filteredItems = if (selectedFilter == TechCategory.SEMUA) {
        state.items
    } else {
        state.items.filter { it.category == selectedFilter }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ScreenBackground)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(NavyPrimary, NavySecondary)))
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Tech & Security",
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(4.dp))
                Surface(
                    color = GoldPrimary.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, GoldPrimary)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CalendarMonth,
                            contentDescription = null,
                            tint = GoldBright,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "Bulan dipilih: $monthLabel",
                            color = GoldBright,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
            IconButton(
                onClick = onRefresh,
                enabled = !state.isLoading
            ) {
                if (state.isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = GoldPrimary
                    )
                } else {
                    Icon(
                        imageVector = Icons.Filled.Refresh,
                        contentDescription = "Segarkan radar Tech & Security",
                        tint = GoldPrimary
                    )
                }
            }
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(TechCategory.entries) { category ->
                val selected = category == selectedFilter
                FilterChip(
                    selected = selected,
                    onClick = { onFilterSelected(category) },
                    label = {
                        Text(
                            text = category.label,
                            style = MaterialTheme.typography.labelLarge
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = NavyPrimary,
                        selectedLabelColor = GoldBright,
                        containerColor = CardWhite,
                        labelColor = DarkText
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = selected,
                        borderColor = SubtleBorder,
                        selectedBorderColor = NavyPrimary
                    )
                )
            }
        }

        if (state.isOfflineFallback) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                color = GoldSoftBg,
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = "Mode offline: menampilkan ringkasan agenda $monthLabel. Tekan Refresh saat online untuk feed keamanan terbaru.",
                    style = MaterialTheme.typography.bodySmall,
                    color = GoldTextDark,
                    modifier = Modifier.padding(10.dp)
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (state.isLoading && state.items.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = NavyPrimary)
                    }
                }
            } else if (filteredItems.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = CardWhite),
                        border = BorderStroke(1.dp, SubtleBorder)
                    ) {
                        Text(
                            text = "Tidak ada item kategori ${selectedFilter.label} untuk $monthLabel.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedText,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            } else {
                items(filteredItems, key = { it.id }) { item ->
                    TechSecurityCard(
                        item = item,
                        onOpenSource = { SafeUrlHelper.openSafeUrl(context, item.url) }
                    )
                }
            }
        }
    }
}

@Composable
private fun TechSecurityCard(
    item: TechSecurityItem,
    onOpenSource: () -> Unit
) {
    val (urgencyBg, urgencyText) = when (item.urgency) {
        UrgencyLevel.TINGGI -> UrgencyHighBg to UrgencyHigh
        UrgencyLevel.SEDANG -> UrgencyMediumBg to UrgencyMedium
        UrgencyLevel.INFO -> UrgencyInfoBg to UrgencyInfo
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        border = BorderStroke(1.dp, if (item.urgency == UrgencyLevel.TINGGI) UrgencyHigh.copy(alpha = 0.35f) else SubtleBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = NavyPrimary.copy(alpha = 0.08f),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = item.category.label,
                        color = NavyPrimary,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }

                Surface(
                    color = urgencyBg,
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = "Urgensi: ${item.urgency.label}",
                        color = urgencyText,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }

                Spacer(modifier = Modifier.weight(1f))

                Text(
                    text = item.publishedAt,
                    style = MaterialTheme.typography.labelSmall,
                    color = MutedText,
                    maxLines = 1
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = item.title,
                style = MaterialTheme.typography.titleMedium,
                color = DarkText,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = item.summary,
                style = MaterialTheme.typography.bodySmall,
                color = MutedText,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = item.source,
                    style = MaterialTheme.typography.labelSmall,
                    color = NavySecondary,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                TextButton(onClick = onOpenSource) {
                    Text("Buka Laporan", style = MaterialTheme.typography.labelLarge, color = NavyPrimary)
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp),
                        tint = NavyPrimary
                    )
                }
            }
        }
    }
}
