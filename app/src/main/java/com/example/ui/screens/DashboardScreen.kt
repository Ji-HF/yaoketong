package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForwardIos
import androidx.compose.material.icons.rounded.Elderly
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MedicalInformation
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.StorePromotionEntity
import com.example.domain.StoreAnalyticsSnapshot
import com.example.ui.DrugSortMode
import com.example.ui.components.AovAnalyticsCard
import com.example.ui.components.ChronicChurnWarningCard
import com.example.ui.components.EmptyLedgerState
import com.example.ui.components.GmailCircleAvatar
import com.example.ui.components.GmailLabelChip
import com.example.ui.components.HorizontalStatBar
import com.example.ui.components.NearExpiryWarningCard
import com.example.ui.components.PeriodComparisonCard
import com.example.ui.components.RankMedalAvatar
import com.example.ui.components.RepurchaseRingGauge
import com.example.ui.components.SalesTrendCanvasChart
import com.example.ui.components.StorePromotionCard
import com.example.ui.components.formatCurrency
import com.example.ui.components.formatPercent
import com.example.ui.theme.InsuranceBadgeBg
import com.example.ui.theme.InsuranceBadgeText
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.OtcBadgeBg
import com.example.ui.theme.OtcBadgeText
import com.example.ui.theme.RxBadgeBg
import com.example.ui.theme.RxBadgeText
import com.example.ui.theme.StarGold

@Composable
fun DashboardScreen(
    snapshot: StoreAnalyticsSnapshot,
    onOpenCustomerDetail: (Long) -> Unit,
    onOpenDrugDetail: (Long) -> Unit,
    onOpenAllRankings: (DrugSortMode) -> Unit,
    onOpenSlowMoving: () -> Unit,
    onOpenNearExpiry: () -> Unit,
    onOpenChronicChurn: () -> Unit,
    onQuickMarkTodayPromo: () -> Unit,
    onAddPromotion: () -> Unit,
    onEditPromotion: (StorePromotionEntity) -> Unit,
    onDeletePromotion: (StorePromotionEntity) -> Unit,
    onLoadDemo: () -> Unit,
    onAddPurchase: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (snapshot.isEmpty) {
        LazyColumn(
            modifier = modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 96.dp)
        ) {
            item {
                EmptyLedgerState(
                    title = "暂无门店经营数据",
                    subtitle = "加载演示数据即可查看门店销售趋势、复购冠军客户与对应药品金额、单品双榜、客户年龄段及处方药疾病分布。",
                    onLoadDemo = onLoadDemo,
                    onCreatePrimary = onAddPurchase,
                    primaryActionLabel = "新建首笔采购记录"
                )
            }
        }
        return
    }

    var leaderboardTab by remember { mutableIntStateOf(0) } // 0 = 销量榜, 1 = 销售额榜
    var trendRangeMonths by remember { mutableIntStateOf(12) } // 12 = 近12个月, 6 = 近6个月

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Editorial Hero Overview Banner
        item(key = "hero_overview") {
            StoreHeroCard(snapshot = snapshot)
        }

        // 2. Top Repurchase Customer Spotlight (复购率最高客户 + 对应药品 + 金额)
        item(key = "top_repurchase_customer") {
            TopRepurchaseCustomerCard(
                snapshot = snapshot,
                onClickCustomer = onOpenCustomerDetail,
                onClickDrug = onOpenDrugDetail
            )
        }

        // 3. Top Selling Drug Spotlight (门店销量最高药品)
        item(key = "top_selling_drug") {
            TopSellingDrugCard(
                snapshot = snapshot,
                onClickDrug = onOpenDrugDetail
            )
        }

        // 4. Store-Wide Sales Trend Chart (近12个月 / 近6个月 门店销售趋势)
        item(key = "store_sales_trend") {
            val activePoints = if (trendRangeMonths == 12) snapshot.monthlyTrend12 else snapshot.monthlyTrend
            val periodRevenue = activePoints.sumOf { it.revenue }
            val periodOrders = activePoints.sumOf { it.orderCount }
            AnalyticsSectionCard(
                title = "门店销售趋势（近${trendRangeMonths}个月）",
                subtitle = "折线为月销售额，柱状为月订单量，点击月份查看明细",
                icon = Icons.Rounded.TrendingUp
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = trendRangeMonths == 12,
                            onClick = { trendRangeMonths = 12 },
                            label = { Text("近12个月") },
                            modifier = Modifier.testTag("trend_range_12m_chip")
                        )
                        FilterChip(
                            selected = trendRangeMonths == 6,
                            onClick = { trendRangeMonths = 6 },
                            label = { Text("近6个月") },
                            modifier = Modifier.testTag("trend_range_6m_chip")
                        )
                    }
                    Text(
                        text = "${formatCurrency(periodRevenue)} · ${periodOrders}单",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                SalesTrendCanvasChart(points = activePoints)
            }
        }

        // 4A. Full-Horizon AOV Analytics (本周/本月/本年客单价 & 历周/历月/历年客单价)
        item(key = "aov_analytics") {
            AovAnalyticsCard(aov = snapshot.aovAnalytics)
        }

        // 4B. Store Promotions Log & Sales Lift Effectiveness (门店活动记录与增效分析)
        item(key = "store_promotions") {
            StorePromotionCard(
                overview = snapshot.promotionOverview,
                onQuickMarkToday = onQuickMarkTodayPromo,
                onCancelTodayPromotion = onDeletePromotion,
                onAddPromotion = onAddPromotion,
                onEditPromotion = onEditPromotion,
                onDeletePromotion = onDeletePromotion
            )
        }

        // 4C. Period Comparison: 同月比 / 环比 / 同年比 (可指定某年某月或指定某年)
        item(key = "period_comparison") {
            val rawRecords = remember(snapshot.enrichedPurchases) {
                snapshot.enrichedPurchases.map { it.record }
            }
            PeriodComparisonCard(records = rawRecords)
        }

        // 4D. Near-Expiry Drug Warning (近效期预警)
        item(key = "near_expiry_warning") {
            NearExpiryWarningCard(
                nearExpiryDrugs = snapshot.nearExpiryDrugs,
                nearExpiryStockValue = snapshot.nearExpiryStockValue,
                onClickDrug = onOpenDrugDetail,
                onViewAllNearExpiry = onOpenNearExpiry
            )
        }

        // 4E. Chronic Disease Customer Churn Warning (慢病流失预警)
        item(key = "chronic_churn_warning") {
            ChronicChurnWarningCard(
                alerts = snapshot.chronicChurnAlerts,
                onClickCustomer = onOpenCustomerDetail,
                onViewAllChurn = onOpenChronicChurn
            )
        }

        // 5. Dual Leaderboards: 单品销量排行榜 & 单品销售金额排行榜
        item(key = "dual_leaderboards") {
            AnalyticsSectionCard(
                title = if (leaderboardTab == 0) "单品销售排行榜（按销量）" else "单品销售金额排行榜（按营收）",
                subtitle = "点击药品查看该单品复购率与购药客户清单",
                icon = Icons.Rounded.LocalFireDepartment,
                trailingText = "全部排行 ›",
                onTrailingClick = {
                    onOpenAllRankings(
                        if (leaderboardTab == 0) DrugSortMode.VOLUME else DrugSortMode.REVENUE
                    )
                }
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = leaderboardTab == 0,
                        onClick = { leaderboardTab = 0 },
                        label = { Text("销量榜（盒）") },
                        modifier = Modifier.testTag("dashboard_rank_volume_chip")
                    )
                    FilterChip(
                        selected = leaderboardTab == 1,
                        onClick = { leaderboardTab = 1 },
                        label = { Text("销售额榜（¥）") },
                        modifier = Modifier.testTag("dashboard_rank_revenue_chip")
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))

                val rankedList = if (leaderboardTab == 0) {
                    snapshot.drugMetricsByVolume.take(5)
                } else {
                    snapshot.drugMetricsByRevenue.take(5)
                }
                val maxVal = if (leaderboardTab == 0) {
                    (rankedList.maxOfOrNull { it.totalQuantitySold } ?: 1).coerceAtLeast(1).toFloat()
                } else {
                    (rankedList.maxOfOrNull { it.totalRevenue } ?: 1.0).coerceAtLeast(1.0).toFloat()
                }

                rankedList.forEachIndexed { idx, dm ->
                    val ratio = if (leaderboardTab == 0) {
                        dm.totalQuantitySold / maxVal
                    } else {
                        dm.totalRevenue.toFloat() / maxVal
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onOpenDrugDetail(dm.drug.id) }
                            .padding(vertical = 8.dp)
                            .testTag("dashboard_rank_drug_${dm.drug.id}"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RankMedalAvatar(rank = idx + 1, size = 34.dp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = dm.drug.name,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (leaderboardTab == 0) "${dm.totalQuantitySold} 盒" else formatCurrency(dm.totalRevenue),
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = if (leaderboardTab == 0) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.secondary
                                    }
                                )
                            }
                            Spacer(modifier = Modifier.height(5.dp))
                            HorizontalStatBar(
                                fraction = ratio,
                                color = if (leaderboardTab == 0) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.secondary
                                }
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "${if (dm.drug.isPrescription) "Rx处方药" else "OTC"} · ${dm.drug.diseaseCategory}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "单品复购率 ${formatPercent(dm.drugRepurchaseRate)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = OtcBadgeText
                                )
                            }
                        }
                    }
                    if (idx < rankedList.lastIndex) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                    }
                }
            }
        }

        // 5B. Slow-Moving Drugs Alert (滞销药品预警)
        item(key = "slow_moving_drugs") {
            val slowList = snapshot.slowMovingDrugs
            val slowCapital = slowList.sumOf { it.stockValue }
            AnalyticsSectionCard(
                title = "滞销药品预警（${slowList.size}款）",
                subtitle = if (slowList.isNotEmpty()) {
                    "长期未动销或近60天低销量药品 · 占用资金 ${formatCurrency(slowCapital)}"
                } else {
                    "当前在库药品均保持良好动销，无滞销积压风险"
                },
                icon = Icons.Rounded.WarningAmber,
                trailingText = if (slowList.isNotEmpty()) "全部滞销 ›" else null,
                onTrailingClick = if (slowList.isNotEmpty()) onOpenSlowMoving else null
            ) {
                if (slowList.isEmpty()) {
                    Text(
                        text = "所有有库存药品在近60天内均动销正常。",
                        style = MaterialTheme.typography.bodyMedium,
                        color = OtcBadgeText
                    )
                } else {
                    slowList.take(5).forEachIndexed { idx, dm ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onOpenDrugDetail(dm.drug.id) }
                                .padding(vertical = 8.dp)
                                .testTag("dashboard_slow_drug_${dm.drug.id}"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = dm.drug.name,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    GmailLabelChip(
                                        text = "滞销",
                                        containerColor = RxBadgeBg,
                                        contentColor = RxBadgeText
                                    )
                                }
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = "${dm.slowMovingReason} · 近60天售 ${dm.salesLast60Days}盒",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = RxBadgeText
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "${dm.stockQuantity} 盒",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "货值 ${formatCurrency(dm.stockValue)}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        if (idx < slowList.take(5).lastIndex) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                        }
                    }
                }
            }
        }

        // 5C. Drug Inventory Ranking (药品库存排名)
        item(key = "drug_inventory_ranking") {
            val stockList = snapshot.drugMetricsByStock.take(5)
            val maxStock = (stockList.maxOfOrNull { it.stockQuantity } ?: 1).coerceAtLeast(1).toFloat()
            AnalyticsSectionCard(
                title = "药品库存排名（Top 5）",
                subtitle = "门店总库存 ${snapshot.totalStockUnits}盒 · 库存总货值 ${formatCurrency(snapshot.totalStockValue)}",
                icon = Icons.Rounded.Inventory2,
                trailingText = "完整库存榜 ›",
                onTrailingClick = { onOpenAllRankings(DrugSortMode.STOCK) }
            ) {
                stockList.forEachIndexed { idx, dm ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onOpenDrugDetail(dm.drug.id) }
                            .padding(vertical = 8.dp)
                            .testTag("dashboard_stock_drug_${dm.drug.id}"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RankMedalAvatar(rank = idx + 1, size = 34.dp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = dm.drug.name,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "${dm.stockQuantity} 盒",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = if (dm.isSlowMoving) RxBadgeText else MaterialTheme.colorScheme.primary
                                )
                            }
                            Spacer(modifier = Modifier.height(5.dp))
                            HorizontalStatBar(
                                fraction = dm.stockQuantity / maxStock,
                                color = if (dm.isSlowMoving) RxBadgeText else MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "库存货值 ${formatCurrency(dm.stockValue)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = if (dm.isSlowMoving) "⚠ ${dm.slowMovingReason}" else "动销正常 · 近60天售${dm.salesLast60Days}盒",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (dm.isSlowMoving) RxBadgeText else OtcBadgeText
                                )
                            }
                        }
                    }
                    if (idx < stockList.lastIndex) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                    }
                }
            }
        }

        // 6. Customer Age Group Distribution (客户的年龄段)
        item(key = "customer_age_groups") {
            AnalyticsSectionCard(
                title = "客户年龄段分布",
                subtitle = "按客户年龄结构统计人数占比、消费总额与平均复购率",
                icon = Icons.Rounded.Elderly
            ) {
                val maxAgeCount = (snapshot.ageGroupStats.maxOfOrNull { it.customerCount } ?: 1).coerceAtLeast(1)
                snapshot.ageGroupStats.forEach { ag ->
                    Column(modifier = Modifier.padding(vertical = 6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = ag.label,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${ag.customerCount}人 (${formatPercent(ag.sharePercent)}) · ${formatCurrency(ag.totalSpend)}",
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.height(5.dp))
                        HorizontalStatBar(
                            fraction = ag.customerCount.toFloat() / maxAgeCount.toFloat(),
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                }
            }
        }

        // 7. Prescription Drug Disease Categories (处方药对应的疾病种类)
        item(key = "rx_disease_categories") {
            AnalyticsSectionCard(
                title = "处方药对应疾病种类分布",
                subtitle = "基于处方药采购记录统计各适应症/疾病占比与核心代表用药",
                icon = Icons.Rounded.MedicalInformation
            ) {
                if (snapshot.diseaseCategoryStats.isEmpty()) {
                    Text(
                        text = "暂无处方药采购记录",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    val maxRx = (snapshot.diseaseCategoryStats.maxOfOrNull { it.rxOrderCount } ?: 1).coerceAtLeast(1)
                    snapshot.diseaseCategoryStats.forEach { ds ->
                        Column(modifier = Modifier.padding(vertical = 6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    GmailLabelChip(
                                        text = ds.diseaseCategory,
                                        containerColor = RxBadgeBg,
                                        contentColor = RxBadgeText
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "${ds.rxOrderCount}单 (${formatPercent(ds.sharePercent)})",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontFamily = JetBrainsMonoFontFamily
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Text(
                                    text = formatCurrency(ds.totalRevenue),
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Spacer(modifier = Modifier.height(5.dp))
                            HorizontalStatBar(
                                fraction = ds.rxOrderCount.toFloat() / maxRx.toFloat(),
                                color = RxBadgeText.copy(alpha = 0.85f)
                            )
                            if (ds.topDrugName.isNotBlank()) {
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = "主开处方药：${ds.topDrugName} · 累计 ${ds.totalUnits} 盒",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        // 8. Social Security / Medical Insurance Breakdown (社保信息统计)
        item(key = "social_security_summary") {
            AnalyticsSectionCard(
                title = "社保 / 医保结算结构",
                subtitle = "医保统筹/个账与自费支付比例及参保客户分布",
                icon = Icons.Rounded.HealthAndSafety
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "医保累计支付",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = formatCurrency(snapshot.totalInsurancePaid),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = InsuranceBadgeText
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "自费累计支付",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = formatCurrency(snapshot.totalSelfPaid),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                HorizontalStatBar(
                    fraction = (snapshot.insurancePayRatio / 100.0).toFloat(),
                    color = InsuranceBadgeText,
                    height = 10.dp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "医保支付占比 ${formatPercent(snapshot.insurancePayRatio)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = InsuranceBadgeText
                )
                Spacer(modifier = Modifier.height(10.dp))
                snapshot.insuranceTypeStats.forEach { st ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        GmailLabelChip(
                            text = st.insuranceType,
                            containerColor = InsuranceBadgeBg,
                            contentColor = InsuranceBadgeText
                        )
                        Text(
                            text = "${st.customerCount}位客户 · 医保结算 ${formatCurrency(st.totalInsurancePaid)}",
                            style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(80.dp)) }
    }
}

@Composable
private fun StoreHeroCard(snapshot: StoreAnalyticsSnapshot) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_pharmacy_hero_1798601399476)
    } else {
        null
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(16f / 9f)
            .clip(RoundedCornerShape(22.dp))
    ) {
        AsyncImage(
            model = R.drawable.img_pharmacy_hero_1798601399476,
            contentDescription = stringResource(R.string.cd_hero_banner),
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            Color(0xE6083E34),
                            Color(0xB80B5B4C),
                            Color(0x400B5B4C)
                        )
                    )
                )
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(18.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color.White.copy(alpha = 0.18f)
                ) {
                    Text(
                        text = "药客通 · 门店经营总览",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Text(
                    text = "${snapshot.totalCustomers}位客户 · ${snapshot.totalOrders}笔采购",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.9f)
                )
            }

            Column {
                Text(
                    text = "累计销售额",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White.copy(alpha = 0.82f)
                )
                Text(
                    text = formatCurrency(snapshot.totalRevenue),
                    style = MaterialTheme.typography.displaySmall.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = Color.White
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                HeroMiniMetric("门店复购率", formatPercent(snapshot.storeRepurchaseRate))
                HeroMiniMetric("医保占比", formatPercent(snapshot.insurancePayRatio))
                HeroMiniMetric("处方单数", "${snapshot.rxOrderCount}单")
                HeroMiniMetric("总销量", "${snapshot.totalUnitsSold}盒")
            }
        }
    }
}

@Composable
private fun HeroMiniMetric(label: String, value: String) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.78f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.copy(
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold
            ),
            color = Color.White
        )
    }
}

@Composable
private fun TopRepurchaseCustomerCard(
    snapshot: StoreAnalyticsSnapshot,
    onClickCustomer: (Long) -> Unit,
    onClickDrug: (Long) -> Unit
) {
    val top = snapshot.topRepurchaseCustomer ?: return
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("top_repurchase_customer_card")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onClickCustomer(top.customer.id) },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.EmojiEvents,
                        contentDescription = null,
                        tint = StarGold,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "门店复购率最高客户",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForwardIos,
                    contentDescription = "查看客户详情",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(14.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onClickCustomer(top.customer.id) },
                verticalAlignment = Alignment.CenterVertically
            ) {
                GmailCircleAvatar(text = top.customer.name, seed = "${top.customer.id}_${top.customer.name}", size = 46.dp)
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = top.customer.name,
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        GmailLabelChip(
                            text = top.customer.insuranceType,
                            containerColor = InsuranceBadgeBg,
                            contentColor = InsuranceBadgeText
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${top.customer.age}岁 · 累计消费 ${formatCurrency(top.totalSpend)}（${top.totalOrders}单）",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "复购品种 ${top.repurchasedDrugCount}/${top.distinctDrugCount} · 医保支付 ${formatCurrency(top.insurancePaidTotal)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                RepurchaseRingGauge(
                    percent = top.skuRepurchaseRate,
                    label = "复购率",
                    size = 72.dp
                )
            }

            if (top.drugBreakdowns.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "对应复购药品与采购金额",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))
                top.drugBreakdowns.forEach { dStat ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 3.dp)
                            .clickable { onClickDrug(dStat.drugId) }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = dStat.drugName,
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    GmailLabelChip(
                                        text = if (dStat.isPrescription) "Rx" else "OTC",
                                        containerColor = if (dStat.isPrescription) RxBadgeBg else OtcBadgeBg,
                                        contentColor = if (dStat.isPrescription) RxBadgeText else OtcBadgeText
                                    )
                                }
                                Text(
                                    text = "购买 ${dStat.purchaseCount}次 · 共${dStat.totalQuantity}盒",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = formatCurrency(dStat.totalSpend),
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TopSellingDrugCard(
    snapshot: StoreAnalyticsSnapshot,
    onClickDrug: (Long) -> Unit
) {
    val topDrug = snapshot.topVolumeDrug ?: return
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClickDrug(topDrug.drug.id) }
            .testTag("top_selling_drug_card")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RankMedalAvatar(rank = 1, size = 46.dp)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "门店销量最高药品",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = topDrug.drug.name,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GmailLabelChip(
                        text = "累计 ${topDrug.totalQuantitySold} 盒",
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                    GmailLabelChip(
                        text = "销售额 ${formatCurrency(topDrug.totalRevenue)}",
                        containerColor = InsuranceBadgeBg,
                        contentColor = InsuranceBadgeText
                    )
                    GmailLabelChip(
                        text = "复购 ${formatPercent(topDrug.drugRepurchaseRate)}",
                        containerColor = OtcBadgeBg,
                        contentColor = OtcBadgeText
                    )
                }
            }
        }
    }
}

@Composable
private fun AnalyticsSectionCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    trailingText: String? = null,
    onTrailingClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                if (trailingText != null && onTrailingClick != null) {
                    Text(
                        text = trailingText,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .clickable(onClick = onTrailingClick)
                            .padding(horizontal = 4.dp, vertical = 6.dp)
                    )
                }
            }
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 2.dp, bottom = 12.dp)
            )
            content()
        }
    }
}
