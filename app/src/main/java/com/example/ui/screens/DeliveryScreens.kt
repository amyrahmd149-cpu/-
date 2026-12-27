package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.model.CourierTask
import com.example.ui.PlumbingMarketViewModel
import com.example.ui.components.StatusBadge
import com.example.ui.theme.*

@Composable
fun DeliveryPortalView(viewModel: PlumbingMarketViewModel) {
    val shippingCompanies by viewModel.shippingCompanies.collectAsState()
    val courierTasks by viewModel.courierTasks.collectAsState()

    var taskForDeliveryProof by remember { mutableStateOf<CourierTask?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(SlateBackground)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Courier Driver Identity Header
        item {
            ElevatedCard(
                colors = CardDefaults.elevatedCardColors(containerColor = RoyalNavyPrimary),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(CircleShape)
                                .background(GoldAccent),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.DirectionsRun, contentDescription = null, tint = RoyalNavyPrimary, modifier = Modifier.size(28.dp))
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("أحمد رضوان (مندوب رقم 304)", color = PureWhite, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            Text("شركة بوسطة Bosta السريعة • القاهرة الكبرى", color = BorderSubtle, fontSize = 11.sp)
                        }
                    }

                    Surface(
                        color = EmeraldSuccess,
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Text(
                            text = "متاح ومناوب",
                            color = PureWhite,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }

        // Active Tasks Section
        item {
            Text(
                text = "مهام الشحن والتسليم الموكلة إليك (${courierTasks.size})",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = RoyalNavyPrimary
            )
        }

        if (courierTasks.isEmpty()) {
            item {
                Surface(
                    color = PureWhite,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(modifier = Modifier.padding(32.dp), contentAlignment = Alignment.Center) {
                        Text("لا توجد مهام تسليم مسندة إليك حالياً", color = TextMuted, fontSize = 13.sp)
                    }
                }
            }
        } else {
            items(courierTasks) { task ->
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
                                text = "طلب: ${task.orderNumber}",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = RoyalNavyPrimary
                            )

                            StatusBadge(
                                text = when {
                                    task.isDelivered -> "تم التسليم بنجاح"
                                    task.isPickedUp -> "قيد التوصيل للعميل"
                                    else -> "بانتظار الاستلام من المتجر"
                                },
                                color = when {
                                    task.isDelivered -> EmeraldSuccess
                                    task.isPickedUp -> GoldAccentDark
                                    else -> AmberWarning
                                }
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Pickup Info
                        Surface(
                            color = SlateBackground,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Store, contentDescription = null, tint = RoyalNavyPrimary, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("نقطة الاستلام (التاجر):", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                }
                                Text(task.merchantNameAr, fontSize = 11.sp, color = TextPrimary)
                                Text(task.pickupAddress, fontSize = 10.sp, color = TextSecondary)
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        // Delivery Info
                        Surface(
                            color = SlateBackground,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.LocationOn, contentDescription = null, tint = CrimsonError, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("عنوان العميل والتسليم:", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                }
                                Text("${task.customerName} (${task.customerPhone})", fontSize = 11.sp, color = TextPrimary)
                                Text(task.deliveryAddress, fontSize = 10.sp, color = TextSecondary)
                            }
                        }

                        if (task.proofNote.isNotBlank()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "إثبات التسليم POD: ${task.proofNote}",
                                fontSize = 11.sp,
                                color = EmeraldSuccess,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Action Buttons
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (!task.isPickedUp) {
                                Button(
                                    onClick = { viewModel.markTaskPickedUp(task.id) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("courier_pickup_${task.id}"),
                                    colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = RoyalNavyPrimary),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("استلام البضاعة من التاجر", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            } else if (!task.isDelivered) {
                                Button(
                                    onClick = { taskForDeliveryProof = task },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("courier_deliver_${task.id}"),
                                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccess, contentColor = PureWhite),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Icon(Icons.Default.DoneAll, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("تأكيد التسليم للعميل (POD)", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            } else {
                                Surface(
                                    color = EmeraldSuccess.copy(alpha = 0.15f),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Box(modifier = Modifier.padding(8.dp), contentAlignment = Alignment.Center) {
                                        Text("تم إنجاز المهمة وتسليم الطرد للعميل بنجاح", color = EmeraldSuccess, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Shipping Partners Overview
        item {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "شركات الشحن المعتمدة على المنصة",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = RoyalNavyPrimary
            )
        }

        items(shippingCompanies) { comp ->
            Surface(
                color = PureWhite,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(comp.nameAr, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = RoyalNavyPrimary)
                        Text("طاقم العمل: ${comp.activeCouriersCount} مندوب", fontSize = 11.sp, color = GoldAccentDark)
                    }
                    Text("مناطق التغطية: ${comp.coverageZones.joinToString("، ")}", fontSize = 11.sp, color = TextSecondary)
                    Text("التعريفة: فتح عداد ${comp.baseRate.toInt()} ج.م + ${comp.perKmRate} ج.م لكل كم", fontSize = 10.sp, color = TextMuted)
                }
            }
        }
    }

    // Proof of Delivery Dialog
    if (taskForDeliveryProof != null) {
        val task = taskForDeliveryProof!!
        var proofNote by remember { mutableStateOf("استلم العميل الطرد شخصياً مطابقاً للمقايسة مع التوقيع الإلكتروني") }

        Dialog(onDismissRequest = { taskForDeliveryProof = null }) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = PureWhite,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text("تسجيل إثبات التسليم (Proof of Delivery)", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = RoyalNavyPrimary)
                    Text("للطلب رقم: ${task.orderNumber} - العميل: ${task.customerName}", fontSize = 11.sp, color = TextSecondary)

                    Spacer(modifier = Modifier.height(14.dp))

                    OutlinedTextField(
                        value = proofNote,
                        onValueChange = { proofNote = it },
                        label = { Text("بيان إثبات التسليم والتوقيع") },
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 3
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = {
                            viewModel.markTaskDelivered(task.id, proofNote)
                            taskForDeliveryProof = null
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccess, contentColor = PureWhite)
                    ) {
                        Text("تأكيد التسليم النهائي للطلب", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
