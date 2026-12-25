package com.joemurdox2026.kalender2027.ui.screens.calendar

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.joemurdox2026.kalender2027.domain.model.Holiday
import com.joemurdox2026.kalender2027.domain.model.HolidayCategory
import com.joemurdox2026.kalender2027.domain.model.PolicyMetadata
import com.joemurdox2026.kalender2027.ui.theme.CardWhite
import com.joemurdox2026.kalender2027.ui.theme.CorpGreenEnd
import com.joemurdox2026.kalender2027.ui.theme.CorpGreenStart
import com.joemurdox2026.kalender2027.ui.theme.CutiAmber
import com.joemurdox2026.kalender2027.ui.theme.CutiBg
import com.joemurdox2026.kalender2027.ui.theme.DarkText
import com.joemurdox2026.kalender2027.ui.theme.EmeraldAccent
import com.joemurdox2026.kalender2027.ui.theme.EmeraldBorder
import com.joemurdox2026.kalender2027.ui.theme.HolidayBg
import com.joemurdox2026.kalender2027.ui.theme.HolidayCrimson
import com.joemurdox2026.kalender2027.ui.theme.MutedText
import com.joemurdox2026.kalender2027.ui.theme.NavyPrimary
import com.joemurdox2026.kalender2027.ui.theme.NavySecondary
import com.joemurdox2026.kalender2027.ui.theme.SaturdayBlue
import com.joemurdox2026.kalender2027.ui.theme.ScreenBackground
import com.joemurdox2026.kalender2027.ui.theme.SubtleBorder
import com.joemurdox2026.kalender2027.ui.theme.SundayRed
import com.joemurdox2026.kalender2027.ui.theme.WeekdayText
import com.joemurdox2026.kalender2027.util.DateUtils
import java.time.DayOfWeek
import java.time.LocalDate

@Composable
fun CalendarScreen(
    selectedMonth: Int,
    holidays: List<Holiday>,
    policyMetadata: PolicyMetadata,
    isSyncingPolicy: Boolean,
    policySyncMessage: String?,
    onSelectMonth: (Int) -> Unit,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onHolidayClick: (Holiday) -> Unit,
    onCheckPolicyUpdate: () -> Unit,
    onOpenJakartaEvents: () -> Unit
) {
    val holidaysByDate = holidays.associateBy { it.date }
    val monthHolidays = holidays.filter { holiday ->
        val date = DateUtils.parseIsoDate(holiday.date)
        date != null && date.monthValue == selectedMonth
    }
    val monthGrid = DateUtils.generateMonthGrid(DateUtils.CALENDAR_YEAR, selectedMonth)
    val pillListState = rememberLazyListState()

    LaunchedEffect(selectedMonth) {
        val targetIndex = (selectedMonth - 1).coerceIn(0, 11)
        pillListState.animateScrollToItem(targetIndex)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ScreenBackground)
    ) {
        // Navy Blue Header + Quick Action
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(NavyPrimary, NavySecondary)))
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "kalender2027",
                            style = MaterialTheme.typography.headlineSmall,
                            color = Color.White
                        )
                        Text(
                            text = "Libur Nasional & Cuti Bersama RI",
                            style = MaterialTheme.typography.bodySmall,
                            color = EmeraldAccent
                        )
                    }

                    // Quick Action Button to Event Jakarta
                    Surface(
                        onClick = onOpenJakartaEvents,
                        color = CorpGreenStart,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, EmeraldBorder),
                        modifier = Modifier.defaultMinSize(minHeight = 40.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Event,
                                contentDescription = "Event Jakarta",
                                tint = EmeraldAccent,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Event Jakarta",
                                color = Color.White,
                                style = MaterialTheme.typography.labelLarge,
                                maxLines = 1
                            )
                        }
                    }
                }

                // Responsive Month Navigation Row (Corporate Dark Green pills + arrows)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MonthArrowButton(
                        icon = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                        contentDescription = "Bulan sebelumnya",
                        onClick = onPreviousMonth
                    )

                    LazyRow(
                        state = pillListState,
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(horizontal = 2.dp, vertical = 2.dp)
                    ) {
                        itemsIndexed(DateUtils.monthNames) { index, name ->
                            val monthNum = index + 1
                            val isSelected = monthNum == selectedMonth
                            MonthPill(
                                label = name,
                                isSelected = isSelected,
                                onClick = { onSelectMonth(monthNum) }
                            )
                        }
                    }

                    MonthArrowButton(
                        icon = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = "Bulan berikutnya",
                        onClick = onNextMonth
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Calendar Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = CardWhite),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    border = BorderStroke(1.dp, SubtleBorder)
                ) {
                    Column {
                        // Navy Card Header
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Brush.horizontalGradient(listOf(NavyPrimary, NavySecondary)))
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${DateUtils.monthName(selectedMonth)} 2027",
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White
                            )
                            Surface(
                                color = CorpGreenEnd.copy(alpha = 0.85f),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, EmeraldBorder)
                            ) {
                                Text(
                                    text = "${monthHolidays.size} Agenda",
                                    color = EmeraldAccent,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }

                        // Day headers: Sen - Min
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFFF8FAFC))
                                .padding(vertical = 10.dp, horizontal = 8.dp)
                        ) {
                            DateUtils.dayHeaders.forEachIndexed { index, label ->
                                val color = when (index) {
                                    5 -> SaturdayBlue
                                    6 -> SundayRed
                                    else -> MutedText
                                }
                                Text(
                                    text = label,
                                    modifier = Modifier.weight(1f),
                                    textAlign = TextAlign.Center,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = color
                                )
                            }
                        }

                        // Date cells (7 columns per row)
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            monthGrid.chunked(7).forEach { week ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    week.forEach { date ->
                                        Box(modifier = Modifier.weight(1f)) {
                                            if (date != null) {
                                                val iso = date.toString()
                                                val holiday = holidaysByDate[iso]
                                                CalendarDayCell(
                                                    date = date,
                                                    holiday = holiday,
                                                    onClick = {
                                                        if (holiday != null) {
                                                            onHolidayClick(holiday)
                                                        }
                                                    }
                                                )
                                            } else {
                                                Spacer(modifier = Modifier.aspectRatio(1f))
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Color Legend
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            LegendItem(color = HolidayCrimson, label = "Libur Nasional")
                            LegendItem(color = CutiAmber, label = "Cuti Bersama")
                            LegendItem(color = SaturdayBlue, label = "Sabtu")
                            LegendItem(color = SundayRed, label = "Minggu")
                        }
                    }
                }
            }

            // Policy Update Banner
            item {
                PolicyBannerCard(
                    policyMetadata = policyMetadata,
                    isSyncing = isSyncingPolicy,
                    syncMessage = policySyncMessage,
                    onCheckUpdate = onCheckPolicyUpdate
                )
            }

            // Agenda Bulan Ini section header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Agenda Bulan Ini",
                        style = MaterialTheme.typography.titleLarge,
                        color = NavyPrimary
                    )
                    Text(
                        text = "Ketuk untuk sejarah",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedText
                    )
                }
            }

            if (monthHolidays.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = CardWhite),
                        border = BorderStroke(1.dp, SubtleBorder)
                    ) {
                        Text(
                            text = "Tidak ada hari libur nasional atau cuti bersama pada bulan ${DateUtils.monthName(selectedMonth)} 2027.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedText,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            } else {
                items(monthHolidays, key = { it.date }) { holiday ->
                    HolidayAgendaCard(
                        holiday = holiday,
                        onClick = { onHolidayClick(holiday) }
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(8.dp)) }
        }
    }
}

@Composable
private fun MonthArrowButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Brush.verticalGradient(listOf(CorpGreenStart, CorpGreenEnd)))
            .border(1.dp, EmeraldBorder, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = EmeraldAccent,
            modifier = Modifier.size(22.dp)
        )
    }
}

@Composable
private fun MonthPill(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val backgroundBrush = if (isSelected) {
        Brush.horizontalGradient(listOf(CorpGreenStart, CorpGreenEnd))
    } else {
        Brush.horizontalGradient(listOf(NavySecondary.copy(alpha = 0.85f), NavySecondary.copy(alpha = 0.85f)))
    }
    val borderColor = if (isSelected) EmeraldBorder else Color.White.copy(alpha = 0.22f)
    val textColor = if (isSelected) EmeraldAccent else Color.White.copy(alpha = 0.88f)

    Box(
        modifier = Modifier
            .defaultMinSize(minHeight = 40.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(backgroundBrush)
            .border(width = if (isSelected) 1.5.dp else 1.dp, color = borderColor, shape = RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 9.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = textColor,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Clip
        )
    }
}

@Composable
private fun CalendarDayCell(
    date: LocalDate,
    holiday: Holiday?,
    onClick: () -> Unit
) {
    val isSaturday = date.dayOfWeek == DayOfWeek.SATURDAY
    val isSunday = date.dayOfWeek == DayOfWeek.SUNDAY
    val isNational = holiday?.category == HolidayCategory.LIBUR_NASIONAL
    val isCuti = holiday?.category == HolidayCategory.CUTI_BERSAMA

    val bgColor = when {
        isNational -> HolidayBg
        isCuti -> CutiBg
        else -> Color.Transparent
    }
    val borderColor = when {
        isNational -> HolidayCrimson.copy(alpha = 0.45f)
        isCuti -> CutiAmber.copy(alpha = 0.45f)
        else -> Color.Transparent
    }
    val textColor = when {
        isNational -> HolidayCrimson
        isCuti -> CutiAmber
        isSunday -> SundayRed
        isSaturday -> SaturdayBlue
        else -> WeekdayText
    }
    val fontWeight = when {
        isNational || isCuti -> FontWeight.ExtraBold
        isSunday || isSaturday -> FontWeight.SemiBold
        else -> FontWeight.Medium
    }

    Box(
        modifier = Modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(10.dp))
            .background(bgColor)
            .then(
                if (borderColor != Color.Transparent) {
                    Modifier.border(1.dp, borderColor, RoundedCornerShape(10.dp))
                } else {
                    Modifier
                }
            )
            .clickable(enabled = holiday != null, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = date.dayOfMonth.toString(),
                color = textColor,
                fontWeight = fontWeight,
                fontSize = 14.sp
            )
            if (holiday != null) {
                Spacer(modifier = Modifier.height(2.dp))
                Box(
                    modifier = Modifier
                        .size(5.dp)
                        .clip(CircleShape)
                        .background(if (isNational) HolidayCrimson else CutiAmber)
                )
            }
        }
    }
}

@Composable
private fun LegendItem(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MutedText,
            maxLines = 1
        )
    }
}

@Composable
private fun PolicyBannerCard(
    policyMetadata: PolicyMetadata,
    isSyncing: Boolean,
    syncMessage: String?,
    onCheckUpdate: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        border = BorderStroke(1.dp, if (policyMetadata.hasNewRevision) EmeraldBorder else SubtleBorder)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Verified,
                        contentDescription = null,
                        tint = if (policyMetadata.hasNewRevision) EmeraldBorder else NavyPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (policyMetadata.hasNewRevision) "Kebijakan Diperbarui" else "Status SKB 3 Menteri",
                        style = MaterialTheme.typography.titleMedium,
                        color = DarkText
                    )
                }

                Text(
                    text = "v${policyMetadata.version}",
                    style = MaterialTheme.typography.labelSmall,
                    color = CorpGreenStart,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = syncMessage ?: "${policyMetadata.skbNumber} (Terakhir cek: ${policyMetadata.lastCheckedLabel})",
                style = MaterialTheme.typography.bodySmall,
                color = MutedText
            )

            Spacer(modifier = Modifier.height(10.dp))
            OutlinedButton(
                onClick = onCheckUpdate,
                enabled = !isSyncing,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, EmeraldBorder),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = CorpGreenStart.copy(alpha = 0.08f),
                    contentColor = CorpGreenStart
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 40.dp)
            ) {
                if (isSyncing) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                        color = CorpGreenStart
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Memeriksa Pembaruan...", style = MaterialTheme.typography.labelLarge)
                } else {
                    Icon(
                        imageVector = Icons.Filled.Sync,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Cek Pembaruan SKB 3 Menteri", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
fun HolidayAgendaCard(
    holiday: Holiday,
    onClick: () -> Unit
) {
    val isNational = holiday.category == HolidayCategory.LIBUR_NASIONAL
    val accentColor = if (isNational) HolidayCrimson else CutiAmber
    val badgeBg = if (isNational) HolidayBg else CutiBg
    val date = DateUtils.parseIsoDate(holiday.date)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        border = BorderStroke(1.dp, SubtleBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .width(54.dp)
                    .height(54.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(badgeBg)
                    .border(1.dp, accentColor.copy(alpha = 0.35f), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = date?.dayOfMonth?.toString() ?: "--",
                        color = accentColor,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp
                    )
                    Text(
                        text = date?.let { DateUtils.monthShortName(it.monthValue) } ?: "",
                        color = accentColor,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = holiday.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = DarkText,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        color = badgeBg,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = holiday.category.label,
                            color = accentColor,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    if (holiday.isPolicyUpdated) {
                        Surface(
                            color = CorpGreenStart.copy(alpha = 0.12f),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = "Diperbarui",
                                color = CorpGreenStart,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }

            Icon(
                imageVector = Icons.Filled.ChevronRight,
                contentDescription = "Lihat sejarah",
                tint = MutedText
            )
        }
    }
}
