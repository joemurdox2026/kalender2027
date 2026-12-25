package com.joemurdox2026.kalender2027.ui.screens.info

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingUp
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.joemurdox2026.kalender2027.domain.model.CurrencyHistoryData
import com.joemurdox2026.kalender2027.domain.model.ExchangeRateInfo
import com.joemurdox2026.kalender2027.domain.model.ExchangeRatePoint
import com.joemurdox2026.kalender2027.ui.theme.CardWhite
import com.joemurdox2026.kalender2027.ui.theme.ChartLineNavy
import com.joemurdox2026.kalender2027.ui.theme.ChartNegative
import com.joemurdox2026.kalender2027.ui.theme.ChartPositive
import com.joemurdox2026.kalender2027.ui.theme.DarkText
import com.joemurdox2026.kalender2027.ui.theme.GoldDeep
import com.joemurdox2026.kalender2027.ui.theme.GoldSoftBg
import com.joemurdox2026.kalender2027.ui.theme.GoldTextDark
import com.joemurdox2026.kalender2027.ui.theme.MutedText
import com.joemurdox2026.kalender2027.ui.theme.NavyPrimary
import com.joemurdox2026.kalender2027.ui.theme.SubtleBorder
import com.joemurdox2026.kalender2027.util.DateUtils
import kotlin.math.abs

@Composable
fun InfoCurrencyScreen(
    selectedMonth: Int,
    exchangeRate: ExchangeRateInfo?,
    isRefreshingRate: Boolean,
    currencyHistory: CurrencyHistoryData?,
    isLoadingHistory: Boolean,
    onRefreshRate: () -> Unit
) {
    val monthLabel = "${DateUtils.monthName(selectedMonth)} 2027"
    val points = currencyHistory?.points.orEmpty()
    val firstRate = points.firstOrNull()?.rate
    val lastRate = points.lastOrNull()?.rate
    val delta = if (firstRate != null && lastRate != null) lastRate - firstRate else null
    val deltaPct = if (firstRate != null && firstRate > 0.0 && delta != null) (delta / firstRate) * 100.0 else null

    val minRate = points.minOfOrNull { it.rate }
    val maxRate = points.maxOfOrNull { it.rate }
    val avgRate = if (points.isNotEmpty()) points.map { it.rate }.average() else null

    // Clean white-dominated Kurs screen
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CardWhite)
    ) {
        // Minimal clean white top bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(CardWhite)
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Kurs USD / IDR",
                    style = MaterialTheme.typography.headlineSmall,
                    color = NavyPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.CalendarMonth,
                        contentDescription = null,
                        tint = MutedText,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = "Grafik bulan: $monthLabel",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedText
                    )
                }
            }

            Surface(
                color = Color(0xFFF1F5F9),
                shape = RoundedCornerShape(12.dp)
            ) {
                IconButton(
                    onClick = onRefreshRate,
                    enabled = !isRefreshingRate && !isLoadingHistory
                ) {
                    if (isRefreshingRate || isLoadingHistory) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = NavyPrimary
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = "Perbarui kurs",
                            tint = NavyPrimary
                        )
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(SubtleBorder)
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF8FAFC)),
            contentPadding = PaddingValues(18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Hero Rate Card (Clean White)
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = CardWhite),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    border = BorderStroke(1.dp, SubtleBorder)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "1 USD",
                                style = MaterialTheme.typography.labelLarge,
                                color = MutedText
                            )
                            if (exchangeRate?.isOfflineCache == true) {
                                Surface(
                                    color = GoldSoftBg,
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = "Cache Offline",
                                        color = GoldTextDark,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            } else {
                                Surface(
                                    color = Color(0xFFECFDF5),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = "Terbaru",
                                        color = ChartPositive,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = exchangeRate?.let { DateUtils.formatIdr(it.usdToIdr) } ?: "Memuat...",
                            color = NavyPrimary,
                            fontSize = 34.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = (-0.8).sp
                        )

                        if (delta != null && deltaPct != null) {
                            Spacer(modifier = Modifier.height(8.dp))
                            val isUp = delta >= 0.0
                            val tint = if (isUp) ChartPositive else ChartNegative
                            val bg = if (isUp) Color(0xFFECFDF5) else Color(0xFFFEF2F2)
                            Surface(color = bg, shape = RoundedCornerShape(8.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isUp) Icons.Filled.TrendingUp else Icons.Filled.TrendingDown,
                                        contentDescription = null,
                                        tint = tint,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    val sign = if (isUp) "+" else "-"
                                    Text(
                                        text = "$sign${DateUtils.formatIdr(abs(delta))} (${sign}${String.format("%.2f", abs(deltaPct))}%) pada ${DateUtils.monthName(selectedMonth)}",
                                        color = tint,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = "Terakhir diperbarui: ${exchangeRate?.fetchedAtLabel ?: "-"} • ${exchangeRate?.source ?: "Frankfurter API"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedText
                        )
                    }
                }
            }

            // Monthly Change Chart Card (Clean White)
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = CardWhite),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    border = BorderStroke(1.dp, SubtleBorder)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Grafik Perubahan",
                                style = MaterialTheme.typography.titleLarge,
                                color = NavyPrimary
                            )
                            Text(
                                text = "${DateUtils.monthShortName(selectedMonth)} ${currencyHistory?.yearShown ?: 2027}",
                                style = MaterialTheme.typography.labelLarge,
                                color = MutedText
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        currencyHistory?.let { hist ->
                            Text(
                                text = hist.note,
                                style = MaterialTheme.typography.bodySmall,
                                color = if (hist.isHistoricalReference) GoldTextDark else MutedText
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        if (isLoadingHistory && points.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(210.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(color = NavyPrimary)
                            }
                        } else if (points.size < 2) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(180.dp)
                                    .background(Color(0xFFF8FAFC), RoundedCornerShape(14.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Data grafik belum tersedia.\nTekan tombol Refresh saat online.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MutedText
                                )
                            }
                        } else {
                            UsdIdrLineChart(
                                points = points,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(210.dp)
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            // X-axis labels (start, middle, end)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                val mid = points[points.size / 2]
                                Text(
                                    text = "Tgl ${points.first().label}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MutedText
                                )
                                Text(
                                    text = "Tgl ${mid.label}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MutedText
                                )
                                Text(
                                    text = "Tgl ${points.last().label}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MutedText
                                )
                            }
                        }

                        if (minRate != null && maxRate != null && avgRate != null) {
                            Spacer(modifier = Modifier.height(18.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                StatPill(
                                    label = "Terendah",
                                    value = DateUtils.formatIdr(minRate),
                                    modifier = Modifier.weight(1f)
                                )
                                StatPill(
                                    label = "Rata-rata",
                                    value = DateUtils.formatIdr(avgRate),
                                    modifier = Modifier.weight(1f)
                                )
                                StatPill(
                                    label = "Tertinggi",
                                    value = DateUtils.formatIdr(maxRate),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(8.dp)) }
        }
    }
}

@Composable
private fun StatPill(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = Color(0xFFF8FAFC),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, SubtleBorder)
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MutedText
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.labelLarge,
                color = DarkText,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun UsdIdrLineChart(
    points: List<ExchangeRatePoint>,
    modifier: Modifier = Modifier
) {
    val minVal = points.minOf { it.rate }
    val maxVal = points.maxOf { it.rate }
    val range = (maxVal - minVal).takeIf { it > 0.0 } ?: 1.0

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val topPad = 14f
        val bottomPad = 14f
        val chartH = h - topPad - bottomPad
        val stepX = if (points.size > 1) w / (points.size - 1).toFloat() else w

        // Subtle horizontal dashed gridlines
        val dash = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)
        repeat(4) { i ->
            val y = topPad + (chartH * i / 3f)
            drawLine(
                color = Color(0xFFE2E8F0),
                start = Offset(0f, y),
                end = Offset(w, y),
                strokeWidth = 1.5f,
                pathEffect = dash
            )
        }

        val linePath = Path()
        val fillPath = Path()

        points.forEachIndexed { index, point ->
            val x = index * stepX
            val normalized = ((point.rate - minVal) / range).toFloat()
            val y = topPad + chartH * (1f - normalized)

            if (index == 0) {
                linePath.moveTo(x, y)
                fillPath.moveTo(x, h - bottomPad)
                fillPath.lineTo(x, y)
            } else {
                linePath.lineTo(x, y)
                fillPath.lineTo(x, y)
            }
        }

        fillPath.lineTo((points.size - 1) * stepX, h - bottomPad)
        fillPath.close()

        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
                colors = listOf(
                    ChartLineNavy.copy(alpha = 0.16f),
                    ChartLineNavy.copy(alpha = 0.01f)
                ),
                startY = topPad,
                endY = h
            )
        )

        drawPath(
            path = linePath,
            color = ChartLineNavy,
            style = Stroke(
                width = 4.5f,
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )

        // Highlight last point with gold ring + navy center
        val lastIndex = points.lastIndex
        val lastX = lastIndex * stepX
        val lastNorm = ((points[lastIndex].rate - minVal) / range).toFloat()
        val lastY = topPad + chartH * (1f - lastNorm)
        drawCircle(color = GoldDeep, radius = 9f, center = Offset(lastX, lastY))
        drawCircle(color = Color.White, radius = 5f, center = Offset(lastX, lastY))
        drawCircle(color = ChartLineNavy, radius = 3f, center = Offset(lastX, lastY))
    }
}
