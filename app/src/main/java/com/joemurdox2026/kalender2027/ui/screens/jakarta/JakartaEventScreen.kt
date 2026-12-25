package com.joemurdox2026.kalender2027.ui.screens.jakarta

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
import com.joemurdox2026.kalender2027.domain.model.EventCategory
import com.joemurdox2026.kalender2027.domain.model.JakartaEvent
import com.joemurdox2026.kalender2027.ui.FeedUiState
import com.joemurdox2026.kalender2027.ui.theme.CardWhite
import com.joemurdox2026.kalender2027.ui.theme.CorpGreenStart
import com.joemurdox2026.kalender2027.ui.theme.DarkText
import com.joemurdox2026.kalender2027.ui.theme.EmeraldAccent
import com.joemurdox2026.kalender2027.ui.theme.EmeraldBorder
import com.joemurdox2026.kalender2027.ui.theme.HolidayBg
import com.joemurdox2026.kalender2027.ui.theme.HolidayCrimson
import com.joemurdox2026.kalender2027.ui.theme.MutedText
import com.joemurdox2026.kalender2027.ui.theme.NavyPrimary
import com.joemurdox2026.kalender2027.ui.theme.NavySecondary
import com.joemurdox2026.kalender2027.ui.theme.ScreenBackground
import com.joemurdox2026.kalender2027.ui.theme.SubtleBorder
import com.joemurdox2026.kalender2027.ui.theme.UrgencyInfo
import com.joemurdox2026.kalender2027.ui.theme.UrgencyInfoBg
import com.joemurdox2026.kalender2027.util.SafeUrlHelper

@Composable
fun JakartaEventScreen(
    state: FeedUiState<JakartaEvent>,
    selectedFilter: EventCategory,
    onFilterSelected: (EventCategory) -> Unit,
    onRefresh: () -> Unit
) {
    val context = LocalContext.current
    val filteredItems = if (selectedFilter == EventCategory.SEMUA) {
        state.items
    } else {
        state.items.filter { it.category == selectedFilter }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ScreenBackground)
    ) {
        // Navy Header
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
                    text = "Jakarta & Event",
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color.White
                )
                Text(
                    text = "Pantauan demo, konser musik, & agenda besar Jakarta",
                    style = MaterialTheme.typography.bodySmall,
                    color = EmeraldAccent
                )
            }
            IconButton(
                onClick = onRefresh,
                enabled = !state.isLoading
            ) {
                if (state.isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = EmeraldAccent
                    )
                } else {
                    Icon(
                        imageVector = Icons.Filled.Refresh,
                        contentDescription = "Segarkan berita Jakarta",
                        tint = EmeraldAccent
                    )
                }
            }
        }

        // Category Filter Row
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(EventCategory.entries) { category ->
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
                        selectedContainerColor = CorpGreenStart,
                        selectedLabelColor = EmeraldAccent,
                        containerColor = CardWhite,
                        labelColor = DarkText
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = selected,
                        borderColor = SubtleBorder,
                        selectedBorderColor = EmeraldBorder
                    )
                )
            }
        }

        if (state.isOfflineFallback) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                color = UrgencyInfoBg,
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(
                    text = "Mode offline: menampilkan panduan terkurasi. Tekan tombol Refresh saat online untuk menarik RSS berita terkini.",
                    style = MaterialTheme.typography.bodySmall,
                    color = UrgencyInfo,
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
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = CardWhite),
                        border = BorderStroke(1.dp, SubtleBorder)
                    ) {
                        Text(
                            text = "Belum ada berita untuk kategori ${selectedFilter.label}.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedText,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            } else {
                items(filteredItems, key = { it.id }) { event ->
                    JakartaEventCard(
                        event = event,
                        onOpenSource = { SafeUrlHelper.openSafeUrl(context, event.url) }
                    )
                }
            }
        }
    }
}

@Composable
private fun JakartaEventCard(
    event: JakartaEvent,
    onOpenSource: () -> Unit
) {
    val (badgeBg, badgeText) = when (event.category) {
        EventCategory.DEMO -> HolidayBg to HolidayCrimson
        EventCategory.KONSER -> CorpGreenStart.copy(alpha = 0.12f) to CorpGreenStart
        else -> UrgencyInfoBg to UrgencyInfo
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        border = BorderStroke(1.dp, SubtleBorder)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = badgeBg,
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = event.category.label,
                        color = badgeText,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                Text(
                    text = event.publishedAt,
                    style = MaterialTheme.typography.labelSmall,
                    color = MutedText
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = event.title,
                style = MaterialTheme.typography.titleMedium,
                color = DarkText,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = event.summary,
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
                    text = event.source,
                    style = MaterialTheme.typography.labelSmall,
                    color = NavySecondary,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                TextButton(onClick = onOpenSource) {
                    Text("Baca Sumber", style = MaterialTheme.typography.labelLarge, color = NavyPrimary)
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
