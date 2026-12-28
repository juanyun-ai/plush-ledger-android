package com.plushledger.ui

import android.app.DatePickerDialog
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Celebration
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Flight
import androidx.compose.material.icons.filled.Redeem
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.plushledger.R
import com.plushledger.data.Money
import com.plushledger.data.ProfileEntity
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale

@Composable
fun LifePlannerPreview(userId: String, profile: ProfileEntity?, onOpenCalendar: () -> Unit, onOpenAnniversaries: () -> Unit, onOpenWishes: () -> Unit) {
    val context = LocalContext.current
    val store = remember(userId) { LifePlannerStore(context.applicationContext, userId) }
    var events by remember(userId) { mutableStateOf(store.events()) }
    var wishes by remember(userId) { mutableStateOf(store.wishes()) }
    val settings = remember(userId) { store.birthdaySettings() }
    val allEvents = remember(events, profile?.birthDate, settings.showInLifeCalendar) {
        events.withBirthday(profile, settings.showInLifeCalendar)
    }
    val upcoming = allEvents.upcoming().take(2)
    val palette = LocalPlushPalette.current
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Surface(
            modifier = Modifier.weight(1f).height(220.dp).clip(RoundedCornerShape(24.dp)).clickable(onClick = onOpenCalendar),
            shape = RoundedCornerShape(24.dp), color = Color(0xFFFFFCF7), border = BorderStroke(1.dp, palette.border), shadowElevation = 5.dp
        ) {
            Column(Modifier.padding(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.CalendarMonth, null, tint = palette.rose)
                    Spacer(Modifier.width(8.dp))
                    Text("生活日历", color = palette.ink, fontWeight = FontWeight.Black, fontSize = 16.sp)
                }
                Spacer(Modifier.height(11.dp))
                MiniPlannerCalendar(allEvents)
                Spacer(Modifier.height(6.dp))
                Text(if (allEvents.isEmpty()) "点击添加一个重要日子" else "${allEvents.size} 个重要日子", color = palette.muted, fontSize = 11.sp)
            }
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Surface(
                modifier = Modifier.fillMaxWidth().height(132.dp).clip(RoundedCornerShape(24.dp)).clickable(onClick = onOpenAnniversaries),
                shape = RoundedCornerShape(24.dp), color = Color(0xFFFFFAF3), border = BorderStroke(1.dp, palette.border), shadowElevation = 5.dp
            ) {
                Column(Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.WorkspacePremium, null, tint = palette.coral)
                        Spacer(Modifier.width(8.dp))
                        Text("纪念日", color = palette.ink, fontWeight = FontWeight.Black, fontSize = 16.sp)
                    }
                    Spacer(Modifier.height(8.dp))
                    if (upcoming.isEmpty()) Text("添加生日、旅行或见面日", color = palette.muted, fontSize = 11.sp)
                    else upcoming.forEach { event -> CountdownLine(event) }
                }
            }
            Surface(
                modifier = Modifier.fillMaxWidth().height(78.dp).clip(RoundedCornerShape(20.dp)).clickable(onClick = onOpenWishes),
                shape = RoundedCornerShape(20.dp), color = Color(0xFFFFF6E7), border = BorderStroke(1.dp, palette.border), shadowElevation = 3.dp
            ) {
                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Redeem, null, tint = palette.coral)
                    Spacer(Modifier.width(8.dp))
                    Column(Modifier.weight(1f)) {
                        Text("礼物与心愿", color = palette.ink, fontWeight = FontWeight.Black, fontSize = 14.sp)
                        Text(if (wishes.isEmpty()) "为重要日子准备惊喜" else "${wishes.size} 个心愿正在靠近", color = palette.muted, fontSize = 10.sp)
                    }
                    Icon(Icons.Default.ChevronRight, null, tint = palette.muted)
                }
            }
        }
    }
}

@Composable
fun LifeCalendarScreen(userId: String, profile: ProfileEntity?, onBack: () -> Unit) {
    val context = LocalContext.current
    val store = remember(userId) { LifePlannerStore(context.applicationContext, userId) }
    var events by remember(userId) { mutableStateOf(store.events()) }
    var month by rememberSaveable { mutableStateOf(YearMonth.now()) }
    var selectedDate by rememberSaveable { mutableStateOf(LocalDate.now()) }
    var expandedEventIds by rememberSaveable { mutableStateOf(emptyList<String>()) }
    var editing by remember { mutableStateOf<LifeEvent?>(null) }
    var adding by rememberSaveable { mutableStateOf(false) }
    val settings = remember(userId) { store.birthdaySettings() }
    val allEvents = events.withBirthday(profile, settings.showInLifeCalendar)
    BackHandler(onBack = onBack)
    LazyColumn(Modifier.fillMaxSize(), contentPadding = androidx.compose.foundation.layout.PaddingValues(start = 18.dp, top = 16.dp, end = 18.dp, bottom = 112.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item { PlannerHeader("生活日历", "每一个重要的日子，都值得被温柔记录", onBack) }
        item {
            PlannerCalendarCard(
                month = month,
                events = allEvents,
                selectedDate = selectedDate,
                onDate = { selectedDate = it },
                onMonthPick = {
                    month = it
                    selectedDate = it.atDay(selectedDate.dayOfMonth.coerceAtMost(it.lengthOfMonth()))
                },
                onPrevious = { month = month.minusMonths(1) },
                onNext = { month = month.plusMonths(1) },
                onToday = {
                    val today = LocalDate.now()
                    month = YearMonth.from(today)
                    selectedDate = today
                }
            )
        }
        item {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("${month.year} 年重要日子", color = LocalPlushPalette.current.ink, fontSize = 21.sp, fontWeight = FontWeight.Black, modifier = Modifier.weight(1f))
                TextButton(onClick = { adding = true }) { Text("添加日子", color = LocalPlushPalette.current.rose, fontWeight = FontWeight.Bold) }
            }
        }
        val shown = allEvents.filter { it.localDate().year == month.year }.sortedBy { it.localDate() }
        if (shown.isEmpty()) item { PlannerEmpty("${month.year} 年还没有安排，加一个想记住的日子吧。") }
        items(shown, key = { it.id }) { event ->
            val expanded = event.id in expandedEventIds
            PlannerEventCard(
                event = event,
                expanded = expanded,
                onToggleNote = {
                    expandedEventIds = if (expanded) expandedEventIds - event.id else expandedEventIds + event.id
                },
                onClick = { if (!event.id.startsWith("birthday_")) editing = event }
            )
        }
        item {
            Text("最近倒计时", color = LocalPlushPalette.current.ink, fontSize = 21.sp, fontWeight = FontWeight.Black)
        }
        val countdowns = (allEvents.upcoming() + statutoryHolidayPlans()).distinctBy { it.id }.sortedBy { it.localDate() }.take(8)
        if (countdowns.isEmpty()) item { PlannerEmpty("暂时没有临近的纪念日或法定假期。") }
        items(countdowns, key = { "countdown_${it.id}" }) { event ->
            PlannerEventCard(
                event = event,
                expanded = false,
                onToggleNote = {},
                onClick = { if (!event.id.startsWith("statutory_") && !event.id.startsWith("birthday_")) editing = event }
            )
        }
    }
    if (adding || editing != null) LifeEventDialog(
        initial = editing,
        onDismiss = { adding = false; editing = null },
        onSave = { event -> events = store.saveEvent(event); adding = false; editing = null },
        onDelete = editing?.takeIf { !it.id.startsWith("birthday_") }?.let { { events = store.deleteEvent(it.id); editing = null } }
    )
}

@Composable
fun AnniversaryScreen(userId: String, profile: ProfileEntity?, onBack: () -> Unit) {
    val context = LocalContext.current
    val store = remember(userId) { LifePlannerStore(context.applicationContext, userId) }
    var events by remember(userId) { mutableStateOf(store.events()) }
    var editing by remember { mutableStateOf<LifeEvent?>(null) }
    var adding by rememberSaveable { mutableStateOf(false) }
    var expandedEventIds by rememberSaveable { mutableStateOf(emptyList<String>()) }
    val settings = remember(userId) { store.birthdaySettings() }
    val allEvents = events.withBirthday(profile, settings.showInLifeCalendar)
    val anniversaryEvents = (allEvents.upcoming() + statutoryHolidayPlans())
        .distinctBy { it.id }
        .sortedBy { it.localDate() }
    BackHandler(onBack = onBack)
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(start = 18.dp, top = 16.dp, end = 18.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item { PlannerHeader("纪念日", "那些值得期待和准备的日子，都在这里", onBack) }
        item {
            Surface(shape = RoundedCornerShape(28.dp), color = Color(0xFFFFF8EE), border = BorderStroke(1.dp, LocalPlushPalette.current.border), shadowElevation = 6.dp) {
                Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                    MascotArt(84.dp, R.drawable.mascot_action_heart)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("最近的温柔提醒", color = LocalPlushPalette.current.ink, fontWeight = FontWeight.Black, fontSize = 20.sp)
                        Text("自定义纪念日和法定节假日会一起倒计时。", color = LocalPlushPalette.current.muted, fontSize = 12.sp)
                    }
                    TextButton(onClick = { adding = true }) { Text("添加", color = LocalPlushPalette.current.rose, fontWeight = FontWeight.Black) }
                }
            }
        }
        if (anniversaryEvents.isEmpty()) item { PlannerEmpty("还没有纪念日，先加一个想记住的日子吧。") }
        items(anniversaryEvents, key = { "anniversary_${it.id}" }) { event ->
            val expanded = event.id in expandedEventIds
            PlannerEventCard(
                event = event,
                expanded = expanded,
                onToggleNote = { expandedEventIds = if (expanded) expandedEventIds - event.id else expandedEventIds + event.id },
                onClick = { if (!event.id.startsWith("statutory_") && !event.id.startsWith("birthday_")) editing = event }
            )
        }
    }
    if (adding || editing != null) LifeEventDialog(
        initial = editing,
        onDismiss = { adding = false; editing = null },
        onSave = { event -> events = store.saveEvent(event); adding = false; editing = null },
        onDelete = editing?.takeIf { !it.id.startsWith("birthday_") }?.let { { events = store.deleteEvent(it.id); editing = null } }
    )
}

@Composable
fun GiftWishScreen(userId: String, onBack: () -> Unit) {
    val context = LocalContext.current
    val store = remember(userId) { LifePlannerStore(context.applicationContext, userId) }
    var wishes by remember(userId) { mutableStateOf(store.wishes()) }
    var editing by remember { mutableStateOf<WishPlan?>(null) }
    var adding by rememberSaveable { mutableStateOf(false) }
    BackHandler(onBack = onBack)
    LazyColumn(Modifier.fillMaxSize(), contentPadding = androidx.compose.foundation.layout.PaddingValues(start = 18.dp, top = 16.dp, end = 18.dp, bottom = 112.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item { PlannerHeader("礼物与心愿", "用心准备每一份温暖，让重要的日子更有意义", onBack) }
        item {
            Surface(shape = RoundedCornerShape(26.dp), color = Color(0xFFFFF7EC), border = BorderStroke(1.dp, LocalPlushPalette.current.border), shadowElevation = 5.dp) {
                Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                    MascotArt(88.dp, R.drawable.mascot_action_heart)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("为生活留一点期待", color = LocalPlushPalette.current.ink, fontWeight = FontWeight.Black, fontSize = 19.sp)
                        Text("礼物准备、存钱计划和旅行心愿都可以录进来。", color = LocalPlushPalette.current.muted, fontSize = 12.sp)
                    }
                }
            }
        }
        item { Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) { Text("心愿与特别日子", modifier = Modifier.weight(1f), color = LocalPlushPalette.current.ink, fontWeight = FontWeight.Black, fontSize = 21.sp); TextButton(onClick = { adding = true }) { Text("添加心愿", color = LocalPlushPalette.current.rose, fontWeight = FontWeight.Bold) } } }
        if (wishes.isEmpty()) item { PlannerEmpty("还没有心愿。从想送出的一份礼物，或想实现的一次旅行开始。") }
        items(wishes, key = { it.id }) { wish -> WishCard(wish) { editing = wish } }
    }
    if (adding || editing != null) WishDialog(editing, onDismiss = { adding = false; editing = null }, onSave = { wish -> wishes = store.saveWish(wish); adding = false; editing = null }, onDelete = editing?.let { { wishes = store.deleteWish(it.id); editing = null } })
}

@Composable private fun PlannerHeader(title: String, subtitle: String, onBack: () -> Unit) {
    val palette = LocalPlushPalette.current
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "返回", tint = palette.ink) }
        Column(Modifier.weight(1f)) { Text(title, color = palette.ink, fontWeight = FontWeight.Black, fontSize = 28.sp); Text(subtitle, color = palette.muted, fontSize = 12.sp, maxLines = 2) }
        MascotArt(64.dp, R.drawable.mascot_action_wave)
    }
}

@Composable private fun PlannerCalendarCard(
    month: YearMonth,
    events: List<LifeEvent>,
    selectedDate: LocalDate,
    onDate: (LocalDate) -> Unit,
    onMonthPick: (YearMonth) -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onToday: () -> Unit
) {
    val palette = LocalPlushPalette.current
    val context = LocalContext.current
    Surface(shape = RoundedCornerShape(28.dp), color = Color(0xFFFFFCF7), border = BorderStroke(1.dp, palette.border), shadowElevation = 6.dp) {
        Column(Modifier.padding(16.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onPrevious) { Icon(Icons.Default.ChevronLeft, "上个月", tint = palette.ink) }
                Surface(
                    modifier = Modifier.weight(1f).clip(RoundedCornerShape(18.dp)).clickable {
                        DatePickerDialog(
                            context,
                            { _, year, pickedMonth, _ -> onMonthPick(YearMonth.of(year, pickedMonth + 1)) },
                            month.year,
                            month.monthValue - 1,
                            1
                        ).show()
                    },
                    shape = RoundedCornerShape(18.dp),
                    color = Color(0xFFFFF6EA),
                    border = BorderStroke(1.dp, palette.border)
                ) {
                    Text(
                        month.format(DateTimeFormatter.ofPattern("yyyy年M月", Locale.CHINA)),
                        modifier = Modifier.padding(vertical = 9.dp),
                        color = palette.ink,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        fontWeight = FontWeight.Black,
                        fontSize = 21.sp
                    )
                }
                IconButton(onClick = onNext) { Icon(Icons.Default.ChevronRight, "下个月", tint = palette.ink) }
                Surface(
                    modifier = Modifier.size(42.dp).clip(CircleShape).clickable(onClick = onToday),
                    shape = CircleShape,
                    color = Color(0xFFFFB83D),
                    shadowElevation = 5.dp
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("今", color = Color.White, fontWeight = FontWeight.Black, fontSize = 18.sp)
                    }
                }
            }
            PlannerCalendarGrid(month, events, selectedDate, onDate)
        }
    }
}

@Composable private fun PlannerCalendarGrid(month: YearMonth, events: List<LifeEvent>, selectedDate: LocalDate, onDate: (LocalDate) -> Unit) {
    val palette = LocalPlushPalette.current
    val eventDates = events.groupBy { it.localDate() }
    Row(Modifier.fillMaxWidth()) { listOf("日", "一", "二", "三", "四", "五", "六").forEach { Text(it, modifier = Modifier.weight(1f), color = palette.muted, fontSize = 11.sp, fontWeight = FontWeight.Bold, textAlign = androidx.compose.ui.text.style.TextAlign.Center) } }
    val leading = month.atDay(1).dayOfWeek.value % 7
    val start = month.atDay(1).minusDays(leading.toLong())
    val days = List(42) { start.plusDays(it.toLong()) }
    days.chunked(7).forEach { week ->
        Row(Modifier.fillMaxWidth().padding(top = 6.dp)) {
            week.forEach { date ->
                Box(Modifier.weight(1f).height(45.dp), contentAlignment = Alignment.Center) {
                    val inMonth = YearMonth.from(date) == month
                    val customEvents = eventDates[date].orEmpty()
                    val firstEvent = customEvents.firstOrNull()
                    val info = date.calendarDayInfo()
                    val marked = customEvents.isNotEmpty()
                    val selected = date == selectedDate
                    val weekend = date.dayOfWeek == DayOfWeek.SATURDAY || date.dayOfWeek == DayOfWeek.SUNDAY
                    val dayColor = when {
                        !inMonth -> Color(0xFFD5CEC5)
                        weekend -> Color(0xFF3887D8)
                        else -> palette.ink
                    }
                    val labelColor = when {
                        !inMonth -> Color(0xFFCFC7BE)
                        info.isSolarTerm || info.isMajorFestival || marked -> palette.ink
                        else -> palette.muted
                    }
                    val background = when {
                        marked -> Color(0xFFFFF2BF)
                        info.isLegalHoliday -> Color(0xFFEAF3FF)
                        info.isAdjustedWorkday -> Color(0xFFF4F1EE)
                        date == LocalDate.now() -> palette.rose.copy(alpha = 0.14f)
                        else -> Color.Transparent
                    }
                    Surface(
                        modifier = Modifier.clip(RoundedCornerShape(14.dp)).clickable { onDate(date) },
                        shape = RoundedCornerShape(14.dp),
                        color = background,
                        border = when {
                            selected -> BorderStroke(1.5.dp, Color(0xFF4A90E2))
                            marked -> BorderStroke(1.dp, Color(0xFFFFC84A))
                            else -> null
                        }
                    ) {
                        Box(Modifier.fillMaxWidth().height(45.dp), contentAlignment = Alignment.Center) {
                            Column(Modifier.padding(horizontal = 2.dp, vertical = 3.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(date.dayOfMonth.toString(), color = dayColor, fontWeight = if (info.isLegalHoliday || info.isSolarTerm || marked) FontWeight.Black else FontWeight.Medium, fontSize = 14.sp)
                                Text(firstEvent?.title?.take(4) ?: info.label, color = labelColor, fontSize = 7.sp, maxLines = 1, fontWeight = if (info.isSolarTerm || info.isMajorFestival || marked) FontWeight.Black else FontWeight.Normal)
                            }
                            if (info.isLegalHoliday || info.isAdjustedWorkday) {
                                Surface(
                                    modifier = Modifier.align(Alignment.TopEnd).size(15.dp),
                                    shape = CircleShape,
                                    color = if (info.isLegalHoliday) Color(0xFF3B8BEA) else Color(0xFFFF8B3D)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(if (info.isLegalHoliday) "休" else "班", color = Color.White, fontWeight = FontWeight.Black, fontSize = 8.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable private fun MiniPlannerCalendar(events: List<LifeEvent>) {
    val month = YearMonth.now(); val palette = LocalPlushPalette.current; val marked = events.map { it.localDate() }.toSet()
    Row(Modifier.fillMaxWidth()) { listOf("日", "一", "二", "三", "四", "五", "六").forEach { Text(it, modifier = Modifier.weight(1f), color = palette.muted, fontSize = 8.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center) } }
    val cells = List(month.atDay(1).dayOfWeek.value % 7) { null } + (1..month.lengthOfMonth()).map(month::atDay)
    cells.chunked(7).forEach { week -> Row(Modifier.fillMaxWidth()) { week.forEach { day -> Text(day?.dayOfMonth?.toString().orEmpty(), modifier = Modifier.weight(1f), color = if (day in marked) palette.rose else palette.ink, fontWeight = if (day in marked) FontWeight.Black else FontWeight.Normal, fontSize = 10.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center) }; repeat(7 - week.size) { Spacer(Modifier.weight(1f)) } } }
}

@Composable private fun CountdownLine(event: LifeEvent) { val palette = LocalPlushPalette.current; val days = ChronoUnit.DAYS.between(LocalDate.now(), event.localDate()).coerceAtLeast(0); Row(Modifier.fillMaxWidth().padding(vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) { Icon(event.plannerIcon(), null, tint = event.plannerColor(), modifier = Modifier.size(18.dp)); Spacer(Modifier.width(6.dp)); Text(event.title, modifier = Modifier.weight(1f), color = palette.ink, fontSize = 11.sp, maxLines = 1); Text("${days}天", color = event.plannerColor(), fontWeight = FontWeight.Black, fontSize = 18.sp) } }

@Composable private fun PlannerEventCard(event: LifeEvent, expanded: Boolean, onToggleNote: () -> Unit, onClick: () -> Unit) { val palette = LocalPlushPalette.current; Surface(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).clickable(onClick = onClick), shape = RoundedCornerShape(20.dp), color = palette.surface, border = BorderStroke(1.dp, palette.border), shadowElevation = 3.dp) { Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) { Surface(shape = RoundedCornerShape(15.dp), color = event.plannerColor().copy(alpha = 0.14f)) { Icon(event.plannerIcon(), null, tint = event.plannerColor(), modifier = Modifier.padding(11.dp).size(28.dp)) }; Spacer(Modifier.width(12.dp)); Column(Modifier.weight(1f)) { Text(event.title, color = palette.ink, fontWeight = FontWeight.Black, fontSize = 17.sp); Text(event.localDate().format(DateTimeFormatter.ofPattern("M月d日 EEEE", Locale.CHINA)) + "  ·  " + event.lunarHint(), color = palette.muted, fontSize = 12.sp); if (event.note.isNotBlank()) Text(event.note, modifier = Modifier.clickable(onClick = onToggleNote), color = palette.ink, fontSize = 12.sp, maxLines = if (expanded) Int.MAX_VALUE else 2, overflow = TextOverflow.Ellipsis) }; Text("${ChronoUnit.DAYS.between(LocalDate.now(), event.localDate()).coerceAtLeast(0)}天", color = event.plannerColor(), fontWeight = FontWeight.Black, fontSize = 18.sp) } } }

@Composable private fun WishCard(wish: WishPlan, onClick: () -> Unit) { val palette = LocalPlushPalette.current; val progress = if (wish.targetMinor == 0L) 0f else (wish.savedMinor.toFloat() / wish.targetMinor).coerceIn(0f, 1f); Surface(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).clickable(onClick = onClick), shape = RoundedCornerShape(22.dp), color = palette.surface, border = BorderStroke(1.dp, palette.border), shadowElevation = 4.dp) { Column(Modifier.padding(15.dp)) { Row(verticalAlignment = Alignment.CenterVertically) { Surface(shape = RoundedCornerShape(14.dp), color = palette.moss.copy(alpha = 0.14f)) { Icon(Icons.Default.Savings, null, tint = palette.moss, modifier = Modifier.padding(11.dp).size(28.dp)) }; Spacer(Modifier.width(11.dp)); Column(Modifier.weight(1f)) { Text(wish.title, color = palette.ink, fontWeight = FontWeight.Black, fontSize = 17.sp); Text(wish.note.ifBlank { "给生活留一个期待" }, color = palette.muted, fontSize = 12.sp, maxLines = 1) }; Icon(Icons.Default.ChevronRight, null, tint = palette.muted) }; Spacer(Modifier.height(12.dp)); androidx.compose.material3.LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(8.dp)), color = palette.moss, trackColor = palette.moss.copy(alpha = 0.13f)); Spacer(Modifier.height(7.dp)); Text("已存 ${Money.formatCny(wish.savedMinor)}  /  预算 ${Money.formatCny(wish.targetMinor)}", color = palette.moss, fontWeight = FontWeight.Bold, fontSize = 12.sp) } } }

@Composable private fun PlannerEmpty(message: String) { Surface(shape = RoundedCornerShape(22.dp), color = Color(0xFFFFFAF3), border = BorderStroke(1.dp, LocalPlushPalette.current.border)) { Row(Modifier.fillMaxWidth().padding(18.dp), verticalAlignment = Alignment.CenterVertically) { MascotArt(58.dp, R.drawable.mascot_action_think); Spacer(Modifier.width(12.dp)); Text(message, color = LocalPlushPalette.current.muted, fontSize = 13.sp) } } }

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LifeEventDialog(initial: LifeEvent?, onDismiss: () -> Unit, onSave: (LifeEvent) -> Unit, onDelete: (() -> Unit)?) {
    val context = LocalContext.current
    val palette = LocalPlushPalette.current
    var title by remember(initial?.id) { mutableStateOf(initial?.title.orEmpty()) }
    var type by remember(initial?.id) { mutableStateOf(initial?.type ?: "birthday") }
    var date by remember(initial?.id) { mutableStateOf(initial?.localDate() ?: LocalDate.now()) }
    var note by remember(initial?.id) { mutableStateOf(initial?.note.orEmpty()) }
    val typeOptions = listOf("birthday" to "🎂 生日", "gift" to "🎁 礼物", "travel" to "🧳 旅行", "meet" to "👥 见面", "other" to "🌸 其他")
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(
            modifier = Modifier.fillMaxWidth(0.92f),
            shape = RoundedCornerShape(34.dp),
            color = Color(0xFFFFFCF7),
            border = BorderStroke(1.5.dp, Color(0xFFFFD7A3)),
            shadowElevation = 22.dp
        ) {
            Column(Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(if (initial == null) "添加重要日子" else "编辑重要日子", modifier = Modifier.weight(1f), color = palette.ink, fontWeight = FontWeight.Black, fontSize = 28.sp)
                    MascotArt(64.dp, R.drawable.mascot_action_heart)
                }
                OutlinedTextField(
                    title,
                    { title = it.take(24) },
                    label = { Text("名称") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(22.dp)
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    typeOptions.forEach { (key, label) ->
                        Surface(
                            modifier = Modifier.clip(RoundedCornerShape(22.dp)).clickable { type = key },
                            shape = RoundedCornerShape(22.dp),
                            color = if (type == key) Color(0xFFFFE8B9) else Color.White,
                            border = BorderStroke(1.dp, if (type == key) Color(0xFFFFA126) else palette.border),
                            shadowElevation = if (type == key) 4.dp else 0.dp
                        ) {
                            Text(label, Modifier.padding(horizontal = 16.dp, vertical = 10.dp), color = if (type == key) Color(0xFF9E5C00) else palette.ink, fontWeight = FontWeight.Black)
                        }
                    }
                }
                Surface(
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).clickable {
                        DatePickerDialog(context, { _, year, month, day -> date = LocalDate.of(year, month + 1, day) }, date.year, date.monthValue - 1, date.dayOfMonth).show()
                    },
                    shape = RoundedCornerShape(22.dp),
                    color = Color(0xFFFFF8EC),
                    border = BorderStroke(1.dp, Color(0xFFFFD7A3))
                ) {
                    Row(Modifier.padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CalendarMonth, null, tint = Color(0xFFFFA126))
                        Spacer(Modifier.width(12.dp))
                        Text(date.format(DateTimeFormatter.ofPattern("yyyy年M月d日 EEEE", Locale.CHINA)), modifier = Modifier.weight(1f), color = palette.ink, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Icon(Icons.Default.ChevronRight, null, tint = palette.muted)
                    }
                }
                OutlinedTextField(
                    note,
                    { note = it.take(80) },
                    label = { Text("备注（选填）") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2,
                    shape = RoundedCornerShape(22.dp)
                )
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    if (onDelete != null) TextButton(onClick = onDelete) { Text("删除", color = palette.coral, fontWeight = FontWeight.Bold) }
                    Spacer(Modifier.weight(1f))
                    TextButton(onClick = onDismiss) { Text("取消", color = palette.ink, fontWeight = FontWeight.Bold) }
                    Spacer(Modifier.width(12.dp))
                    Surface(
                        modifier = Modifier.clip(RoundedCornerShape(24.dp)).clickable(enabled = title.isNotBlank()) {
                            if (title.isNotBlank()) onSave(
                                LifeEvent(
                                    id = initial?.id ?: java.util.UUID.randomUUID().toString(),
                                    title = title.trim(),
                                    date = date.toString(),
                                    type = type,
                                    note = note.trim()
                                )
                            )
                        },
                        shape = RoundedCornerShape(24.dp),
                        color = if (title.isNotBlank()) Color(0xFFFFA126) else Color(0xFFFFD7A3),
                        shadowElevation = 6.dp
                    ) {
                        Text("保存", Modifier.padding(horizontal = 36.dp, vertical = 12.dp), color = Color.White, fontWeight = FontWeight.Black, fontSize = 17.sp)
                    }
                }
            }
        }
    }
}

@Composable private fun WishDialog(initial: WishPlan?, onDismiss: () -> Unit, onSave: (WishPlan) -> Unit, onDelete: (() -> Unit)?) { var title by remember(initial?.id) { mutableStateOf(initial?.title.orEmpty()) }; var budget by remember(initial?.id) { mutableStateOf(if (initial == null || initial.targetMinor == 0L) "" else "%.2f".format(Locale.US, initial.targetMinor / 100.0)) }; var saved by remember(initial?.id) { mutableStateOf(if (initial == null || initial.savedMinor == 0L) "" else "%.2f".format(Locale.US, initial.savedMinor / 100.0)) }; var note by remember(initial?.id) { mutableStateOf(initial?.note.orEmpty()) }; AlertDialog(onDismissRequest = onDismiss, title = { Text(if (initial == null) "添加心愿" else "编辑心愿", fontWeight = FontWeight.Black) }, text = { Column(verticalArrangement = Arrangement.spacedBy(10.dp)) { OutlinedTextField(title, { title = it.take(24) }, label = { Text("心愿或礼物") }, modifier = Modifier.fillMaxWidth(), singleLine = true); OutlinedTextField(budget, { budget = it.filter { c -> c.isDigit() || c == '.' }.take(12) }, label = { Text("预算金额") }, keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth(), singleLine = true); OutlinedTextField(saved, { saved = it.filter { c -> c.isDigit() || c == '.' }.take(12) }, label = { Text("已存金额") }, keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth(), singleLine = true); OutlinedTextField(note, { note = it.take(80) }, label = { Text("备注（选填）") }, modifier = Modifier.fillMaxWidth(), singleLine = true) } }, dismissButton = { if (onDelete != null) TextButton(onClick = onDelete) { Text("删除", color = LocalPlushPalette.current.coral) } else TextButton(onClick = onDismiss) { Text("取消") } }, confirmButton = { TextButton(onClick = { val target = Money.parseToMinor(budget) ?: 0L; val savedAmount = Money.parseToMinor(saved) ?: 0L; if (title.isNotBlank() && target > 0) onSave(WishPlan(id = initial?.id ?: java.util.UUID.randomUUID().toString(), title = title.trim(), targetMinor = target, savedMinor = savedAmount.coerceAtMost(target), note = note.trim())) }) { Text("保存", color = LocalPlushPalette.current.rose, fontWeight = FontWeight.Black) } }) }

private fun List<LifeEvent>.withBirthday(profile: ProfileEntity?, enabled: Boolean): List<LifeEvent> { val birthday = profile?.birthDate?.let { runCatching { LocalDate.parse(it) }.getOrNull() }; if (!enabled || birthday == null) return this; val today = LocalDate.now(); var next = birthday.withYear(today.year); if (next.isBefore(today)) next = next.plusYears(1); return (this.filterNot { it.id == "birthday_${profile.id}" } + LifeEvent(id = "birthday_${profile.id}", title = "我的生日", date = next.toString(), type = "birthday", note = "给自己留一份温柔祝福")).sortedBy { it.localDate() } }
private fun List<LifeEvent>.upcoming(): List<LifeEvent> = filter { !it.localDate().isBefore(LocalDate.now()) }.sortedBy { it.localDate() }
private fun LifeEvent.plannerColor(): Color = when (type) { "birthday" -> Color(0xFFFF718F); "gift" -> Color(0xFFFFA126); "travel" -> Color(0xFF69C79A); "meet" -> Color(0xFF83B7F1); "statutory" -> Color(0xFF3B8BEA); else -> Color(0xFFA58AE8) }
private fun LifeEvent.plannerIcon() = when (type) { "birthday" -> Icons.Default.Celebration; "gift" -> Icons.Default.Redeem; "travel" -> Icons.Default.Flight; "meet" -> Icons.Default.Favorite; "statutory" -> Icons.Default.WorkspacePremium; else -> Icons.Default.CalendarMonth }
private fun LifeEvent.lunarHint(): String = localDate().calendarLabel()
