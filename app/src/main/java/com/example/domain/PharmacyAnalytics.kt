package com.example.domain

import com.example.data.local.CustomerEntity
import com.example.data.local.DrugEntity
import com.example.data.local.PurchaseRecordEntity
import com.example.data.local.StorePromotionEntity
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class EnrichedPurchase(
    val record: PurchaseRecordEntity,
    val customerName: String,
    val customerInsuranceType: String,
    val drugName: String,
    val drugSpec: String,
    val isRxDrug: Boolean
)

data class CustomerDrugStat(
    val drugId: Long,
    val drugName: String,
    val specification: String,
    val isPrescription: Boolean,
    val purchaseCount: Int,
    val totalQuantity: Int,
    val totalSpend: Double,
    val lastPurchasedAt: Long
) {
    val isRepurchased: Boolean get() = purchaseCount >= 2
}

data class CustomerMetrics(
    val customer: CustomerEntity,
    val totalOrders: Int,
    val distinctDrugCount: Int,
    val repurchasedDrugCount: Int,
    /** 客户单品复购率 = 复购品种数 / 购药总品种数 (0.0 .. 100.0) */
    val skuRepurchaseRate: Double,
    /** 客户复购订单占比 = (总订单数 - 首次购药品种数) / 总订单数 (0.0 .. 100.0) */
    val repeatOrderRatio: Double,
    val totalSpend: Double,
    val insurancePaidTotal: Double,
    val selfPaidTotal: Double,
    val avgRepurchaseDays: Int?,
    val lastPurchasedAt: Long?,
    val drugBreakdowns: List<CustomerDrugStat>
) {
    val isRepeatCustomer: Boolean get() = totalOrders >= 2
}

data class DrugBuyerStat(
    val customerId: Long,
    val customerName: String,
    val customerAge: Int,
    val insuranceType: String,
    val purchaseCount: Int,
    val totalQuantity: Int,
    val totalSpend: Double,
    val lastPurchasedAt: Long
) {
    val isRepeatBuyer: Boolean get() = purchaseCount >= 2
}

data class DrugMetrics(
    val drug: DrugEntity,
    val totalQuantitySold: Int,
    val totalRevenue: Double,
    val totalOrders: Int,
    val insurancePaidTotal: Double,
    val distinctBuyerCount: Int,
    val repeatBuyerCount: Int,
    /** 某个药品的复购率 = 购买该药>=2次的客户数 / 购买该药的总客户数 (0.0 .. 100.0) */
    val drugRepurchaseRate: Double,
    val avgOrdersPerBuyer: Double,
    val stockQuantity: Int = drug.stockQuantity,
    val stockValue: Double = drug.stockQuantity * drug.unitPrice,
    val salesLast60Days: Int = 0,
    val daysSinceLastSale: Int? = null,
    val isSlowMoving: Boolean = false,
    val slowMovingReason: String = "",
    val daysUntilExpiry: Int? = null,
    val isNearExpiry: Boolean = false,
    val expiryAlertLevel: String = "",
    val buyerBreakdowns: List<DrugBuyerStat>
)

data class MonthlySalesPoint(
    val yearMonthKey: String,
    val label: String,
    val revenue: Double,
    val orderCount: Int,
    val unitsSold: Int,
    val rxOrderCount: Int,
    val insurancePaid: Double,
    val promotionCount: Int = 0,
    val promotionTitles: List<String> = emptyList()
)

data class PromotionImpactStat(
    val promotion: StorePromotionEntity,
    val durationDays: Int,
    val revenueDuringPromo: Double,
    val ordersDuringPromo: Int,
    val unitsDuringPromo: Int,
    val dailyAvgRevenue: Double,
    val baselineDailyRevenue: Double,
    val liftPercent: Double?,
    val isActiveToday: Boolean
)

data class PromotionOverview(
    val totalPromotions: Int = 0,
    val todayActivePromotions: List<StorePromotionEntity> = emptyList(),
    val todayRevenue: Double = 0.0,
    val todayOrders: Int = 0,
    val promoDaysWithSales: Int = 0,
    val totalPromoDays: Int = 0,
    val promoTotalRevenue: Double = 0.0,
    val promoTotalOrders: Int = 0,
    val promoDailyAvgRevenue: Double = 0.0,
    val normalSalesDaysCount: Int = 0,
    val normalDailyAvgRevenue: Double = 0.0,
    val overallLiftPercent: Double? = null,
    val promotionStats: List<PromotionImpactStat> = emptyList()
)

data class ChronicChurnAlert(
    val customer: CustomerEntity,
    val lastDrugId: Long,
    val lastDrugName: String,
    val lastPurchasedAt: Long,
    val daysSinceLastPurchase: Int,
    val expectedCycleDays: Int,
    val overdueDays: Int,
    val riskLevel: String,
    val totalSpend: Double,
    val skuRepurchaseRate: Double
)

data class AovPoint(
    val key: String,
    val label: String,
    val subLabel: String,
    val aov: Double,
    val revenue: Double,
    val orderCount: Int,
    val distinctCustomers: Int
)

data class AovAnalytics(
    val thisWeek: AovPoint = AovPoint("", "本周", "", 0.0, 0.0, 0, 0),
    val lastWeekAov: Double = 0.0,
    val thisWeekDeltaPercent: Double? = null,
    val thisMonth: AovPoint = AovPoint("", "本月", "", 0.0, 0.0, 0, 0),
    val lastMonthAov: Double = 0.0,
    val thisMonthDeltaPercent: Double? = null,
    val thisYear: AovPoint = AovPoint("", "本年", "", 0.0, 0.0, 0, 0),
    val lastYearAov: Double = 0.0,
    val thisYearDeltaPercent: Double? = null,
    val weeklyHistory: List<AovPoint> = emptyList(),
    val monthlyHistory: List<AovPoint> = emptyList(),
    val yearlyHistory: List<AovPoint> = emptyList()
)

data class AgeGroupStat(
    val label: String,
    val customerCount: Int,
    val sharePercent: Double,
    val totalSpend: Double,
    val avgRepurchaseRate: Double
)

data class DiseaseCategoryStat(
    val diseaseCategory: String,
    val rxOrderCount: Int,
    val totalUnits: Int,
    val totalRevenue: Double,
    val sharePercent: Double,
    val topDrugName: String
)

data class InsuranceTypeStat(
    val insuranceType: String,
    val customerCount: Int,
    val totalInsurancePaid: Double,
    val totalOrderAmount: Double
)

data class PeriodStats(
    val label: String,
    val revenue: Double,
    val orderCount: Int,
    val unitsSold: Int,
    val insurancePaid: Double,
    val rxOrderCount: Int
)

data class ComparisonMetric(
    val title: String,
    val current: PeriodStats,
    val baseline: PeriodStats,
    val revenueDelta: Double,
    val revenueRatePercent: Double?,
    val orderDelta: Int,
    val orderRatePercent: Double?,
    val unitsDelta: Int,
    val unitsRatePercent: Double?
)

data class MonthlyComparisonRow(
    val month: Int,
    val currentRevenue: Double,
    val baselineRevenue: Double,
    val currentUnits: Int,
    val baselineUnits: Int,
    val ratePercent: Double?
)

data class MonthComparisonReport(
    val year: Int,
    val month: Int,
    val current: PeriodStats,
    val sameMonthYoY: ComparisonMetric,
    val momComparison: ComparisonMetric
)

data class YearComparisonReport(
    val year: Int,
    val current: PeriodStats,
    val yoyComparison: ComparisonMetric,
    val monthlyBreakdown: List<MonthlyComparisonRow>
)

data class StoreAnalyticsSnapshot(
    val totalRevenue: Double = 0.0,
    val totalOrders: Int = 0,
    val totalUnitsSold: Int = 0,
    val totalCustomers: Int = 0,
    val purchasingCustomers: Int = 0,
    val repeatCustomers: Int = 0,
    /** 门店整体复购率 = 复购客户数 / 产生购买的客户总数 */
    val storeRepurchaseRate: Double = 0.0,
    val totalInsurancePaid: Double = 0.0,
    val totalSelfPaid: Double = 0.0,
    val insurancePayRatio: Double = 0.0,
    val rxOrderCount: Int = 0,
    val pendingVerifyRxCount: Int = 0,
    val topRepurchaseCustomer: CustomerMetrics? = null,
    val topVolumeDrug: DrugMetrics? = null,
    val topRevenueDrug: DrugMetrics? = null,
    val monthlyTrend: List<MonthlySalesPoint> = emptyList(),
    val monthlyTrend12: List<MonthlySalesPoint> = emptyList(),
    val customerMetrics: List<CustomerMetrics> = emptyList(),
    val drugMetricsByVolume: List<DrugMetrics> = emptyList(),
    val drugMetricsByRevenue: List<DrugMetrics> = emptyList(),
    val drugMetricsByRepurchase: List<DrugMetrics> = emptyList(),
    val drugMetricsByStock: List<DrugMetrics> = emptyList(),
    val slowMovingDrugs: List<DrugMetrics> = emptyList(),
    val nearExpiryDrugs: List<DrugMetrics> = emptyList(),
    val nearExpiryStockValue: Double = 0.0,
    val chronicChurnAlerts: List<ChronicChurnAlert> = emptyList(),
    val aovAnalytics: AovAnalytics = AovAnalytics(),
    val totalStockUnits: Int = 0,
    val totalStockValue: Double = 0.0,
    val ageGroupStats: List<AgeGroupStat> = emptyList(),
    val diseaseCategoryStats: List<DiseaseCategoryStat> = emptyList(),
    val insuranceTypeStats: List<InsuranceTypeStat> = emptyList(),
    val enrichedPurchases: List<EnrichedPurchase> = emptyList(),
    val promotions: List<StorePromotionEntity> = emptyList(),
    val promotionOverview: PromotionOverview = PromotionOverview()
) {
    val isEmpty: Boolean get() = totalCustomers == 0 && drugMetricsByVolume.isEmpty() && totalOrders == 0 && promotions.isEmpty()
}

object PharmacyAnalytics {

    fun compute(
        customers: List<CustomerEntity>,
        drugs: List<DrugEntity>,
        records: List<PurchaseRecordEntity>,
        promotions: List<StorePromotionEntity> = emptyList()
    ): StoreAnalyticsSnapshot {
        val customerMap = customers.associateBy { it.id }
        val drugMap = drugs.associateBy { it.id }

        val recordsByCustomer = records.groupBy { it.customerId }
        val recordsByDrug = records.groupBy { it.drugId }

        // 1. Per-Customer Repurchase Rate & Spend Metrics
        val customerMetrics = customers.map { customer ->
            val custOrders = recordsByCustomer[customer.id].orEmpty().sortedByDescending { it.purchasedAt }
            val byDrug = custOrders.groupBy { it.drugId }
            val drugBreakdowns = byDrug.mapNotNull { (drugId, ordersForDrug) ->
                val drug = drugMap[drugId] ?: return@mapNotNull null
                CustomerDrugStat(
                    drugId = drug.id,
                    drugName = drug.name,
                    specification = drug.specification,
                    isPrescription = drug.isPrescription,
                    purchaseCount = ordersForDrug.size,
                    totalQuantity = ordersForDrug.sumOf { it.quantity },
                    totalSpend = ordersForDrug.sumOf { it.totalAmount },
                    lastPurchasedAt = ordersForDrug.maxOf { it.purchasedAt }
                )
            }.sortedWith(
                compareByDescending<CustomerDrugStat> { it.purchaseCount }
                    .thenByDescending { it.totalSpend }
            )

            val distinctDrugs = drugBreakdowns.size
            val repurchasedDrugs = drugBreakdowns.count { it.purchaseCount >= 2 }
            val skuRepurchaseRate = if (distinctDrugs > 0) {
                (repurchasedDrugs.toDouble() / distinctDrugs.toDouble()) * 100.0
            } else {
                0.0
            }
            val repeatOrderRatio = if (custOrders.isNotEmpty()) {
                ((custOrders.size - distinctDrugs).coerceAtLeast(0).toDouble() / custOrders.size.toDouble()) * 100.0
            } else {
                0.0
            }

            // Average interval between distinct purchase days
            val sortedDates = custOrders.map { it.purchasedAt }.sorted()
            val intervals = sortedDates.zipWithNext { a, b ->
                ((b - a) / (1000L * 60L * 60L * 24L)).toInt()
            }.filter { it > 0 }
            val avgDays = if (intervals.isNotEmpty()) intervals.average().toInt() else null

            CustomerMetrics(
                customer = customer,
                totalOrders = custOrders.size,
                distinctDrugCount = distinctDrugs,
                repurchasedDrugCount = repurchasedDrugs,
                skuRepurchaseRate = skuRepurchaseRate,
                repeatOrderRatio = repeatOrderRatio,
                totalSpend = custOrders.sumOf { it.totalAmount },
                insurancePaidTotal = custOrders.sumOf { it.insurancePaidAmount },
                selfPaidTotal = custOrders.sumOf { it.selfPaidAmount },
                avgRepurchaseDays = avgDays,
                lastPurchasedAt = custOrders.maxOfOrNull { it.purchasedAt },
                drugBreakdowns = drugBreakdowns
            )
        }

        // 2. Per-Drug Repurchase Rate, Sales Volume, Revenue, Stock & Slow-Moving Detection
        val nowMs = System.currentTimeMillis()
        val sixtyDaysAgoMs = nowMs - 60L * 24L * 60L * 60L * 1000L
        val drugMetrics = drugs.map { drug ->
            val drugOrders = recordsByDrug[drug.id].orEmpty()
            val byCustomer = drugOrders.groupBy { it.customerId }
            val buyerBreakdowns = byCustomer.mapNotNull { (custId, ordersForCust) ->
                val customer = customerMap[custId] ?: return@mapNotNull null
                DrugBuyerStat(
                    customerId = customer.id,
                    customerName = customer.name,
                    customerAge = customer.age,
                    insuranceType = customer.insuranceType,
                    purchaseCount = ordersForCust.size,
                    totalQuantity = ordersForCust.sumOf { it.quantity },
                    totalSpend = ordersForCust.sumOf { it.totalAmount },
                    lastPurchasedAt = ordersForCust.maxOf { it.purchasedAt }
                )
            }.sortedWith(
                compareByDescending<DrugBuyerStat> { it.purchaseCount }
                    .thenByDescending { it.totalSpend }
            )

            val distinctBuyers = buyerBreakdowns.size
            val repeatBuyers = buyerBreakdowns.count { it.purchaseCount >= 2 }
            val drugRepurchaseRate = if (distinctBuyers > 0) {
                (repeatBuyers.toDouble() / distinctBuyers.toDouble()) * 100.0
            } else {
                0.0
            }
            val avgOrders = if (distinctBuyers > 0) {
                drugOrders.size.toDouble() / distinctBuyers.toDouble()
            } else {
                0.0
            }

            val salesLast60 = drugOrders
                .filter { it.purchasedAt >= sixtyDaysAgoMs }
                .sumOf { it.quantity }
            val lastSaleMs = drugOrders.maxOfOrNull { it.purchasedAt }
            val daysSinceLastSale = lastSaleMs?.let {
                ((nowMs - it) / (1000L * 60L * 60L * 24L)).toInt().coerceAtLeast(0)
            }
            val stockQty = drug.stockQuantity.coerceAtLeast(0)
            val stockVal = stockQty * drug.unitPrice

            val slowReason = when {
                stockQty == 0 -> ""
                lastSaleMs == null -> "从未售出 · 积压${stockQty}盒"
                (daysSinceLastSale ?: 0) >= 45 -> "${daysSinceLastSale}天未动销 · 积压${stockQty}盒"
                salesLast60 <= 2 -> "近60天仅售${salesLast60}盒 · 动销偏慢"
                stockQty >= 100 && salesLast60 < 5 -> "高库存(${stockQty}盒) · 动销偏低"
                else -> ""
            }
            val isSlowMoving = slowReason.isNotEmpty()

            val todayStartMs = normalizeDayStart(nowMs)
            val daysUntilExpiry = drug.expiryDateMillis?.let { expMs ->
                ((normalizeDayStart(expMs) - todayStartMs) / (1000L * 60L * 60L * 24L)).toInt()
            }
            val expiryAlertLevel = when {
                stockQty <= 0 || daysUntilExpiry == null -> ""
                daysUntilExpiry < 0 -> "已过期"
                daysUntilExpiry <= 30 -> "30天内急预警"
                daysUntilExpiry <= 90 -> "90天内近效期"
                daysUntilExpiry <= 180 -> "180天内关注"
                else -> ""
            }
            val isNearExpiry = expiryAlertLevel.isNotEmpty()

            DrugMetrics(
                drug = drug,
                totalQuantitySold = drugOrders.sumOf { it.quantity },
                totalRevenue = drugOrders.sumOf { it.totalAmount },
                totalOrders = drugOrders.size,
                insurancePaidTotal = drugOrders.sumOf { it.insurancePaidAmount },
                distinctBuyerCount = distinctBuyers,
                repeatBuyerCount = repeatBuyers,
                drugRepurchaseRate = drugRepurchaseRate,
                avgOrdersPerBuyer = avgOrders,
                stockQuantity = stockQty,
                stockValue = stockVal,
                salesLast60Days = salesLast60,
                daysSinceLastSale = daysSinceLastSale,
                isSlowMoving = isSlowMoving,
                slowMovingReason = slowReason,
                daysUntilExpiry = daysUntilExpiry,
                isNearExpiry = isNearExpiry,
                expiryAlertLevel = expiryAlertLevel,
                buyerBreakdowns = buyerBreakdowns
            )
        }

        val drugMetricsByVolume = drugMetrics.sortedWith(
            compareByDescending<DrugMetrics> { it.totalQuantitySold }
                .thenByDescending { it.totalRevenue }
        )
        val drugMetricsByRevenue = drugMetrics.sortedWith(
            compareByDescending<DrugMetrics> { it.totalRevenue }
                .thenByDescending { it.totalQuantitySold }
        )
        val drugMetricsByRepurchase = drugMetrics.sortedWith(
            compareByDescending<DrugMetrics> { it.drugRepurchaseRate }
                .thenByDescending { it.repeatBuyerCount }
                .thenByDescending { it.totalQuantitySold }
        )
        val drugMetricsByStock = drugMetrics.sortedWith(
            compareByDescending<DrugMetrics> { it.stockQuantity }
                .thenByDescending { it.stockValue }
        )
        val slowMovingDrugs = drugMetrics
            .filter { it.isSlowMoving }
            .sortedWith(
                compareByDescending<DrugMetrics> { it.daysSinceLastSale == null }
                    .thenByDescending { it.daysSinceLastSale ?: Int.MAX_VALUE }
                    .thenByDescending { it.stockValue }
            )
        val nearExpiryDrugs = drugMetrics
            .filter { it.isNearExpiry }
            .sortedWith(
                compareBy<DrugMetrics> { it.daysUntilExpiry ?: Int.MAX_VALUE }
                    .thenByDescending { it.stockValue }
            )
        val nearExpiryStockValue = nearExpiryDrugs.sumOf { it.stockValue }

        // 2B. Chronic Disease Customer Churn Warning (慢病流失预警)
        val chronicChurnAlerts = computeChronicChurnAlerts(
            customerMetrics = customerMetrics,
            recordsByCustomer = recordsByCustomer,
            drugMap = drugMap,
            nowMs = nowMs
        )

        // 2C. Full-Horizon AOV Analytics (本周/本月/本年 + 历周/历月/历年客单价)
        val aovAnalytics = computeAovAnalytics(records = records, nowMs = nowMs)

        // 3. Top Repurchase Customer in the entire store (tie-break by repeat orders & total spend)
        val topRepurchaseCustomer = customerMetrics
            .filter { it.totalOrders >= 2 }
            .sortedWith(
                compareByDescending<CustomerMetrics> { it.skuRepurchaseRate }
                    .thenByDescending { it.repeatOrderRatio }
                    .thenByDescending { it.totalOrders }
                    .thenByDescending { it.totalSpend }
            )
            .firstOrNull()
            ?: customerMetrics.maxByOrNull { it.totalSpend }

        // 4. Store-Wide Sales Trend (Last 6 Months & Last 12 Months) with Promotion Markers
        val monthlyTrend = computeMonthlyTrend(records, promotions, monthCount = 6)
        val monthlyTrend12 = computeMonthlyTrend(records, promotions, monthCount = 12)
        val promotionOverview = computePromotionOverview(records, promotions)

        // 5. Customer Age Group Distribution
        val ageBuckets = listOf(
            "18-30岁" to (0..30),
            "31-45岁" to (31..45),
            "46-60岁" to (46..60),
            "61-75岁" to (61..75),
            "75岁以上" to (76..150)
        )
        val totalCustCount = customers.size.coerceAtLeast(1)
        val ageGroupStats = ageBuckets.map { (label, range) ->
            val group = customerMetrics.filter { it.customer.age in range }
            AgeGroupStat(
                label = label,
                customerCount = group.size,
                sharePercent = if (customers.isEmpty()) 0.0 else (group.size.toDouble() / totalCustCount) * 100.0,
                totalSpend = group.sumOf { it.totalSpend },
                avgRepurchaseRate = if (group.isEmpty()) 0.0 else group.map { it.skuRepurchaseRate }.average()
            )
        }

        // 6. Prescription Drug Disease Category Distribution
        val rxRecords = records.filter { rec ->
            rec.isPrescriptionOrder || (drugMap[rec.drugId]?.isPrescription == true)
        }
        val totalRxCount = rxRecords.size.coerceAtLeast(1)
        val diseaseCategoryStats = rxRecords
            .groupBy { rec ->
                rec.diseaseCategory.ifBlank {
                    drugMap[rec.drugId]?.diseaseCategory?.ifBlank { "其他慢病" } ?: "其他慢病"
                }
            }
            .map { (disease, list) ->
                val topDrugId = list.groupBy { it.drugId }
                    .maxByOrNull { (_, orders) -> orders.sumOf { it.quantity } }
                    ?.key
                DiseaseCategoryStat(
                    diseaseCategory = disease,
                    rxOrderCount = list.size,
                    totalUnits = list.sumOf { it.quantity },
                    totalRevenue = list.sumOf { it.totalAmount },
                    sharePercent = if (rxRecords.isEmpty()) 0.0 else (list.size.toDouble() / totalRxCount) * 100.0,
                    topDrugName = topDrugId?.let { drugMap[it]?.name }.orEmpty()
                )
            }
            .sortedWith(
                compareByDescending<DiseaseCategoryStat> { it.rxOrderCount }
                    .thenByDescending { it.totalRevenue }
            )

        // 7. Social Security / Medical Insurance Breakdown
        val insuranceTypeStats = customers
            .groupBy { it.insuranceType.ifBlank { "自费" } }
            .map { (insType, custList) ->
                val ids = custList.map { it.id }.toSet()
                val relatedOrders = records.filter { it.customerId in ids }
                InsuranceTypeStat(
                    insuranceType = insType,
                    customerCount = custList.size,
                    totalInsurancePaid = relatedOrders.sumOf { it.insurancePaidAmount },
                    totalOrderAmount = relatedOrders.sumOf { it.totalAmount }
                )
            }
            .sortedByDescending { it.customerCount }

        // 8. Store Overview Totals
        val totalRevenue = records.sumOf { it.totalAmount }
        val totalInsurancePaid = records.sumOf { it.insurancePaidAmount }
        val totalSelfPaid = records.sumOf { it.selfPaidAmount }
        val purchasingCustomers = customerMetrics.count { it.totalOrders > 0 }
        val repeatCustomers = customerMetrics.count { it.totalOrders >= 2 }
        val storeRepurchaseRate = if (purchasingCustomers > 0) {
            (repeatCustomers.toDouble() / purchasingCustomers.toDouble()) * 100.0
        } else {
            0.0
        }
        val insurancePayRatio = if (totalRevenue > 0.0) {
            (totalInsurancePaid / totalRevenue) * 100.0
        } else {
            0.0
        }

        val enrichedPurchases = records.map { rec ->
            val cust = customerMap[rec.customerId]
            val drug = drugMap[rec.drugId]
            EnrichedPurchase(
                record = rec,
                customerName = cust?.name ?: "未知客户",
                customerInsuranceType = cust?.insuranceType ?: "自费",
                drugName = drug?.name ?: "未知药品",
                drugSpec = drug?.specification ?: "",
                isRxDrug = rec.isPrescriptionOrder || (drug?.isPrescription == true)
            )
        }

        return StoreAnalyticsSnapshot(
            totalRevenue = totalRevenue,
            totalOrders = records.size,
            totalUnitsSold = records.sumOf { it.quantity },
            totalCustomers = customers.size,
            purchasingCustomers = purchasingCustomers,
            repeatCustomers = repeatCustomers,
            storeRepurchaseRate = storeRepurchaseRate,
            totalInsurancePaid = totalInsurancePaid,
            totalSelfPaid = totalSelfPaid,
            insurancePayRatio = insurancePayRatio,
            rxOrderCount = rxRecords.size,
            pendingVerifyRxCount = rxRecords.count { !it.pharmacistVerified },
            topRepurchaseCustomer = topRepurchaseCustomer,
            topVolumeDrug = drugMetricsByVolume.firstOrNull { it.totalQuantitySold > 0 },
            topRevenueDrug = drugMetricsByRevenue.firstOrNull { it.totalRevenue > 0.0 },
            monthlyTrend = monthlyTrend,
            monthlyTrend12 = monthlyTrend12,
            customerMetrics = customerMetrics,
            drugMetricsByVolume = drugMetricsByVolume,
            drugMetricsByRevenue = drugMetricsByRevenue,
            drugMetricsByRepurchase = drugMetricsByRepurchase,
            drugMetricsByStock = drugMetricsByStock,
            slowMovingDrugs = slowMovingDrugs,
            nearExpiryDrugs = nearExpiryDrugs,
            nearExpiryStockValue = nearExpiryStockValue,
            chronicChurnAlerts = chronicChurnAlerts,
            aovAnalytics = aovAnalytics,
            totalStockUnits = drugMetrics.sumOf { it.stockQuantity },
            totalStockValue = drugMetrics.sumOf { it.stockValue },
            ageGroupStats = ageGroupStats,
            diseaseCategoryStats = diseaseCategoryStats,
            insuranceTypeStats = insuranceTypeStats,
            enrichedPurchases = enrichedPurchases,
            promotions = promotions,
            promotionOverview = promotionOverview
        )
    }

    private fun computeMonthlyTrend(
        records: List<PurchaseRecordEntity>,
        promotions: List<StorePromotionEntity>,
        monthCount: Int
    ): List<MonthlySalesPoint> {
        val keyFmt = SimpleDateFormat("yyyy-MM", Locale.CHINA)
        val labelFmt = SimpleDateFormat("M月", Locale.CHINA)
        val grouped = records.groupBy { keyFmt.format(Date(it.purchasedAt)) }

        // Map promotions onto all YYYY-MM buckets they span
        val promosByMonth = mutableMapOf<String, MutableList<StorePromotionEntity>>()
        promotions.forEach { promo ->
            val startCal = Calendar.getInstance().apply {
                timeInMillis = promo.startDateMillis
                set(Calendar.DAY_OF_MONTH, 1)
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            val endKey = keyFmt.format(Date(promo.endDateMillis.coerceAtLeast(promo.startDateMillis)))
            var guard = 0
            while (guard < 24) {
                val curKey = keyFmt.format(startCal.time)
                promosByMonth.getOrPut(curKey) { mutableListOf() }.add(promo)
                if (curKey >= endKey) break
                startCal.add(Calendar.MONTH, 1)
                guard++
            }
        }

        val cal = Calendar.getInstance()
        cal.set(Calendar.DAY_OF_MONTH, 1)
        val months = mutableListOf<Pair<String, String>>()
        for (i in (monthCount - 1) downTo 0) {
            val c = cal.clone() as Calendar
            c.add(Calendar.MONTH, -i)
            months.add(keyFmt.format(c.time) to labelFmt.format(c.time))
        }

        return months.map { (key, label) ->
            val list = grouped[key].orEmpty()
            val monthPromos = promosByMonth[key].orEmpty().distinctBy { it.id }
            MonthlySalesPoint(
                yearMonthKey = key,
                label = label,
                revenue = list.sumOf { it.totalAmount },
                orderCount = list.size,
                unitsSold = list.sumOf { it.quantity },
                rxOrderCount = list.count { it.isPrescriptionOrder },
                insurancePaid = list.sumOf { it.insurancePaidAmount },
                promotionCount = monthPromos.size,
                promotionTitles = monthPromos.map { it.title }
            )
        }
    }

    private fun computePromotionOverview(
        records: List<PurchaseRecordEntity>,
        promotions: List<StorePromotionEntity>
    ): PromotionOverview {
        val dayFmt = SimpleDateFormat("yyyy-MM-dd", Locale.CHINA)
        val todayKey = dayFmt.format(Date(System.currentTimeMillis()))

        val recordsByDay = records.groupBy { dayFmt.format(Date(it.purchasedAt)) }
        val todayRecords = recordsByDay[todayKey].orEmpty()
        val todayRevenue = todayRecords.sumOf { it.totalAmount }
        val todayOrders = todayRecords.size

        fun dayKeysForPromo(promo: StorePromotionEntity): Set<String> {
            val start = normalizeDayStart(promo.startDateMillis)
            val end = normalizeDayStart(promo.endDateMillis.coerceAtLeast(promo.startDateMillis))
            val keys = linkedSetOf<String>()
            val c = Calendar.getInstance().apply { timeInMillis = start }
            var guard = 0
            while (c.timeInMillis <= end && guard < 180) {
                keys.add(dayFmt.format(c.time))
                c.add(Calendar.DAY_OF_YEAR, 1)
                guard++
            }
            if (keys.isEmpty()) keys.add(dayFmt.format(Date(start)))
            return keys
        }

        val promoDayMap = promotions.associateWith { dayKeysForPromo(it) }
        val allPromoDayKeys = promoDayMap.values.flatten().toSet()

        val todayActivePromotions = promotions.filter { promo ->
            todayKey in promoDayMap[promo].orEmpty()
        }

        // Baseline: average daily revenue on non-promotion sales days
        val normalSalesDays = recordsByDay.filterKeys { it !in allPromoDayKeys }
        val normalDaysCount = normalSalesDays.size
        val normalTotalRevenue = normalSalesDays.values.sumOf { dayList -> dayList.sumOf { it.totalAmount } }
        val normalDailyAvg = if (normalDaysCount > 0) normalTotalRevenue / normalDaysCount.toDouble() else 0.0

        // Overall promotion sales across unique promo days
        val promoRecords = records.filter { dayFmt.format(Date(it.purchasedAt)) in allPromoDayKeys }
        val promoTotalRevenue = promoRecords.sumOf { it.totalAmount }
        val promoTotalOrders = promoRecords.size
        val promoDaysWithSales = recordsByDay.keys.count { it in allPromoDayKeys }
        val totalPromoDays = allPromoDayKeys.size
        // Compute promo daily average across promo days that have occurred up to today (or total unique promo days)
        val elapsedPromoDays = allPromoDayKeys.count { it <= todayKey }.coerceAtLeast(if (allPromoDayKeys.isNotEmpty()) 1 else 0)
        val effectivePromoDayDenominator = if (promoDaysWithSales > 0) promoDaysWithSales else elapsedPromoDays
        val promoDailyAvg = if (effectivePromoDayDenominator > 0) {
            promoTotalRevenue / effectivePromoDayDenominator.toDouble()
        } else {
            0.0
        }
        val overallLift = if (normalDailyAvg > 0.0 && effectivePromoDayDenominator > 0) {
            ((promoDailyAvg - normalDailyAvg) / normalDailyAvg) * 100.0
        } else {
            null
        }

        val stats = promotions
            .sortedByDescending { it.startDateMillis }
            .map { promo ->
                val keys = promoDayMap[promo].orEmpty()
                val matched = keys.flatMap { k -> recordsByDay[k].orEmpty() }
                val rev = matched.sumOf { it.totalAmount }
                val daysWithSales = keys.count { k -> !recordsByDay[k].isNullOrEmpty() }
                val duration = keys.size.coerceAtLeast(1)
                val activeDaysDenom = if (daysWithSales > 0) daysWithSales else duration
                val dailyAvg = rev / activeDaysDenom.toDouble()
                val lift = if (normalDailyAvg > 0.0) {
                    ((dailyAvg - normalDailyAvg) / normalDailyAvg) * 100.0
                } else {
                    null
                }
                PromotionImpactStat(
                    promotion = promo,
                    durationDays = duration,
                    revenueDuringPromo = rev,
                    ordersDuringPromo = matched.size,
                    unitsDuringPromo = matched.sumOf { it.quantity },
                    dailyAvgRevenue = dailyAvg,
                    baselineDailyRevenue = normalDailyAvg,
                    liftPercent = lift,
                    isActiveToday = todayKey in keys
                )
            }

        return PromotionOverview(
            totalPromotions = promotions.size,
            todayActivePromotions = todayActivePromotions,
            todayRevenue = todayRevenue,
            todayOrders = todayOrders,
            promoDaysWithSales = promoDaysWithSales,
            totalPromoDays = totalPromoDays,
            promoTotalRevenue = promoTotalRevenue,
            promoTotalOrders = promoTotalOrders,
            promoDailyAvgRevenue = promoDailyAvg,
            normalSalesDaysCount = normalDaysCount,
            normalDailyAvgRevenue = normalDailyAvg,
            overallLiftPercent = overallLift,
            promotionStats = stats
        )
    }

    fun normalizeDayStart(timestamp: Long): Long {
        return Calendar.getInstance().apply {
            timeInMillis = timestamp
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    fun normalizeDayEnd(timestamp: Long): Long {
        return Calendar.getInstance().apply {
            timeInMillis = timestamp
            set(Calendar.HOUR_OF_DAY, 23)
            set(Calendar.MINUTE, 59)
            set(Calendar.SECOND, 59)
            set(Calendar.MILLISECOND, 999)
        }.timeInMillis
    }

    private fun computeChronicChurnAlerts(
        customerMetrics: List<CustomerMetrics>,
        recordsByCustomer: Map<Long, List<PurchaseRecordEntity>>,
        drugMap: Map<Long, DrugEntity>,
        nowMs: Long
    ): List<ChronicChurnAlert> {
        val chronicDiseases = setOf("高血压", "糖尿病", "高血脂/冠心病", "骨关节/风湿", "消化系统疾病", "其他慢病")
        val dayMs = 1000L * 60L * 60L * 24L

        return customerMetrics.mapNotNull { cm ->
            val cust = cm.customer
            val custOrders = recordsByCustomer[cust.id].orEmpty().sortedByDescending { it.purchasedAt }
            if (custOrders.isEmpty()) return@mapNotNull null

            val chronicOrders = custOrders.filter { rec ->
                val drug = drugMap[rec.drugId]
                val disease = rec.diseaseCategory.ifBlank { drug?.diseaseCategory.orEmpty() }
                (rec.isPrescriptionOrder || drug?.isPrescription == true) && disease in chronicDiseases
            }
            val isChronicCustomer = cust.chronicCertActive || cust.chronicTags.isNotBlank() || chronicOrders.isNotEmpty()
            if (!isChronicCustomer) return@mapNotNull null

            val referenceOrder = chronicOrders.firstOrNull() ?: custOrders.first()
            val refDrug = drugMap[referenceOrder.drugId]
            val dosageDays = (refDrug?.standardDosageDays ?: 28).coerceIn(7, 90)
            // Expected coverage days capped realistically at 60 days so multi-box buyers are still tracked cleanly
            val expectedCycle = (dosageDays * referenceOrder.quantity.coerceAtLeast(1)).coerceIn(14, 60)
            val daysSince = ((nowMs - referenceOrder.purchasedAt) / dayMs).toInt().coerceAtLeast(0)
            val overdue = daysSince - expectedCycle

            val riskLevel = when {
                overdue >= 15 -> "高危流失"
                overdue >= 1 -> "中度预警"
                overdue >= -7 && daysSince >= 18 -> "即将断药"
                else -> ""
            }
            if (riskLevel.isEmpty()) return@mapNotNull null

            ChronicChurnAlert(
                customer = cust,
                lastDrugId = referenceOrder.drugId,
                lastDrugName = refDrug?.name ?: "慢病常用药",
                lastPurchasedAt = referenceOrder.purchasedAt,
                daysSinceLastPurchase = daysSince,
                expectedCycleDays = expectedCycle,
                overdueDays = overdue,
                riskLevel = riskLevel,
                totalSpend = cm.totalSpend,
                skuRepurchaseRate = cm.skuRepurchaseRate
            )
        }.sortedWith(
            compareByDescending<ChronicChurnAlert> { it.overdueDays }
                .thenByDescending { it.totalSpend }
        )
    }

    private fun computeAovAnalytics(
        records: List<PurchaseRecordEntity>,
        nowMs: Long
    ): AovAnalytics {
        fun buildAovPoint(key: String, label: String, subLabel: String, list: List<PurchaseRecordEntity>): AovPoint {
            val rev = list.sumOf { it.totalAmount }
            val count = list.size
            val aov = if (count > 0) rev / count.toDouble() else 0.0
            val buyers = list.map { it.customerId }.distinct().size
            return AovPoint(
                key = key,
                label = label,
                subLabel = subLabel,
                aov = aov,
                revenue = rev,
                orderCount = count,
                distinctCustomers = buyers
            )
        }

        // Helper: Monday 00:00:00 of the week containing timestamp
        fun weekStartMillis(ts: Long): Long {
            return Calendar.getInstance(Locale.CHINA).apply {
                firstDayOfWeek = Calendar.MONDAY
                timeInMillis = ts
                set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }.timeInMillis
        }

        val shortDayFmt = SimpleDateFormat("M/d", Locale.CHINA)
        val weekKeyFmt = SimpleDateFormat("yyyy-MM-dd", Locale.CHINA)
        val currentWeekStart = weekStartMillis(nowMs)
        val recordsByWeekStart = records.groupBy { weekStartMillis(it.purchasedAt) }

        // 历周客单价：连续近12周（从早到晚）
        val weeklyHistory = (11 downTo 0).map { weeksAgo ->
            val startCal = Calendar.getInstance(Locale.CHINA).apply {
                firstDayOfWeek = Calendar.MONDAY
                timeInMillis = currentWeekStart
                add(Calendar.WEEK_OF_YEAR, -weeksAgo)
            }
            val startMs = startCal.timeInMillis
            val endCal = (startCal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, 6) }
            val label = when (weeksAgo) {
                0 -> "本周"
                1 -> "上周"
                else -> "${shortDayFmt.format(startCal.time)}周"
            }
            val subLabel = "${shortDayFmt.format(startCal.time)}-${shortDayFmt.format(endCal.time)}"
            val matched = recordsByWeekStart[startMs].orEmpty()
            buildAovPoint(weekKeyFmt.format(startCal.time), label, subLabel, matched)
        }

        val thisWeekPoint = weeklyHistory.last()
        val lastWeekPoint = weeklyHistory.getOrNull(weeklyHistory.lastIndex - 1)
        val lastWeekAov = lastWeekPoint?.aov ?: 0.0
        val thisWeekDelta = calcGrowthRate(thisWeekPoint.aov, lastWeekAov)

        // 历月客单价：连续近12个月（从早到晚）
        val monthKeyFmt = SimpleDateFormat("yyyy-MM", Locale.CHINA)
        val monthLabelFmt = SimpleDateFormat("M月", Locale.CHINA)
        val recordsByMonth = records.groupBy { monthKeyFmt.format(Date(it.purchasedAt)) }
        val baseMonthCal = Calendar.getInstance().apply {
            timeInMillis = nowMs
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val monthlyHistory = (11 downTo 0).map { monthsAgo ->
            val c = (baseMonthCal.clone() as Calendar).apply { add(Calendar.MONTH, -monthsAgo) }
            val key = monthKeyFmt.format(c.time)
            val label = if (monthsAgo == 0) "本月" else monthLabelFmt.format(c.time)
            val matched = recordsByMonth[key].orEmpty()
            buildAovPoint(key, label, key, matched)
        }
        val thisMonthPoint = monthlyHistory.last()
        val lastMonthPoint = monthlyHistory.getOrNull(monthlyHistory.lastIndex - 1)
        val lastMonthAov = lastMonthPoint?.aov ?: 0.0
        val thisMonthDelta = calcGrowthRate(thisMonthPoint.aov, lastMonthAov)

        // 历年客单价：覆盖全部有记录年份及近两年（从早到晚）
        val currentYear = Calendar.getInstance().apply { timeInMillis = nowMs }.get(Calendar.YEAR)
        val recordsByYear = records.groupBy { rec ->
            Calendar.getInstance().apply { timeInMillis = rec.purchasedAt }.get(Calendar.YEAR)
        }
        val allYears = (recordsByYear.keys + setOf(currentYear, currentYear - 1)).sorted()
        val yearlyHistory = allYears.map { yr ->
            val matched = recordsByYear[yr].orEmpty()
            buildAovPoint(
                key = yr.toString(),
                label = if (yr == currentYear) "本年(${yr})" else "${yr}年",
                subLabel = "${yr}年全年",
                list = matched
            )
        }
        val thisYearPoint = yearlyHistory.lastOrNull { it.key == currentYear.toString() }
            ?: buildAovPoint(currentYear.toString(), "本年($currentYear)", "${currentYear}年全年", emptyList())
        val lastYearPoint = yearlyHistory.firstOrNull { it.key == (currentYear - 1).toString() }
        val lastYearAov = lastYearPoint?.aov ?: 0.0
        val thisYearDelta = calcGrowthRate(thisYearPoint.aov, lastYearAov)

        return AovAnalytics(
            thisWeek = thisWeekPoint,
            lastWeekAov = lastWeekAov,
            thisWeekDeltaPercent = thisWeekDelta,
            thisMonth = thisMonthPoint,
            lastMonthAov = lastMonthAov,
            thisMonthDeltaPercent = thisMonthDelta,
            thisYear = thisYearPoint,
            lastYearAov = lastYearAov,
            thisYearDeltaPercent = thisYearDelta,
            weeklyHistory = weeklyHistory,
            monthlyHistory = monthlyHistory,
            yearlyHistory = yearlyHistory
        )
    }

    fun availableYears(records: List<PurchaseRecordEntity>): List<Int> {
        val currentYear = Calendar.getInstance().get(Calendar.YEAR)
        val years = mutableSetOf(currentYear, currentYear - 1)
        val cal = Calendar.getInstance()
        records.forEach { rec ->
            cal.timeInMillis = rec.purchasedAt
            years.add(cal.get(Calendar.YEAR))
        }
        return years.sortedDescending()
    }

    fun computeMonthComparison(
        records: List<PurchaseRecordEntity>,
        year: Int,
        month: Int
    ): MonthComparisonReport {
        val current = aggregateMonth(records, year, month)
        val lastYearSameMonth = aggregateMonth(records, year - 1, month)
        val (prevYear, prevMonth) = if (month == 1) (year - 1) to 12 else year to (month - 1)
        val previousMonth = aggregateMonth(records, prevYear, prevMonth)

        return MonthComparisonReport(
            year = year,
            month = month,
            current = current,
            sameMonthYoY = buildComparison("同月比（同比去年${month}月）", current, lastYearSameMonth),
            momComparison = buildComparison("环比（对比${prevYear}年${prevMonth}月）", current, previousMonth)
        )
    }

    fun computeYearComparison(
        records: List<PurchaseRecordEntity>,
        year: Int
    ): YearComparisonReport {
        val current = aggregateYear(records, year)
        val previousYear = aggregateYear(records, year - 1)
        val monthlyBreakdown = (1..12).map { m ->
            val curM = aggregateMonth(records, year, m)
            val baseM = aggregateMonth(records, year - 1, m)
            MonthlyComparisonRow(
                month = m,
                currentRevenue = curM.revenue,
                baselineRevenue = baseM.revenue,
                currentUnits = curM.unitsSold,
                baselineUnits = baseM.unitsSold,
                ratePercent = calcGrowthRate(curM.revenue, baseM.revenue)
            )
        }
        return YearComparisonReport(
            year = year,
            current = current,
            yoyComparison = buildComparison("同年比（对比${year - 1}年全年）", current, previousYear),
            monthlyBreakdown = monthlyBreakdown
        )
    }

    private fun aggregateMonth(records: List<PurchaseRecordEntity>, year: Int, month: Int): PeriodStats {
        val cal = Calendar.getInstance()
        val matched = records.filter { rec ->
            cal.timeInMillis = rec.purchasedAt
            cal.get(Calendar.YEAR) == year && (cal.get(Calendar.MONTH) + 1) == month
        }
        return PeriodStats(
            label = "${year}年${month}月",
            revenue = matched.sumOf { it.totalAmount },
            orderCount = matched.size,
            unitsSold = matched.sumOf { it.quantity },
            insurancePaid = matched.sumOf { it.insurancePaidAmount },
            rxOrderCount = matched.count { it.isPrescriptionOrder }
        )
    }

    private fun aggregateYear(records: List<PurchaseRecordEntity>, year: Int): PeriodStats {
        val cal = Calendar.getInstance()
        val matched = records.filter { rec ->
            cal.timeInMillis = rec.purchasedAt
            cal.get(Calendar.YEAR) == year
        }
        return PeriodStats(
            label = "${year}年",
            revenue = matched.sumOf { it.totalAmount },
            orderCount = matched.size,
            unitsSold = matched.sumOf { it.quantity },
            insurancePaid = matched.sumOf { it.insurancePaidAmount },
            rxOrderCount = matched.count { it.isPrescriptionOrder }
        )
    }

    private fun buildComparison(
        title: String,
        current: PeriodStats,
        baseline: PeriodStats
    ): ComparisonMetric {
        return ComparisonMetric(
            title = title,
            current = current,
            baseline = baseline,
            revenueDelta = current.revenue - baseline.revenue,
            revenueRatePercent = calcGrowthRate(current.revenue, baseline.revenue),
            orderDelta = current.orderCount - baseline.orderCount,
            orderRatePercent = calcGrowthRate(current.orderCount.toDouble(), baseline.orderCount.toDouble()),
            unitsDelta = current.unitsSold - baseline.unitsSold,
            unitsRatePercent = calcGrowthRate(current.unitsSold.toDouble(), baseline.unitsSold.toDouble())
        )
    }

    private fun calcGrowthRate(current: Double, baseline: Double): Double? {
        if (baseline <= 0.0) return null
        return ((current - baseline) / baseline) * 100.0
    }
}
