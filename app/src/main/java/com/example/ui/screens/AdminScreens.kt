package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.model.MasterProduct
import com.example.data.model.MerchantStore
import com.example.ui.PlumbingMarketViewModel
import com.example.ui.components.StatusBadge
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AdminPortalView(viewModel: PlumbingMarketViewModel) {
    val uiState by viewModel.uiState.collectAsState()
    val platformMetrics by viewModel.platformMetrics.collectAsState()
    val merchants by viewModel.merchants.collectAsState()
    val products by viewModel.products.collectAsState()
    val auditLogs by viewModel.auditLogs.collectAsState()

    var showAddProductDialog by remember { mutableStateOf(false) }

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = PureWhite,
                tonalElevation = 8.dp,
                windowInsets = WindowInsets.navigationBars
            ) {
                val navColors = NavigationBarItemDefaults.colors(
                    selectedIconColor = RoyalNavyPrimary,
                    selectedTextColor = RoyalNavyPrimary,
                    indicatorColor = GoldAccentLight,
                    unselectedIconColor = TextSecondary,
                    unselectedTextColor = TextSecondary
                )
                NavigationBarItem(
                    selected = uiState.adminTab == 0,
                    onClick = { viewModel.setAdminTab(0) },
                    icon = { Icon(Icons.Default.Dashboard, contentDescription = null) },
                    label = { Text("المؤشرات", fontSize = 10.sp, maxLines = 1, softWrap = false) },
                    colors = navColors
                )
                NavigationBarItem(
                    selected = uiState.adminTab == 1,
                    onClick = { viewModel.setAdminTab(1) },
                    icon = { Icon(Icons.Default.Store, contentDescription = null) },
                    label = { Text("التجار", fontSize = 10.sp, maxLines = 1, softWrap = false) },
                    colors = navColors
                )
                NavigationBarItem(
                    selected = uiState.adminTab == 2,
                    onClick = { viewModel.setAdminTab(2) },
                    icon = { Icon(Icons.Default.MenuBook, contentDescription = null) },
                    label = { Text("الكتالوج", fontSize = 10.sp, maxLines = 1, softWrap = false) },
                    colors = navColors
                )
                NavigationBarItem(
                    selected = uiState.adminTab == 3,
                    onClick = { viewModel.setAdminTab(3) },
                    icon = { Icon(Icons.Default.History, contentDescription = null) },
                    label = { Text("التدقيق", fontSize = 10.sp, maxLines = 1, softWrap = false) },
                    colors = navColors
                )
                NavigationBarItem(
                    selected = uiState.adminTab == 4,
                    onClick = { viewModel.setAdminTab(4) },
                    icon = { Icon(Icons.Default.CloudUpload, contentDescription = null) },
                    label = { Text("الترحيل", fontSize = 10.sp, maxLines = 1, softWrap = false) },
                    colors = navColors
                )
            }
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(SlateBackground)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Executive Header
            item {
                ElevatedCard(
                    colors = CardDefaults.elevatedCardColors(containerColor = RoyalNavyPrimary),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "لوحة التحكم المركزية - مالك المنصة",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = PureWhite
                            )

                            Surface(
                                color = GoldAccent,
                                shape = RoundedCornerShape(4.dp)
                            ) {
                                Text(
                                    text = "SUPER ADMIN",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = RoyalNavyPrimary,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                color = RoyalNavySecondary,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text("إجمالي التداول (GMV)", fontSize = 10.sp, color = BorderSubtle)
                                    Text(
                                        "${String.format("%,.0f", platformMetrics.totalGmv)} ${platformMetrics.selectedCurrencySymbol}",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = PureWhite
                                    )
                                }
                            }

                            Surface(
                                color = RoyalNavySecondary,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text("صافي عمولات المنصة", fontSize = 10.sp, color = GoldAccentLight)
                                    Text(
                                        "${String.format("%,.0f", platformMetrics.platformNetCommission)} ${platformMetrics.selectedCurrencySymbol}",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = GoldAccent
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                color = RoyalNavySecondary,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(modifier = Modifier.padding(8.dp)) {
                                    Text("التجار المسجلون", fontSize = 10.sp, color = BorderSubtle)
                                    Text("${merchants.size} تجار", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = PureWhite)
                                }
                            }

                            Surface(
                                color = RoyalNavySecondary,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(modifier = Modifier.padding(8.dp)) {
                                    Text("نسبة العمولة العامة", fontSize = 10.sp, color = BorderSubtle)
                                    Text("${platformMetrics.globalCommissionRatePercent}%", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = PureWhite)
                                }
                            }

                            Surface(
                                color = RoyalNavySecondary,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(modifier = Modifier.padding(8.dp)) {
                                    Text("العملة المعتمدة", fontSize = 10.sp, color = BorderSubtle)
                                    Text(platformMetrics.selectedCurrencyCode, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = GoldAccentLight)
                                }
                            }
                        }
                    }
                }
            }

            // Tab Content
            when (uiState.adminTab) {
                // 0: OVERVIEW & COMMISSION RULES
                0 -> {
                    item {
                        ElevatedCard(
                            colors = CardDefaults.elevatedCardColors(containerColor = PureWhite),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text("إدارة سياسات العمولة والضرائب:", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = RoyalNavyPrimary)
                                Spacer(modifier = Modifier.height(8.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("نسبة العمولة العامة المطبقة على الصفقات:", fontSize = 12.sp)
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        IconButton(onClick = {
                                            viewModel.updateGlobalCommission((platformMetrics.globalCommissionRatePercent - 0.5).coerceAtLeast(1.0))
                                        }) {
                                            Icon(Icons.Default.Remove, contentDescription = null)
                                        }
                                        Text("${platformMetrics.globalCommissionRatePercent}%", fontWeight = FontWeight.Bold)
                                        IconButton(onClick = {
                                            viewModel.updateGlobalCommission(platformMetrics.globalCommissionRatePercent + 0.5)
                                        }) {
                                            Icon(Icons.Default.Add, contentDescription = null)
                                        }
                                    }
                                }

                                Divider(modifier = Modifier.padding(vertical = 8.dp))

                                Text("العملة الافتراضية للتوسع الدولي:", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                Spacer(modifier = Modifier.height(6.dp))

                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf(
                                        Pair("EGP", "ج.م"),
                                        Pair("SAR", "ر.س"),
                                        Pair("AED", "د.إ"),
                                        Pair("USD", "$")
                                    ).forEach { (code, symbol) ->
                                        val isSel = platformMetrics.selectedCurrencyCode == code
                                        Surface(
                                            color = if (isSel) GoldAccent else SlateBackground,
                                            shape = RoundedCornerShape(8.dp),
                                            border = androidx.compose.foundation.BorderStroke(1.dp, if (isSel) GoldAccentDark else BorderSubtle),
                                            modifier = Modifier.clickable { viewModel.setPlatformCurrency(code, symbol) }
                                        ) {
                                            Text(
                                                text = "$code ($symbol)",
                                                fontSize = 11.sp,
                                                fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // 1: MERCHANTS KYC & VERIFICATION
                1 -> {
                    item {
                        Text(
                            text = "إدارة التجار وتوثيق التراخيص (${merchants.size})",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = RoyalNavyPrimary
                        )
                    }

                    items(merchants) { m ->
                        ElevatedCard(
                            colors = CardDefaults.elevatedCardColors(containerColor = PureWhite),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(m.nameAr, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = RoyalNavyPrimary)
                                        Text("المالك: ${m.ownerName} • ${m.phone}", fontSize = 11.sp, color = TextSecondary)
                                    }

                                    StatusBadge(
                                        text = if (m.isVerified) "تاجر موثق معتمد" else "بانتظار المراجعة",
                                        color = if (m.isVerified) EmeraldSuccess else AmberWarning
                                    )
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                Surface(
                                    color = SlateBackground,
                                    shape = RoundedCornerShape(6.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(8.dp)) {
                                        Text("السجل التجاري: ${m.commercialRegister} • البطاقة الضريبية: ${m.taxCardNumber}", fontSize = 11.sp)
                                        Text("العنوان: ${m.city} - ${m.address}", fontSize = 10.sp, color = TextMuted)
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "نسبة العمولة: ${m.commissionRateOverride ?: 5.0}%",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )

                                    Button(
                                        onClick = { viewModel.toggleMerchantVerification(m.id, !m.isVerified) },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (m.isVerified) CrimsonError.copy(alpha = 0.15f) else EmeraldSuccess,
                                            contentColor = if (m.isVerified) CrimsonError else PureWhite
                                        ),
                                        shape = RoundedCornerShape(8.dp),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                        modifier = Modifier.height(34.dp)
                                    ) {
                                        Text(if (m.isVerified) "إلغاء التوثيق" else "اعتماد وتوثيق التاجر", fontSize = 11.sp)
                                    }
                                }
                            }
                        }
                    }
                }

                // 2: MASTER CATALOG
                2 -> {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "الكتالوج المركزي المرجعي (${products.size} صنف)",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = RoyalNavyPrimary
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = { viewModel.setShowEgicPriceListDialog(true) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = RoyalNavyPrimary,
                                        contentColor = GoldAccentLight
                                    ),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .defaultMinSize(minHeight = 48.dp)
                                        .testTag("btn_admin_renew_egic")
                                ) {
                                    Icon(Icons.Default.PriceChange, contentDescription = "إدارة وتجديد اللستات", modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("إدارة وتجديد اللستات", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }

                                Button(
                                    onClick = { showAddProductDialog = true },
                                    colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = RoyalNavyPrimary),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .defaultMinSize(minHeight = 48.dp)
                                        .testTag("btn_admin_add_sku")
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = "إضافة SKU مرجعي", modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("إضافة SKU مرجعي", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    items(products) { prod ->
                        Surface(
                            color = PureWhite,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(prod.nameAr, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = RoyalNavyPrimary)
                                    Text("SKU: ${prod.sku} • الماركة: ${prod.brand} • المنشأ: ${prod.originCountry}", fontSize = 10.sp, color = TextSecondary)
                                }

                                Text(
                                    "${String.format("%,.0f", prod.baseReferencePrice)} ج.م",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = GoldAccentDark
                                )
                            }
                        }
                    }
                }

                // 3: AUDIT LOG
                3 -> {
                    item {
                        Text(
                            text = "سجل التدقيق الشامل والرقابة (Audit Trail)",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = RoyalNavyPrimary
                        )
                    }

                    items(auditLogs) { log ->
                        Surface(
                            color = PureWhite,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "${log.actorRole} • ${log.actionCategory}",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = RoyalNavyPrimary
                                    )
                                    Text(
                                        text = SimpleDateFormat("hh:mm:ss a", Locale.US).format(Date(log.timestamp)),
                                        fontSize = 10.sp,
                                        color = TextMuted
                                    )
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(log.descriptionAr, fontSize = 11.sp, color = TextPrimary)
                                Text("المرجع: ${log.entityReference}", fontSize = 9.sp, color = TextMuted)
                            }
                        }
                    }
                }

                // 4: DATA MIGRATION
                4 -> {
                    item {
                        ElevatedCard(
                            colors = CardDefaults.elevatedCardColors(containerColor = PureWhite),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = "أداة فحص وترحيل البيانات السابقة (page.html / JSON)",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = RoyalNavyPrimary
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "وفقًا لمتطلبات المشروع: تتيح هذه الأداة فحص بيانات المنتجات والأسعار القديمة بشكل آمن تماماً وبدون استبدال أو مسح أي بيانات سابقة.",
                                    fontSize = 11.sp,
                                    color = TextSecondary,
                                    lineHeight = 16.sp
                                )

                                Spacer(modifier = Modifier.height(14.dp))

                                var rawInput by remember { mutableStateOf("") }

                                OutlinedTextField(
                                    value = rawInput,
                                    onValueChange = { rawInput = it },
                                    label = { Text("الصق بيانات الكتالوج القديمة أو كود JSON / HTML") },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(110.dp),
                                    maxLines = 5
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                Button(
                                    onClick = { viewModel.performMigrationCheck(rawInput) },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = ButtonDefaults.buttonColors(containerColor = RoyalNavyPrimary, contentColor = PureWhite),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Icon(Icons.Default.Analytics, contentDescription = null)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("بدء الفحص الآمن والتحقق من التوافق", fontWeight = FontWeight.Bold)
                                }

                                if (uiState.migrationResult != null) {
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Surface(
                                        color = EmeraldSuccess.copy(alpha = 0.1f),
                                        shape = RoundedCornerShape(8.dp),
                                        border = androidx.compose.foundation.BorderStroke(1.dp, EmeraldSuccess),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp)) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = EmeraldSuccess)
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text("تقرير نتيجة الترحيل والمعاينة:", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = EmeraldSuccess)
                                            }
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(uiState.migrationResult!!.messageAr, fontSize = 11.sp, color = TextPrimary)
                                            Text("عدد الأصناف المطابقة: ${uiState.migrationResult!!.detectedItemsCount} صنفاً", fontSize = 11.sp, fontWeight = FontWeight.Bold)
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

    // Add Master Product Dialog
    if (showAddProductDialog) {
        var nameInput by remember { mutableStateOf("") }
        var skuInput by remember { mutableStateOf("MSK-NEW-${(100..999).random()}") }
        var brandInput by remember { mutableStateOf("سيلتك SealTech") }
        var priceInput by remember { mutableStateOf("1200") }

        Dialog(onDismissRequest = { showAddProductDialog = false }) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = PureWhite,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text("إضافة صنف مرجعي جديد للكتالوج", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = RoyalNavyPrimary)
                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        label = { Text("اسم المنتج بالعربية") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = skuInput,
                        onValueChange = { skuInput = it },
                        label = { Text("كود SKU المرجعي") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = brandInput,
                        onValueChange = { brandInput = it },
                        label = { Text("العلامة التجارية") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = priceInput,
                        onValueChange = { priceInput = it },
                        label = { Text("السعر المرجعي الافتراضي (ج.م)") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = {
                            if (nameInput.isNotBlank()) {
                                viewModel.addMasterProduct(
                                    MasterProduct(
                                        id = "p_${System.currentTimeMillis()}",
                                        sku = skuInput,
                                        nameAr = nameInput,
                                        categoryId = "cat_pipe_fittings",
                                        categoryNameAr = "وصلات ومستلزمات المواسير",
                                        brand = brandInput,
                                        manufacturer = brandInput,
                                        descriptionAr = "صنف معتمد جديد مضاف بواسطة الإدارة المركزية",
                                        sizes = listOf("قياسي"),
                                        colors = listOf("فضي"),
                                        material = "نحاس",
                                        originCountry = "مصر",
                                        unit = "قطعة",
                                        baseReferencePrice = priceInput.toDoubleOrNull() ?: 100.0,
                                        specifications = mapOf("النوع" to "مرجعي معتمد")
                                    )
                                )
                                showAddProductDialog = false
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = RoyalNavyPrimary)
                    ) {
                        Text("حفظ الصنف ونشره في المنصة", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    if (uiState.showEgicPriceListDialog) {
        EgicPriceListRenewalDialog(
            viewModel = viewModel,
            onDismiss = { viewModel.setShowEgicPriceListDialog(false) }
        )
    }
}
