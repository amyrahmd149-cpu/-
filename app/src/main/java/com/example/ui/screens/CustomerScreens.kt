package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.data.model.*
import com.example.ui.PlumbingMarketViewModel
import com.example.ui.components.*
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun CustomerPortalView(viewModel: PlumbingMarketViewModel) {
    val uiState by viewModel.uiState.collectAsState()
    val categories by viewModel.categories.collectAsState()
    val products by viewModel.products.collectAsState()
    val draftBoqItems by viewModel.draftBoqItems.collectAsState()
    val boqRequests by viewModel.boqRequests.collectAsState()
    val orders by viewModel.orders.collectAsState()
    val platformMetrics by viewModel.platformMetrics.collectAsState()

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = PureWhite,
                tonalElevation = 8.dp,
                windowInsets = WindowInsets.navigationBars
            ) {
                NavigationBarItem(
                    selected = uiState.customerTab == 0,
                    onClick = { viewModel.setCustomerTab(0) },
                    icon = { Icon(Icons.Default.Engineering, contentDescription = null) },
                    label = { Text("تأسيس وتشطيب", fontSize = 10.sp, maxLines = 1, softWrap = false) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = RoyalNavyPrimary,
                        selectedTextColor = RoyalNavyPrimary,
                        indicatorColor = GoldAccentLight
                    )
                )
                NavigationBarItem(
                    selected = uiState.customerTab == 1,
                    onClick = { viewModel.setCustomerTab(1) },
                    icon = {
                        BadgedBox(
                            badge = {
                                if (draftBoqItems.isNotEmpty() || boqRequests.isNotEmpty()) {
                                    Badge(containerColor = GoldAccentDark) {
                                        Text("${draftBoqItems.size + boqRequests.size}")
                                    }
                                }
                            }
                        ) {
                            Icon(Icons.Default.Assignment, contentDescription = null)
                        }
                    },
                    label = { Text("المقايسات", fontSize = 10.sp, maxLines = 1, softWrap = false) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = RoyalNavyPrimary,
                        selectedTextColor = RoyalNavyPrimary,
                        indicatorColor = GoldAccentLight
                    )
                )
                NavigationBarItem(
                    selected = uiState.customerTab == 2,
                    onClick = { viewModel.setCustomerTab(2) },
                    icon = {
                        BadgedBox(
                            badge = {
                                if (orders.isNotEmpty()) {
                                    Badge(containerColor = EmeraldSuccess) {
                                        Text("${orders.size}")
                                    }
                                }
                            }
                        ) {
                            Icon(Icons.Default.LocalShipping, contentDescription = null)
                        }
                    },
                    label = { Text("طلباتي", fontSize = 10.sp, maxLines = 1, softWrap = false) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = RoyalNavyPrimary,
                        selectedTextColor = RoyalNavyPrimary,
                        indicatorColor = GoldAccentLight
                    )
                )
                NavigationBarItem(
                    selected = uiState.customerTab == 3,
                    onClick = { viewModel.setCustomerTab(3) },
                    icon = { Icon(Icons.Default.HeadsetMic, contentDescription = null) },
                    label = { Text("الدعم", fontSize = 10.sp, maxLines = 1, softWrap = false) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = RoyalNavyPrimary,
                        selectedTextColor = RoyalNavyPrimary,
                        indicatorColor = GoldAccentLight
                    )
                )
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(SlateBackground)
        ) {
            when (uiState.customerTab) {
                0 -> DirectFoundationAndFinishingView(
                    viewModel = viewModel
                )
                1 -> CustomerBOQScreen(
                    viewModel = viewModel,
                    draftItems = draftBoqItems,
                    boqRequests = boqRequests,
                    currencySymbol = platformMetrics.selectedCurrencySymbol
                )
                2 -> CustomerOrdersScreen(
                    viewModel = viewModel,
                    orders = orders,
                    currencySymbol = platformMetrics.selectedCurrencySymbol
                )
                3 -> CustomerSupportScreen()
            }
        }
    }

    // Dialogs & Sheets
    if (uiState.selectedProductForDetail != null) {
        ProductDetailDialog(
            product = uiState.selectedProductForDetail!!,
            currencySymbol = platformMetrics.selectedCurrencySymbol,
            onDismiss = { viewModel.openProductDetail(null) },
            onAddToBoq = { product, qty, size ->
                viewModel.addProductToDraftBoq(product, qty, size)
                viewModel.openProductDetail(null)
            }
        )
    }

    if (uiState.showCreateBoqDialog) {
        CreateBOQSheetDialog(
            draftItems = draftBoqItems,
            onDismiss = { viewModel.setShowCreateBoqDialog(false) },
            onUpdateQty = { id, qty -> viewModel.updateDraftItemQuantity(id, qty) },
            onRemove = { id -> viewModel.removeDraftItem(id) },
            onAddCustomItem = { name, cat, size, qty, unit, note ->
                viewModel.addCustomItemToDraftBoq(name, cat, size, qty, unit, note)
            },
            onSubmit = { name, phone, city, address, strategy ->
                viewModel.submitDraftBOQ(name, phone, city, address, strategy)
            }
        )
    }

    if (uiState.activeBOQForOffers != null) {
        BOQOffersDialog(
            boq = uiState.activeBOQForOffers!!,
            currencySymbol = platformMetrics.selectedCurrencySymbol,
            onDismiss = { viewModel.openBOQOffers(null) },
            onSelectOffer = { boq, offer ->
                viewModel.initiateCheckout(boq, offer)
            }
        )
    }

    if (uiState.showCheckoutDialog && uiState.selectedOfferForCheckout != null && uiState.selectedBoqForCheckout != null) {
        CheckoutConfirmationDialog(
            boq = uiState.selectedBoqForCheckout!!,
            offer = uiState.selectedOfferForCheckout!!,
            currencySymbol = platformMetrics.selectedCurrencySymbol,
            onDismiss = { viewModel.setShowCheckoutDialog(false) },
            onConfirm = { paymentMethod ->
                viewModel.confirmOrderCheckout(paymentMethod)
            }
        )
    }

    if (uiState.activeOrderForInvoice != null) {
        OfficialTaxInvoiceDialog(
            order = uiState.activeOrderForInvoice!!,
            currencySymbol = platformMetrics.selectedCurrencySymbol,
            onDismiss = { viewModel.openOrderInvoice(null) }
        )
    }

    if (uiState.showReviewDialogForOrder != null) {
        OrderReviewDialog(
            order = uiState.showReviewDialogForOrder!!,
            onDismiss = { viewModel.setShowReviewDialog(null) },
            onSubmitReview = { orderId, rating, note ->
                viewModel.submitOrderRating(orderId, rating, note)
            }
        )
    }
}

// ==========================================
// 1. CATALOG TAB
// ==========================================
@Composable
fun CustomerCatalogScreen(
    viewModel: PlumbingMarketViewModel,
    categories: List<ProductCategory>,
    products: List<MasterProduct>,
    currencySymbol: String,
    draftCount: Int
) {
    val uiState by viewModel.uiState.collectAsState()

    val filteredProducts = remember(products, uiState.searchQuery, uiState.selectedCategoryId, uiState.selectedBrand) {
        products.filter { p ->
            val matchQuery = uiState.searchQuery.isBlank() ||
                    p.nameAr.contains(uiState.searchQuery, ignoreCase = true) ||
                    p.sku.contains(uiState.searchQuery, ignoreCase = true) ||
                    p.brand.contains(uiState.searchQuery, ignoreCase = true) ||
                    p.sizes.any { it.contains(uiState.searchQuery, ignoreCase = true) }

            val matchCategory = uiState.selectedCategoryId == null || p.categoryId == uiState.selectedCategoryId
            val matchBrand = uiState.selectedBrand == null || p.brand == uiState.selectedBrand

            matchQuery && matchCategory && matchBrand
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        // Hero Showroom Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.hero_banner),
                    contentDescription = "معرض الأدوات الصحية والسباكة",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                // Gradient overlay
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            androidx.compose.ui.graphics.Brush.verticalGradient(
                                listOf(Color.Transparent, RoyalNavyPrimary.copy(alpha = 0.9f))
                            )
                        )
                )

                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp)
                ) {
                    Surface(
                        color = GoldAccent,
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text(
                            text = "سوق التوريدات المباشر",
                            color = RoyalNavyPrimary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "وفر حتى 25% مع نظام المقايسات الذكية",
                        color = PureWhite,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "عروض تسعير فورية من كبار وكلاء الأدوات الصحية والسباكة",
                        color = BorderSubtle,
                        fontSize = 11.sp
                    )
                }
            }
        }

        // Search Bar
        item {
            Column(modifier = Modifier.padding(16.dp)) {
                OutlinedTextField(
                    value = uiState.searchQuery,
                    onValueChange = { viewModel.setSearchQuery(it) },
                    placeholder = { Text("ابحث باسم المنتج، الكود SKU، الماركة أو المقاس...", fontSize = 12.sp) },
                    leadingIcon = {
                        Icon(Icons.Default.Search, contentDescription = null, tint = GoldAccentDark)
                    },
                    trailingIcon = {
                        if (uiState.searchQuery.isNotBlank()) {
                            IconButton(onClick = { viewModel.setSearchQuery("") }) {
                                Icon(Icons.Default.Close, contentDescription = "مسح")
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("catalog_search_bar"),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GoldAccent,
                        unfocusedBorderColor = BorderSubtle,
                        focusedContainerColor = PureWhite,
                        unfocusedContainerColor = PureWhite
                    ),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Smart BOQ Promo CTA Card
                ElevatedCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { viewModel.setShowCreateBoqDialog(true) }
                        .testTag("create_boq_banner_btn"),
                    colors = CardDefaults.elevatedCardColors(containerColor = RoyalNavySecondary),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(GoldAccent),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PostAdd,
                                    contentDescription = null,
                                    tint = RoyalNavyPrimary,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "إنشاء مقايسة جديدة (BOQ)",
                                    color = PureWhite,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (draftCount > 0) "لديك $draftCount أصناف في المسودة • اضغط للإرسال" else "اطلب عروض أسعار وخصومات مخصصة من التجار",
                                    color = if (draftCount > 0) GoldAccentLight else BorderSubtle,
                                    fontSize = 11.sp
                                )
                            }
                        }

                        Icon(
                            imageVector = Icons.Default.ChevronLeft,
                            contentDescription = null,
                            tint = GoldAccent,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }
        }

        // 22 Categories Horizontal Scroll List
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "أقسام وتصنيفات السباكة (22 قسماً معتمداً)",
                        color = RoyalNavyPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    if (uiState.selectedCategoryId != null) {
                        TextButton(onClick = { viewModel.selectCategory(null) }) {
                            Text("عرض الكل", color = GoldAccentDark, fontSize = 12.sp)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 6.dp)
                ) {
                    items(categories) { cat ->
                        val isSelected = cat.id == uiState.selectedCategoryId
                        Surface(
                            color = if (isSelected) GoldAccent else PureWhite,
                            shape = RoundedCornerShape(20.dp),
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                if (isSelected) GoldAccentDark else BorderSubtle
                            ),
                            modifier = Modifier
                                .testTag("cat_chip_${cat.id}")
                                .clickable { viewModel.selectCategory(cat.id) }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = when {
                                        cat.id.contains("faucet") || cat.id.contains("mixer") -> Icons.Default.WaterDrop
                                        cat.id.contains("pipe") || cat.id.contains("drain") -> Icons.Default.LinearScale
                                        cat.id.contains("toilet") || cat.id.contains("bath") -> Icons.Default.Bathtub
                                        cat.id.contains("valve") -> Icons.Default.SettingsPower
                                        cat.id.contains("pump") -> Icons.Default.Speed
                                        cat.id.contains("filter") -> Icons.Default.FilterAlt
                                        cat.id.contains("heater") -> Icons.Default.LocalFireDepartment
                                        else -> Icons.Default.Handyman
                                    },
                                    contentDescription = null,
                                    tint = if (isSelected) RoyalNavyPrimary else TextSecondary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = cat.nameAr,
                                    color = if (isSelected) RoyalNavyPrimary else TextPrimary,
                                    fontSize = 12.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "المنتجات المتاحة (${filteredProducts.size})",
                    color = RoyalNavyPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "أسعار مرجعية رسمية",
                    color = TextMuted,
                    fontSize = 11.sp
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
        }

        // Products Grid
        item {
            if (filteredProducts.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.SearchOff,
                            contentDescription = null,
                            tint = TextMuted,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "لم يتم العثور على نتائج تطابق بحثك",
                            color = TextSecondary,
                            fontSize = 14.sp
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = { viewModel.setShowCreateBoqDialog(true) },
                            colors = ButtonDefaults.buttonColors(containerColor = GoldAccent)
                        ) {
                            Text("طلب تسعير صنف خاص في المقايسة", color = RoyalNavyPrimary, fontSize = 12.sp)
                        }
                    }
                }
            } else {
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    val chunked = filteredProducts.chunked(2)
                    chunked.forEach { pair ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(modifier = Modifier.weight(1f)) {
                                ProductGridCard(
                                    product = pair[0],
                                    currencySymbol = currencySymbol,
                                    onCardClick = { viewModel.openProductDetail(pair[0]) },
                                    onAddToBoqClick = { viewModel.addProductToDraftBoq(pair[0], 1) }
                                )
                            }
                            if (pair.size > 1) {
                                Box(modifier = Modifier.weight(1f)) {
                                    ProductGridCard(
                                        product = pair[1],
                                        currencySymbol = currencySymbol,
                                        onCardClick = { viewModel.openProductDetail(pair[1]) },
                                        onAddToBoqClick = { viewModel.addProductToDraftBoq(pair[1], 1) }
                                    )
                                }
                            } else {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 2. BOQ TAB
// ==========================================
@Composable
fun CustomerBOQScreen(
    viewModel: PlumbingMarketViewModel,
    draftItems: List<BOQItem>,
    boqRequests: List<SmartBOQ>,
    currencySymbol: String
) {
    var activeSubTab by remember { mutableStateOf(0) }

    Column(modifier = Modifier.fillMaxSize()) {
        // Sub-tabs bar in Royal Navy & Gold
        Surface(
            color = PureWhite,
            tonalElevation = 3.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    color = if (activeSubTab == 0) RoyalNavyPrimary else SlateBackground,
                    shape = RoundedCornerShape(10.dp),
                    border = if (activeSubTab == 0) null else androidx.compose.foundation.BorderStroke(1.dp, BorderSubtle),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("subtab_new_boq")
                        .clickable { activeSubTab = 0 }
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 10.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.PostAdd,
                            contentDescription = null,
                            tint = if (activeSubTab == 0) GoldAccent else TextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "نموذج مقايسة جديدة",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (activeSubTab == 0) PureWhite else TextSecondary
                        )
                    }
                }

                Surface(
                    color = if (activeSubTab == 1) RoyalNavyPrimary else SlateBackground,
                    shape = RoundedCornerShape(10.dp),
                    border = if (activeSubTab == 1) null else androidx.compose.foundation.BorderStroke(1.dp, BorderSubtle),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("subtab_boq_history")
                        .clickable { activeSubTab = 1 }
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 10.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        BadgedBox(
                            badge = {
                                if (boqRequests.isNotEmpty()) {
                                    Badge(containerColor = GoldAccentDark) { Text("${boqRequests.size}") }
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Assignment,
                                contentDescription = null,
                                tint = if (activeSubTab == 1) GoldAccent else TextSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "العروض والمقايسات",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (activeSubTab == 1) PureWhite else TextSecondary
                        )
                    }
                }
            }
        }

        if (activeSubTab == 0) {
            NewBOQScreen(viewModel = viewModel)
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Text(
                        text = "المقايسات المرسلة وعروض الأسعار المستلمة (${boqRequests.size})",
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
                    Box(modifier = Modifier.padding(24.dp), contentAlignment = Alignment.Center) {
                        Text("لا توجد مقايسات سابقة", color = TextMuted, fontSize = 13.sp)
                    }
                }
            }
        } else {
            items(boqRequests) { boq ->
                ElevatedCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("boq_card_${boq.id}")
                        .clickable { viewModel.openBOQOffers(boq) },
                    colors = CardDefaults.elevatedCardColors(containerColor = PureWhite),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = boq.boqNumber,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = RoyalNavyPrimary
                            )
                            StatusBadge(
                                text = boq.status.titleAr,
                                color = when (boq.status) {
                                    BOQStatus.ACCEPTED -> EmeraldSuccess
                                    BOQStatus.READY_FOR_SELECTION, BOQStatus.OFFERS_RECEIVED -> GoldAccentDark
                                    else -> TextSecondary
                                }
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = "العنوان: ${boq.deliveryCity} - ${boq.deliveryAddress}",
                            fontSize = 12.sp,
                            color = TextSecondary
                        )

                        Text(
                            text = "النمط: ${boq.strategy.titleAr} • ${boq.items.size} أصناف",
                            fontSize = 11.sp,
                            color = TextMuted
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                color = EmeraldSuccess.copy(alpha = 0.1f),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = "تم استلام ${boq.offers.size} عروض تجار",
                                    color = EmeraldSuccess,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }

                            Button(
                                onClick = { viewModel.openBOQOffers(boq) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = GoldAccent,
                                    contentColor = RoyalNavyPrimary
                                ),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                            ) {
                                Text("مقارنة العروض واختيار", fontSize = 11.sp, fontWeight = FontWeight.Bold)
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

// ==========================================
// 3. ORDERS TAB
// ==========================================
@Composable
fun CustomerOrdersScreen(
    viewModel: PlumbingMarketViewModel,
    orders: List<CustomerOrder>,
    currencySymbol: String
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = "الطلبات الحالية ومتابعة الشحنات (${orders.size})",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = RoyalNavyPrimary
            )
        }

        if (orders.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("لا توجد طلبات جارية حالياً", color = TextMuted, fontSize = 14.sp)
                }
            }
        } else {
            items(orders) { order ->
                ElevatedCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("order_card_${order.id}"),
                    colors = CardDefaults.elevatedCardColors(containerColor = PureWhite),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = order.orderNumber,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = RoyalNavyPrimary
                                )
                                Text(
                                    text = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale("ar")).format(Date(order.createdAt)),
                                    fontSize = 10.sp,
                                    color = TextMuted
                                )
                            }

                            StatusBadge(
                                text = order.orderStatus.titleAr,
                                color = when (order.orderStatus) {
                                    OrderStatus.DELIVERED -> EmeraldSuccess
                                    OrderStatus.OUT_FOR_DELIVERY -> GoldAccentDark
                                    else -> SkyBlueInfo
                                }
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = order.itemsDetails,
                            fontSize = 12.sp,
                            color = TextSecondary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        // Shipments & Courier Details
                        order.shipments.forEach { shp ->
                            Surface(
                                color = SlateBackground,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "التاجر: ${shp.merchantNameAr}",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = RoyalNavyPrimary
                                        )
                                        Text(
                                            text = shp.status.titleAr,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = GoldAccentDark
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "المندوب: ${shp.courierName} (${shp.courierPhone}) • كود: ${shp.trackingCode}",
                                        fontSize = 10.sp,
                                        color = TextSecondary
                                    )
                                    if (shp.proofOfDeliveryNote.isNotBlank()) {
                                        Text(
                                            text = "إثبات التسليم: ${shp.proofOfDeliveryNote}",
                                            fontSize = 10.sp,
                                            color = EmeraldSuccess,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "الإجمالي المدفوع:",
                                    fontSize = 10.sp,
                                    color = TextMuted
                                )
                                Text(
                                    text = String.format("%,.0f %s", order.grandTotal, currencySymbol),
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = RoyalNavyPrimary
                                )
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = { viewModel.openOrderInvoice(order) },
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                                    modifier = Modifier.height(34.dp)
                                ) {
                                    Icon(Icons.Default.ReceiptLong, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("الفاتورة", fontSize = 11.sp)
                                }

                                if (order.customerRating == null) {
                                    Button(
                                        onClick = { viewModel.setShowReviewDialog(order) },
                                        shape = RoundedCornerShape(8.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = RoyalNavyPrimary),
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                                        modifier = Modifier.height(34.dp)
                                    ) {
                                        Icon(Icons.Default.Star, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("تقييم", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                } else {
                                    Surface(
                                        color = GoldAccent.copy(alpha = 0.15f),
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(
                                            text = "تم التقييم: ★ ${order.customerRating}",
                                            fontSize = 11.sp,
                                            color = GoldAccentDark,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                                        )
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

// ==========================================
// 4. SUPPORT TAB
// ==========================================
@Composable
fun CustomerSupportScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "مركز خدمة العملاء والدعم الفني",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = RoyalNavyPrimary
        )
        Text(
            text = "فريق هندسي متخصص للإجابة على استشارات السباكة ومتابعة الطلبات",
            fontSize = 12.sp,
            color = TextSecondary
        )

        Spacer(modifier = Modifier.height(16.dp))

        ElevatedCard(
            colors = CardDefaults.elevatedCardColors(containerColor = PureWhite),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = EmeraldSuccess)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("ضمان الجودة وحماية المشتري", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "جميع التجار على منصة سباكة برو معتمدون بالسجل التجاري والبطاقة الضريبية. أموالك في أمان تام ولا تُسلّم للتاجر إلا بعد استلام الطلب ومطابقته للمواصفات.",
                    fontSize = 12.sp,
                    color = TextSecondary,
                    lineHeight = 18.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        ElevatedCard(
            colors = CardDefaults.elevatedCardColors(containerColor = PureWhite),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("قنوات الاتصال المباشرة:", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Spacer(modifier = Modifier.height(8.dp))
                Text("📞 الخط الساخن: 19822 (متاح يومياً من 8 ص حتى 10 م)", fontSize = 12.sp, color = TextPrimary)
                Spacer(modifier = Modifier.height(4.dp))
                Text("💬 واتساب الدعم الهندسي: 01009988776", fontSize = 12.sp, color = TextPrimary)
                Spacer(modifier = Modifier.height(4.dp))
                Text("✉️ البريد الإلكتروني: support@plumbingpro.com", fontSize = 12.sp, color = TextPrimary)
            }
        }
    }
}

// ==========================================
// 5. DIALOGS (Product Detail, BOQ, Checkout, Invoice, Review)
// ==========================================
@Composable
fun ProductDetailDialog(
    product: MasterProduct,
    currencySymbol: String,
    onDismiss: () -> Unit,
    onAddToBoq: (MasterProduct, Int, String) -> Unit
) {
    var quantity by remember { mutableStateOf(1) }
    var selectedSize by remember { mutableStateOf(product.sizes.firstOrNull() ?: "") }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = PureWhite,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = product.nameAr,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = RoyalNavyPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "إغلاق")
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "العلامة التجارية: ${product.brand} • المنشأ: ${product.originCountry} • كود: ${product.sku}",
                    fontSize = 11.sp,
                    color = TextSecondary
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = product.descriptionAr,
                    fontSize = 12.sp,
                    color = TextPrimary,
                    lineHeight = 18.sp
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Sizes
                if (product.sizes.isNotEmpty()) {
                    Text("اختر المقاس:", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(product.sizes) { size ->
                            val isSel = size == selectedSize
                            Surface(
                                color = if (isSel) GoldAccent else SlateBackground,
                                shape = RoundedCornerShape(8.dp),
                                border = androidx.compose.foundation.BorderStroke(
                                    1.dp,
                                    if (isSel) GoldAccentDark else BorderSubtle
                                ),
                                modifier = Modifier.clickable { selectedSize = size }
                            ) {
                                Text(
                                    text = size,
                                    fontSize = 11.sp,
                                    color = if (isSel) RoyalNavyPrimary else TextPrimary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }

                // Specifications
                Surface(
                    color = SlateBackground,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text("المواصفات الفنية:", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        product.specifications.forEach { (k, v) ->
                            Text("• $k: $v", fontSize = 11.sp, color = TextSecondary)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Quantity and Price
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LuxuryPriceTag(amount = product.priceForSize(selectedSize), currencySymbol = currencySymbol)

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { if (quantity > 1) quantity-- }) {
                            Icon(Icons.Default.RemoveCircleOutline, contentDescription = null)
                        }
                        Text(
                            text = "$quantity ${product.unit}",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        IconButton(onClick = { quantity++ }) {
                            Icon(Icons.Default.AddCircleOutline, contentDescription = null)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = { onAddToBoq(product, quantity, selectedSize) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = RoyalNavyPrimary),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Default.PostAdd, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("إضافة إلى المقايسة الذكية", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun CreateBOQSheetDialog(
    draftItems: List<BOQItem>,
    onDismiss: () -> Unit,
    onUpdateQty: (String, Int) -> Unit,
    onRemove: (String) -> Unit,
    onAddCustomItem: (String, String, String, Int, String, String) -> Unit,
    onSubmit: (String, String, String, String, BOQStrategy) -> Unit
) {
    var customerName by remember { mutableStateOf("م. كريم منصور") }
    var customerPhone by remember { mutableStateOf("01023456789") }
    var deliveryCity by remember { mutableStateOf("القاهرة") }
    var deliveryAddress by remember { mutableStateOf("التجمع الخامس، النرجس عمارات، فيلا 42") }
    var strategy by remember { mutableStateOf(BOQStrategy.SINGLE_MERCHANT) }

    var showCustomItemFields by remember { mutableStateOf(false) }
    var customName by remember { mutableStateOf("") }
    var customCategory by remember { mutableStateOf("لوازم وقطع خاصة") }
    var customSize by remember { mutableStateOf("قياسي") }
    var customQty by remember { mutableStateOf("1") }
    var customUnit by remember { mutableStateOf("قطعة") }
    var customNote by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = PureWhite,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp)
        ) {
            LazyColumn(modifier = Modifier.padding(18.dp)) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "إنشاء وإرسال المقايسة الذكية",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = RoyalNavyPrimary
                        )
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Default.Close, contentDescription = "إغلاق")
                        }
                    }
                    Text(
                        text = "تقوم المنصة بإرسال مقايستك للتجار المعتمدين لتلقي عروض الأسعار التنافسية",
                        fontSize = 11.sp,
                        color = TextSecondary
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }

                item {
                    Text("بيانات التوصيل والتواصل:", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(6.dp))

                    OutlinedTextField(
                        value = customerName,
                        onValueChange = { customerName = it },
                        label = { Text("اسم المهندس / العميل") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = customerPhone,
                        onValueChange = { customerPhone = it },
                        label = { Text("رقم الهاتف") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(
                            value = deliveryCity,
                            onValueChange = { deliveryCity = it },
                            label = { Text("المحافظة / المدينة") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = deliveryAddress,
                            onValueChange = { deliveryAddress = it },
                            label = { Text("العنوان بالتفصيل") },
                            modifier = Modifier.weight(2f),
                            singleLine = true
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Text("استراتيجية التوزيع على التجار:", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                }

                items(BOQStrategy.values()) { strat ->
                    val isSel = strat == strategy
                    Surface(
                        color = if (isSel) RoyalNavyPrimary.copy(alpha = 0.08f) else PureWhite,
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            if (isSel) RoyalNavyPrimary else BorderSubtle
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clickable { strategy = strat }
                    ) {
                        Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(selected = isSel, onClick = { strategy = strat })
                            Spacer(modifier = Modifier.width(6.dp))
                            Column {
                                Text(strat.titleAr, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                Text(strat.descriptionAr, fontSize = 10.sp, color = TextSecondary)
                            }
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("أصناف المقايسة (${draftItems.size}):", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        TextButton(onClick = { showCustomItemFields = !showCustomItemFields }) {
                            Text(if (showCustomItemFields) "إلغاء الإضافة" else "+ صنف خاص غير موجود", fontSize = 11.sp)
                        }
                    }

                    if (showCustomItemFields) {
                        Surface(
                            color = SlateBackground,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text("إضافة صنف خاص من خارج الكتالوج:", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                Spacer(modifier = Modifier.height(6.dp))
                                OutlinedTextField(
                                    value = customName,
                                    onValueChange = { customName = it },
                                    label = { Text("اسم الصنف أو الوصف") },
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    OutlinedTextField(
                                        value = customSize,
                                        onValueChange = { customSize = it },
                                        label = { Text("المقاس") },
                                        modifier = Modifier.weight(1f),
                                        singleLine = true
                                    )
                                    OutlinedTextField(
                                        value = customQty,
                                        onValueChange = { customQty = it },
                                        label = { Text("الكمية") },
                                        modifier = Modifier.weight(1f),
                                        singleLine = true
                                    )
                                    OutlinedTextField(
                                        value = customUnit,
                                        onValueChange = { customUnit = it },
                                        label = { Text("الوحدة") },
                                        modifier = Modifier.weight(1f),
                                        singleLine = true
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Button(
                                    onClick = {
                                        if (customName.isNotBlank()) {
                                            onAddCustomItem(
                                                customName,
                                                customCategory,
                                                customSize,
                                                customQty.toIntOrNull() ?: 1,
                                                customUnit,
                                                customNote
                                            )
                                            customName = ""
                                            showCustomItemFields = false
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = RoyalNavyPrimary)
                                ) {
                                    Text("حفظ الصنف في المقايسة", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    draftItems.forEach { item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .background(SlateBackground, RoundedCornerShape(6.dp))
                                .padding(8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${item.productNameAr} (${item.quantity} ${item.unit})",
                                fontSize = 12.sp,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(onClick = { onRemove(item.id) }, modifier = Modifier.size(24.dp)) {
                                Icon(Icons.Default.Close, contentDescription = null, tint = CrimsonError, modifier = Modifier.size(16.dp))
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    Button(
                        onClick = {
                            onSubmit(customerName, customerPhone, deliveryCity, deliveryAddress, strategy)
                        },
                        enabled = draftItems.isNotEmpty() && customerName.isNotBlank() && customerPhone.isNotBlank(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("confirm_submit_boq_btn"),
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalNavyPrimary, contentColor = PureWhite),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("إرسال المقايسة لتجار السباكة", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun BOQOffersDialog(
    boq: SmartBOQ,
    currencySymbol: String,
    onDismiss: () -> Unit,
    onSelectOffer: (SmartBOQ, BOQMerchantOffer) -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = PureWhite,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp)
        ) {
            LazyColumn(modifier = Modifier.padding(18.dp)) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "مقارنة عروض الأسعار",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = RoyalNavyPrimary
                        )
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Default.Close, contentDescription = "إغلاق")
                        }
                    }

                    Text(
                        text = "رقم المقايسة: ${boq.boqNumber} • ${boq.items.size} أصناف",
                        fontSize = 12.sp,
                        color = TextSecondary
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Live Timer simulation banner
                    Surface(
                        color = Color(0xFFFFFBEB),
                        shape = RoundedCornerShape(8.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, AmberWarning.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Timer, contentDescription = null, tint = AmberWarning)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "مهلة استلام العروض: متبقي 84 دقيقة • استلمت المنصة ${boq.offers.size} عروض حتى الآن",
                                fontSize = 11.sp,
                                color = TextPrimary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                }

                items(boq.offers) { offer ->
                    ElevatedCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp)
                            .testTag("offer_card_${offer.merchantId}"),
                        colors = CardDefaults.elevatedCardColors(containerColor = SlateBackground),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = offer.merchantNameAr,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = RoyalNavyPrimary
                                    )
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = "★ ${offer.merchantRating}",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = GoldAccentDark
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "• يبعد ${offer.distanceKm} كم • تجهيز: ${offer.prepTimeHours}",
                                            fontSize = 11.sp,
                                            color = TextSecondary
                                        )
                                    }
                                }

                                Surface(
                                    color = EmeraldSuccess.copy(alpha = 0.15f),
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = "متوفر 100%",
                                        color = EmeraldSuccess,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = offer.notes,
                                fontSize = 11.sp,
                                color = TextMuted
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            // Price Breakdown Table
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
                                        Text("إجمالي البضاعة الأصلي:", fontSize = 11.sp, color = TextSecondary)
                                        Text(String.format("%,.0f %s", offer.subtotal, currencySymbol), fontSize = 11.sp)
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("خصم التاجر الخاص:", fontSize = 11.sp, color = CrimsonError)
                                        Text(String.format("-%,.0f %s", offer.totalDiscount, currencySymbol), fontSize = 11.sp, color = CrimsonError, fontWeight = FontWeight.Bold)
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("تكلفة الشحن والتوصيل:", fontSize = 11.sp, color = TextSecondary)
                                        Text(String.format("%,.0f %s", offer.shippingCost, currencySymbol), fontSize = 11.sp)
                                    }
                                    Divider(modifier = Modifier.padding(vertical = 4.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("الإجمالي الكلي النهائي:", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        Text(
                                            String.format("%,.0f %s", offer.grandTotal, currencySymbol),
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = RoyalNavyPrimary
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Button(
                                onClick = { onSelectOffer(boq, offer) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("choose_offer_${offer.merchantId}"),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = GoldAccent,
                                    contentColor = RoyalNavyPrimary
                                ),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("اختيار هذا العرض وتأكيد الطلب", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CheckoutConfirmationDialog(
    boq: SmartBOQ,
    offer: BOQMerchantOffer,
    currencySymbol: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var selectedPaymentMethod by remember { mutableStateOf("فودافون كاش / إنستاباي") }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = PureWhite,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "تأكيد الطلب والدفع التجريبي",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = RoyalNavyPrimary
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "إغلاق")
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Surface(
                    color = SlateBackground,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("ملخص الفاتورة المعتمدة:", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("التاجر المورد: ${offer.merchantNameAr}", fontSize = 11.sp, color = TextSecondary)
                        Text("عنوان التسليم: ${boq.deliveryCity} - ${boq.deliveryAddress}", fontSize = 11.sp, color = TextSecondary)
                        Text("المبلغ الإجمالي: ${String.format("%,.0f %s", offer.grandTotal, currencySymbol)}", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = RoyalNavyPrimary)
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text("اختر وسيلة الدفع (محاكاة آمنة DEMO):", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                Spacer(modifier = Modifier.height(6.dp))

                val methods = listOf(
                    "فودافون كاش / إنستاباي",
                    "بطاقة ائتمانية Visa / Mastercard",
                    "الدفع نقداً عند استلام البضاعة"
                )

                methods.forEach { method ->
                    val isSel = method == selectedPaymentMethod
                    Surface(
                        color = if (isSel) GoldAccent.copy(alpha = 0.15f) else PureWhite,
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            if (isSel) GoldAccentDark else BorderSubtle
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 3.dp)
                            .clickable { selectedPaymentMethod = method }
                    ) {
                        Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(selected = isSel, onClick = { selectedPaymentMethod = method })
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(method, fontSize = 12.sp, fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = { onConfirm(selectedPaymentMethod) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("confirm_checkout_btn"),
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccess, contentColor = PureWhite),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("إتمام الطلب وبدء الشحن", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun OfficialTaxInvoiceDialog(
    order: CustomerOrder,
    currencySymbol: String,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = PureWhite,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp)
        ) {
            LazyColumn(modifier = Modifier.padding(20.dp)) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("فاتورة مبيعات ضريبية إلكترونية", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = RoyalNavyPrimary)
                            Text("رقم الفاتورة: ${order.orderNumber}", fontSize = 12.sp, color = TextMuted)
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Default.Close, contentDescription = "إغلاق")
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Surface(
                        color = SlateBackground,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text("بيانات الفاتورة:", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Text("العميل: ${order.customerName} (${order.customerPhone})", fontSize = 11.sp)
                            Text("العنوان: ${order.deliveryCity} - ${order.deliveryAddress}", fontSize = 11.sp)
                            Text("تاريخ الإصدار: ${SimpleDateFormat("yyyy/MM/dd", Locale.US).format(Date(order.createdAt))}", fontSize = 11.sp)
                            Text("طريقة السداد: ${order.paymentMethodAr}", fontSize = 11.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Text("بيانات الأصناف والتوريد:", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                }

                item {
                    Surface(
                        color = PureWhite,
                        border = androidx.compose.foundation.BorderStroke(1.dp, BorderSubtle),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(order.itemsDetails, fontSize = 12.sp, color = TextPrimary)
                            Divider(modifier = Modifier.padding(vertical = 8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("إجمالي البضاعة:", fontSize = 11.sp)
                                Text(String.format("%,.0f %s", order.productsTotal, currencySymbol), fontSize = 11.sp)
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("رسوم الشحن اللوجستي:", fontSize = 11.sp)
                                Text(String.format("%,.0f %s", order.shippingTotal, currencySymbol), fontSize = 11.sp)
                            }
                            Divider(modifier = Modifier.padding(vertical = 6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("الإجمالي الكلي النهائي:", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                Text(
                                    String.format("%,.0f %s", order.grandTotal, currencySymbol),
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = RoyalNavyPrimary
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Tax Stamp simulation
                    Surface(
                        color = EmeraldSuccess.copy(alpha = 0.08f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, EmeraldSuccess.copy(alpha = 0.4f)),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Verified, contentDescription = null, tint = EmeraldSuccess)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "فاتورة إلكترونية معتمدة عبر منصة سباكة برو ومسجلة بسجل المعاملات الضريبية",
                                fontSize = 10.sp,
                                color = TextPrimary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun OrderReviewDialog(
    order: CustomerOrder,
    onDismiss: () -> Unit,
    onSubmitReview: (String, Float, String) -> Unit
) {
    var rating by remember { mutableStateOf(5f) }
    var note by remember { mutableStateOf("خدمة ممتازة والتسليم في الموعد والخامات أصلية 100%") }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = PureWhite,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = "تقييم التاجر والشحن",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = RoyalNavyPrimary
                )
                Text(
                    text = "للطلب رقم: ${order.orderNumber}",
                    fontSize = 12.sp,
                    color = TextSecondary
                )

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    (1..5).forEach { star ->
                        IconButton(onClick = { rating = star.toFloat() }) {
                            Icon(
                                imageVector = if (star <= rating) Icons.Default.Star else Icons.Outlined.StarBorder,
                                contentDescription = null,
                                tint = GoldAccent,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("اكتب تعليقك حول جودة الخامات والتوصيل") },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 3
                )

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = { onSubmitReview(order.id, rating, note) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = RoyalNavyPrimary),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("إرسال التقييم", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
