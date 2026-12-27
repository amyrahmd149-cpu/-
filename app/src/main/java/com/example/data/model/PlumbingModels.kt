package com.example.data.model

import java.util.UUID

// ==========================================
// 1. Roles & User System
// ==========================================
enum class UserRole(val titleAr: String, val badge: String) {
    CUSTOMER("بوابة العميل", "عميل"),
    MERCHANT("بوابة التاجر", "تاجر معتمد"),
    DELIVERY("الشحن والمندوب", "لوجستيات"),
    ADMIN("الإدارة المركزية", "مدير النظام")
}

// ==========================================
// 2. Master Catalog & Products
// ==========================================
data class ProductCategory(
    val id: String,
    val nameAr: String,
    val iconName: String,
    val description: String,
    val commissionPercent: Double = 5.0
)

data class MasterProduct(
    val id: String,
    val sku: String,
    val barcode: String = "",
    val nameAr: String,
    val categoryId: String,
    val categoryNameAr: String,
    val brand: String,
    val manufacturer: String,
    val descriptionAr: String,
    val sizes: List<String>,
    val colors: List<String>,
    val material: String,
    val originCountry: String,
    val unit: String, // قطعة, متر, لفة, طقم, كرتونة, عبوة, كجم
    val baseReferencePrice: Double, // السعر المرجعي الأساسي
    val specifications: Map<String, String>,
    val isDemo: Boolean = true,
    val sizePrices: Map<String, Double> = emptyMap(),
    val priceListVersion: String = "19 نوفمبر 2026 (شامل الضريبة)",
    val workStage: String = "", // "FOUNDATION" أو "FINISHING"
    val priceListId: String = "" // معرف اللستة التابع لها الصنف
) {
    fun priceForSize(size: String): Double = sizePrices[size] ?: baseReferencePrice
}

data class PriceListMetadata(
    val companyKey: String,
    val companyNameAr: String,
    val versionLabel: String,
    val lastUpdatedMillis: Long = System.currentTimeMillis(),
    val adjustmentPercent: Double = 0.0,
    val includesVat: Boolean = true,
    val workStage: String = "FOUNDATION", // "FOUNDATION" أو "FINISHING"
    val itemCount: Int = 0
)

// ==========================================
// 3. Merchants & Store Management
// ==========================================
data class MerchantStore(
    val id: String,
    val nameAr: String,
    val ownerName: String,
    val phone: String,
    val city: String,
    val address: String,
    val latitude: Double,
    val longitude: Double,
    val isOpen: Boolean = true,
    val rating: Double = 4.8,
    val reviewCount: Int = 124,
    val prepTimeHours: String = "2-4 ساعات",
    val deliveryRadiusKm: Double = 30.0,
    val isVerified: Boolean = true,
    val commissionRateOverride: Double? = null,
    val commercialRegister: String = "CR-892147",
    val taxCardNumber: String = "TX-551930"
)

data class MerchantInventoryItem(
    val id: String = UUID.randomUUID().toString(),
    val merchantId: String,
    val productId: String,
    val productNameAr: String,
    val sku: String,
    val categoryNameAr: String,
    val purchaseCost: Double, // تكلفة الشراء
    val salePrice: Double,    // سعر البيع الأساسي
    val discountPercent: Double = 0.0,
    val actualStock: Int,     // الكمية الفعلية بالمخزن
    val reservedStock: Int = 0, // الكمية المحجوزة لمقايسات وطلبات
    val minStockAlert: Int = 5,
    val isAvailable: Boolean = true,
    val lastUpdated: Long = System.currentTimeMillis()
) {
    val availableStock: Int get() = (actualStock - reservedStock).coerceAtLeast(0)
    val effectivePrice: Double get() = salePrice * (1.0 - (discountPercent / 100.0))
}

enum class MovementType(val titleAr: String, val isPositive: Boolean) {
    OPENING_BALANCE("رصيد افتتاحي", true),
    PURCHASE_RECEIPT("شراء / وارد مخزني", true),
    SALES_OUTBOUND("مبيعات / منصرف", false),
    BOQ_RESERVED("حجز مقايسة", false),
    CUSTOMER_RETURN("مرتجع عميل", true),
    SUPPLIER_RETURN("مرتجع مورد", false),
    STOCK_ADJUSTMENT("تسوية جرد", true),
    DAMAGED_LOSS("تالف أو فاقد", false)
}

data class StockMovement(
    val id: String = UUID.randomUUID().toString(),
    val merchantId: String,
    val productId: String,
    val productNameAr: String,
    val movementType: MovementType,
    val quantity: Int,
    val balanceAfter: Int,
    val timestamp: Long = System.currentTimeMillis(),
    val referenceDoc: String,
    val note: String = ""
)

// ==========================================
// 4. Purchasing & Suppliers (Merchant)
// ==========================================
data class Supplier(
    val id: String,
    val nameAr: String,
    val phone: String,
    val city: String,
    val currentBalanceOwed: Double = 0.0
)

data class PurchaseInvoice(
    val id: String,
    val merchantId: String,
    val supplierId: String,
    val supplierNameAr: String,
    val date: String,
    val totalAmount: Double,
    val paidAmount: Double,
    val remainingAmount: Double,
    val paymentTerms: String, // نقدي, آجل, جزئي
    val itemsSummary: String,
    val isReceivedInStock: Boolean = true
)

// ==========================================
// 5. Smart BOQ (نظام المقايسات الذكي)
// ==========================================
enum class BOQStrategy(val titleAr: String, val descriptionAr: String) {
    SINGLE_MERCHANT("تاجر واحد شامل", "اختيار تاجر يوفر جميع الأصناف بأفضل سعر وخدمة متكاملة"),
    SMART_SPLIT("تجميع ذكي من عدة تجار", "تقسيم الأصناف على أفضل التجار المتخصصين لتوفير أعلى خصم وأسرع توصيل"),
    CLOSEST_FIRST("أقرب تاجر لموقعك أولاً", "إرسال المقايسة للأقرب جغرافياً لتقليل وقت وتكلفة الشحن")
}

enum class BOQStatus(val titleAr: String) {
    DRAFT("مسودة"),
    SUBMITTED("تم الإرسال للتسعير"),
    OFFERS_RECEIVED("تم استلام عروض التجار"),
    READY_FOR_SELECTION("جاهز لاختيار العميل"),
    ACCEPTED("تم قبول العرض وتحويله لطلب"),
    EXPIRED("انتهت الصلاحية"),
    REJECTED("ملغي")
}

data class BOQItem(
    val id: String = UUID.randomUUID().toString(),
    val productId: String? = null,
    val productNameAr: String,
    val categoryNameAr: String,
    val sku: String = "",
    val size: String,
    val quantity: Int,
    val unit: String,
    val notes: String = "",
    val isCustomUnlisted: Boolean = false,
    val photoNote: String? = null
)

data class BOQOfferItem(
    val boqItemId: String,
    val productNameAr: String,
    val quantity: Int,
    val unit: String,
    val unitBasePrice: Double,
    val discountPercent: Double,
    val unitNetPrice: Double,
    val totalNetPrice: Double,
    val isAvailable: Boolean = true,
    val note: String = ""
)

data class BOQMerchantOffer(
    val id: String = UUID.randomUUID().toString(),
    val boqId: String,
    val merchantId: String,
    val merchantNameAr: String,
    val merchantRating: Double,
    val distanceKm: Double,
    val prepTimeHours: String,
    val shippingCost: Double,
    val items: List<BOQOfferItem>,
    val subtotal: Double,
    val totalDiscount: Double,
    val netProductsTotal: Double,
    val grandTotal: Double, // netProductsTotal + shippingCost
    val notes: String = "",
    val status: String = "نشط",
    val createdAt: Long = System.currentTimeMillis()
)

data class SmartBOQ(
    val id: String,
    val boqNumber: String,
    val customerName: String,
    val customerPhone: String,
    val deliveryCity: String,
    val deliveryAddress: String,
    val strategy: BOQStrategy,
    val items: List<BOQItem>,
    val status: BOQStatus,
    val createdAt: Long = System.currentTimeMillis(),
    val deadlineMinutes: Int = 120,
    val offers: List<BOQMerchantOffer> = emptyList()
)

// ==========================================
// 6. Orders & Shipments
// ==========================================
enum class OrderStatus(val titleAr: String) {
    PENDING_PAYMENT("بانتظار الدفع"),
    PAID_CONFIRMED("مؤكد وتم الدفع DEMO"),
    IN_PREPARATION("قيد التجهيز لدى التاجر"),
    READY_FOR_PICKUP("جاهز للاستلام"),
    OUT_FOR_DELIVERY("قيد الشحن والتوصيل"),
    DELIVERED("تم التسليم بنجاح"),
    RETURNED("مرتجع"),
    DISPUTED("محل نزاع")
}

enum class ShipmentStatus(val titleAr: String) {
    PENDING_ACCEPTANCE("بانتظار موافقة شركة الشحن"),
    ACCEPTED("تم قبول المهمة"),
    WAITING_PICKUP("في انتظار استلام البضاعة من المتجر"),
    PICKED_UP("تم استلام البضاعة"),
    ON_THE_WAY("الشحنة في الطريق للعميل"),
    ARRIVED_ZONE("وصلت لمنطقة العميل"),
    DELIVERED("تم التسليم وإثبات الوصول"),
    FAILED("تعذر التسليم")
}

data class OrderShipment(
    val id: String = UUID.randomUUID().toString(),
    val orderId: String,
    val merchantId: String,
    val merchantNameAr: String,
    val merchantAddress: String,
    val shippingCompanyNameAr: String,
    val courierName: String = "أحمد رضوان (مندوب رقم 304)",
    val courierPhone: String = "01098765432",
    val trackingCode: String,
    val status: ShipmentStatus,
    val itemsSummary: String,
    val shippingFee: Double,
    val proofOfDeliveryNote: String = "",
    val deliveryTimestamp: Long? = null
)

data class CustomerOrder(
    val id: String,
    val orderNumber: String,
    val quotationId: String?,
    val customerName: String,
    val customerPhone: String,
    val deliveryAddress: String,
    val deliveryCity: String,
    val itemsCount: Int,
    val itemsDetails: String,
    val productsTotal: Double,
    val shippingTotal: Double,
    val taxVatAmount: Double,
    val grandTotal: Double,
    val paymentMethodAr: String,
    val paymentStatusAr: String = "تم الدفع إلكترونياً (محاكاة DEMO)",
    val orderStatus: OrderStatus,
    val createdAt: Long = System.currentTimeMillis(),
    val shipments: List<OrderShipment> = emptyList(),
    val customerRating: Float? = null,
    val customerReviewNote: String? = null
)

// ==========================================
// 7. Merchant Accounting & Treasury
// ==========================================
data class MerchantAccountingState(
    val treasuryCashBalance: Double = 45800.0,   // رصيد الخزينة نقدًا
    val bankAccountBalance: Double = 120500.0,   // الحساب البنكي
    val totalSalesYtd: Double = 345000.0,        // إجمالي المبيعات
    val cogsYtd: Double = 258000.0,              // تكلفة البضاعة المباعة
    val operationalExpenses: Double = 18500.0,   // مصاريف تشغيلية
    val platformCommissionsDeducted: Double = 17250.0, // عمولات المنصة
    val pendingPlatformSettlement: Double = 28400.0    // مستحقات معلقة للصرف
) {
    val grossProfit: Double get() = totalSalesYtd - cogsYtd
    val netProfit: Double get() = grossProfit - operationalExpenses - platformCommissionsDeducted
}

// ==========================================
// 8. Shipping Companies & Agents
// ==========================================
data class ShippingCompany(
    val id: String,
    val nameAr: String,
    val phone: String,
    val coverageZones: List<String>,
    val baseRate: Double,
    val perKmRate: Double,
    val activeCouriersCount: Int = 18
)

data class CourierTask(
    val id: String,
    val shipmentId: String,
    val orderNumber: String,
    val merchantNameAr: String,
    val pickupAddress: String,
    val customerName: String,
    val deliveryAddress: String,
    val customerPhone: String,
    val totalAmountToCollect: Double, // 0 if prepaid
    val isPickedUp: Boolean,
    val isDelivered: Boolean,
    val proofNote: String = ""
)

// ==========================================
// 9. Super Admin & Platform Metrics
// ==========================================
data class PlatformMetrics(
    val totalGmv: Double = 2480000.0,
    val platformNetCommission: Double = 124000.0,
    val totalOrdersCount: Int = 1420,
    val activeMerchantsCount: Int = 48,
    val activeShippingPartnersCount: Int = 6,
    val activeBoqRequestsCount: Int = 15,
    val globalCommissionRatePercent: Double = 5.0,
    val vatRatePercent: Double = 14.0,
    val selectedCurrencyCode: String = "EGP",
    val selectedCurrencySymbol: String = "ج.م"
)

data class AuditLogEntry(
    val id: String = UUID.randomUUID().toString(),
    val timestamp: Long = System.currentTimeMillis(),
    val actorRole: String,
    val actionCategory: String,
    val descriptionAr: String,
    val entityReference: String
)
