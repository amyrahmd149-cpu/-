package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.BOQItem
import com.example.data.model.BOQStrategy
import com.example.data.model.MasterProduct
import com.example.ui.PlumbingMarketViewModel
import com.example.ui.theme.*

@Composable
fun NewBOQScreen(
    viewModel: PlumbingMarketViewModel,
    modifier: Modifier = Modifier
) {
    val draftItems by viewModel.draftBoqItems.collectAsState()
    val products by viewModel.products.collectAsState()
    val platformMetrics by viewModel.platformMetrics.collectAsState()

    // Form inputs state
    var productNameInput by remember { mutableStateOf("") }
    var selectedProduct by remember { mutableStateOf<MasterProduct?>(null) }
    var quantityInput by remember { mutableStateOf("10") }
    var selectedSize by remember { mutableStateOf("25 مم (3/4 بوصة)") }
    var selectedUnit by remember { mutableStateOf("متر") }
    var notesInput by remember { mutableStateOf("") }

    // Client and location info
    var customerName by remember { mutableStateOf("م. كريم منصور") }
    var customerPhone by remember { mutableStateOf("01023456789") }
    var deliveryCity by remember { mutableStateOf("القاهرة") }
    var deliveryAddress by remember { mutableStateOf("التجمع الخامس، حي النرجس، فيلا 42") }
    var selectedStrategy by remember { mutableStateOf(BOQStrategy.SINGLE_MERCHANT) }

    // Quick filter for foundation categories
    var selectedCategoryFilter by remember { mutableStateOf("أصناف التأسيس") }

    val categoryFilters = listOf(
        "أصناف التأسيس",
        "مواسير PPR تغذية",
        "مواسير صرف UPVC",
        "أكواع وتيهات",
        "جلب ووصلات",
        "محابس دفن",
        "صفايات وبيبات",
        "أطقم صحي",
        "عزل وغراء ولواصق"
    )

    // Filter suggestions based on input or category
    val filteredSuggestions = remember(productNameInput, selectedCategoryFilter, products) {
        products.filter { p ->
            val matchText = productNameInput.isBlank() ||
                    p.nameAr.contains(productNameInput.trim(), ignoreCase = true) ||
                    p.brand.contains(productNameInput.trim(), ignoreCase = true) ||
                    p.sku.contains(productNameInput.trim(), ignoreCase = true)

            val matchCat = when (selectedCategoryFilter) {
                "مواسير PPR تغذية" -> p.categoryId.contains("ppr")
                "مواسير صرف UPVC" -> p.categoryId.contains("drain") || p.categoryId.contains("upvc")
                "أكواع وتيهات" -> p.categoryId.contains("elbow") || p.categoryId.contains("tee")
                "جلب ووصلات" -> p.categoryId.contains("bushing") || p.categoryId.contains("fitting")
                "محابس دفن" -> p.categoryId.contains("valve")
                "صفايات وبيبات" -> p.categoryId.contains("drain")
                "أطقم صحي" -> p.categoryId.contains("bath") || p.categoryId.contains("toilet")
                "عزل وغراء ولواصق" -> p.categoryId.contains("install")
                "أصناف التأسيس" -> p.categoryId.contains("pipe") || p.categoryId.contains("drain") ||
                        p.categoryId.contains("elbow") || p.categoryId.contains("tee") ||
                        p.categoryId.contains("bushing") || p.categoryId.contains("valve") ||
                        p.categoryId.contains("install")
                else -> true
            }

            matchText && matchCat
        }.take(8)
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(SlateBackground)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Header with Royal Navy & Gold Theme
        item {
            ElevatedCard(
                colors = CardDefaults.elevatedCardColors(containerColor = RoyalNavyPrimary),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(GoldAccent),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PostAdd,
                                    contentDescription = null,
                                    tint = RoyalNavyPrimary,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "نموذج إنشاء مقايسة جديدة",
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = PureWhite
                                )
                                Text(
                                    text = "سباكة برو • تسعير فوري ومباشر من كبار التجار",
                                    fontSize = 11.sp,
                                    color = GoldAccentLight
                                )
                            }
                        }

                        Surface(
                            color = GoldAccent.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(20.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, GoldAccent)
                        ) {
                            Text(
                                text = "${draftItems.size} صنف بالمقايسة",
                                color = GoldAccentLight,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "أضف أصناف التأسيس (مواسير باننجر، كيسيل، هوم بلاست، محابس دفن، وصلات، عزل) أو الأدوات الصحية والتشطيب للحصول على عروض أسعار وخصومات مخصصة.",
                        fontSize = 12.sp,
                        color = BorderSubtle,
                        lineHeight = 18.sp
                    )
                }
            }
        }

        // 2. Foundation Category Fast-Filter Chips
        item {
            Column {
                Text(
                    text = "تصفية سريعة لأصناف التأسيس والتشطيب:",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = RoyalNavyPrimary
                )
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(categoryFilters) { cat ->
                        val isSelected = cat == selectedCategoryFilter
                        Surface(
                            color = if (isSelected) GoldAccent else PureWhite,
                            shape = RoundedCornerShape(20.dp),
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                if (isSelected) GoldAccentDark else BorderSubtle
                            ),
                            modifier = Modifier
                                .testTag("boq_filter_$cat")
                                .clickable {
                                    selectedCategoryFilter = cat
                                    // Set default suggestion if available
                                    val firstMatch = products.firstOrNull { it.categoryNameAr.contains(cat.take(4)) }
                                    if (firstMatch != null && productNameInput.isBlank()) {
                                        productNameInput = firstMatch.nameAr
                                        selectedProduct = firstMatch
                                        selectedSize = firstMatch.sizes.firstOrNull() ?: "قياسي"
                                        selectedUnit = firstMatch.unit
                                    }
                                }
                        ) {
                            Text(
                                text = cat,
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) RoyalNavyPrimary else TextPrimary,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }

        // 3. Main Form Inputs Card
        item {
            ElevatedCard(
                colors = CardDefaults.elevatedCardColors(containerColor = PureWhite),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "بيانات الصنف المطلوب:",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = RoyalNavyPrimary
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Product Name Field
                    OutlinedTextField(
                        value = productNameInput,
                        onValueChange = {
                            productNameInput = it
                            selectedProduct = products.find { p -> p.nameAr.equals(it, ignoreCase = true) }
                        },
                        label = { Text("اسم المنتج أو صنف التأسيس (مثال: كوع 25 مم، ماسورة باننجر...)") },
                        placeholder = { Text("اكتب اسم الصنف أو اختر من الاقتراحات أدناه") },
                        leadingIcon = {
                            Icon(Icons.Default.Build, contentDescription = null, tint = GoldAccentDark)
                        },
                        trailingIcon = {
                            if (productNameInput.isNotBlank()) {
                                IconButton(onClick = {
                                    productNameInput = ""
                                    selectedProduct = null
                                }) {
                                    Icon(Icons.Default.Clear, contentDescription = "مسح")
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("product_name_input"),
                        shape = RoundedCornerShape(10.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = GoldAccent,
                            unfocusedBorderColor = BorderSubtle,
                            focusedLabelColor = RoyalNavyPrimary
                        ),
                        singleLine = true
                    )

                    // Suggestions List
                    AnimatedVisibility(visible = filteredSuggestions.isNotEmpty() && productNameInput.isNotBlank() && selectedProduct == null) {
                        Surface(
                            color = SlateBackground,
                            shape = RoundedCornerShape(8.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, BorderSubtle),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp)
                        ) {
                            Column(modifier = Modifier.padding(6.dp)) {
                                Text(
                                    text = "اقتراحات الأصناف المعتمدة (اضغط للاختيار):",
                                    fontSize = 10.sp,
                                    color = TextMuted,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                                filteredSuggestions.forEach { item ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                productNameInput = item.nameAr
                                                selectedProduct = item
                                                selectedSize = item.sizes.firstOrNull() ?: "قياسي"
                                                selectedUnit = item.unit
                                            }
                                            .padding(horizontal = 8.dp, vertical = 6.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = item.nameAr,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Medium,
                                                color = RoyalNavyPrimary
                                            )
                                            Text(
                                                text = "${item.brand} • كود: ${item.sku}",
                                                fontSize = 10.sp,
                                                color = TextSecondary
                                            )
                                        }
                                        Text(
                                            text = "${formatEgicPrice(item.baseReferencePrice)} ج.م",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = GoldAccentDark
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Quantity Field with Controls
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = quantityInput,
                            onValueChange = { quantityInput = it.filter { char -> char.isDigit() } },
                            label = { Text("الكمية") },
                            leadingIcon = {
                                Icon(Icons.Default.FormatListNumbered, contentDescription = null, tint = GoldAccentDark)
                            },
                            modifier = Modifier
                                .weight(1.2f)
                                .testTag("quantity_input"),
                            shape = RoundedCornerShape(10.dp),
                            singleLine = true
                        )

                        // Plus / Minus Buttons
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            FilledIconButton(
                                onClick = {
                                    val current = quantityInput.toIntOrNull() ?: 1
                                    if (current > 1) quantityInput = (current - 1).toString()
                                },
                                colors = IconButtonDefaults.filledIconButtonColors(containerColor = SlateBackground, contentColor = RoyalNavyPrimary),
                                modifier = Modifier
                                    .size(44.dp)
                                    .testTag("qty_minus_btn")
                            ) {
                                Icon(Icons.Default.Remove, contentDescription = "تقليل")
                            }

                            Spacer(modifier = Modifier.width(6.dp))

                            FilledIconButton(
                                onClick = {
                                    val current = quantityInput.toIntOrNull() ?: 1
                                    quantityInput = (current + 1).toString()
                                },
                                colors = IconButtonDefaults.filledIconButtonColors(containerColor = GoldAccent, contentColor = RoyalNavyPrimary),
                                modifier = Modifier
                                    .size(44.dp)
                                    .testTag("qty_plus_btn")
                            ) {
                                Icon(Icons.Default.Add, contentDescription = "زيادة")
                            }
                        }
                    }

                    // Quick Quantity Buttons (5, 10, 20, 50, 100)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(5, 10, 20, 50, 100).forEach { qty ->
                            Surface(
                                color = if (quantityInput == qty.toString()) GoldAccent else SlateBackground,
                                shape = RoundedCornerShape(6.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, BorderSubtle),
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { quantityInput = qty.toString() }
                            ) {
                                Text(
                                    text = "$qty",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                    color = if (quantityInput == qty.toString()) RoyalNavyPrimary else TextSecondary,
                                    modifier = Modifier.padding(vertical = 4.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Size and Unit Selection Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = selectedSize,
                            onValueChange = { selectedSize = it },
                            label = { Text("المقاس") },
                            placeholder = { Text("مثال: 25 مم، 1/2 بوصة") },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("size_input"),
                            shape = RoundedCornerShape(10.dp),
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = selectedUnit,
                            onValueChange = { selectedUnit = it },
                            label = { Text("الوحدة") },
                            placeholder = { Text("قطعة، متر، طقم") },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("unit_input"),
                            shape = RoundedCornerShape(10.dp),
                            singleLine = true
                        )
                    }

                    // Quick size chips for standard plumbing
                    Spacer(modifier = Modifier.height(6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        val sizes = listOf("20 مم (1/2\")", "25 مم (3/4\")", "32 مم (1\")", "50 مم (1.5\")", "75 مم (3\")", "110 مم (4\")")
                        items(sizes) { s ->
                            Surface(
                                color = if (selectedSize == s) GoldAccent else SlateBackground,
                                shape = RoundedCornerShape(6.dp),
                                modifier = Modifier.clickable { selectedSize = s }
                            ) {
                                Text(
                                    text = s,
                                    fontSize = 10.sp,
                                    color = if (selectedSize == s) RoyalNavyPrimary else TextSecondary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Optional Notes Field
                    OutlinedTextField(
                        value = notesInput,
                        onValueChange = { notesInput = it },
                        label = { Text("ملاحظات خاصة بالصنف (اختياري)") },
                        placeholder = { Text("مثال: ألماني أصلي مع شهادة الضمان، سن نحاس...") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Add Button
                    Button(
                        onClick = {
                            if (productNameInput.isNotBlank()) {
                                val qty = quantityInput.toIntOrNull() ?: 1
                                if (selectedProduct != null) {
                                    viewModel.addProductToDraftBoq(
                                        product = selectedProduct!!,
                                        quantity = qty,
                                        size = selectedSize
                                    )
                                } else {
                                    viewModel.addCustomItemToDraftBoq(
                                        name = productNameInput,
                                        category = selectedCategoryFilter,
                                        size = selectedSize,
                                        quantity = qty,
                                        unit = selectedUnit,
                                        notes = notesInput
                                    )
                                }
                                // Reset form for next entry
                                productNameInput = ""
                                selectedProduct = null
                                notesInput = ""
                            }
                        },
                        enabled = productNameInput.isNotBlank(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("add_item_to_boq_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = GoldAccent,
                            contentColor = RoyalNavyPrimary
                        ),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Default.AddShoppingCart, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "+ إضافة الصنف إلى جدول المقايسة",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // 4. Added Items List
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "أصناف المقايسة الحالية (${draftItems.size})",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = RoyalNavyPrimary
                )
                if (draftItems.isNotEmpty()) {
                    Text(
                        text = "إجمالي الكمية: ${draftItems.sumOf { it.quantity }} وحدة",
                        fontSize = 11.sp,
                        color = GoldAccentDark,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        if (draftItems.isEmpty()) {
            item {
                Surface(
                    color = PureWhite,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier.padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.PlaylistAdd,
                                contentDescription = null,
                                tint = TextMuted,
                                modifier = Modifier.size(40.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "لم تقم بإضافة أي أصناف بعد إلى المقايسة",
                                fontSize = 13.sp,
                                color = TextSecondary,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = "اختر من أصناف التأسيس والتشطيب أعلاه وأضف الكميات المطلوبة",
                                fontSize = 11.sp,
                                color = TextMuted
                            )
                        }
                    }
                }
            }
        } else {
            items(draftItems) { item ->
                ElevatedCard(
                    colors = CardDefaults.elevatedCardColors(containerColor = PureWhite),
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
                            Text(
                                text = item.productNameAr,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = RoyalNavyPrimary
                            )
                            Text(
                                text = "المقاس: ${item.size} • الوحدة: ${item.unit} • القسم: ${item.categoryNameAr}",
                                fontSize = 11.sp,
                                color = TextSecondary
                            )
                            if (item.notes.isNotBlank()) {
                                Text(
                                    text = "ملاحظة: ${item.notes}",
                                    fontSize = 10.sp,
                                    color = GoldAccentDark
                                )
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { viewModel.updateDraftItemQuantity(item.id, item.quantity - 1) },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(Icons.Default.Remove, contentDescription = "تقليل", modifier = Modifier.size(16.dp))
                            }

                            Text(
                                text = "${item.quantity}",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 4.dp)
                            )

                            IconButton(
                                onClick = { viewModel.updateDraftItemQuantity(item.id, item.quantity + 1) },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = "زيادة", modifier = Modifier.size(16.dp))
                            }

                            IconButton(
                                onClick = { viewModel.removeDraftItem(item.id) },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    Icons.Default.DeleteOutline,
                                    contentDescription = "حذف",
                                    tint = CrimsonError,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // 5. Client & Project Details Card
        item {
            ElevatedCard(
                colors = CardDefaults.elevatedCardColors(containerColor = PureWhite),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "بيانات موقع التسليم والتوريد:",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = RoyalNavyPrimary
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = customerName,
                        onValueChange = { customerName = it },
                        label = { Text("اسم العميل أو المهندس المشرف") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = customerPhone,
                        onValueChange = { customerPhone = it },
                        label = { Text("رقم الهاتف للتواصل وتنسيق التوريد") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = deliveryCity,
                            onValueChange = { deliveryCity = it },
                            label = { Text("المحافظة") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = deliveryAddress,
                            onValueChange = { deliveryAddress = it },
                            label = { Text("العنوان التفصيلي وموقع العمل") },
                            modifier = Modifier.weight(2f),
                            singleLine = true
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "طريقة توزيع المقايسة على التجار:",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = RoyalNavyPrimary
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    BOQStrategy.values().forEach { strat ->
                        val isSel = strat == selectedStrategy
                        Surface(
                            color = if (isSel) RoyalNavyPrimary.copy(alpha = 0.08f) else PureWhite,
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                if (isSel) RoyalNavyPrimary else BorderSubtle
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp)
                                .clickable { selectedStrategy = strat }
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(selected = isSel, onClick = { selectedStrategy = strat })
                                Spacer(modifier = Modifier.width(6.dp))
                                Column {
                                    Text(strat.titleAr, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    Text(strat.descriptionAr, fontSize = 10.sp, color = TextSecondary)
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Final Submission Button
                    Button(
                        onClick = {
                            viewModel.submitDraftBOQ(
                                customerName = customerName,
                                customerPhone = customerPhone,
                                city = deliveryCity,
                                address = deliveryAddress,
                                strategy = selectedStrategy
                            )
                        },
                        enabled = draftItems.isNotEmpty() && customerName.isNotBlank() && customerPhone.isNotBlank(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("submit_new_boq_btn"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = RoyalNavyPrimary,
                            contentColor = PureWhite
                        ),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Default.Send, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "إرسال المقايسة لتجار السباكة واستقبال عروض الأسعار",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
