package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.model.*
import com.example.ui.PlumbingMarketViewModel
import com.example.ui.components.LuxuryPriceTag
import com.example.ui.components.StatusBadge
import com.example.ui.theme.*
import java.util.Locale

@Composable
fun MerchantPortalView(viewModel: PlumbingMarketViewModel) {
    val uiState by viewModel.uiState.collectAsState()
    val merchants by viewModel.merchants.collectAsState()
    val inventory by viewModel.inventory.collectAsState()
    val stockMovements by viewModel.stockMovements.collectAsState()
    val suppliers by viewModel.suppliers.collectAsState()
    val purchaseInvoices by viewModel.purchaseInvoices.collectAsState()
    val boqRequests by viewModel.boqRequests.collectAsState()
    val accounting by viewModel.merchantAccounting.collectAsState()
    val platformMetrics by viewModel.platformMetrics.collectAsState()

    val currentMerchant = merchants.find { it.id == uiState.activeMerchantId } ?: merchants.first()
    val merchantInventory = inventory.filter { it.merchantId == currentMerchant.id }

    var selectedItemForPriceEdit by remember { mutableStateOf<MerchantInventoryItem?>(null) }
    var activeBoqForOfferEdit by remember { mutableStateOf<SmartBOQ?>(null) }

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
                    selected = uiState.merchantTab == 0,
                    onClick = { viewModel.setMerchantTab(0) },
                    icon = {
                        BadgedBox(
                            badge = {
                                if (boqRequests.isNotEmpty()) {
                                    Badge(containerColor = GoldAccentDark) { Text("${boqRequests.size}") }
                                }
                            }
                        ) {
                            Icon(Icons.Default.RequestQuote, contentDescription = null)
                        }
                    },
                    label = { Text("المقايسات", fontSize = 10.sp, maxLines = 1, softWrap = false) },
                    colors = navColors
                )
                NavigationBarItem(
                    selected = uiState.merchantTab == 1,
                    onClick = { viewModel.setMerchantTab(1) },
                    icon = { Icon(Icons.Default.Inventory2, contentDescription = null) },
                    label = { Text("المخزون", fontSize = 10.sp, maxLines = 1, softWrap = false) },
                    colors = navColors
                )
                NavigationBarItem(
                    selected = uiState.merchantTab == 2,
                    onClick = { viewModel.setMerchantTab(2) },
                    icon = { Icon(Icons.Default.LocalShipping, contentDescription = null) },
                    label = { Text("المشتريات", fontSize = 10.sp, maxLines = 1, softWrap = false) },
                    colors = navColors
                )
                NavigationBarItem(
                    selected = uiState.merchantTab == 3,
                    onClick = { viewModel.setMerchantTab(3) },
                    icon = { Icon(Icons.Default.AccountBalanceWallet, contentDescription = null) },
                    label = { Text("الخزينة", fontSize = 10.sp, maxLines = 1, softWrap = false) },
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
            // Store Status & Identity Card
            item {
                ElevatedCard(
                    colors = CardDefaults.elevatedCardColors(containerColor = PureWhite),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = currentMerchant.nameAr,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = RoyalNavyPrimary
                                )
                                Text(
                                    text = "${currentMerchant.city} • ${currentMerchant.address}",
                                    fontSize = 11.sp,
                                    color = TextSecondary
                                )
                            }

                            // Open / Closed Toggle
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = if (currentMerchant.isOpen) "مفتوح" else "مغلق",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (currentMerchant.isOpen) EmeraldSuccess else CrimsonError
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Switch(
                                    checked = currentMerchant.isOpen,
                                    onCheckedChange = { viewModel.toggleMerchantOpenState(it) },
                                    modifier = Modifier.testTag("merchant_open_switch")
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Quick Statistics Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                color = SlateBackground,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text("أصناف المخزون", fontSize = 10.sp, color = TextMuted)
                                    Text("${merchantInventory.size}", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            Surface(
                                color = SlateBackground,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text("نطاق التغطية", fontSize = 10.sp, color = TextMuted)
                                    Text("${currentMerchant.deliveryRadiusKm.toInt()} كم", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            Surface(
                                color = SlateBackground,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text("التقييم العام", fontSize = 10.sp, color = TextMuted)
                                    Text("★ ${currentMerchant.rating}", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = GoldAccentDark)
                                }
                            }
                        }
                    }
                }
            }

            // Tab Content
            when (uiState.merchantTab) {
                // 0: INCOMING BOQS
                0 -> {
                    item {
                        Text(
                            text = "طلبات المقايسات الواردة للتسعير (${boqRequests.size})",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = RoyalNavyPrimary
                        )
                    }

                    if (boqRequests.isEmpty()) {
                        item {
                            Surface(
                                color = PureWhite,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Box(modifier = Modifier.padding(32.dp), contentAlignment = Alignment.Center) {
                                    Text("لا توجد مقايسات جديدة في نطاق تغطيتك حالياً", color = TextMuted, fontSize = 13.sp)
                                }
                            }
                        }
                    } else {
                        items(boqRequests) { boq ->
                            ElevatedCard(
                                colors = CardDefaults.elevatedCardColors(containerColor = PureWhite),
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
                                            text = "مقايسة رقم: ${boq.boqNumber}",
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = RoyalNavyPrimary
                                        )
                                        StatusBadge(
                                            text = "متبقي 85 دقيقة للرد",
                                            color = AmberWarning
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(6.dp))

                                    Text(
                                        text = "العميل: ${boq.customerName} • ${boq.deliveryCity} - ${boq.deliveryAddress}",
                                        fontSize = 12.sp,
                                        color = TextSecondary
                                    )

                                    Spacer(modifier = Modifier.height(10.dp))

                                    Text("الأصناف المطلوبة بالمقايسة:", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    boq.items.forEach { item ->
                                        Text(
                                            text = "• ${item.productNameAr} - ${item.quantity} ${item.unit} (مقاس: ${item.size})",
                                            fontSize = 11.sp,
                                            color = TextPrimary,
                                            modifier = Modifier.padding(vertical = 2.dp)
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(12.dp))

                                    val existingMerchantOffer = boq.offers.find { it.merchantId == currentMerchant.id }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = existingMerchantOffer?.let {
                                                "عرضك الحالي: خصم ${String.format(Locale.US, "%.1f", it.items.firstOrNull()?.discountPercent ?: 0.0)}% • الإجمالي ${String.format(Locale.US, "%,.0f", it.grandTotal)} ج.م"
                                            } ?: "بانتظار تسعير التاجر",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (existingMerchantOffer != null) EmeraldSuccess else AmberWarning,
                                            modifier = Modifier.weight(1f)
                                        )

                                        Spacer(modifier = Modifier.width(8.dp))

                                        Button(
                                            onClick = { activeBoqForOfferEdit = boq },
                                            colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = RoyalNavyPrimary),
                                            shape = RoundedCornerShape(8.dp),
                                            modifier = Modifier.defaultMinSize(minHeight = 40.dp)
                                        ) {
                                            Text(
                                                text = if (existingMerchantOffer != null) "تعديل العرض والخصم" else "تقديم عرض سعر",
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

                // 1: INVENTORY & STOCK
                1 -> {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "مخزون المحل والأرصدة الفعلية",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = RoyalNavyPrimary
                            )

                            Button(
                                onClick = { viewModel.setShowNewStockMovementDialog(true) },
                                colors = ButtonDefaults.buttonColors(containerColor = RoyalNavyPrimary, contentColor = PureWhite),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("حركة مخزنية", fontSize = 11.sp)
                            }
                        }
                    }

                    items(merchantInventory) { item ->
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
                                        Text(
                                            text = item.productNameAr,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = RoyalNavyPrimary
                                        )
                                        Text(
                                            text = "كود: ${item.sku} • القسم: ${item.categoryNameAr}",
                                            fontSize = 10.sp,
                                            color = TextMuted
                                        )
                                    }

                                    IconButton(onClick = { selectedItemForPriceEdit = item }) {
                                        Icon(Icons.Default.Edit, contentDescription = "تعديل السعر والخصم", tint = GoldAccentDark)
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                // Stock breakdown row: Actual, Reserved, Available
                                Surface(
                                    color = SlateBackground,
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(8.dp),
                                        horizontalArrangement = Arrangement.SpaceAround
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text("الفعلي بالمخزن", fontSize = 9.sp, color = TextMuted)
                                            Text("${item.actualStock}", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                        }
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text("المحجوز لمقايسات", fontSize = 9.sp, color = CrimsonError)
                                            Text("${item.reservedStock}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = CrimsonError)
                                        }
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text("المتاح للبيع", fontSize = 9.sp, color = EmeraldSuccess)
                                            Text("${item.availableStock}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = EmeraldSuccess)
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "سعر البيع: ${String.format("%,.0f", item.salePrice)} ج.م (خصم: ${item.discountPercent.toInt()}%)",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = RoyalNavyPrimary
                                    )
                                    Text(
                                        text = "الصافي: ${String.format("%,.0f", item.effectivePrice)} ج.م",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = GoldAccentDark
                                    )
                                }
                            }
                        }
                    }
                }

                // 2: PURCHASES & SUPPLIERS
                2 -> {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "سجل الموردين وفواتير الشراء",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = RoyalNavyPrimary
                            )

                            Button(
                                onClick = { viewModel.setShowNewPurchaseDialog(true) },
                                colors = ButtonDefaults.buttonColors(containerColor = RoyalNavyPrimary, contentColor = PureWhite),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("فاتورة شراء", fontSize = 11.sp)
                            }
                        }
                    }

                    item {
                        Text("الموردون المعتمدون:", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }

                    items(suppliers) { sup ->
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
                                Column {
                                    Text(sup.nameAr, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = RoyalNavyPrimary)
                                    Text("هاتف: ${sup.phone} • ${sup.city}", fontSize = 11.sp, color = TextSecondary)
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text("المستحق للمورد:", fontSize = 9.sp, color = TextMuted)
                                    Text(
                                        String.format("%,.0f ج.م", sup.currentBalanceOwed),
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (sup.currentBalanceOwed > 0) CrimsonError else EmeraldSuccess
                                    )
                                }
                            }
                        }
                    }

                    item {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text("فواتير المشتريات الأخيرة:", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }

                    if (purchaseInvoices.isEmpty()) {
                        item {
                            Text("لا توجد فواتير شراء مسجلة حالياً", color = TextMuted, fontSize = 12.sp)
                        }
                    } else {
                        items(purchaseInvoices) { inv ->
                            Surface(
                                color = PureWhite,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(inv.id, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                        Text(inv.paymentTerms, fontSize = 11.sp, color = GoldAccentDark, fontWeight = FontWeight.Bold)
                                    }
                                    Text("المورد: ${inv.supplierNameAr} • تاريخ: ${inv.date}", fontSize = 11.sp, color = TextSecondary)
                                    Text("الأصناف: ${inv.itemsSummary}", fontSize = 11.sp, color = TextPrimary)
                                    Divider(modifier = Modifier.padding(vertical = 4.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("الإجمالي: ${String.format("%,.0f ج.م", inv.totalAmount)}", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        Text("المدفوع: ${String.format("%,.0f ج.م", inv.paidAmount)}", fontSize = 11.sp, color = EmeraldSuccess)
                                    }
                                }
                            }
                        }
                    }
                }

                // 3: ACCOUNTING & TREASURY
                3 -> {
                    item {
                        Text(
                            text = "دفتر الحسابات والخزينة والأرباح للتاجر",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = RoyalNavyPrimary
                        )
                    }

                    item {
                        ElevatedCard(
                            colors = CardDefaults.elevatedCardColors(containerColor = PureWhite),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column {
                                        Text("رصيد الخزينة النقدية:", fontSize = 11.sp, color = TextMuted)
                                        Text(String.format("%,.0f ج.م", accounting.treasuryCashBalance), fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = RoyalNavyPrimary)
                                    }
                                    Column {
                                        Text("رصيد الحساب البنكي:", fontSize = 11.sp, color = TextMuted)
                                        Text(String.format("%,.0f ج.م", accounting.bankAccountBalance), fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = EmeraldSuccess)
                                    }
                                }

                                Divider(modifier = Modifier.padding(vertical = 12.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("إجمالي المبيعات السنوية:", fontSize = 11.sp)
                                    Text(String.format("%,.0f ج.م", accounting.totalSalesYtd), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("تكلفة البضاعة المباعة (COGS):", fontSize = 11.sp)
                                    Text(String.format("-%,.0f ج.م", accounting.cogsYtd), fontSize = 11.sp, color = CrimsonError)
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("المصروفات التشغيلية للمحل:", fontSize = 11.sp)
                                    Text(String.format("-%,.0f ج.م", accounting.operationalExpenses), fontSize = 11.sp, color = CrimsonError)
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("عمولات المنصة المستقطعة:", fontSize = 11.sp)
                                    Text(String.format("-%,.0f ج.م", accounting.platformCommissionsDeducted), fontSize = 11.sp, color = CrimsonError)
                                }

                                Divider(modifier = Modifier.padding(vertical = 8.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("صافي الربح الفعلي:", fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
                                    Text(
                                        String.format("%,.0f ج.م", accounting.netProfit),
                                        fontSize = 17.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = EmeraldSuccess
                                    )
                                }
                            }
                        }
                    }

                    item {
                        Surface(
                            color = GoldAccent.copy(alpha = 0.1f),
                            shape = RoundedCornerShape(10.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, GoldAccentDark.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text("مستحقات المنصة المعلقة للتسوية:", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = RoyalNavyPrimary)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "${String.format("%,.0f ج.م", accounting.pendingPlatformSettlement)} جاهزة للصرف إلى حسابك البنكي يوم الخميس القادم",
                                    fontSize = 11.sp,
                                    color = TextPrimary
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Edit Price & Discount Dialog
    if (selectedItemForPriceEdit != null) {
        val item = selectedItemForPriceEdit!!
        var priceInput by remember { mutableStateOf("${item.salePrice.toInt()}") }
        var discountInput by remember { mutableStateOf("${item.discountPercent.toInt()}") }

        Dialog(onDismissRequest = { selectedItemForPriceEdit = null }) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = PureWhite,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text("تعديل سعر البيع والخصم للمحل", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = RoyalNavyPrimary)
                    Text(item.productNameAr, fontSize = 12.sp, color = TextSecondary)

                    Spacer(modifier = Modifier.height(14.dp))

                    OutlinedTextField(
                        value = priceInput,
                        onValueChange = { priceInput = it },
                        label = { Text("سعر البيع الأساسي (ج.م)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = discountInput,
                        onValueChange = { discountInput = it },
                        label = { Text("نسبة الخصم المقدم للعملاء (%)") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = {
                            val p = priceInput.toDoubleOrNull() ?: item.salePrice
                            val d = discountInput.toDoubleOrNull() ?: item.discountPercent
                            viewModel.updatePriceAndDiscount(item.id, p, d)
                            selectedItemForPriceEdit = null
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = RoyalNavyPrimary)
                    ) {
                        Text("حفظ التحديثات", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    // New Stock Movement Dialog
    if (uiState.showNewStockMovementDialog) {
        var selectedProduct by remember { mutableStateOf(merchantInventory.firstOrNull()) }
        var movementType by remember { mutableStateOf(MovementType.PURCHASE_RECEIPT) }
        var quantityInput by remember { mutableStateOf("10") }
        var refDocInput by remember { mutableStateOf("DOC-${(1000..9999).random()}") }
        var noteInput by remember { mutableStateOf("استلام بضاعة جديدة بالمخزن") }

        Dialog(onDismissRequest = { viewModel.setShowNewStockMovementDialog(false) }) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = PureWhite,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text("تسجيل حركة مخزنية جديدة", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = RoyalNavyPrimary)
                    Text("يمنع تعديل الأرصدة بدون حركة مخزنية رسمية موثقة", fontSize = 11.sp, color = TextMuted)

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = quantityInput,
                        onValueChange = { quantityInput = it },
                        label = { Text("الكمية") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = refDocInput,
                        onValueChange = { refDocInput = it },
                        label = { Text("رقم المستند / الفاتورة المرتبطة") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = noteInput,
                        onValueChange = { noteInput = it },
                        label = { Text("ملاحظات الحركة المخزنية") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = {
                            if (selectedProduct != null) {
                                viewModel.addStockMovement(
                                    productId = selectedProduct!!.productId,
                                    productName = selectedProduct!!.productNameAr,
                                    type = movementType,
                                    qty = quantityInput.toIntOrNull() ?: 1,
                                    refDoc = refDocInput,
                                    note = noteInput
                                )
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalNavyPrimary, contentColor = PureWhite)
                    ) {
                        Text("اعتماد الحركة المخزنية", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    // New Purchase Invoice Dialog
    if (uiState.showNewPurchaseDialog) {
        var supplierName by remember { mutableStateOf("التوكيلات الألمانية للتجارة") }
        var totalInput by remember { mutableStateOf("25000") }
        var paidInput by remember { mutableStateOf("15000") }
        var terms by remember { mutableStateOf("جزئي") }
        var summary by remember { mutableStateOf("مواسير وخلاطات ألمانية") }

        Dialog(onDismissRequest = { viewModel.setShowNewPurchaseDialog(false) }) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = PureWhite,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text("تسجيل فاتورة شراء من مورد", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = RoyalNavyPrimary)
                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = supplierName,
                        onValueChange = { supplierName = it },
                        label = { Text("اسم المورد / الشركة") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(
                            value = totalInput,
                            onValueChange = { totalInput = it },
                            label = { Text("إجمالي الفاتورة (ج.م)") },
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = paidInput,
                            onValueChange = { paidInput = it },
                            label = { Text("المدفوع نقداً (ج.م)") },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = summary,
                        onValueChange = { summary = it },
                        label = { Text("بيان الأصناف المشتراة") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = {
                            viewModel.createPurchaseInvoice(
                                supplierId = "sup_new",
                                supplierName = supplierName,
                                total = totalInput.toDoubleOrNull() ?: 0.0,
                                paid = paidInput.toDoubleOrNull() ?: 0.0,
                                terms = terms,
                                summary = summary
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccess, contentColor = PureWhite)
                    ) {
                        Text("حفظ الفاتورة وتحديث المخزون", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    // Merchant BOQ Offer & Discount Editor Dialog
    if (activeBoqForOfferEdit != null) {
        val targetBoq = activeBoqForOfferEdit!!
        val existingOffer = targetBoq.offers.find { it.merchantId == currentMerchant.id }
        val initialDiscount = existingOffer?.items?.firstOrNull()?.discountPercent ?: 10.0
        var discountInput by remember(targetBoq.id) { mutableStateOf(String.format(Locale.US, "%.1f", initialDiscount)) }
        var shippingInput by remember(targetBoq.id) { mutableStateOf("${(existingOffer?.shippingCost ?: 60.0).toInt()}") }
        var prepTimeInput by remember(targetBoq.id) { mutableStateOf(existingOffer?.prepTimeHours ?: currentMerchant.prepTimeHours) }
        var notesInput by remember(targetBoq.id) { mutableStateOf(existingOffer?.notes ?: "بضاعة أصلية معتمدة جاهزة للشحن") }

        Dialog(onDismissRequest = { activeBoqForOfferEdit = null }) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = PureWhite,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "تسعير المقايسة وتحديد الخصم",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = RoyalNavyPrimary
                    )
                    Text(
                        text = "${targetBoq.boqNumber} • ${targetBoq.customerName} (${targetBoq.items.size} أصناف)",
                        fontSize = 11.sp,
                        color = TextSecondary
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = discountInput,
                            onValueChange = { discountInput = it },
                            label = { Text("نسبة الخصم (%)", fontSize = 11.sp) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = shippingInput,
                            onValueChange = { shippingInput = it },
                            label = { Text("الشحن (ج.م)", fontSize = 11.sp) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = prepTimeInput,
                        onValueChange = { prepTimeInput = it },
                        label = { Text("مدة التجهيز والتوصيل", fontSize = 11.sp) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = notesInput,
                        onValueChange = { notesInput = it },
                        label = { Text("ملاحظات العرض للعميل", fontSize = 11.sp) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { activeBoqForOfferEdit = null },
                            modifier = Modifier.weight(1f).defaultMinSize(minHeight = 46.dp)
                        ) {
                            Text("إلغاء")
                        }
                        Button(
                            onClick = {
                                viewModel.submitMerchantBoqOffer(
                                    boqId = targetBoq.id,
                                    discountPercent = discountInput.toDoubleOrNull() ?: 10.0,
                                    shippingCost = shippingInput.toDoubleOrNull() ?: 60.0,
                                    prepTimeHours = prepTimeInput,
                                    notes = notesInput
                                )
                                activeBoqForOfferEdit = null
                            },
                            modifier = Modifier.weight(1f).defaultMinSize(minHeight = 46.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = RoyalNavyPrimary)
                        ) {
                            Text("إرسال العرض", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
