package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.Account
import com.example.data.Transaction
import com.example.data.ActivityLog
import com.example.ui.theme.MyApplicationTheme
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.collectLatest
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.Date
import coil.compose.AsyncImage
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.draw.rotate
import com.example.auth.AuthManager

@Composable
fun DeyonakAppContent(viewModel: DeyonakViewModel) {
    val themeIsDark by viewModel.themeIsDark.collectAsState()
    val themePrimaryColor by viewModel.themePrimaryColor.collectAsState()

    MyApplicationTheme(
        darkTheme = themeIsDark,
        primaryColorOverride = Color(themePrimaryColor)
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.background
            ) {
                val currentTab by viewModel.currentTab.collectAsState()
                val currentSubScreen by viewModel.currentSubScreen.collectAsState()
                
                val snackbarHostState = remember { SnackbarHostState() }
                
                LaunchedEffect(Unit) {
                    viewModel.uiMessage.collectLatest { message ->
                        snackbarHostState.showSnackbar(message)
                    }
                }

                Box(modifier = Modifier.fillMaxSize()) {
                    if (currentSubScreen == "onboarding") {
                        OnboardingScreen(viewModel)
                    } else if (currentSubScreen == "login") {
                        LoginScreen(viewModel)
                    } else if (currentSubScreen == "signup") {
                        SignUpScreen(viewModel)
                    } else if (currentSubScreen == "forgot_password") {
                        ForgotPasswordScreen(viewModel)
                    } else if (currentSubScreen == "add_account") {
                        AddAccountScreen(viewModel)
                    } else if (viewModel.isScreenLocked.value) {
                        PinLockOverlayScreen(viewModel)
                    } else {
                        Scaffold(
                            snackbarHost = { SnackbarHost(snackbarHostState) },
                            bottomBar = {
                                BottomNavigationBar(
                                    currentTab = currentTab,
                                    onTabSelected = { tab ->
                                        viewModel.currentTab.value = tab
                                        viewModel.currentSubScreen.value = "settings_main"
                                    },
                                    primaryColor = Color(themePrimaryColor)
                                )
                            },
                            floatingActionButton = {
                                if (currentTab != "smart_accounting") {
                                    FloatingActionButton(
                                        onClick = {
                                            viewModel.currentTab.value = "smart_accounting"
                                            viewModel.currentSubScreen.value = "settings_main"
                                        },
                                        containerColor = Color(themePrimaryColor),
                                        contentColor = Color.White,
                                        shape = CircleShape,
                                        modifier = Modifier.size(56.dp).testTag("ai_assistant_fab")
                                    ) {
                                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                            AsyncImage(
                                                model = "https://lh3.googleusercontent.com/aida/AP1WRLu7ps8KY80BZgHz-zocBhz-2aga1WLUHNP5s8xnnLg9_Zs_fMEkgdwM_UGjLb4ptAPHsEdkQQ7nwrklFKVqQORaZYUICatFTfLY0pZcU0IqY1x2M6Scfi_ZrBrylpPiwXuFa3Ls2nB_UDAMJp2GmwZjseee2l6E_yQnuEJNhWaD2n2noDDUuquiVwiuEH9VTrYXar1RS-60Y-fKw0AGC5c-U_pX6iG5PwHcHvm8oVUQ-3YJLekLxgkGH3bH",
                                                contentDescription = "AI Assistant",
                                                modifier = Modifier.fillMaxSize().clip(CircleShape),
                                                contentScale = ContentScale.Crop
                                            )
                                        }
                                    }
                                }
                            }
                        ) { innerPadding ->
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(innerPadding)
                            ) {
                                when (currentTab) {
                                    "dashboard" -> DashboardScreen(viewModel)
                                    "statements" -> StatementsScreen(viewModel)
                                    "quick_entry" -> QuickEntryScreen(viewModel)
                                    "smart_accounting" -> SmartAccountingScreen(viewModel)
                                    "settings" -> SettingsScreen(viewModel)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// 1. Bottom Navigation Bar Component
@Composable
fun BottomNavigationBar(currentTab: String, onTabSelected: (String) -> Unit, primaryColor: Color) {
    Column {
        HorizontalDivider(color = Color(0xFFE0E2EC), thickness = 1.dp)
        NavigationBar(
            tonalElevation = 4.dp,
            containerColor = Color(0xFFF0F3FA)
        ) {
            val tabs = listOf(
                Triple("dashboard", "الرئيسية", Icons.Default.Dashboard),
                Triple("statements", "كشوف الحساب", Icons.AutoMirrored.Filled.List),
                Triple("quick_entry", "إدخال سريع", Icons.Default.FlashOn),
                Triple("smart_accounting", "المحاسبة الذكية", Icons.AutoMirrored.Filled.ReceiptLong),
                Triple("settings", "الإعدادات", Icons.Default.Settings)
            )

            tabs.forEach { (tabId, label, icon) ->
                NavigationBarItem(
                    selected = currentTab == tabId,
                    onClick = { onTabSelected(tabId) },
                    icon = { Icon(icon, contentDescription = label) },
                    label = { Text(label, fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFF001B3E),
                        selectedTextColor = Color(0xFF191C20),
                        unselectedIconColor = Color(0xFF44474E),
                        unselectedTextColor = Color(0xFF44474E),
                        indicatorColor = Color(0xFFD6E3FF)
                    ),
                    modifier = Modifier.testTag("nav_tab_$tabId")
                )
            }
        }
    }
}

// 2. Onboarding / Welcome Screen (Screen 4)
@Composable
fun OnboardingScreen(viewModel: DeyonakViewModel) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF5E17EB), Color(0xFF1E0A3C))
                )
            )
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth()
        ) {
            // Gold Shield with Keyhole Lock
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(160.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.1f))
            ) {
                Icon(
                    imageVector = Icons.Default.Security,
                    contentDescription = "Shield",
                    tint = Color(0xFFFFD166),
                    modifier = Modifier.size(100.dp)
                )
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = "Lock",
                    tint = Color.White,
                    modifier = Modifier.size(36.dp)
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            Text(
                text = "أهلاً بك في تطبيق ديونك",
                color = Color.White,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "رفيقك المالي الأمين. إدارة كاملة للديون والموردين والعملاء، مع مزامنة سحابية وإشعارات واتساب.",
                color = Color.White.copy(alpha = 0.8f),
                fontSize = 16.sp,
                textAlign = TextAlign.Center,
                lineHeight = 24.sp,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(48.dp))

            Button(
                onClick = { viewModel.currentSubScreen.value = "login" },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFD166), contentColor = Color(0xFF1E0A3C)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("start_now_button")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text("ابدأ الاستخدام الآن", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null) // Arabic arrow points left
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedButton(
                onClick = { viewModel.currentSubScreen.value = "login" },
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                border = BorderStroke(1.dp, Color.White),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(Icons.Default.CloudSync, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("استرداد عبر جوجل", fontSize = 16.sp)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "نسخة آمنة مع تقارير احترافية. البديل الأول من 4.",
                color = Color.White.copy(alpha = 0.6f),
                fontSize = 12.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}

// 3. Dashboard Screen (Screen 5)
@Composable
fun DashboardScreen(viewModel: DeyonakViewModel) {
    val accounts by viewModel.accounts.collectAsState()
    val transactions by viewModel.transactions.collectAsState()
    val businessName by viewModel.businessName.collectAsState()
    val themeColor by viewModel.themePrimaryColor.collectAsState()
    val primaryColor = Color(themeColor)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            // Polished Dashboard Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(primaryColor.copy(alpha = 0.1f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = businessName.firstOrNull()?.toString() ?: "D",
                            color = primaryColor,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "أهلاً بك في",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = businessName,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
                
                Row {
                    IconButton(
                        onClick = { viewModel.showMessage("البحث الذكي قيد التفعيل") },
                        modifier = Modifier
                            .size(40.dp)
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f), CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(
                        onClick = { viewModel.showMessage("لا يوجد تنبيهات جديدة") },
                        modifier = Modifier
                            .size(40.dp)
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f), CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Notifications,
                            contentDescription = "Alerts",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        item {
            // Professional Polish Productivity Card / Hero Banner
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFD6E3FF)),
                border = BorderStroke(1.dp, Color(0xFFADC6FF))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Analytics,
                                contentDescription = null,
                                tint = Color(0xFF001B3E),
                                modifier = Modifier.size(32.dp)
                            )
                            Box(
                                modifier = Modifier
                                    .background(Color.White.copy(alpha = 0.5f), CircleShape)
                                    .padding(horizontal = 12.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "مباشر",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF001B3E)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "إنتاجية اليوم",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF001B3E)
                        )
                        Text(
                            text = "لقد أكملت ٨٥٪ من أهدافك الأسبوعية في ديونك.",
                            fontSize = 12.sp,
                            color = Color(0xFF001B3E).copy(alpha = 0.7f)
                        )
                    }
                    
                    // Progress Bar
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFADC6FF))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(0.85f)
                                .clip(CircleShape)
                                .background(Color(0xFF415F91))
                        )
                    }
                }
            }
        }

        item {
            // AI & Smart Tools Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                DashboardActionItem(
                    title = "مساعد ذكي",
                    icon = Icons.Default.AutoAwesome,
                    color = Color(0xFF6750A4),
                    modifier = Modifier.weight(1f),
                    onClick = { viewModel.currentTab.value = "smart_accounting" }
                )
                DashboardActionItem(
                    title = "مسح فاتورة",
                    icon = Icons.Default.QrCodeScanner,
                    color = Color(0xFF006C4C),
                    modifier = Modifier.weight(1f),
                    onClick = { viewModel.showMessage("ميزة مسح الفواتير قيد التطوير") }
                )
                DashboardActionItem(
                    title = "تصدير تقرير",
                    icon = Icons.Default.Description,
                    color = Color(0xFF415F91),
                    modifier = Modifier.weight(1f),
                    onClick = { viewModel.showMessage("سيتم تصدير تقرير PDF قريباً") }
                )
            }
        }

        item {
            // Date Selector
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = primaryColor.copy(alpha = 0.08f)),
                border = BorderStroke(1.dp, primaryColor.copy(alpha = 0.15f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.DateRange, contentDescription = "Date", tint = primaryColor)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "18 نوفمبر - 24 نوفمبر 2024",
                        fontWeight = FontWeight.Bold,
                        color = primaryColor,
                        fontSize = 13.sp
                    )
                }
            }
        }

        item {
            // Revenues Summary (ملخص الإيرادات)
            Text(text = "ملخص الإيرادات", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatCard(
                    title = "يومي",
                    value = "SAR 1,200.50",
                    isPositive = true,
                    indicator = "⬆",
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    title = "أسبوعي",
                    value = "SAR 8,450.75",
                    isPositive = null,
                    indicator = null,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    title = "شهري",
                    value = "SAR 32,100.00",
                    isPositive = null,
                    indicator = null,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            // Debts Summary (ملخص الديون)
            Text(text = "ملخص الديون", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val totalDebts = accounts.sumOf { it.initialBalance }
                val customersCount = accounts.filter { it.type == "customer" }.size
                val suppliersCount = accounts.filter { it.type == "supplier" }.size

                StatCard(
                    title = "إجمالي الديون",
                    value = "SAR $totalDebts",
                    isPositive = false,
                    indicator = null,
                    modifier = Modifier.weight(1.2f)
                )
                StatCard(
                    title = "العملاء ($customersCount)",
                    value = "SAR 12,500.00",
                    isPositive = true,
                    indicator = null,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    title = "الموردين ($suppliersCount)",
                    value = "SAR -4,500.00",
                    isPositive = false,
                    indicator = null,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            // Line chart and Progress Ring
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Card(
                    modifier = Modifier
                        .weight(1.5f)
                        .height(200.dp),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("المبيعات اليومية", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        SimpleLineChart(
                            points = listOf(10f, 25f, 40f, 35f, 60f, 85f, 110f),
                            color = primaryColor
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            listOf("الأحد", "الأثنين", "الثلاثاء", "الربيع", "الخميس", "الجمعة", "السبت").forEach {
                                Text(it, fontSize = 8.sp, color = Color.Gray)
                            }
                        }
                    }
                }

                Card(
                    modifier = Modifier
                        .weight(1f)
                        .height(200.dp),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text("تقدم التحصيل", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Spacer(modifier = Modifier.height(12.dp))
                        CircularCollectionProgress(percentage = 0.68f, color = Color(0xFF4EA8DE))
                    }
                }
            }
        }

        item {
            // Quick Actions
            Text(text = "إجراءات سريعة", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                QuickActionButton(
                    label = "إضافة عملية",
                    icon = Icons.Default.Add,
                    color = primaryColor,
                    onClick = { viewModel.currentTab.value = "quick_entry" }
                )
                QuickActionButton(
                    label = "إضافة مورد",
                    icon = Icons.Default.Business,
                    color = Color(0xFFE15A42),
                    onClick = {
                        viewModel.addAccountType.value = "supplier"
                        viewModel.currentSubScreen.value = "add_account"
                    }
                )
                QuickActionButton(
                    label = "إضافة عميل",
                    icon = Icons.Default.Person,
                    color = Color(0xFF4EA8DE),
                    onClick = {
                        viewModel.addAccountType.value = "customer"
                        viewModel.currentSubScreen.value = "add_account"
                    }
                )
                QuickActionButton(
                    label = "إرسال تذكير",
                    icon = Icons.AutoMirrored.Filled.Send,
                    color = Color(0xFF4E9F3D),
                    onClick = {
                        viewModel.currentTab.value = "settings"
                        viewModel.currentSubScreen.value = "messaging"
                    }
                )
            }
        }

        item {
            // Recent Transactions List
            Text(text = "آخر المعاملات", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(4.dp))
        }

        val displayTrx = transactions.take(4)
        if (displayTrx.isEmpty()) {
            item {
                EmptyStateView(
                    title = "لا توجد معاملات",
                    description = "لم تقم بإضافة أي معاملات بعد. ابدأ الآن بإضافة عمليات مالية.",
                    icon = Icons.Default.Receipt,
                    primaryColor = primaryColor
                )
            }
        } else {
            items(displayTrx) { tr ->
                TransactionRow(tr = tr, primaryColor = primaryColor, onDelete = {
                    viewModel.softDeleteTransaction(tr)
                })
            }
        }
    }
}

@Composable
fun StatCard(title: String, value: String, isPositive: Boolean?, indicator: String?, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, Color(0xFFE0E2EC)),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = title, fontSize = 11.sp, color = Color(0xFF44474E), fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = value,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isPositive == true) Color(0xFF4E9F3D) else if (isPositive == false) Color(0xFFE15A42) else Color(0xFF191C20)
                )
                if (indicator != null) {
                    Spacer(modifier = Modifier.width(2.dp))
                    Text(indicator, fontSize = 12.sp, color = Color(0xFF4E9F3D))
                }
            }
        }
    }
}

@Composable
fun QuickActionButton(label: String, icon: ImageVector, color: Color, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .width(80.dp)
            .clickable(onClick = onClick)
            .padding(4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(color.copy(alpha = 0.12f))
                .border(1.dp, color.copy(alpha = 0.25f), RoundedCornerShape(16.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = label, tint = color)
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            label,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            maxLines = 1,
            color = Color(0xFF191C20)
        )
    }
}

@Composable
fun TransactionRow(tr: Transaction, primaryColor: Color, onDelete: () -> Unit) {
    val isExpense = tr.amount < 0
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, Color(0xFFE0E2EC).copy(alpha = 0.6f)),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(
                            if (isExpense) Color(0xFFE15A42).copy(alpha = 0.12f)
                            else Color(0xFF4E9F3D).copy(alpha = 0.12f)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isExpense) Icons.Default.Cancel else Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = if (isExpense) Color(0xFFE15A42) else Color(0xFF4E9F3D)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(text = tr.description, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF191C20))
                    Text(text = "${tr.accountName} • ${tr.date}", fontSize = 12.sp, color = Color(0xFF44474E))
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "SAR ${tr.amount}",
                    fontWeight = FontWeight.Bold,
                    color = if (isExpense) Color(0xFFE15A42) else Color(0xFF4E9F3D),
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.width(8.dp))
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.LightGray, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

// Custom Line Chart rendering using Canvas
@Composable
fun SimpleLineChart(points: List<Float>, color: Color) {
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(110.dp)
    ) {
        val width = size.width
        val height = size.height
        val spacing = width / (points.size - 1)
        val maxVal = points.maxOrNull() ?: 1f
        val minVal = points.minOrNull() ?: 0f
        val range = if (maxVal - minVal == 0f) 1f else maxVal - minVal

        val path = Path()
        points.forEachIndexed { idx, value ->
            val x = idx * spacing
            val y = height - ((value - minVal) / range) * (height * 0.75f) - (height * 0.12f)
            if (idx == 0) {
                path.moveTo(x, y)
            } else {
                path.lineTo(x, y)
            }
        }

        // Under fill gradient
        val fillPath = Path().apply {
            addPath(path)
            lineTo(width, height)
            lineTo(0f, height)
            close()
        }
        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
                colors = listOf(color.copy(alpha = 0.3f), Color.Transparent)
            )
        )

        // Line
        drawPath(
            path = path,
            color = color,
            style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
        )

        // Points
        points.forEachIndexed { idx, value ->
            val x = idx * spacing
            val y = height - ((value - minVal) / range) * (height * 0.75f) - (height * 0.12f)
            drawCircle(
                color = Color.White,
                radius = 4.dp.toPx(),
                center = Offset(x, y)
            )
            drawCircle(
                color = color,
                radius = 2.dp.toPx(),
                center = Offset(x, y),
                style = Stroke(width = 1.5.dp.toPx())
            )
        }
    }
}

@Composable
fun CircularCollectionProgress(percentage: Float, color: Color) {
    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(100.dp)) {
        Canvas(modifier = Modifier.size(80.dp)) {
            drawArc(
                color = color.copy(alpha = 0.2f),
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round)
            )
            drawArc(
                color = color,
                startAngle = -90f,
                sweepAngle = 360f * percentage,
                useCenter = false,
                style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "${(percentage * 100).toInt()}%",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = color
            )
            Text(
                text = "Collected",
                style = MaterialTheme.typography.labelSmall,
                color = Color.Gray,
                fontSize = 9.sp
            )
        }
    }
}

// 4. Statements Screen (Screen 2)
@Composable
fun StatementsScreen(viewModel: DeyonakViewModel) {
    val filteredAccounts by viewModel.filteredAccounts.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val activeTab by viewModel.statementsTab.collectAsState()
    val selectedAccount by viewModel.selectedAccountForDetails.collectAsState()
    val primaryColor = Color(viewModel.themePrimaryColor.collectAsState().value)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        Text(
            text = "كشوف الحساب والقوائم",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        // Search text field
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { viewModel.searchQuery.value = it },
            placeholder = { Text("بحث في الحسابات...", fontSize = 14.sp) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = primaryColor,
                cursorColor = primaryColor
            )
        )

        // Custom filter tabs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val tabs = listOf(
                "all" to "الكل",
                "suppliers" to "الموردون",
                "customers" to "العملاء"
            )
            tabs.forEach { (tabId, label) ->
                val isSelected = activeTab == tabId
                Button(
                    onClick = { viewModel.statementsTab.value = tabId },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isSelected) primaryColor else MaterialTheme.colorScheme.surface,
                        contentColor = if (isSelected) Color.White else Color.Gray
                    ),
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    border = if (!isSelected) BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.5f)) else null
                ) {
                    Text(label, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }
        }

        // Export Actions
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = { /* Export PDF */ },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, primaryColor),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = primaryColor)
            ) {
                Icon(Icons.Default.PictureAsPdf, contentDescription = "PDF", modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("تصدير PDF", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
            OutlinedButton(
                onClick = { /* Export Excel */ },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, Color(0xFF4E9F3D)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF4E9F3D))
            ) {
                Icon(Icons.Default.TableView, contentDescription = "Excel", modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("تصدير Excel", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }

        // Main List of Statements
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f)
        ) {
            if (filteredAccounts.isEmpty()) {
                item {
                    EmptyStateView(
                        title = "لا توجد حسابات",
                        description = "لم يتم العثور على أي حسابات مطابقة لبحثك أو لم تقم بإضافة حسابات بعد.",
                        icon = Icons.Default.SearchOff,
                        primaryColor = primaryColor
                    )
                }
            } else {
                items(filteredAccounts) { acc ->
                    AccountRow(acc = acc, primaryColor = primaryColor, onClick = {
                        viewModel.selectedAccountForDetails.value = acc
                    })
                }
            }
        }

        // Details dialog if an account is selected (Screen 2 popup)
        if (selectedAccount != null) {
            AccountDetailsPopup(viewModel, selectedAccount!!, primaryColor)
        }
    }
}

@Composable
fun AccountRow(acc: Account, primaryColor: Color, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(if (acc.type == "supplier") Color(0xFFE15A42) else Color(0xFF4EA8DE))
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "${if (acc.type == "supplier") "مورد" else "عميل"} - ${acc.name}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }
                Text(text = "مبالة الحساب", fontSize = 12.sp, color = Color.Gray)
            }

            Text(
                text = "${acc.initialBalance} ر.س",
                fontWeight = FontWeight.Bold,
                color = if (acc.initialBalance < 0) Color(0xFFE15A42) else Color(0xFF4E9F3D),
                fontSize = 16.sp
            )
        }
    }
}

@Composable
fun AccountDetailsPopup(viewModel: DeyonakViewModel, acc: Account, primaryColor: Color) {
    val trxs by viewModel.activeAccountTransactions.collectAsState()

    Dialog(onDismissRequest = { viewModel.selectedAccountForDetails.value = null }) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "تفاصيل الحساب: ${acc.name}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                    Row {
                        IconButton(onClick = { /* Share QR Code */ }, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Default.QrCode, contentDescription = "QR Code", tint = primaryColor)
                        }
                        IconButton(onClick = { /* Share details */ }, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Default.Share, contentDescription = "Share", tint = primaryColor)
                        }
                    }
                }

                // Modern table headers
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(primaryColor.copy(alpha = 0.05f))
                        .padding(vertical = 12.dp, horizontal = 8.dp)
                ) {
                    Text("التاريخ", modifier = Modifier.weight(1.2f), fontWeight = FontWeight.Bold, fontSize = 12.sp, color = primaryColor)
                    Text("البيان", modifier = Modifier.weight(2f), fontWeight = FontWeight.Bold, fontSize = 12.sp, color = primaryColor)
                    Text("مدين", modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color(0xFFE15A42), textAlign = TextAlign.Center)
                    Text("دائن", modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color(0xFF4E9F3D), textAlign = TextAlign.Center)
                    Text("الرصيد", modifier = Modifier.weight(1.3f), fontWeight = FontWeight.Bold, fontSize = 12.sp, color = primaryColor, textAlign = TextAlign.End)
                }

                HorizontalDivider()

                if (trxs.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.History, contentDescription = null, tint = Color.LightGray, modifier = Modifier.size(48.dp))
                            Text(
                                "لا توجد قيود مسجلة لهذا الحساب حالياً.",
                                textAlign = TextAlign.Center,
                                fontSize = 13.sp,
                                color = Color.Gray,
                                modifier = Modifier.padding(top = 8.dp)
                            )
                        }
                    }
                } else {
                    var runningBalance = 0.0 // In a real app, this should consider the initial balance
                    trxs.forEach { tr ->
                        val debit = if (tr.amount < 0) -tr.amount else 0.0
                        val credit = if (tr.amount >= 0) tr.amount else 0.0
                        runningBalance += (credit - debit)
                        
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 10.dp, horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(tr.date.split(" ").firstOrNull() ?: tr.date, modifier = Modifier.weight(1.2f), fontSize = 11.sp, color = Color.Gray)
                            Text(tr.description, modifier = Modifier.weight(2f), fontSize = 12.sp, fontWeight = FontWeight.Medium)
                            Text(if (debit > 0) String.format("%.0f", debit) else "-", modifier = Modifier.weight(1f), fontSize = 11.sp, color = Color(0xFFE15A42), textAlign = TextAlign.Center)
                            Text(if (credit > 0) String.format("%.0f", credit) else "-", modifier = Modifier.weight(1f), fontSize = 11.sp, color = Color(0xFF4E9F3D), textAlign = TextAlign.Center)
                            Text(String.format("%.0f", runningBalance), modifier = Modifier.weight(1.3f), fontSize = 12.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.End)
                        }
                        HorizontalDivider(color = Color.LightGray.copy(alpha = 0.2f), modifier = Modifier.padding(horizontal = 8.dp))
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Summary Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = primaryColor.copy(alpha = 0.05f)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("الرصيد النهائي:", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(
                                "${acc.initialBalance} ر.س",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 16.sp,
                                color = if (acc.initialBalance < 0) Color(0xFFE15A42) else Color(0xFF4E9F3D)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Actions buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {},
                        colors = ButtonDefaults.buttonColors(containerColor = primaryColor),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.weight(1.2f)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("تصدير PDF", fontSize = 11.sp)
                        }
                    }
                    Button(
                        onClick = {},
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4EA8DE)),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Print, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("طباعة", fontSize = 11.sp)
                        }
                    }
                    Button(
                        onClick = { viewModel.selectedAccountForDetails.value = null },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Gray),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("إغلاق", fontSize = 11.sp)
                    }
                }
            }
        }
    }
}

// 5. Quick Entry Screen (Screen 3)
@Composable
fun QuickEntryScreen(viewModel: DeyonakViewModel) {
    val transactions by viewModel.transactions.collectAsState()
    val accounts by viewModel.accounts.collectAsState()
    val primaryColor = Color(viewModel.themePrimaryColor.collectAsState().value)

    var showAddDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "ملخص الإدخال السريع",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "الإجمالي الحالي: 1,250,000 د.إ",
                    fontSize = 13.sp,
                    color = primaryColor,
                    fontWeight = FontWeight.Bold
                )
            }

            Button(
                onClick = { showAddDialog = true },
                colors = ButtonDefaults.buttonColors(containerColor = primaryColor),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(4.dp))
                Text("إدخال جديد", fontSize = 13.sp)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Main wide horizontal grid/table
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Box(modifier = Modifier.fillMaxSize().horizontalScroll(rememberScrollState())) {
                Column(modifier = Modifier.fillMaxHeight()) {
                    // Headers
                    Row(
                        modifier = Modifier
                            .background(primaryColor.copy(alpha = 0.1f))
                            .padding(12.dp)
                    ) {
                        val headers = listOf("التاريخ", "الحساب", "الوصف/التفاصيل", "الكمية", "سعر الوحدة", "الإجمالي")
                        val widths = listOf(100.dp, 120.dp, 180.dp, 60.dp, 90.dp, 100.dp)
                        headers.forEachIndexed { i, h ->
                            Text(
                                h,
                                width = widths[i],
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    // Rows
                    LazyColumn(modifier = Modifier.weight(1f)) {
                        if (transactions.isEmpty()) {
                            item {
                                EmptyStateView(
                                    title = "لا توجد معاملات مسجلة",
                                    description = "لم يتم تسجيل أي عمليات حتى الآن. استخدم زر إضافة أعلاه لتسجيل قيد جديد.",
                                    icon = Icons.Default.Receipt,
                                    primaryColor = primaryColor
                                )
                            }
                        } else {
                            items(transactions) { tr ->
                                Column {
                                    Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    val widths = listOf(100.dp, 120.dp, 180.dp, 60.dp, 90.dp, 100.dp)
                                    val values = listOf(
                                        tr.date,
                                        tr.accountName,
                                        tr.description,
                                        tr.quantity.toString(),
                                        "${tr.unitPrice} ر.س",
                                        "${tr.amount} ر.س"
                                    )
                                    values.forEachIndexed { i, v ->
                                        Text(
                                            v,
                                            width = widths[i],
                                            fontSize = 12.sp,
                                            textAlign = TextAlign.Center,
                                            fontWeight = if (i == 5) FontWeight.Bold else FontWeight.Normal,
                                            color = if (i == 5) {
                                                if (tr.amount < 0) Color(0xFFE15A42) else Color(0xFF4E9F3D)
                                            } else MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                                HorizontalDivider(color = Color.LightGray.copy(alpha = 0.5f))
                            }
                        }
                        } // Close else block
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        QuickAddTransactionDialog(
            accounts = accounts,
            onDismiss = { showAddDialog = false },
            onSave = { accName, accType, desc, amt, q, p, ext ->
                viewModel.addQuickTransaction(accName, accType, desc, amt, q, p, ext)
                showAddDialog = false
            },
            primaryColor = primaryColor
        )
    }
}

// Simple text extension for clean grid widths
@Composable
fun Text(text: String, width: androidx.compose.ui.unit.Dp, fontWeight: FontWeight = FontWeight.Normal, fontSize: androidx.compose.ui.unit.TextUnit = 12.sp, textAlign: TextAlign = TextAlign.Center, color: Color = MaterialTheme.colorScheme.onSurface) {
    Text(
        text = text,
        modifier = Modifier.width(width),
        fontWeight = fontWeight,
        fontSize = fontSize,
        textAlign = textAlign,
        color = color
    )
}

@Composable
fun QuickAddTransactionDialog(
    accounts: List<Account>,
    onDismiss: () -> Unit,
    onSave: (String, String, String, Double, Int, Double, Double) -> Unit,
    primaryColor: Color
) {
    var accName by remember { mutableStateOf("") }
    var accType by remember { mutableStateOf("customer") } // customer or supplier
    var desc by remember { mutableStateOf("") }
    var amountStr by remember { mutableStateOf("") }
    var qtyStr by remember { mutableStateOf("1") }
    var priceStr by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.padding(8.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("إدخال معاملة سريعة", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

                OutlinedTextField(
                    value = accName,
                    onValueChange = { accName = it },
                    label = { Text("اسم الحساب / العميل", fontSize = 11.sp) },
                    modifier = Modifier.fillMaxWidth()
                )

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { accType = "customer" },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (accType == "customer") primaryColor else Color.LightGray
                        ),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("عميل")
                    }
                    Button(
                        onClick = { accType = "supplier" },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (accType == "supplier") primaryColor else Color.LightGray
                        ),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("مورد")
                    }
                }

                OutlinedTextField(
                    value = desc,
                    onValueChange = { desc = it },
                    label = { Text("الوصف / التفاصيل", fontSize = 11.sp) },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = priceStr,
                    onValueChange = { priceStr = it },
                    label = { Text("سعر الوحدة", fontSize = 11.sp) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = qtyStr,
                    onValueChange = { qtyStr = it },
                    label = { Text("الكمية", fontSize = 11.sp) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = amountStr,
                    onValueChange = { amountStr = it },
                    label = { Text("المبلغ الإجمالي (سالب للديون المدفوعة)", fontSize = 11.sp) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            val price = priceStr.toDoubleOrNull() ?: 0.0
                            val qty = qtyStr.toIntOrNull() ?: 1
                            val amt = amountStr.toDoubleOrNull() ?: (price * qty)
                            onSave(accName, accType, desc, amt, qty, price, 0.0)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = primaryColor),
                        modifier = Modifier.weight(1.3f)
                    ) {
                        Icon(Icons.Default.Save, contentDescription = null)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("حفظ المعاملة")
                    }

                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("إلغاء")
                    }
                }
            }
        }
    }
}

// 6. Smart Accounting Screen (Screen 6)
@Composable
fun SmartAccountingScreen(viewModel: DeyonakViewModel) {
    val primaryColor = Color(viewModel.themePrimaryColor.collectAsState().value)
    var activeMode by remember { mutableStateOf("chat") } // "chat" or "invoice"
    val messages by viewModel.chatMessages.collectAsState()
    var inputText by remember { mutableStateOf("") }
    val isVoiceSearchActive by viewModel.isVoiceSearchActive.collectAsState()

    if (activeMode == "chat") {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(primaryColor)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = Color.White)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("مساعد ديونك الذكي", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text("الذكاء الاصطناعي للمحاسبة السريعة", color = Color.White.copy(alpha = 0.8f), fontSize = 11.sp)
                    }
                }

                Button(
                    onClick = { activeMode = "invoice" },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.25f)),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    modifier = Modifier.testTag("show_invoice_btn")
                ) {
                    Icon(Icons.AutoMirrored.Filled.ReceiptLong, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("عرض الفاتورة", color = Color.White, fontSize = 11.sp)
                }
            }

            // Messages List
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(vertical = 16.dp)
            ) {
                items(messages) { msg ->
                    val isUser = msg.sender == "user"
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start,
                        verticalAlignment = Alignment.Top
                    ) {
                        if (!isUser) {
                            // Bot avatar
                            AsyncImage(
                                model = "https://lh3.googleusercontent.com/aida/AP1WRLu7ps8KY80BZgHz-zocBhz-2aga1WLUHNP5s8xnnLg9_Zs_fMEkgdwM_UGjLb4ptAPHsEdkQQ7nwrklFKVqQORaZYUICatFTfLY0pZcU0IqY1x2M6Scfi_ZrBrylpPiwXuFa3Ls2nB_UDAMJp2GmwZjseee2l6E_yQnuEJNhWaD2n2noDDUuquiVwiuEH9VTrYXar1RS-60Y-fKw0AGC5c-U_pX6iG5PwHcHvm8oVUQ-3YJLekLxgkGH3bH",
                                contentDescription = "Bot",
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(primaryColor.copy(alpha = 0.1f)),
                                contentScale = ContentScale.Crop
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                        }

                        // Message Box
                        Card(
                            shape = RoundedCornerShape(
                                topStart = if (isUser) 16.dp else 4.dp,
                                topEnd = if (isUser) 4.dp else 16.dp,
                                bottomStart = 16.dp,
                                bottomEnd = 16.dp
                            ),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isUser) primaryColor else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
                            ),
                            modifier = Modifier
                                .widthIn(max = 280.dp)
                                .testTag(if (isUser) "user_message_card" else "bot_message_card")
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = msg.text,
                                    color = if (isUser) Color.White else MaterialTheme.colorScheme.onSurface,
                                    fontSize = 14.sp,
                                    lineHeight = 20.sp
                                )

                                // Render parsed transaction card if available
                                msg.parsedTransaction?.let { trans ->
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Card(
                                        shape = RoundedCornerShape(10.dp),
                                        colors = CardDefaults.cardColors(
                                            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f)
                                        ),
                                        border = BorderStroke(1.dp, primaryColor.copy(alpha = 0.3f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(10.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = if (trans.type == "debt") "إضافة دين (Debit)" else "إضافة سداد (Credit)",
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (trans.type == "debt") Color(0xFFE15A42) else Color(0xFF4E9F3D),
                                                    fontSize = 12.sp
                                                )
                                                Icon(
                                                    imageVector = if (trans.type == "debt") Icons.AutoMirrored.Filled.TrendingDown else Icons.AutoMirrored.Filled.TrendingUp,
                                                    contentDescription = null,
                                                    tint = if (trans.type == "debt") Color(0xFFE15A42) else Color(0xFF4E9F3D),
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                            HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))
                                            Text("الحساب: ${trans.accountName}", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                            Text("المبلغ: ${trans.amount} ر.س", fontSize = 12.sp, color = primaryColor, fontWeight = FontWeight.Bold)
                                            if (trans.details.isNotEmpty()) {
                                                Text("البيان: ${trans.details}", fontSize = 11.sp, color = Color.Gray)
                                            }
                                            Spacer(modifier = Modifier.height(8.dp))

                                            Button(
                                                onClick = {
                                                    viewModel.saveParsedTransaction(trans)
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4E9F3D)),
                                                shape = RoundedCornerShape(8.dp),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(36.dp)
                                                    .testTag("save_parsed_transaction_btn"),
                                                contentPadding = PaddingValues(0.dp)
                                            ) {
                                                Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("تأكيد وحفظ القيد", color = Color.White, fontSize = 11.sp)
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        if (isUser) {
                            Spacer(modifier = Modifier.width(8.dp))
                            // User default avatar
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(primaryColor.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Person, contentDescription = "User", tint = primaryColor, modifier = Modifier.size(20.dp))
                            }
                        }
                    }
                }
            }

            // Quick suggestion chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val suggestions = listOf(
                    "أضف دين بقيمة 1500 لأحمد",
                    "من عليه أكبر دين حالياً؟",
                    "استيراد قيد من صورة فاتورة",
                    "أرسل تذكير واتساب لجميع المتأخرين"
                )
                suggestions.forEach { suggest ->
                    SuggestionChip(
                        onClick = {
                            viewModel.sendChatMessage(suggest)
                        },
                        label = { Text(suggest, fontSize = 12.sp) },
                        modifier = Modifier.testTag("suggestion_chip_${suggest.take(5)}")
                    )
                }
            }

            // Footer Input Box
            Card(
                shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Tools: Microphone, Image, Document
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        IconButton(
                            onClick = { viewModel.isVoiceSearchActive.value = true },
                            modifier = Modifier
                                .background(Color.LightGray.copy(alpha = 0.3f), CircleShape)
                                .size(44.dp)
                                .testTag("voice_command_btn")
                        ) {
                            Icon(Icons.Default.Mic, contentDescription = "Voice Input", tint = primaryColor)
                        }
                        IconButton(
                            onClick = { /* Simulate picking an image */ },
                            modifier = Modifier
                                .background(Color.LightGray.copy(alpha = 0.3f), CircleShape)
                                .size(44.dp)
                        ) {
                            Icon(Icons.Default.Image, contentDescription = "Upload Image", tint = primaryColor)
                        }
                        IconButton(
                            onClick = { /* Simulate picking a document */ },
                            modifier = Modifier
                                .background(Color.LightGray.copy(alpha = 0.3f), CircleShape)
                                .size(44.dp)
                        ) {
                            Icon(Icons.Default.Description, contentDescription = "Upload Document", tint = primaryColor)
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    // TextField Input
                    OutlinedTextField(
                        value = inputText,
                        onValueChange = { inputText = it },
                        placeholder = { Text("أدخل معاملة مثل 'سدد لي أحمد ٥٠٠ ريال'...", fontSize = 13.sp) },
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("chat_input_text"),
                        maxLines = 2,
                        trailingIcon = {
                            if (inputText.isNotEmpty()) {
                                IconButton(
                                    onClick = {
                                        viewModel.sendChatMessage(inputText)
                                        inputText = ""
                                    }
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send", tint = primaryColor)
                                }
                            }
                        }
                    )
                }
            }
        }
    } else {
        // Invoice View Mode (retaining full styled pre-existing invoice template!)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "فاتورة المحاسبة الذكية",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Button(
                    onClick = { activeMode = "chat" },
                    colors = ButtonDefaults.buttonColors(containerColor = primaryColor),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("العودة للمساعد", color = Color.White, fontSize = 12.sp)
                }
            }

            // Custom stylized invoice paper sheet
            Card(
                shape = RoundedCornerShape(8.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .padding(20.dp)
                        .fillMaxWidth()
                ) {
                    // Compass Logo & Smart Accounting header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "المحاسبة",
                                fontSize = 20.sp,
                                color = Color(0xFF1D5C96),
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "الذكية",
                                fontSize = 24.sp,
                                color = Color(0xFF4EA8DE),
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Icon(
                            Icons.Default.Navigation,
                            contentDescription = "Compass",
                            tint = Color(0xFF1D5C96),
                            modifier = Modifier.size(48.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp), color = Color(0xFF1D5C96), thickness = 2.dp)

                    Spacer(modifier = Modifier.height(16.dp))

                    // Invoice metadata
                    Text("الفاتورة لـ: ${viewModel.businessName.collectAsState().value}", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text("رقم العميل: ١٢٣٤٥", color = Color.Gray, fontSize = 13.sp)
                    Text("التاريخ: ١٠ مارس ٢٠٢٤", color = Color.Gray, fontSize = 13.sp)

                    Spacer(modifier = Modifier.height(16.dp))

                    // Details table
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF1D5C96).copy(alpha = 0.1f))
                            .padding(8.dp)
                    ) {
                        Text("البيان", modifier = Modifier.weight(2.2f), fontWeight = FontWeight.Bold, fontSize = 12.sp, textAlign = TextAlign.Right)
                        Text("الكمية", modifier = Modifier.weight(0.8f), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Text("سعر الوحدة", modifier = Modifier.weight(1.2f), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Text("الإجمالي", modifier = Modifier.weight(1.2f), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }

                    InvoiceRow("خدمة استشارة مالية", 1, "٥٠٠٠ ر.س", "٥٠٠٠ ر.س")
                    InvoiceRow("تطوير نظام محاسبي", 2, "٢٥٠٠ ر.س", "٥٠٠٠ ر.س")

                    Spacer(modifier = Modifier.height(16.dp))

                    // Black Total Badge
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.Black),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("المبلغ الإجمالي", color = Color.White.copy(alpha = 0.7f), fontSize = 14.sp)
                            Text("١٠,٠٠٠ ر.س", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // QR code & Address block
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1.5f)) {
                            Text("العنوان: ${viewModel.businessAddress.collectAsState().value}", fontSize = 12.sp, color = Color.Gray)
                            Text("هاتف: ${viewModel.businessPhone.collectAsState().value}", fontSize = 12.sp, color = Color.Gray)
                        }
                        Icon(
                            Icons.Default.QrCode2,
                            contentDescription = "QR Code",
                            tint = Color.Black,
                            modifier = Modifier.size(60.dp)
                        )
                    }
                }
            }

            // Invoice Actions
            Button(
                onClick = {},
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1D5C96)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Icon(Icons.Default.Share, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("مشاركة عبر واتساب")
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {},
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4EA8DE)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                ) {
                    Icon(Icons.Default.Print, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("طباعة بلوتوث", fontSize = 11.sp)
                }

                Button(
                    onClick = {},
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4E9F3D)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                ) {
                    Icon(Icons.Default.Download, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("تحميل PDF", fontSize = 11.sp)
                }
            }
        }
    }

    // Sound wave dynamic voice recognition overlay modal sheet (Screen 8 / Screen 1)
    if (isVoiceSearchActive) {
        Dialog(onDismissRequest = { viewModel.isVoiceSearchActive.value = false }) {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { viewModel.isVoiceSearchActive.value = false }) {
                            Icon(Icons.Default.Close, contentDescription = "Close")
                        }
                        Text("البحث الصوتي الذكي", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Spacer(modifier = Modifier.size(44.dp))
                    }

                    Spacer(modifier = Modifier.height(32.dp))

                    // Pulse ring with Microphone (Screen 8 dynamic wave)
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.size(120.dp)
                    ) {
                        // Ambient breathing glow
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                                .background(primaryColor.copy(alpha = 0.15f))
                        )
                        Box(
                            modifier = Modifier
                                .size(90.dp)
                                .clip(CircleShape)
                                .background(primaryColor.copy(alpha = 0.3f))
                        )
                        IconButton(
                            onClick = {
                                // Simulate spoken input parsing
                                viewModel.isVoiceSearchActive.value = false
                                viewModel.sendChatMessage("أضف دين بقيمة ٥٠٠٠ ريال لأحمد المقحم لشراء سكر")
                            },
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(primaryColor)
                        ) {
                            Icon(Icons.Default.Mic, contentDescription = "Listening", tint = Color.White, modifier = Modifier.size(32.dp))
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Text(
                        text = "جاري الاستماع... تحدث الآن",
                        color = primaryColor,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "مثال: 'أضف دين بقيمة خمسة آلاف ريال لأحمد لشراء سكر'",
                        color = Color.Gray,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    // Beautiful wave lines representation using Row of thin rectangles
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.height(40.dp)
                    ) {
                        val barHeights = listOf(12, 28, 16, 36, 20, 32, 14, 24, 18, 30)
                        barHeights.forEach { height ->
                            Box(
                                modifier = Modifier
                                    .width(4.dp)
                                    .height(height.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(primaryColor)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun InvoiceRow(name: String, qty: Int, unit: String, total: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp)
    ) {
        Text(name, modifier = Modifier.weight(2.2f), fontSize = 12.sp, textAlign = TextAlign.Right)
        Text(qty.toString(), modifier = Modifier.weight(0.8f), fontSize = 12.sp)
        Text(unit, modifier = Modifier.weight(1.2f), fontSize = 12.sp)
        Text(total, modifier = Modifier.weight(1.2f), fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
    HorizontalDivider(color = Color.LightGray.copy(alpha = 0.3f))
}

// 7. Settings Master Hub & Subscreens (Screens 1, 7, 8, 9, 10, 11, 13)
@Composable
fun SettingsScreen(viewModel: DeyonakViewModel) {
    val subScreen by viewModel.currentSubScreen.collectAsState()

    AnimatedContent(targetState = subScreen, label = "SettingsNav") { screen ->
        when (screen) {
            "currencies" -> MultiCurrencySettingsScreen(viewModel)
            "security" -> SecuritySettingsScreen(viewModel)
            "messaging" -> MessagingSettingsScreen(viewModel)
            "backup" -> BackupSettingsScreen(viewModel)
            "billing" -> BillingScreen(viewModel)
            "recycle_bin" -> RecycleBinScreen(viewModel)
            "business_profile" -> BusinessProfileScreen(viewModel)
            "theme_customization" -> ThemeCustomizationScreen(viewModel)
            "about_app" -> AboutAppScreen(viewModel)
            "help_support" -> HelpSupportScreen(viewModel)
            "account_stats" -> AccountStatsScreen(viewModel)
            "activity_log" -> ActivityLogScreen(viewModel)
            else -> SettingsHubScreen(viewModel)
        }
    }
}

// Screen 1: Master Settings Hub Screen
@Composable
fun SettingsHubScreen(viewModel: DeyonakViewModel) {
    val themeIsDark by viewModel.themeIsDark.collectAsState()
    val themeColor by viewModel.themePrimaryColor.collectAsState()
    val primaryColor = Color(themeColor)

    val clientWhatsAppReminder by viewModel.customerReminderWhatsApp.collectAsState()
    val supplierSmsAlert by viewModel.supplierAlertSMS.collectAsState()
    val securityPinEnabled by viewModel.isPinActive.collectAsState()
    val faceIdEnabled by viewModel.unlockWithBiometric.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "الإعدادات ومزامنة النسخ الاحتياطي",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                IconButton(onClick = {}) { Icon(Icons.Default.Settings, contentDescription = null, tint = primaryColor) }
            }
        }

        // Premium Subscriptions banner
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF5E17EB)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { viewModel.currentSubScreen.value = "billing" }
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1.5f)) {
                        Text(
                            "اشتراك بريميوم: دمج المدفوعات الإلكترونية (Variant 4 of 4)",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                        Text("اضغط هنا لتفعيل الدفع والترقية للمزايا الاحترافية", color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
                    }
                    Icon(
                        Icons.Default.Star,
                        contentDescription = "Premium",
                        tint = Color(0xFFFFD166),
                        modifier = Modifier.size(36.dp)
                    )
                }
            }
        }

        // Section: Business profile (Screen 2)
        item {
            SettingsCategoryHeader("ملف الأعمال")
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.clickable { viewModel.currentSubScreen.value = "business_profile" }.testTag("business_profile_card")
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Business, contentDescription = null, tint = primaryColor)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("ملف النشاط والهوية التجارية", fontWeight = FontWeight.Bold)
                        }
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = Color.Gray)
                    }
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                    SettingsTextRow("اسم النشاط", viewModel.businessName.collectAsState().value)
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                    SettingsTextRow("رقم الهاتف", viewModel.businessPhone.collectAsState().value)
                }
            }
        }

        // Section: WhatsApp / SMS Notifications triggers
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SettingsCategoryHeader("إشعارات الواتساب/الرسائل القصيرة")
                TextButton(onClick = { viewModel.currentSubScreen.value = "messaging" }) {
                    Text("تعديل القوالب", color = primaryColor, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column {
                    SettingsSwitchRow(
                        title = "تذكير العملاء",
                        description = "إرسال رسائل تذكير تلقائية للعملاء عبر الواتساب",
                        icon = Icons.AutoMirrored.Filled.Chat,
                        checked = clientWhatsAppReminder,
                        onCheckedChange = { viewModel.customerReminderWhatsApp.value = it }
                    )
                    HorizontalDivider()
                    SettingsSwitchRow(
                        title = "تنبيه الموردين",
                        description = "تنبيه الموردين تلقائياً عند إضافة قيود سداد جديدة",
                        icon = Icons.Default.Sms,
                        checked = supplierSmsAlert,
                        onCheckedChange = { viewModel.supplierAlertSMS.value = it }
                    )
                }
            }
        }

        // Section: Security PIN
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SettingsCategoryHeader("الحماية والأمان")
                TextButton(onClick = { viewModel.currentSubScreen.value = "security" }) {
                    Text("إعداد رمز PIN", color = primaryColor, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column {
                    SettingsSwitchRow(
                        title = "رمز المرور (PIN)",
                        description = "قفل التطبيق برمز حماية سري",
                        icon = Icons.Default.Lock,
                        checked = securityPinEnabled,
                        onCheckedChange = { viewModel.isPinActive.value = it }
                    )
                    HorizontalDivider()
                    SettingsSwitchRow(
                        title = "الدخول بالبصمة/الوجه",
                        description = "تفعيل المصادقة البيومترية لتسجيل الدخول السريع",
                        icon = Icons.Default.Fingerprint,
                        checked = faceIdEnabled,
                        onCheckedChange = { viewModel.unlockWithBiometric.value = it }
                    )
                }
            }
        }

        // Section: Style and Color customization (Screen 6)
        item {
            SettingsCategoryHeader("تخصيص المظهر")
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.clickable { viewModel.currentSubScreen.value = "theme_customization" }.testTag("theme_customization_card")
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    SettingsSwitchRow(
                        title = "الوضع الليلي",
                        description = "تبديل المظهر العام للتطبيق إلى اللون الداكن",
                        icon = Icons.Default.BrightnessMedium,
                        checked = themeIsDark,
                        onCheckedChange = { viewModel.themeIsDark.value = it }
                    )

                    HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Palette, contentDescription = null, tint = primaryColor, modifier = Modifier.size(28.dp))
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text("تخصيص الألوان والخطوط", fontWeight = FontWeight.Bold)
                                Text("تعديل اللون الأساسي ونمط خط العرض المفضل", fontSize = 12.sp, color = Color.Gray)
                            }
                        }
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = Color.Gray)
                    }
                }
            }
        }

        // Section: Backup & Sync menu entry
        item {
            SettingsCategoryHeader("النسخ الاحتياطي والمزامنة")
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.currentSubScreen.value = "backup" }
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.CloudSync, contentDescription = null, tint = primaryColor, modifier = Modifier.size(28.dp))
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text("مزامنة Google Drive", fontWeight = FontWeight.Bold)
                                Text("آخر نسخ احتياطي: اليوم ١٠:٣٠ صباحاً", fontSize = 12.sp, color = Color.Gray)
                            }
                        }
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = Color.Gray)
                    }
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.currentSubScreen.value = "activity_log" }
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.History, contentDescription = null, tint = primaryColor, modifier = Modifier.size(28.dp))
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text("سجل النشاط", fontWeight = FontWeight.Bold)
                                Text("عرض العمليات الأخيرة في التطبيق", fontSize = 12.sp, color = Color.Gray)
                            }
                        }
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = Color.Gray)
                    }
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.currentSubScreen.value = "recycle_bin" }
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.DeleteSweep, contentDescription = null, tint = primaryColor, modifier = Modifier.size(28.dp))
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text("سلة المحذوفات", fontWeight = FontWeight.Bold)
                                Text("استعادة العناصر المحذوفة", fontSize = 12.sp, color = Color.Gray)
                            }
                        }
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = Color.Gray)
                    }
                }
            }
        }

        // Multi currency setup navigation
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.clickable { viewModel.currentSubScreen.value = "currencies" }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CurrencyExchange, contentDescription = null, tint = primaryColor, modifier = Modifier.size(28.dp))
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("إعدادات العملات المتعددة", fontWeight = FontWeight.Bold)
                            Text("إدارة أسعار الصرف وتحويل العملات تلقائياً", fontSize = 12.sp, color = Color.Gray)
                        }
                    }
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = Color.Gray)
                }
            }
        }

        // Section: Recycle Bin (Screen 8)
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.clickable { viewModel.currentSubScreen.value = "recycle_bin" }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.DeleteSweep, contentDescription = null, tint = Color(0xFFE15A42), modifier = Modifier.size(28.dp))
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("المحذوفات واستعادة البيانات", fontWeight = FontWeight.Bold)
                            Text("استرجع الفواتير والحسابات المحذوفة مؤخراً", fontSize = 12.sp, color = Color.Gray)
                        }
                    }
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = Color.Gray)
                }
            }
        }

        // Section: Account Statistics (Screen 10)
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.clickable { viewModel.currentSubScreen.value = "account_stats" }.testTag("account_stats_card")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.BarChart, contentDescription = null, tint = primaryColor, modifier = Modifier.size(28.dp))
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("إحصائيات الحسابات الأكثر نشاطاً", fontWeight = FontWeight.Bold)
                            Text("أفضل العملاء والموردين وأحجام التعاملات", fontSize = 12.sp, color = Color.Gray)
                        }
                    }
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = Color.Gray)
                }
            }
        }

        // Section: Help & Direct Support (Screen 9)
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.clickable { viewModel.currentSubScreen.value = "help_support" }.testTag("help_support_card")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.AutoMirrored.Filled.HelpCenter, contentDescription = null, tint = primaryColor, modifier = Modifier.size(28.dp))
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("المساعدة والدعم المباشر", fontWeight = FontWeight.Bold)
                            Text("تواصل معنا مباشرة واقرأ الأسئلة الشائعة", fontSize = 12.sp, color = Color.Gray)
                        }
                    }
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = Color.Gray)
                }
            }
        }

        // Section: About App (Screen 7)
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.clickable { viewModel.currentSubScreen.value = "about_app" }.testTag("about_app_card")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Info, contentDescription = null, tint = primaryColor, modifier = Modifier.size(28.dp))
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("عن التطبيق والشركة", fontWeight = FontWeight.Bold)
                            Text("شروط الخدمة، سياسة الخصوصية، والإصدار", fontSize = 12.sp, color = Color.Gray)
                        }
                    }
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = Color.Gray)
                }
            }
        }

        // Log out of the account (Screen 3 link back)
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, Color(0xFFE15A42).copy(alpha = 0.5f)),
                modifier = Modifier.clickable { viewModel.currentSubScreen.value = "login" }.testTag("logout_card")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null, tint = Color(0xFFE15A42), modifier = Modifier.size(28.dp))
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("تسجيل الخروج", fontWeight = FontWeight.Bold, color = Color(0xFFE15A42))
                            Text("الخروج من الحساب الحالي والعودة لصفحة الدخول", fontSize = 12.sp, color = Color.Gray)
                        }
                    }
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = Color.Gray)
                }
            }
        }

        // Onboarding Reset back to Welcome Screen
        item {
            Button(
                onClick = { viewModel.currentSubScreen.value = "onboarding" },
                colors = ButtonDefaults.buttonColors(containerColor = Color.LightGray.copy(alpha = 0.5f), contentColor = Color.DarkGray),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("إعادة عرض شاشة الترحيب والتعليمات", fontSize = 13.sp)
            }
        }
    }
}

@Composable
fun SettingsCategoryHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(top = 12.dp)
    )
}

@Composable
fun SettingsTextRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp, horizontal = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = Color.Gray)
        Text(value, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun SettingsSwitchRow(title: String, description: String, icon: ImageVector, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(modifier = Modifier.weight(1.5f), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text(description, fontSize = 11.sp, color = Color.Gray, lineHeight = 16.sp)
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag("switch_${title.replace(" ", "_")}")
        )
    }
}

// Screen 13: Firebase cloud backup detailed screen
@Composable
fun BackupSettingsScreen(viewModel: DeyonakViewModel) {
    val primaryColor = Color(viewModel.themePrimaryColor.collectAsState().value)
    
    val projectId by viewModel.firestoreProjectId.collectAsState()
    val apiKey by viewModel.firestoreApiKey.collectAsState()
    val appId by viewModel.firestoreAppId.collectAsState()
    val isSyncing by viewModel.firestoreSyncing.collectAsState()
    val syncStatus by viewModel.firestoreSyncStatus.collectAsState()
    val lastSyncTime by viewModel.firestoreLastSyncTime.collectAsState()
    val autoSync by viewModel.firestoreAutoSync.collectAsState()
    val phone by viewModel.businessPhone.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { viewModel.currentSubScreen.value = "settings_main" }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text("النسخ الاحتياطي ومزامنة Firebase", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }

        Text(
            text = "قم بتهيئة اتصال قاعدة بيانات Firebase Firestore لحفظ ومزامنة دفاتر الديون والعملاء سحابياً وتجنب ضياع البيانات.",
            fontSize = 13.sp,
            color = Color.Gray,
            lineHeight = 20.sp
        )

        // Firebase Sync Actions Dashboard
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.3f))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(primaryColor.copy(alpha = 0.12f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isSyncing) Icons.Default.Sync else Icons.Default.CloudQueue,
                                contentDescription = null,
                                tint = primaryColor,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("حالة الاتصال السحابي", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(syncStatus, fontSize = 12.sp, color = if (syncStatus.contains("بنجاح")) Color(0xFF4E9F3D) else Color.Gray)
                        }
                    }
                    
                    if (isSyncing) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            color = primaryColor,
                            strokeWidth = 2.dp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider(color = Color.LightGray.copy(alpha = 0.3f))
                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = { viewModel.uploadBackupToFirestore() },
                        enabled = !isSyncing,
                        colors = ButtonDefaults.buttonColors(containerColor = primaryColor),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).height(46.dp).testTag("upload_cloud_btn")
                    ) {
                        Icon(Icons.Default.CloudUpload, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("رفع للسحابة", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = { viewModel.restoreBackupFromFirestore() },
                        enabled = !isSyncing,
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = primaryColor),
                        border = BorderStroke(1.dp, primaryColor),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).height(46.dp).testTag("restore_cloud_btn")
                    ) {
                        Icon(Icons.Default.CloudDownload, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("استعادة النسخة", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("آخر مزامنة ناجحة:", fontSize = 11.sp, color = Color.Gray)
                    Text(lastSyncTime, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = primaryColor)
                }
            }
        }

        // Auto Sync Toggles
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.3f))
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("المزامنة التلقائية والذكية", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = primaryColor)
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("مزامنة فورية وتلقائية (Auto-Sync)", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text("يتم رفع التعديلات فورياً في الخلفية عند إضافة عميل أو تعديل معاملة", fontSize = 11.sp, color = Color.Gray)
                    }
                    Switch(
                        checked = autoSync,
                        onCheckedChange = { viewModel.firestoreAutoSync.value = it },
                        modifier = Modifier.testTag("autosync_switch")
                    )
                }
            }
        }

        // Firebase Credentials Editor
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.3f))
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("تهيئة إعدادات الاتصال (Firebase API Configurations)", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = primaryColor)
                Text("يمكنك تخصيص هذه الإعدادات للربط بقاعدة بيانات Firestore الخاصة بشركتك.", fontSize = 11.sp, color = Color.Gray)

                OutlinedTextField(
                    value = projectId,
                    onValueChange = { viewModel.firestoreProjectId.value = it },
                    label = { Text("معرّف المشروع (Project ID)") },
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth().testTag("firebase_project_id_input"),
                    singleLine = true
                )

                OutlinedTextField(
                    value = apiKey,
                    onValueChange = { viewModel.firestoreApiKey.value = it },
                    label = { Text("مفتاح واجهة التطبيق (API Key)") },
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth().testTag("firebase_api_key_input"),
                    singleLine = true
                )

                OutlinedTextField(
                    value = appId,
                    onValueChange = { viewModel.firestoreAppId.value = it },
                    label = { Text("معرّف التطبيق (App ID)") },
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth().testTag("firebase_app_id_input"),
                    singleLine = true
                )

                OutlinedTextField(
                    value = phone,
                    onValueChange = { viewModel.businessPhone.value = it },
                    label = { Text("معرّف العميل السحابي (جوال المتجر)") },
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth().testTag("firebase_client_phone_input"),
                    singleLine = true
                )
            }
        }
    }
}

// Screen 10: Auto Messaging & Template Settings Screen
@Composable
fun MessagingSettingsScreen(viewModel: DeyonakViewModel) {
    val primaryColor = Color(viewModel.themePrimaryColor.collectAsState().value)

    val trxNewTrxWA by viewModel.trxNewTransactionWhatsApp.collectAsState()
    val trxNewTrxSMS by viewModel.trxNewTransactionSMS.collectAsState()
    val trxReminderWA by viewModel.trxReminderWhatsApp.collectAsState()
    val trxReminderSMS by viewModel.trxReminderSMS.collectAsState()
    val trxStatementWA by viewModel.trxStatementWhatsApp.collectAsState()
    val trxStatementSMS by viewModel.trxStatementSMS.collectAsState()

    val templateText by viewModel.msgTemplate.collectAsState()
    val templatePreview by viewModel.msgPreview.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { viewModel.currentSubScreen.value = "settings_main" }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text("إعدادات المراسلة التلقائية", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }

        // Section: Triggers
        Text("محفزات الإشعارات", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                // Trigger 1: New transaction
                TriggerSwitchRow("معاملة جديدة", "إرسال إشعار عند إضافة معاملة مالية جديدة.", trxNewTrxWA, trxNewTrxSMS,
                    onWaChange = { viewModel.trxNewTransactionWhatsApp.value = it },
                    onSmsChange = { viewModel.trxNewTransactionSMS.value = it }
                )
                HorizontalDivider()
                // Trigger 2: Reminder
                TriggerSwitchRow("تذكير بالديون", "تذكير العملاء بالمدفوعات المستحقة تلقائياً.", trxReminderWA, trxReminderSMS,
                    onWaChange = { viewModel.trxReminderWhatsApp.value = it },
                    onSmsChange = { viewModel.trxReminderSMS.value = it }
                )
                HorizontalDivider()
                // Trigger 3: Account statement
                TriggerSwitchRow("كشف الحساب", "إرسال ملخص دوري لحالة الحساب.", trxStatementWA, trxStatementSMS,
                    onWaChange = { viewModel.trxStatementWhatsApp.value = it },
                    onSmsChange = { viewModel.trxStatementSMS.value = it }
                )
            }
        }

        // Section: Template Editor
        Text("محرر قالب الرسالة", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = templateText,
                    onValueChange = { viewModel.msgTemplate.value = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = primaryColor)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val variables = listOf("[اسم_العميل]", "[المبلغ]", "[الرصيد]")
                    variables.forEach { variable ->
                        SuggestionChip(
                            onClick = { viewModel.msgTemplate.value = templateText + " " + variable },
                            label = { Text(variable, fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                        )
                    }
                }
            }
        }

        // Section: Message Preview (WhatsApp Bubble)
        Text("معاينة الرسالة", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFECE5DD)) // WhatsApp dark beige background
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFFE2F9DC)) // WhatsApp light green bubble
                        .padding(12.dp)
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null, tint = Color(0xFF25D366), modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("واتساب", fontSize = 11.sp, color = Color(0xFF128C7E), fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = templatePreview,
                            fontSize = 13.sp,
                            color = Color.Black,
                            lineHeight = 18.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = {},
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF075E54)), // WhatsApp dark green
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("إرسال رسالة تجريبية", color = Color.White)
                }
            }
        }
    }
}

@Composable
fun TriggerSwitchRow(title: String, desc: String, waChecked: Boolean, smsChecked: Boolean, onWaChange: (Boolean) -> Unit, onSmsChange: (Boolean) -> Unit) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        Text(desc, fontSize = 11.sp, color = Color.Gray, modifier = Modifier.padding(bottom = 6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null, tint = Color(0xFF25D366), modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("واتساب", fontSize = 12.sp)
                Spacer(modifier = Modifier.width(8.dp))
                Switch(checked = waChecked, onCheckedChange = onWaChange)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Sms, contentDescription = null, tint = Color(0xFF4EA8DE), modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("رسالة قصيرة", fontSize = 12.sp)
                Spacer(modifier = Modifier.width(8.dp))
                Switch(checked = smsChecked, onCheckedChange = onSmsChange)
            }
        }
    }
}

// Screen 9: App PIN Code Lock Security Screen
@Composable
fun SecuritySettingsScreen(viewModel: DeyonakViewModel) {
    val primaryColor = Color(viewModel.themePrimaryColor.collectAsState().value)
    val unlockBiometric by viewModel.unlockWithBiometric.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start
        ) {
            IconButton(onClick = { viewModel.currentSubScreen.value = "settings_main" }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text("أمان التطبيق وقفل الحساب", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }

        // Shield Logo
        Icon(
            Icons.Default.Security,
            contentDescription = "Security",
            tint = primaryColor,
            modifier = Modifier.size(80.dp)
        )
        Text("تأمين بياناتك المالية", fontWeight = FontWeight.Bold, color = primaryColor)

        // Custom list item
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Fingerprint, contentDescription = null, tint = primaryColor)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("فتح القفل بالقياسات الحيوية", fontWeight = FontWeight.Bold)
                }
                Switch(checked = unlockBiometric, onCheckedChange = { viewModel.unlockWithBiometric.value = it })
            }
        }

        Text("رمز PIN الأمني", fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 12.dp))

        // Numerical Code Keypad Panel
        NumericKeypadGrid(viewModel)
    }
}

@Composable
fun NumericKeypadGrid(viewModel: DeyonakViewModel) {
    val currentPin by viewModel.enteredPin.collectAsState()
    val primaryColor = Color(viewModel.themePrimaryColor.collectAsState().value)

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        // Display dot indicators
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            for (i in 1..4) {
                val filled = currentPin.length >= i
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(if (filled) primaryColor else Color.LightGray.copy(alpha = 0.5f))
                        .border(1.5.dp, if (filled) primaryColor else Color.Gray, CircleShape)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 3x4 grid for keys
        val keys = listOf(
            listOf("1", "2", "3"),
            listOf("4", "5", "6"),
            listOf("7", "8", "9"),
            listOf("BIOMETRIC", "0", "DELETE")
        )

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            keys.forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    row.forEach { key ->
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(70.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surface)
                                .border(1.dp, Color.LightGray.copy(alpha = 0.3f), CircleShape)
                                .clickable {
                                    if (key == "DELETE") {
                                        if (currentPin.isNotEmpty()) {
                                            viewModel.enteredPin.value = currentPin.dropLast(1)
                                        }
                                    } else if (key == "BIOMETRIC") {
                                        // Simulate biometrics success
                                        viewModel.enteredPin.value = "1234"
                                    } else {
                                        if (currentPin.length < 4) {
                                            val newPin = currentPin + key
                                            viewModel.enteredPin.value = newPin
                                            if (newPin.length == 4) {
                                                // Toggle code state
                                                viewModel.isPinActive.value = true
                                                viewModel.currentSubScreen.value = "settings_main"
                                            }
                                        }
                                    }
                                }
                        ) {
                            if (key == "DELETE") {
                                Text("مسح", fontWeight = FontWeight.Bold, color = primaryColor, fontSize = 14.sp)
                            } else if (key == "BIOMETRIC") {
                                Icon(Icons.Default.Fingerprint, contentDescription = null, tint = primaryColor)
                            } else {
                                Text(key, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

// Security Overlay lock screen
@Composable
fun PinLockOverlayScreen(viewModel: DeyonakViewModel) {
    val primaryColor = Color(viewModel.themePrimaryColor.collectAsState().value)
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(Icons.Default.Lock, contentDescription = "Locked", tint = primaryColor, modifier = Modifier.size(64.dp))
        Spacer(modifier = Modifier.height(8.dp))
        Text("أدخل رمز PIN لفتح التطبيق", fontWeight = FontWeight.Bold, fontSize = 18.sp)
        Spacer(modifier = Modifier.height(24.dp))
        NumericKeypadGrid(viewModel)
    }
}

// Screen 11: Multi-Currency Settings Screen
@Composable
fun MultiCurrencySettingsScreen(viewModel: DeyonakViewModel) {
    val primaryColor = Color(viewModel.themePrimaryColor.collectAsState().value)
    val sarActive by viewModel.reportCurrencySAR.collectAsState()
    val yerAuto by viewModel.yerAutoUpdate.collectAsState()
    val usdAuto by viewModel.usdAutoUpdate.collectAsState()
    val eurAuto by viewModel.eurAutoUpdate.collectAsState()
    val eurRate by viewModel.eurCustomRate.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { viewModel.currentSubScreen.value = "settings_main" }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text("إعدادات العملات المتعددة", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }

        // Section 1: Main Currency
        Text("العملة الرئيسية للتقارير", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF007A33)), // Green flag background representation
                        contentAlignment = Alignment.Center
                    ) {
                        Text("🇸🇦", color = Color.White, fontSize = 16.sp)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("الريال السعودي - SAR", fontWeight = FontWeight.Bold)
                }
                Switch(checked = sarActive, onCheckedChange = { viewModel.reportCurrencySAR.value = it })
            }
        }

        // Section 2: Active currencies list
        Text("العملات النشطة", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

        // Currency YER
        CurrencyItemCard(
            flag = "🇾🇪",
            name = "الريال اليمني - YER",
            conversion = "1 SAR = 250.50 YER",
            autoUpdate = yerAuto,
            onAutoUpdateChange = { viewModel.yerAutoUpdate.value = it },
            primaryColor = primaryColor,
            sparkValues = listOf(10f, 15f, 12f, 18f, 22f, 20f)
        )

        // Currency USD
        CurrencyItemCard(
            flag = "🇺🇸",
            name = "الدولار الأمريكي - USD",
            conversion = "1 SAR = 0.27 USD",
            autoUpdate = usdAuto,
            onAutoUpdateChange = { viewModel.usdAutoUpdate.value = it },
            primaryColor = primaryColor,
            sparkValues = listOf(5f, 6f, 4f, 5f, 5.5f, 5f)
        )

        // Currency EUR
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("🇪🇺", fontSize = 24.sp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text("اليورو - EUR", fontWeight = FontWeight.Bold)
                    }
                    Switch(checked = eurAuto, onCheckedChange = { viewModel.eurAutoUpdate.value = it })
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("1 SAR = $eurRate EUR", fontSize = 13.sp, color = Color.Gray)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = eurRate,
                            onValueChange = { viewModel.eurCustomRate.value = it },
                            modifier = Modifier.width(100.dp),
                            shape = RoundedCornerShape(8.dp),
                            textStyle = androidx.compose.ui.text.TextStyle(fontSize = 12.sp, textAlign = TextAlign.Center),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = primaryColor)
                        )
                        Button(onClick = { viewModel.eurCustomRate.value = eurRate }, shape = RoundedCornerShape(8.dp)) {
                            Text("تعديل", fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        Button(
            onClick = {},
            colors = ButtonDefaults.buttonColors(containerColor = primaryColor),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Default.Add, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("إضافة عملة جديدة")
        }
    }
}

@Composable
fun CurrencyItemCard(flag: String, name: String, conversion: String, autoUpdate: Boolean, onAutoUpdateChange: (Boolean) -> Unit, primaryColor: Color, sparkValues: List<Float>) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(flag, fontSize = 24.sp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(name, fontWeight = FontWeight.Bold)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("تحديث تلقائي", fontSize = 11.sp, color = Color.Gray)
                    Spacer(modifier = Modifier.width(4.dp))
                    Switch(checked = autoUpdate, onCheckedChange = onAutoUpdateChange)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(conversion, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Box(modifier = Modifier.width(100.dp)) {
                    SimpleLineChart(points = sparkValues, color = primaryColor)
                }
            }
        }
    }
}

// Screen 7: Subscription & Billing Pricing Plans Screen
@Composable
fun BillingScreen(viewModel: DeyonakViewModel) {
    val primaryColor = Color(viewModel.themePrimaryColor.collectAsState().value)
    var isYearlyPlan by remember { mutableStateOf(true) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start
        ) {
            IconButton(onClick = { viewModel.currentSubScreen.value = "settings_main" }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text("الاشتراك وبوابات الدفع", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }

        // Toggle monthly vs yearly
        Row(
            modifier = Modifier
                .background(Color.LightGray.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                .padding(4.dp)
        ) {
            Button(
                onClick = { isYearlyPlan = false },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (!isYearlyPlan) primaryColor else Color.Transparent,
                    contentColor = if (!isYearlyPlan) Color.White else Color.DarkGray
                ),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("شهري")
            }
            Button(
                onClick = { isYearlyPlan = true },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isYearlyPlan) primaryColor else Color.Transparent,
                    contentColor = if (isYearlyPlan) Color.White else Color.DarkGray
                ),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("سنوي (وفر 20%)")
            }
        }

        // Pricing Tiers cards
        BillingTierCard(
            title = "المجاني",
            price = "مجاناً للأبد",
            features = listOf("ميزات أساسية", "مزامنة سحابية محدودة", "إدارة ديون أساسية"),
            isPopular = false,
            primaryColor = primaryColor
        )

        BillingTierCard(
            title = "برو (Pro)",
            price = if (isYearlyPlan) "$19.99 / شهر" else "$24.99 / شهر",
            features = listOf("حسابات غير محدودة", "مزامنة جوجل كاملة", "إشعارات واتساب", "طباعة حرارية", "دعم فني ممتاز"),
            isPopular = true,
            primaryColor = primaryColor
        )

        BillingTierCard(
            title = "الأعمال (Business)",
            price = if (isYearlyPlan) "$49.99 / شهر" else "$59.99 / شهر",
            features = listOf("كل ميزات برو", "مستخدمون متعددون", "إدارة موردين وعملاء متقدمة", "تقارير مخصصة", "دعم أولوية 24/7"),
            isPopular = false,
            primaryColor = primaryColor
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Secure payment gateways logos
        Text("دفع آمن", fontWeight = FontWeight.Bold)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            val gateways = listOf("Visa", "Mastercard", "PayPal", "Yemen Mobile", "Flousak")
            gateways.forEach { gateway ->
                Box(
                    modifier = Modifier
                        .border(1.dp, Color.LightGray, RoundedCornerShape(8.dp))
                        .background(Color.White)
                        .padding(vertical = 8.dp, horizontal = 12.dp)
                ) {
                    Text(gateway, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                }
            }
        }
    }
}

@Composable
fun BillingTierCard(title: String, price: String, features: List<String>, isPopular: Boolean, primaryColor: Color) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(if (isPopular) 3.dp else 1.dp, if (isPopular) primaryColor else Color.LightGray.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            if (isPopular) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(primaryColor)
                        .padding(vertical = 4.dp, horizontal = 12.dp)
                ) {
                    Text("الأكثر شعبية", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            Text(title, fontWeight = FontWeight.Bold, fontSize = 20.sp)
            Text(price, fontWeight = FontWeight.Bold, fontSize = 24.sp, color = primaryColor)

            Spacer(modifier = Modifier.height(12.dp))

            features.forEach { feature ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.Start,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Check, contentDescription = null, tint = primaryColor, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(feature, fontSize = 13.sp)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {},
                colors = ButtonDefaults.buttonColors(containerColor = if (isPopular) primaryColor else Color.Gray),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("اشترك الآن", color = Color.White)
            }
        }
    }
}

// Screen 8: Recycle Bin Screen
@Composable
fun RecycleBinScreen(viewModel: DeyonakViewModel) {
    val deletedTrx by viewModel.deletedTransactions.collectAsState()
    val deletedAcc by viewModel.deletedAccounts.collectAsState()
    val primaryColor = Color(viewModel.themePrimaryColor.collectAsState().value)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { viewModel.currentSubScreen.value = "settings_main" }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text("المحذوفات واستعادة البيانات", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Info Banner in Orange
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFF48C06).copy(alpha = 0.15f)),
            border = BorderStroke(1.dp, Color(0xFFF48C06)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Info, contentDescription = "Info", tint = Color(0xFFF48C06))
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    "يتم الاحتفاظ بالعناصر المحذوفة لمدة ٣٠ يوماً قبل حذفها نهائياً. تأكد من استعادة البيانات المهمة.",
                    fontSize = 12.sp,
                    color = Color(0xFFF48C06),
                    lineHeight = 18.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text("العناصر المحذوفة حديثاً", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (deletedTrx.isEmpty() && deletedAcc.isEmpty()) {
                item {
                    Text(
                        "سلة المحذوفات فارغة حالياً.",
                        color = Color.Gray,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                items(deletedTrx) { tr ->
                    RecycleBinItemRow(
                        title = tr.description,
                        subtitle = "تم الحذف في: ${tr.date}",
                        type = "فاتورة",
                        onRestore = { viewModel.restoreTransaction(tr) },
                        onPermanentDelete = {}
                    )
                }
                items(deletedAcc) { acc ->
                    RecycleBinItemRow(
                        title = acc.name,
                        subtitle = "حساب عميل/مورد",
                        type = "حساب",
                        onRestore = { viewModel.restoreAccount(acc) },
                        onPermanentDelete = {}
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = { viewModel.emptyRecycleBin() },
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE15A42)),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        ) {
            Icon(Icons.Default.DeleteForever, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("إفراغ سلة المحذوفات")
        }
    }
}

@Composable
fun RecycleBinItemRow(title: String, subtitle: String, type: String, onRestore: () -> Unit, onPermanentDelete: () -> Unit) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(0.5.dp, Color.LightGray.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color.LightGray.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        if (type == "فاتورة") Icons.AutoMirrored.Filled.ReceiptLong else Icons.Default.Person,
                        contentDescription = null
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text(subtitle, fontSize = 12.sp, color = Color.Gray)
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                IconButton(onClick = onRestore) {
                    Icon(Icons.Default.Restore, contentDescription = "Restore", tint = Color(0xFF4E9F3D))
                }
                IconButton(onClick = onPermanentDelete) {
                    Icon(Icons.Default.DeleteForever, contentDescription = "Delete Permanent", tint = Color(0xFFE15A42))
                }
            }
        }
    }
}

// Screen 12: Add New Account (Customer/Supplier)
@Composable
fun AddAccountScreen(viewModel: DeyonakViewModel) {
    val primaryColor = Color(viewModel.themePrimaryColor.collectAsState().value)
    val name by viewModel.addAccountName.collectAsState()
    val phone by viewModel.addAccountPhone.collectAsState()
    val address by viewModel.addAccountAddress.collectAsState()
    val type by viewModel.addAccountType.collectAsState()
    val balance by viewModel.addAccountInitialBalance.collectAsState()
    val notes by viewModel.addAccountNotes.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { viewModel.currentSubScreen.value = "settings_main" }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Text("إضافة حساب جديد", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            TextButton(onClick = { viewModel.addAccount() }) {
                Text("تم (Done)", fontWeight = FontWeight.Bold, color = primaryColor, fontSize = 16.sp)
            }
        }

        // Customer vs Supplier selector segment
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = { viewModel.addAccountType.value = "customer" },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (type == "customer") primaryColor else Color.LightGray.copy(alpha = 0.5f),
                    contentColor = if (type == "customer") Color.White else Color.DarkGray
                ),
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("عميل", fontWeight = FontWeight.Bold)
            }
            Button(
                onClick = { viewModel.addAccountType.value = "supplier" },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (type == "supplier") primaryColor else Color.LightGray.copy(alpha = 0.5f),
                    contentColor = if (type == "supplier") Color.White else Color.DarkGray
                ),
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("مورد", fontWeight = FontWeight.Bold)
            }
        }

        // Camera profile image box
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier
                .fillMaxWidth()
                .height(110.dp)
                .clickable { },
            border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.5f))
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(Icons.Default.PhotoCamera, contentDescription = "Add Photo", tint = primaryColor, modifier = Modifier.size(32.dp))
                Spacer(modifier = Modifier.height(4.dp))
                Text("إضافة صورة أو بطاقة", fontWeight = FontWeight.Bold, color = primaryColor)
            }
        }

        // Form Fields
        FormTextField("الاسم الكامل", "أدخل الاسم الكامل", name, onValueChange = { viewModel.addAccountName.value = it })
        FormTextField("رقم الهاتف", "+966 | أدخل رقم الهاتف", phone, onValueChange = { viewModel.addAccountPhone.value = it }, keyboardType = KeyboardType.Phone)
        FormTextField("العنوان الكامل", "أدخل العنوان الكامل", address, onValueChange = { viewModel.addAccountAddress.value = it })
        FormTextField("الرصيد الافتتاحي", "0.00 ريال", balance, onValueChange = { viewModel.addAccountInitialBalance.value = it }, keyboardType = KeyboardType.Number)
        FormTextField("ملاحظات إضافية", "أدخل ملاحظات إضافية هنا", notes, onValueChange = { viewModel.addAccountNotes.value = it })

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = { viewModel.addAccount() },
            colors = ButtonDefaults.buttonColors(containerColor = primaryColor),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
        ) {
            Text("حفظ الحساب", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }
    }
}

@Composable
fun FormTextField(label: String, placeholder: String, value: String, onValueChange: (String) -> Unit, keyboardType: KeyboardType = KeyboardType.Text) {
    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(label, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = { Text(placeholder, fontSize = 13.sp, color = Color.Gray) },
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        )
    }
}

// Screen 3 & 4: Login Screen
@Composable
fun LoginScreen(viewModel: DeyonakViewModel) {
    val primaryColor = Color(viewModel.themePrimaryColor.collectAsState().value)
    var phone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(primaryColor, primaryColor.copy(alpha = 0.8f))
                )
            )
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
        ) {
            // Centered lock shield badge
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(100.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.15f))
            ) {
                Icon(
                    imageVector = Icons.Default.Security,
                    contentDescription = null,
                    tint = Color(0xFFFFD166),
                    modifier = Modifier.size(56.dp)
                )
                Icon(
                    imageVector = Icons.Default.LockOpen,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "تسجيل الدخول",
                color = Color.White,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "أدخل بياناتك للوصول الآمن لدفاتر ديونك",
                color = Color.White.copy(alpha = 0.7f),
                fontSize = 14.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 8.dp, bottom = 32.dp)
            )

            // Form container
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = { Text("رقم الجوال") },
                        placeholder = { Text("+966 | 5xxxxxxxx") },
                        leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null, tint = primaryColor) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        modifier = Modifier.fillMaxWidth().testTag("login_phone_input"),
                        shape = RoundedCornerShape(12.dp)
                    )

                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("كلمة المرور") },
                        placeholder = { Text("أدخل كلمة المرور") },
                        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = primaryColor) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        modifier = Modifier.fillMaxWidth().testTag("login_password_input"),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = { viewModel.currentSubScreen.value = "forgot_password" }) {
                            Text("نسيت كلمة المرور؟", color = primaryColor, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }

                    Button(
                        onClick = { viewModel.currentSubScreen.value = "settings_main" },
                        colors = ButtonDefaults.buttonColors(containerColor = primaryColor),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("login_submit_btn")
                    ) {
                        Text("دخول آمن", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("ليس لديك حساب؟", color = Color.White.copy(alpha = 0.8f), fontSize = 14.sp)
                TextButton(onClick = { viewModel.currentSubScreen.value = "signup" }) {
                    Text("إنشاء حساب جديد", color = Color(0xFFFFD166), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }
        }
    }
}

// Screen 3 Link: Sign Up Screen
@Composable
fun SignUpScreen(viewModel: DeyonakViewModel) {
    val primaryColor = Color(viewModel.themePrimaryColor.collectAsState().value)
    var shopName by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(primaryColor, primaryColor.copy(alpha = 0.8f))
                )
            )
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
        ) {
            Text(
                text = "إنشاء حساب جديد",
                color = Color.White,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "سجل متجرك أو نشاطك الآن للحصول على نسخ احتياطي سحابي تلقائي",
                color = Color.White.copy(alpha = 0.7f),
                fontSize = 14.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 8.dp, bottom = 24.dp)
            )

            // Form container
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    OutlinedTextField(
                        value = shopName,
                        onValueChange = { shopName = it },
                        label = { Text("اسم النشاط التجاري / الشخصي") },
                        placeholder = { Text("مثال: شركة النخبة") },
                        leadingIcon = { Icon(Icons.Default.Business, contentDescription = null, tint = primaryColor) },
                        modifier = Modifier.fillMaxWidth().testTag("signup_shop_input"),
                        shape = RoundedCornerShape(12.dp)
                    )

                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = { Text("رقم الجوال") },
                        placeholder = { Text("+966 | 5xxxxxxxx") },
                        leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null, tint = primaryColor) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        modifier = Modifier.fillMaxWidth().testTag("signup_phone_input"),
                        shape = RoundedCornerShape(12.dp)
                    )

                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("كلمة المرور") },
                        placeholder = { Text("كلمة مرور قوية") },
                        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = primaryColor) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        modifier = Modifier.fillMaxWidth().testTag("signup_password_input"),
                        shape = RoundedCornerShape(12.dp)
                    )

                    OutlinedTextField(
                        value = confirmPassword,
                        onValueChange = { confirmPassword = it },
                        label = { Text("تأكيد كلمة المرور") },
                        placeholder = { Text("أدخل كلمة المرور مجدداً") },
                        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = primaryColor) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        modifier = Modifier.fillMaxWidth().testTag("signup_confirm_password_input"),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Button(
                        onClick = {
                            viewModel.businessName.value = shopName
                            viewModel.businessPhone.value = phone
                            viewModel.currentSubScreen.value = "login"
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = primaryColor),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("signup_submit_btn")
                    ) {
                        Text("تسجيل وإنشاء الحساب", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            TextButton(onClick = { viewModel.currentSubScreen.value = "login" }) {
                Text("لديك حساب بالفعل؟ سجل دخولك", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
        }
    }
}

// Forgot Password Screen
@Composable
fun ForgotPasswordScreen(viewModel: DeyonakViewModel) {
    val primaryColor = Color(viewModel.themePrimaryColor.collectAsState().value)
    var phone by remember { mutableStateOf("") }
    var codeSent by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(primaryColor, primaryColor.copy(alpha = 0.8f))
                )
            )
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "استعادة كلمة المرور",
                color = Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "أدخل رقم هاتفك لاستعادة الحساب عبر رمز التحقق المباشر",
                color = Color.White.copy(alpha = 0.7f),
                fontSize = 14.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 8.dp, bottom = 32.dp)
            )

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = { Text("رقم الجوال المسجل") },
                        placeholder = { Text("+966 | 5xxxxxxxx") },
                        leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null, tint = primaryColor) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        modifier = Modifier.fillMaxWidth().testTag("forgot_phone_input"),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Button(
                        onClick = {
                            codeSent = true
                            viewModel.currentSubScreen.value = "login"
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = primaryColor),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("forgot_submit_btn")
                    ) {
                        Text("إرسال رمز التحقق", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            TextButton(onClick = { viewModel.currentSubScreen.value = "login" }) {
                Text("العودة لصفحة الدخول", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
        }
    }
}

// Screen 2: Corporate & Business Profile details form page
@Composable
fun BusinessProfileScreen(viewModel: DeyonakViewModel) {
    val primaryColor = Color(viewModel.themePrimaryColor.collectAsState().value)
    val name by viewModel.businessName.collectAsState()
    val owner by viewModel.businessOwner.collectAsState()
    val phone by viewModel.businessPhone.collectAsState()
    val address by viewModel.businessAddress.collectAsState()
    val taxNo by viewModel.businessTaxNo.collectAsState()
    val type by viewModel.businessType.collectAsState()

    val sealUri by viewModel.businessSealUri.collectAsState()
    val sigUri by viewModel.businessSignatureUri.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // App bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { viewModel.currentSubScreen.value = "settings_main" }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Text("الهوية وإعدادات الفاتورة", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            TextButton(onClick = { viewModel.currentSubScreen.value = "settings_main" }) {
                Text("حفظ", fontWeight = FontWeight.Bold, color = primaryColor, fontSize = 16.sp)
            }
        }

        Text("أدخل معلومات الهوية والختم لطباعتها تلقائياً على تقارير PDF الموجهة لعملائك ومورديك.", fontSize = 13.sp, color = Color.Gray, lineHeight = 20.sp)

        // General Info
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.4f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("بيانات النشاط الأساسية", fontWeight = FontWeight.Bold, color = primaryColor, fontSize = 14.sp)

                OutlinedTextField(
                    value = name,
                    onValueChange = { viewModel.businessName.value = it },
                    label = { Text("اسم النشاط التجاري / الشركة") },
                    modifier = Modifier.fillMaxWidth().testTag("profile_name_input"),
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = owner,
                    onValueChange = { viewModel.businessOwner.value = it },
                    label = { Text("اسم المالك المعتمد") },
                    modifier = Modifier.fillMaxWidth().testTag("profile_owner_input"),
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = phone,
                    onValueChange = { viewModel.businessPhone.value = it },
                    label = { Text("رقم جوال الهوية التجارية") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier.fillMaxWidth().testTag("profile_phone_input"),
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = address,
                    onValueChange = { viewModel.businessAddress.value = it },
                    label = { Text("العنوان الرسمي للشركة") },
                    modifier = Modifier.fillMaxWidth().testTag("profile_address_input"),
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = taxNo,
                    onValueChange = { viewModel.businessTaxNo.value = it },
                    label = { Text("الرقم الضريبي الموحد") },
                    modifier = Modifier.fillMaxWidth().testTag("profile_tax_input"),
                    shape = RoundedCornerShape(12.dp)
                )
            }
        }

        // Identity Stamps / Signature / Seal
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.4f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text("شعار وختم الشركة الرسمي (Seals & Signatures)", fontWeight = FontWeight.Bold, color = primaryColor, fontSize = 14.sp)

                // Seal URI container with Coil rendering
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("الختم التجاري للنشاط", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Card(
                            modifier = Modifier
                                .size(90.dp)
                                .border(1.dp, Color.LightGray, RoundedCornerShape(8.dp)),
                            shape = RoundedCornerShape(8.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White)
                        ) {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                AsyncImage(
                                    model = sealUri,
                                    contentDescription = "Company Seal",
                                    modifier = Modifier.fillMaxSize().padding(4.dp),
                                    contentScale = ContentScale.Fit
                                )
                            }
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Button(
                                onClick = {
                                    // Cycles through beautifully rendered digital rubber seals
                                    viewModel.businessSealUri.value = "https://lh3.googleusercontent.com/aida/AP1WRLv6H9D9n1bL_N_sOqVpS_9-u_ZgqVz_Mv_N18y-7_88y_fMv3B3sL8bX4-4E8Hq"
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = primaryColor),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.height(36.dp).testTag("select_seal_btn"),
                                contentPadding = PaddingValues(horizontal = 12.dp)
                            ) {
                                Text("توليد الختم المعتمد", fontSize = 11.sp, color = Color.White)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("اضغط لإضافة الختم أو الهوية الرقمية للتقارير المطبوعة.", fontSize = 11.sp, color = Color.Gray)
                        }
                    }
                }

                HorizontalDivider()

                // Signature container
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("توقيع المالك المعتمد", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Card(
                            modifier = Modifier
                                .size(90.dp)
                                .border(1.dp, Color.LightGray, RoundedCornerShape(8.dp)),
                            shape = RoundedCornerShape(8.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White)
                        ) {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                AsyncImage(
                                    model = sigUri,
                                    contentDescription = "Owner Signature",
                                    modifier = Modifier.fillMaxSize().padding(4.dp),
                                    contentScale = ContentScale.Fit
                                )
                            }
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Button(
                                onClick = {
                                    // Cycles through beautifully rendered signature templates
                                    viewModel.businessSignatureUri.value = "https://lh3.googleusercontent.com/aida/AP1WRLv8P_8H-9Z8y_fMv3B3sL8bX4-4E8Hq_Mv_N18y-7_88y_fMv3"
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = primaryColor),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.height(36.dp).testTag("select_sig_btn"),
                                contentPadding = PaddingValues(horizontal = 12.dp)
                            ) {
                                Text("توليد التوقيع الرقمي", fontSize = 11.sp, color = Color.White)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("أدرج توقيعك تلقائياً أسفل سندات السداد.", fontSize = 11.sp, color = Color.Gray)
                        }
                    }
                }
            }
        }

        Button(
            onClick = { viewModel.currentSubScreen.value = "settings_main" },
            colors = ButtonDefaults.buttonColors(containerColor = primaryColor),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("save_profile_btn")
        ) {
            Text("حفظ التعديلات والعودة للإعدادات", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
        }
    }
}

// Screen 6: Style & Font Theme Customization Subscreen
@Composable
fun ThemeCustomizationScreen(viewModel: DeyonakViewModel) {
    val primaryColor = Color(viewModel.themePrimaryColor.collectAsState().value)
    val selectedFont by viewModel.selectedFont.collectAsState()
    val isDark by viewModel.themeIsDark.collectAsState()

    val colorsList = listOf(
        0xFF2D3142, // dark grey
        0xFFE15A42, // red
        0xFFF48C06, // orange
        0xFFFFD166, // yellow
        0xFF4E9F3D, // green
        0xFF4EA8DE, // cyan
        0xFF3F37C9, // blue
        0xFF7F3DFF  // purple (brand default)
    )

    val fontsList = listOf("Almarai", "Cairo", "Tajawal", "IBM Plex Sans Arabic")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { viewModel.currentSubScreen.value = "settings_main" }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Text("تخصيص المظهر والألوان", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.size(44.dp))
        }

        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.4f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text("تبديل نمط الإضاءة", fontWeight = FontWeight.Bold, color = primaryColor, fontSize = 14.sp)
                SettingsSwitchRow(
                    title = "الوضع الداكن (Dark Mode)",
                    description = "تفعيل مظهر الحماية المريحة للعين في البيئة المظلمة",
                    icon = Icons.Default.BrightnessMedium,
                    checked = isDark,
                    onCheckedChange = { viewModel.themeIsDark.value = it }
                )
            }
        }

        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.4f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("اللون الأساسي المعتمد", fontWeight = FontWeight.Bold, color = primaryColor, fontSize = 14.sp)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    colorsList.forEach { colorHex ->
                        val isSelected = viewModel.themePrimaryColor.collectAsState().value == colorHex
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(Color(colorHex))
                                .border(
                                    width = if (isSelected) 3.dp else 1.dp,
                                    color = if (isSelected) MaterialTheme.colorScheme.onSurface else Color.LightGray,
                                    shape = CircleShape
                                )
                                .clickable {
                                    viewModel.themePrimaryColor.value = colorHex
                                }
                                .testTag("color_circle_$colorHex")
                        )
                    }
                }
            }
        }

        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.4f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("خط عرض الواجهة المفضل", fontWeight = FontWeight.Bold, color = primaryColor, fontSize = 14.sp)

                fontsList.forEach { font ->
                    val isSelected = selectedFont == font
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.selectedFont.value = font }
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = font,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            color = if (isSelected) primaryColor else MaterialTheme.colorScheme.onSurface,
                            fontSize = 14.sp
                        )
                        RadioButton(
                            selected = isSelected,
                            onClick = { viewModel.selectedFont.value = font },
                            colors = RadioButtonDefaults.colors(selectedColor = primaryColor),
                            modifier = Modifier.testTag("font_radio_$font")
                        )
                    }
                    if (font != fontsList.last()) {
                        HorizontalDivider()
                    }
                }
            }
        }

        Button(
            onClick = { viewModel.currentSubScreen.value = "settings_main" },
            colors = ButtonDefaults.buttonColors(containerColor = primaryColor),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            Text("حفظ والعودة للإعدادات", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
        }
    }
}

// Screen 7: About App Info Page
@Composable
fun AboutAppScreen(viewModel: DeyonakViewModel) {
    val primaryColor = Color(viewModel.themePrimaryColor.collectAsState().value)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { viewModel.currentSubScreen.value = "settings_main" }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Text("عن تطبيق ديونك", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.size(44.dp))
        }

        // App Logo Icon
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(100.dp)
                .clip(CircleShape)
                .background(primaryColor.copy(alpha = 0.15f))
        ) {
            Icon(
                imageVector = Icons.Default.Security,
                contentDescription = null,
                tint = primaryColor,
                modifier = Modifier.size(60.dp)
            )
        }

        Text("ديونك (Deyonak Premium)", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = primaryColor)
        Text("الإصدار المعتمد: v3.5.0", fontSize = 13.sp, color = Color.Gray)

        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.4f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("نبذة عن النظام", fontWeight = FontWeight.Bold, color = primaryColor, fontSize = 14.sp)
                Text(
                    text = "نظام ديونك المحاسبي هو رفيقك المالي الموثوق والآمن لمتابعة الذمم والديون والموردين للأنشطة الصغيرة والشركات الناشئة. يتميز النظام بالربط المباشر مع Google Drive لحماية بياناتك من الضياع التام مع ميزة المساعد الصوتي المحاسبي المدعوم بالذكاء الاصطناعي.",
                    fontSize = 13.sp,
                    lineHeight = 22.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.4f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("المطور والشركة المالكة", fontWeight = FontWeight.Bold, color = primaryColor, fontSize = 14.sp)
                Text("شركة النخبة لحلول التقنية المالية والمحاسبية المحدودة.", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Text("المملكة العربية السعودية، الرياض، البرج المالي.", fontSize = 12.sp, color = Color.Gray)
                Text("الموقع الرسمي: www.deyonak.com", fontSize = 12.sp, color = Color.Gray)
            }
        }

        Text("شروط الاستخدام وسياسة الخصوصية محفوظة © ٢٠٢٦", fontSize = 11.sp, color = Color.Gray)
    }
}

// Screen 9: Help & Support Page
@Composable
fun HelpSupportScreen(viewModel: DeyonakViewModel) {
    val primaryColor = Color(viewModel.themePrimaryColor.collectAsState().value)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { viewModel.currentSubScreen.value = "settings_main" }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Text("المساعدة والدعم الفني المباشر", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.size(44.dp))
        }

        // WhatsApp direct support banner
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF25D366)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1.5f)) {
                    Text("الدعم الفني المباشر عبر واتساب", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text("ساعات العمل على مدار الساعة لحل جميع استفسارات المزامنة والتقارير", color = Color.White.copy(alpha = 0.85f), fontSize = 12.sp)
                }
                Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = "WhatsApp", tint = Color.White, modifier = Modifier.size(36.dp))
            }
        }

        Text("الأسئلة المحاسبية الشائعة (FAQ)", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = primaryColor)

        val faqs = listOf(
            "كيف أقوم بتفعيل النسخ الاحتياطي التلقائي؟" to "من خلال التوجه للنسخ الاحتياطي وربط حساب Google Drive الخاص بك وسيتم المزامنة تلقائياً.",
            "هل يدعم التطبيق الطباعة الفورية؟" to "نعم، يدعم التطبيق الطباعة المباشرة من خلال طابعات البلوتوث والواي فاي المتوافقة للشركات والمتاجر.",
            "كيف يتم التعديل على قوالب رسائل الواتساب الموجهة للعملاء؟" to "من قائمة الإعدادات، انتقل لإشعارات الواتساب، ومن هناك يمكنك تعديل النماذج والصيغ المحاسبية المفضلة للرسائل الموجهة."
        )

        faqs.forEach { faq ->
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(faq.first, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = primaryColor)
                    Text(faq.second, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface, lineHeight = 18.sp)
                }
            }
        }
    }
}

// Screen 10: Accounts & Clients active stats page with graphical representation
@Composable
fun AccountStatsScreen(viewModel: DeyonakViewModel) {
    val primaryColor = Color(viewModel.themePrimaryColor.collectAsState().value)
    val accounts by viewModel.accounts.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { viewModel.currentSubScreen.value = "settings_main" }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Text("إحصائيات الحسابات الأكثر نشاطاً", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.size(44.dp))
        }

        Text("قائمة تحليلية لأعلى حسابات العملاء والموردين حجماً للتعاملات لتسهيل اتخاذ قرارات الدفع والتحصيل الفوري.", fontSize = 13.sp, color = Color.Gray, lineHeight = 20.sp)

        if (accounts.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("لا توجد حسابات مسجلة لعرض الإحصائيات", color = Color.Gray)
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(vertical = 8.dp)
            ) {
                items(accounts) { acc ->
                    val absBalance = kotlin.math.abs(acc.initialBalance)
                    val maxPossibleBalance = accounts.map { kotlin.math.abs(it.initialBalance) }.maxOrNull() ?: 1.0
                    val normalizedWidthFraction = (absBalance / maxPossibleBalance).coerceIn(0.1, 1.0).toFloat()

                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(CircleShape)
                                            .background(primaryColor.copy(alpha = 0.15f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = if (acc.type == "customer") Icons.Default.Person else Icons.Default.Business,
                                            contentDescription = null,
                                            tint = primaryColor,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text(acc.name, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                        Text(if (acc.type == "customer") "عميل" else "مورد", fontSize = 11.sp, color = Color.Gray)
                                    }
                                }

                                Text(
                                    text = "${acc.initialBalance} ر.س",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = if (acc.initialBalance >= 0) Color(0xFF4E9F3D) else Color(0xFFE15A42)
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // Graphical Bar Representation (Screen 10 visualization)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(normalizedWidthFraction)
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(if (acc.initialBalance >= 0) Color(0xFF4E9F3D) else Color(0xFFE15A42))
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EmptyStateView(
    title: String,
    description: String,
    icon: ImageVector,
    primaryColor: Color
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(80.dp)
                .background(primaryColor.copy(alpha = 0.1f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = primaryColor,
                modifier = Modifier.size(40.dp)
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = description,
            style = MaterialTheme.typography.bodyMedium,
            color = Color.Gray,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun ActivityLogScreen(viewModel: DeyonakViewModel) {
    val themeColor by viewModel.themePrimaryColor.collectAsState()
    val primaryColor = Color(themeColor)
    val logs by viewModel.activityLogs.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { viewModel.currentSubScreen.value = "settings_main" }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Text(
                text = "سجل النشاط",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 8.dp)
            )
        }

        if (logs.isEmpty()) {
            EmptyStateView(
                title = "لا يوجد سجلات",
                description = "سيتم تسجيل جميع العمليات التي تقوم بها هنا تلقائياً",
                icon = Icons.Default.History,
                primaryColor = primaryColor
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(logs) { log ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(primaryColor.copy(alpha = 0.1f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = when {
                                        log.action.contains("إضافة") -> Icons.Default.Add
                                        log.action.contains("حذف") -> Icons.Default.Delete
                                        else -> Icons.Default.Info
                                    },
                                    contentDescription = null,
                                    tint = primaryColor,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            Column {
                                Text(
                                    text = log.action,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.bodyLarge
                                )
                                Text(
                                    text = log.details,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color.Gray
                                )
                                Text(
                                    text = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date(log.timestamp)),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.LightGray
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DashboardActionItem(
    title: String,
    icon: ImageVector,
    color: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .height(90.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.1f)),
        border = BorderStroke(1.dp, color.copy(alpha = 0.2f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(28.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = title,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = color,
                textAlign = TextAlign.Center
            )
        }
    }
}


