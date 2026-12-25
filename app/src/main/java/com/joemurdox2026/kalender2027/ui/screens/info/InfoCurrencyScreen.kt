package com.joemurdox2026.kalender2027.ui.screens.info

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CurrencyExchange
import androidx.compose.material.icons.filled.Policy
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.joemurdox2026.kalender2027.domain.model.ExchangeRateInfo
import com.joemurdox2026.kalender2027.domain.model.Holiday
import com.joemurdox2026.kalender2027.domain.model.HolidayCategory
import com.joemurdox2026.kalender2027.domain.model.PolicyMetadata
import com.joemurdox2026.kalender2027.ui.screens.calendar.HolidayAgendaCard
import com.joemurdox2026.kalender2027.ui.theme.CardWhite
import com.joemurdox2026.kalender2027.ui.theme.CorpGreenEnd
import com.joemurdox2026.kalender2027.ui.theme.CorpGreenStart
import com.joemurdox2026.kalender2027.ui.theme.DarkText
import com.joemurdox2026.kalender2027.ui.theme.EmeraldAccent
import com.joemurdox2026.kalender2027.ui.theme.EmeraldBorder
import com.joemurdox2026.kalender2027.ui.theme.MutedText
import com.joemurdox2026.kalender2027.ui.theme.NavyPrimary
import com.joemurdox2026.kalender2027.ui.theme.NavySecondary
import com.joemurdox2026.kalender2027.ui.theme.ScreenBackground
import com.joemurdox2026.kalender2027.ui.theme.SubtleBorder
import com.joemurdox2026.kalender2027.util.DateUtils

@Composable
fun InfoCurrencyScreen(
    exchangeRate: ExchangeRateInfo?,
    isRefreshingRate: Boolean,
    policyMetadata: PolicyMetadata,
    isSyncingPolicy: Boolean,
    policySyncMessage: String?,
    holidays: List<Holiday>,
    onRefreshRate: () -> Unit,
    onCheckPolicyUpdate: () -> Unit,
    onHolidayClick: (Holiday) -> Unit
) {
    val liburCount = holidays.count { it.category == HolidayCategory.LIBUR_NASIONAL }
    val cutiCount = holidays.count { it.category == HolidayCategory.CUTI_BERSAMA }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ScreenBackground)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(NavyPrimary, NavySecondary)))
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Text(
                text = "Info & Kurs",
                style = MaterialTheme.typography.headlineSmall,
                color = Color.White
            )
            Text(
                text = "Kurs USD/IDR, Kebijakan SKB 3 Menteri, & Daftar Libur 2027",
                style = MaterialTheme.typography.bodySmall,
                color = EmeraldAccent
            )
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // USD/IDR Currency Widget Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Brush.linearGradient(listOf(CorpGreenStart, CorpGreenEnd, NavyPrimary)))
                            .padding(18.dp)
                    ) {
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Filled.CurrencyExchange,
                                        contentDescription = null,
                                        tint = EmeraldAccent,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Kurs Dollar AS ke Rupiah",
                                        color = Color.White,
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                }
                                IconButton(
                                    onClick = onRefreshRate,
                                    enabled = !isRefreshingRate,
                                    modifier = Modifier.size(34.dp)
                                ) {
                                    if (isRefreshingRate) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(18.dp),
                                            strokeWidth = 2.dp,
                                            color = EmeraldAccent
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Filled.Refresh,
                                            contentDescription = "Perbarui kurs",
                                            tint = EmeraldAccent
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Text(
                                text = "1 USD =",
                                color = EmeraldAccent,
                                style = MaterialTheme.typography.labelLarge
                            )
                            Text(
                                text = exchangeRate?.let { DateUtils.formatIdr(it.usdToIdr) } ?: "Memuat kurs...",
                                color = Color.White,
                                fontSize = 28.sp,
                                fontWeight = FontWeight.ExtraBold
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Terakhir diperbarui: ${exchangeRate?.fetchedAtLabel ?: "-"}",
                                    color = Color.White.copy(alpha = 0.85f),
                                    style = MaterialTheme.typography.labelSmall
                                )
                                if (exchangeRate?.isOfflineCache == true) {
                                    Surface(
                                        color = Color.White.copy(alpha = 0.16f),
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(
                                            text = "Cache Offline",
                                            color = EmeraldAccent,
                                            style = MaterialTheme.typography.labelSmall,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }

                            if (exchangeRate != null) {
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Sumber: ${exchangeRate.source} (Ref: ${exchangeRate.rateDate})",
                                    color = Color.White.copy(alpha = 0.72f),
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                        }
                    }
                }
            }

            // Government Policy Card (SKB 3 Menteri)
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = CardWhite),
                    border = BorderStroke(1.dp, if (policyMetadata.hasNewRevision) EmeraldBorder else SubtleBorder)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.Policy,
                                    contentDescription = null,
                                    tint = NavyPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Kebijakan Pemerintah",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = DarkText
                                )
                            }

                            if (policyMetadata.hasNewRevision) {
                                Surface(
                                    color = CorpGreenStart.copy(alpha = 0.12f),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Verified,
                                            contentDescription = null,
                                            tint = CorpGreenStart,
                                            modifier = Modifier.size(12.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "Kebijakan Diperbarui",
                                            color = CorpGreenStart,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = policyMetadata.skbNumber,
                            style = MaterialTheme.typography.bodyMedium,
                            color = DarkText,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Versi: ${policyMetadata.version} • Sumber: ${policyMetadata.source}\nTerakhir cek: ${policyMetadata.lastCheckedLabel}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedText
                        )

                        if (!policySyncMessage.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Surface(
                                color = CorpGreenStart.copy(alpha = 0.08f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = policySyncMessage,
                                    color = CorpGreenStart,
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Button(
                            onClick = onCheckPolicyUpdate,
                            enabled = !isSyncingPolicy,
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 44.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary)
                        ) {
                            if (isSyncingPolicy) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp,
                                    color = EmeraldAccent
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Memeriksa Pembaruan...")
                            } else {
                                Icon(
                                    imageVector = Icons.Filled.Sync,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                    tint = EmeraldAccent
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Cek Pembaruan SKB 3 Menteri")
                            }
                        }
                    }
                }
            }

            // Summary Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Daftar Libur & Sejarah 2027",
                        style = MaterialTheme.typography.titleLarge,
                        color = NavyPrimary
                    )
                    Text(
                        text = "$liburCount Libur • $cutiCount Cuti",
                        style = MaterialTheme.typography.labelSmall,
                        color = CorpGreenStart,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            items(holidays, key = { it.date }) { holiday ->
                HolidayAgendaCard(
                    holiday = holiday,
                    onClick = { onHolidayClick(holiday) }
                )
            }

            item { Spacer(modifier = Modifier.height(8.dp)) }
        }
    }
}
