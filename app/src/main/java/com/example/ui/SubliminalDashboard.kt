package com.example.ui

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.ui.draw.scale
import com.example.data.Affirmation

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubliminalDashboard(
    viewModel: SubliminalViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    
    // Observers
    val affirmations by viewModel.allAffirmations.collectAsState()
    val isServiceActive by viewModel.isServiceActive.collectAsState()
    val flashDurationMs by viewModel.flashDurationMs.collectAsState()
    val opacityPercent by viewModel.opacityPercent.collectAsState()
    val minIntervalSeconds by viewModel.minIntervalSeconds.collectAsState()
    val maxIntervalSeconds by viewModel.maxIntervalSeconds.collectAsState()
    val textSizeSp by viewModel.textSizeSp.collectAsState()
    val positionMode by viewModel.positionMode.collectAsState()
    
    val simulatedAffirmation by viewModel.simulatedAffirmation.collectAsState()
    val isSimulatorRunning by viewModel.isSimulatorRunning.collectAsState()

    // Dialog state
    var showAddEditDialog by remember { mutableStateOf(false) }
    var selectedAffirmationForEdit by remember { mutableStateOf<Affirmation?>(null) }
    
    // Top Tabs State (0: تلقینات, 1: تنظیمات فرکانس, 2: شبیه‌ساز تمرین)
    var selectedTab by remember { mutableStateOf(0) }

    // Let's force RTL Layout for beautiful Persian presentation
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        
        // Beautiful Frosted Glass backdrop ambient soft gradient
        val bgGradient = Brush.verticalGradient(
            colors = listOf(
                Color(0xFFEBF3FC), // Soft ice blue
                Color(0xFFF7F9FC), // Slate clean light blue-gray
                Color(0xFFF0EBF8)  // Soft light lavender
            )
        )

        Scaffold(
            topBar = {
                CenterAlignedTopAppBar(
                    title = {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "برنامه‌ریزی ذهن ناخودآگاه",
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp,
                                color = Color(0xFF1B1B1F)
                            )
                            Text(
                                text = "تلقینات و پیام‌های فرکانسی شفاف",
                                fontSize = 11.sp,
                                color = Color(0xFF64748B)
                            )
                        }
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = Color(0xFFEBF3FC)
                    )
                )
            },
            floatingActionButton = {
                if (selectedTab == 0) {
                    FloatingActionButton(
                        onClick = {
                            selectedAffirmationForEdit = null
                            showAddEditDialog = true
                        },
                        containerColor = Color(0xFF435E91),
                        contentColor = Color.White,
                        modifier = Modifier.testTag("add_item_fab")
                    ) {
                        Icon(
                            Icons.Default.Add,
                            contentDescription = "افزودن جمله جدید",
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            },
            modifier = modifier
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(bgGradient)
                    .padding(innerPadding)
            ) {
                // UI Content grouped by modern Bottom/Top styled segments
                Column(modifier = Modifier.fillMaxSize()) {
                    
                    // Quick Status Card with global switch
                    ServiceStatusCard(
                        isServiceActive = isServiceActive,
                        onToggle = {
                            // First, check permission if enabling service
                            if (!isServiceActive) {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(context)) {
                                    // Open system settings to request Draw Over Other Apps
                                    val intent = Intent(
                                        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                        Uri.parse("package:${context.packageName}")
                                    )
                                    context.startActivity(intent)
                                } else {
                                    viewModel.toggleService()
                                }
                            } else {
                                viewModel.toggleService()
                            }
                        }
                    )

                    // Navigation Tabs
                    TabRow(
                        selectedTabIndex = selectedTab,
                        containerColor = Color.White.copy(alpha = 0.5f),
                        contentColor = Color(0xFF64748B),
                        indicator = { tabPositions ->
                            TabRowDefaults.SecondaryIndicator(
                                Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                                color = Color(0xFF435E91)
                            )
                        },
                        divider = {} // Removes the default dark grey bottom line/bar separating tabs from contents
                    ) {
                        Tab(
                            selected = selectedTab == 0,
                            onClick = { selectedTab = 0 },
                            text = { Text("لیست جملات", fontWeight = if (selectedTab == 0) FontWeight.Bold else FontWeight.Normal, color = if (selectedTab == 0) Color(0xFF435E91) else Color(0xFF64748B)) },
                            icon = { Icon(Icons.Outlined.FormatListBulleted, contentDescription = null) }
                        )
                        Tab(
                            selected = selectedTab == 1,
                            onClick = { selectedTab = 1 },
                            text = { Text("تنظیمات فرکانس", fontWeight = if (selectedTab == 1) FontWeight.Bold else FontWeight.Normal, color = if (selectedTab == 1) Color(0xFF435E91) else Color(0xFF64748B)) },
                            icon = { Icon(Icons.Outlined.SettingsSuggest, contentDescription = null) }
                        )
                        Tab(
                            selected = selectedTab == 2,
                            onClick = { selectedTab = 2 },
                            text = { Text("تمرین ذهنی", fontWeight = if (selectedTab == 2) FontWeight.Bold else FontWeight.Normal, color = if (selectedTab == 2) Color(0xFF435E91) else Color(0xFF64748B)) },
                            icon = { Icon(Icons.Outlined.SelfImprovement, contentDescription = null) }
                        )
                    }

                    // Dynamic tab contents
                    Box(modifier = Modifier.weight(1f)) {
                        when (selectedTab) {
                            0 -> AffirmationsTabContent(
                                affirmations = affirmations,
                                onToggleEnabled = { item ->
                                    viewModel.updateAffirmation(item.copy(isEnabled = !item.isEnabled))
                                },
                                onEdit = { item ->
                                    selectedAffirmationForEdit = item
                                    showAddEditDialog = true
                                },
                                onDelete = { item ->
                                    viewModel.deleteAffirmation(item)
                                }
                            )
                            1 -> FrequencySettingsTabContent(
                                flashDurationMs = flashDurationMs,
                                opacityPercent = opacityPercent,
                                minIntervalSeconds = minIntervalSeconds,
                                maxIntervalSeconds = maxIntervalSeconds,
                                textSizeSp = textSizeSp,
                                positionMode = positionMode,
                                onFlashDurationChange = { viewModel.setFlashDuration(it) },
                                onOpacityChange = { viewModel.setOpacity(it) },
                                onIntervalChange = { min, max -> viewModel.setIntervalRange(min, max) },
                                onTextSizeChange = { viewModel.setTextSize(it) },
                                onPositionModeChange = { viewModel.setPositionMode(it) }
                            )
                            2 -> MentalPracticeTabContent(
                                isSimulatorRunning = isSimulatorRunning,
                                simulatedAffirmation = simulatedAffirmation,
                                opacityPercent = opacityPercent,
                                textSizeSp = textSizeSp,
                                onToggleSimulator = { viewModel.toggleSimulator() }
                            )
                        }
                    }

                    // Beautiful Glassmorphic Developer Tag
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp, start = 16.dp, end = 16.dp, top = 4.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color.White.copy(alpha = 0.45f))
                            .border(1.dp, Color.White.copy(alpha = 0.7f), RoundedCornerShape(20.dp))
                            .padding(vertical = 10.dp, horizontal = 16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Code,
                                contentDescription = null,
                                tint = Color(0xFF435E91),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "توسعه‌دهنده: hassan azizi",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1B1B1F)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFF435E91).copy(alpha = 0.12f))
                                    .border(1.dp, Color(0xFF435E91).copy(alpha = 0.25f), RoundedCornerShape(8.dp))
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "@hassan.azizii",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF435E91)
                                )
                            }
                        }
                    }
                }

                // Inline popup flash simulator overlay (shows centered only when in-app simulator triggers)
                AnimatedVisibility(
                    visible = simulatedAffirmation != null,
                    enter = fadeIn(animationSpec = tween(100)),
                    exit = fadeOut(animationSpec = tween(150)),
                    modifier = Modifier.align(Alignment.Center)
                ) {
                    simulatedAffirmation?.let { text ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.85f)
                                .clip(RoundedCornerShape(32.dp))
                                .background(Color.White.copy(alpha = 0.45f))
                                .border(1.dp, Color.White.copy(alpha = 0.65f), RoundedCornerShape(32.dp))
                                .padding(horizontal = 24.dp, vertical = 32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = text,
                                color = Color(0xFF1B1B1F).copy(alpha = opacityPercent / 100f),
                                fontSize = textSizeSp.sp,
                                fontWeight = FontWeight.Medium,
                                textAlign = TextAlign.Center,
                                style = LocalTextStyle.current.copy(
                                    shadow = Shadow(
                                        color = Color.White.copy(alpha = 0.5f),
                                        offset = Offset(1f, 1f),
                                        blurRadius = 4f
                                    )
                                )
                            )
                        }
                    }
                }
            }
        }

        // Add / Edit Dialog
        if (showAddEditDialog) {
            AddEditAffirmationDialog(
                editingAffirmation = selectedAffirmationForEdit,
                onDismiss = { showAddEditDialog = false },
                onSave = { text, category ->
                    if (selectedAffirmationForEdit != null) {
                        viewModel.updateAffirmation(
                            selectedAffirmationForEdit!!.copy(text = text, category = category)
                        )
                    } else {
                        viewModel.addAffirmation(text, category)
                    }
                    showAddEditDialog = false
                }
            )
        }
    }
}

@Composable
fun ServiceStatusCard(
    isServiceActive: Boolean,
    onToggle: () -> Unit
) {
    val context = LocalContext.current
    var hasOverlayPermission by remember { mutableStateOf(true) }

    // Periodically query permission state
    LaunchedEffect(isServiceActive) {
        hasOverlayPermission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            Settings.canDrawOverlays(context)
        } else {
            true
        }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White.copy(alpha = 0.65f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp), // Removes dark square shadow rendering & bleed-through
        shape = RoundedCornerShape(28.dp),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.85f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .clip(CircleShape)
                            .background(if (isServiceActive) Color(0xFF4CAF50) else Color(0xFFF44336))
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isServiceActive) "پورتال ناخودآگاه: فعال" else "پورتال ناخودآگاه: غیرفعال",
                        color = Color(0xFF1B1B1F),
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }
                
                Switch(
                    checked = isServiceActive,
                    onCheckedChange = { onToggle() },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = Color(0xFF435E91)
                    ),
                    modifier = Modifier.testTag("service_active_switch")
                )
            }
            
            Text(
                text = if (isServiceActive) {
                    "جملات شما با فاصله زمانی تصادفی به عنوان پاپ‌آپ گذرا در پس‌زمینه گوشی نمایان خواهند شد."
                } else {
                    "این دکمه را فعال کنید تا پورتال پس‌زمینه آغاز شود. (نیازمند مجوز نمایش روی سایر برنامه‌ها)"
                },
                color = Color(0xFF64748B),
                fontSize = 12.sp,
                modifier = Modifier.padding(top = 8.dp),
                lineHeight = 18.sp
            )

            // Special warning if overlay permission is missing on Modern systems
            if (!hasOverlayPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFE91E63).copy(alpha = 0.1f))
                        .border(1.dp, Color(0xFFE91E63).copy(alpha = 0.2f), RoundedCornerShape(12.dp))
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.Warning,
                        contentDescription = "هشدار",
                        tint = Color(0xFFDC2626),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "توجه: مجوز نمایش روی برنامه‌ها اعطا نشده است. برای پاپ‌آپ‌های پس‌زمینه ضربه بزنید.",
                        color = Color(0xFFDC2626),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.clickable { onToggle() }
                    )
                }
            }
        }
    }
}

@Composable
fun AffirmationsTabContent(
    affirmations: List<Affirmation>,
    onToggleEnabled: (Affirmation) -> Unit,
    onEdit: (Affirmation) -> Unit,
    onDelete: (Affirmation) -> Unit
) {
    if (affirmations.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(32.dp)
            ) {
                Icon(
                    Icons.Default.CloudQueue,
                    contentDescription = null,
                    tint = Color(0xFF435E91).copy(alpha = 0.5f),
                    modifier = Modifier.size(64.dp)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "هیچ جمله‌ای ثبت نشده است",
                    color = Color(0xFF1B1B1F),
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "جای نگرانی نیست! دکمه شناور پایین صفحه (+) را بزنید تا اولین جمله تلقینی خود را ایجاد کنید.",
                    color = Color(0xFF64748B),
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                    lineHeight = 18.sp
                )
            }
        }
    } else {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 80.dp)
        ) {
            items(affirmations, key = { it.id }) { item ->
                AffirmationCard(
                    item = item,
                    onToggleEnabled = { onToggleEnabled(item) },
                    onEdit = { onEdit(item) },
                    onDelete = { onDelete(item) }
                )
            }
        }
    }
}

@Composable
fun AffirmationCard(
    item: Affirmation,
    onToggleEnabled: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val categoryColor = when (item.category) {
        "اعتماد به نفس" -> Color(0xFFD97706) // Rich Amber
        "آرامش ذهنی" -> Color(0xFF0284C7)    // Calm Sky Blue
        "ثروت و فراوانی" -> Color(0xFF16A34A) // Wealth Emerald Green
        "سلامتی" -> Color(0xFFDC2626)        // Healthy Deep Coral/Rose
        "حافظه و یادگیری" -> Color(0xFF9333EA) // Purple Lavender
        else -> Color(0xFF4F46E5)             // Periwinkle Indigo
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("affirmation_card_${item.id}")
            .alpha(if (item.isEnabled) 1f else 0.60f),
        colors = CardDefaults.cardColors(
            containerColor = Color.White.copy(alpha = 0.7f)
        ),
        shape = RoundedCornerShape(28.dp),
        border = BorderStroke(1.dp, if (item.isEnabled) categoryColor.copy(alpha = 0.35f) else Color.White.copy(alpha = 0.5f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp) // Removes dark square shadow rendering & bleed-through
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Category Chip
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(categoryColor.copy(alpha = 0.12f))
                        .border(1.dp, categoryColor.copy(alpha = 0.3f), RoundedCornerShape(10.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = item.category,
                        color = categoryColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Switch(
                    checked = item.isEnabled,
                    onCheckedChange = { onToggleEnabled() },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = categoryColor,
                        uncheckedThumbColor = Color(0xFF94A3B8),
                        uncheckedTrackColor = Color(0xFFE2E8F0)
                    ),
                    modifier = Modifier
                        .scale(0.8f)
                        .testTag("toggle_switch_${item.id}")
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = item.text,
                color = Color(0xFF1B1B1F),
                fontSize = 15.sp,
                lineHeight = 22.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.fillMaxWidth()
            )

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 12.dp),
                color = Color(0xFFE2E8F0)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                IconButton(
                    onClick = onEdit,
                    modifier = Modifier
                        .size(36.dp)
                        .testTag("edit_button_${item.id}")
                ) {
                    Icon(
                        Icons.Default.Edit,
                        contentDescription = "ویرایش",
                        tint = Color(0xFF435E91),
                        modifier = Modifier.size(18.dp)
                    )
                }
                
                Spacer(modifier = Modifier.width(8.dp))

                IconButton(
                    onClick = onDelete,
                    modifier = Modifier
                        .size(36.dp)
                        .testTag("delete_button_${item.id}")
                ) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = "حذف",
                        tint = Color(0xFFEF4444),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

// Standard scale modifier used directly

@Composable
fun FrequencySettingsTabContent(
    flashDurationMs: Long,
    opacityPercent: Int,
    minIntervalSeconds: Int,
    maxIntervalSeconds: Int,
    textSizeSp: Int,
    positionMode: String,
    onFlashDurationChange: (Long) -> Unit,
    onOpacityChange: (Int) -> Unit,
    onIntervalChange: (Int, Int) -> Unit,
    onTextSizeChange: (Int) -> Unit,
    onPositionModeChange: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        
        Text(
            text = "تنظیمات نحوه و سرعت تاثیرگذاری",
            color = Color(0xFF1B1B1F),
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp
        )

        // 1. Flash Duration Slider
        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.65f)),
            shape = RoundedCornerShape(28.dp),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.85f)),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp) // Removes dark square shadow rendering & bleed-through
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("مدت زمان پاپ‌آپ (فلاش ثانیه‌ای)", color = Color(0xFF1B1B1F), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Text("$flashDurationMs میلی‌ثانیه", color = Color(0xFF435E91), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
                Text(
                    "تنظیم می‌کند که جمله چه مدتی روی صفحه بماند. پاپ‌آپ‌های زیر ۵۰۰ میلی‌ثانیه حالت نیمه پنهان و ضمیر ناخودآگاهی ایده‌آل دارند.",
                    color = Color(0xFF64748B),
                    fontSize = 11.sp,
                    modifier = Modifier.padding(vertical = 6.dp),
                    lineHeight = 16.sp
                )
                Slider(
                    value = flashDurationMs.toFloat(),
                    onValueChange = { onFlashDurationChange(it.toLong()) },
                    valueRange = 100f..1500f,
                    steps = 14,
                    colors = SliderDefaults.colors(
                        thumbColor = Color(0xFF435E91),
                        activeTrackColor = Color(0xFF435E91),
                        inactiveTrackColor = Color(0xFFD6E2FF)
                    )
                )
            }
        }

        // 2. Opacity / Transparency Slider
        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.65f)),
            shape = RoundedCornerShape(28.dp),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.85f)),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp) // Removes dark square shadow rendering & bleed-through
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("شدت شفافیت متن", color = Color(0xFF1B1B1F), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Text("$opacityPercent٪", color = Color(0xFF435E91), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
                Text(
                    "شفافیت کمتر (مثلاً ۳۰ درصد) مانع تمرکز خودآگاه چشم می‌شود و مستقیماً روی بخش شهودی مغز تاثیر می‌گذارد.",
                    color = Color(0xFF64748B),
                    fontSize = 11.sp,
                    modifier = Modifier.padding(vertical = 6.dp),
                    lineHeight = 16.sp
                )
                Slider(
                    value = opacityPercent.toFloat(),
                    onValueChange = { onOpacityChange(it.toInt()) },
                    valueRange = 10f..95f,
                    colors = SliderDefaults.colors(
                        thumbColor = Color(0xFF435E91),
                        activeTrackColor = Color(0xFF435E91),
                        inactiveTrackColor = Color(0xFFD6E2FF)
                    )
                )
            }
        }

        // 3. Random Interval Ranges
        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.65f)),
            shape = RoundedCornerShape(28.dp),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.85f)),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp) // Removes dark square shadow rendering & bleed-through
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    "بازه فرکانس زمانی تصادفی (ثانیه)",
                    color = Color(0xFF1B1B1F),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "برنامه در بازه‌ای بین حداقل و حداکثر ثانیه‌های انتخاب‌شده، به شکل کاملاً تصادفی پیام‌ها را شلیک می‌کند.",
                    color = Color(0xFF64748B),
                    fontSize = 11.sp,
                    modifier = Modifier.padding(vertical = 6.dp),
                    lineHeight = 16.sp
                )
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("حداقل: $minIntervalSeconds ثانیه", color = Color(0xFF435E91), fontSize = 12.sp, fontWeight = FontWeight.Medium)
                        Slider(
                            value = minIntervalSeconds.toFloat(),
                            onValueChange = { onIntervalChange(it.toInt(), maxIntervalSeconds) },
                            valueRange = 3f..30f,
                            colors = SliderDefaults.colors(
                                thumbColor = Color(0xFF435E91),
                                activeTrackColor = Color(0xFF435E91),
                                inactiveTrackColor = Color(0xFFD6E2FF)
                            )
                        )
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("حداکثر: $maxIntervalSeconds ثانیه", color = Color(0xFF435E91), fontSize = 12.sp, fontWeight = FontWeight.Medium)
                        Slider(
                            value = maxIntervalSeconds.toFloat(),
                            onValueChange = { onIntervalChange(minIntervalSeconds, it.toInt()) },
                            valueRange = 10f..120f,
                            colors = SliderDefaults.colors(
                                thumbColor = Color(0xFF435E91),
                                activeTrackColor = Color(0xFF435E91),
                                inactiveTrackColor = Color(0xFFD6E2FF)
                            )
                        )
                    }
                }
            }
        }

        // 4. Text Size & Position Layout
        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.65f)),
            shape = RoundedCornerShape(28.dp),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.85f)),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp) // Removes dark square shadow rendering & bleed-through
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("اندازه فونت", color = Color(0xFF1B1B1F), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Text("$textSizeSp sp", color = Color(0xFF435E91), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
                Slider(
                    value = textSizeSp.toFloat(),
                    onValueChange = { onTextSizeChange(it.toInt()) },
                    valueRange = 16f..36f,
                    colors = SliderDefaults.colors(
                        thumbColor = Color(0xFF435E91),
                        activeTrackColor = Color(0xFF435E91),
                        inactiveTrackColor = Color(0xFFD6E2FF)
                    )
                )

                HorizontalDivider(color = Color(0xFFE2E8F0), modifier = Modifier.padding(vertical = 10.dp))

                Text(
                    "محل ظاهر شدن متن در صفحه",
                    color = Color(0xFF1B1B1F),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "موقعیت تصادفی عالی است زیرا ذهن هشیار عادت نمی‌کند و اثرگذاری پیام تلقینی دوچندان می‌شود.",
                    color = Color(0xFF64748B),
                    fontSize = 11.sp,
                    modifier = Modifier.padding(vertical = 4.dp),
                    lineHeight = 16.sp
                )
                
                Spacer(modifier = Modifier.height(8.dp))

                val positions = listOf(
                    "RANDOM" to "تصادفی",
                    "CENTER" to "مرکز صفحه",
                    "TOP" to "بالا",
                    "BOTTOM" to "پایین"
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    positions.forEach { (key, title) ->
                        val isSelected = positionMode == key
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isSelected) Color(0xFF435E91) else Color.White.copy(alpha = 0.5f))
                                .border(1.dp, if (isSelected) Color(0xFF435E91) else Color(0xFFCBD5E1), RoundedCornerShape(12.dp))
                                .clickable { onPositionModeChange(key) }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = title,
                                color = if (isSelected) Color.White else Color(0xFF64748B),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MentalPracticeTabContent(
    isSimulatorRunning: Boolean,
    simulatedAffirmation: String?,
    opacityPercent: Int,
    textSizeSp: Int,
    onToggleSimulator: () -> Unit
) {
    // Infinite pulsing visual circle animation representing breathing
    val infiniteTransition = rememberInfiniteTransition(label = "breathe")
    val circleScale by infiniteTransition.animateFloat(
        initialValue = 0.82f,
        targetValue = 1.18f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = LinearOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_circle"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(top = 16.dp)
        ) {
            Text(
                text = "سالن مدیتیشن و هشیاری فعال",
                color = Color(0xFF1B1B1F),
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "جملات انتخابی مستقیماً در همین محیط با افکت‌های نوری شلیک می‌شوند. به دایره تمرکز کنید و عمیق نفس بکشید.",
                color = Color(0xFF64748B),
                fontSize = 11.sp,
                textAlign = TextAlign.Center,
                lineHeight = 16.sp,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        // Circular Breathe Aura Container
        Box(
            modifier = Modifier
                .size(240.dp)
                .drawBehind {
                    // Pulsing backdrop shadow
                    drawCircle(
                        color = Color(0xFF435E91).copy(alpha = 0.12f * (circleScale - 0.5f)),
                        radius = size.minDimension / 1.5f * circleScale
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            // Internal breathing ring
            Box(
                modifier = Modifier
                    .size(140.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.85f),
                                Color.White.copy(alpha = 0.45f)
                            )
                        )
                    )
                    .border(2.dp, Color(0xFF435E91).copy(alpha = 0.5f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Default.SelfImprovement,
                        contentDescription = "ذن",
                        tint = Color(0xFF435E91),
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (isSimulatorRunning) {
                            if (circleScale > 1f) "دم عمیق..." else "بازدم عمیق..."
                        } else {
                            "آماده شروع"
                        },
                        color = Color(0xFF1B1B1F),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Action Button to run simulator in-app
        Button(
            onClick = onToggleSimulator,
            colors = ButtonDefaults.buttonColors(
                containerColor = if (isSimulatorRunning) Color(0xFFEF4444) else Color(0xFFD6E2FF),
                contentColor = if (isSimulatorRunning) Color.White else Color(0xFF001B3F)
            ),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .padding(horizontal = 16.dp)
                .testTag("toggle_simulator_btn")
        ) {
            Icon(
                if (isSimulatorRunning) Icons.Default.Stop else Icons.Default.PlayArrow,
                contentDescription = null
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (isSimulatorRunning) "توقف شبیه‌ساز مدیتیشن" else "شروع شبیه‌ساز تمرین درون‌برنامه‌ای",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun AddEditAffirmationDialog(
    editingAffirmation: Affirmation?,
    onDismiss: () -> Unit,
    onSave: (text: String, category: String) -> Unit
) {
    var text by remember { mutableStateOf(editingAffirmation?.text ?: "") }
    var selectedCategory by remember { mutableStateOf(editingAffirmation?.category ?: "اعتماد به نفس") }
    
    val categories = listOf(
        "اعتماد به نفس",
        "آرامش ذهنی",
        "ثروت و فراوانی",
        "سلامتی",
        "حافظه و یادگیری",
        "متفرقه"
    )

    Dialog(onDismissRequest = onDismiss) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(28.dp),
                border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp), // Clear dialog elevation outer square outline
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
                    .testTag("add_edit_dialog")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                ) {
                    Text(
                        text = if (editingAffirmation != null) "ویرایش جمله تلقینی" else "افزودن جمله تلقینی جدید",
                        color = Color(0xFF1B1B1F),
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "متن تلقین:",
                        color = Color(0xFF64748B),
                        fontSize = 12.sp,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )

                    TextField(
                        value = text,
                        onValueChange = { text = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(110.dp)
                            .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(12.dp)) // Adds an elegant premium outline
                            .testTag("dialog_text_input"),
                        placeholder = { Text("مثال: من لایق پیشرفت عالی و درآمد بالا در کارم هستم.", color = Color(0xFF94A3B8)) },
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color(0xFFF8FAFC),
                            unfocusedContainerColor = Color(0xFFF8FAFC),
                            focusedTextColor = Color(0xFF1B1B1F),
                            unfocusedTextColor = Color(0xFF1B1B1F),
                            cursorColor = Color(0xFF435E91),
                            focusedIndicatorColor = Color.Transparent,     // Removes the default bottom line/bar completely
                            unfocusedIndicatorColor = Color.Transparent,   // Removes the default bottom line/bar completely
                            disabledIndicatorColor = Color.Transparent     // Removes the default bottom line/bar completely
                        ),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "دسته‌بندی مربوطه:",
                        color = Color(0xFF64748B),
                        fontSize = 12.sp,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    // Categories Grid Choice
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        categories.forEach { cat ->
                            val isChosen = selectedCategory == cat
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isChosen) Color(0xFFD6E2FF) else Color(0xFFF1F5F9))
                                    .border(
                                        1.dp,
                                        if (isChosen) Color(0xFF435E91).copy(alpha = 0.3f) else Color(0xFFE2E8F0),
                                        RoundedCornerShape(10.dp)
                                    )
                                    .clickable { selectedCategory = cat }
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = cat,
                                    color = if (isChosen) Color(0xFF001B3F) else Color(0xFF64748B),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("dialog_cancel_btn")
                        ) {
                            Text("انصراف", color = Color(0xFFEF4444))
                        }
                        
                        Spacer(modifier = Modifier.width(12.dp))

                        Button(
                            onClick = {
                                if (text.isNotBlank()) {
                                    onSave(text, selectedCategory)
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF435E91)),
                            shape = RoundedCornerShape(12.dp),
                            enabled = text.isNotBlank(),
                            modifier = Modifier.testTag("dialog_save_btn")
                        ) {
                            Text("ذخیره و ثبت", color = Color.White)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FlowRow(
    modifier: Modifier = Modifier,
    horizontalArrangement: Arrangement.Horizontal = Arrangement.Start,
    verticalArrangement: Arrangement.Vertical = Arrangement.Top,
    content: @Composable () -> Unit
) {
    androidx.compose.foundation.layout.FlowRow(
        modifier = modifier,
        horizontalArrangement = horizontalArrangement,
        verticalArrangement = verticalArrangement,
        content = { content() }
    )
}
