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
import com.joemurdox2026.kalender2027.ui.theme.CutiBg
import com.joemurdox2026.kalender2027.ui.theme.CutiPurple
import com.joemurdox2026.kalender2027.ui.theme.DarkText
import com.joemurdox2026.kalender2027.ui.theme.GoldBright
import com.joemurdox2026.kalender2027.ui.theme.GoldDeep
import com.joemurdox2026.kalender2027.ui.theme.GoldPrimary
import com.joemurdox2026.kalender2027.ui.theme.GoldSoftBg
import com.joemurdox2026.kalender2027.ui.theme.GoldTextDark
import com.joemurdox2026.kalender2027.ui.theme.HolidayBg
import com.joemurdox2026.kalender2027.ui.theme.HolidayCrimson
import com.joemurdox2026.kalender2027.ui.theme.MutedText
import com.joemurdox2026.kalender2027.ui.theme.NavyPrimary
import com.joemurdox2026.kalender2027.ui.theme.NavySecondary
import com.joemurdox2026.kalender2027.ui.theme.NoteBg
import com.joemurdox2026.kalender2027.ui.theme.NoteGreen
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
    notesByDate: Map<String, String>,
    policyMetadata: PolicyMetadata,
    isSyncingPolicy: Boolean,
    policySyncMessage: String?,
    onSelectMonth: (Int) -> Unit,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onDateClick: (String, Holiday?) -> Unit,
    onHolidayClick: (Holiday) -> Unit,
    onCheckPolicyUpdate: () -> Unit,
    onOpenJakartaEvents: () -> Unit
) {
    val holidaysByDate = holidays.associateBy { it.date }
    val monthHolidays = holidays.filter { holiday ->
        val date = DateUtils.parseIsoDate(holiday.date)
        date != null && date.monthValue == selectedMonth
    }
    val monthNotes = notesByDate.entries
        .filter { (dateStr, content) ->
            val date = DateUtils.parseIsoDate(dateStr)
            content.isNotBlank() && date != null && date.monthValue == selectedMonth
        }
        .sortedBy { it.key }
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
        // Navy Blue Header with Yellow/Gold accents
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
                            color = GoldPrimary
                        )
                    }

                    // Quick Action Button to Event Jakarta (Yellow accent on Navy)
                    Surface(
                        onClick = onOpenJakartaEvents,
                        color = GoldPrimary,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.defaultMinSize(minHeight = 40.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Event,
                                contentDescription = "Event Jakarta",
                                tint = NavyPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Event Jakarta",
                                color = NavyPrimary,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }
                }

                // Month Navigation Row (Yellow/Gold active pill & arrows on Navy)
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
            // Clean Modern Calendar Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = CardWhite),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    border = BorderStroke(1.dp, SubtleBorder)
                ) {
                    Column {
                        // Navy Card Header with Yellow badge
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Brush.horizontalGradient(listOf(NavyPrimary, NavySecondary)))
                                .padding(horizontal = 18.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${DateUtils.monthName(selectedMonth)} 2027",
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White
                            )
                            Surface(
                                color = GoldPrimary.copy(alpha = 0.16f),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, GoldPrimary)
                            ) {
                                Text(
                                    text = "${monthHolidays.size} Agenda",
                                    color = GoldBright,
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

                        // Date cells
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            monthGrid.chunked(7).forEach { week ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    week.forEach { date ->
                                        Box(modifier = Modifier.weight(1f)) {
                                            if (date != null) {
                                                val iso = date.toString()
                                                val holiday = holidaysByDate[iso]
                                                val hasNote = !notesByDate[iso].isNullOrBlank()
                                                CalendarDayCell(
                                                    date = date,
                                                    holiday = holiday,
                                                    hasNote = hasNote,
                                                    onClick = { onDateClick(iso, holiday) }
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
                                .background(Color(0xFFF8FAFC))
                                .padding(horizontal = 6.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            LegendItem(color = HolidayCrimson, label = "Libur")
                            LegendItem(color = CutiPurple, label = "Cuti Bersama")
                            LegendItem(color = NoteGreen, label = "Catatan")
                            LegendItem(color = SaturdayBlue, label = "Sabtu")
                            LegendItem(color = SundayRed, label = "Minggu")
                        }
                    }
                }
            }

            // Policy Update Card
            item {
                PolicyBannerCard(
                    policyMetadata = policyMetadata,
                    isSyncing = isSyncingPolicy,
                    syncMessage = policySyncMessage,
                    onCheckUpdate = onCheckPolicyUpdate
                )
            }

            // Agenda Bulan Ini
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Agenda & Catatan Bulan Ini",
                        style = MaterialTheme.typography.titleLarge,
                        color = NavyPrimary
                    )
                    Text(
                        text = "Ketuk tanggal",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedText
                    )
                }
            }

            if (monthHolidays.isEmpty() && monthNotes.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = CardWhite),
                        border = BorderStroke(1.dp, SubtleBorder)
                    ) {
                        Text(
                            text = "Belum ada agenda atau catatan pada bulan ${DateUtils.monthName(selectedMonth)} 2027. Ketuk tanggal mana saja di kalender untuk menambahkan catatan pribadi.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedText,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            } else {
                items(monthHolidays, key = { "hol_${it.date}" }) { holiday ->
                    HolidayAgendaCard(
                        holiday = holiday,
                        hasNote = !notesByDate[holiday.date].isNullOrBlank(),
                        onClick = { onHolidayClick(holiday) }
                    )
                }

                items(
                    items = monthNotes.filter { (dateStr, _) -> !holidaysByDate.containsKey(dateStr) },
                    key = { "note_${it.key}" }
                ) { (dateStr, noteText) ->
                    ManualNoteAgendaCard(
                        dateStr = dateStr,
                        noteContent = noteText,
                        onClick = { onDateClick(dateStr, null) }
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
            .background(NavySecondary)
            .border(1.2.dp, GoldPrimary, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = GoldPrimary,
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
        Brush.horizontalGradient(listOf(GoldPrimary, GoldDeep))
    } else {
        Brush.horizontalGradient(listOf(NavySecondary.copy(alpha = 0.9f), NavySecondary.copy(alpha = 0.9f)))
    }
    val borderColor = if (isSelected) GoldBright else Color.White.copy(alpha = 0.2f)
    val textColor = if (isSelected) NavyPrimary else Color.White.copy(alpha = 0.9f)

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
    hasNote: Boolean,
    onClick: () -> Unit
) {
    val isSaturday = date.dayOfWeek == DayOfWeek.SATURDAY
    val isSunday = date.dayOfWeek == DayOfWeek.SUNDAY
    val isNational = holiday?.category == HolidayCategory.LIBUR_NASIONAL
    val isCuti = holiday?.category == HolidayCategory.CUTI_BERSAMA

    val bgColor = when {
        isNational -> HolidayBg
        isCuti -> CutiBg
        hasNote -> NoteBg
        else -> Color.Transparent
    }
    val borderColor = when {
        isNational -> HolidayCrimson.copy(alpha = 0.4f)
        isCuti -> CutiPurple.copy(alpha = 0.45f)
        hasNote -> NoteGreen.copy(alpha = 0.55f)
        else -> Color.Transparent
    }
    val textColor = when {
        isNational -> HolidayCrimson
        isCuti -> CutiPurple
        isSunday -> SundayRed
        isSaturday -> SaturdayBlue
        hasNote -> NoteGreen
        else -> WeekdayText
    }
    val fontWeight = when {
        isNational || isCuti || hasNote -> FontWeight.ExtraBold
        isSunday || isSaturday -> FontWeight.SemiBold
        else -> FontWeight.Medium
    }

    Box(
        modifier = Modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(12.dp))
            .background(bgColor)
            .then(
                if (borderColor != Color.Transparent) {
                    Modifier.border(1.dp, borderColor, RoundedCornerShape(12.dp))
                } else {
                    Modifier
                }
            )
            .clickable(onClick = onClick),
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
            if (holiday != null || hasNote) {
                Spacer(modifier = Modifier.height(2.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (holiday != null) {
                        Box(
                            modifier = Modifier
                                .size(5.dp)
                                .clip(CircleShape)
                                .background(if (isNational) HolidayCrimson else CutiPurple)
                        )
                    }
                    if (hasNote) {
                        Box(
                            modifier = Modifier
                                .size(5.dp)
                                .clip(CircleShape)
                                .background(NoteGreen)
                        )
                    }
                }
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
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        border = BorderStroke(1.dp, if (policyMetadata.hasNewRevision) GoldDeep else SubtleBorder)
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
                        tint = if (policyMetadata.hasNewRevision) GoldDeep else NavyPrimary,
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
                    color = NavyPrimary,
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
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, NavyPrimary),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = Color.White,
                    contentColor = NavyPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 42.dp)
            ) {
                if (isSyncing) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                        color = NavyPrimary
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
    hasNote: Boolean = false,
    onClick: () -> Unit
) {
    val isNational = holiday.category == HolidayCategory.LIBUR_NASIONAL
    val accentColor = if (isNational) HolidayCrimson else CutiPurple
    val badgeBg = if (isNational) HolidayBg else CutiBg
    val date = DateUtils.parseIsoDate(holiday.date)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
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
                    .clip(RoundedCornerShape(14.dp))
                    .background(badgeBg)
                    .border(1.dp, accentColor.copy(alpha = 0.35f), RoundedCornerShape(14.dp)),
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
                    if (hasNote) {
                        Surface(
                            color = NoteBg,
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = "Catatan",
                                color = NoteGreen,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    if (holiday.isPolicyUpdated) {
                        Surface(
                            color = GoldSoftBg,
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = "Diperbarui",
                                color = GoldTextDark,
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
                contentDescription = "Lihat detail & catatan",
                tint = MutedText
            )
        }
    }
}

@Composable
private fun ManualNoteAgendaCard(
    dateStr: String,
    noteContent: String,
    onClick: () -> Unit
) {
    val date = DateUtils.parseIsoDate(dateStr)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        border = BorderStroke(1.dp, NoteGreen.copy(alpha = 0.4f))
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
                    .clip(RoundedCornerShape(14.dp))
                    .background(NoteBg)
                    .border(1.dp, NoteGreen.copy(alpha = 0.45f), RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = date?.dayOfMonth?.toString() ?: "--",
                        color = NoteGreen,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp
                    )
                    Text(
                        text = date?.let { DateUtils.monthShortName(it.monthValue) } ?: "",
                        color = NoteGreen,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = noteContent,
                    style = MaterialTheme.typography.titleMedium,
                    color = DarkText,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Surface(
                    color = NoteBg,
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = "Catatan Pribadi",
                        color = NoteGreen,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            Icon(
                imageVector = Icons.Filled.ChevronRight,
                contentDescription = "Edit catatan",
                tint = NoteGreen
            )
        }
    }
}
