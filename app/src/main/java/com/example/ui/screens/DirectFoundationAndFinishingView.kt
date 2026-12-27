package com.example.ui.screens

import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.model.BOQItem
import com.example.data.model.MasterProduct
import com.example.ui.PlumbingMarketViewModel
import com.example.ui.theme.*

private fun normalizeArabicForSearch(input: String): String {
    return input.trim()
        .replace('أ', 'ا')
        .replace('إ', 'ا')
        .replace('آ', 'ا')
        .replace('ة', 'ه')
        .replace('ى', 'ي')
        .lowercase()
}

enum class WorkStage(val key: String, val titleAr: String, val subtitleAr: String) {
    FOUNDATION("FOUNDATION", "تأسيس سباكة", "هوم بلاست، بي ار، كيسيل وديما ثيرم"),
    FINISHING("FINISHING", "تشطيب وديكور", "قواعد، أحواض، خلاطات هوايي ومحابس")
}

@Composable
fun DirectFoundationAndFinishingView(
    viewModel: PlumbingMarketViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val products by viewModel.products.collectAsState()
    val priceLists by viewModel.priceLists.collectAsState()
    val draftItems by viewModel.draftBoqItems.collectAsState()

    // 1. Primary choice: تأسيس OR تشطيب
    var selectedStage by remember { mutableStateOf(WorkStage.FOUNDATION) }

    // 2. Dynamic Company / Price List filter key ("ALL" or PriceListMetadata.companyKey)
    var selectedListFilterKey by remember { mutableStateOf("ALL") }

    // 3. Sub-category filter
    var selectedCategoryFilter by remember { mutableStateOf("الكل") }

    // 4. Search query within items
    var itemSearchQuery by remember { mutableStateOf("") }

    // 5. Invoice Preview Modal State
    var showInvoicePreviewDialog by remember { mutableStateOf(false) }

    // 6. Custom Direct Number Entry Dialog State
    var productForCustomQtyDialog by remember { mutableStateOf<MasterProduct?>(null) }
    var customQtyInputText by remember { mutableStateOf("") }
    var customQtySelectedSize by remember { mutableStateOf("") }

    // Active stage price lists
    val stagePriceLists = remember(priceLists, selectedStage) {
        priceLists.filter { it.workStage == selectedStage.key }
    }
    val foundationListsCount = remember(priceLists) { priceLists.count { it.workStage == "FOUNDATION" } }
    val finishingListsCount = remember(priceLists) { priceLists.count { it.workStage == "FINISHING" } }
    val context = LocalContext.current

    // Filter products based on selected stage, price list/company, category, and search
    val filteredProducts = remember(products, selectedStage, selectedListFilterKey, selectedCategoryFilter, itemSearchQuery) {
        val normQuery = normalizeArabicForSearch(itemSearchQuery)
        products.filter { p ->
            val resolvedIsFoundation = when (p.workStage) {
                "FOUNDATION" -> true
                "FINISHING" -> false
                else -> p.categoryId.contains("pipe") || p.categoryId.contains("drain") ||
                    p.categoryId.contains("elbow") || p.categoryId.contains("tee") ||
                    p.categoryId.contains("bushing") || p.categoryId.contains("install") ||
                    p.sku.startsWith("HP-") || p.sku.startsWith("EGIC-") || p.sku.startsWith("DIMA-")
            }

            val matchStage = if (selectedStage == WorkStage.FOUNDATION) resolvedIsFoundation else !resolvedIsFoundation

            val matchCompany = if (selectedListFilterKey == "ALL") {
                true
            } else {
                viewModel.repository.isProductInPriceList(p, selectedListFilterKey)
            }

            val matchCategory = when (selectedCategoryFilter) {
                "مواسير تغذية PPR" -> p.categoryId.contains("ppr")
                "أكواع وتيهات" -> p.categoryId.contains("elbow") || p.categoryId.contains("tee")
                "جلب وسن نحاس" -> p.categoryId.contains("bushing") || p.categoryId.contains("fitting")
                "محابس وبطاريات" -> p.categoryId.contains("valve")
                "صرف ومواسير PVC/UPVC" -> p.categoryId.contains("drain") || p.categoryId.contains("upvc") || p.categoryId.contains("pvc")
                "صفايات وبيبات" -> p.nameAr.contains("بيب") || p.nameAr.contains("صفاي") || p.nameAr.contains("تفتيش")
                "عزل وغراء" -> p.categoryId.contains("install")
                "أطقم وقواعد حمامات" -> p.categoryId.contains("bath") || p.categoryId.contains("toilet")
                "أحواض ومغاسل" -> p.categoryId.contains("washbasin") || p.nameAr.contains("حوض")
                "خلاطات ومسطرة دش" -> p.categoryId.contains("mixer") || p.categoryId.contains("faucet") || p.nameAr.contains("خلاط") || p.nameAr.contains("دش")
                "محابس وبلف تشطيب" -> p.categoryId.contains("valve") || p.nameAr.contains("محبس") || p.nameAr.contains("بلف") || p.nameAr.contains("شيك")
                "إكسسوارات وخزانات دفن" -> p.categoryId.contains("accessories") || p.categoryId.contains("filter") || p.nameAr.contains("خزان")
                else -> true
            }

            val matchSearch = normQuery.isBlank() ||
                normalizeArabicForSearch(p.nameAr).contains(normQuery) ||
                p.sku.contains(itemSearchQuery.trim(), ignoreCase = true) ||
                normalizeArabicForSearch(p.brand).contains(normQuery) ||
                p.sizes.any { normalizeArabicForSearch(it).contains(normQuery) }

            matchStage && matchCompany && matchCategory && matchSearch
        }
    }

    // Calculate total bill amount and count from draft items
    val totalBillItemsCount = draftItems.sumOf { it.quantity }
    val estimatedBillTotal = remember(draftItems, products) {
        draftItems.sumOf { item ->
            val refPrice = products.find { it.id == item.productId }?.priceForSize(item.size) ?: 50.0
            refPrice * item.quantity
        }
    }

    Box(modifier = modifier.fillMaxSize().background(SlateBackground)) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 14.dp, bottom = 110.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // ==========================================
            // STEP 1: Main Choice (تأسيس vs تشطيب)
            // ==========================================
            item {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "اختر مرحلة العمل:",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = RoyalNavyPrimary
                        )
                        if (draftItems.isNotEmpty()) {
                            Surface(
                                color = GoldAccentLight,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.clickable { showInvoicePreviewDialog = true }
                            ) {
                                Text(
                                    text = "🧾 الفاتورة الحالية: ${draftItems.size} صنف",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = RoyalNavyPrimary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Card 1: تأسيس سباكة
                        val isFoundSelected = selectedStage == WorkStage.FOUNDATION
                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .testTag("btn_select_foundation")
                                .clickable {
                                    selectedStage = WorkStage.FOUNDATION
                                    selectedListFilterKey = "ALL"
                                    selectedCategoryFilter = "الكل"
                                },
                            colors = CardDefaults.cardColors(
                                containerColor = if (isFoundSelected) RoyalNavyPrimary else PureWhite
                            ),
                            shape = RoundedCornerShape(14.dp),
                            elevation = CardDefaults.cardElevation(defaultElevation = if (isFoundSelected) 6.dp else 1.dp),
                            border = if (isFoundSelected) androidx.compose.foundation.BorderStroke(2.dp, GoldAccent) else androidx.compose.foundation.BorderStroke(1.dp, BorderSubtle)
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(46.dp)
                                        .clip(CircleShape)
                                        .background(if (isFoundSelected) GoldAccent else SlateBackground),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Handyman,
                                        contentDescription = null,
                                        tint = if (isFoundSelected) RoyalNavyPrimary else RoyalNavyLight,
                                        modifier = Modifier.size(26.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "تأسيس سباكة",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isFoundSelected) PureWhite else RoyalNavyPrimary
                                )
                                Text(
                                    text = "$foundationListsCount شركات معتمدة",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isFoundSelected) GoldAccentLight else GoldAccentDark
                                )
                                Text(
                                    text = WorkStage.FOUNDATION.subtitleAr,
                                    fontSize = 10.sp,
                                    textAlign = TextAlign.Center,
                                    color = if (isFoundSelected) BorderSubtle else TextSecondary,
                                    lineHeight = 14.sp
                                )
                            }
                        }

                        // Card 2: تشطيب وديكور
                        val isFinSelected = selectedStage == WorkStage.FINISHING
                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .testTag("btn_select_finishing")
                                .clickable {
                                    selectedStage = WorkStage.FINISHING
                                    selectedListFilterKey = "ALL"
                                    selectedCategoryFilter = "الكل"
                                },
                            colors = CardDefaults.cardColors(
                                containerColor = if (isFinSelected) RoyalNavyPrimary else PureWhite
                            ),
                            shape = RoundedCornerShape(14.dp),
                            elevation = CardDefaults.cardElevation(defaultElevation = if (isFinSelected) 6.dp else 1.dp),
                            border = if (isFinSelected) androidx.compose.foundation.BorderStroke(2.dp, GoldAccent) else androidx.compose.foundation.BorderStroke(1.dp, BorderSubtle)
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(46.dp)
                                        .clip(CircleShape)
                                        .background(if (isFinSelected) GoldAccent else SlateBackground),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Bathtub,
                                        contentDescription = null,
                                        tint = if (isFinSelected) RoyalNavyPrimary else RoyalNavyLight,
                                        modifier = Modifier.size(26.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "تشطيب وديكور",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isFinSelected) PureWhite else RoyalNavyPrimary
                                )
                                Text(
                                    text = "$finishingListsCount شركات معتمدة",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isFinSelected) GoldAccentLight else GoldAccentDark
                                )
                                Text(
                                    text = WorkStage.FINISHING.subtitleAr,
                                    fontSize = 10.sp,
                                    textAlign = TextAlign.Center,
                                    color = if (isFinSelected) BorderSubtle else TextSecondary,
                                    lineHeight = 14.sp
                                )
                            }
                        }
                    }
                }
            }

            // ==========================================
            // STEP 2: Dynamic Companies / Price Lists Selector + Renewal Banner (Foundation & Finishing)
            // ==========================================
            item {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (selectedStage == WorkStage.FOUNDATION) {
                                "شركات ولستات التأسيس (${stagePriceLists.size}):"
                            } else {
                                "شركات ولستات التشطيب (${stagePriceLists.size}):"
                            },
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = RoyalNavyPrimary
                        )
                        Text(
                            text = "لستات رسمية 2026",
                            fontSize = 10.sp,
                            color = EmeraldSuccess,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            val isSel = selectedListFilterKey == "ALL"
                            Surface(
                                color = if (isSel) RoyalNavyPrimary else PureWhite,
                                shape = RoundedCornerShape(10.dp),
                                border = androidx.compose.foundation.BorderStroke(
                                    if (isSel) 2.dp else 1.dp,
                                    if (isSel) GoldAccent else BorderSubtle
                                ),
                                modifier = Modifier
                                    .testTag("filter_company_all")
                                    .clickable { selectedListFilterKey = "ALL" }
                            ) {
                                Text(
                                    text = "كل الشركات",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSel) GoldAccentLight else RoyalNavyPrimary,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                )
                            }
                        }

                        items(stagePriceLists, key = { it.companyKey }) { meta ->
                            val isSel = selectedListFilterKey == meta.companyKey
                            Surface(
                                color = if (isSel) RoyalNavyPrimary else PureWhite,
                                shape = RoundedCornerShape(10.dp),
                                border = androidx.compose.foundation.BorderStroke(
                                    if (isSel) 2.dp else 1.dp,
                                    if (isSel) GoldAccent else BorderSubtle
                                ),
                                modifier = Modifier
                                    .testTag("filter_company_${meta.companyKey}")
                                    .clickable { selectedListFilterKey = meta.companyKey }
                            ) {
                                Text(
                                    text = meta.companyNameAr,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSel) GoldAccentLight else RoyalNavyPrimary,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Price Lists Renewal & Add New List Card (Available in BOTH Foundation and Finishing)
                    val activeMetaBanner = stagePriceLists.find { it.companyKey == selectedListFilterKey }
                        ?: stagePriceLists.firstOrNull()
                    Card(
                        colors = CardDefaults.cardColors(containerColor = RoyalNavyPrimary),
                        shape = RoundedCornerShape(12.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, GoldAccent),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.PriceChange,
                                        contentDescription = null,
                                        tint = GoldAccent,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = activeMetaBanner?.companyNameAr ?: "لستات الأسعار الرسمية",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = PureWhite
                                    )
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = activeMetaBanner?.versionLabel ?: "تحديث وإضافة لستات جديدة",
                                    fontSize = 10.sp,
                                    color = GoldAccentLight
                                )
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            Button(
                                onClick = { viewModel.setShowEgicPriceListDialog(true) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = GoldAccent,
                                    contentColor = RoyalNavyPrimary
                                ),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("btn_renew_egic_pricelist")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PlaylistAdd,
                                    contentDescription = "تجديد وإضافة اللستات",
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "تجديد وإضافة لستات",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            // ==========================================
            // SUB-CATEGORY FILTER CHIPS
            // ==========================================
            item {
                val filters = if (selectedStage == WorkStage.FOUNDATION) {
                    listOf("الكل", "مواسير تغذية PPR", "أكواع وتيهات", "جلب وسن نحاس", "محابس وبطاريات", "صرف ومواسير PVC/UPVC", "صفايات وبيبات", "عزل وغراء")
                } else {
                    listOf("الكل", "أطقم وقواعد حمامات", "أحواض ومغاسل", "خلاطات ومسطرة دش", "محابس وبلف تشطيب", "إكسسوارات وخزانات دفن")
                }

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(filters) { f ->
                        val isSel = f == selectedCategoryFilter
                        Surface(
                            color = if (isSel) GoldAccent else PureWhite,
                            shape = RoundedCornerShape(20.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, if (isSel) GoldAccentDark else BorderSubtle),
                            modifier = Modifier.clickable { selectedCategoryFilter = f }
                        ) {
                            Text(
                                text = f,
                                fontSize = 11.sp,
                                fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSel) RoyalNavyPrimary else TextPrimary,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            // ==========================================
            // SEARCH INSIDE PRODUCTS
            // ==========================================
            item {
                OutlinedTextField(
                    value = itemSearchQuery,
                    onValueChange = { itemSearchQuery = it },
                    placeholder = {
                        Text(
                            text = if (selectedStage == WorkStage.FOUNDATION) "ابحث عن صنف (كوع، ماسورة، تيه، جلبه، محبس، صرف...)" else "ابحث في التشطيب (طقم، خلاط، حوض...)",
                            fontSize = 11.sp
                        )
                    },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = GoldAccentDark) },
                    trailingIcon = {
                        if (itemSearchQuery.isNotEmpty()) {
                            IconButton(onClick = { itemSearchQuery = "" }) {
                                Icon(Icons.Default.Close, contentDescription = "مسح")
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GoldAccent,
                        unfocusedBorderColor = BorderSubtle,
                        focusedContainerColor = PureWhite,
                        unfocusedContainerColor = PureWhite
                    ),
                    singleLine = true
                )
            }

            // ==========================================
            // PRODUCTS COUNT & HEADER
            // ==========================================
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "الأصناف المتاحة (${filteredProducts.size}) • اختر الأعداد بحرية:",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = RoyalNavyPrimary
                    )
                    Text(
                        text = "يمكنك كتابة أي عدد تريده",
                        fontSize = 10.sp,
                        color = TextSecondary
                    )
                }
            }

            // ==========================================
            // LIST OF PRODUCTS WITH FREE QUANTITY PICKER
            // ==========================================
            items(filteredProducts, key = { it.id }) { product ->
                var selectedSize by remember(product.id) {
                    mutableStateOf(product.sizes.firstOrNull() ?: "قياسي")
                }
                val currentDraftItem = draftItems.find { it.productId == product.id && it.size == selectedSize }
                var localQty by remember(currentDraftItem?.quantity, selectedSize, product.id) {
                    mutableStateOf(currentDraftItem?.quantity ?: 0)
                }
                val activeUnitPrice = product.priceForSize(selectedSize)

                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (localQty > 0) Color(0xFFF0FDF4) else PureWhite
                    ),
                    shape = RoundedCornerShape(12.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = if (localQty > 0) 3.dp else 1.dp),
                    border = if (localQty > 0) androidx.compose.foundation.BorderStroke(1.5.dp, EmeraldSuccess) else androidx.compose.foundation.BorderStroke(1.dp, BorderSubtle),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("product_row_${product.id}")
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = product.nameAr,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = RoyalNavyPrimary
                                )

                                Spacer(modifier = Modifier.height(3.dp))

                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    val isFinishingBadge = product.workStage == "FINISHING"
                                    val badgeBg = when {
                                        product.priceListId == "home_plast" -> Color(0xFFFCE7F3)
                                        product.priceListId == "dima_therm" -> Color(0xFFFEF3C7)
                                        isFinishingBadge -> Color(0xFFEDE9FE)
                                        else -> Color(0xFFE0F2FE)
                                    }
                                    val badgeFg = when {
                                        product.priceListId == "home_plast" -> Color(0xFF9D174D)
                                        product.priceListId == "dima_therm" -> Color(0xFF92400E)
                                        isFinishingBadge -> Color(0xFF5B21B6)
                                        else -> Color(0xFF0369A1)
                                    }
                                    Surface(
                                        color = badgeBg,
                                        shape = RoundedCornerShape(4.dp)
                                    ) {
                                        Text(
                                            text = product.brand,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = badgeFg,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }

                                    Text(
                                        text = "كود: ${product.sku}",
                                        fontSize = 10.sp,
                                        color = TextMuted
                                    )
                                }
                            }

                            // Price Tag
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "${formatEgicPrice(activeUnitPrice)} ج.م",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = GoldAccentDark
                                )
                                Text(
                                    text = "لكل ${product.unit} ($selectedSize)",
                                    fontSize = 9.sp,
                                    color = TextSecondary
                                )
                            }
                        }

                        // Size Pills if available
                        if (product.sizes.size > 1) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("المقاس المختار (اضغط لتغيير القطر والسعر):", fontSize = 10.sp, color = TextSecondary)
                            Spacer(modifier = Modifier.height(3.dp))
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(product.sizes) { s ->
                                    val isSizeSel = s == selectedSize
                                    val sizeSpecificPrice = product.sizePrices[s]
                                    Surface(
                                        color = if (isSizeSel) GoldAccent else SlateBackground,
                                        shape = RoundedCornerShape(6.dp),
                                        border = androidx.compose.foundation.BorderStroke(1.dp, if (isSizeSel) GoldAccentDark else BorderSubtle),
                                        modifier = Modifier.clickable { selectedSize = s }
                                    ) {
                                        Text(
                                            text = if (sizeSpecificPrice != null) "$s • ${formatEgicPrice(sizeSpecificPrice)}" else s,
                                            fontSize = 10.sp,
                                            color = if (isSizeSel) RoyalNavyPrimary else TextPrimary,
                                            fontWeight = if (isSizeSel) FontWeight.Bold else FontWeight.Normal,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Divider(color = BorderSubtle.copy(alpha = 0.5f))
                        Spacer(modifier = Modifier.height(8.dp))

                        // ==========================================
                        // FREE QUANTITY CONTROLS (RESPONSIVE 2-ROW STEPPER + QUICK PRESETS)
                        // ==========================================
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "الكمية المطلوبة (${product.unit}):",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = TextSecondary
                                )

                                // Stepper and Direct Editable Number Button
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    FilledIconButton(
                                        onClick = {
                                            if (localQty > 0) {
                                                val newQ = localQty - 1
                                                localQty = newQ
                                                if (currentDraftItem != null) {
                                                    viewModel.updateDraftItemQuantity(currentDraftItem.id, newQ)
                                                }
                                            }
                                        },
                                        colors = IconButtonDefaults.filledIconButtonColors(
                                            containerColor = SlateBackground,
                                            contentColor = RoyalNavyPrimary
                                        ),
                                        modifier = Modifier.size(38.dp)
                                    ) {
                                        Icon(Icons.Default.Remove, contentDescription = "تقليل", modifier = Modifier.size(18.dp))
                                    }

                                    Surface(
                                        color = if (localQty > 0) EmeraldSuccess.copy(alpha = 0.14f) else SlateBackground,
                                        shape = RoundedCornerShape(8.dp),
                                        border = androidx.compose.foundation.BorderStroke(
                                            1.5.dp,
                                            if (localQty > 0) EmeraldSuccess else BorderSubtle
                                        ),
                                        modifier = Modifier
                                            .padding(horizontal = 8.dp)
                                            .defaultMinSize(minWidth = 64.dp, minHeight = 38.dp)
                                            .clickable {
                                                productForCustomQtyDialog = product
                                                customQtyInputText = if (localQty > 0) "$localQty" else ""
                                                customQtySelectedSize = selectedSize
                                            }
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.Center,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                        ) {
                                            Text(
                                                text = "$localQty",
                                                fontSize = 15.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = if (localQty > 0) EmeraldSuccess else TextPrimary
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Icon(
                                                imageVector = Icons.Default.Edit,
                                                contentDescription = "كتابة رقم مخصص",
                                                tint = if (localQty > 0) EmeraldSuccess else TextMuted,
                                                modifier = Modifier.size(13.dp)
                                            )
                                        }
                                    }

                                    FilledIconButton(
                                        onClick = {
                                            val newQ = localQty + 1
                                            localQty = newQ
                                            viewModel.addProductToDraftBoq(product, 1, selectedSize)
                                        },
                                        colors = IconButtonDefaults.filledIconButtonColors(
                                            containerColor = GoldAccent,
                                            contentColor = RoyalNavyPrimary
                                        ),
                                        modifier = Modifier.size(38.dp)
                                    ) {
                                        Icon(Icons.Default.Add, contentDescription = "زيادة", modifier = Modifier.size(18.dp))
                                    }
                                }
                            }

                            // Quick Increment Pills (+1, +5, +10, +25, +50)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                listOf(1, 5, 10, 25, 50).forEach { addVal ->
                                    Surface(
                                        color = SlateBackground,
                                        shape = RoundedCornerShape(8.dp),
                                        border = androidx.compose.foundation.BorderStroke(1.dp, BorderSubtle),
                                        modifier = Modifier
                                            .weight(1f)
                                            .clickable {
                                                val newQ = localQty + addVal
                                                localQty = newQ
                                                viewModel.addProductToDraftBoq(product, addVal, selectedSize)
                                            }
                                    ) {
                                        Text(
                                            text = "+$addVal",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            textAlign = TextAlign.Center,
                                            color = RoyalNavyLight,
                                            modifier = Modifier.padding(vertical = 6.dp)
                                        )
                                    }
                                }
                            }
                        }

                        // Subtotal line if quantity > 0
                        if (localQty > 0) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "تمت إضافة $localQty ${product.unit} للفاتورة",
                                    fontSize = 10.sp,
                                    color = EmeraldSuccess,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "إجمالي الصنف: ${formatEgicPrice(activeUnitPrice * localQty)} ج.م",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = RoyalNavyPrimary
                                )
                            }
                        }
                    }
                }
            }
        }

        // ==========================================
        // FLOATING BOTTOM LIVE INVOICE CAPSULE
        // ==========================================
        AnimatedVisibility(
            visible = draftItems.isNotEmpty(),
            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            Surface(
                color = RoyalNavyPrimary,
                shadowElevation = 10.dp,
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, GoldAccent),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.ReceiptLong, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "الفاتورة: ${draftItems.size} صنف ($totalBillItemsCount قطعة)",
                                color = PureWhite,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = "${formatEgicPrice(estimatedBillTotal)} ج.م",
                            color = GoldAccentLight,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { showInvoicePreviewDialog = true },
                            border = androidx.compose.foundation.BorderStroke(1.dp, GoldAccent),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = GoldAccentLight),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 42.dp)
                        ) {
                            Icon(Icons.Default.Visibility, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("معاينة ومشاركة", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = { viewModel.setShowCreateBoqDialog(true) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = GoldAccent,
                                contentColor = RoyalNavyPrimary
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 42.dp)
                        ) {
                            Icon(Icons.Default.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("طلب تسعير التجار", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    // ==========================================
    // DIALOG: DIRECT NUMBER ENTRY FOR QUANTITY
    // ==========================================
    if (productForCustomQtyDialog != null) {
        val targetProduct = productForCustomQtyDialog!!
        Dialog(onDismissRequest = { productForCustomQtyDialog = null }) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = PureWhite,
                modifier = Modifier.fillMaxWidth().padding(16.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "كتابة كمية مخصصة بحرية",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = RoyalNavyPrimary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = targetProduct.nameAr,
                        fontSize = 12.sp,
                        color = TextSecondary
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    OutlinedTextField(
                        value = customQtyInputText,
                        onValueChange = { input ->
                            // Only allow numeric digits
                            if (input.all { it.isDigit() }) {
                                customQtyInputText = input
                            }
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        label = { Text("أدخل العدد المطلوب بالـ ${targetProduct.unit}") },
                        placeholder = { Text("مثال: 50 أو 100 أو 250") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = GoldAccent,
                            unfocusedBorderColor = BorderSubtle
                        )
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Common builder quantity quick buttons (10, 25, 50, 100, 200)
                    Text("أو اختر كمية شائعة:", fontSize = 11.sp, color = TextSecondary)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(10, 25, 50, 100, 200).forEach { qtyChoice ->
                            Surface(
                                color = SlateBackground,
                                shape = RoundedCornerShape(6.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, BorderSubtle),
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { customQtyInputText = "$qtyChoice" }
                            ) {
                                Text(
                                    text = "$qtyChoice",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                    color = RoyalNavyPrimary,
                                    modifier = Modifier.padding(vertical = 6.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { productForCustomQtyDialog = null },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("إلغاء")
                        }

                        Button(
                            onClick = {
                                val enteredQty = customQtyInputText.toIntOrNull() ?: 0
                                val existingItem = draftItems.find { it.productId == targetProduct.id && it.size == customQtySelectedSize }
                                if (existingItem != null) {
                                    viewModel.updateDraftItemQuantity(existingItem.id, enteredQty)
                                } else if (enteredQty > 0) {
                                    viewModel.addProductToDraftBoq(targetProduct, enteredQty, customQtySelectedSize)
                                }
                                productForCustomQtyDialog = null
                            },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = RoyalNavyPrimary),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("تأكيد الكمية", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    // ==========================================
    // LIVE INVOICE PREVIEW DIALOG
    // ==========================================
    if (showInvoicePreviewDialog) {
        Dialog(onDismissRequest = { showInvoicePreviewDialog = false }) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = PureWhite,
                modifier = Modifier.fillMaxWidth().padding(vertical = 20.dp)
            ) {
                LazyColumn(modifier = Modifier.padding(20.dp)) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "فاتورة المقايسة المجمعة",
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = RoyalNavyPrimary
                                )
                                Text(
                                    text = "أصناف التأسيس والتشطيب المختارة (قبل خصومات التجار)",
                                    fontSize = 11.sp,
                                    color = TextSecondary
                                )
                            }
                            IconButton(onClick = { showInvoicePreviewDialog = false }) {
                                Icon(Icons.Default.Close, contentDescription = "إغلاق")
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Divider()
                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    items(draftItems) { item ->
                        val matchedProduct = products.find { it.id == item.productId }
                        val unitPrice = matchedProduct?.priceForSize(item.size) ?: 50.0
                        val itemTotal = unitPrice * item.quantity

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .background(SlateBackground, RoundedCornerShape(8.dp))
                                .padding(10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.productNameAr,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = RoyalNavyPrimary
                                )
                                Text(
                                    text = "المقاس: ${item.size} • ${item.quantity} ${item.unit} × ${formatEgicPrice(unitPrice)} ج.م",
                                    fontSize = 10.sp,
                                    color = TextSecondary
                                )
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "${formatEgicPrice(itemTotal)} ج.م",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = RoyalNavyPrimary,
                                    modifier = Modifier.padding(end = 8.dp)
                                )
                                IconButton(
                                    onClick = { viewModel.removeDraftItem(item.id) },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(Icons.Default.DeleteOutline, contentDescription = "حذف الصنف", tint = CrimsonError, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }

                    item {
                        Spacer(modifier = Modifier.height(14.dp))
                        Divider()
                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("إجمالي الفاتورة التقديري:", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = RoyalNavyPrimary)
                            Text(
                                text = "${formatEgicPrice(estimatedBillTotal)} ج.م",
                                fontSize = 17.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = RoyalNavyPrimary
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        OutlinedButton(
                            onClick = {
                                val summaryText = buildString {
                                    appendLine("مقايسة سباكة برو (${draftItems.size} أصناف):")
                                    draftItems.forEachIndexed { idx, item ->
                                        val price = products.find { it.id == item.productId }?.priceForSize(item.size) ?: 50.0
                                        appendLine("${idx + 1}. ${item.productNameAr} (${item.size}) × ${item.quantity} ${item.unit} = ${formatEgicPrice(price * item.quantity)} ج.م")
                                    }
                                    appendLine("الإجمالي التقديري قبل الخصم: ${formatEgicPrice(estimatedBillTotal)} ج.م")
                                }
                                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, summaryText)
                                }
                                context.startActivity(Intent.createChooser(sendIntent, "مشاركة المقايسة عبر واتساب أو التطبيقات"))
                            },
                            modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 46.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, RoyalNavyPrimary),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(Icons.Default.Share, contentDescription = null, tint = RoyalNavyPrimary, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("مشاركة المقايسة (واتساب / نص)", fontWeight = FontWeight.Bold, color = RoyalNavyPrimary)
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Button(
                            onClick = {
                                showInvoicePreviewDialog = false
                                viewModel.setShowCreateBoqDialog(true)
                            },
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = RoyalNavyPrimary),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(Icons.Default.Send, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("إرسال المقايسة للتجار والحصول على الخصم", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    if (uiState.showEgicPriceListDialog) {
        val defaultKey = if (selectedListFilterKey != "ALL") {
            selectedListFilterKey
        } else if (selectedStage == WorkStage.FINISHING) {
            "huaye"
        } else {
            "egic_br"
        }
        EgicPriceListRenewalDialog(
            viewModel = viewModel,
            onDismiss = { viewModel.setShowEgicPriceListDialog(false) },
            initialPriceListKey = defaultKey
        )
    }
}
