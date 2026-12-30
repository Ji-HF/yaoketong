package com.example.domain

import com.example.data.local.CustomerEntity
import com.example.data.local.DrugEntity
import com.example.data.local.PurchaseRecordEntity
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
    val buyerBreakdowns: List<DrugBuyerStat>
)

data class MonthlySalesPoint(
    val yearMonthKey: String,
    val label: String,
    val revenue: Double,
    val orderCount: Int,
    val unitsSold: Int,
    val rxOrderCount: Int,
    val insurancePaid: Double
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
    val totalStockUnits: Int = 0,
    val totalStockValue: Double = 0.0,
    val ageGroupStats: List<AgeGroupStat> = emptyList(),
    val diseaseCategoryStats: List<DiseaseCategoryStat> = emptyList(),
    val insuranceTypeStats: List<InsuranceTypeStat> = emptyList(),
    val enrichedPurchases: List<EnrichedPurchase> = emptyList()
) {
    val isEmpty: Boolean get() = totalCustomers == 0 && drugMetricsByVolume.isEmpty() && totalOrders == 0
}

object PharmacyAnalytics {

    fun compute(
        customers: List<CustomerEntity>,
        drugs: List<DrugEntity>,
        records: List<PurchaseRecordEntity>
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

        // 4. Store-Wide Sales Trend (Last 6 Months & Last 12 Months)
        val monthlyTrend = computeMonthlyTrend(records, monthCount = 6)
        val monthlyTrend12 = computeMonthlyTrend(records, monthCount = 12)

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
            totalStockUnits = drugMetrics.sumOf { it.stockQuantity },
            totalStockValue = drugMetrics.sumOf { it.stockValue },
            ageGroupStats = ageGroupStats,
            diseaseCategoryStats = diseaseCategoryStats,
            insuranceTypeStats = insuranceTypeStats,
            enrichedPurchases = enrichedPurchases
        )
    }

    private fun computeMonthlyTrend(
        records: List<PurchaseRecordEntity>,
        monthCount: Int
    ): List<MonthlySalesPoint> {
        val keyFmt = SimpleDateFormat("yyyy-MM", Locale.CHINA)
        val labelFmt = SimpleDateFormat("M月", Locale.CHINA)
        val grouped = records.groupBy { keyFmt.format(Date(it.purchasedAt)) }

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
            MonthlySalesPoint(
                yearMonthKey = key,
                label = label,
                revenue = list.sumOf { it.totalAmount },
                orderCount = list.size,
                unitsSold = list.sumOf { it.quantity },
                rxOrderCount = list.count { it.isPrescriptionOrder },
                insurancePaid = list.sumOf { it.insurancePaidAmount }
            )
        }
    }
}
