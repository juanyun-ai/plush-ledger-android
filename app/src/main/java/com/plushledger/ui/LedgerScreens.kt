package com.plushledger.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.BoxWithConstraints
import android.app.DatePickerDialog
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.DirectionsBoat
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material.icons.filled.Flight
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.LocalGroceryStore
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Redeem
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.zIndex
import com.plushledger.data.AccountEntity
import com.plushledger.data.AiLedgerAnalysis
import com.plushledger.R
import com.plushledger.data.CategoryCatalog
import com.plushledger.data.CategoryEntity
import com.plushledger.data.CategorySpend
import com.plushledger.data.LedgerState
import com.plushledger.data.Money
import com.plushledger.data.TransactionEntity
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
    ledger: LedgerState,
    selectedDate: LocalDate,
    onMonth: (Long) -> Unit,
    onDate: (LocalDate) -> Unit,
    onDelete: (String) -> Unit,
    onRecord: () -> Unit,
    onBills: () -> Unit,
    aiSuggestions: List<AiLedgerAnalysis>,
    isAiAnalyzing: Boolean,
    onAnalyzeAi: (String) -> Unit,
    onSaveAi: (List<AiLedgerAnalysis>) -> Unit,
    onDismissAi: () -> Unit,
    feedState: LazyListState = rememberLazyListState(),
    onUpdate: (String, String, String?, String?, String, LocalDate) -> Unit = { _, _, _, _, _, _ -> }
) {
    val palette = LocalPlushPalette.current
    val context = LocalContext.current
    val plannerUserId = ledger.profile?.id ?: "local"
    var showCalendar by rememberSaveable { mutableStateOf(false) }
    var showAiDialog by rememberSaveable { mutableStateOf(false) }
    val aiDraftStore = remember(plannerUserId) { AiDraftStore(context.applicationContext, plannerUserId) }
    var aiText by rememberSaveable(plannerUserId) { mutableStateOf("") }
    var plannerPage by rememberSaveable { mutableStateOf<String?>(null) }
    when (plannerPage) {
        "calendar" -> {
            LifeCalendarScreen(plannerUserId, ledger.profile, onBack = { plannerPage = null })
            return
        }
        "wishes" -> {
            GiftWishScreen(plannerUserId, onBack = { plannerPage = null })
            return
        }
        "anniversary" -> {
            AnniversaryScreen(plannerUserId, ledger.profile, onBack = { plannerPage = null })
            return
        }
    }
    LaunchedEffect(aiSuggestions) {
        if (aiSuggestions.isNotEmpty()) {
            showAiDialog = false
        }
    }
    val month = YearMonth.from(selectedDate)
    val categoryMap = remember(ledger.categories) { ledger.categories.associateBy { it.id } }
    val (todayExpense, yesterdayExpense) = remember(ledger.transactions, selectedDate) {
        val previousDay = selectedDate.minusDays(1)
        var current = 0L
        var previous = 0L
        ledger.transactions.forEach { entry ->
            if (entry.type == "expense") when (entry.localDate()) {
                selectedDate -> current += entry.amountMinor
                previousDay -> previous += entry.amountMinor
            }
        }
        current to previous
    }
    val recent = remember(ledger.transactions, month) {
        ledger.transactions.asSequence().filter { YearMonth.from(it.localDate()) == month }.take(4).toList()
    }
    var detailId by rememberSaveable(plannerUserId) { mutableStateOf<String?>(null) }
    val detail = detailId?.let { id -> ledger.transactions.firstOrNull { it.id == id } }
    if (detail != null) {
        BackHandler { detailId = null }
        BillDetailScreen(
            record = detail, category = categoryMap[detail.categoryId],
            account = ledger.accounts.firstOrNull { it.id == detail.accountId },
            categories = ledger.categories, accounts = ledger.accounts,
            onBack = { detailId = null },
            onDelete = { onDelete(detail.id); detailId = null },
            onUpdate = { amount, category, account, note, date ->
                onUpdate(detail.id, amount, category, account, note, date)
                detailId = null
            }
        )
        return
    }
    val visibilityKey = "mask_" + plannerUserId
    val prefs = remember { context.getSharedPreferences("plush_user_settings", android.content.Context.MODE_PRIVATE) }
    var masked by rememberSaveable(visibilityKey) { mutableStateOf(prefs.getBoolean(visibilityKey, false)) }
    LazyColumn(
        state = feedState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            BrandHeader(
                title = "绒绒记账",
                subtitle = "今天也记下一点生活",
                trailing = month.format(DateTimeFormatter.ofPattern("yyyy年M月")),
                onTrailingClick = { showCalendar = !showCalendar }
            )
        }
        if (showCalendar) {
            item {
                CalendarSelector(selectedDate, month, onMonth) {
                    onDate(it)
                    showCalendar = false
                }
            }
        }
        item {
            MonthlyOverview(ledger.summary, masked) {
                masked = !masked
                prefs.edit().putBoolean(visibilityKey, masked).apply()
            }
        }
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                PlushButton("记一笔", Icons.Default.EditNote, Modifier.weight(1f), onClick = onRecord)
                PlushButton("AI 记账", Icons.Default.AutoAwesome, Modifier.weight(1f), color = palette.surfaceAlt) {
                    aiText = aiDraftStore.load()
                    onDismissAi()
                    showAiDialog = true
                }
            }
        }
        if (!masked) item {
            val day = if (selectedDate == LocalDate.now()) "今日" else selectedDate.format(DateTimeFormatter.ofPattern("M月d日"))
            val change = when {
                todayExpense == yesterdayExpense -> "与前一天持平"
                todayExpense > yesterdayExpense -> "比前一天多 " + Money.formatCny(todayExpense - yesterdayExpense)
                else -> "比前一天少 " + Money.formatCny(yesterdayExpense - todayExpense)
            }
            FlowRow(Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(day + "支出 " + Money.formatCny(todayExpense), color = palette.ink, fontSize = 13.sp,
                    modifier = Modifier.padding(end = 6.dp))
                Text(change, color = palette.muted, fontSize = 13.sp)
            }
        }
        item {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("最近记录", fontSize = 19.sp, color = palette.ink, fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f))
                TextButton(onClick = onBills) {
                    Text("全部账单", color = palette.muted, fontSize = 13.sp)
                    Icon(Icons.Default.ChevronRight, null, tint = palette.muted, modifier = Modifier.size(17.dp))
                }
            }
            if (recent.isEmpty()) EmptyPanel("这个月还没有记录，点「记一笔」开始")
            else PlushCard(padding = 12.dp) {
                recent.forEachIndexed { index, record ->
                    androidx.compose.runtime.key(record.id) {
                        CompactTransactionRow(record, categoryMap, onDelete, masked = masked, showDelete = false) {
                            detailId = record.id
                        }
                    }
                    if (index != recent.lastIndex) Box(Modifier.padding(start = 54.dp).fillMaxWidth().height(1.dp).background(palette.border.copy(alpha = 0.55f)))
                }
            }
        }
        item {
            LifePlannerPreview(
                userId = plannerUserId,
                profile = ledger.profile,
                onOpenCalendar = { plannerPage = "calendar" },
                onOpenAnniversaries = { plannerPage = "anniversary" },
                onOpenWishes = { plannerPage = "wishes" }
            )
        }
    }

    if (showAiDialog) {
        AiEntryDialog(
            text = aiText,
            analyzing = isAiAnalyzing,
            onTextChange = { aiText = it.take(160) },
            onDismiss = {
                if (!isAiAnalyzing) {
                    showAiDialog = false
                }
            },
            onAnalyze = { onAnalyzeAi(aiText) },
            onSaveDraft = {
                aiDraftStore.save(aiText)
                Toast.makeText(context, "AI 记账草稿已暂存", Toast.LENGTH_SHORT).show()
                showAiDialog = false
            },
            onClearDraft = {
                aiText = ""
                aiDraftStore.clear()
                Toast.makeText(context, "已清空 AI 记账输入", Toast.LENGTH_SHORT).show()
            }
        )
    }

    if (aiSuggestions.isNotEmpty()) {
        AiBatchConfirmationDialog(
            suggestions = aiSuggestions,
            categories = ledger.categories,
            accounts = ledger.accounts,
            onDismiss = onDismissAi,
            onConfirm = { confirmed ->
                aiDraftStore.clear()
                aiText = ""
                onSaveAi(confirmed)
            }
        )
    }
}

@Composable
private fun MonthlyOverview(summary: com.plushledger.data.LedgerSummary, masked: Boolean, toggleMask: () -> Unit) {
    val palette = LocalPlushPalette.current
    val expense = summary.expenseMinor
    val value = if (masked) "••••" else Money.formatCny(expense)
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(26.dp))
            .background(Brush.linearGradient(listOf(
                palette.surfaceAlt, palette.surfaceAlt, androidx.compose.ui.graphics.lerp(palette.surfaceAlt, palette.rose, 0.17f)
            ))).padding(horizontal = 18.dp, vertical = 16.dp)
    ) {
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val scale = LocalDensity.current.fontScale
            val compact = maxWidth < 282.dp || scale > 1.18f
            val art = if (compact) 66.dp else 94.dp
            val room = maxWidth - art - 4.dp
            val size = if (room.value < value.length * 19 * scale) 26 else 34
            val below = room.value < value.length * size * 0.6f * scale
            Column {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("月支出", fontWeight = FontWeight.SemiBold, color = palette.ink, fontSize = 15.sp)
                            IconButton(onClick = toggleMask) {
                                Icon(if (masked) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                    contentDescription = if (masked) "显示首页金额" else "隐藏首页金额",
                                    tint = palette.muted, modifier = Modifier.size(19.dp))
                            }
                        }
                        if (!below) Text(value, color = palette.ink, fontWeight = FontWeight.Bold, fontSize = size.sp,
                            letterSpacing = (-0.6).sp)
                    }
                    Box(contentAlignment = Alignment.Center) {
                        Box(Modifier.size(art).clip(CircleShape).background(palette.surface.copy(alpha = 0.46f)))
                        MascotArt(art, R.drawable.mascot_action_coin)
                        Icon(Icons.Default.AutoAwesome, null, tint = palette.rose, modifier = Modifier.align(Alignment.TopEnd).size(16.dp))
                    }
                }
                if (below) Text(value, color = palette.ink, fontWeight = FontWeight.Bold, fontSize = 26.sp,
                    modifier = Modifier.padding(top = 4.dp))
            }
        }
        Spacer(Modifier.height(16.dp))
        MoneyPair("月收入", summary.incomeMinor, "月结余", summary.incomeMinor - expense, masked)
        val limit = summary.budgetLimitMinor
        if (!masked && limit > 0) {
            val remaining = limit - expense
            val progress by animateFloatAsState((expense.toFloat() / limit).coerceIn(0f, 1f), tween(240), label = "budget")
            Spacer(Modifier.height(18.dp))
            Box(Modifier.fillMaxWidth().height(6.dp).clip(CircleShape).background(palette.ink.copy(alpha = 0.09f))) {
                Box(Modifier.fillMaxHeight().fillMaxWidth(progress).clip(CircleShape)
                    .background(if (remaining < 0) palette.coral else palette.rose))
            }
            Spacer(Modifier.height(8.dp))
            Text((if (remaining < 0) "超出预算 " else "预算剩余 ") + Money.formatCny(kotlin.math.abs(remaining)),
                color = palette.ink, fontSize = 13.sp)
        }
    }
}

@Composable
private fun AiEntryDialog(
    text: String,
    analyzing: Boolean,
    onTextChange: (String) -> Unit,
    onDismiss: () -> Unit,
    onAnalyze: () -> Unit,
    onSaveDraft: () -> Unit,
    onClearDraft: () -> Unit
) {
    val palette = LocalPlushPalette.current
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(
            modifier = Modifier.fillMaxWidth(0.9f),
            shape = RoundedCornerShape(28.dp),
            color = palette.surface,
            border = androidx.compose.foundation.BorderStroke(1.dp, palette.border),
            shadowElevation = 18.dp
        ) {
            Column(Modifier.padding(horizontal = 24.dp, vertical = 18.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("AI 智能记账", color = palette.ink, fontWeight = FontWeight.Black, fontSize = 24.sp)
                    Spacer(Modifier.width(8.dp))
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = Color(0xFFFFC85A), modifier = Modifier.size(20.dp))
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    "例如“6月27日，买了一杯瑞幸咖啡，微信支付”。",
                    color = palette.muted,
                    fontSize = 12.sp,
                    lineHeight = 18.sp
                )
                Spacer(Modifier.height(12.dp))
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = palette.surface,
                    border = androidx.compose.foundation.BorderStroke(1.5.dp, Color(0xFFFFDFC0)),
                    shadowElevation = 5.dp
                ) {
                    BasicTextField(
                        value = text,
                        onValueChange = onTextChange,
                        enabled = !analyzing,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 72.dp).padding(14.dp),
                        textStyle = androidx.compose.ui.text.TextStyle(color = palette.ink, fontSize = 16.sp, lineHeight = 22.sp),
                        decorationBox = { inner ->
                            if (text.isBlank()) Text("输入账目内容", color = palette.muted.copy(alpha = 0.72f), fontSize = 16.sp)
                            inner()
                        }
                    )
                }
                Spacer(Modifier.height(10.dp))
                if (analyzing) {
                    AiAnalyzingIndicator()
                } else {
                    Text("识别结果会先由你确认，未确认不会写入账本。", color = palette.muted, fontSize = 11.sp)
                }
                Spacer(Modifier.height(10.dp))
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom) {
                    MascotArt(58.dp, R.drawable.mascot_action_think)
                    Spacer(Modifier.weight(1f))
                    TextButton(onClick = onClearDraft, enabled = text.isNotBlank() && !analyzing) {
                        Text("清空", color = palette.coral, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                    TextButton(onClick = onSaveDraft, enabled = text.isNotBlank() && !analyzing) {
                        Text("暂存", color = palette.muted, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                    TextButton(onClick = onDismiss, enabled = !analyzing) {
                        Text("取消", color = palette.pink, fontWeight = FontWeight.Black, fontSize = 15.sp)
                    }
                    Spacer(Modifier.width(10.dp))
                    Surface(
                        modifier = Modifier.clip(RoundedCornerShape(24.dp)).clickable(enabled = text.isNotBlank() && !analyzing, onClick = onAnalyze),
                        shape = RoundedCornerShape(24.dp),
                        color = if (text.isNotBlank() && !analyzing) palette.moss else palette.moss.copy(alpha = 0.42f),
                        shadowElevation = 7.dp
                    ) {
                        Text(
                            if (analyzing) "正在识别" else "开始识别",
                            modifier = Modifier.padding(horizontal = 24.dp, vertical = 10.dp),
                            color = Color.White,
                            fontWeight = FontWeight.Black,
                            fontSize = 15.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AiAnalyzingIndicator() {
    val palette = LocalPlushPalette.current
    val transition = rememberInfiniteTransition(label = "ai-analyzing")
    val pulse by transition.animateFloat(
        initialValue = 0.72f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(720), RepeatMode.Reverse),
        label = "pulse"
    )
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            Icons.Default.AutoAwesome,
            contentDescription = null,
            tint = Color(0xFFFFC85A),
            modifier = Modifier.size(22.dp).scale(pulse).alpha(pulse)
        )
        Spacer(Modifier.width(10.dp))
        Text("绒绒正在理解日期、分类和账户", color = palette.moss, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.width(8.dp))
        repeat(3) { index ->
            Box(
                Modifier.padding(horizontal = 2.dp).size(5.dp)
                    .scale((pulse - index * 0.08f).coerceAtLeast(0.62f))
                    .clip(CircleShape)
                    .background(palette.moss.copy(alpha = 0.55f + index * 0.12f))
            )
        }
    }
}

@Composable
private fun AiConfirmationDialog(
    suggestion: AiLedgerAnalysis,
    categories: List<CategoryEntity>,
    accounts: List<AccountEntity>,
    onDismiss: () -> Unit,
    onConfirm: (AiLedgerAnalysis) -> Unit
) {
    val palette = LocalPlushPalette.current
    val dateFormatter = remember { DateTimeFormatter.ofPattern("yyyy-MM-dd") }
    var type by rememberSaveable(suggestion.sourceText) { mutableStateOf(suggestion.type) }
    var amountText by rememberSaveable(suggestion.sourceText) {
        mutableStateOf(BigDecimal(suggestion.amountMinor).movePointLeft(2).stripTrailingZeros().toPlainString())
    }
    var dateText by rememberSaveable(suggestion.sourceText) {
        mutableStateOf(
            Instant.ofEpochMilli(suggestion.occurredAt).atZone(ZoneId.systemDefault())
                .format(dateFormatter)
        )
    }
    var categoryId by rememberSaveable(suggestion.sourceText) { mutableStateOf(suggestion.categoryId) }
    var accountId by rememberSaveable(suggestion.sourceText) { mutableStateOf(suggestion.accountId) }
    var note by rememberSaveable(suggestion.sourceText) { mutableStateOf(suggestion.note.ifBlank { suggestion.sourceText }) }
    val typeCategories = categories.filter { it.kind == type }
    val selectedCategory = typeCategories.firstOrNull { it.id == categoryId }
    val selectedAccount = accounts.firstOrNull { it.id == accountId }
    val parsedAmount = Money.parseToMinor(amountText)
    val parsedDate = runCatching {
        LocalDate.parse(dateText.trim(), dateFormatter).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
    }.getOrNull()
    val canConfirm = parsedAmount != null && parsedAmount > 0 && parsedDate != null && selectedCategory != null && selectedAccount != null

    LaunchedEffect(type) {
        if (typeCategories.none { it.id == categoryId }) {
            categoryId = typeCategories.firstOrNull { it.parentId != null }?.id ?: typeCategories.firstOrNull()?.id
        }
    }
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(
            modifier = Modifier.fillMaxWidth(0.82f),
            shape = RoundedCornerShape(28.dp),
            color = palette.surface,
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFFD58A)),
            shadowElevation = 20.dp
        ) {
            Column(Modifier.padding(horizontal = 22.dp, vertical = 18.dp)) {
                Row(verticalAlignment = Alignment.Top) {
                    Column(Modifier.weight(1f)) {
                        Text("确认这笔账", color = palette.ink, fontWeight = FontWeight.Black, fontSize = 24.sp)
                        Spacer(Modifier.height(8.dp))
                        Text(suggestion.sourceText, color = palette.muted, fontSize = 12.sp, lineHeight = 18.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    }
                    MascotArt(70.dp, R.drawable.mascot_action_record)
                }
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    AiTypeChoice("支出", type == "expense", Modifier.weight(1f)) { type = "expense" }
                    AiTypeChoice("收入", type == "income", Modifier.weight(1f)) { type = "income" }
                }
                Spacer(Modifier.height(8.dp))
                AiEditableTextRow("金额", amountText, { amountText = it.filter { char -> char.isDigit() || char == '.' }.take(12) }, "例如 15.50", KeyboardType.Decimal)
                AiEditableTextRow("日期", dateText, { dateText = it.take(10) }, "yyyy-MM-dd")
                AiEditableChoiceRow("分类", selectedCategory?.name ?: "请选择", typeCategories, { it.name }) { categoryId = it.id }
                AiEditableChoiceRow("账户", selectedAccount?.name ?: "请选择", accounts, { it.name }) { accountId = it.id }
                AiEditableTextRow("备注", note, { note = it.take(80) }, "备注")
                if (!canConfirm) {
                    Text("请检查金额、日期、分类和账户。", color = palette.coral, fontSize = 11.sp)
                }
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = palette.muted, modifier = Modifier.size(17.dp))
                    Spacer(Modifier.width(7.dp))
                    Text(
                        if (suggestion.cloudAssisted) "已由已配置的 AI 服务辅助识别。" else "本次使用离线规则识别，不会上传文字。",
                        color = palette.muted,
                        fontSize = 10.sp
                    )
                }
                Spacer(Modifier.height(12.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically) {
                    TextButton(onClick = onDismiss) {
                        Text("取消", color = palette.pink, fontWeight = FontWeight.Black, fontSize = 15.sp)
                    }
                    Spacer(Modifier.width(14.dp))
                    Surface(
                        modifier = Modifier.clip(RoundedCornerShape(24.dp)).clickable(enabled = canConfirm) {
                            val category = selectedCategory ?: return@clickable
                            val account = selectedAccount ?: return@clickable
                            onConfirm(
                                suggestion.copy(
                                    type = type,
                                    amountMinor = parsedAmount ?: return@clickable,
                                    categoryId = category.id,
                                    categoryLabel = category.name,
                                    accountId = account.id,
                                    accountLabel = account.name,
                                    note = note.trim(),
                                    occurredAt = parsedDate ?: return@clickable
                                )
                            )
                        },
                        shape = RoundedCornerShape(24.dp),
                        color = if (canConfirm) palette.moss else palette.moss.copy(alpha = 0.42f),
                        shadowElevation = 7.dp
                    ) {
                        Text(
                            "确认记账",
                            modifier = Modifier.padding(horizontal = 24.dp, vertical = 10.dp),
                            color = Color.White,
                            fontWeight = FontWeight.Black,
                            fontSize = 15.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AiBatchConfirmationDialog(
    suggestions: List<AiLedgerAnalysis>,
    categories: List<CategoryEntity>,
    accounts: List<AccountEntity>,
    onDismiss: () -> Unit,
    onConfirm: (List<AiLedgerAnalysis>) -> Unit
) {
    if (suggestions.size == 1) {
        AiConfirmationDialog(
            suggestion = suggestions.first(),
            categories = categories,
            accounts = accounts,
            onDismiss = onDismiss,
            onConfirm = { onConfirm(listOf(it)) }
        )
        return
    }
    val palette = LocalPlushPalette.current
    val formatter = remember { DateTimeFormatter.ofPattern("M月d日", Locale.CHINA) }
    var drafts by remember(suggestions) { mutableStateOf(suggestions) }
    var editingIndex by rememberSaveable { mutableStateOf<Int?>(null) }
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(
            modifier = Modifier.fillMaxWidth(0.9f),
            shape = RoundedCornerShape(30.dp),
            color = palette.surface,
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFFD58A)),
            shadowElevation = 20.dp
        ) {
            Column(Modifier.padding(horizontal = 22.dp, vertical = 18.dp)) {
                Row(verticalAlignment = Alignment.Top) {
                    Column(Modifier.weight(1f)) {
                        Text("确认 ${drafts.size} 笔账", color = palette.ink, fontWeight = FontWeight.Black, fontSize = 25.sp)
                        Spacer(Modifier.height(6.dp))
                        Text("点击任意一条，可以修改金额、日期、分类和账户。", color = palette.muted, fontSize = 12.sp)
                    }
                    MascotArt(62.dp, R.drawable.mascot_action_record)
                }
                Spacer(Modifier.height(12.dp))
                Column(
                    Modifier
                        .fillMaxWidth()
                        .heightIn(max = 380.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    drafts.forEachIndexed { index, suggestion ->
                        val date = Instant.ofEpochMilli(suggestion.occurredAt)
                            .atZone(ZoneId.systemDefault())
                            .format(formatter)
                        Surface(
                            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).clickable { editingIndex = index },
                            shape = RoundedCornerShape(18.dp),
                            color = if (suggestion.type == "income") palette.moss.copy(alpha = 0.11f) else Color(0xFFFFF7EC),
                            border = androidx.compose.foundation.BorderStroke(1.dp, palette.border)
                        ) {
                            Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Surface(shape = CircleShape, color = if (suggestion.type == "income") palette.moss else palette.rose) {
                                    Text(
                                        "${index + 1}",
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        color = Color.White,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 12.sp
                                    )
                                }
                                Spacer(Modifier.width(10.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        "${if (suggestion.type == "income") "+" else "-"}${Money.formatCny(suggestion.amountMinor)}  ·  ${suggestion.categoryLabel}",
                                        color = palette.ink,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 15.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        "$date  ·  ${suggestion.accountLabel}  ·  ${suggestion.note.ifBlank { suggestion.sourceText }}",
                                        color = palette.muted,
                                        fontSize = 11.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Icon(Icons.Default.ChevronRight, contentDescription = "编辑", tint = palette.muted, modifier = Modifier.size(20.dp))
                            }
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = palette.muted, modifier = Modifier.size(17.dp))
                    Spacer(Modifier.width(7.dp))
                    Text("未确认前不会写入账本。确认后会一次保存 ${drafts.size} 笔。", color = palette.muted, fontSize = 10.sp)
                }
                Spacer(Modifier.height(12.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically) {
                    TextButton(onClick = onDismiss) {
                        Text("取消", color = palette.pink, fontWeight = FontWeight.Black, fontSize = 15.sp)
                    }
                    Spacer(Modifier.width(14.dp))
                    Surface(
                        modifier = Modifier.clip(RoundedCornerShape(24.dp)).clickable { onConfirm(drafts) },
                        shape = RoundedCornerShape(24.dp),
                        color = palette.moss,
                        shadowElevation = 7.dp
                    ) {
                        Text(
                            "确认全部",
                            modifier = Modifier.padding(horizontal = 24.dp, vertical = 10.dp),
                            color = Color.White,
                            fontWeight = FontWeight.Black,
                            fontSize = 15.sp
                        )
                    }
                }
            }
        }
    }
    editingIndex?.let { index ->
        AiConfirmationDialog(
            suggestion = drafts[index],
            categories = categories,
            accounts = accounts,
            onDismiss = { editingIndex = null },
            onConfirm = { edited ->
                drafts = drafts.toMutableList().also { it[index] = edited }
                editingIndex = null
            }
        )
    }
}

@Composable
private fun AiTypeChoice(label: String, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val palette = LocalPlushPalette.current
    Surface(
        modifier = modifier.clip(RoundedCornerShape(18.dp)).clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = if (selected) palette.rose else palette.surfaceAlt,
        border = androidx.compose.foundation.BorderStroke(1.dp, if (selected) palette.rose else palette.border)
    ) {
        Text(label, modifier = Modifier.padding(vertical = 8.dp), color = if (selected) Color.White else palette.ink, textAlign = androidx.compose.ui.text.style.TextAlign.Center, fontWeight = FontWeight.Black)
    }
}

@Composable
private fun AiEditableTextRow(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    val palette = LocalPlushPalette.current
    Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
        Surface(shape = RoundedCornerShape(18.dp), color = Color(0xFFFFF3DE)) {
            Text(
                label,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                color = Color(0xFF9A7045),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(Modifier.width(10.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.weight(1f),
            placeholder = { Text(placeholder, fontSize = 12.sp) },
            textStyle = androidx.compose.ui.text.TextStyle(color = palette.ink, fontSize = 13.sp, fontWeight = FontWeight.Bold),
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            singleLine = true,
            shape = RoundedCornerShape(14.dp)
        )
    }
}

@Composable
private fun <T> AiEditableChoiceRow(
    label: String,
    value: String,
    options: List<T>,
    optionLabel: (T) -> String,
    onSelect: (T) -> Unit
) {
    val palette = LocalPlushPalette.current
    var expanded by remember { mutableStateOf(false) }
    Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
        Surface(shape = RoundedCornerShape(18.dp), color = Color(0xFFFFF3DE)) {
            Text(label, modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp), color = Color(0xFF9A7045), fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.width(10.dp))
        Box(Modifier.weight(1f)) {
            Surface(
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).clickable { expanded = true },
                shape = RoundedCornerShape(14.dp),
                color = palette.surface,
                border = androidx.compose.foundation.BorderStroke(1.dp, palette.border)
            ) {
                Row(Modifier.padding(horizontal = 12.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(value, modifier = Modifier.weight(1f), color = palette.ink, fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1)
                    Icon(Icons.Default.ExpandMore, contentDescription = "选择$label", tint = palette.muted, modifier = Modifier.size(18.dp))
                }
            }
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                options.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(optionLabel(option), color = palette.ink) },
                        onClick = { onSelect(option); expanded = false }
                    )
                }
            }
        }
    }
}

@Composable
fun BillsScreen(
    ledger: LedgerState,
    selectedDate: LocalDate,
    onMonth: (Long) -> Unit,
    onDate: (LocalDate) -> Unit,
    onDelete: (String) -> Unit,
    onUpdate: (String, String, String?, String?, String, LocalDate) -> Unit
) {
    var filter by rememberSaveable { mutableStateOf("all") }
    var showCalendar by rememberSaveable { mutableStateOf(false) }
    var showSearch by rememberSaveable { mutableStateOf(false) }
    var query by rememberSaveable { mutableStateOf("") }
    var selectedRecordId by rememberSaveable { mutableStateOf<String?>(null) }
    val palette = LocalPlushPalette.current
    val month = YearMonth.from(selectedDate)
    val listState = rememberLazyListState()
    val categoryMap = remember(ledger.categories) { ledger.categories.associateBy { it.id } }
    val monthRecords = remember(ledger.transactions, month) { ledger.transactions.filter { YearMonth.from(it.localDate()) == month } }
    val grouped = remember(monthRecords, categoryMap, query, filter) {
        monthRecords.asSequence()
        .filter { filter == "all" || it.type == filter }
        .filter {
            query.isBlank() ||
                it.note.contains(query, true) ||
                categoryMap[it.categoryId]?.name?.contains(query, true) == true
        }
        .sortedByDescending { it.occurredAt }
        .groupBy { it.localDate() }
    }
    val monthExpense = remember(monthRecords) { monthRecords.filter { it.type == "expense" }.sumOf { it.amountMinor } }
    val monthIncome = remember(monthRecords) { monthRecords.filter { it.type == "income" }.sumOf { it.amountMinor } }
    val selectedRecord = ledger.transactions.firstOrNull { it.id == selectedRecordId }

    if (selectedRecord != null) {
        BackHandler { selectedRecordId = null }
        BillDetailScreen(
            record = selectedRecord,
            category = categoryMap[selectedRecord.categoryId],
            account = ledger.accounts.firstOrNull { it.id == selectedRecord.accountId },
            categories = ledger.categories,
            accounts = ledger.accounts,
            onBack = { selectedRecordId = null },
            onDelete = {
                onDelete(selectedRecord.id)
                selectedRecordId = null
            },
            onUpdate = { amount, categoryId, accountId, note, occurredAt ->
                onUpdate(selectedRecord.id, amount, categoryId, accountId, note, occurredAt)
                selectedRecordId = null
            }
        )
        return
    }

    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            BrandHeader(
                "账单",
                "每一笔，都有来处",
                month.format(DateTimeFormatter.ofPattern("yyyy年M月")),
                onTrailingClick = { showCalendar = !showCalendar },
                trailingAction = { showSearch = !showSearch; if (!showSearch) query = "" }
            )
        }
        if (showSearch) {
            item {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it.take(30) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    placeholder = { Text("搜索分类、备注") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
        item { ReferenceSegment(listOf("all" to "全部", "expense" to "支出", "income" to "收入"), filter, { filter = it }) }
        if (showCalendar) item { CalendarSelector(selectedDate, month, onMonth) { onDate(it); showCalendar = false } }
        item {
            WarmPanel(padding = 16.dp) {
                MoneyPair("月支出",monthExpense,"月收入",monthIncome)
            }
        }
        grouped.forEach { (date, dayRecords) ->
            item(key = "date-$date") {
                Column(Modifier.fillMaxWidth()) {
                    Text(dayTitle(date), color = palette.ink, fontWeight = FontWeight.Bold)
                    val out = dayRecords.filter { it.type == "expense" }.sumOf { it.amountMinor }
                    val incoming = dayRecords.filter { it.type == "income" }.sumOf { it.amountMinor }
                    Text("支出 " + Money.formatCny(out) + "   收入 " + Money.formatCny(incoming),
                        color = palette.muted, fontSize = 13.sp)
                }
            }
            items(dayRecords, key = { "bill-" + it.id }) { record ->
                PlushCard(Modifier.fillMaxWidth(), padding = 8.dp) {
                    CompactTransactionRow(record, categoryMap, onDelete) { selectedRecordId = record.id }
                }
            }
        }
        if (grouped.isEmpty()) item { EmptyPanel("这个月还没有符合条件的账目") }
    }
}

@Composable
private fun BillDetailScreen(
    record: TransactionEntity,
    category: CategoryEntity?,
    account: AccountEntity?,
    categories: List<CategoryEntity>,
    accounts: List<AccountEntity>,
    onBack: () -> Unit,
    onDelete: () -> Unit,
    onUpdate: (String, String?, String?, String, LocalDate) -> Unit
) {
    val palette = LocalPlushPalette.current
    var confirmDelete by remember { mutableStateOf(false) }
    var showEditor by remember { mutableStateOf(false) }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(Modifier.fillMaxWidth().height(58.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回", tint = palette.ink) }
                Text("账单详情", modifier = Modifier.weight(1f), color = palette.ink, fontSize = 24.sp, fontWeight = FontWeight.Black, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                IconButton(onClick = { showEditor = true }) {
                    Icon(Icons.Default.EditNote, contentDescription = "编辑账目", tint = palette.ink)
                }
            }
        }
        item {
            val value = when (record.type) {
                "income" -> Money.formatCny(record.amountMinor, true)
                "expense" -> "-" + Money.formatCny(record.amountMinor)
                else -> Money.formatCny(record.amountMinor)
            }
            WarmPanel(padding = 20.dp) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    CategoryArt(category?.name, 48.dp)
                    Text(category?.name ?: "未分类", modifier = Modifier.weight(1f).padding(horizontal = 10.dp),
                        color = palette.ink, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    MascotArt(64.dp, R.drawable.mascot_action_record)
                }
                Spacer(Modifier.height(10.dp))
                Text(value, color = if (record.type == "income") palette.moss else palette.ink,
                    fontSize = if (value.length > 11) 24.sp else 32.sp, fontWeight = FontWeight.Bold)
            }
        }
        item {
            PlushCard(padding = 18.dp) {
                DetailRow("分类", category?.name ?: "未分类")
                DetailRow("账户", account?.name ?: "默认账户")
                DetailRow("日期", record.localDate().format(DateTimeFormatter.ofPattern("yyyy年M月d日")))
                DetailRow("备注", record.note.ifBlank { "无备注" })
            }
        }
        item {
            PlushButton("编辑这笔账", Icons.Default.EditNote, Modifier.fillMaxWidth()) { showEditor = true }
        }
        item {
            androidx.compose.material3.OutlinedButton(onClick = { confirmDelete = true }, modifier = Modifier.fillMaxWidth().height(54.dp), shape = RoundedCornerShape(20.dp)) {
                Icon(Icons.Default.Delete, contentDescription = null, tint = palette.coral)
                Spacer(Modifier.width(8.dp))
                Text("删除记录", color = Color(0xFFB4423C), fontWeight = FontWeight.Bold)
            }
        }
    }
    if (confirmDelete) {
        ConfirmDialog("删除账目", "是否要删除“${record.note.ifBlank { category?.name ?: "这笔账目" }}”？", onDismiss = { confirmDelete = false }) {
            onDelete()
            confirmDelete = false
        }
    }
    if (showEditor) {
        BillEditDialog(
            record = record,
            categories = categories,
            accounts = accounts,
            onDismiss = { showEditor = false },
            onSave = { amount, categoryId, accountId, note, occurredAt ->
                onUpdate(amount, categoryId, accountId, note, occurredAt)
                showEditor = false
            }
        )
    }
}

@Composable
@OptIn(ExperimentalLayoutApi::class)
private fun BillEditDialog(
    record: TransactionEntity,
    categories: List<CategoryEntity>,
    accounts: List<AccountEntity>,
    onDismiss: () -> Unit,
    onSave: (String, String?, String?, String, LocalDate) -> Unit
) {
    val context = LocalContext.current
    val palette = LocalPlushPalette.current
    var amount by remember(record.id) { mutableStateOf("%.2f".format(Locale.US, record.amountMinor / 100.0)) }
    var categoryId by remember(record.id) { mutableStateOf(record.categoryId) }
    var accountId by remember(record.id) { mutableStateOf(record.accountId) }
    var note by remember(record.id) { mutableStateOf(record.note) }
    var date by remember(record.id) { mutableStateOf(record.localDate()) }
    val allowedCategories = categories.filter { it.kind == record.type && it.parentId != null }.ifEmpty { categories.filter { it.kind == record.type } }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("编辑这笔账", color = palette.ink, fontWeight = FontWeight.Black) },
        text = {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                item { OutlinedTextField(amount, { if (it.length <= 15) amount = it }, label = { Text("金额") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth(), singleLine = true) }
                if (record.type != "transfer") item {
                    Text("分类", color = palette.muted, fontSize = 12.sp)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(7.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        allowedCategories.forEach { item -> SoftChip(item.name, categoryId == item.id, palette.rose) { categoryId = item.id } }
                    }
                }
                item {
                    Text("账户", color = palette.muted, fontSize = 12.sp)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(7.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        accounts.forEach { item -> SoftChip(item.name, accountId == item.id, palette.blue) { accountId = item.id } }
                    }
                }
                item {
                    Surface(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).clickable { DatePickerDialog(context, { _, year, month, day -> date = LocalDate.of(year, month + 1, day) }, date.year, date.monthValue - 1, date.dayOfMonth).show() }, shape = RoundedCornerShape(16.dp), color = palette.surfaceAlt) { Text("日期  ${date.format(DateTimeFormatter.ofPattern("yyyy年M月d日", Locale.CHINA))}", Modifier.padding(13.dp), color = palette.ink, fontWeight = FontWeight.Bold) }
                }
                item { OutlinedTextField(note, { note = it.take(80) }, label = { Text("备注") }, modifier = Modifier.fillMaxWidth(), singleLine = true) }
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("取消") } },
        confirmButton = { TextButton(enabled = Money.parseEntry(amount) != null, onClick = { onSave(amount, categoryId, accountId, note, date) }) { Text("保存修改", color = if (Money.parseEntry(amount) == null) palette.muted else palette.ink, fontWeight = FontWeight.Black) } }
    )
}

@Composable
private fun DetailRow(label: String, value: String) {
    val palette = LocalPlushPalette.current
    Row(Modifier.fillMaxWidth().padding(vertical = 11.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, modifier = Modifier.padding(end = 16.dp), color = palette.muted, fontSize = 13.sp)
        Text(value, modifier = Modifier.weight(1f), textAlign = androidx.compose.ui.text.style.TextAlign.End, color = palette.ink, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun BrandHeader(
    title: String,
    subtitle: String,
    trailing: String? = null,
    onTrailingClick: (() -> Unit)? = null,
    trailingAction: (() -> Unit)? = null
) {
    ReferenceHeader(
        title = title,
        subtitle = subtitle,
        month = trailing,
        branded = title == "绒绒记账",
        mascot = title == "账单",
        onMonth = onTrailingClick,
        mascotRes = when (title) {
            "绒绒记账" -> R.drawable.mascot_action_welcome
            "账单" -> R.drawable.mascot_action_coin
            "统计" -> R.drawable.mascot_action_stats
            else -> R.drawable.mascot_action_wave
        },
        trailingAction = trailingAction
    )
}

@Composable
private fun WarmPanel(
    modifier: Modifier = Modifier,
    padding: androidx.compose.ui.unit.Dp = 16.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val palette = LocalPlushPalette.current
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = palette.surfaceAlt,
        border = androidx.compose.foundation.BorderStroke(1.dp, palette.border),
        shadowElevation = 1.dp
    ) {
        Column(Modifier.padding(padding), content = content)
    }
}

private fun dayTitle(date: LocalDate): String {
    val today = LocalDate.now()
    val prefix = when (date) {
        today -> "今天"
        today.minusDays(1) -> "昨天"
        else -> ""
    }
    val formatted = date.format(DateTimeFormatter.ofPattern("M月d日 EEEE", Locale.CHINA))
    return if (prefix.isBlank()) formatted else "$prefix  $formatted"
}

@Composable
private fun MoneyPair(left: String, first: Long, right: String, second: Long, masked: Boolean = false) {
    val palette = LocalPlushPalette.current
    val a = if (masked) "••••" else Money.formatCny(first)
    val b = if (masked) "••••" else Money.formatCny(second)
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val longest = maxOf(a.length,b.length)
        val stacked = maxWidth.value < (longest * 22 + 34) * LocalDensity.current.fontScale || LocalDensity.current.fontScale > 1.35f
        if (stacked) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                MoneyLabel(left,a,palette.ink)
                MoneyLabel(right,b,if (!masked && second < 0) Color(0xFFAF4338) else palette.ink)
            }
        } else Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            MoneyLabel(left,a,palette.ink,Modifier.weight(1f))
            MoneyLabel(right,b,if (!masked && second < 0) Color(0xFFAF4338) else palette.ink,Modifier.weight(1f))
        }
    }
}

@Composable
private fun MoneyLabel(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Column(modifier) {
        Text(label, color = LocalPlushPalette.current.muted, fontSize = 13.sp)
        Spacer(Modifier.height(4.dp))
        Text(value, color = color, fontWeight = FontWeight.Bold, fontSize = 18.sp)
    }
}

@Composable
private fun BudgetNumber(label: String, value: Long, color: Color, modifier: Modifier = Modifier) {
    val palette = LocalPlushPalette.current
    Column(modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(7.dp).clip(androidx.compose.foundation.shape.CircleShape).background(color))
            Spacer(Modifier.width(6.dp))
            Text(label, color = palette.muted, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Spacer(Modifier.height(6.dp))
        Text(
            Money.formatCny(value),
            color = if (value < 0) color else palette.ink,
            fontWeight = FontWeight.Black,
            fontSize = 14.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RecordScreen(
    state: UiState,
    onBack: () -> Unit,
    onAdd: (String, String, String?, String?, String?, String, LocalDate) -> Boolean,
    onDefaultAccount: (String) -> Unit,
    onBudget: (String, String?) -> Unit,
    onAddAccount: (String, String) -> Unit,
    onDeleteAccount: (String) -> Unit,
    onAddCategory: (String, String) -> Unit,
    onDeleteCategory: (String) -> Unit,
    onDeleteTransaction: (String) -> Unit
) {
    val ledger = state.ledger
    val palette = LocalPlushPalette.current
    var type by rememberSaveable { mutableStateOf("expense") }
    var amount by rememberSaveable { mutableStateOf("") }
    var note by rememberSaveable { mutableStateOf("") }
    var query by rememberSaveable { mutableStateOf("") }
    var categoryId by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedParentId by rememberSaveable { mutableStateOf<String?>(null) }
    var accountId by rememberSaveable(state.defaultAccountId) { mutableStateOf(state.defaultAccountId) }
    var toAccountId by rememberSaveable { mutableStateOf<String?>(null) }
    var date by rememberSaveable { mutableStateOf(LocalDate.now()) }
    var showDate by rememberSaveable { mutableStateOf(false) }
    var showCategoryPicker by rememberSaveable { mutableStateOf(false) }
    var showNote by rememberSaveable { mutableStateOf(false) }
    var showAccounts by rememberSaveable { mutableStateOf(false) }
    var showBudget by rememberSaveable { mutableStateOf(false) }
    var showManage by rememberSaveable { mutableStateOf(false) }
    var budgetAmount by rememberSaveable { mutableStateOf("") }
    var budgetCategory by rememberSaveable { mutableStateOf<String?>(null) }
    var newAccount by rememberSaveable { mutableStateOf("") }
    var newCategory by rememberSaveable { mutableStateOf("") }
    var deleteAccount by remember { mutableStateOf<AccountEntity?>(null) }
    var deleteCategory by remember { mutableStateOf<CategoryEntity?>(null) }
    var managePage by rememberSaveable { mutableStateOf<String?>(null) }
    val categories = remember(ledger.categories, type) { ledger.categories.filter { it.kind == type } }
    val categoryRoots = remember(categories) { categories.filter { it.parentId == null } }
    val selectedParent = categoryRoots.firstOrNull { it.id == selectedParentId }
    val categoryMap = remember(ledger.categories) { ledger.categories.associateBy { it.id } }
    val shortcuts = remember(ledger.transactions, categoryMap) {
        ledger.transactions.asSequence()
            .filter { it.type == "expense" }
            .mapNotNull { categoryMap[it.categoryId] }
            .filter { it.kind == "expense" && it.parentId != null && categoryMap.containsKey(it.parentId) }
            .distinctBy { it.id }.take(5).toList()
    }
    val filtered = remember(ledger.transactions, categoryMap, query) {
        if (query.isBlank()) emptyList() else ledger.transactions.filter {
            it.note.contains(query, true) || categoryMap[it.categoryId]?.name?.contains(query, true) == true
        }
    }
    val focus = androidx.compose.ui.platform.LocalFocusManager.current
    BackHandler(enabled = state.savingEntry) { }

    if (showCategoryPicker && type == "expense") {
        val activeRootId = selectedParentId ?: categoryRoots.firstOrNull()?.id
        BackHandler { showCategoryPicker = false }
        SubcategorySelectionScreen(
            categories = categories,
            selectedRootId = activeRootId,
            selectedCategoryId = categoryId,
            onBack = { showCategoryPicker = false },
            onRootSelected = { rootId ->
                selectedParentId = rootId
                categoryId = categories.filter { it.parentId == rootId }.minByOrNull { it.sortOrder }?.id
            },
            onCategorySelected = { categoryId = it },
            onConfirm = { if (categoryId != null) showCategoryPicker = false }
        )
        return
    }

    if (managePage != null) {
        BackHandler { managePage = null }
        when (managePage) {
            "category" -> CategoryManagementScreen(
                ledger = ledger,
                onBack = { managePage = null },
                onAdd = onAddCategory,
                onDelete = { id -> deleteCategory = ledger.categories.firstOrNull { it.id == id } }
            )
            "account" -> AccountManagementScreen(
                ledger = ledger,
                onBack = { managePage = null },
                onAdd = onAddAccount,
                onDelete = { id -> deleteAccount = ledger.accounts.firstOrNull { it.id == id } }
            )
            else -> BudgetManagementScreen(ledger, { managePage = null }, onBudget)
        }
        deleteAccount?.let { account ->
            ConfirmDialog("删除账户", "是否要删除“${account.name}”？历史账目会保留。", onDismiss = { deleteAccount = null }) {
                onDeleteAccount(account.id)
                deleteAccount = null
            }
        }
        deleteCategory?.let { category ->
            ConfirmDialog("删除分类", "是否要删除“${category.name}”？历史账目会保留。", onDismiss = { deleteCategory = null }) {
                onDeleteCategory(category.id)
                deleteCategory = null
            }
        }
        return
    }

    Column(Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxWidth().weight(1f),
            contentPadding = PaddingValues(start = 20.dp, top = 4.dp, end = 20.dp, bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
        item {
            Row(Modifier.fillMaxWidth().height(50.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(enabled = !state.savingEntry, onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回", tint = palette.ink) }
                Box(Modifier.weight(1f).height(50.dp), contentAlignment = Alignment.Center) {
                    Text("记一笔", color = palette.ink, fontSize = 24.sp, fontWeight = FontWeight.Black, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                }
                IconButton(onClick = { showManage = !showManage; if (!showManage) query = "" }) { Icon(Icons.Default.Search, contentDescription = "搜索", tint = palette.ink) }
            }
        }
        if (showManage) item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it.take(30) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                placeholder = { Text("搜索账目") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }
        if (query.isNotBlank()) {
            items(filtered, key = { "search-${it.id}" }) { TransactionRow(it, categoryMap, onDeleteTransaction) }
            if (filtered.isEmpty()) item { EmptyPanel("没有找到匹配账目") }
        }
        item {
            ReferenceSegment(
                items = listOf("expense" to "↓  支出", "income" to "↑  收入"),
                selected = type,
                onSelected = {
                    type = it
                    categoryId = null
                    selectedParentId = null
                }
            )
        }
        item {
            PlushCard(padding = 12.dp) {
                BasicTextField(
                    value = amount,
                    onValueChange = { if (it.length <= 15) amount = it },
                    enabled = !state.savingEntry,
                    modifier = Modifier.fillMaxWidth().heightIn(min=58.dp),
                    singleLine = true,
                    textStyle = androidx.compose.ui.text.TextStyle(fontSize = if (amount.length > 9) 24.sp else 34.sp, fontWeight = FontWeight.Bold, color = palette.ink),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    decorationBox = { inner ->
                        Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                            Text("¥ ", fontSize = 24.sp, fontWeight = FontWeight.Black, color = palette.ink)
                            Box(Modifier.weight(1f)) {
                                if (amount.isBlank()) Text("0.00", fontSize = 34.sp, fontWeight = FontWeight.Black, color = palette.muted.copy(alpha = 0.65f))
                                inner()
                            }
                        }
                    }
                )
            }
        }
        if (type == "expense" && shortcuts.isNotEmpty()) item {
            androidx.compose.foundation.lazy.LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically) {
                item { Text("最近", fontSize = 13.sp, color = palette.muted) }
                items(shortcuts, key = { it.id }) { entry ->
                    val selected = categoryId == entry.id
                    val chip by androidx.compose.animation.animateColorAsState(
                        if (selected) palette.surfaceAlt else palette.surface, tween(140), label = "shortcut"
                    )
                    Surface(
                        onClick = {
                            categoryId = entry.id
                            selectedParentId = entry.parentId
                            focus.clearFocus()
                        },
                        shape = CircleShape, color = chip,
                        border = androidx.compose.foundation.BorderStroke(1.dp, if (selected) palette.rose else palette.border)
                    ) {
                        Row(Modifier.heightIn(min = 44.dp).padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                            if (selected) Icon(Icons.Default.Check, null, tint = palette.ink, modifier = Modifier.size(16.dp))
                            Text(entry.name, color = palette.ink, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }
        }
        if (type != "transfer") {
            item {
                PlushCard(Modifier.fillMaxWidth(), padding = 12.dp) {
                    if (type == "expense") {
                        val selectedCategory = categories.firstOrNull { it.id == categoryId }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    val rootId = selectedParentId ?: categoryRoots.firstOrNull()?.id
                                    selectedParentId = rootId
                                    showCategoryPicker = true
                                }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CategoryArt(selectedCategory?.name ?: selectedParent?.name ?: "餐饮", 48.dp)
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text("分类", color = palette.muted, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                Text(
                                    selectedCategory?.let { child ->
                                        val root = categoryRoots.firstOrNull { it.id == child.parentId }
                                        listOfNotNull(root?.name, child.name).joinToString(" · ")
                                    } ?: "选择分类",
                                    color = palette.ink,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Icon(Icons.Default.ChevronRight, contentDescription = "选择分类", tint = palette.muted)
                        }
                    } else {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            categoryRoots.forEach { category ->
                                CategoryChoice(category, categoryId == category.id) { categoryId = category.id }
                            }
                        }
                    }
                }
            }
        }
        item {
            PlushCard(padding = 16.dp) {
                RecordInfoRow(Icons.Default.CalendarMonth, "日期", date.format(DateTimeFormatter.ofPattern("yyyy年M月d日"))) { showDate = !showDate }
                if (showDate) {
                    Spacer(Modifier.height(8.dp))
                    PlushCalendar(date, YearMonth.from(date), onSelect = { date = it; showDate = false })
                }
                Box(Modifier.fillMaxWidth().height(1.dp).background(palette.border))
                val defaultAccount = ledger.accounts.firstOrNull { it.id == accountId }
                    ?: ledger.accounts.firstOrNull { it.id == state.defaultAccountId }
                    ?: ledger.accounts.firstOrNull { it.name == "现金" }
                RecordInfoRow(Icons.Default.AccountBalanceWallet, "账户", defaultAccount?.name ?: "默认账户（现金）") { showAccounts = !showAccounts }
                if (showAccounts) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        ledger.accounts.forEach {
                            SoftChip(it.name, accountId == it.id, palette.blue) {
                                accountId = it.id
                                onDefaultAccount(it.id)
                            }
                        }
                    }
                }
                if (type == "transfer") {
                    Spacer(Modifier.height(10.dp))
                    Text("转入账户", color = palette.muted, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(8.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        ledger.accounts.forEach { SoftChip(it.name, toAccountId == it.id, palette.moss) { toAccountId = it.id } }
                    }
                }
                Box(Modifier.fillMaxWidth().height(1.dp).background(palette.border))
                RecordInfoRow(Icons.Default.EditNote, "备注", note.ifBlank { "可输入备注信息" }) { showNote = !showNote }
                if (showNote) {
                    OutlinedTextField(note, { note = it.take(80) }, placeholder = { Text("备注") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                }
            }
        }
        item {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                MascotArt(92.dp, R.drawable.mascot_action_record)
                Surface(shape = RoundedCornerShape(18.dp), color = palette.surface, border = androidx.compose.foundation.BorderStroke(1.dp, palette.border)) {
                    Text("每一笔记录，\n都是通往美好生活的一步～", modifier = Modifier.padding(14.dp), color = palette.muted, fontSize = 12.sp, lineHeight = 18.sp)
                }
            }
        }
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("budget" to "预算", "category" to "分类", "account" to "账户").forEach { (target, label) ->
                    TextButton(onClick = { managePage = target }, modifier = Modifier.weight(1f)) {
                        Text(label, color = palette.muted)
                    }
                }
            }
        }
        }
        PlushButton(
            if (state.savingEntry) "正在保存…" else "保存记录",
            Icons.Default.Check,
            Modifier.padding(horizontal = 20.dp, vertical = 10.dp).fillMaxWidth(),
            enabled = !state.savingEntry
        ) {
            if (onAdd(type, amount, categoryId, accountId, toAccountId, note, date)) focus.clearFocus()
        }
    }

    deleteAccount?.let { account ->
        ConfirmDialog("删除账户", "是否要删除“${account.name}”？历史账目会保留。", onDismiss = { deleteAccount = null }) {
            onDeleteAccount(account.id)
            deleteAccount = null
        }
    }
    deleteCategory?.let { category ->
        ConfirmDialog("删除分类", "是否要删除“${category.name}”？历史账目会保留。", onDismiss = { deleteCategory = null }) {
            onDeleteCategory(category.id)
            deleteCategory = null
        }
    }
}

@Composable
private fun SubcategorySelectionScreen(
    categories: List<CategoryEntity>,
    selectedRootId: String?,
    selectedCategoryId: String?,
    onBack: () -> Unit,
    onRootSelected: (String) -> Unit,
    onCategorySelected: (String) -> Unit,
    onConfirm: () -> Unit
) {
    val palette = LocalPlushPalette.current
    val roots = categories.filter { it.parentId == null }.sortedBy { it.sortOrder }
    val activeRoot = roots.firstOrNull { it.id == selectedRootId } ?: roots.firstOrNull()
    val children = categories.filter { it.parentId == activeRoot?.id }.sortedBy { it.sortOrder }
    val rows = children.chunked(2)

    Column(Modifier.fillMaxSize().background(Color(0xFFFFFCF8))) {
        Row(
            modifier = Modifier.fillMaxWidth().height(62.dp).padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回", tint = Color(0xFF4D3B32), modifier = Modifier.size(28.dp))
            }
            Text(
                "子分类选择",
                modifier = Modifier.weight(1f),
                color = Color(0xFF4D3B32),
                fontSize = 22.sp,
                fontWeight = FontWeight.Black,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
            Spacer(Modifier.size(48.dp))
        }

        Row(Modifier.fillMaxSize().padding(start = 10.dp, end = 12.dp, bottom = 10.dp)) {
            Surface(
                modifier = Modifier.width(98.dp).fillMaxHeight(),
                shape = RoundedCornerShape(24.dp),
                color = Color(0xFFFFFBF6),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFF5E6D6)),
                shadowElevation = 3.dp
            ) {
                Column(Modifier.fillMaxSize().padding(vertical = 6.dp), verticalArrangement = Arrangement.SpaceEvenly) {
                    roots.forEach { root ->
                        RootCategoryItem(
                            category = root,
                            selected = root.id == activeRoot?.id,
                            onClick = { onRootSelected(root.id) }
                        )
                    }
                }
            }

            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f).fillMaxHeight()) {
                LazyColumn(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentPadding = PaddingValues(top = 6.dp, bottom = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(activeRoot?.name.orEmpty(), color = Color(0xFF4D3B32), fontSize = 20.sp, fontWeight = FontWeight.Black)
                            Text("  ·  子分类", color = Color(0xFFA4958B), fontSize = 18.sp, fontWeight = FontWeight.Medium)
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            subcategoryPageSubtitle(activeRoot?.name),
                            color = Color(0xFFA9988D),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    items(rows, key = { row -> row.first().id }) { row ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                            row.forEach { child ->
                                SubcategoryCard(
                                    category = child,
                                    selected = child.id == selectedCategoryId,
                                    modifier = Modifier.weight(1f),
                                    onClick = { onCategorySelected(child.id) }
                                )
                            }
                            if (row.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                    item { SubcategoryQuote(activeRoot?.name) }
                }

                Surface(
                    modifier = Modifier.fillMaxWidth().height(62.dp),
                    onClick = onConfirm,
                    enabled = selectedCategoryId != null,
                    shape = RoundedCornerShape(30.dp),
                    color = if (selectedCategoryId != null) Color(0xFFFF9D22) else Color(0xFFFFD29B),
                    border = androidx.compose.foundation.BorderStroke(4.dp, Color.White.copy(alpha = 0.78f)),
                    shadowElevation = 7.dp
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("确认选择", color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.Black)
                    }
                }
            }
        }
    }
}

@Composable
private fun RootCategoryItem(category: CategoryEntity, selected: Boolean, onClick: () -> Unit) {
    val contentColor = if (selected) Color(0xFFFF8A18) else Color(0xFF5B4A41)
    Surface(
        modifier = Modifier.fillMaxWidth().height(50.dp),
        onClick = onClick,
        color = if (selected) Color.White else Color.Transparent,
        shape = RoundedCornerShape(18.dp),
        shadowElevation = if (selected) 5.dp else 0.dp
    ) {
        Box {
            if (selected) {
                Box(
                    Modifier.align(Alignment.CenterStart).width(3.dp).height(34.dp)
                        .clip(RoundedCornerShape(topEnd = 3.dp, bottomEnd = 3.dp))
                        .background(Color(0xFFFF9B25))
                )
            }
            Row(
                Modifier.fillMaxSize().padding(horizontal = 7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val art = rootCategoryArtRes(category.name)
                if (art != null) {
                    Image(
                        painter = painterResource(art),
                        contentDescription = category.name,
                        modifier = Modifier.size(31.dp),
                        contentScale = ContentScale.Fit
                    )
                } else {
                    CategoryArt(category.name, 31.dp)
                }
                Spacer(Modifier.width(7.dp))
                Text(
                    category.name,
                    color = contentColor,
                    fontSize = if (category.name.length >= 4) 11.sp else 13.sp,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun SubcategoryCard(
    category: CategoryEntity,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier.height(108.dp),
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = Color(0xFFFFFCF8),
        border = androidx.compose.foundation.BorderStroke(
            if (selected) 2.dp else 1.dp,
            if (selected) Color(0xFFFFA12B) else Color(0xFFF4E2D1)
        ),
        shadowElevation = if (selected) 6.dp else 4.dp
    ) {
        Box(Modifier.fillMaxSize()) {
            Column(
                Modifier.fillMaxSize().padding(start = 6.dp, top = 7.dp, end = 6.dp, bottom = 7.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                val art = subcategoryArtRes(category.name)
                if (art != null) {
                    Image(
                        painter = painterResource(art),
                        contentDescription = category.name,
                        modifier = Modifier.fillMaxWidth(0.88f).height(64.dp),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    CategoryArt(category.name, 68.dp)
                }
                Text(
                    category.name,
                    color = Color(0xFF4D3B32),
                    fontSize = if (category.name.length >= 5) 13.sp else 15.sp,
                    fontWeight = FontWeight.Black,
                    maxLines = 1
                )
                if (category.name == "单车月卡") {
                    Text("哈啰 / 美团月卡", color = Color(0xFFA9988D), fontSize = 8.sp, maxLines = 1)
                }
            }
            if (selected) {
                Surface(
                    modifier = Modifier.align(Alignment.BottomEnd).padding(6.dp).size(25.dp),
                    shape = CircleShape,
                    color = Color(0xFFFF9D22),
                    border = androidx.compose.foundation.BorderStroke(2.dp, Color.White)
                ) {
                    Icon(Icons.Default.Check, contentDescription = "已选择", tint = Color.White, modifier = Modifier.padding(4.dp))
                }
            }
        }
    }
}

@Composable
private fun SubcategoryQuote(rootName: String?) {
    val (title, body) = subcategoryQuote(rootName)
    Surface(
        modifier = Modifier.fillMaxWidth().height(76.dp),
        shape = RoundedCornerShape(18.dp),
        color = Color(0xFFFFF8F0),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFF4E2D1))
    ) {
        Row(Modifier.fillMaxSize().padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Image(
                painter = painterResource(subcategoryQuoteArtRes(rootName)),
                contentDescription = null,
                modifier = Modifier.width(88.dp).fillMaxHeight(),
                contentScale = ContentScale.Crop
            )
            Spacer(Modifier.width(5.dp))
            Column(Modifier.weight(1f)) {
                Text(title, color = Color(0xFF59453B), fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                Spacer(Modifier.height(3.dp))
                Text(body, color = Color(0xFFA9988D), fontSize = 9.sp, maxLines = 2, lineHeight = 13.sp)
            }
        }
    }
}

private fun subcategoryPageSubtitle(name: String?): String = when (name) {
    "餐饮" -> "好好吃饭，认真生活"
    "交通" -> "出行有序，记账清楚"
    "购物" -> "精致生活，从记录开始"
    "日常" -> "小日常，也值得认真记录"
    "娱乐" -> "放松一下，快乐生活"
    "人情社交" -> "礼尚往来，人情记录不乱"
    "宠物" -> "爱宠的每一笔，都值得记录"
    "学习工作" -> "每一份成长，都值得被记录"
    "医疗健康" -> "照顾自己，也要记下来"
    else -> "零碎开销，也能清楚归类"
}

private fun subcategoryQuote(name: String?): Pair<String, String> = when (name) {
    "餐饮" -> "美食能治愈一切～" to "记下一餐的美好时光吧！"
    "交通" -> "绿色出行每一步" to "智慧又环保，记账更轻松～"
    "购物" -> "精致生活的小确幸" to "每一笔记录，都是对自己的宠爱～"
    "日常" -> "财务生活的小确幸" to "每一笔记账，都陪你更安心～"
    "娱乐" -> "快乐也是生活的调味剂！" to "认真记录，享受每一刻～"
    "人情社交" -> "每一次心意的传递" to "都是关系的温暖联系～"
    "宠物" -> "用心记录，点滴关爱" to "陪伴它的每一天～"
    "学习工作" -> "学习让生活更美好～" to "点滴投入，未来可期！"
    "医疗健康" -> "健康是最好的投资" to "好好爱自己，记得关心～"
    else -> "每一笔，都有意义" to "把生活的点滴，都记录在这里吧～"
}

private fun rootCategoryArtRes(name: String?): Int? = when (name) {
    "餐饮" -> R.drawable.root_food
    "交通" -> R.drawable.root_transport
    "购物" -> R.drawable.root_shopping
    "日常" -> R.drawable.category_daily_consume
    "娱乐" -> R.drawable.root_entertainment
    "人情社交" -> R.drawable.category_social
    "宠物" -> R.drawable.root_pet
    "学习工作" -> R.drawable.category_study
    "医疗健康" -> R.drawable.category_medical
    "其他" -> R.drawable.root_other
    else -> null
}

private fun subcategoryArtRes(name: String?): Int? = when (name) {
    "早餐" -> R.drawable.sub_breakfast
    "午餐", "正餐" -> R.drawable.sub_meal
    "晚餐" -> R.drawable.sub_dinner
    "外卖" -> R.drawable.sub_delivery
    "奶茶咖啡", "奶茶", "咖啡" -> R.drawable.sub_coffee
    "零食" -> R.drawable.sub_snacks
    "聚餐" -> R.drawable.sub_gathering
    "通勤" -> R.drawable.sub_commute
    "公交地铁" -> R.drawable.sub_metro
    "打车" -> R.drawable.sub_taxi
    "火车高铁" -> R.drawable.sub_rail
    "飞机" -> R.drawable.sub_airplane
    "轮渡" -> R.drawable.sub_ferry
    "单车月卡" -> R.drawable.sub_bike_pass
    "日用百货" -> R.drawable.sub_basket
    "服饰鞋包" -> R.drawable.sub_clothes
    "数码配件" -> R.drawable.sub_digital
    "美妆个护" -> R.drawable.sub_beauty
    "生活用品" -> R.drawable.sub_household
    "买菜" -> R.drawable.sub_groceries
    "快递物流" -> R.drawable.sub_parcel
    "话费网络" -> R.drawable.sub_phone
    "水电房租" -> R.drawable.sub_utilities
    "游戏" -> R.drawable.sub_game
    "影视会员" -> R.drawable.sub_media
    "旅游出行" -> R.drawable.sub_travel
    "兴趣爱好" -> R.drawable.sub_hobby
    "人情红包", "人情", "生日礼物" -> R.drawable.sub_birthday_gift
    "请客送礼" -> R.drawable.sub_gift
    "恋爱约会" -> R.drawable.sub_date
    "社交活动" -> R.drawable.sub_social_activity
    "宠物食品" -> R.drawable.sub_pet_food
    "宠物用品" -> R.drawable.sub_pet_supplies
    "宠物医疗" -> R.drawable.sub_pet_health
    "书籍资料" -> R.drawable.sub_books
    "课程考试" -> R.drawable.sub_course
    "文具打印" -> R.drawable.sub_stationery
    "软件工具" -> R.drawable.sub_software
    "AI软件订阅" -> R.drawable.sub_ai_subscription
    "药品" -> R.drawable.sub_medicine
    "就诊体检" -> R.drawable.sub_checkup
    "运动健身" -> R.drawable.sub_fitness
    "临时支出" -> R.drawable.sub_temporary
    "杂项备用" -> R.drawable.sub_miscellaneous
    "日常消费" -> R.drawable.sub_groceries
    "学习" -> R.drawable.category_study
    "医疗" -> R.drawable.category_medical
    "未分类" -> R.drawable.sub_unknown
    else -> null
}

private fun subcategoryQuoteArtRes(name: String?): Int = when (name) {
    "餐饮" -> R.drawable.quote_food
    "交通" -> R.drawable.quote_transport
    "购物" -> R.drawable.quote_shopping
    "日常" -> R.drawable.quote_daily
    "娱乐" -> R.drawable.quote_entertainment
    "人情社交" -> R.drawable.quote_social
    "宠物" -> R.drawable.quote_pet
    "学习工作" -> R.drawable.quote_study
    "医疗健康" -> R.drawable.quote_health
    else -> R.drawable.quote_other
}

@Composable
private fun RecordInfoRow(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, value: String, onClick: () -> Unit) {
    val palette = LocalPlushPalette.current
    Row(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).clickable(onClick = onClick).padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(34.dp).clip(RoundedCornerShape(11.dp)).background(palette.surfaceAlt), contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = null, tint = palette.rose, modifier = Modifier.size(19.dp))
        }
        Spacer(Modifier.width(12.dp))
        Text(label, modifier = Modifier.weight(1f), color = palette.ink, fontWeight = FontWeight.Bold)
        Text(value, color = palette.muted, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Icon(Icons.Default.ChevronRight, contentDescription = null, tint = palette.muted, modifier = Modifier.size(20.dp))
    }
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalFoundationApi::class)
@Composable
fun CategoryManagementScreen(
    ledger: LedgerState,
    onBack: () -> Unit,
    onAdd: (String, String) -> Unit,
    onDelete: (String) -> Unit,
    onReorder: (String, Int) -> Unit = { _, _ -> },
    onMoveTo: (String, Int) -> Unit = { _, _ -> }
) {
    val palette = LocalPlushPalette.current
    var kind by rememberSaveable { mutableStateOf("expense") }
    var newName by rememberSaveable { mutableStateOf("") }
    var editMode by rememberSaveable { mutableStateOf(false) }
    val jiggle by rememberInfiniteTransition(label = "categoryJiggle").animateFloat(
        initialValue = -1.4f,
        targetValue = 1.4f,
        animationSpec = infiniteRepeatable(tween(90), RepeatMode.Reverse),
        label = "categoryJiggleOffset"
    )
    val categories = ledger.categories.filter { it.kind == kind }
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(start = 20.dp, top = 20.dp, end = 20.dp, bottom = 112.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item { ManagementHeader("分类管理", onBack) }
        item { ReferenceSegment(listOf("expense" to "支出分类", "income" to "收入分类"), kind, { kind = it; editMode = false }) }
        item {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    if (editMode) "编辑中：拖动分类调整顺序，松手后会吸附到最近位置。"
                    else "长按任意分类 1 秒进入抖动排序，再拖动调整顺序。",
                    color = palette.muted,
                    fontSize = 12.sp,
                    modifier = Modifier.weight(1f)
                )
                if (editMode) TextButton(onClick = { editMode = false }) { Text("完成") }
            }
        }
        item {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                categories.forEachIndexed { index, category ->
                    var dragOffset by remember(category.id) { mutableStateOf(Offset.Zero) }
                    val dragging = dragOffset != Offset.Zero
                    Box(
                        modifier = Modifier
                            .width(164.dp)
                            .offset {
                                IntOffset(
                                    dragOffset.x.roundToInt() + if (editMode && !dragging) jiggle.roundToInt() else 0,
                                    dragOffset.y.roundToInt()
                                )
                            }
                            .zIndex(if (dragging) 1f else 0f)
                            .scale(if (dragging) 1.04f else 1f)
                            .combinedClickable(
                                onClick = {},
                                onLongClick = { editMode = true }
                            )
                            .pointerInput(category.id, editMode) {
                                detectDragGesturesAfterLongPress(
                                    onDragStart = {
                                        editMode = true
                                        dragOffset = Offset.Zero
                                    },
                                    onDragEnd = {
                                        val columns = 2
                                        val columnShift = (dragOffset.x / 174f).roundToInt()
                                        val rowShift = (dragOffset.y / 88f).roundToInt()
                                        val targetIndex = (index + rowShift * columns + columnShift).coerceIn(0, categories.lastIndex)
                                        if (targetIndex != index) onMoveTo(category.id, targetIndex)
                                        dragOffset = Offset.Zero
                                    },
                                    onDragCancel = { dragOffset = Offset.Zero },
                                    onDrag = { _, dragAmount ->
                                        dragOffset += dragAmount
                                    }
                                )
                            }
                    ) {
                        PlushCard(Modifier.fillMaxWidth(), padding = 10.dp) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                CategoryArt(category.name, 46.dp)
                                Spacer(Modifier.width(8.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(category.name, color = palette.ink, fontWeight = FontWeight.Bold, maxLines = 1)
                                    Text(if (category.kind == "income") "收入" else "支出", color = palette.muted, fontSize = 11.sp)
                                }
                                Box(Modifier.size(30.dp).clip(RoundedCornerShape(10.dp)), contentAlignment = Alignment.Center) {
                                    Icon(Icons.Default.Menu, contentDescription = "拖动${category.name}", tint = palette.muted, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
        item {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                MascotArt(82.dp, R.drawable.mascot_action_record)
                Spacer(Modifier.width(10.dp))
                Text("分类清楚一点，生活也会更有条理～", color = palette.muted, fontSize = 12.sp)
            }
        }
        item {
            OutlinedTextField(newName, { newName = it.take(12) }, placeholder = { Text("新分类名称") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            Spacer(Modifier.height(10.dp))
            PlushButton("添加新分类", Icons.Default.Add, Modifier.fillMaxWidth()) {
                onAdd(newName, kind)
                newName = ""
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AccountManagementScreen(
    ledger: LedgerState,
    onBack: () -> Unit,
    onAdd: (String, String) -> Unit,
    onDelete: (String) -> Unit
) {
    val palette = LocalPlushPalette.current
    var newName by rememberSaveable { mutableStateOf("") }
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(start = 20.dp, top = 20.dp, end = 20.dp, bottom = 112.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item { ManagementHeader("账户管理", onBack) }
        item {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ledger.accounts.take(4).forEach { account ->
                    PlushCard(Modifier.width(164.dp), padding = 12.dp) {
                        AccountArt(account.name, 58.dp)
                        Spacer(Modifier.height(8.dp))
                        Text(account.name, color = palette.ink, fontWeight = FontWeight.Bold)
                        Text(Money.formatCny(account.initialBalanceMinor), color = palette.muted, fontSize = 12.sp)
                    }
                }
            }
        }
        item {
            PlushCard(padding = 18.dp) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("总资产", color = palette.muted, fontSize = 12.sp)
                        Text(Money.formatCny(ledger.summary.balanceMinor), color = palette.ink, fontSize = 30.sp, fontWeight = FontWeight.Black)
                    }
                    MascotArt(92.dp, R.drawable.mascot_action_coin)
                }
            }
        }
        item {
            PlushCard(padding = 10.dp) {
                ledger.accounts.forEachIndexed { index, account ->
                    Row(Modifier.fillMaxWidth().padding(vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
                        AccountArt(account.name, 46.dp)
                        Spacer(Modifier.width(10.dp))
                        Text(account.name, modifier = Modifier.weight(1f), color = palette.ink, fontWeight = FontWeight.Bold)
                        IconButton(onClick = { onDelete(account.id) }) { Icon(Icons.Default.Delete, contentDescription = "删除${account.name}", tint = palette.muted) }
                    }
                    if (index != ledger.accounts.lastIndex) Box(Modifier.fillMaxWidth().height(1.dp).background(palette.border))
                }
            }
        }
        item {
            OutlinedTextField(newName, { newName = it.take(12) }, placeholder = { Text("新账户名称") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            Spacer(Modifier.height(10.dp))
            PlushButton("添加新账户", Icons.Default.Add, Modifier.fillMaxWidth()) {
                onAdd(newName, "wallet")
                newName = ""
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BudgetManagementScreen(ledger: LedgerState, onBack: () -> Unit, onBudget: (String, String?) -> Unit) {
    val palette = LocalPlushPalette.current
    var amount by rememberSaveable { mutableStateOf("") }
    var categoryId by rememberSaveable { mutableStateOf<String?>(null) }
    val budgetLimit = ledger.summary.budgetLimitMinor
    val budgetUsed = ledger.summary.budgetUsedMinor
    val remainingBudget = budgetLimit - budgetUsed
    val spentPercent = if (budgetLimit <= 0L) 0 else ((budgetUsed * 100) / budgetLimit).toInt()
    val overPercent = if (budgetLimit > 0L && budgetUsed > budgetLimit) (((budgetUsed - budgetLimit) * 100) / budgetLimit).toInt() else 0
    val progress = if (budgetLimit == 0L) 0f else (budgetUsed.toFloat() / budgetLimit).coerceIn(0f, 1f)
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(start = 20.dp, top = 20.dp, end = 20.dp, bottom = 112.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item { ManagementHeader("预算管理", onBack) }
        item {
            WarmPanel(padding = 16.dp) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        MonthPill(YearMonth.now().format(DateTimeFormatter.ofPattern("yyyy年M月"))) {}
                        Spacer(Modifier.height(12.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            BudgetNumber("本月预算", budgetLimit, palette.rose, Modifier.weight(1f))
                            BudgetNumber("已花费", budgetUsed, palette.moss, Modifier.weight(1f))
                            BudgetNumber("剩余预算", remainingBudget, if (remainingBudget < 0) palette.coral else palette.rose, Modifier.weight(1f))
                        }
                    }
                    MascotArt(70.dp, R.drawable.mascot_action_coin)
                }
                Spacer(Modifier.height(10.dp))
                LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth().height(12.dp).clip(RoundedCornerShape(8.dp)), color = palette.rose, trackColor = palette.surfaceAlt)
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text("本月已花费 $spentPercent%", color = palette.rose, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.weight(1f))
                    Text(
                        if (overPercent > 0) "超出预算 $overPercent%" else "未超预算",
                        color = if (overPercent > 0) palette.coral else palette.muted,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
        item {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("各分类预算", color = palette.ink, fontWeight = FontWeight.Black, fontSize = 18.sp)
                Spacer(Modifier.weight(1f))
                Text("管理分类", color = palette.muted, fontSize = 12.sp)
            }
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ledger.categorySpend.take(5).forEach { spend ->
                    WarmPanel(padding = 12.dp) {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            CategoryArt(spend.category.name, 42.dp)
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Row(Modifier.fillMaxWidth()) {
                                    Text(spend.category.name, color = palette.ink, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                    Text(Money.formatCny(spend.amountMinor), color = palette.rose, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                                Spacer(Modifier.height(7.dp))
                                LinearProgressIndicator(
                                    progress = { (spend.amountMinor.toFloat() / ledger.summary.budgetLimitMinor.coerceAtLeast(1)).coerceIn(0f, 1f) },
                                    modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(8.dp)),
                                    color = spend.category.categoryColor(),
                                    trackColor = Color.White.copy(alpha = 0.7f)
                                )
                            }
                        }
                    }
                }
            }
        }
        item {
            OutlinedTextField(amount, { amount = it.filter { ch -> ch.isDigit() || ch == '.' }.take(12) }, label = { Text("预算金额") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            Spacer(Modifier.height(10.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SoftChip("总预算", categoryId == null, palette.rose) { categoryId = null }
                ledger.categories.filter { it.kind == "expense" && it.parentId == null }.forEach { category ->
                    SoftChip(category.name, categoryId == category.id, category.categoryColor()) { categoryId = category.id }
                }
            }
            Spacer(Modifier.height(12.dp))
            PlushButton("保存预算", Icons.Default.CalendarMonth, Modifier.fillMaxWidth()) { onBudget(amount, categoryId) }
        }
    }
}

@Composable
private fun ManagementHeader(title: String, onBack: () -> Unit) {
    val palette = LocalPlushPalette.current
    Row(Modifier.fillMaxWidth().height(58.dp), verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回", tint = palette.ink) }
        Text(title, modifier = Modifier.weight(1f), color = palette.ink, fontSize = 24.sp, fontWeight = FontWeight.Black, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        Spacer(Modifier.size(48.dp))
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ManageFlow(items: List<Pair<String, String>>, color: Color, onDelete: (String) -> Unit) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items.forEach { (id, name) ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.clip(RoundedCornerShape(8.dp)).background(color.copy(alpha = 0.12f)).padding(start = 10.dp)
            ) {
                Text(name, fontWeight = FontWeight.SemiBold)
                IconButton(onClick = { onDelete(id) }, modifier = Modifier.size(36.dp)) {
                    Icon(Icons.Default.Delete, contentDescription = "删除$name", modifier = Modifier.size(17.dp))
                }
            }
        }
    }
}

@Composable
private fun FoldHeader(text: String, icon: androidx.compose.ui.graphics.vector.ImageVector, expanded: Boolean, onClick: () -> Unit) {
    val palette = LocalPlushPalette.current
    Row(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).clickable(onClick = onClick).padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = palette.rose)
        Spacer(Modifier.width(8.dp))
        Text(text, modifier = Modifier.weight(1f), color = palette.ink, fontWeight = FontWeight.SemiBold)
        Icon(if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore, contentDescription = null)
    }
}

@Composable
private fun FoldSection(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    expanded: Boolean,
    onToggle: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    PlushCard {
        FoldHeader(title, icon, expanded, onToggle)
        if (expanded) {
            Spacer(Modifier.height(8.dp))
            Column(content = content)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StatsScreen(ledger: LedgerState, selectedDate: LocalDate, onMonth: (Long) -> Unit, onDate: (LocalDate) -> Unit) {
    var showCalendar by rememberSaveable { mutableStateOf(false) }
    var detailSpend by remember { mutableStateOf<CategorySpend?>(null) }
    var selectedSpendId by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedTrendIndex by rememberSaveable { mutableStateOf<Int?>(null) }
    var reportMode by rememberSaveable { mutableStateOf("month") }
    val palette = LocalPlushPalette.current
    val month = YearMonth.from(selectedDate)
    val period = statsPeriod(reportMode, selectedDate)
    val periodRecords = ledger.transactions.inDateRange(period.start, period.endExclusive)
    val previousRecords = ledger.transactions.inDateRange(period.previousStart, period.start)
    val periodExpense = periodRecords.filter { it.type == "expense" }.sumOf { it.amountMinor }
    val periodIncome = periodRecords.filter { it.type == "income" }.sumOf { it.amountMinor }
    val periodBalance = periodIncome - periodExpense
    val chartData = periodCategorySpend(periodRecords, ledger.categories)
    val trendSpend = periodTrend(reportMode, period, periodRecords, ledger.categories)
    val insight = statsInsight(period, periodExpense, periodIncome, previousRecords.filter { it.type == "expense" }.sumOf { it.amountMinor }, chartData)

    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            BrandHeader(
                "统计",
                "用数据了解自己，让每一笔都有意义～",
                period.title,
                onTrailingClick = { showCalendar = !showCalendar }
            )
        }
        if (showCalendar) item {
            CalendarSelector(selectedDate, month, onMonth) { onDate(it); showCalendar = false }
        }
        item {
            ReferenceSegment(
                items = listOf("month" to "月报", "quarter" to "季度报", "year" to "年度报"),
                selected = reportMode,
                onSelected = {
                    reportMode = it
                    detailSpend = null
                    selectedSpendId = null
                    selectedTrendIndex = null
                }
            )
        }
        item {
            StatsOverviewCard(period.metricPrefix, periodExpense, periodIncome, periodBalance)
        }
        item {
            StatsDonutPanel(
                chartData,
                periodExpense,
                Modifier.fillMaxWidth(),
                selectedId = selectedSpendId
            ) {
                selectedSpendId = it.category.id
                detailSpend = it
            }
        }
        item {
            StatsTrendPanel(period.trendTitle, trendSpend, selectedTrendIndex, Modifier.fillMaxWidth()) { selectedTrendIndex = it }
        }
        item {
            if (chartData.isEmpty()) WarmPanel(Modifier.fillMaxWidth(), padding = 14.dp) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    MascotArt(72.dp, R.drawable.mascot_action_stats)
                    Spacer(Modifier.width(10.dp))
                    Text("${period.title}还没有支出，记一笔后就能看到分类排行～", color = palette.muted, fontSize = 12.sp)
                }
            } else WarmPanel(padding = 14.dp) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text("分类", color = palette.muted, fontSize = 14.sp, modifier = Modifier.weight(1.45f))
                    Text("金额", color = palette.muted, fontSize = 14.sp, modifier = Modifier.weight(0.9f), textAlign = androidx.compose.ui.text.style.TextAlign.End)
                    Text("占比", color = palette.muted, fontSize = 14.sp, modifier = Modifier.weight(1.1f), textAlign = androidx.compose.ui.text.style.TextAlign.End)
                    Spacer(Modifier.width(22.dp))
                }
                Spacer(Modifier.height(8.dp))
                val max = chartData.maxOf { it.amountMinor }.coerceAtLeast(1)
                chartData.take(8).forEachIndexed { index, spend ->
                    StatsCategoryRow(
                        spend = spend,
                        rank = index + 1,
                        max = max,
                        total = periodExpense,
                        color = statsColor(index),
                        onClick = { detailSpend = spend }
                    )
                    if (index != chartData.take(8).lastIndex) {
                        Spacer(Modifier.height(5.dp))
                        Box(Modifier.fillMaxWidth().height(1.dp).background(palette.border))
                        Spacer(Modifier.height(5.dp))
                    }
                }
            }
        }
        item {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                MascotArt(78.dp, R.drawable.mascot_action_stats)
                Spacer(Modifier.width(8.dp))
                Surface(shape = RoundedCornerShape(20.dp), color = palette.surfaceAlt, border = androidx.compose.foundation.BorderStroke(1.dp, palette.border)) {
                    Text(
                        insight,
                        color = palette.ink,
                        fontSize = 14.sp,
                        lineHeight = 22.sp,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 13.dp)
                    )
                }
            }
        }
    }
    detailSpend?.let { spend ->
        val categories = ledger.categories.associateBy { it.id }
        val records = periodRecords
            .filter { it.type == "expense" && it.categoryId in spend.memberCategoryIds }
            .sortedByDescending { it.occurredAt }
        AlertDialog(
            onDismissRequest = { detailSpend = null },
            title = { Text("${spend.category.name}明细", fontWeight = FontWeight.Bold, color = palette.ink) },
            text = {
                Column(Modifier.heightIn(max = 360.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("${period.metricPrefix}共 ${records.size} 笔，合计 ${Money.formatCny(spend.amountMinor)}", color = palette.muted, fontSize = 12.sp)
                    records.take(10).forEach { record ->
                        StatsTransactionRow(record, categories)
                    }
                    if (records.size > 10) {
                        Text("已展示最近 10 笔，完整明细可在账单页筛选查看。", color = palette.muted, fontSize = 12.sp)
                    }
                }
            },
            confirmButton = { TextButton(onClick = { detailSpend = null }) { Text("知道了") } }
        )
    }
}

@Composable
private fun PlushCalendar(selectedDate: LocalDate, month: YearMonth, onSelect: (LocalDate) -> Unit) {
    val palette = LocalPlushPalette.current
    val leading = month.atDay(1).dayOfWeek.value % 7
    val cells = List(leading) { null } + (1..month.lengthOfMonth()).map(month::atDay)
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(Modifier.fillMaxWidth()) {
            listOf("日", "一", "二", "三", "四", "五", "六").forEach { Text(it, modifier = Modifier.weight(1f), color = palette.muted, fontSize = 12.sp) }
        }
        cells.chunked(7).forEach { week ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                week.forEach { day ->
                    val selected = day == selectedDate
                    Box(
                        Modifier.weight(1f).aspectRatio(1f).clip(RoundedCornerShape(8.dp))
                            .background(if (selected) palette.rose else palette.surfaceAlt)
                            .clickable(enabled = day != null) { day?.let(onSelect) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(day?.dayOfMonth?.toString().orEmpty(), color = if (selected) Color.White else palette.ink, fontSize = 12.sp)
                    }
                }
                repeat(7 - week.size) { Spacer(Modifier.weight(1f).aspectRatio(1f)) }
            }
        }
    }
}

@Composable
private fun CalendarSelector(
    selectedDate: LocalDate,
    month: YearMonth,
    onMonth: (Long) -> Unit,
    onSelect: (LocalDate) -> Unit
) {
    val palette = LocalPlushPalette.current
    PlushCard {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { onMonth(-1) }) { Icon(Icons.Default.ChevronLeft, contentDescription = "上个月") }
            Text(
                month.format(DateTimeFormatter.ofPattern("yyyy年M月")),
                modifier = Modifier.weight(1f),
                color = palette.ink,
                fontWeight = FontWeight.Bold,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
            IconButton(onClick = { onMonth(1) }) { Icon(Icons.Default.ChevronRight, contentDescription = "下个月") }
        }
        Spacer(Modifier.height(8.dp))
        PlushCalendar(selectedDate, month, onSelect)
    }
}

@Composable
private fun StatsOverviewCard(metricPrefix: String, expense: Long, income: Long, balance: Long) {
    val palette = LocalPlushPalette.current
    WarmPanel(padding = 18.dp) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            MoneyLabel(metricPrefix + "结余",Money.formatCny(balance),palette.ink,Modifier.weight(1f))
            MascotArt(68.dp, R.drawable.mascot_action_stats)
        }
        Spacer(Modifier.height(12.dp))
        MoneyPair(metricPrefix+"支出", expense, metricPrefix+"收入", income)
    }
}

@Composable
private fun StatsDonutPanel(spend: List<CategorySpend>, totalExpense: Long, modifier: Modifier = Modifier, selectedId: String? = null, onSelect: (CategorySpend) -> Unit = {}) {
    val palette = LocalPlushPalette.current
    val selected = spend.firstOrNull { it.category.id == selectedId } ?: spend.firstOrNull()
    WarmPanel(modifier, padding = 14.dp) {
        ProfileSectionLine("支出构成")
        Row(
            Modifier.fillMaxWidth().heightIn(min = 210.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(Modifier.weight(1f), contentAlignment = Alignment.TopCenter) {
                DonutChart(spend, compact = false, selectedId = selected?.category?.id, modifier = Modifier.fillMaxWidth(), onSelect = onSelect)
            }
            Column(Modifier.weight(1f).padding(top = 2.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                spend.take(6).forEachIndexed { index, item ->
                    val percent = item.amountMinor * 1000 / totalExpense.coerceAtLeast(1)
                    val isSelected = item.category.id == selected?.category?.id
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (isSelected) statsColor(index).copy(alpha = 0.10f) else Color.Transparent)
                            .clickable { onSelect(item) }
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(Modifier.size(if (isSelected) 11.dp else 8.dp).clip(androidx.compose.foundation.shape.CircleShape).background(statsColor(index)))
                        Spacer(Modifier.width(7.dp))
                        Text(item.category.name, color = palette.ink, fontSize = 12.sp, fontWeight = if (isSelected) FontWeight.Black else FontWeight.SemiBold, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text("${percent / 10}.${percent % 10}%", color = if (isSelected) palette.rose else palette.muted, fontWeight = if (isSelected) FontWeight.Black else FontWeight.Normal, fontSize = 12.sp)
                    }
                }
            }
        }
        if (spend.isEmpty()) {
            Text("记一笔支出后会自动生成构成图。", color = palette.muted, fontSize = 12.sp)
        }
    }
}

@Composable
@OptIn(ExperimentalLayoutApi::class)
private fun StatsTrendPanel(title: String, spend: List<WeekSpend>, selectedIndex: Int?, modifier: Modifier = Modifier, onSelect: (Int) -> Unit = {}) {
    WarmPanel(modifier, padding = 12.dp) {
        ProfileSectionLine(title)
        MonthWeekTrendChart(spend, selectedIndex, onSelect)
        val selected = selectedIndex?.let { spend.getOrNull(it) }
        selected?.takeIf { it.amountMinor > 0L }?.let { week ->
            Spacer(Modifier.height(8.dp))
            Text("${week.label} 合计 ${Money.formatCny(week.amountMinor)}", color = LocalPlushPalette.current.ink, fontWeight = FontWeight.Black, fontSize = 13.sp)
            Spacer(Modifier.height(6.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                week.segments.take(5).forEach { segment ->
                    val percent = segment.amountMinor * 100 / week.amountMinor.coerceAtLeast(1)
                    Surface(shape = RoundedCornerShape(999.dp), color = segment.color.copy(alpha = 0.13f), border = androidx.compose.foundation.BorderStroke(1.dp, segment.color.copy(alpha = 0.34f))) {
                        Text("${segment.label} $percent% · ${Money.formatCny(segment.amountMinor)}", modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp), color = LocalPlushPalette.current.ink, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileSectionLine(title: String) {
    val palette = LocalPlushPalette.current
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.width(4.dp).height(21.dp).clip(RoundedCornerShape(4.dp)).background(palette.rose))
        Spacer(Modifier.width(8.dp))
        Text(title, color = palette.ink, fontWeight = FontWeight.Black, fontSize = 16.sp)
    }
}

@Composable
private fun DonutChart(
    spend: List<CategorySpend>,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    selectedId: String? = null,
    onSelect: (CategorySpend) -> Unit = {}
) {
    val palette = LocalPlushPalette.current
    val rawTotal = spend.sumOf { it.amountMinor }
    val total = rawTotal.coerceAtLeast(1)
    val top = spend.firstOrNull { it.category.id == selectedId } ?: spend.firstOrNull()
    val topPercent = (top?.amountMinor ?: 0L) * 1000 / total
    Box(
        modifier
            .fillMaxWidth()
            .then(if (compact) Modifier.height(150.dp) else Modifier.aspectRatio(1f)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            Modifier
                .size(if (compact) 116.dp else 176.dp)
                .pointerInput(spend, total) {
                    detectTapGestures { tap ->
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val dx = tap.x - center.x
                        val dy = tap.y - center.y
                        var angle = (atan2(dy, dx) * 180f / PI.toFloat()) + 90f
                        if (angle < 0f) angle += 360f
                        var start = 0f
                        spend.take(6).firstOrNull { item ->
                            val sweep = item.amountMinor.toFloat() / total * 360f
                            val hit = angle >= start && angle <= start + sweep
                            start += sweep
                            hit
                        }?.let(onSelect)
                    }
                }
        ) {
            val stroke = (if (compact) 18.dp else 26.dp).toPx()
            drawArc(
                palette.surfaceAlt,
                -90f,
                360f,
                false,
                Offset(stroke / 2, stroke / 2),
                Size(size.width - stroke, size.height - stroke),
                style = Stroke(stroke, cap = StrokeCap.Round)
            )
            var start = -90f
            spend.take(6).forEachIndexed { index, item ->
                val sweep = item.amountMinor.toFloat() / total * 360f
                val selected = item.category.id == selectedId
                val middle = start + sweep / 2f
                val radians = middle * PI.toFloat() / 180f
                val shift = if (selected) 9.dp.toPx() else 0f
                val offset = Offset(stroke / 2 + cos(radians) * shift, stroke / 2 + sin(radians) * shift)
                if (selected) {
                    drawArc(Color.White, start, sweep, false, offset, Size(size.width - stroke, size.height - stroke), style = Stroke(stroke + 8.dp.toPx(), cap = StrokeCap.Round))
                }
                drawArc(statsColor(index), start, sweep, false, offset, Size(size.width - stroke, size.height - stroke), style = Stroke(stroke + if (selected) 2.dp.toPx() else 0f, cap = StrokeCap.Round))
                start += sweep
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(top?.category?.name ?: "支出构成", color = palette.ink, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1)
            Text(Money.formatCny(top?.amountMinor ?: rawTotal), color = palette.ink, fontWeight = FontWeight.Black, fontSize = if (compact) 13.sp else 20.sp, maxLines = 1)
            Text("${topPercent / 10}.${topPercent % 10}%", color = palette.muted, fontSize = 11.sp)
        }
    }
}

@Composable
private fun BarChart(spend: List<CategorySpend>, compact: Boolean = false) {
    val palette = LocalPlushPalette.current
    val max = spend.maxOfOrNull { it.amountMinor }?.coerceAtLeast(1) ?: 1
    val bars = spend.take(6)
    Canvas(Modifier.fillMaxWidth().height(if (compact) 150.dp else 200.dp)) {
        val gap = (if (compact) 6.dp else 12.dp).toPx()
        val count = if (bars.isEmpty()) 5 else bars.size
        val width = (size.width - gap * (count + 1)) / count.coerceAtLeast(1)
        repeat(count) { index ->
            val item = bars.getOrNull(index)
            val height = if (item == null) size.height * (0.22f + index * 0.08f) else item.amountMinor.toFloat() / max * size.height * 0.8f
            drawRoundRect(item?.category?.categoryColor() ?: palette.surfaceAlt, Offset(gap + index * (width + gap), size.height - height), Size(width, height), cornerRadius = androidx.compose.ui.geometry.CornerRadius(8.dp.toPx()))
        }
    }
}

@Composable
private fun MonthWeekTrendChart(spend: List<WeekSpend>, selectedIndex: Int?, onSelect: (Int) -> Unit) {
    val palette = LocalPlushPalette.current
    val max = spend.maxOfOrNull { it.amountMinor }?.coerceAtLeast(1) ?: 1
    Box(Modifier.fillMaxWidth().height(260.dp).padding(top = 8.dp)) {
        Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
            repeat(4) {
                Box(Modifier.fillMaxWidth().height(1.dp).background(palette.border.copy(alpha = 0.72f)))
            }
        }
        Row(
            Modifier.fillMaxSize().padding(top = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            spend.forEachIndexed { index, week ->
                val height = if (max <= 0) 22.dp else (34 + (week.amountMinor.toFloat() / max * 104)).dp
                Column(Modifier.weight(1f).fillMaxHeight(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Bottom) {
                    val selected = selectedIndex == index
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = if (selected) palette.rose.copy(alpha = 0.14f) else Color.Transparent
                    ) {
                        Text(
                            Money.formatCny(week.amountMinor).replace("¥", ""),
                            modifier = Modifier.padding(horizontal = if (selected) 5.dp else 0.dp, vertical = 2.dp),
                            color = if (selected) palette.rose else palette.ink,
                            fontWeight = if (selected) FontWeight.Black else FontWeight.Normal,
                            fontSize = if (spend.size >= 10) 8.sp else 10.sp,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                    Spacer(Modifier.height(5.dp))
                    Box(
                        modifier = Modifier
                            .width(if (selected) 31.dp else 25.dp)
                            .height(if (selected) height + 10.dp else height)
                            .clip(RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp, bottomStart = 4.dp, bottomEnd = 4.dp))
                            .clickable { onSelect(index) }
                            .then(
                                if (week.segments.isEmpty()) {
                                    Modifier.background(Brush.verticalGradient(listOf(statsColor(index).copy(alpha = 0.58f), statsColor(index))))
                                } else {
                                    Modifier.background(palette.surfaceAlt)
                                }
                            )
                    ) {
                        if (week.segments.isNotEmpty()) {
                            Column(Modifier.fillMaxSize()) {
                                week.segments.forEach { segment ->
                                    Box(
                                        Modifier
                                            .fillMaxWidth()
                                            .weight(segment.amountMinor.toFloat().coerceAtLeast(1f))
                                            .background(segment.color.copy(alpha = if (selected) 0.96f else 0.82f))
                                    )
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        week.label,
                        modifier = Modifier.fillMaxWidth(),
                        color = palette.muted,
                        fontSize = 7.sp,
                        maxLines = 1,
                        softWrap = false,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
private fun StatsCategoryRow(spend: CategorySpend, rank: Int, max: Long, total: Long, color: Color, onClick: () -> Unit) {
    val palette = LocalPlushPalette.current
    val percent = spend.amountMinor * 1000 / total.coerceAtLeast(1)
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).clickable(onClick = onClick).padding(vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(shape = RoundedCornerShape(10.dp), color = color.copy(alpha = 0.85f)) {
            Text(rank.toString(), modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp), color = Color.White, fontWeight = FontWeight.Black, fontSize = 12.sp)
        }
        Spacer(Modifier.width(8.dp))
        CategoryArt(spend.category.name, 44.dp)
        Spacer(Modifier.width(10.dp))
        Text(spend.category.name, color = palette.ink, fontWeight = FontWeight.Bold, fontSize = 16.sp, modifier = Modifier.weight(0.8f), maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(Money.formatCny(spend.amountMinor), color = palette.ink, fontSize = 14.sp, fontWeight = FontWeight.Black, modifier = Modifier.weight(0.8f), textAlign = androidx.compose.ui.text.style.TextAlign.End, maxLines = 1)
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f), horizontalAlignment = Alignment.End) {
            Box(Modifier.fillMaxWidth().height(9.dp).clip(RoundedCornerShape(9.dp)).background(palette.surfaceAlt)) {
                Box(
                    Modifier
                        .fillMaxWidth((spend.amountMinor.toFloat() / max).coerceIn(0.02f, 1f))
                        .fillMaxHeight()
                        .background(color)
                )
            }
            Spacer(Modifier.height(4.dp))
            Text("${percent / 10}.${percent % 10}%", color = palette.muted, fontSize = 12.sp)
        }
        Spacer(Modifier.width(6.dp))
        Icon(Icons.Default.ChevronRight, contentDescription = "查看详情", tint = palette.muted, modifier = Modifier.size(20.dp))
    }
}

@Composable
private fun StatsTransactionRow(record: TransactionEntity, categories: Map<String, CategoryEntity>) {
    val palette = LocalPlushPalette.current
    val category = record.categoryId?.let(categories::get)
    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        CategoryArt(category?.name, 36.dp)
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(category?.name ?: "未分类", color = palette.ink, fontWeight = FontWeight.Bold, maxLines = 1)
            Text(
                "${record.localDate().format(DateTimeFormatter.ofPattern("M月d日"))}  ${record.note.ifBlank { "无备注" }}",
                color = palette.muted,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Text("-${Money.formatCny(record.amountMinor)}", color = palette.rose, fontWeight = FontWeight.Black, maxLines = 1)
    }
}

private data class TrendSegment(val label: String, val amountMinor: Long, val color: Color)

private data class WeekSpend(val label: String, val amountMinor: Long, val segments: List<TrendSegment> = emptyList())

private data class StatsPeriod(
    val start: LocalDate,
    val endExclusive: LocalDate,
    val previousStart: LocalDate,
    val title: String,
    val metricPrefix: String,
    val trendTitle: String,
    val previousLabel: String
)

private fun statsPeriod(mode: String, selectedDate: LocalDate): StatsPeriod {
    val month = YearMonth.from(selectedDate)
    return when (mode) {
        "quarter" -> {
            val firstMonth = ((selectedDate.monthValue - 1) / 3) * 3 + 1
            val start = LocalDate.of(selectedDate.year, firstMonth, 1)
            val end = start.plusMonths(3)
            val quarter = (firstMonth - 1) / 3 + 1
            StatsPeriod(
                start = start,
                endExclusive = end,
                previousStart = start.minusMonths(3),
                title = "${selectedDate.year}年Q$quarter",
                metricPrefix = "本季",
                trendTitle = "季度月支出趋势",
                previousLabel = "上季"
            )
        }
        "year" -> {
            val start = LocalDate.of(selectedDate.year, 1, 1)
            StatsPeriod(
                start = start,
                endExclusive = start.plusYears(1),
                previousStart = start.minusYears(1),
                title = "${selectedDate.year}年",
                metricPrefix = "本年",
                trendTitle = "年度月支出趋势",
                previousLabel = "去年"
            )
        }
        else -> StatsPeriod(
            start = month.atDay(1),
            endExclusive = month.plusMonths(1).atDay(1),
            previousStart = month.minusMonths(1).atDay(1),
            title = month.format(DateTimeFormatter.ofPattern("yyyy年M月")),
            metricPrefix = "本月",
            trendTitle = "周支出趋势",
            previousLabel = "上月"
        )
    }
}

private fun List<TransactionEntity>.inDateRange(start: LocalDate, endExclusive: LocalDate): List<TransactionEntity> =
    filter {
        val date = it.localDate()
        !date.isBefore(start) && date.isBefore(endExclusive)
    }

private fun periodCategorySpend(records: List<TransactionEntity>, categories: List<CategoryEntity>): List<CategorySpend> {
    val categoriesById = categories.associateBy { it.id }
    return records
        .filter { it.type == "expense" && it.categoryId != null }
        .groupBy { transaction ->
            transaction.categoryId
                ?.let(categoriesById::get)
                ?.let { CategoryCatalog.rootOf(it, categoriesById).id }
        }
        .mapNotNull { (rootCategoryId, rows) ->
            val category = rootCategoryId?.let(categoriesById::get) ?: return@mapNotNull null
            CategorySpend(
                category = category,
                amountMinor = rows.sumOf { it.amountMinor },
                memberCategoryIds = rows.mapNotNull { it.categoryId }.toSet()
            )
        }
        .sortedByDescending { it.amountMinor }
}

private fun periodTrend(mode: String, period: StatsPeriod, records: List<TransactionEntity>, categories: List<CategoryEntity>): List<WeekSpend> =
    if (mode == "month") {
        YearMonth.from(period.start).weeklyExpense(records, categories)
    } else {
        val months = mutableListOf<WeekSpend>()
        var cursor = YearMonth.from(period.start)
        val stop = YearMonth.from(period.endExclusive.minusDays(1))
        while (!cursor.isAfter(stop)) {
            val monthRows = records
                .filter { it.type == "expense" && YearMonth.from(it.localDate()) == cursor }
            val amount = monthRows.sumOf { it.amountMinor }
            months += WeekSpend("${cursor.monthValue}月", amount, trendSegments(monthRows, categories))
            cursor = cursor.plusMonths(1)
        }
        months
    }

private fun statsInsight(
    period: StatsPeriod,
    expense: Long,
    income: Long,
    previousExpense: Long,
    spend: List<CategorySpend>
): String {
    val top = spend.firstOrNull()
    if (expense <= 0) return "${period.title}还没有支出记录，等有新账目后这里会自动变成小复盘。"
    val topName = top?.category?.name ?: "分类排行"
    val topPercent = (top?.amountMinor ?: 0L) * 100 / expense.coerceAtLeast(1)
    if (income > 0 && expense > income) {
        return "${period.metricPrefix}结余是 ${Money.formatCny(income - expense)}，$topName 是最明显的变化点。"
    }
    if (previousExpense > 0) {
        val diff = expense - previousExpense
        val threshold = (previousExpense * 0.18f).toLong().coerceAtLeast(1_000L)
        if (diff > threshold) return "${period.metricPrefix}比${period.previousLabel}多花 ${Money.formatCny(diff)}，先看 $topName 就能定位变化。"
        if (diff < -threshold) return "${period.metricPrefix}比${period.previousLabel}少花 ${Money.formatCny(-diff)}，记录节奏更轻一点。"
    }
    if (topPercent >= 45) return "$topName 占${period.metricPrefix}支出的 $topPercent%，这段时间的重点很清楚。"
    return "$topName 排在${period.metricPrefix}第一，顺着分类榜看一眼就有数。"
}

private fun YearMonth.weeklyExpense(records: List<TransactionEntity>, categories: List<CategoryEntity>): List<WeekSpend> {
    val end = atEndOfMonth()
    val weeks = mutableListOf<WeekSpend>()
    var start = atDay(1)
    while (!start.isAfter(end)) {
        val stopCandidate = start.plusDays(6)
        val stop = if (stopCandidate.isAfter(end)) end else stopCandidate
        val weekRows = records
            .filter { it.type == "expense" }
            .filter {
                val date = it.localDate()
                !date.isBefore(start) && !date.isAfter(stop)
            }
        val amount = weekRows.sumOf { it.amountMinor }
        weeks += WeekSpend("${start.dayOfMonth}~${stop.dayOfMonth}", amount, trendSegments(weekRows, categories))
        start = stop.plusDays(1)
    }
    return weeks
}

private fun trendSegments(records: List<TransactionEntity>, categories: List<CategoryEntity>): List<TrendSegment> {
    val expense = records.filter { it.type == "expense" }
    val total = expense.sumOf { it.amountMinor }
    if (total <= 0L) return emptyList()
    val top = periodCategorySpend(expense, categories).take(5)
    val segments = top.mapIndexed { index, spend ->
        TrendSegment(spend.category.name, spend.amountMinor, statsColor(index))
    }.toMutableList()
    val displayed = segments.sumOf { it.amountMinor }
    if (displayed < total) {
        segments += TrendSegment("其他", total - displayed, Color(0xFFCFCBC4))
    }
    return segments.filter { it.amountMinor > 0L }
}

private fun statsColor(index: Int): Color = listOf(
    Color(0xFFFFB24A),
    Color(0xFF7BC79D),
    Color(0xFFF28CAB),
    Color(0xFFA98BE8),
    Color(0xFF8CB9F2),
    Color(0xFFCFCBC4)
)[index % 6]

@Composable
private fun BalancePanel(ledger: LedgerState) {
    val palette = LocalPlushPalette.current
    PlushCard(Modifier.fillMaxWidth(), padding = 20.dp) {
        Text("总资产", color = palette.muted)
        Spacer(Modifier.height(6.dp))
        Text(Money.formatCny(ledger.summary.balanceMinor), fontSize = 34.sp, fontWeight = FontWeight.Black, color = palette.ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ledger.accounts.take(3).forEach { SoftChip(it.name, false, palette.blue) {} }
        }
    }
}

@Composable
private fun MiniMetric(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    val palette = LocalPlushPalette.current
    PlushCard(modifier, padding = 14.dp) {
        PlushBadge(if (label == "收入") Icons.Default.PieChart else Icons.Default.BarChart, color, 36.dp)
        Spacer(Modifier.height(8.dp))
        Text(label, color = palette.muted, fontSize = 12.sp)
        Text(value, color = palette.ink, fontWeight = FontWeight.Black, fontSize = 17.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun CompactTransactionRow(
    record: TransactionEntity,
    categories: Map<String, CategoryEntity>,
    onDelete: (String) -> Unit,
    masked: Boolean = false,
    showDelete: Boolean = true,
    onOpen: (() -> Unit)? = null
) {
    val palette = LocalPlushPalette.current
    val category = record.categoryId?.let(categories::get)
    val color = when (record.type) { "income" -> palette.moss; "transfer" -> palette.blue; else -> palette.rose }
    var confirm by remember(record.id) { mutableStateOf(false) }
    Row(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
            .clickable(enabled = onOpen != null) { onOpen?.invoke() }
            .padding(horizontal = 2.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        CategoryBadge(category, color, 42.dp)
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(category?.name ?: if (record.type == "transfer") "转账" else "未分类", fontWeight = FontWeight.Bold, color = palette.ink)
            Text(
                if (masked) record.localDate().format(DateTimeFormatter.ofPattern("M月d日")) else record.note.ifBlank { record.localDate().format(DateTimeFormatter.ofPattern("M月d日")) },
                color = palette.muted,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Text(
            if (masked) "••••" else when (record.type) {
                "income" -> Money.formatCny(record.amountMinor, true)
                "expense" -> "-${Money.formatCny(record.amountMinor)}"
                else -> Money.formatCny(record.amountMinor)
            },
            modifier = Modifier.widthIn(max=146.dp),
            color = if (record.type == "income") palette.moss else palette.ink,
            fontWeight = FontWeight.Black
        )
        if (showDelete) IconButton(onClick = { confirm = true }, modifier = Modifier.size(44.dp)) {
            Icon(Icons.Default.Delete, contentDescription = "删除账目", tint = palette.muted, modifier = Modifier.size(17.dp))
        }
    }
    if (confirm) {
        val label = record.note.ifBlank { category?.name ?: Money.formatCny(record.amountMinor) }
        ConfirmDialog("删除账目", "是否要删除“$label”？", onDismiss = { confirm = false }) {
            onDelete(record.id)
            confirm = false
        }
    }
}

@Composable
private fun TransactionRow(record: TransactionEntity, categories: Map<String, CategoryEntity>, onDelete: (String) -> Unit) {
    val palette = LocalPlushPalette.current
    val category = record.categoryId?.let(categories::get)
    val color = when (record.type) { "income" -> palette.moss; "transfer" -> palette.blue; else -> palette.rose }
    var confirm by remember { mutableStateOf(false) }
    PlushCard(padding = 12.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            CategoryBadge(category, color, 42.dp)
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(category?.name ?: if (record.type == "transfer") "转账" else "未分类", fontWeight = FontWeight.Bold, color = palette.ink)
                Text("${record.localDate().format(DateTimeFormatter.ofPattern("MM-dd"))}  ${record.note}", color = palette.muted, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Text(
                when (record.type) { "income" -> Money.formatCny(record.amountMinor, true); "expense" -> "-${Money.formatCny(record.amountMinor)}"; else -> Money.formatCny(record.amountMinor) },
                color = color,
                fontWeight = FontWeight.Black
            )
            IconButton(onClick = { confirm = true }) { Icon(Icons.Default.Delete, contentDescription = "删除账目", modifier = Modifier.size(18.dp), tint = palette.muted) }
        }
    }
    if (confirm) {
        val label = record.note.ifBlank { category?.name ?: Money.formatCny(record.amountMinor) }
        ConfirmDialog("删除账目", "是否要删除“$label”？", onDismiss = { confirm = false }) {
            onDelete(record.id)
            confirm = false
        }
    }
}

@Composable
private fun CategoryChoice(category: CategoryEntity, selected: Boolean, onClick: () -> Unit) {
    val palette = LocalPlushPalette.current
    Surface(
        modifier = Modifier.width(68.dp).clip(RoundedCornerShape(18.dp)).clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = Color.Transparent,
        border = androidx.compose.foundation.BorderStroke(2.dp, if (selected) palette.rose else Color.Transparent)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            CategoryBadge(category, category.categoryColor(), 40.dp)
            Spacer(Modifier.height(4.dp))
            Text(category.name, color = palette.ink, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
        }
    }
}

@Composable
private fun OtherCategoryChoice(selected: Boolean, onClick: () -> Unit) {
    val palette = LocalPlushPalette.current
    Surface(
        modifier = Modifier.width(68.dp).clip(RoundedCornerShape(18.dp)).clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = Color.Transparent,
        border = androidx.compose.foundation.BorderStroke(2.dp, if (selected) palette.rose else Color.Transparent)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                Modifier.size(40.dp).clip(androidx.compose.foundation.shape.CircleShape).background(palette.surfaceAlt),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.MoreHoriz, contentDescription = null, tint = palette.rose, modifier = Modifier.size(24.dp))
            }
            Spacer(Modifier.height(4.dp))
            Text("其他", color = palette.ink, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
        }
    }
}

@Composable
private fun CategoryBadge(category: CategoryEntity?, fallback: Color, size: androidx.compose.ui.unit.Dp) {
    CategoryArt(category?.name, size)
}

private fun categoryIcon(name: String?): androidx.compose.ui.graphics.vector.ImageVector = when (name) {
    "餐饮" -> Icons.Default.Fastfood
    "交通" -> Icons.Default.DirectionsBus
    "飞机" -> Icons.Default.Flight
    "轮渡" -> Icons.Default.DirectionsBoat
    "买菜" -> Icons.Default.LocalGroceryStore
    "购物" -> Icons.Default.ShoppingBag
    "住房" -> Icons.Default.Home
    "娱乐" -> Icons.Default.Movie
    "医疗" -> Icons.Default.LocalHospital
    "学习" -> Icons.AutoMirrored.Filled.MenuBook
    "工资", "兼职" -> Icons.Default.Work
    "礼金", "人情", "生日礼物" -> Icons.Default.Redeem
    "退税退费" -> Icons.Default.Payments
    "理财" -> Icons.Default.Payments
    else -> Icons.Default.MoreHoriz
}

@Composable
private fun CategoryBar(label: String, amount: Long, progress: Float, color: Color) {
    val palette = LocalPlushPalette.current
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = palette.ink, fontWeight = FontWeight.SemiBold)
        Text(Money.formatCny(amount), color = palette.muted)
    }
    Spacer(Modifier.height(5.dp))
    Box(Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(8.dp)).background(palette.surfaceAlt)) {
        Box(Modifier.fillMaxWidth(progress.coerceIn(0f, 1f)).fillMaxHeight().background(color))
    }
}

@Composable
private fun EmptyPanel(text: String) {
    val palette = LocalPlushPalette.current
    PlushCard(Modifier.fillMaxWidth()) {
        Box(Modifier.fillMaxWidth().height(72.dp), contentAlignment = Alignment.Center) { Text(text, color = palette.muted) }
    }
}

private fun CategoryEntity.categoryColor(): Color =
    runCatching { Color(android.graphics.Color.parseColor(colorHex)) }.getOrDefault(Color(0xFFC86F7E))

private fun TransactionEntity.localDate(): LocalDate =
    Instant.ofEpochMilli(occurredAt).atZone(ZoneId.systemDefault()).toLocalDate()
