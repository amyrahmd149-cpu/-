package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.MasterProduct
import com.example.data.model.PriceListMetadata
import com.example.data.repository.CustomListEntry
import com.example.ui.PlumbingMarketViewModel
import com.example.ui.theme.*
import java.util.Locale

private enum class RenewalMode(val titleAr: String) {
    EDIT_ITEMS("تعديل الأسعار"),
    BULK_PERCENT("نسبة %"),
    ADD_ITEM("إضافة صنف"),
    ADD_NEW_LIST("+ لستة جديدة")
}

@Composable
fun EgicPriceListRenewalDialog(
    viewModel: PlumbingMarketViewModel,
    onDismiss: () -> Unit,
    initialPriceListKey: String = "egic_br"
) {
    val products by viewModel.products.collectAsState()
    val priceLists by viewModel.priceLists.collectAsState()

    var selectedMode by remember { mutableStateOf(RenewalMode.EDIT_ITEMS) }
    var selectedListKey by remember(initialPriceListKey) { mutableStateOf(initialPriceListKey) }
    var stageListFilter by remember { mutableStateOf("ALL") } // ALL, FOUNDATION, FINISHING
    var statusBannerMessage by remember { mutableStateOf<String?>(null) }

    val visiblePriceLists = remember(priceLists, stageListFilter) {
        when (stageListFilter) {
            "FOUNDATION" -> priceLists.filter { it.workStage == "FOUNDATION" }
            "FINISHING" -> priceLists.filter { it.workStage == "FINISHING" }
            else -> priceLists
        }
    }

    val activeListMeta = remember(priceLists, selectedListKey) {
        priceLists.find { it.companyKey == selectedListKey } ?: priceLists.firstOrNull()
    }

    val activeListProducts = remember(products, selectedListKey) {
        products.filter { prod ->
            viewModel.repository.isProductInPriceList(prod, selectedListKey)
        }
    }

    var productBeingEdited by remember { mutableStateOf<MasterProduct?>(null) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = SlateBackground,
            modifier = Modifier
                .fillMaxWidth(0.96f)
                .fillMaxHeight(0.92f)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Header
                Surface(color = RoyalNavyPrimary, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "إدارة وتجديد قوائم الأسعار (التأسيس والتشطيب)",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = PureWhite
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = activeListMeta?.let {
                                        "${it.companyNameAr} • ${it.versionLabel}"
                                    } ?: "إدارة كافة اللستات الرسمية والمضافة",
                                    fontSize = 11.sp,
                                    color = GoldAccentLight
                                )
                            }
                            IconButton(
                                onClick = onDismiss,
                                modifier = Modifier.testTag("btn_close_egic_renewal")
                            ) {
                                Icon(Icons.Default.Close, contentDescription = "إغلاق", tint = PureWhite)
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Mode Switcher Tabs
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            RenewalMode.values().forEach { mode ->
                                val isSel = mode == selectedMode
                                Surface(
                                    color = if (isSel) GoldAccent else RoyalNavySecondary,
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .defaultMinSize(minHeight = 40.dp)
                                        .testTag("tab_renewal_${mode.name}")
                                        .clickable { selectedMode = mode }
                                ) {
                                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 8.dp, horizontal = 3.dp)) {
                                        Text(
                                            text = mode.titleAr,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            textAlign = TextAlign.Center,
                                            color = if (isSel) RoyalNavyPrimary else PureWhite
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Multi-List Selector Bar (shown for Edit / Bulk % / Add Item)
                if (selectedMode != RenewalMode.ADD_NEW_LIST) {
                    Surface(
                        color = PureWhite,
                        border = BorderStroke(1.dp, BorderSubtle),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "اختر اللستة (${visiblePriceLists.size}):",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = RoyalNavyPrimary
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    listOf(
                                        "ALL" to "الكل",
                                        "FOUNDATION" to "تأسيس",
                                        "FINISHING" to "تشطيب"
                                    ).forEach { (key, label) ->
                                        val active = stageListFilter == key
                                        Surface(
                                            color = if (active) RoyalNavyPrimary else SlateBackground,
                                            shape = RoundedCornerShape(14.dp),
                                            modifier = Modifier.clickable {
                                                stageListFilter = key
                                                val firstMatch = priceLists.firstOrNull {
                                                    key == "ALL" || it.workStage == key
                                                }
                                                if (firstMatch != null && (key != "ALL" && activeListMeta?.workStage != key)) {
                                                    selectedListKey = firstMatch.companyKey
                                                }
                                            }
                                        ) {
                                            Text(
                                                text = label,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (active) GoldAccentLight else TextSecondary,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(visiblePriceLists, key = { it.companyKey }) { meta ->
                                    val isSel = meta.companyKey == selectedListKey
                                    val isFin = meta.workStage == "FINISHING"
                                    Surface(
                                        color = if (isSel) GoldAccentLight else SlateBackground,
                                        shape = RoundedCornerShape(10.dp),
                                        border = BorderStroke(
                                            width = if (isSel) 1.5.dp else 1.dp,
                                            color = if (isSel) GoldAccentDark else BorderSubtle
                                        ),
                                        modifier = Modifier
                                            .testTag("select_pricelist_${meta.companyKey}")
                                            .clickable { selectedListKey = meta.companyKey }
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                        ) {
                                            Surface(
                                                color = if (isFin) Color(0xFFEDE9FE) else Color(0xFFE0F2FE),
                                                shape = RoundedCornerShape(4.dp)
                                            ) {
                                                Text(
                                                    text = if (isFin) "تشطيب" else "تأسيس",
                                                    fontSize = 9.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (isFin) Color(0xFF5B21B6) else Color(0xFF0369A1),
                                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                                )
                                            }
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = meta.companyNameAr,
                                                fontSize = 11.sp,
                                                fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                                                color = RoyalNavyPrimary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Success Banner if an update happened
                if (statusBannerMessage != null) {
                    Surface(
                        color = EmeraldSuccess.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, EmeraldSuccess),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = EmeraldSuccess, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(statusBannerMessage!!, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = RoyalNavyPrimary)
                            }
                            IconButton(onClick = { statusBannerMessage = null }, modifier = Modifier.size(24.dp)) {
                                Icon(Icons.Default.Close, contentDescription = "إخفاء", modifier = Modifier.size(14.dp))
                            }
                        }
                    }
                }

                // Body by Mode
                when (selectedMode) {
                    RenewalMode.EDIT_ITEMS -> {
                        EditItemsPriceListTab(
                            listProducts = activeListProducts,
                            activeListMeta = activeListMeta,
                            onEditProduct = { productBeingEdited = it }
                        )
                    }

                    RenewalMode.BULK_PERCENT -> {
                        BulkPercentageRenewalTab(
                            activeListMeta = activeListMeta,
                            productsCount = activeListProducts.size,
                            onApplyPercent = { percent ->
                                viewModel.applyBulkPercentageToList(selectedListKey, percent)
                                val label = if (percent >= 0) "+$percent%" else "$percent%"
                                val name = activeListMeta?.companyNameAr ?: selectedListKey
                                statusBannerMessage = "تم تحديث أسعار $name (${activeListProducts.size} صنف) بنسبة ($label) بنجاح!"
                            },
                            onRestoreOfficial = {
                                viewModel.restoreOfficialPriceLists()
                                statusBannerMessage = "تمت استعادة كافة اللستات الرسمية المحدثة (إيجيك 19-11-2026، ديما ثيرم، هوايي، إينوفا، أفرو)!"
                            }
                        )
                    }

                    RenewalMode.ADD_ITEM -> {
                        AddItemToSelectedListTab(
                            activeListMeta = activeListMeta,
                            onAddProduct = { name, sku, catId, catName, unit, sizeMap ->
                                viewModel.addProductToPriceList(selectedListKey, name, sku, catId, catName, unit, sizeMap)
                                statusBannerMessage = "تمت إضافة الصنف \"$name\" إلى ${activeListMeta?.companyNameAr ?: "اللستة"} بنجاح!"
                                selectedMode = RenewalMode.EDIT_ITEMS
                            }
                        )
                    }

                    RenewalMode.ADD_NEW_LIST -> {
                        AddNewCustomPriceListTab(
                            viewModel = viewModel,
                            onListCreated = { newMeta ->
                                selectedListKey = newMeta.companyKey
                                val stageLabel = if (newMeta.workStage == "FINISHING") "التشطيب" else "التأسيس"
                                statusBannerMessage = "تمت إضافة لستة \"${newMeta.companyNameAr}\" (${newMeta.itemCount} صنف) وتصنيفها إلى ($stageLabel) بنجاح!"
                                selectedMode = RenewalMode.EDIT_ITEMS
                            }
                        )
                    }
                }
            }
        }
    }

    // Sub-dialog to edit a single product's diameter/color prices
    if (productBeingEdited != null) {
        EditSingleProductPricesDialog(
            product = productBeingEdited!!,
            onDismiss = { productBeingEdited = null },
            onSave = { newBase, newMap ->
                viewModel.updateEgicProductPrices(productBeingEdited!!.id, newBase, newMap)
                statusBannerMessage = "تم تحديث أسعار \"${productBeingEdited!!.nameAr}\" بنجاح!"
                productBeingEdited = null
            }
        )
    }
}

@Composable
private fun EditItemsPriceListTab(
    listProducts: List<MasterProduct>,
    activeListMeta: PriceListMetadata?,
    onEditProduct: (MasterProduct) -> Unit
) {
    var search by remember { mutableStateOf("") }
    val filtered = remember(listProducts, search) {
        if (search.isBlank()) listProducts
        else listProducts.filter {
            it.nameAr.contains(search.trim(), ignoreCase = true) ||
                it.sku.contains(search.trim(), ignoreCase = true) ||
                it.categoryNameAr.contains(search.trim(), ignoreCase = true) ||
                it.sizes.any { sz -> sz.contains(search.trim(), ignoreCase = true) }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                placeholder = { Text("ابحث بالاسم أو الكود أو المقاس (${activeListMeta?.companyNameAr ?: ""})...", fontSize = 11.sp) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = GoldAccentDark) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = PureWhite,
                    unfocusedContainerColor = PureWhite,
                    focusedBorderColor = GoldAccent,
                    unfocusedBorderColor = BorderSubtle
                ),
                singleLine = true
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "عدد الأصناف في هذه اللستة: ${filtered.size} صنف • اضغط على أي صنف لتعديل أسعاره",
                fontSize = 11.sp,
                color = TextSecondary,
                fontWeight = FontWeight.SemiBold
            )
        }

        items(filtered, key = { it.id }) { prod ->
            Card(
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, BorderSubtle),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onEditProduct(prod) }
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = prod.nameAr,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = RoyalNavyPrimary
                            )
                            Text(
                                text = "كود: ${prod.sku} • ${prod.categoryNameAr} • الوحدة: ${prod.unit}",
                                fontSize = 10.sp,
                                color = TextSecondary
                            )
                        }

                        Surface(
                            color = GoldAccentLight,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.clickable { onEditProduct(prod) }
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                            ) {
                                Icon(Icons.Default.Edit, contentDescription = null, tint = RoyalNavyPrimary, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("تعديل", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = RoyalNavyPrimary)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(prod.sizes) { s ->
                            val price = prod.priceForSize(s)
                            Surface(
                                color = SlateBackground,
                                shape = RoundedCornerShape(6.dp),
                                border = BorderStroke(1.dp, BorderSubtle)
                            ) {
                                Text(
                                    text = "$s: ${formatEgicPrice(price)} ج.م",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = RoyalNavyPrimary,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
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
private fun BulkPercentageRenewalTab(
    activeListMeta: PriceListMetadata?,
    productsCount: Int,
    onApplyPercent: (Double) -> Unit,
    onRestoreOfficial: () -> Unit
) {
    var customPercentText by remember { mutableStateOf("") }
    var isIncrease by remember { mutableStateOf(true) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, BorderSubtle),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "اللستة المحددة للتعديل:",
                        fontSize = 12.sp,
                        color = TextSecondary
                    )
                    Text(
                        text = "${activeListMeta?.companyNameAr ?: "اللستة"} ($productsCount صنف)",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = RoyalNavyPrimary
                    )
                    Text(
                        text = activeListMeta?.versionLabel ?: "",
                        fontSize = 11.sp,
                        color = GoldAccentDark
                    )
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, BorderSubtle),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "تحديث سريع بنسبة مئوية على اللستة بالكامل:",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = RoyalNavyPrimary
                    )
                    Text(
                        text = "مناسب لتطبيق زيادة أسعار المصنع أو خصم التجار المباشر على جميع الأقطار والموديلات دفعة واحدة.",
                        fontSize = 11.sp,
                        color = TextSecondary
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text("نسب زيادة جاهزة:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = CrimsonError)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(5.0, 10.0, 15.0, 20.0).forEach { pct ->
                            Button(
                                onClick = { onApplyPercent(pct) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = CrimsonError.copy(alpha = 0.12f),
                                    contentColor = CrimsonError
                                ),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(vertical = 8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("+${pct.toInt()}%", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text("نسب خصم جاهزة:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = EmeraldSuccess)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(-5.0, -10.0, -15.0, -20.0).forEach { pct ->
                            Button(
                                onClick = { onApplyPercent(pct) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = EmeraldSuccess.copy(alpha = 0.12f),
                                    contentColor = EmeraldSuccess
                                ),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(vertical = 8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("${pct.toInt()}%", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Divider()
                    Spacer(modifier = Modifier.height(12.dp))

                    Text("أو أدخل نسبة مخصصة:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = RoyalNavyPrimary)
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = isIncrease,
                            onClick = { isIncrease = true },
                            label = { Text("زيادة (+ %)", fontSize = 11.sp) }
                        )
                        FilterChip(
                            selected = !isIncrease,
                            onClick = { isIncrease = false },
                            label = { Text("خصم (- %)", fontSize = 11.sp) }
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = customPercentText,
                            onValueChange = { input ->
                                if (input.all { it.isDigit() || it == '.' }) {
                                    customPercentText = input
                                }
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            label = { Text("النسبة % (مثلاً 7.5)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )

                        Button(
                            onClick = {
                                val pct = customPercentText.toDoubleOrNull()
                                if (pct != null && pct > 0) {
                                    onApplyPercent(if (isIncrease) pct else -pct)
                                    customPercentText = ""
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = RoyalNavyPrimary),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.height(54.dp)
                        ) {
                            Text("تطبيق", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, GoldAccent),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "استعادة اللستات الرسمية المعتمدة",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = RoyalNavyPrimary
                    )
                    Text(
                        text = "يعيد ضبط كافة أسعار قوائم إيجيك (19-11-2026)، ديما ثيرم (1-7-2026)، هوايي (أكتوبر 2026)، إينوفا وأفرو (1-11-2026).",
                        fontSize = 11.sp,
                        color = TextSecondary
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = onRestoreOfficial,
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("btn_restore_official_egic"),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(Icons.Default.RestartAlt, contentDescription = null, tint = RoyalNavyPrimary)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("استعادة جميع اللستات الرسمية 2026", color = RoyalNavyPrimary, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun AddItemToSelectedListTab(
    activeListMeta: PriceListMetadata?,
    onAddProduct: (
        nameAr: String,
        sku: String,
        categoryId: String,
        categoryNameAr: String,
        unit: String,
        sizePrices: Map<String, Double>
    ) -> Unit
) {
    val isFin = activeListMeta?.workStage == "FINISHING"
    var nameInput by remember { mutableStateOf("") }
    var skuInput by remember(activeListMeta) {
        mutableStateOf("${activeListMeta?.companyKey?.uppercase(Locale.US) ?: "LST"}-")
    }
    var unitInput by remember(isFin) { mutableStateOf(if (isFin) "طقم / قطعة" else "قطعة") }

    val foundationCategories = listOf(
        "cat_ppr_pipes" to "مواسير PPR",
        "cat_pvc_pipes" to "مواسير PVC",
        "cat_drainage" to "مواسير الصرف",
        "cat_elbows" to "الأكواع",
        "cat_tees" to "التيهات",
        "cat_bushings" to "الجلب",
        "cat_valves" to "المحابس",
        "cat_install_supplies" to "مستلزمات التركيب"
    )
    val finishingCategories = listOf(
        "cat_bath_sets" to "أطقم الحمامات",
        "cat_toilets" to "القواعد",
        "cat_washbasins" to "الأحواض",
        "cat_mixers" to "خلاطات المياه",
        "cat_basin_faucets" to "خلاطات الأحواض",
        "cat_kitchen_faucets" to "خلاطات المطابخ",
        "cat_shower_mixers" to "خلاطات الدش",
        "cat_valves" to "محابس التشطيب",
        "cat_accessories" to "الإكسسوارات"
    )
    val categories = if (isFin) finishingCategories else foundationCategories
    var selectedCategory by remember(isFin) { mutableStateOf(categories.first()) }
    var sizeText by remember(isFin) { mutableStateOf(if (isFin) "أبيض" else "25 مم") }
    var priceText by remember { mutableStateOf("") }
    val addedSizes = remember { mutableStateListOf<Pair<String, Double>>() }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, BorderSubtle),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "إضافة صنف جديد إلى: ${activeListMeta?.companyNameAr ?: "اللستة"}",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = RoyalNavyPrimary
                    )

                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        label = { Text(if (isFin) "اسم الصنف (مثال: خلاط حوض / طقم حمام / محبس زاوية)" else "اسم الصنف (مثال: كوع لحام / ماسورة)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = skuInput,
                            onValueChange = { skuInput = it },
                            label = { Text("الكود") },
                            singleLine = true,
                            modifier = Modifier.weight(1.2f)
                        )
                        OutlinedTextField(
                            value = unitInput,
                            onValueChange = { unitInput = it },
                            label = { Text("الوحدة") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Text("التصنيف:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = RoyalNavyPrimary)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(categories) { (id, label) ->
                            FilterChip(
                                selected = selectedCategory.first == id,
                                onClick = { selectedCategory = id to label },
                                label = { Text(label, fontSize = 11.sp) }
                            )
                        }
                    }

                    Divider()
                    Text("المقاسات / الألوان والأسعار:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = RoyalNavyPrimary)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = sizeText,
                            onValueChange = { sizeText = it },
                            label = { Text("المقاس أو اللون") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = priceText,
                            onValueChange = { input ->
                                if (input.all { it.isDigit() || it == '.' }) priceText = input
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            label = { Text("السعر ج.م") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        Button(
                            onClick = {
                                val pr = priceText.toDoubleOrNull()
                                if (sizeText.isNotBlank() && pr != null && pr > 0) {
                                    addedSizes.add(sizeText.trim() to pr)
                                    sizeText = ""
                                    priceText = ""
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = RoyalNavyPrimary, contentColor = PureWhite),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.height(52.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "إضافة مقاس")
                        }
                    }

                    if (addedSizes.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            addedSizes.forEachIndexed { idx, (sz, pr) ->
                                Surface(
                                    color = SlateBackground,
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("$sz — ${formatEgicPrice(pr)} ج.م", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        IconButton(onClick = { addedSizes.removeAt(idx) }, modifier = Modifier.size(24.dp)) {
                                            Icon(Icons.Default.DeleteOutline, contentDescription = "حذف", tint = CrimsonError, modifier = Modifier.size(16.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Button(
                        onClick = {
                            if (nameInput.isNotBlank()) {
                                val sizeMap = if (addedSizes.isNotEmpty()) {
                                    addedSizes.toMap()
                                } else {
                                    val fallbackPrice = priceText.toDoubleOrNull() ?: 50.0
                                    mapOf(sizeText.ifBlank { "قياسي" } to fallbackPrice)
                                }
                                onAddProduct(
                                    nameInput.trim(),
                                    skuInput.trim(),
                                    selectedCategory.first,
                                    selectedCategory.second,
                                    unitInput.ifBlank { "قطعة" },
                                    sizeMap
                                )
                            }
                        },
                        enabled = nameInput.isNotBlank(),
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = RoyalNavyPrimary),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(Icons.Default.Save, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("حفظ الصنف في اللستة المحددة", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun AddNewCustomPriceListTab(
    viewModel: PlumbingMarketViewModel,
    onListCreated: (PriceListMetadata) -> Unit
) {
    var companyName by remember { mutableStateOf("") }
    var versionDate by remember { mutableStateOf("نوفمبر 2026") }

    // Manual override: null = Auto-detect
    var stageOverride by remember { mutableStateOf<String?>(null) }

    // Quick single-row entry
    var itemName by remember { mutableStateOf("") }
    var itemSize by remember { mutableStateOf("قياسي") }
    var itemPrice by remember { mutableStateOf("") }

    // Bulk text paste
    var bulkLinesText by remember { mutableStateOf("") }

    val pendingItems = remember { mutableStateListOf<CustomListEntry>() }

    val detectedStage by remember(companyName, itemName, pendingItems.size) {
        derivedStateOf {
            val names = pendingItems.map { it.nameAr } + listOfNotNull(itemName.takeIf { it.isNotBlank() })
            viewModel.detectWorkStageForList(companyName, names)
        }
    }
    val effectiveStage = stageOverride ?: detectedStage
    val isFin = effectiveStage == "FINISHING"

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, BorderSubtle),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "إضافة لستة أسعار شركة جديدة",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = RoyalNavyPrimary
                    )
                    Text(
                        text = "القواعد والأحواض والخلاطات والمحابس تُصنف تلقائياً للتشطيب، والكيعان والمواسير واللوازم تُصنف تلقائياً للتأسيس.",
                        fontSize = 11.sp,
                        color = TextSecondary
                    )

                    OutlinedTextField(
                        value = companyName,
                        onValueChange = { companyName = it },
                        label = { Text("اسم الشركة أو اللستة *") },
                        placeholder = { Text("مثلاً: شركة الشرق أو لستة خلاطات 2026") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_new_list_company")
                    )

                    OutlinedTextField(
                        value = versionDate,
                        onValueChange = { versionDate = it },
                        label = { Text("إصدار / تاريخ اللستة") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Auto-classification Status Card
                    Surface(
                        color = if (isFin) Color(0xFFF3E8FF) else Color(0xFFE0F2FE),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, if (isFin) Color(0xFF9333EA) else Color(0xFF0284C7)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if (isFin) Icons.Default.Bathtub else Icons.Default.Handyman,
                                    contentDescription = null,
                                    tint = if (isFin) Color(0xFF6B21A8) else Color(0xFF0369A1),
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isFin) {
                                        "التصنيف: تشطيب وديكور (قواعد / أحواض / خلاطات / محابس)"
                                    } else {
                                        "التصنيف: تأسيس سباكة (كيعان / مواسير / لوازم)"
                                    },
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = RoyalNavyPrimary
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                FilterChip(
                                    selected = stageOverride == null,
                                    onClick = { stageOverride = null },
                                    label = { Text("تلقائي", fontSize = 10.sp) }
                                )
                                FilterChip(
                                    selected = stageOverride == "FINISHING",
                                    onClick = { stageOverride = "FINISHING" },
                                    label = { Text("التشطيب", fontSize = 10.sp) }
                                )
                                FilterChip(
                                    selected = stageOverride == "FOUNDATION",
                                    onClick = { stageOverride = "FOUNDATION" },
                                    label = { Text("التأسيس", fontSize = 10.sp) }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Single row add
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, BorderSubtle),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "إضافة صنف باللستة:",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = RoyalNavyPrimary
                    )
                    OutlinedTextField(
                        value = itemName,
                        onValueChange = { itemName = it },
                        label = { Text("اسم الصنف (مثال: قاعدة حمام / كوع لحام 25)") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_new_list_item_name")
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = itemSize,
                            onValueChange = { itemSize = it },
                            label = { Text("المقاس / اللون") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = itemPrice,
                            onValueChange = { input ->
                                if (input.all { it.isDigit() || it == '.' }) itemPrice = input
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            label = { Text("السعر ج.م") },
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("input_new_list_item_price")
                        )
                        Button(
                            onClick = {
                                val pr = itemPrice.toDoubleOrNull()
                                if (itemName.isNotBlank() && pr != null && pr > 0) {
                                    val sz = itemSize.ifBlank { "قياسي" }
                                    val existingIdx = pendingItems.indexOfFirst { it.nameAr == itemName.trim() }
                                    if (existingIdx >= 0) {
                                        val prev = pendingItems[existingIdx]
                                        pendingItems[existingIdx] = prev.copy(
                                            sizePrices = prev.sizePrices + (sz to pr)
                                        )
                                    } else {
                                        pendingItems.add(
                                            CustomListEntry(
                                                nameAr = itemName.trim(),
                                                sizePrices = linkedMapOf(sz to pr)
                                            )
                                        )
                                    }
                                    itemName = ""
                                    itemPrice = ""
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = RoyalNavyPrimary, contentColor = PureWhite),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .height(52.dp)
                                .testTag("btn_add_row_to_new_list")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "إضافة")
                        }
                    }

                    Divider(modifier = Modifier.padding(vertical = 4.dp))

                    Text(
                        text = "أو لصق سريع لعدة أصناف دفعة واحدة (كل سطر: اسم الصنف | المقاس | السعر):",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = RoyalNavyPrimary
                    )
                    OutlinedTextField(
                        value = bulkLinesText,
                        onValueChange = { bulkLinesText = it },
                        placeholder = {
                            Text(
                                "مثال:\nخلاط حوض كروم | قياسي | 1250\nقاعدة حمام مودرن | أبيض | 3400",
                                fontSize = 11.sp
                            )
                        },
                        minLines = 3,
                        maxLines = 5,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedButton(
                        onClick = {
                            val lines = bulkLinesText.lines().map { it.trim() }.filter { it.isNotEmpty() }
                            lines.forEach { line ->
                                val parts = line.split("|", "،", "-", "\t").map { it.trim() }.filter { it.isNotEmpty() }
                                when {
                                    parts.size >= 3 -> {
                                        val p = parts[2].toDoubleOrNull() ?: parts.last().toDoubleOrNull()
                                        if (p != null && p > 0) {
                                            pendingItems.add(CustomListEntry(nameAr = parts[0], sizePrices = linkedMapOf(parts[1] to p)))
                                        }
                                    }
                                    parts.size == 2 -> {
                                        val p = parts[1].toDoubleOrNull()
                                        if (p != null && p > 0) {
                                            pendingItems.add(CustomListEntry(nameAr = parts[0], sizePrices = linkedMapOf("قياسي" to p)))
                                        }
                                    }
                                }
                            }
                            bulkLinesText = ""
                        },
                        enabled = bulkLinesText.isNotBlank(),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.PlaylistAdd, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("تحليل وإضافة السطور للقائمة")
                    }
                }
            }
        }

        if (pendingItems.isNotEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, GoldAccent),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "الأصناف المجهزة في اللستة (${pendingItems.size}):",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = RoyalNavyPrimary
                        )
                        pendingItems.forEachIndexed { idx, entry ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 3.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(entry.nameAr, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = RoyalNavyPrimary)
                                    Text(
                                        text = entry.sizePrices.entries.joinToString(" • ") { "${it.key}: ${formatEgicPrice(it.value)} ج.م" },
                                        fontSize = 10.sp,
                                        color = TextSecondary
                                    )
                                }
                                IconButton(onClick = { pendingItems.removeAt(idx) }, modifier = Modifier.size(28.dp)) {
                                    Icon(Icons.Default.DeleteOutline, contentDescription = "حذف", tint = CrimsonError, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            Button(
                onClick = {
                    val itemsToSave = if (pendingItems.isNotEmpty()) {
                        pendingItems.toList()
                    } else if (itemName.isNotBlank()) {
                        val pr = itemPrice.toDoubleOrNull() ?: 100.0
                        listOf(CustomListEntry(nameAr = itemName.trim(), sizePrices = linkedMapOf(itemSize.ifBlank { "قياسي" } to pr)))
                    } else emptyList()

                    if (companyName.isNotBlank() && itemsToSave.isNotEmpty()) {
                        val created = viewModel.addCustomPriceList(
                            companyNameAr = companyName.trim(),
                            versionLabel = versionDate.trim(),
                            workStageOverride = stageOverride,
                            items = itemsToSave
                        )
                        onListCreated(created)
                    }
                },
                enabled = companyName.isNotBlank() && (pendingItems.isNotEmpty() || itemName.isNotBlank()),
                colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = RoyalNavyPrimary),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("btn_save_new_pricelist")
            ) {
                Icon(Icons.Default.Save, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "حفظ اللستة وإضافتها إلى ${if (isFin) "التشطيب" else "التأسيس"}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
            }
        }
    }
}

@Composable
private fun EditSingleProductPricesDialog(
    product: MasterProduct,
    onDismiss: () -> Unit,
    onSave: (Double, Map<String, Double>) -> Unit
) {
    val editableSizePrices = remember(product) {
        val map = mutableStateMapOf<String, String>()
        product.sizes.forEach { size ->
            map[size] = formatEgicPrice(product.priceForSize(size))
        }
        map
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = PureWhite,
            modifier = Modifier.fillMaxWidth().padding(12.dp)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = "تحديث أسعار المقاسات والموديلات",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = RoyalNavyPrimary
                )
                Text(
                    text = "${product.nameAr} (${product.sku})",
                    fontSize = 11.sp,
                    color = TextSecondary
                )

                Spacer(modifier = Modifier.height(12.dp))

                LazyColumn(
                    modifier = Modifier.heightIn(max = 320.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(product.sizes) { size ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = size,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = RoyalNavyPrimary,
                                modifier = Modifier.weight(1f)
                            )

                            OutlinedTextField(
                                value = editableSizePrices[size] ?: "",
                                onValueChange = { input ->
                                    if (input.all { it.isDigit() || it == '.' }) {
                                        editableSizePrices[size] = input
                                    }
                                },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                suffix = { Text("ج.م", fontSize = 11.sp) },
                                singleLine = true,
                                modifier = Modifier.width(135.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("إلغاء")
                    }

                    Button(
                        onClick = {
                            val parsedMap = editableSizePrices.mapValues { (sz, txt) ->
                                txt.toDoubleOrNull() ?: product.priceForSize(sz)
                            }
                            val firstSize = product.sizes.firstOrNull()
                            val newBase = if (firstSize != null) parsedMap[firstSize] ?: product.baseReferencePrice else product.baseReferencePrice
                            onSave(newBase, parsedMap)
                        },
                        modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = RoyalNavyPrimary),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("حفظ التعديل", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

fun formatEgicPrice(price: Double): String {
    return if (price % 1.0 == 0.0) {
        String.format(Locale.US, "%.0f", price)
    } else {
        String.format(Locale.US, "%.2f", price).trimEnd('0').trimEnd('.')
    }
}
