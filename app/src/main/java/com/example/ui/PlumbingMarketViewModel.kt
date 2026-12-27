package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.*
import com.example.data.repository.CustomListEntry
import com.example.data.repository.MigrationResult
import com.example.data.repository.PlumbingMarketRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class UiState(
    val currentRole: UserRole = UserRole.CUSTOMER,
    val activeMerchantId: String = "m_ahram",
    val customerTab: Int = 0, // 0: Home, 1: BOQ, 2: Orders, 3: Support
    val merchantTab: Int = 0, // 0: Dashboard, 1: BOQs, 2: Inventory, 3: Purchases, 4: Accounting
    val adminTab: Int = 0,    // 0: Overview, 1: Merchants, 2: Catalog, 3: Settings, 4: Audit, 5: Import
    val searchQuery: String = "",
    val selectedCategoryId: String? = null,
    val selectedBrand: String? = null,
    val selectedProductForDetail: MasterProduct? = null,
    val activeBOQForOffers: SmartBOQ? = null,
    val activeOrderForInvoice: CustomerOrder? = null,
    val showCreateBoqDialog: Boolean = false,
    val showCheckoutDialog: Boolean = false,
    val selectedOfferForCheckout: BOQMerchantOffer? = null,
    val selectedBoqForCheckout: SmartBOQ? = null,
    val showReviewDialogForOrder: CustomerOrder? = null,
    val showNewStockMovementDialog: Boolean = false,
    val showNewPurchaseDialog: Boolean = false,
    val showMigrationDialog: Boolean = false,
    val showEgicPriceListDialog: Boolean = false,
    val migrationRawText: String = "",
    val migrationResult: MigrationResult? = null
)

class PlumbingMarketViewModel(
    val repository: PlumbingMarketRepository = PlumbingMarketRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    // Data streams from repository
    val currentRole = repository.currentRole
    val categories = repository.categories
    val products = repository.products
    val merchants = repository.merchants
    val inventory = repository.inventory
    val stockMovements = repository.stockMovements
    val suppliers = repository.suppliers
    val purchaseInvoices = repository.purchaseInvoices
    val boqRequests = repository.boqRequests
    val orders = repository.orders
    val shippingCompanies = repository.shippingCompanies
    val courierTasks = repository.courierTasks
    val merchantAccounting = repository.merchantAccounting
    val platformMetrics = repository.platformMetrics
    val auditLogs = repository.auditLogs
    val egicPriceListMeta = repository.egicPriceListMeta
    val priceLists = repository.priceLists

    // Draft BOQ Items currently being composed by the customer
    private val _draftBoqItems = MutableStateFlow<List<BOQItem>>(emptyList())
    val draftBoqItems: StateFlow<List<BOQItem>> = _draftBoqItems.asStateFlow()

    // Role Switch
    fun switchRole(role: UserRole) {
        repository.switchRole(role)
        _uiState.update { it.copy(currentRole = role) }
    }

    fun setCustomerTab(tab: Int) {
        _uiState.update { it.copy(customerTab = tab) }
    }

    fun setMerchantTab(tab: Int) {
        _uiState.update { it.copy(merchantTab = tab) }
    }

    fun setAdminTab(tab: Int) {
        _uiState.update { it.copy(adminTab = tab) }
    }

    fun setSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun selectCategory(categoryId: String?) {
        _uiState.update {
            it.copy(selectedCategoryId = if (it.selectedCategoryId == categoryId) null else categoryId)
        }
    }

    fun selectBrand(brand: String?) {
        _uiState.update {
            it.copy(selectedBrand = if (it.selectedBrand == brand) null else brand)
        }
    }

    fun openProductDetail(product: MasterProduct?) {
        _uiState.update { it.copy(selectedProductForDetail = product) }
    }

    fun openBOQOffers(boq: SmartBOQ?) {
        _uiState.update { it.copy(activeBOQForOffers = boq) }
    }

    fun openOrderInvoice(order: CustomerOrder?) {
        _uiState.update { it.copy(activeOrderForInvoice = order) }
    }

    // Draft BOQ Management
    fun addProductToDraftBoq(product: MasterProduct, quantity: Int = 1, size: String = "") {
        val selectedSize = if (size.isNotBlank()) size else (product.sizes.firstOrNull() ?: "قياسي")
        val existingIndex = _draftBoqItems.value.indexOfFirst { it.productId == product.id && it.size == selectedSize }

        if (existingIndex >= 0) {
            _draftBoqItems.update { list ->
                list.mapIndexed { i, item ->
                    if (i == existingIndex) item.copy(quantity = item.quantity + quantity) else item
                }
            }
        } else {
            val newItem = BOQItem(
                productId = product.id,
                productNameAr = product.nameAr,
                categoryNameAr = product.categoryNameAr,
                sku = product.sku,
                size = selectedSize,
                quantity = quantity,
                unit = product.unit,
                notes = ""
            )
            _draftBoqItems.update { it + newItem }
        }
    }

    fun addCustomItemToDraftBoq(
        name: String,
        category: String,
        size: String,
        quantity: Int,
        unit: String,
        notes: String
    ) {
        val item = BOQItem(
            productId = null,
            productNameAr = name,
            categoryNameAr = category,
            sku = "CUSTOM-${(100..999).random()}",
            size = size,
            quantity = quantity,
            unit = unit,
            notes = notes,
            isCustomUnlisted = true
        )
        _draftBoqItems.update { it + item }
    }

    fun updateDraftItemQuantity(itemId: String, newQty: Int) {
        if (newQty <= 0) {
            _draftBoqItems.update { list -> list.filterNot { it.id == itemId } }
        } else {
            _draftBoqItems.update { list ->
                list.map { if (it.id == itemId) it.copy(quantity = newQty) else it }
            }
        }
    }

    fun removeDraftItem(itemId: String) {
        _draftBoqItems.update { list -> list.filterNot { it.id == itemId } }
    }

    fun submitDraftBOQ(
        customerName: String,
        customerPhone: String,
        city: String,
        address: String,
        strategy: BOQStrategy
    ) {
        if (_draftBoqItems.value.isEmpty()) return

        val newBoq = repository.createAndSubmitBOQ(
            customerName = customerName,
            customerPhone = customerPhone,
            deliveryCity = city,
            deliveryAddress = address,
            strategy = strategy,
            items = _draftBoqItems.value
        )
        _draftBoqItems.value = emptyList()
        _uiState.update { it.copy(showCreateBoqDialog = false, activeBOQForOffers = newBoq, customerTab = 1) }
    }

    fun initiateCheckout(boq: SmartBOQ, offer: BOQMerchantOffer) {
        _uiState.update {
            it.copy(
                showCheckoutDialog = true,
                selectedBoqForCheckout = boq,
                selectedOfferForCheckout = offer
            )
        }
    }

    fun confirmOrderCheckout(paymentMethod: String) {
        val boq = _uiState.value.selectedBoqForCheckout ?: return
        val offer = _uiState.value.selectedOfferForCheckout ?: return

        val newOrder = repository.acceptOfferAndPlaceOrder(
            boq = boq,
            selectedOffer = offer,
            paymentMethod = paymentMethod
        )

        _uiState.update {
            it.copy(
                showCheckoutDialog = false,
                selectedBoqForCheckout = null,
                selectedOfferForCheckout = null,
                activeBOQForOffers = null,
                activeOrderForInvoice = newOrder,
                customerTab = 2 // Move to orders tracker tab
            )
        }
    }

    fun submitOrderRating(orderId: String, rating: Float, note: String) {
        repository.submitCustomerReview(orderId, rating, note)
        _uiState.update { it.copy(showReviewDialogForOrder = null) }
    }

    // Merchant actions
    fun toggleMerchantOpenState(isOpen: Boolean) {
        repository.updateMerchantStatus(_uiState.value.activeMerchantId, isOpen)
    }

    fun updatePriceAndDiscount(itemId: String, salePrice: Double, discountPercent: Double) {
        repository.updateInventoryPriceAndDiscount(itemId, salePrice, discountPercent)
    }

    fun addStockMovement(
        productId: String,
        productName: String,
        type: MovementType,
        qty: Int,
        refDoc: String,
        note: String
    ) {
        repository.addStockMovement(
            merchantId = _uiState.value.activeMerchantId,
            productId = productId,
            productNameAr = productName,
            type = type,
            quantity = qty,
            referenceDoc = refDoc,
            note = note
        )
        _uiState.update { it.copy(showNewStockMovementDialog = false) }
    }

    fun createPurchaseInvoice(
        supplierId: String,
        supplierName: String,
        total: Double,
        paid: Double,
        terms: String,
        summary: String
    ) {
        repository.createPurchaseInvoice(
            merchantId = _uiState.value.activeMerchantId,
            supplierId = supplierId,
            supplierNameAr = supplierName,
            totalAmount = total,
            paidAmount = paid,
            paymentTerms = terms,
            itemsSummary = summary
        )
        _uiState.update { it.copy(showNewPurchaseDialog = false) }
    }

    fun submitMerchantBoqOffer(
        boqId: String,
        discountPercent: Double,
        shippingCost: Double,
        prepTimeHours: String,
        notes: String
    ) {
        repository.updateMerchantBoqOffer(
            boqId = boqId,
            merchantId = _uiState.value.activeMerchantId,
            discountPercent = discountPercent,
            shippingCost = shippingCost,
            prepTimeHours = prepTimeHours,
            notes = notes
        )
    }

    // Courier actions
    fun markTaskPickedUp(taskId: String) {
        repository.markCourierPickedUp(taskId)
    }

    fun markTaskDelivered(taskId: String, proofNote: String) {
        repository.markCourierDelivered(taskId, proofNote)
    }

    // Admin actions
    fun toggleMerchantVerification(merchantId: String, isVerified: Boolean) {
        repository.toggleMerchantVerification(merchantId, isVerified)
    }

    fun updateGlobalCommission(rate: Double) {
        repository.updateGlobalCommissionRate(rate)
    }

    fun setPlatformCurrency(code: String, symbol: String) {
        repository.setPlatformCurrency(code, symbol)
    }

    fun addMasterProduct(product: MasterProduct) {
        repository.addMasterProduct(product)
    }

    fun performMigrationCheck(rawText: String) {
        val result = repository.performSafeMigrationCheck(rawText)
        _uiState.update { it.copy(migrationRawText = rawText, migrationResult = result) }
    }

    // Dialog state helpers
    fun setShowCreateBoqDialog(show: Boolean) {
        _uiState.update { it.copy(showCreateBoqDialog = show) }
    }

    fun setShowCheckoutDialog(show: Boolean) {
        _uiState.update { it.copy(showCheckoutDialog = show) }
    }

    fun setShowReviewDialog(order: CustomerOrder?) {
        _uiState.update { it.copy(showReviewDialogForOrder = order) }
    }

    fun setShowNewStockMovementDialog(show: Boolean) {
        _uiState.update { it.copy(showNewStockMovementDialog = show) }
    }

    fun setShowNewPurchaseDialog(show: Boolean) {
        _uiState.update { it.copy(showNewPurchaseDialog = show) }
    }

    fun setShowMigrationDialog(show: Boolean) {
        _uiState.update { it.copy(showMigrationDialog = show) }
    }

    fun setShowEgicPriceListDialog(show: Boolean) {
        _uiState.update { it.copy(showEgicPriceListDialog = show) }
    }

    // Multi-List & EGIC Price List Renewal Actions
    fun applyBulkPercentageToEgicBr(percentDelta: Double, includeAllEgicBrands: Boolean = false) {
        repository.applyBulkPercentageToEgicBr(percentDelta, includeAllEgicBrands)
    }

    fun applyBulkPercentageToList(priceListKey: String, percentDelta: Double) {
        repository.applyBulkPercentageToPriceList(priceListKey, percentDelta)
    }

    fun updateEgicProductPrices(
        productId: String,
        newBasePrice: Double,
        newSizePrices: Map<String, Double>
    ) {
        repository.updateEgicProductPrices(productId, newBasePrice, newSizePrices)
    }

    fun addEgicProductToPriceList(
        nameAr: String,
        sku: String,
        categoryId: String,
        categoryNameAr: String,
        unit: String,
        sizePrices: Map<String, Double>
    ) {
        repository.addEgicProductToPriceList(nameAr, sku, categoryId, categoryNameAr, unit, sizePrices)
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
        repository.addProductToPriceList(priceListKey, nameAr, sku, categoryId, categoryNameAr, unit, sizePrices)
    }

    fun detectWorkStageForList(title: String, itemNames: List<String>): String {
        return repository.detectWorkStageForList(title, itemNames)
    }

    fun addCustomPriceList(
        companyNameAr: String,
        versionLabel: String,
        workStageOverride: String? = null,
        items: List<CustomListEntry>
    ): PriceListMetadata {
        return repository.addCustomPriceList(companyNameAr, versionLabel, workStageOverride, items)
    }

    fun restoreOfficialEgicMay2026PriceList() {
        repository.restoreOfficialPriceLists()
    }

    fun restoreOfficialPriceLists() {
        repository.restoreOfficialPriceLists()
    }
}
