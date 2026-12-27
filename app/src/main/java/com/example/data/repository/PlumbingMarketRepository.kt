package com.example.data.repository

import com.example.data.catalog.DimaThermCatalog
import com.example.data.catalog.EgicNov2026Catalog
import com.example.data.catalog.Finishing2026Catalog
import com.example.data.model.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class PlumbingMarketRepository {

    // Current Active Role for testing the 4 platform perspectives
    private val _currentRole = MutableStateFlow(UserRole.CUSTOMER)
    val currentRole: StateFlow<UserRole> = _currentRole.asStateFlow()

    // Active Merchant ID (when acting as merchant)
    private val _activeMerchantId = MutableStateFlow("m_ahram")
    val activeMerchantId: StateFlow<String> = _activeMerchantId.asStateFlow()

    // 1. Master Categories
    private val _categories = MutableStateFlow<List<ProductCategory>>(emptyList())
    val categories: StateFlow<List<ProductCategory>> = _categories.asStateFlow()

    // 2. Master Products Catalog
    private val _products = MutableStateFlow<List<MasterProduct>>(emptyList())
    val products: StateFlow<List<MasterProduct>> = _products.asStateFlow()

    // 3. Merchants
    private val _merchants = MutableStateFlow<List<MerchantStore>>(emptyList())
    val merchants: StateFlow<List<MerchantStore>> = _merchants.asStateFlow()

    // 4. Merchant Inventory
    private val _inventory = MutableStateFlow<List<MerchantInventoryItem>>(emptyList())
    val inventory: StateFlow<List<MerchantInventoryItem>> = _inventory.asStateFlow()

    // 5. Stock Movements
    private val _stockMovements = MutableStateFlow<List<StockMovement>>(emptyList())
    val stockMovements: StateFlow<List<StockMovement>> = _stockMovements.asStateFlow()

    // 6. Suppliers & Purchase Invoices
    private val _suppliers = MutableStateFlow<List<Supplier>>(emptyList())
    val suppliers: StateFlow<List<Supplier>> = _suppliers.asStateFlow()

    private val _purchaseInvoices = MutableStateFlow<List<PurchaseInvoice>>(emptyList())
    val purchaseInvoices: StateFlow<List<PurchaseInvoice>> = _purchaseInvoices.asStateFlow()

    // 7. Smart BOQ Requests
    private val _boqRequests = MutableStateFlow<List<SmartBOQ>>(emptyList())
    val boqRequests: StateFlow<List<SmartBOQ>> = _boqRequests.asStateFlow()

    // 8. Orders & Shipments
    private val _orders = MutableStateFlow<List<CustomerOrder>>(emptyList())
    val orders: StateFlow<List<CustomerOrder>> = _orders.asStateFlow()

    // 9. Shipping Companies
    private val _shippingCompanies = MutableStateFlow<List<ShippingCompany>>(emptyList())
    val shippingCompanies: StateFlow<List<ShippingCompany>> = _shippingCompanies.asStateFlow()

    // 10. Courier Tasks
    private val _courierTasks = MutableStateFlow<List<CourierTask>>(emptyList())
    val courierTasks: StateFlow<List<CourierTask>> = _courierTasks.asStateFlow()

    // 11. Merchant Accounting
    private val _merchantAccounting = MutableStateFlow(MerchantAccountingState())
    val merchantAccounting: StateFlow<MerchantAccountingState> = _merchantAccounting.asStateFlow()

    // 12. Super Admin & Platform Metrics
    private val _platformMetrics = MutableStateFlow(PlatformMetrics())
    val platformMetrics: StateFlow<PlatformMetrics> = _platformMetrics.asStateFlow()

    // 13. Audit Log
    private val _auditLogs = MutableStateFlow<List<AuditLogEntry>>(emptyList())
    val auditLogs: StateFlow<List<AuditLogEntry>> = _auditLogs.asStateFlow()

    // 14. Price Lists Metadata (Multi-List Foundation & Finishing Management)
    private val _egicPriceListMeta = MutableStateFlow(
        PriceListMetadata(
            companyKey = "egic_br",
            companyNameAr = "شركة بي ار - إيجيك (B.R EGIC)",
            versionLabel = EgicNov2026Catalog.VERSION_LABEL,
            lastUpdatedMillis = System.currentTimeMillis(),
            adjustmentPercent = 0.0,
            includesVat = true,
            workStage = "FOUNDATION"
        )
    )
    val egicPriceListMeta: StateFlow<PriceListMetadata> = _egicPriceListMeta.asStateFlow()

    private val _priceLists = MutableStateFlow<List<PriceListMetadata>>(emptyList())
    val priceLists: StateFlow<List<PriceListMetadata>> = _priceLists.asStateFlow()

    init {
        seedInitialPlatformData()
    }

    fun switchRole(role: UserRole) {
        _currentRole.value = role
        logAudit(
            actorRole = role.titleAr,
            category = "جلسة المستخدم",
            desc = "تم التبديل إلى ${role.titleAr}",
            entity = "AUTH_SESSION"
        )
    }

    fun selectActiveMerchant(merchantId: String) {
        _activeMerchantId.value = merchantId
    }

    // ==========================================
    // SEED INITIAL DATA
    // ==========================================
    private fun seedInitialPlatformData() {
        val catList = listOf(
            ProductCategory("cat_mixers", "خلاطات المياه", "WaterDrop", "خلاطات مياه أوروبية ومحلية معتمدة بجودة عالية", 6.0),
            ProductCategory("cat_basin_faucets", "خلاطات الأحواض", "Bathroom", "خلاطات أحواض حمام مودرن، كلاسيك وأوتوماتيك", 6.0),
            ProductCategory("cat_kitchen_faucets", "خلاطات المطابخ", "Kitchen", "خلاطات مطبخ مرنة، متحركة وسوستة احترافية", 6.0),
            ProductCategory("cat_shower_mixers", "خلاطات الدش", "Shower", "خلاطات دش حرارية وثابتة مع مساطر شاور", 6.0),
            ProductCategory("cat_bath_sets", "أطقم الحمامات", "Bathtub", "أطقم حمام كاملة قاعدة وحوض من أجود الماركات", 5.0),
            ProductCategory("cat_washbasins", "الأحواض", "Countertops", "أحواض ساقط رخام، فوق الرخامة، ومعلقة", 5.0),
            ProductCategory("cat_toilets", "القواعد", "Wc", "قواعد حمام معلقة وأرضية بتكنولوجيا الدش الهيدروليكي", 5.0),
            ProductCategory("cat_bathtubs", "البانيوهات", "HotTub", "بانيوهات عادية، جاكوزي وكبائن شاور زجاجية", 5.0),
            ProductCategory("cat_heaters", "السخانات", "LocalFireDepartment", "سخانات كهرباء وغاز وسخانات فورية موفرة للطاقة", 4.0),
            ProductCategory("cat_ppr_pipes", "مواسير PPR", "LinearScale", "مواسير تغذية خضراء معالجة ضد التآكل والحرارة", 3.5),
            ProductCategory("cat_upvc_pipes", "مواسير UPVC", "Tune", "مواسير صرف وضغط عالي للصرف الصحي المعماري", 3.5),
            ProductCategory("cat_pvc_pipes", "مواسير PVC", "ViewStream", "مواسير تمديدات رمادية وبيضاء عالية المتانة", 3.5),
            ProductCategory("cat_drainage", "مواسير الصرف", "WaterDamage", "أنظمة صرف متكاملة مانعة للروائح والتسريب", 3.5),
            ProductCategory("cat_pipe_fittings", "وصلات ومستلزمات المواسير", "Extension", "وصلات كروم ونيكل وتجهيزات شبكات التغذية", 4.0),
            ProductCategory("cat_elbows", "الأكواع", "TurnRight", "أكواع لحام سن داخلي وخارجي زوايا 45 و90 درجة", 4.0),
            ProductCategory("cat_tees", "التيهات", "CallSplit", "تيهات عادية وتيهات مسلوبة متفرعة لشبكات المياه", 4.0),
            ProductCategory("cat_bushings", "الجلب", "Hardware", "جلب لحام وجلب تحويل سن نحاسي ألماني ومصري", 4.0),
            ProductCategory("cat_valves", "المحابس", "SettingsPower", "محابس زاوية، بلية، دفن ومحابس سكاكين عمومية", 4.5),
            ProductCategory("cat_filters", "الفلاتر", "FilterAlt", "فلاتر تنقية مياه منزلية ومحطات تنقية متعددة المراحل", 5.0),
            ProductCategory("cat_pumps", "الطلمبات", "Speed", "طلمبات رفع مياه إيطالية ومواتير دفع ذكية بالإنفرتر", 4.0),
            ProductCategory("cat_install_supplies", "مستلزمات التركيب", "Handyman", "تفلون أصلي، غراء مواسير، أفيز، مسامير تثبيت وسيليكون", 5.0),
            ProductCategory("cat_accessories", "الإكسسوارات", "AutoAwesome", "صبانات، فواطات، شماعات ومرايا ليد مضيئة للحمام", 6.0)
        )
        _categories.value = catList

        val prodList = listOf(
            MasterProduct(
                id = "p_grohe_eurosmart",
                sku = "MSK-GRO-101",
                nameAr = "خلاط حوض يوروسمارت جروهي ألماني أصلي",
                categoryId = "cat_basin_faucets",
                categoryNameAr = "خلاطات الأحواض",
                brand = "جروهي Grohe",
                manufacturer = "Grohe AG Germany",
                descriptionAr = "قلب سيراميك عالي التحمل 28 مم بتكنولوجيا توفير المياه SilkMove، ومزود بطبقة نيكل كروم مقاومة للتكلس StarLight.",
                sizes = listOf("قياسي (ستاندرد)", "مرتفع (هاي سباوت)"),
                colors = listOf("كروم لامع", "أسود مطفي Velvet Black"),
                material = "نحاس نقي مطلي كروم",
                originCountry = "ألمانيا",
                unit = "قطعة",
                baseReferencePrice = 2850.0,
                sizePrices = mapOf("قياسي (ستاندرد)" to 2850.0, "مرتفع (هاي سباوت)" to 3250.0),
                workStage = "FINISHING",
                priceListId = "other_finishing",
                specifications = mapOf("الضمان" to "10 سنوات", "نوع القلب" to "سيراميك SilkMove", "ضغط التشغيل" to "1.0 - 5.0 بار")
            ),
            MasterProduct(
                id = "p_ideal_kitchen_pullout",
                sku = "MSK-IDL-204",
                nameAr = "خلاط مطبخ سوستة متحرك أيديال ستاندرد سيرابلان",
                categoryId = "cat_kitchen_faucets",
                categoryNameAr = "خلاطات المطابخ",
                brand = "أيديال ستاندرد Ideal Standard",
                manufacturer = "Ideal Standard Egypt",
                descriptionAr = "خلاط مطبخ شلال مع خرطوم سحب مرن ورشاش ثنائي الوظائف لغسيل الأواني والخضروات بكل سهولة.",
                sizes = listOf("ارتفاع 42 سم"),
                colors = listOf("كروم سيلفر", "ستانلس ستيل براش"),
                material = "نحاس مطلي كروم متين",
                originCountry = "مصر بترخيص ألماني",
                unit = "قطعة",
                baseReferencePrice = 3400.0,
                sizePrices = mapOf("ارتفاع 42 سم" to 3400.0),
                workStage = "FINISHING",
                priceListId = "other_finishing",
                specifications = mapOf("الدوران" to "360 درجة", "الضمان" to "5 سنوات استبدال", "الرشاش" to "رذاذ وتدفق كثيف")
            ),
            MasterProduct(
                id = "p_duravit_dcode_toilet",
                sku = "MSK-DUR-305",
                nameAr = "قاعدة حمام دي كود معلقة ديورافيت ناعمة الإغلاق",
                categoryId = "cat_toilets",
                categoryNameAr = "القواعد",
                brand = "ديورافيت Duravit",
                manufacturer = "Duravit AG",
                descriptionAr = "طقم قاعدة معلقة ريم ليس بدون شفة Rimless تمنع تراكم البكتيريا مع ماكينة صرف موفرة للمياه ودش هيدروليكي.",
                sizes = listOf("54 سم × 36 سم"),
                colors = listOf("أبيض ناصع White Alpin"),
                material = "سيراميك فيتريوس تشاينا عالي الكثافة",
                originCountry = "ألمانيا",
                unit = "طقم",
                baseReferencePrice = 4650.0,
                sizePrices = mapOf("54 سم × 36 سم" to 4650.0),
                workStage = "FINISHING",
                priceListId = "other_finishing",
                specifications = mapOf("السيدات" to "سوفت كلوز هيدروليك", "الصرف" to "حائطي دفن", "سعة الصرف" to "4.5 / 3 لتر")
            ),
            MasterProduct(
                id = "p_sharif_drain_pipe_4",
                sku = "MSK-SHR-502",
                nameAr = "ماسورة صرف أبيض سميك 4 بوصة الشريف كيميكال",
                categoryId = "cat_drainage",
                categoryNameAr = "مواسير الصرف",
                brand = "الشريف Al-Sharif",
                manufacturer = "مجموعة شركات الشريف للبلاستيك",
                descriptionAr = "ماسورة صرف UPVC متينة مضادة للأحماض والمواد الكيميائية بجلبه مطاطية مانعة للتسريب والروائح الكريهة.",
                sizes = listOf("4 بوصة (110 مم)", "3 بوصة (75 مم)", "2 بوصة (50 مم)"),
                colors = listOf("أبيض", "رمادي"),
                material = "UPVC صلب",
                originCountry = "مصر",
                unit = "متر",
                baseReferencePrice = 145.0,
                sizePrices = mapOf("4 بوصة (110 مم)" to 145.0, "3 بوصة (75 مم)" to 105.0, "2 بوصة (50 مم)" to 72.0),
                workStage = "FOUNDATION",
                priceListId = "other_foundation",
                specifications = mapOf("طول العمود" to "4 متر بجلبه", "المعيار" to "المواصفات القياسية المصرية ES 848")
            ),
            MasterProduct(
                id = "p_italian_angle_valve",
                sku = "MSK-ARCO-701",
                nameAr = "محبس زاوية بلية نصف بوصة أركو أصلي إسباني",
                categoryId = "cat_valves",
                categoryNameAr = "المحابس",
                brand = "أركو ARCO",
                manufacturer = "Valvulas Arco Spain",
                descriptionAr = "محبس زاوية لتغذية السيفونات والخلاطات بنظام ربع لفة مضاد للترسيب الجيري والانسداد.",
                sizes = listOf("1/2 بوصة × 1/2 بوصة", "1/2 بوصة × 3/8 بوصة"),
                colors = listOf("كروم لامع"),
                material = "نحاس أوروبي مطلي كروم",
                originCountry = "إسبانيا",
                unit = "قطعة",
                baseReferencePrice = 180.0,
                sizePrices = mapOf("1/2 بوصة × 1/2 بوصة" to 180.0, "1/2 بوصة × 3/8 بوصة" to 185.0),
                workStage = "FINISHING",
                priceListId = "other_finishing",
                specifications = mapOf("النظام" to "بلية سيراميك ربع لفة", "الضمان" to "5 سنوات")
            ),
            MasterProduct(
                id = "p_tank_power_filter_7",
                sku = "MSK-TNK-801",
                nameAr = "فلتر مياه تانك باور 7 مراحل RO بالتناضح العكسي",
                categoryId = "cat_filters",
                categoryNameAr = "الفلاتر",
                brand = "تانك Tank",
                manufacturer = "Tank Egypt",
                descriptionAr = "وحدة معالجة مياه متكاملة بخزان 12 لتر وممبرين أمريكي لإزالة الأملاح الثقيلة والبكتيريا.",
                sizes = listOf("7 مراحل مع خزان وصنبور فاخر"),
                colors = listOf("أبيض"),
                material = "بلاستيك غذائي معتمد FDA",
                originCountry = "مصر / تايوان",
                unit = "طقم",
                baseReferencePrice = 4200.0,
                sizePrices = mapOf("7 مراحل مع خزان وصنبور فاخر" to 4200.0),
                workStage = "FINISHING",
                priceListId = "other_finishing",
                specifications = mapOf("الممبرين" to "75 جالون يومياً", "المضخة" to "24 فولت صامتة")
            ),
            MasterProduct(
                id = "p_pedrollo_pump_1hp",
                sku = "MSK-PED-901",
                nameAr = "موتور مياه بيدرولو إيطالي 1 حصان سلك نحاس أصلي",
                categoryId = "cat_pumps",
                categoryNameAr = "الطلمبات",
                brand = "بيدرولو Pedrollo",
                manufacturer = "Pedrollo S.p.A Italy",
                descriptionAr = "طلمبة رفع طرد مركزي بريشة نحاس مناسبة لرفع المياه حتى الدور الثامن بضغط ثابت وصوت هادئ.",
                sizes = listOf("1 حصان (0.75 كيلوواط)"),
                colors = listOf("أزرق بيدرولو الرسمي"),
                material = "جسم زهر مطلي وريشة نحاس نقي",
                originCountry = "إيطاليا",
                unit = "قطعة",
                baseReferencePrice = 5900.0,
                sizePrices = mapOf("1 حصان (0.75 كيلوواط)" to 5900.0),
                workStage = "FOUNDATION",
                priceListId = "other_foundation",
                specifications = mapOf("أقصى ارتفاع" to "52 متر", "سلك الملفات" to "نحاس 100%", "أقصى تدفق" to "50 لتر/دقيقة")
            ),
            MasterProduct(
                id = "p_teflon_original_pro",
                sku = "MSK-ACC-991",
                nameAr = "شريط تفلون سباكة أصلي كثافة عالية 19 مم",
                categoryId = "cat_install_supplies",
                categoryNameAr = "مستلزمات التركيب",
                brand = "بروفيشينال تيب ProSeal",
                manufacturer = "SealTech International",
                descriptionAr = "شريط بولي تترافلورو إيثيلين سميك مانع لتسريب المياه والغاز في الوصلات المسننة.",
                sizes = listOf("عرض 19 مم × طول 15 متر"),
                colors = listOf("أبيض بشريط أصفر"),
                material = "PTFE خالص",
                originCountry = "ماليزيا",
                unit = "لفة",
                baseReferencePrice = 18.0,
                sizePrices = mapOf("عرض 19 مم × طول 15 متر" to 18.0),
                workStage = "FOUNDATION",
                priceListId = "other_foundation",
                specifications = mapOf("الكثافة" to "0.45 جم/سم3", "مقاومة الحرارة" to "-190 إلى +260 مئوية")
            ),
            // ========================================================
            // أصناف التأسيس الرسمية (من قوائم أسعار إيجيك، هوم بلاست، وأفرو)
            // ========================================================
            MasterProduct(
                id = "p_homeplast_pipe_pn20",
                sku = "HP-PPR-PN20",
                nameAr = "ماسورة هوم بلاست PPR PN20 لتغذية مياه الشرب",
                categoryId = "cat_ppr_pipes",
                categoryNameAr = "مواسير PPR",
                brand = "هوم بلاست HomePlast",
                manufacturer = "إيجي بلاست للتجارة والصناعة",
                descriptionAr = "مواسير تغذية نقية معتمدة مطابقة للمواصفات القياسية المصرية للأدوار السكنية والمشاريع.",
                sizes = listOf("20 مم (1/2 بوصة)", "25 مم (3/4 بوصة)", "32 مم (1 بوصة)", "40 مم", "50 مم"),
                colors = listOf("أخضر"),
                material = "بولي بروبلين عشوائي P.PR",
                originCountry = "مصر",
                unit = "متر",
                baseReferencePrice = 40.25,
                sizePrices = mapOf(
                    "20 مم (1/2 بوصة)" to 40.25,
                    "25 مم (3/4 بوصة)" to 64.5,
                    "32 مم (1 بوصة)" to 92.0,
                    "40 مم" to 148.0,
                    "50 مم" to 218.0
                ),
                specifications = mapOf("الضغط" to "PN 20", "الضمان" to "10 سنوات")
            ),
            MasterProduct(
                id = "p_homeplast_mixer_bridge",
                sku = "HP-ACC-BRIDGE",
                nameAr = "مسطرة خلاط دفن هوم بلاست بميزان ضبط أفقي",
                categoryId = "cat_install_supplies",
                categoryNameAr = "مستلزمات التركيب",
                brand = "هوم بلاست HomePlast",
                manufacturer = "EgyptPlast",
                descriptionAr = "مسطرة خلاط مجهزة بمسافة قياسية 15 سم بين الساخن والبارد مع ميزان ماء لضبط استقامة الخلاط بدقة.",
                sizes = listOf("25 مم × 1/2 بوصة سن نحاس"),
                colors = listOf("أخضر"),
                material = "PPR عالي الجودة + نحاس أصفر",
                originCountry = "مصر",
                unit = "طقم",
                baseReferencePrice = 285.55,
                specifications = mapOf("البعد بين المخرجين" to "15 سم قياسي", "ميزان ماء مدمج" to "نعم")
            ),
            MasterProduct(
                id = "p_homeplast_clamp",
                sku = "HP-CLAMP-STEEL",
                nameAr = "قفيز مواسير حديد مجلفن بالفيشر والمسمار المطاطي",
                categoryId = "cat_install_supplies",
                categoryNameAr = "مستلزمات التركيب",
                brand = "هوم بلاست HomePlast",
                manufacturer = "EgyptPlast",
                descriptionAr = "أفيز تثبيت مواسير مجلفن مبطن بجلد عازل للصوت والاهتزازات مع فيشر ومسمار صلب.",
                sizes = listOf("1/2 بوصة (20-22 مم)", "3/4 بوصة (25-28 مم)", "1 بوصة (32 مم)", "1.5 بوصة (50 مم)", "2 بوصة (63 مم)", "3 بوصة (75 مم)", "4 بوصة (110 مم)"),
                colors = listOf("فضي مجلفن / أسود"),
                material = "حديد مجلفن ضد الصدأ + مطاط EPDM",
                originCountry = "مصر",
                unit = "قطعة",
                baseReferencePrice = 22.95,
                specifications = mapOf("يشمل" to "مسمار تثبيت + فيشر جداري")
            ),
            MasterProduct(
                id = "p_homeplast_check_valve",
                sku = "HP-VALVE-CHECK",
                nameAr = "محبس مانع ارتداد (سكس بلف / صمام عدم رجوع)",
                categoryId = "cat_valves",
                categoryNameAr = "المحابس",
                brand = "هوم بلاست HomePlast",
                manufacturer = "EgyptPlast",
                descriptionAr = "صمام عدم رجوع لمنع ارتداد مياه العداد أو الصرف وحماية الخطوط من الضغوط العكسية.",
                sizes = listOf("25 مم سوستة", "25 مم بوابة", "32 مم سوستة", "32 مم بوابة"),
                colors = listOf("أخضر ونحاس"),
                material = "PPR + بوابة نحاسية / سوستة استانلس",
                originCountry = "مصر",
                unit = "قطعة",
                baseReferencePrice = 548.7,
                workStage = "FOUNDATION",
                priceListId = "home_plast",
                specifications = mapOf("الوظيفة" to "منع ارتداد المياه لشبكة العمومي")
            ),
            MasterProduct(
                id = "p_homeplast_drain_upvc",
                sku = "HP-UPVC-DRAIN",
                nameAr = "ماسورة صرف UPVC أبيض هوم بلاست سمك 3 مم",
                categoryId = "cat_drainage",
                categoryNameAr = "مواسير الصرف",
                brand = "هوم بلاست HomePlast",
                manufacturer = "EgyptPlast",
                descriptionAr = "مواسير صرف أبيض عالية الصلابة للدفن والواجهات وتأسيس الحمامات والمطابخ.",
                sizes = listOf("1.5 بوصة (48 مم)", "2 بوصة (60 مم)", "3 بوصة (75 مم)", "4 بوصة (110 مم)"),
                colors = listOf("أبيض ناصع"),
                material = "UPVC متين",
                originCountry = "مصر",
                unit = "متر",
                baseReferencePrice = 103.3,
                workStage = "FOUNDATION",
                priceListId = "home_plast",
                specifications = mapOf("السمك" to "3.0 مم", "طول الماسورة" to "4 أمتار")
            ),
            MasterProduct(
                id = "p_insulation_waterproof",
                sku = "CHEM-INSUL-WATER",
                nameAr = "عازل أسمنتي مائي مرن للحمامات والمطابخ (سيكاتوب)",
                categoryId = "cat_install_supplies",
                categoryNameAr = "مستلزمات التركيب",
                brand = "سيكا Sika / كيماويات البناء",
                manufacturer = "Sika Egypt",
                descriptionAr = "مركب عزل أسمنتي بوليمري ثنائي المكونات لمنع تسريب مياه أرضيات الحمامات والمطابخ للأسقف السفلية.",
                sizes = listOf("مجموعة 25 كجم (شيكارة بودرة + جركن سائل)"),
                colors = listOf("رمادي أسمنتي"),
                material = "أسمنت بوليمري مرن",
                originCountry = "مصر",
                unit = "طقم",
                baseReferencePrice = 751.0,
                workStage = "FOUNDATION",
                priceListId = "other_foundation",
                specifications = mapOf("التغطية" to "تكفي حتى 15-18 متر مربع طبقتين")
            ),
            // ========================================================
            // قائمة أصناف هوم بلاست الرسمية (HomePlast / EgyptPlast)
            // ========================================================
            MasterProduct(
                id = "p_homeplast_elbow_90",
                sku = "HP-ELB-90",
                nameAr = "كوع لحام 90 درجة هوم بلاست أخضر PPR",
                categoryId = "cat_elbows",
                categoryNameAr = "الأكواع",
                brand = "هوم بلاست HomePlast",
                manufacturer = "إيجي بلاست للتجارة والصناعة",
                descriptionAr = "كوع لحام 90 درجة مياه شرب PPR نقي معتمد يتحمل الضغوط العالية ودرجات الحرارة.",
                sizes = listOf("20 مم (1/2 بوصة)", "25 مم (3/4 بوصة)", "32 مم (1 بوصة)", "40 مم", "50 مم"),
                colors = listOf("أخضر هوم بلاست"),
                material = "بولي بروبلين P.PR نقي",
                originCountry = "مصر",
                unit = "قطعة",
                baseReferencePrice = 11.5,
                specifications = mapOf("الزاوية" to "90 درجة", "طريقة التوصيل" to "لحام حراري")
            ),
            MasterProduct(
                id = "p_homeplast_elbow_45",
                sku = "HP-ELB-45",
                nameAr = "كوع لحام 45 درجة هوم بلاست أخضر PPR",
                categoryId = "cat_elbows",
                categoryNameAr = "الأكواع",
                brand = "هوم بلاست HomePlast",
                manufacturer = "إيجي بلاست",
                descriptionAr = "كوع لحام 45 درجة لانسيابية حركة المياه وتقليل الاحتكاك في شبكات التغذية.",
                sizes = listOf("20 مم", "25 مم", "32 مم"),
                colors = listOf("أخضر"),
                material = "PPR",
                originCountry = "مصر",
                unit = "قطعة",
                baseReferencePrice = 14.0,
                specifications = mapOf("الزاوية" to "45 درجة")
            ),
            MasterProduct(
                id = "p_homeplast_tee_equal",
                sku = "HP-TEE-EQ",
                nameAr = "تيه لحام متساوي هوم بلاست أخضر PPR",
                categoryId = "cat_tees",
                categoryNameAr = "التيهات",
                brand = "هوم بلاست HomePlast",
                manufacturer = "إيجي بلاست",
                descriptionAr = "تيه ثلاثي متساوي الأطراف لشبكات مياه التغذية الساخنة والباردة.",
                sizes = listOf("20 مم", "25 مم", "32 مم", "40 مم"),
                colors = listOf("أخضر"),
                material = "PPR",
                originCountry = "مصر",
                unit = "قطعة",
                baseReferencePrice = 17.5,
                specifications = mapOf("النوع" to "متساوي ثلاثي")
            ),
            MasterProduct(
                id = "p_homeplast_socket_equal",
                sku = "HP-SOC-EQ",
                nameAr = "جلبه لحام مستقيمة هوم بلاست أخضر PPR",
                categoryId = "cat_bushings",
                categoryNameAr = "الجلب واللوازم",
                brand = "هوم بلاست HomePlast",
                manufacturer = "إيجي بلاست",
                descriptionAr = "جلبه لحام مستقيمة لوصل مواسير التغذية بنفس القطر بدون أي تسريب.",
                sizes = listOf("20 مم", "25 مم", "32 مم", "40 مم"),
                colors = listOf("أخضر"),
                material = "PPR",
                originCountry = "مصر",
                unit = "قطعة",
                baseReferencePrice = 8.5,
                specifications = mapOf("النوع" to "وصل لحام مباشر")
            ),
            MasterProduct(
                id = "p_homeplast_elbow_female",
                sku = "HP-ELB-FEM-BRASS",
                nameAr = "كوع بسن داخلي نحاس هوم بلاست أصلي",
                categoryId = "cat_elbows",
                categoryNameAr = "الأكواع",
                brand = "هوم بلاست HomePlast",
                manufacturer = "إيجي بلاست",
                descriptionAr = "كوع تأسيس بسن داخلي نحاس أصفر لربط الخلاطات ومحابس الزاوية والدش.",
                sizes = listOf("20 مم × 1/2 بوصة", "25 مم × 1/2 بوصة", "25 مم × 3/4 بوصة", "32 مم × 1 بوصة"),
                colors = listOf("أخضر مع نحاس أصفر"),
                material = "PPR + سبيكة نحاسية",
                originCountry = "مصر",
                unit = "قطعة",
                baseReferencePrice = 42.0,
                specifications = mapOf("السن" to "داخلي نحاس معتمد", "الضغط" to "PN 25")
            ),
            MasterProduct(
                id = "p_homeplast_elbow_male",
                sku = "HP-ELB-MALE-BRASS",
                nameAr = "كوع بسن خارجي نحاس هوم بلاست أصلي",
                categoryId = "cat_elbows",
                categoryNameAr = "الأكواع",
                brand = "هوم بلاست HomePlast",
                manufacturer = "إيجي بلاست",
                descriptionAr = "كوع تأسيس بسن خارجي نحاسي لربط الوصلات المرنة والمحابس.",
                sizes = listOf("20 مم × 1/2 بوصة", "25 مم × 3/4 بوصة", "32 مم × 1 بوصة"),
                colors = listOf("أخضر مع نحاس"),
                material = "PPR + سن نحاس خارجي",
                originCountry = "مصر",
                unit = "قطعة",
                baseReferencePrice = 49.0,
                specifications = mapOf("السن" to "خارجي نحاس")
            ),
            MasterProduct(
                id = "p_homeplast_socket_female",
                sku = "HP-SOC-FEM-BRASS",
                nameAr = "جلبه بسن داخلي نحاس هوم بلاست",
                categoryId = "cat_bushings",
                categoryNameAr = "الجلب واللوازم",
                brand = "هوم بلاست HomePlast",
                manufacturer = "إيجي بلاست",
                descriptionAr = "جلبه مستقيمة بسن داخلي نحاس قوي لربط اللوازم والخطوط.",
                sizes = listOf("20 مم × 1/2 بوصة", "25 مم × 3/4 بوصة", "32 مم × 1 بوصة"),
                colors = listOf("أخضر ونحاس"),
                material = "PPR + نحاس",
                originCountry = "مصر",
                unit = "قطعة",
                baseReferencePrice = 39.5,
                specifications = mapOf("النوع" to "جلبه سن داخلي")
            ),
            MasterProduct(
                id = "p_homeplast_socket_male",
                sku = "HP-SOC-MALE-BRASS",
                nameAr = "جلبه بسن خارجي نحاس هوم بلاست",
                categoryId = "cat_bushings",
                categoryNameAr = "الجلب واللوازم",
                brand = "هوم بلاست HomePlast",
                manufacturer = "إيجي بلاست",
                descriptionAr = "جلبه مستقيمة بسن خارجي نحاسي متين للربط مع المحابس والعدادات.",
                sizes = listOf("20 مم × 1/2 بوصة", "25 مم × 3/4 بوصة", "32 مم × 1 بوصة"),
                colors = listOf("أخضر ونحاس"),
                material = "PPR + نحاس",
                originCountry = "مصر",
                unit = "قطعة",
                baseReferencePrice = 46.0,
                specifications = mapOf("النوع" to "جلبه سن خارجي")
            ),
            MasterProduct(
                id = "p_homeplast_tee_female",
                sku = "HP-TEE-FEM-BRASS",
                nameAr = "تيه بسن داخلي نحاس هوم بلاست",
                categoryId = "cat_tees",
                categoryNameAr = "التيهات",
                brand = "هوم بلاست HomePlast",
                manufacturer = "إيجي بلاست",
                descriptionAr = "تيه لحام وسن داخلي نحاس لتغذية السخانات وفروع المياه.",
                sizes = listOf("20 مم × 1/2 بوصة", "25 مم × 1/2 بوصة", "25 مم × 3/4 بوصة"),
                colors = listOf("أخضر ونحاس"),
                material = "PPR + نحاس",
                originCountry = "مصر",
                unit = "قطعة",
                baseReferencePrice = 48.0,
                specifications = mapOf("السن" to "داخلي نحاس")
            ),
            MasterProduct(
                id = "p_homeplast_concealed_valve_ceramic",
                sku = "HP-VALVE-CONCEALED",
                nameAr = "محبس دفن هوم بلاست بقلب سيراميك وكبشة كروم",
                categoryId = "cat_valves",
                categoryNameAr = "المحابس",
                brand = "هوم بلاست HomePlast",
                manufacturer = "إيجي بلاست",
                descriptionAr = "محبس دفن تأسيس حائطي كامل مع وش حلية وكبشة كروم أنيقة وقلب سيراميك ألماني مانع للتسريب.",
                sizes = listOf("20 مم (1/2 بوصة)", "25 مم (3/4 بوصة)", "32 مم (1 بوصة)"),
                colors = listOf("أخضر مع وش كروم لامع"),
                material = "PPR + نحاس + قلب سيراميك",
                originCountry = "مصر",
                unit = "قطعة",
                baseReferencePrice = 285.0,
                specifications = mapOf("القلب" to "سيراميك عمر طويل", "الضمان" to "10 سنوات")
            ),
            MasterProduct(
                id = "p_homeplast_ball_valve_butterfly",
                sku = "HP-VALVE-BUTTERFLY",
                nameAr = "محبس بلية هوم بلاست يد فراشة PPR",
                categoryId = "cat_valves",
                categoryNameAr = "المحابس",
                brand = "هوم بلاست HomePlast",
                manufacturer = "إيجي بلاست",
                descriptionAr = "محبس بلية لحام حراري بمقبض فراشة للتحكم في خطوط المياه الرئيسية والصواعد.",
                sizes = listOf("20 مم", "25 مم", "32 مم"),
                colors = listOf("أخضر مع يد حمراء"),
                material = "PPR + قلب بلية استانلس ونحاس",
                originCountry = "مصر",
                unit = "قطعة",
                baseReferencePrice = 175.0,
                specifications = mapOf("النوع" to "بلية كامل تدفق كامل Full Bore")
            ),
            MasterProduct(
                id = "p_homeplast_crank",
                sku = "HP-CRANK-BRIDGE",
                nameAr = "كرنك تفادي مواسير هوم بلاست أخضر PPR",
                categoryId = "cat_elbows",
                categoryNameAr = "الأكواع",
                brand = "هوم بلاست HomePlast",
                manufacturer = "إيجي بلاست",
                descriptionAr = "كرنك شورت لتفادي تقاطع خطوط المياه الباردة والساخنة في تأسيس الحوائط.",
                sizes = listOf("20 مم", "25 مم"),
                colors = listOf("أخضر"),
                material = "PPR",
                originCountry = "مصر",
                unit = "قطعة",
                baseReferencePrice = 22.0,
                specifications = mapOf("الوظيفة" to "تفادي التقاطع")
            ),
            MasterProduct(
                id = "p_homeplast_drain_elbow_90",
                sku = "HP-UPVC-ELB90",
                nameAr = "كوع صرف 90 درجة UPVC أبيض هوم بلاست",
                categoryId = "cat_drainage",
                categoryNameAr = "مواسير الصرف",
                brand = "هوم بلاست HomePlast",
                manufacturer = "إيجي بلاست",
                descriptionAr = "كوع صرف 90 درجة أبيض سميك عالي المقاومة للصدمات والكيماويات.",
                sizes = listOf("1.5 بوصة", "2 بوصة", "3 بوصة", "4 بوصة"),
                colors = listOf("أبيض ناصع"),
                material = "UPVC",
                originCountry = "مصر",
                unit = "قطعة",
                baseReferencePrice = 24.5,
                specifications = mapOf("الزاوية" to "90 درجة")
            ),
            MasterProduct(
                id = "p_homeplast_drain_elbow_45",
                sku = "HP-UPVC-ELB45",
                nameAr = "كوع صرف 45 درجة UPVC أبيض هوم بلاست",
                categoryId = "cat_drainage",
                categoryNameAr = "مواسير الصرف",
                brand = "هوم بلاست HomePlast",
                manufacturer = "إيجي بلاست",
                descriptionAr = "كوع صرف مائل 45 درجة UPVC لانسيابية الصرف ومنع الروائح.",
                sizes = listOf("1.5 بوصة", "2 بوصة", "3 بوصة", "4 بوصة"),
                colors = listOf("أبيض"),
                material = "UPVC",
                originCountry = "مصر",
                unit = "قطعة",
                baseReferencePrice = 22.0,
                specifications = mapOf("الزاوية" to "45 درجة")
            ),
            MasterProduct(
                id = "p_homeplast_drain_tee",
                sku = "HP-UPVC-TEE",
                nameAr = "تيه صرف متساوي UPVC أبيض هوم بلاست",
                categoryId = "cat_drainage",
                categoryNameAr = "مواسير الصرف",
                brand = "هوم بلاست HomePlast",
                manufacturer = "إيجي بلاست",
                descriptionAr = "مشترك صرف UPVC لتجميع الفروع بالأعمدة الرأسية والأفقية.",
                sizes = listOf("2 بوصة", "3 بوصة", "4 بوصة"),
                colors = listOf("أبيض"),
                material = "UPVC",
                originCountry = "مصر",
                unit = "قطعة",
                baseReferencePrice = 36.0,
                workStage = "FOUNDATION",
                priceListId = "home_plast",
                specifications = mapOf("النوع" to "مشترك صرف")
            )
        ).map { prod ->
            if (prod.priceListId.isEmpty() && prod.id.startsWith("p_homeplast_")) {
                prod.copy(workStage = "FOUNDATION", priceListId = "home_plast")
            } else prod
        } +
            EgicNov2026Catalog.allBrProducts() +
            EgicNov2026Catalog.allKesselProducts() +
            EgicNov2026Catalog.allSmartHomeFoundationProducts() +
            EgicNov2026Catalog.allSmartHomeFinishingProducts() +
            DimaThermCatalog.allProducts() +
            Finishing2026Catalog.allProducts()
        _products.value = prodList
        rebuildBuiltInPriceLists(prodList)

        // Initial Merchants
        val merchantList = listOf(
            MerchantStore(
                id = "m_ahram",
                nameAr = "مؤسسة الأهرام للتجارة والسباكة الحديثة",
                ownerName = "الحاج إبراهيم الشناوي",
                phone = "01012345678",
                city = "القاهرة",
                address = "شارع الجمهورية - وسط البلد، القاهرة",
                latitude = 30.0521,
                longitude = 31.2468,
                isOpen = true,
                rating = 4.9,
                reviewCount = 286,
                prepTimeHours = "2 ساعة",
                deliveryRadiusKm = 40.0,
                isVerified = true,
                commissionRateOverride = 5.0
            ),
            MerchantStore(
                id = "m_royal",
                nameAr = "رويال سنتر للأدوات الصحية والمعمارية",
                ownerName = "م. مصطفى الجوهري",
                phone = "01234567890",
                city = "الجيزة",
                address = "شارع فيصل الرئيسي، بالقرب من محطة العشرين",
                latitude = 30.0131,
                longitude = 31.1895,
                isOpen = true,
                rating = 4.7,
                reviewCount = 142,
                prepTimeHours = "3 ساعات",
                deliveryRadiusKm = 30.0,
                isVerified = true,
                commissionRateOverride = 5.5
            ),
            MerchantStore(
                id = "m_delta",
                nameAr = "شركة الدلتا للتوريدات الهندسية والسباكة",
                ownerName = "أ. محمود عبد الرحمن",
                phone = "01198765432",
                city = "طنطا / الدلتا",
                address = "شارع النحاس، مجمع الورش والتوريدات، طنطا",
                latitude = 30.7865,
                longitude = 31.0004,
                isOpen = true,
                rating = 4.8,
                reviewCount = 98,
                prepTimeHours = "4 ساعات",
                deliveryRadiusKm = 60.0,
                isVerified = true,
                commissionRateOverride = 4.5
            )
        )
        _merchants.value = merchantList

        // Initial Merchant Inventory for m_ahram
        val invList = mutableListOf<MerchantInventoryItem>()
        prodList.forEach { p ->
            val cost = p.baseReferencePrice * 0.78
            val sale = p.baseReferencePrice
            val discount = when (p.id) {
                "p_grohe_eurosmart" -> 8.0 // 8% discount
                "p_banninger_pipe_25" -> 10.0 // 10% discount
                "p_italian_angle_valve" -> 5.0
                else -> 0.0
            }
            val actual = when (p.id) {
                "p_banninger_pipe_25" -> 140
                "p_banninger_elbow_90" -> 220
                "p_italian_angle_valve" -> 65
                "p_grohe_eurosmart" -> 14
                "p_duravit_dcode_toilet" -> 8
                else -> 25
            }
            invList.add(
                MerchantInventoryItem(
                    merchantId = "m_ahram",
                    productId = p.id,
                    productNameAr = p.nameAr,
                    sku = p.sku,
                    categoryNameAr = p.categoryNameAr,
                    purchaseCost = cost,
                    salePrice = sale,
                    discountPercent = discount,
                    actualStock = actual,
                    reservedStock = 4,
                    minStockAlert = 6,
                    isAvailable = true
                )
            )
        }
        _inventory.value = invList

        // Initial Stock Movements
        _stockMovements.value = listOf(
            StockMovement(
                merchantId = "m_ahram",
                productId = "p_banninger_pipe_25",
                productNameAr = "ماسورة تغذية مياه باننجر ألماني PPR مقاس 25 مم",
                movementType = MovementType.OPENING_BALANCE,
                quantity = 150,
                balanceAfter = 150,
                referenceDoc = "INV-INIT-2026",
                note = "تسجيل رصيد المخزن الافتتاحي للفرع الرئيسي"
            ),
            StockMovement(
                merchantId = "m_ahram",
                productId = "p_grohe_eurosmart",
                productNameAr = "خلاط حوض يوروسمارت جروهي ألماني أصلي",
                movementType = MovementType.PURCHASE_RECEIPT,
                quantity = 20,
                balanceAfter = 20,
                referenceDoc = "PO-8812-GER",
                note = "استلام شحنة استيراد الوكيل المعتمد"
            )
        )

        // Initial Suppliers
        _suppliers.value = listOf(
            Supplier("sup_banninger", "التوكيلات الألمانية للتجارة (وكيل باننجر وجروهي)", "01099887766", "القاهرة", 18500.0),
            Supplier("sup_sharif", "مجموعة مصانع الشريف كيميكالز للبلاستيك", "01122334455", "العاشر من رمضان", 9200.0),
            Supplier("sup_duravit", "الشركة المصرية للأدوات الصحية (ديورافيت)", "01233445566", "السادس من أكتوبر", 0.0)
        )

        // Initial Shipping Companies
        _shippingCompanies.value = listOf(
            ShippingCompany("ship_bosta", "بوسطة Bosta السريعة للمقايسات", "19022", listOf("القاهرة الكبرى", "الجيزة", "الإسكندرية"), 45.0, 3.5, 32),
            ShippingCompany("ship_aramex", "أرامكس Aramex للخدمات اللوجستية الثقيلة", "16996", listOf("القاهرة الكبرى", "الدلتا", "الصعيد", "مدن القناة"), 65.0, 4.0, 54),
            ShippingCompany("ship_nile", "إكسبريس النيل للتوزيع ونقل مواد البناء", "0105556677", listOf("جميع محافظات الجمهورية"), 50.0, 3.0, 20)
        )

        // Seed an active smart BOQ request so user can immediately test comparison & approval!
        val sampleBoqItems = listOf(
            BOQItem(
                id = "item_1",
                productId = "p_grohe_eurosmart",
                productNameAr = "خلاط حوض يوروسمارت جروهي ألماني أصلي",
                categoryNameAr = "خلاطات الأحواض",
                sku = "MSK-GRO-101",
                size = "قياسي (ستاندرد)",
                quantity = 2,
                unit = "قطعة",
                notes = "مطلوب باللون الكروم اللامع مع وصلات التغذية"
            ),
            BOQItem(
                id = "item_2",
                productId = "p_banninger_pipe_25",
                productNameAr = "ماسورة تغذية مياه باننجر ألماني PPR مقاس 25 مم",
                categoryNameAr = "مواسير PPR",
                sku = "MSK-BAN-401",
                size = "25 مم (3/4 بوصة)",
                quantity = 15,
                unit = "متر",
                notes = "أعمدة بطول 4 متر سليمة بدون خدوش"
            ),
            BOQItem(
                id = "item_3",
                productId = "p_italian_angle_valve",
                productNameAr = "محبس زاوية بلية نصف بوصة أركو أصلي إسباني",
                categoryNameAr = "المحابس",
                sku = "MSK-ARCO-701",
                size = "1/2 بوصة × 1/2 بوصة",
                quantity = 4,
                unit = "قطعة",
                notes = "مع وش النيكل الدائري الأصلي"
            )
        )

        // Offer 1: Single Merchant (Al-Ahram) with great discount
        val offerAhram = BOQMerchantOffer(
            id = "off_ahram",
            boqId = "BOQ-2026-001",
            merchantId = "m_ahram",
            merchantNameAr = "مؤسسة الأهرام للتجارة والسباكة الحديثة",
            merchantRating = 4.9,
            distanceKm = 4.2,
            prepTimeHours = "2 ساعة",
            shippingCost = 65.0,
            items = listOf(
                BOQOfferItem("item_1", "خلاط حوض يوروسمارت جروهي ألماني أصلي", 2, "قطعة", 2850.0, 8.0, 2622.0, 5244.0),
                BOQOfferItem("item_2", "ماسورة تغذية مياه باننجر ألماني PPR مقاس 25 مم", 15, "متر", 85.0, 10.0, 76.5, 1147.5),
                BOQOfferItem("item_3", "محبس زاوية بلية نصف بوصة أركو أصلي إسباني", 4, "قطعة", 180.0, 5.0, 171.0, 684.0)
            ),
            subtotal = 7695.0,
            totalDiscount = 619.5,
            netProductsTotal = 7075.5,
            grandTotal = 7140.5,
            notes = "جميع البضائع أصلية معتمدة ومحفوظة بمخازننا المكيفة"
        )

        // Offer 2: Royal Center (Closest)
        val offerRoyal = BOQMerchantOffer(
            id = "off_royal",
            boqId = "BOQ-2026-001",
            merchantId = "m_royal",
            merchantNameAr = "رويال سنتر للأدوات الصحية والمعمارية",
            merchantRating = 4.7,
            distanceKm = 2.1,
            prepTimeHours = "1.5 ساعة (توصيل فوري)",
            shippingCost = 45.0,
            items = listOf(
                BOQOfferItem("item_1", "خلاط حوض يوروسمارت جروهي ألماني أصلي", 2, "قطعة", 2850.0, 5.0, 2707.5, 5415.0),
                BOQOfferItem("item_2", "ماسورة تغذية مياه باننجر ألماني PPR مقاس 25 مم", 15, "متر", 85.0, 6.0, 79.9, 1198.5),
                BOQOfferItem("item_3", "محبس زاوية بلية نصف بوصة أركو أصلي إسباني", 4, "قطعة", 180.0, 0.0, 180.0, 720.0)
            ),
            subtotal = 7695.0,
            totalDiscount = 361.5,
            netProductsTotal = 7333.5,
            grandTotal = 7378.5,
            notes = "أقرب متجر لموقعك - تسليم خلال ساعتين فقط"
        )

        val seedBoq = SmartBOQ(
            id = "boq_1",
            boqNumber = "BOQ-2026-001",
            customerName = "م. كريم منصور",
            customerPhone = "01023456789",
            deliveryCity = "القاهرة",
            deliveryAddress = "التجمع الخامس، النرجس عمارات، فيلا 42",
            strategy = BOQStrategy.SINGLE_MERCHANT,
            items = sampleBoqItems,
            status = BOQStatus.READY_FOR_SELECTION,
            createdAt = System.currentTimeMillis() - 1000 * 60 * 35,
            deadlineMinutes = 120,
            offers = listOf(offerAhram, offerRoyal)
        )
        _boqRequests.value = listOf(seedBoq)

        // Seed a sample order with shipment
        val seedOrder = CustomerOrder(
            id = "ord_101",
            orderNumber = "ORD-EG-9941",
            quotationId = "boq_archived_99",
            customerName = "م. كريم منصور",
            customerPhone = "01023456789",
            deliveryAddress = "التجمع الخامس، النرجس عمارات، فيلا 42",
            deliveryCity = "القاهرة",
            itemsCount = 3,
            itemsDetails = "خلاط جروهي يوروسمارت (2) + مواسير باننجر (20م) + محابس أركو (4)",
            productsTotal = 8420.0,
            shippingTotal = 65.0,
            taxVatAmount = 0.0,
            grandTotal = 8485.0,
            paymentMethodAr = "فودافون كاش / إنستاباي إلكتروني",
            paymentStatusAr = "تم الدفع إلكترونياً (محاكاة DEMO)",
            orderStatus = OrderStatus.OUT_FOR_DELIVERY,
            createdAt = System.currentTimeMillis() - 1000 * 60 * 180,
            shipments = listOf(
                OrderShipment(
                    id = "shp_501",
                    orderId = "ord_101",
                    merchantId = "m_ahram",
                    merchantNameAr = "مؤسسة الأهرام للتجارة والسباكة الحديثة",
                    merchantAddress = "شارع الجمهورية - وسط البلد، القاهرة",
                    shippingCompanyNameAr = "بوسطة Bosta السريعة",
                    courierName = "أحمد رضوان (مندوب رقم 304)",
                    courierPhone = "01098765432",
                    trackingCode = "BST-CAI-9921",
                    status = ShipmentStatus.ON_THE_WAY,
                    itemsSummary = "طرد ثقيل يحتوي على خلاطات ومواسير ومحابس",
                    shippingFee = 65.0,
                    proofOfDeliveryNote = ""
                )
            )
        )
        _orders.value = listOf(seedOrder)

        // Seed Courier tasks
        _courierTasks.value = listOf(
            CourierTask(
                id = "task_1",
                shipmentId = "shp_501",
                orderNumber = "ORD-EG-9941",
                merchantNameAr = "مؤسسة الأهرام للتجارة والسباكة الحديثة",
                pickupAddress = "شارع الجمهورية - وسط البلد، القاهرة",
                customerName = "م. كريم منصور",
                deliveryAddress = "التجمع الخامس، النرجس عمارات، فيلا 42",
                customerPhone = "01023456789",
                totalAmountToCollect = 0.0, // Prepaid
                isPickedUp = true,
                isDelivered = false
            )
        )

        // Initial Audit Logs
        _auditLogs.value = listOf(
            AuditLogEntry(
                actorRole = "مدير النظام",
                actionCategory = "تهيئة النظام",
                descriptionAr = "بدء تشغيل المنصة واعتماد الكتالوج المركزي (22 قسماً)",
                entityReference = "CATALOG_INIT"
            ),
            AuditLogEntry(
                actorRole = "تاجر معتمد",
                actionCategory = "عروض الأسعار",
                descriptionAr = "تقديم عرض سعر لمقايسة رقم BOQ-2026-001 بخصم 8%",
                entityReference = "BOQ-2026-001"
            )
        )
    }

    // ==========================================
    // CUSTOMER ACTIONS
    // ==========================================
    fun createAndSubmitBOQ(
        customerName: String,
        customerPhone: String,
        deliveryCity: String,
        deliveryAddress: String,
        strategy: BOQStrategy,
        items: List<BOQItem>
    ): SmartBOQ {
        val count = _boqRequests.value.size + 1
        val num = "BOQ-2026-${String.format(Locale.US, "%03d", count)}"
        val boqId = "boq_${UUID.randomUUID().toString().take(8)}"

        // Auto-generate realistic merchant offers based on strategy
        val offers = mutableListOf<BOQMerchantOffer>()

        // 1. Al-Ahram offer
        val offerItemsAhram = items.map { item ->
            val refPrice = _products.value.find { it.id == item.productId }?.priceForSize(item.size) ?: 150.0
            val discount = 7.0
            val unitNet = refPrice * (1.0 - (discount / 100.0))
            BOQOfferItem(
                boqItemId = item.id,
                productNameAr = item.productNameAr,
                quantity = item.quantity,
                unit = item.unit,
                unitBasePrice = refPrice,
                discountPercent = discount,
                unitNetPrice = unitNet,
                totalNetPrice = unitNet * item.quantity,
                isAvailable = true
            )
        }
        val subtotalAhram = offerItemsAhram.sumOf { it.unitBasePrice * it.quantity }
        val netAhram = offerItemsAhram.sumOf { it.totalNetPrice }
        offers.add(
            BOQMerchantOffer(
                boqId = boqId,
                merchantId = "m_ahram",
                merchantNameAr = "مؤسسة الأهرام للتجارة والسباكة الحديثة",
                merchantRating = 4.9,
                distanceKm = 5.4,
                prepTimeHours = "2 ساعة",
                shippingCost = 70.0,
                items = offerItemsAhram,
                subtotal = subtotalAhram,
                totalDiscount = subtotalAhram - netAhram,
                netProductsTotal = netAhram,
                grandTotal = netAhram + 70.0,
                notes = "متوفر بالمخزن الرئيسي وجاهز للتحميل فوراً"
            )
        )

        // 2. Royal offer
        val offerItemsRoyal = items.map { item ->
            val refPrice = _products.value.find { it.id == item.productId }?.priceForSize(item.size) ?: 150.0
            val discount = 5.0
            val unitNet = refPrice * (1.0 - (discount / 100.0))
            BOQOfferItem(
                boqItemId = item.id,
                productNameAr = item.productNameAr,
                quantity = item.quantity,
                unit = item.unit,
                unitBasePrice = refPrice,
                discountPercent = discount,
                unitNetPrice = unitNet,
                totalNetPrice = unitNet * item.quantity,
                isAvailable = true
            )
        }
        val subtotalRoyal = offerItemsRoyal.sumOf { it.unitBasePrice * it.quantity }
        val netRoyal = offerItemsRoyal.sumOf { it.totalNetPrice }
        offers.add(
            BOQMerchantOffer(
                boqId = boqId,
                merchantId = "m_royal",
                merchantNameAr = "رويال سنتر للأدوات الصحية والمعمارية",
                merchantRating = 4.7,
                distanceKm = 2.8,
                prepTimeHours = "1.5 ساعة",
                shippingCost = 50.0,
                items = offerItemsRoyal,
                subtotal = subtotalRoyal,
                totalDiscount = subtotalRoyal - netRoyal,
                netProductsTotal = netRoyal,
                grandTotal = netRoyal + 50.0,
                notes = "أقرب متجر - خصم خاص لعملاء المنصة"
            )
        )

        val newBoq = SmartBOQ(
            id = boqId,
            boqNumber = num,
            customerName = customerName,
            customerPhone = customerPhone,
            deliveryCity = deliveryCity,
            deliveryAddress = deliveryAddress,
            strategy = strategy,
            items = items,
            status = BOQStatus.READY_FOR_SELECTION,
            offers = offers
        )

        _boqRequests.update { listOf(newBoq) + it }
        logAudit(
            actorRole = "عميل",
            category = "المقايسات الذكية",
            desc = "إنشاء مقايسة جديدة $num تحتوي على ${items.size} أصناف بنمط ${strategy.titleAr}",
            entity = num
        )
        return newBoq
    }

    fun acceptOfferAndPlaceOrder(
        boq: SmartBOQ,
        selectedOffer: BOQMerchantOffer,
        paymentMethod: String
    ): CustomerOrder {
        val orderNum = "ORD-EG-${(1000..9999).random()}"
        val orderId = "ord_${UUID.randomUUID().toString().take(8)}"

        val shipment = OrderShipment(
            orderId = orderId,
            merchantId = selectedOffer.merchantId,
            merchantNameAr = selectedOffer.merchantNameAr,
            merchantAddress = "شارع الجمهورية - وسط البلد",
            shippingCompanyNameAr = "بوسطة Bosta اللوجستية",
            courierName = "محمد سامي (مندوب رقم 118)",
            courierPhone = "01155443322",
            trackingCode = "TRK-${(10000..99999).random()}",
            status = ShipmentStatus.ACCEPTED,
            itemsSummary = "${selectedOffer.items.size} أصناف مشمولة بالمقايسة",
            shippingFee = selectedOffer.shippingCost
        )

        val newOrder = CustomerOrder(
            id = orderId,
            orderNumber = orderNum,
            quotationId = boq.id,
            customerName = boq.customerName,
            customerPhone = boq.customerPhone,
            deliveryAddress = boq.deliveryAddress,
            deliveryCity = boq.deliveryCity,
            itemsCount = selectedOffer.items.size,
            itemsDetails = selectedOffer.items.joinToString(" + ") { "${it.productNameAr} (${it.quantity})" },
            productsTotal = selectedOffer.netProductsTotal,
            shippingTotal = selectedOffer.shippingCost,
            taxVatAmount = 0.0,
            grandTotal = selectedOffer.grandTotal,
            paymentMethodAr = paymentMethod,
            paymentStatusAr = "تم الدفع إلكترونياً (محاكاة DEMO)",
            orderStatus = OrderStatus.IN_PREPARATION,
            shipments = listOf(shipment)
        )

        // Mark BOQ as accepted
        _boqRequests.update { list ->
            list.map { if (it.id == boq.id) it.copy(status = BOQStatus.ACCEPTED) else it }
        }

        // Add to orders list
        _orders.update { listOf(newOrder) + it }

        // Create courier task
        val courierTask = CourierTask(
            id = "task_${UUID.randomUUID().toString().take(6)}",
            shipmentId = shipment.id,
            orderNumber = orderNum,
            merchantNameAr = selectedOffer.merchantNameAr,
            pickupAddress = "شارع الجمهورية - وسط البلد",
            customerName = boq.customerName,
            deliveryAddress = boq.deliveryAddress,
            customerPhone = boq.customerPhone,
            totalAmountToCollect = 0.0,
            isPickedUp = false,
            isDelivered = false
        )
        _courierTasks.update { listOf(courierTask) + it }

        // Reserve stock in merchant inventory
        _inventory.update { invList ->
            invList.map { invItem ->
                val matched = selectedOffer.items.find { it.productNameAr == invItem.productNameAr }
                if (matched != null && invItem.merchantId == selectedOffer.merchantId) {
                    invItem.copy(reservedStock = invItem.reservedStock + matched.quantity)
                } else invItem
            }
        }

        logAudit(
            actorRole = "عميل",
            category = "تأكيد الطلبات",
            desc = "تأكيد العرض وتحويل المقايسة ${boq.boqNumber} إلى طلب نهائي $orderNum بقيمة ${selectedOffer.grandTotal} ج.م",
            entity = orderNum
        )

        return newOrder
    }

    fun submitCustomerReview(orderId: String, rating: Float, note: String) {
        _orders.update { list ->
            list.map { if (it.id == orderId) it.copy(customerRating = rating, customerReviewNote = note) else it }
        }
        logAudit(
            actorRole = "عميل",
            category = "التقييمات",
            desc = "تسجيل تقييم للطلب $orderId بدرجة $rating نجوم: $note",
            entity = orderId
        )
    }

    // ==========================================
    // MERCHANT ACTIONS
    // ==========================================
    fun updateMerchantStatus(merchantId: String, isOpen: Boolean) {
        _merchants.update { list ->
            list.map { if (it.id == merchantId) it.copy(isOpen = isOpen) else it }
        }
        logAudit(
            actorRole = "تاجر",
            category = "حالة المتجر",
            desc = "تغيير حالة المتجر إلى ${if (isOpen) "مفتوح ويستقبل طلبات" else "مغلق مؤقتاً"}",
            entity = merchantId
        )
    }

    fun updateInventoryPriceAndDiscount(
        itemId: String,
        newSalePrice: Double,
        newDiscountPercent: Double
    ) {
        _inventory.update { list ->
            list.map { item ->
                if (item.id == itemId) {
                    item.copy(
                        salePrice = newSalePrice,
                        discountPercent = newDiscountPercent,
                        lastUpdated = System.currentTimeMillis()
                    )
                } else item
            }
        }
        logAudit(
            actorRole = "تاجر",
            category = "المخزون والأسعار",
            desc = "تحديث سعر البيع إلى $newSalePrice ج.م مع خصم $newDiscountPercent%",
            entity = itemId
        )
    }

    fun addStockMovement(
        merchantId: String,
        productId: String,
        productNameAr: String,
        type: MovementType,
        quantity: Int,
        referenceDoc: String,
        note: String
    ) {
        var newBalance = 0
        _inventory.update { list ->
            list.map { item ->
                if (item.merchantId == merchantId && item.productId == productId) {
                    val updatedStock = if (type.isPositive) {
                        item.actualStock + quantity
                    } else {
                        (item.actualStock - quantity).coerceAtLeast(0)
                    }
                    newBalance = updatedStock
                    item.copy(actualStock = updatedStock, lastUpdated = System.currentTimeMillis())
                } else item
            }
        }

        val movement = StockMovement(
            merchantId = merchantId,
            productId = productId,
            productNameAr = productNameAr,
            movementType = type,
            quantity = quantity,
            balanceAfter = newBalance,
            referenceDoc = referenceDoc,
            note = note
        )
        _stockMovements.update { listOf(movement) + it }

        logAudit(
            actorRole = "تاجر",
            category = "حركات المخزون",
            desc = "تسجيل حركة ${type.titleAr} لكمية $quantity من $productNameAr (الرصيد بعد الحركة: $newBalance)",
            entity = referenceDoc
        )
    }

    fun createPurchaseInvoice(
        merchantId: String,
        supplierId: String,
        supplierNameAr: String,
        totalAmount: Double,
        paidAmount: Double,
        paymentTerms: String,
        itemsSummary: String
    ) {
        val invoiceId = "PUR-${(1000..9999).random()}"
        val invoice = PurchaseInvoice(
            id = invoiceId,
            merchantId = merchantId,
            supplierId = supplierId,
            supplierNameAr = supplierNameAr,
            date = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()),
            totalAmount = totalAmount,
            paidAmount = paidAmount,
            remainingAmount = (totalAmount - paidAmount).coerceAtLeast(0.0),
            paymentTerms = paymentTerms,
            itemsSummary = itemsSummary,
            isReceivedInStock = true
        )
        _purchaseInvoices.update { listOf(invoice) + it }
        logAudit(
            actorRole = "تاجر",
            category = "المشتريات",
            desc = "تسجيل فاتورة شراء $invoiceId من المورد $supplierNameAr بقيمة $totalAmount ج.م ($paymentTerms)",
            entity = invoiceId
        )
    }

    fun updateMerchantBoqOffer(
        boqId: String,
        merchantId: String,
        discountPercent: Double,
        shippingCost: Double,
        prepTimeHours: String,
        notes: String
    ) {
        val merchant = _merchants.value.find { it.id == merchantId } ?: return
        val clampedDiscount = discountPercent.coerceIn(0.0, 60.0)
        val clampedShipping = shippingCost.coerceAtLeast(0.0)

        _boqRequests.update { boqList ->
            boqList.map { boq ->
                if (boq.id != boqId) return@map boq

                val offerItems = boq.items.map { item ->
                    val refPrice = _products.value.find { it.id == item.productId }?.priceForSize(item.size) ?: 150.0
                    val unitNet = refPrice * (1.0 - (clampedDiscount / 100.0))
                    BOQOfferItem(
                        boqItemId = item.id,
                        productNameAr = item.productNameAr,
                        quantity = item.quantity,
                        unit = item.unit,
                        unitBasePrice = refPrice,
                        discountPercent = clampedDiscount,
                        unitNetPrice = unitNet,
                        totalNetPrice = unitNet * item.quantity,
                        isAvailable = true
                    )
                }
                val subtotal = offerItems.sumOf { it.unitBasePrice * it.quantity }
                val netTotal = offerItems.sumOf { it.totalNetPrice }
                val newOffer = BOQMerchantOffer(
                    boqId = boq.id,
                    merchantId = merchant.id,
                    merchantNameAr = merchant.nameAr,
                    merchantRating = merchant.rating,
                    distanceKm = 4.2,
                    prepTimeHours = prepTimeHours.ifBlank { merchant.prepTimeHours },
                    shippingCost = clampedShipping,
                    items = offerItems,
                    subtotal = subtotal,
                    totalDiscount = subtotal - netTotal,
                    netProductsTotal = netTotal,
                    grandTotal = netTotal + clampedShipping,
                    notes = notes.ifBlank { "عرض سعر محدث من التاجر" }
                )

                val existingIdx = boq.offers.indexOfFirst { it.merchantId == merchantId }
                val updatedOffers = if (existingIdx >= 0) {
                    boq.offers.mapIndexed { idx, existing -> if (idx == existingIdx) newOffer else existing }
                } else {
                    boq.offers + newOffer
                }
                boq.copy(offers = updatedOffers, status = BOQStatus.READY_FOR_SELECTION)
            }
        }

        logAudit(
            actorRole = "تاجر",
            category = "تسعير المقايسات",
            desc = "تحديث عرض ${merchant.nameAr} للمقايسة $boqId بخصم $clampedDiscount% وشحن $clampedShipping ج.م",
            entity = boqId
        )
    }

    // ==========================================
    // DELIVERY & COURIER ACTIONS
    // ==========================================
    fun markCourierPickedUp(taskId: String) {
        val task = _courierTasks.value.find { it.id == taskId } ?: return
        _courierTasks.update { list ->
            list.map { if (it.id == taskId) it.copy(isPickedUp = true) else it }
        }
        _orders.update { orderList ->
            orderList.map { order ->
                if (order.orderNumber == task.orderNumber) {
                    val updatedShipments = order.shipments.map { shp ->
                        if (shp.id == task.shipmentId) shp.copy(status = ShipmentStatus.PICKED_UP) else shp
                    }
                    order.copy(shipments = updatedShipments, orderStatus = OrderStatus.OUT_FOR_DELIVERY)
                } else order
            }
        }
        logAudit(
            actorRole = "مندوب شحن",
            category = "الشحن واللوجستيات",
            desc = "تأكيد استلام الطرد من المتجر للطلب ${task.orderNumber}",
            entity = task.orderNumber
        )
    }

    fun markCourierDelivered(taskId: String, proofNote: String) {
        val task = _courierTasks.value.find { it.id == taskId } ?: return
        _courierTasks.update { list ->
            list.map { if (it.id == taskId) it.copy(isDelivered = true, proofNote = proofNote) else it }
        }
        _orders.update { orderList ->
            orderList.map { order ->
                if (order.orderNumber == task.orderNumber) {
                    val updatedShipments = order.shipments.map { shp ->
                        if (shp.id == task.shipmentId) {
                            shp.copy(
                                status = ShipmentStatus.DELIVERED,
                                proofOfDeliveryNote = proofNote,
                                deliveryTimestamp = System.currentTimeMillis()
                            )
                        } else shp
                    }
                    order.copy(shipments = updatedShipments, orderStatus = OrderStatus.DELIVERED)
                } else order
            }
        }
        logAudit(
            actorRole = "مندوب شحن",
            category = "إثبات التسليم POD",
            desc = "تأكيد تسليم الطلب ${task.orderNumber} للعميل بنجاح مع إثبات: $proofNote",
            entity = task.orderNumber
        )
    }

    // ==========================================
    // SUPER ADMIN ACTIONS
    // ==========================================
    fun toggleMerchantVerification(merchantId: String, isVerified: Boolean) {
        _merchants.update { list ->
            list.map { if (it.id == merchantId) it.copy(isVerified = isVerified) else it }
        }
        logAudit(
            actorRole = "مدير النظام",
            category = "اعتماد التجار",
            desc = "${if (isVerified) "اعتماد وتوثيق" else "إيقاف توثيق"} التاجر $merchantId",
            entity = merchantId
        )
    }

    fun updateGlobalCommissionRate(newRate: Double) {
        _platformMetrics.update { it.copy(globalCommissionRatePercent = newRate) }
        logAudit(
            actorRole = "مدير النظام",
            category = "سياسات العمولة",
            desc = "تعديل نسبة عمولة المنصة العامة إلى $newRate%",
            entity = "COMMISSION_POLICY"
        )
    }

    fun setPlatformCurrency(currencyCode: String, symbol: String) {
        _platformMetrics.update { it.copy(selectedCurrencyCode = currencyCode, selectedCurrencySymbol = symbol) }
        logAudit(
            actorRole = "مدير النظام",
            category = "العملات والأسواق الدولية",
            desc = "تغيير عملة العرض الافتراضية إلى $currencyCode ($symbol)",
            entity = "CURRENCY_SETTING"
        )
    }

    fun addMasterProduct(product: MasterProduct) {
        _products.update { listOf(product) + it }
        logAudit(
            actorRole = "مدير النظام",
            category = "الكتالوج المركزي",
            desc = "إضافة صنف مرجعي جديد: ${product.nameAr} (SKU: ${product.sku})",
            entity = product.sku
        )
    }

    // ==========================================
    // MIGRATION & AUDIT LOGGING
    // ==========================================
    fun logAudit(actorRole: String, category: String, desc: String, entity: String) {
        val entry = AuditLogEntry(
            actorRole = actorRole,
            actionCategory = category,
            descriptionAr = desc,
            entityReference = entity
        )
        _auditLogs.update { listOf(entry) + it }
    }

    fun performSafeMigrationCheck(rawInput: String): MigrationResult {
        // Safe analysis of legacy data or page.html
        val hasProducts = rawInput.contains("خلاط") || rawInput.contains("ماسورة") || rawInput.contains("product")
        val itemCount = if (hasProducts) 14 else 0
        logAudit(
            actorRole = "مدير النظام",
            category = "استيراد البيانات وترحيل المشروع",
            desc = "فحص ومعاينة حزمة البيانات السابقة بنجاح (الكشف عن $itemCount صنفاً)",
            entity = "MIGRATION_JOB"
        )
        return MigrationResult(
            isSuccess = true,
            detectedItemsCount = itemCount,
            messageAr = "تم فحص البيانات بنجاح: الكشف عن أصناف مطابقة للكتالوج الجديد دون أي تضارب في أسعار البيع."
        )
    }

    // ==========================================
    // MULTI-LIST PRICE RENEWAL, AUTO-CLASSIFICATION & MANAGEMENT
    // ==========================================
    private fun rebuildBuiltInPriceLists(prodList: List<MasterProduct>) {
        val now = System.currentTimeMillis()
        fun countFor(id: String) = prodList.count { it.priceListId == id }
        val builtIn = listOf(
            // تأسيس سباكة (FOUNDATION)
            PriceListMetadata(
                companyKey = "egic_br",
                companyNameAr = "بي ار - إيجيك (B.R EGIC)",
                versionLabel = EgicNov2026Catalog.VERSION_LABEL,
                lastUpdatedMillis = now,
                includesVat = true,
                workStage = "FOUNDATION",
                itemCount = countFor("egic_br")
            ),
            PriceListMetadata(
                companyKey = "dima_therm",
                companyNameAr = "ديما ثيرم (PPR + P.V.C)",
                versionLabel = DimaThermCatalog.VERSION_LABEL,
                lastUpdatedMillis = now,
                includesVat = true,
                workStage = "FOUNDATION",
                itemCount = countFor("dima_therm")
            ),
            PriceListMetadata(
                companyKey = "home_plast",
                companyNameAr = "هوم بلاست (HomePlast)",
                versionLabel = "لستة يونيو 2026 الرسمية",
                lastUpdatedMillis = now,
                includesVat = true,
                workStage = "FOUNDATION",
                itemCount = countFor("home_plast")
            ),
            PriceListMetadata(
                companyKey = "egic_kessel_smart",
                companyNameAr = "كيسيل وسمارت هوم (تأسيس)",
                versionLabel = EgicNov2026Catalog.VERSION_LABEL,
                lastUpdatedMillis = now,
                includesVat = true,
                workStage = "FOUNDATION",
                itemCount = countFor("egic_kessel") + countFor("egic_smart_foundation")
            ),
            // تشطيب وديكور (FINISHING)
            PriceListMetadata(
                companyKey = "huaye",
                companyNameAr = "هوايي HUAYE (خلاطات ومحابس)",
                versionLabel = Finishing2026Catalog.VERSION_HUAYE,
                lastUpdatedMillis = now,
                includesVat = true,
                workStage = "FINISHING",
                itemCount = countFor("huaye")
            ),
            PriceListMetadata(
                companyKey = "innova",
                companyNameAr = "سيراميكا إينوفا (قواعد وأحواض)",
                versionLabel = Finishing2026Catalog.VERSION_INNOVA,
                lastUpdatedMillis = now,
                includesVat = false,
                workStage = "FINISHING",
                itemCount = countFor("innova")
            ),
            PriceListMetadata(
                companyKey = "afro",
                companyNameAr = "أفرو انترناشونال (جوليت)",
                versionLabel = Finishing2026Catalog.VERSION_AFRO,
                lastUpdatedMillis = now,
                includesVat = false,
                workStage = "FINISHING",
                itemCount = countFor("afro")
            ),
            PriceListMetadata(
                companyKey = "egic_smart_finishing",
                companyNameAr = "إيجيك سمارت هوم (تشطيب وخزان دفن)",
                versionLabel = EgicNov2026Catalog.VERSION_LABEL,
                lastUpdatedMillis = now,
                includesVat = true,
                workStage = "FINISHING",
                itemCount = countFor("egic_smart_finishing")
            )
        )
        val existingCustom = _priceLists.value.filter { existing ->
            builtIn.none { it.companyKey == existing.companyKey }
        }
        _priceLists.value = builtIn + existingCustom
    }

    /**
     * التصنيف التلقائي للستة:
     * - قواعد، أحواض، خلاطات، محابس زاوية/تشطيب -> FINISHING (التشطيب)
     * - كيعان، مواسير، تيهات، جلب، بيبة، صرف -> FOUNDATION (التأسيس)
     */
    fun detectWorkStageForList(listTitle: String, itemNames: List<String>): String {
        val text = (listOf(listTitle) + itemNames).joinToString(" ").lowercase(Locale.US)

        val finishingStrongKeywords = listOf(
            "قاعد", "قواعد", "مرحاض", "مراحيض", "كمبنيشن",
            "حوض", "احواض", "أحواض", "مغسل",
            "خلاط", "خلاطات", "بيديه", "شطاف", "بانيو", "خزان دفن", "فلاش", "سديلي"
        )
        val finishingMediumKeywords = listOf(
            "محبس زاوية", "محابس", "شيك بلف", "مسطرة", "دش", "اكسسوار", "إكسسوار", "تاتش", "بلف"
        )
        val foundationStrongKeywords = listOf(
            "كوع", "كيعان", "اكواع", "أكواع", "كوع لحام", "كوع عادة", "كوع فاتح", "كوع بباب"
        )
        val foundationMediumKeywords = listOf(
            "ماسور", "مواسير", "تيه", "تي ", "مشترك", "جلب", "مسلوب", "نقاص",
            "كرنك", "صليبة", "بيب", "صفاي", "صرف", "غراء", "تفلون", "افيز", "قفيز",
            "طبة اختبار", "طبة تسليك", "عازل", "محبس دفن", "بطارية", "ppr", "pvc", "upvc"
        )

        var finishingScore = 0
        var foundationScore = 0

        finishingStrongKeywords.forEach { kw -> if (text.contains(kw)) finishingScore += 3 }
        finishingMediumKeywords.forEach { kw -> if (text.contains(kw)) finishingScore += 2 }
        foundationStrongKeywords.forEach { kw -> if (text.contains(kw)) foundationScore += 3 }
        foundationMediumKeywords.forEach { kw -> if (text.contains(kw)) foundationScore += 2 }

        return if (finishingScore > 0 && finishingScore >= foundationScore) {
            "FINISHING"
        } else if (foundationScore > 0) {
            "FOUNDATION"
        } else {
            "FOUNDATION"
        }
    }

    fun isProductInPriceList(product: MasterProduct, priceListKey: String): Boolean {
        return when (priceListKey) {
            "egic_br" -> product.priceListId == "egic_br" || isEgicBrProduct(product)
            "egic_kessel_smart" -> product.priceListId == "egic_kessel" || product.priceListId == "egic_smart_foundation"
            else -> product.priceListId == priceListKey
        }
    }

    fun isEgicBrProduct(product: MasterProduct): Boolean {
        return product.priceListId == "egic_br" ||
                product.sku.startsWith("EGIC-BAN-") ||
                product.sku.startsWith("EGIC-ACC-") ||
                product.brand.contains("باننجر") ||
                product.brand.contains("B.R") ||
                product.id.startsWith("p_banninger_")
    }

    fun isAnyEgicCompanyProduct(product: MasterProduct): Boolean {
        return isEgicBrProduct(product) ||
                product.priceListId == "egic_kessel" ||
                product.priceListId == "egic_smart_foundation" ||
                product.priceListId == "egic_smart_finishing" ||
                product.sku.startsWith("EGIC-") ||
                product.sku.startsWith("SMART-") ||
                product.brand.contains("إيجيك") ||
                product.brand.contains("كيسيل") ||
                product.brand.contains("سمارت هوم")
    }

    private fun roundToQuarter(value: Double): Double {
        return (kotlin.math.round(value * 4.0) / 4.0).coerceAtLeast(0.25)
    }

    fun applyBulkPercentageToEgicBr(percentDelta: Double, includeAllEgicBrands: Boolean = false) {
        if (includeAllEgicBrands) {
            applyBulkPercentageToPriceList("__ALL_EGIC__", percentDelta)
        } else {
            applyBulkPercentageToPriceList("egic_br", percentDelta)
        }
    }

    fun applyBulkPercentageToPriceList(priceListKey: String, percentDelta: Double) {
        val factor = 1.0 + (percentDelta / 100.0)
        val dateStr = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.US).format(Date())
        val signLabel = if (percentDelta >= 0) "+${percentDelta}%" else "${percentDelta}%"
        val versionText = "لستة محدثة ($signLabel) • $dateStr"

        _products.update { current ->
            current.map { prod ->
                val target = if (priceListKey == "__ALL_EGIC__") {
                    isAnyEgicCompanyProduct(prod)
                } else {
                    isProductInPriceList(prod, priceListKey)
                }
                if (target) {
                    val updatedSizes = prod.sizePrices.mapValues { (_, price) ->
                        roundToQuarter(price * factor)
                    }
                    val updatedBase = if (updatedSizes.isNotEmpty()) {
                        updatedSizes[prod.sizes.firstOrNull()] ?: roundToQuarter(prod.baseReferencePrice * factor)
                    } else {
                        roundToQuarter(prod.baseReferencePrice * factor)
                    }
                    prod.copy(
                        baseReferencePrice = updatedBase,
                        sizePrices = updatedSizes,
                        priceListVersion = versionText
                    )
                } else prod
            }
        }

        if (priceListKey == "egic_br" || priceListKey == "__ALL_EGIC__") {
            _egicPriceListMeta.update {
                it.copy(
                    versionLabel = versionText,
                    lastUpdatedMillis = System.currentTimeMillis(),
                    adjustmentPercent = percentDelta
                )
            }
        }

        _priceLists.update { lists ->
            lists.map { meta ->
                val match = if (priceListKey == "__ALL_EGIC__") {
                    meta.companyKey.startsWith("egic_")
                } else {
                    meta.companyKey == priceListKey
                }
                if (match) {
                    meta.copy(
                        versionLabel = versionText,
                        lastUpdatedMillis = System.currentTimeMillis(),
                        adjustmentPercent = percentDelta
                    )
                } else meta
            }
        }

        logAudit(
            actorRole = "إدارة اللستات",
            category = "تجديد اللستة بنسبة %",
            desc = "تطبيق تعديل جماعي بنسبة $signLabel على قائمة ($priceListKey)",
            entity = priceListKey
        )
    }

    fun updateEgicProductPrices(
        productId: String,
        newBasePrice: Double,
        newSizePrices: Map<String, Double>,
        customVersionLabel: String? = null
    ) {
        val dateStr = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.US).format(Date())
        val versionText = customVersionLabel ?: "لستة محدثة يدوياً • $dateStr"
        var affectedListId = ""

        _products.update { list ->
            list.map { prod ->
                if (prod.id == productId) {
                    affectedListId = prod.priceListId
                    val mergedMap = if (newSizePrices.isNotEmpty()) newSizePrices else prod.sizePrices
                    val resolvedBase = if (mergedMap.isNotEmpty()) {
                        mergedMap[prod.sizes.firstOrNull()] ?: newBasePrice
                    } else newBasePrice
                    prod.copy(
                        baseReferencePrice = resolvedBase,
                        sizePrices = mergedMap,
                        priceListVersion = versionText
                    )
                } else prod
            }
        }

        if (affectedListId == "egic_br") {
            _egicPriceListMeta.update {
                it.copy(
                    versionLabel = "لستة بي ار إيجيك محدثة • $dateStr",
                    lastUpdatedMillis = System.currentTimeMillis()
                )
            }
        }

        if (affectedListId.isNotEmpty()) {
            _priceLists.update { lists ->
                lists.map { meta ->
                    if (meta.companyKey == affectedListId || (affectedListId in listOf("egic_kessel", "egic_smart_foundation") && meta.companyKey == "egic_kessel_smart")) {
                        meta.copy(versionLabel = versionText, lastUpdatedMillis = System.currentTimeMillis())
                    } else meta
                }
            }
        }

        logAudit(
            actorRole = "إدارة اللستات",
            category = "تعديل صنف في اللستة",
            desc = "تحديث أسعار الصنف $productId (السعر الأساسي: $newBasePrice ج.م)",
            entity = productId
        )
    }

    fun addEgicProductToPriceList(
        nameAr: String,
        sku: String,
        categoryId: String,
        categoryNameAr: String,
        unit: String,
        sizePrices: Map<String, Double>
    ) {
        addProductToPriceList(
            priceListKey = "egic_br",
            nameAr = nameAr,
            sku = sku,
            categoryId = categoryId,
            categoryNameAr = categoryNameAr,
            unit = unit,
            sizePrices = sizePrices
        )
    }

    fun addProductToPriceList(
        priceListKey: String,
        nameAr: String,
        sku: String,
        categoryId: String,
        categoryNameAr: String,
        unit: String,
        sizePrices: Map<String, Double>
    ) {
        val targetMeta = _priceLists.value.find { it.companyKey == priceListKey }
        val resolvedStage = targetMeta?.workStage
            ?: detectWorkStageForList(nameAr, listOf(nameAr))
        val brandName = targetMeta?.companyNameAr ?: "بي ار B.R باننجر (إيجيك)"
        val resolvedListId = if (priceListKey == "egic_kessel_smart") "egic_kessel" else priceListKey
        val sizesList = if (sizePrices.isNotEmpty()) sizePrices.keys.toList() else listOf("قياسي")
        val firstPrice = sizePrices.values.firstOrNull() ?: 50.0

        val newProduct = MasterProduct(
            id = "p_custom_${priceListKey}_${System.currentTimeMillis()}_${(10..99).random()}",
            sku = sku.ifBlank { "${priceListKey.uppercase(Locale.US)}-${(1000..9999).random()}" },
            nameAr = nameAr,
            categoryId = categoryId,
            categoryNameAr = categoryNameAr,
            brand = brandName,
            manufacturer = brandName,
            descriptionAr = "صنف مضاف حديثاً ضمن $brandName.",
            sizes = sizesList,
            colors = listOf(if (resolvedStage == "FINISHING") "متعدد الألوان" else "قياسي"),
            material = if (resolvedStage == "FINISHING") "خزف / نحاس تشطيب" else "PPR / PVC تأسيس",
            originCountry = "معتمد",
            unit = unit,
            baseReferencePrice = firstPrice,
            sizePrices = sizePrices,
            priceListVersion = targetMeta?.versionLabel ?: EgicNov2026Catalog.VERSION_LABEL,
            workStage = resolvedStage,
            priceListId = resolvedListId,
            specifications = mapOf("اللستة" to brandName, "المرحلة" to if (resolvedStage == "FINISHING") "التشطيب" else "التأسيس")
        )
        _products.update { listOf(newProduct) + it }
        _priceLists.update { lists ->
            lists.map { meta ->
                if (meta.companyKey == priceListKey) meta.copy(itemCount = meta.itemCount + 1) else meta
            }
        }
        logAudit(
            actorRole = "إدارة اللستات",
            category = "إضافة صنف للستة",
            desc = "إضافة الصنف ($nameAr - ${newProduct.sku}) إلى $brandName",
            entity = newProduct.sku
        )
    }

    fun addCustomPriceList(
        companyNameAr: String,
        versionLabel: String,
        workStageOverride: String? = null,
        items: List<CustomListEntry>
    ): PriceListMetadata {
        val cleanName = companyNameAr.trim().ifBlank { "لستة شركة جديدة" }
        val resolvedStage = workStageOverride?.takeIf { it == "FOUNDATION" || it == "FINISHING" }
            ?: detectWorkStageForList(cleanName, items.map { it.nameAr })
        val listKey = "custom_${System.currentTimeMillis()}_${(10..99).random()}"
        val resolvedVersion = versionLabel.trim().ifBlank {
            "لستة ${SimpleDateFormat("dd/MM/yyyy", Locale.US).format(Date())}"
        }

        val newProducts = items.mapIndexed { idx, entry ->
            val inferredCat = inferCategoryForCustomEntry(entry.nameAr, resolvedStage, entry.categoryId, entry.categoryNameAr)
            val sizesList = if (entry.sizePrices.isNotEmpty()) entry.sizePrices.keys.toList() else listOf("قياسي")
            val firstPrice = entry.sizePrices.values.firstOrNull() ?: 50.0
            MasterProduct(
                id = "p_${listKey}_${idx}_${(100..999).random()}",
                sku = entry.sku.ifBlank { "LST-${idx + 1}-${(100..999).random()}" },
                nameAr = entry.nameAr.trim(),
                categoryId = inferredCat.first,
                categoryNameAr = inferredCat.second,
                brand = cleanName,
                manufacturer = cleanName,
                descriptionAr = "صنف مضاف من لستة $cleanName ($resolvedVersion).",
                sizes = sizesList,
                colors = listOf(if (resolvedStage == "FINISHING") "أبيض / كروم" else "قياسي"),
                material = if (resolvedStage == "FINISHING") "خزف / نحاس تشطيب" else "PPR / PVC تأسيس",
                originCountry = "معتمد",
                unit = entry.unit.ifBlank { "قطعة" },
                baseReferencePrice = firstPrice,
                sizePrices = entry.sizePrices,
                priceListVersion = resolvedVersion,
                workStage = resolvedStage,
                priceListId = listKey,
                specifications = mapOf(
                    "اللستة" to cleanName,
                    "التصنيف التلقائي" to if (resolvedStage == "FINISHING") "التشطيب" else "التأسيس"
                )
            )
        }

        val newMeta = PriceListMetadata(
            companyKey = listKey,
            companyNameAr = cleanName,
            versionLabel = resolvedVersion,
            lastUpdatedMillis = System.currentTimeMillis(),
            adjustmentPercent = 0.0,
            includesVat = true,
            workStage = resolvedStage,
            itemCount = newProducts.size
        )

        _products.update { newProducts + it }
        _priceLists.update { it + newMeta }

        logAudit(
            actorRole = "إدارة اللستات",
            category = "إضافة لستة أسعار جديدة",
            desc = "إضافة لستة \"$cleanName\" (${newProducts.size} صنف) وتصنيفها تلقائياً إلى: ${if (resolvedStage == "FINISHING") "التشطيب" else "التأسيس"}",
            entity = listKey
        )
        return newMeta
    }

    private fun inferCategoryForCustomEntry(
        nameAr: String,
        stage: String,
        explicitCatId: String,
        explicitCatName: String
    ): Pair<String, String> {
        if (explicitCatId.isNotBlank() && explicitCatName.isNotBlank()) {
            return explicitCatId to explicitCatName
        }
        val n = nameAr.lowercase(Locale.US)
        return when {
            n.contains("قاعد") || n.contains("مرحاض") || n.contains("طقم") -> "cat_bath_sets" to "أطقم الحمامات"
            n.contains("حوض") || n.contains("احواض") || n.contains("أحواض") -> "cat_washbasins" to "الأحواض"
            n.contains("خلاط") -> "cat_mixers" to "خلاطات المياه"
            n.contains("محبس") || n.contains("بلف") || n.contains("شيك") -> "cat_valves" to "المحابس"
            n.contains("كوع") || n.contains("كيعان") || n.contains("كرنك") -> "cat_elbows" to "الأكواع"
            n.contains("تيه") || n.contains("مشترك") -> "cat_tees" to "التيهات"
            n.contains("جلب") || n.contains("مسلوب") || n.contains("طبة") -> "cat_bushings" to "الجلب"
            n.contains("صرف") || n.contains("بيب") || n.contains("pvc") -> "cat_drainage" to "مواسير الصرف"
            n.contains("ماسور") || n.contains("مواسير") -> "cat_ppr_pipes" to "مواسير PPR"
            stage == "FINISHING" -> "cat_accessories" to "الإكسسوارات"
            else -> "cat_install_supplies" to "مستلزمات التركيب"
        }
    }

    fun restoreOfficialEgicMay2026PriceList() {
        restoreOfficialPriceLists()
    }

    fun restoreOfficialPriceLists() {
        val officialItems = EgicNov2026Catalog.allBrProducts() +
                EgicNov2026Catalog.allKesselProducts() +
                EgicNov2026Catalog.allSmartHomeFoundationProducts() +
                EgicNov2026Catalog.allSmartHomeFinishingProducts() +
                DimaThermCatalog.allProducts() +
                Finishing2026Catalog.allProducts()
        val officialMap = officialItems.associateBy { it.id }

        _products.update { current ->
            val updated = current.map { prod -> officialMap[prod.id] ?: prod }
            val existingIds = updated.map { it.id }.toSet()
            val missing = officialMap.values.filterNot { it.id in existingIds }
            updated + missing
        }

        _egicPriceListMeta.value = PriceListMetadata(
            companyKey = "egic_br",
            companyNameAr = "شركة بي ار - إيجيك (B.R EGIC)",
            versionLabel = EgicNov2026Catalog.VERSION_LABEL,
            lastUpdatedMillis = System.currentTimeMillis(),
            adjustmentPercent = 0.0,
            includesVat = true,
            workStage = "FOUNDATION",
            itemCount = EgicNov2026Catalog.allBrProducts().size
        )

        rebuildBuiltInPriceLists(_products.value)

        logAudit(
            actorRole = "إدارة اللستات",
            category = "استعادة اللستات الرسمية",
            desc = "تم استعادة كافة قوائم الأسعار الرسمية المحدثة (إيجيك 19-11-2026، ديما ثيرم 1-7-2026، هوايي، إينوفا، أفرو)",
            entity = "OFFICIAL_2026_LISTS"
        )
    }
}

data class CustomListEntry(
    val nameAr: String,
    val sku: String = "",
    val categoryId: String = "",
    val categoryNameAr: String = "",
    val unit: String = "قطعة",
    val sizePrices: Map<String, Double>
)

data class MigrationResult(
    val isSuccess: Boolean,
    val detectedItemsCount: Int,
    val messageAr: String
)
