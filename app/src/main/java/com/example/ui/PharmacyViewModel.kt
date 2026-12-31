package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.CustomerEntity
import com.example.data.local.DrugEntity
import com.example.data.local.PurchaseRecordEntity
import com.example.data.local.StorePromotionEntity
import com.example.data.repository.PharmacyRepository
import com.example.domain.PharmacyAnalytics
import com.example.domain.StoreAnalyticsSnapshot
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AppTab(val label: String) {
    CUSTOMERS("客户"),
    DASHBOARD("看板"),
    DRUGS("药品"),
    ORDERS("处方")
}

enum class CustomerFilter(val label: String) {
    ALL("全部客户"),
    CHRONIC_CHURN("慢病流失预警"),
    HIGH_REPURCHASE("高复购 VIP"),
    INSURED("有社保/医保"),
    CHRONIC("慢病特病"),
    STARRED("星标重点")
}

enum class DrugSortMode(val label: String) {
    VOLUME("销量排行"),
    REVENUE("销售额排行"),
    REPURCHASE("药品复购率"),
    STOCK("库存排名")
}

enum class DrugTypeFilter(val label: String) {
    ALL("全部"),
    NEAR_EXPIRY("近效期预警"),
    SLOW_MOVING("滞销预警"),
    RX("处方药 Rx"),
    OTC("非处方 OTC"),
    INSURED("医保目录")
}

enum class OrderFilter(val label: String) {
    ALL("全部记录"),
    RX_ONLY("处方药登记"),
    INSURANCE_ONLY("医保结算"),
    PENDING_VERIFY("待药师审方")
}

sealed interface DetailDestination {
    data class CustomerDetail(val customerId: Long) : DetailDestination
    data class DrugDetail(val drugId: Long) : DetailDestination
}

class PharmacyViewModel(
    private val repository: PharmacyRepository
) : ViewModel() {

    val analytics: StateFlow<StoreAnalyticsSnapshot> = combine(
        repository.customers,
        repository.drugs,
        repository.purchaseRecords,
        repository.promotions
    ) { customers, drugs, records, promotions ->
        PharmacyAnalytics.compute(customers, drugs, records, promotions)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = StoreAnalyticsSnapshot()
    )

    private val _activeTab = MutableStateFlow(AppTab.CUSTOMERS)
    val activeTab: StateFlow<AppTab> = _activeTab.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _customerFilter = MutableStateFlow(CustomerFilter.ALL)
    val customerFilter: StateFlow<CustomerFilter> = _customerFilter.asStateFlow()

    private val _drugSortMode = MutableStateFlow(DrugSortMode.VOLUME)
    val drugSortMode: StateFlow<DrugSortMode> = _drugSortMode.asStateFlow()

    private val _drugTypeFilter = MutableStateFlow(DrugTypeFilter.ALL)
    val drugTypeFilter: StateFlow<DrugTypeFilter> = _drugTypeFilter.asStateFlow()

    private val _orderFilter = MutableStateFlow(OrderFilter.ALL)
    val orderFilter: StateFlow<OrderFilter> = _orderFilter.asStateFlow()

    private val _detailDestination = MutableStateFlow<DetailDestination?>(null)
    val detailDestination: StateFlow<DetailDestination?> = _detailDestination.asStateFlow()

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    fun selectTab(tab: AppTab) {
        _activeTab.value = tab
        _detailDestination.value = null
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectCustomerFilter(filter: CustomerFilter) {
        _customerFilter.value = filter
    }

    fun selectDrugSortMode(mode: DrugSortMode) {
        _drugSortMode.value = mode
    }

    fun selectDrugTypeFilter(filter: DrugTypeFilter) {
        _drugTypeFilter.value = filter
    }

    fun selectOrderFilter(filter: OrderFilter) {
        _orderFilter.value = filter
    }

    fun openCustomerDetail(customerId: Long) {
        _detailDestination.value = DetailDestination.CustomerDetail(customerId)
    }

    fun openDrugDetail(drugId: Long) {
        _detailDestination.value = DetailDestination.DrugDetail(drugId)
    }

    fun closeDetail() {
        _detailDestination.value = null
    }

    fun saveCustomer(customer: CustomerEntity) {
        viewModelScope.launch {
            repository.saveCustomer(customer)
            _messages.tryEmit(if (customer.id == 0L) "已新增客户「${customer.name}」" else "已更新客户「${customer.name}」")
        }
    }

    fun toggleCustomerStar(customerId: Long, currentlyStarred: Boolean) {
        viewModelScope.launch {
            repository.toggleCustomerStar(customerId, !currentlyStarred)
        }
    }

    fun deleteCustomer(customer: CustomerEntity) {
        viewModelScope.launch {
            repository.deleteCustomer(customer)
            if ((_detailDestination.value as? DetailDestination.CustomerDetail)?.customerId == customer.id) {
                _detailDestination.value = null
            }
            _messages.tryEmit("已删除客户「${customer.name}」及相关采购记录")
        }
    }

    fun saveDrug(drug: DrugEntity) {
        viewModelScope.launch {
            repository.saveDrug(drug)
            _messages.tryEmit(if (drug.id == 0L) "已新增药品「${drug.name}」" else "已更新药品「${drug.name}」")
        }
    }

    fun deleteDrug(drug: DrugEntity) {
        viewModelScope.launch {
            repository.deleteDrug(drug)
            if ((_detailDestination.value as? DetailDestination.DrugDetail)?.drugId == drug.id) {
                _detailDestination.value = null
            }
            _messages.tryEmit("已删除药品「${drug.name}」")
        }
    }

    fun updateDrugStock(drugId: Long, newStock: Int) {
        viewModelScope.launch {
            val safe = newStock.coerceAtLeast(0)
            repository.updateDrugStock(drugId, safe)
            _messages.tryEmit("已更新库存为 ${safe} 盒")
        }
    }

    fun addPurchaseRecord(record: PurchaseRecordEntity) {
        viewModelScope.launch {
            repository.addPurchaseRecord(record)
            _messages.tryEmit("采购开单已入账，复购率与排行已实时更新")
        }
    }

    fun togglePharmacistVerified(recordId: Long, currentlyVerified: Boolean) {
        viewModelScope.launch {
            repository.togglePharmacistVerified(recordId, !currentlyVerified)
            _messages.tryEmit(if (!currentlyVerified) "已标记为药师审方通过" else "已改为待药师审方")
        }
    }

    fun deletePurchaseRecord(record: PurchaseRecordEntity) {
        viewModelScope.launch {
            repository.deletePurchaseRecord(record)
            _messages.tryEmit("已删除该条采购记录")
        }
    }

    fun quickMarkTodayPromotion() {
        viewModelScope.launch {
            if (analytics.value.promotionOverview.todayActivePromotions.isNotEmpty()) {
                _messages.tryEmit("今天已标记门店活动，可点击编辑完善活动详情")
                return@launch
            }
            val now = System.currentTimeMillis()
            repository.savePromotion(
                StorePromotionEntity(
                    title = "今日门店促销活动",
                    promoType = "会员日",
                    startDateMillis = PharmacyAnalytics.normalizeDayStart(now),
                    endDateMillis = PharmacyAnalytics.normalizeDayEnd(now),
                    discountRule = "今日门店特惠（可点击编辑补充优惠内容）",
                    notes = "手动一键标记今日活动"
                )
            )
            _messages.tryEmit("已一键标记今天搞活动，今日销售额将自动纳入活动增效对比")
        }
    }

    fun savePromotion(promotion: StorePromotionEntity) {
        viewModelScope.launch {
            repository.savePromotion(promotion)
            _messages.tryEmit(
                if (promotion.id == 0L) "已记录门店活动「${promotion.title}」"
                else "已更新门店活动「${promotion.title}」"
            )
        }
    }

    fun deletePromotion(promotion: StorePromotionEntity) {
        viewModelScope.launch {
            repository.deletePromotion(promotion)
            _messages.tryEmit("已删除活动记录「${promotion.title}」")
        }
    }

    fun loadDemoDataset() {
        viewModelScope.launch {
            repository.loadDemoDataset()
            _messages.tryEmit("已导入药店演示数据（9位客户、13款药品含效期批号、24个月订单与促销活动）")
        }
    }

    fun clearAllData() {
        viewModelScope.launch {
            repository.clearAllData()
            _detailDestination.value = null
            _messages.tryEmit("已清空本地数据")
        }
    }

    companion object {
        fun factory(repository: PharmacyRepository): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return PharmacyViewModel(repository) as T
                }
            }
        }
    }
}
