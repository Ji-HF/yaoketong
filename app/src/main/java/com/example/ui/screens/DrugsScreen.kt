package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.DrugMetrics
import com.example.domain.StoreAnalyticsSnapshot
import com.example.ui.DrugSortMode
import com.example.ui.DrugTypeFilter
import com.example.ui.components.EmptyLedgerState
import com.example.ui.components.GmailLabelChip
import com.example.ui.components.HorizontalStatBar
import com.example.ui.components.RankMedalAvatar
import com.example.ui.components.formatCurrency
import com.example.ui.components.formatPercent
import com.example.ui.theme.InsuranceBadgeBg
import com.example.ui.theme.InsuranceBadgeText
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.OtcBadgeBg
import com.example.ui.theme.OtcBadgeText
import com.example.ui.theme.RxBadgeBg
import com.example.ui.theme.RxBadgeText

@Composable
fun DrugsScreen(
    snapshot: StoreAnalyticsSnapshot,
    searchQuery: String,
    sortMode: DrugSortMode,
    typeFilter: DrugTypeFilter,
    onSortModeChange: (DrugSortMode) -> Unit,
    onTypeFilterChange: (DrugTypeFilter) -> Unit,
    onDrugClick: (Long) -> Unit,
    onLoadDemo: () -> Unit,
    onAddDrugClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val baseList = when (sortMode) {
        DrugSortMode.VOLUME -> snapshot.drugMetricsByVolume
        DrugSortMode.REVENUE -> snapshot.drugMetricsByRevenue
        DrugSortMode.REPURCHASE -> snapshot.drugMetricsByRepurchase
        DrugSortMode.STOCK -> snapshot.drugMetricsByStock
    }

    val q = searchQuery.trim().lowercase()
    val filtered = baseList.filter { dm ->
        val d = dm.drug
        val matchesType = when (typeFilter) {
            DrugTypeFilter.ALL -> true
            DrugTypeFilter.NEAR_EXPIRY -> dm.isNearExpiry
            DrugTypeFilter.SLOW_MOVING -> dm.isSlowMoving
            DrugTypeFilter.RX -> d.isPrescription
            DrugTypeFilter.OTC -> !d.isPrescription
            DrugTypeFilter.INSURED -> d.medicalInsuranceCovered
        }
        val matchesQ = q.isEmpty() ||
            d.name.lowercase().contains(q) ||
            d.specification.lowercase().contains(q) ||
            d.category.lowercase().contains(q) ||
            d.diseaseCategory.lowercase().contains(q) ||
            d.manufacturer.lowercase().contains(q)
        matchesType && matchesQ
    }

    val maxMetric = when (sortMode) {
        DrugSortMode.VOLUME -> (filtered.maxOfOrNull { it.totalQuantitySold } ?: 1).coerceAtLeast(1).toFloat()
        DrugSortMode.REVENUE -> (filtered.maxOfOrNull { it.totalRevenue } ?: 1.0).coerceAtLeast(1.0).toFloat()
        DrugSortMode.REPURCHASE -> 100f
        DrugSortMode.STOCK -> (filtered.maxOfOrNull { it.stockQuantity } ?: 1).coerceAtLeast(1).toFloat()
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 96.dp)
    ) {
        // Sort Mode Chips (销量榜 / 销售额榜 / 药品复购率榜)
        item(key = "drug_sort_chips") {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(DrugSortMode.entries) { mode ->
                    FilterChip(
                        selected = sortMode == mode,
                        onClick = { onSortModeChange(mode) },
                        label = { Text(mode.label) },
                        modifier = Modifier.testTag("drug_sort_${mode.name.lowercase()}")
                    )
                }
            }
        }

        // Type Filter Chips
        item(key = "drug_type_chips") {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(DrugTypeFilter.entries) { filter ->
                    val suffix = when {
                        filter == DrugTypeFilter.NEAR_EXPIRY && snapshot.nearExpiryDrugs.isNotEmpty() ->
                            " (${snapshot.nearExpiryDrugs.size})"
                        filter == DrugTypeFilter.SLOW_MOVING && snapshot.slowMovingDrugs.isNotEmpty() ->
                            " (${snapshot.slowMovingDrugs.size})"
                        else -> ""
                    }
                    FilterChip(
                        selected = typeFilter == filter,
                        onClick = { onTypeFilterChange(filter) },
                        label = { Text("${filter.label}$suffix") },
                        modifier = Modifier.testTag("drug_filter_${filter.name.lowercase()}")
                    )
                }
            }
        }

        if (snapshot.isEmpty) {
            item(key = "empty_drugs") {
                EmptyLedgerState(
                    title = "药品目录与排行榜为空",
                    subtitle = "添加常用药品与采购记录后，系统自动计算单品销量榜、单品销售额榜及每款药品的复购率。",
                    onLoadDemo = onLoadDemo,
                    onCreatePrimary = onAddDrugClick,
                    primaryActionLabel = "手动新增药品"
                )
            }
            return@LazyColumn
        }

        item(key = "drug_header") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${sortMode.label}（共${filtered.size}款药品）",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "点击查看单品复购明细",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        itemsIndexed(filtered, key = { _, item -> item.drug.id }) { idx, dm ->
            val ratio = when (sortMode) {
                DrugSortMode.VOLUME -> dm.totalQuantitySold / maxMetric
                DrugSortMode.REVENUE -> dm.totalRevenue.toFloat() / maxMetric
                DrugSortMode.REPURCHASE -> (dm.drugRepurchaseRate / 100.0).toFloat()
                DrugSortMode.STOCK -> dm.stockQuantity / maxMetric
            }
            GmailDrugRankRow(
                rank = idx + 1,
                metrics = dm,
                sortMode = sortMode,
                progressFraction = ratio,
                onClick = { onDrugClick(dm.drug.id) }
            )
            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
                modifier = Modifier.padding(start = 70.dp)
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun GmailDrugRankRow(
    rank: Int,
    metrics: DrugMetrics,
    sortMode: DrugSortMode,
    progressFraction: Float,
    onClick: () -> Unit
) {
    val d = metrics.drug
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .testTag("drug_row_${d.id}"),
        verticalAlignment = Alignment.Top
    ) {
        RankMedalAvatar(rank = rank, size = 40.dp, modifier = Modifier.padding(top = 2.dp))
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = d.name,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                val headlineMetric = when (sortMode) {
                    DrugSortMode.VOLUME -> "${metrics.totalQuantitySold} 盒"
                    DrugSortMode.REVENUE -> formatCurrency(metrics.totalRevenue)
                    DrugSortMode.REPURCHASE -> formatPercent(metrics.drugRepurchaseRate)
                    DrugSortMode.STOCK -> "库存 ${metrics.stockQuantity} 盒"
                }
                Text(
                    text = headlineMetric,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = if (sortMode == DrugSortMode.STOCK && metrics.isSlowMoving) {
                        RxBadgeText
                    } else {
                        MaterialTheme.colorScheme.primary
                    }
                )
            }

            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "${d.specification} · 库存 ${metrics.stockQuantity}盒(${formatCurrency(metrics.stockValue)}) · 销量 ${metrics.totalQuantitySold}盒",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(6.dp))
            HorizontalStatBar(
                fraction = progressFraction,
                color = when (sortMode) {
                    DrugSortMode.VOLUME -> MaterialTheme.colorScheme.primary
                    DrugSortMode.REVENUE -> MaterialTheme.colorScheme.secondary
                    DrugSortMode.REPURCHASE -> OtcBadgeText
                    DrugSortMode.STOCK -> if (metrics.isSlowMoving) RxBadgeText else MaterialTheme.colorScheme.primary
                },
                height = 6.dp
            )

            Spacer(modifier = Modifier.height(6.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (metrics.isNearExpiry) {
                    val days = metrics.daysUntilExpiry ?: 0
                    val expText = when {
                        days < 0 -> "已过期${-days}天"
                        days == 0 -> "今日到期"
                        else -> "近效期 · 剩${days}天"
                    }
                    GmailLabelChip(
                        text = expText,
                        containerColor = RxBadgeBg,
                        contentColor = RxBadgeText
                    )
                }
                if (metrics.isSlowMoving) {
                    GmailLabelChip(
                        text = "滞销预警 · ${metrics.slowMovingReason}",
                        containerColor = RxBadgeBg,
                        contentColor = RxBadgeText
                    )
                }
                GmailLabelChip(
                    text = if (d.isPrescription) "处方药 Rx" else "非处方 OTC",
                    containerColor = if (d.isPrescription) RxBadgeBg else OtcBadgeBg,
                    contentColor = if (d.isPrescription) RxBadgeText else OtcBadgeText
                )
                GmailLabelChip(
                    text = "复购率 ${formatPercent(metrics.drugRepurchaseRate)}",
                    containerColor = OtcBadgeBg,
                    contentColor = OtcBadgeText
                )
                GmailLabelChip(
                    text = d.insuranceGrade,
                    containerColor = InsuranceBadgeBg,
                    contentColor = InsuranceBadgeText
                )
            }
        }
    }
}
