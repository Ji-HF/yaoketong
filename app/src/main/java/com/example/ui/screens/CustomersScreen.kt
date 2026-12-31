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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.StorePromotionEntity
import com.example.domain.ChronicChurnAlert
import com.example.domain.CustomerMetrics
import com.example.domain.StoreAnalyticsSnapshot
import com.example.ui.CustomerFilter
import com.example.ui.components.EmptyLedgerState
import com.example.ui.components.GmailCircleAvatar
import com.example.ui.components.GmailLabelChip
import com.example.ui.components.TodayPromotionStrip
import com.example.ui.components.formatCurrency
import com.example.ui.components.formatPercent
import com.example.ui.components.formatShortDate
import com.example.ui.theme.InsuranceBadgeBg
import com.example.ui.theme.InsuranceBadgeText
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.OtcBadgeBg
import com.example.ui.theme.OtcBadgeText
import com.example.ui.theme.RxBadgeBg
import com.example.ui.theme.RxBadgeText
import com.example.ui.theme.StarGold

@Composable
fun CustomersScreen(
    snapshot: StoreAnalyticsSnapshot,
    searchQuery: String,
    activeFilter: CustomerFilter,
    onFilterSelected: (CustomerFilter) -> Unit,
    onCustomerClick: (Long) -> Unit,
    onToggleStar: (Long, Boolean) -> Unit,
    onOpenDashboard: () -> Unit,
    onOpenDrugDetail: (Long) -> Unit,
    onQuickMarkTodayPromo: () -> Unit,
    onEditPromotion: (StorePromotionEntity?) -> Unit,
    onLoadDemo: () -> Unit,
    onAddCustomerClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val churnAlertMap = snapshot.chronicChurnAlerts.associateBy { it.customer.id }
    val query = searchQuery.trim().lowercase()
    val filtered = snapshot.customerMetrics.filter { cm ->
        val c = cm.customer
        val matchesFilter = when (activeFilter) {
            CustomerFilter.ALL -> true
            CustomerFilter.CHRONIC_CHURN -> c.id in churnAlertMap
            CustomerFilter.HIGH_REPURCHASE -> cm.skuRepurchaseRate >= 50.0 || cm.totalOrders >= 3
            CustomerFilter.INSURED -> c.insuranceType != "自费" && c.insuranceType.isNotBlank()
            CustomerFilter.CHRONIC -> c.chronicCertActive || c.chronicTags.isNotBlank()
            CustomerFilter.STARRED -> c.isStarred
        }
        val matchesQuery = query.isEmpty() ||
            c.name.lowercase().contains(query) ||
            c.phone.lowercase().contains(query) ||
            c.chronicTags.lowercase().contains(query) ||
            c.insuranceType.lowercase().contains(query) ||
            c.insuranceCity.lowercase().contains(query) ||
            c.insuranceCardLast4.lowercase().contains(query) ||
            cm.drugBreakdowns.any { it.drugName.lowercase().contains(query) }
        matchesFilter && matchesQuery
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 96.dp)
    ) {
        // Gmail-style horizontal filter pills directly under floating search bar
        item(key = "customer_filter_chips") {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(CustomerFilter.entries) { filter ->
                    val suffix = if (filter == CustomerFilter.CHRONIC_CHURN && snapshot.chronicChurnAlerts.isNotEmpty()) {
                        " (${snapshot.chronicChurnAlerts.size})"
                    } else {
                        ""
                    }
                    FilterChip(
                        selected = activeFilter == filter,
                        onClick = { onFilterSelected(filter) },
                        label = { Text("${filter.label}$suffix") },
                        modifier = Modifier.testTag("customer_filter_${filter.name.lowercase()}")
                    )
                }
            }
        }

        if (snapshot.isEmpty) {
            item(key = "empty_customers") {
                EmptyLedgerState(
                    title = "欢迎使用药客通",
                    subtitle = "像管理邮件一样高效管理每位药店客户、社保信息、处方药记录与实时复购率。",
                    onLoadDemo = onLoadDemo,
                    onCreatePrimary = onAddCustomerClick,
                    primaryActionLabel = "手动新增首位客户"
                )
            }
            return@LazyColumn
        }

        // Gmail-style "Promotions / Digest" compact top banner for instant store insights
        item(key = "inbox_kpi_digest") {
            InboxInsightBanner(
                snapshot = snapshot,
                onOpenDashboard = onOpenDashboard,
                onOpenTopCustomer = { snapshot.topRepurchaseCustomer?.let { onCustomerClick(it.customer.id) } },
                onOpenTopDrug = { snapshot.topVolumeDrug?.let { onOpenDrugDetail(it.drug.id) } }
            )
        }

        // 1-tap Today Store Activity quick mark strip
        item(key = "home_today_promotion_strip") {
            TodayPromotionStrip(
                overview = snapshot.promotionOverview,
                onQuickMarkToday = onQuickMarkTodayPromo,
                onOpenPromotionEditor = onEditPromotion,
                onOpenDashboard = onOpenDashboard
            )
        }

        // Gmail-style section header label ("全部客户 · 8人")
        item(key = "customer_section_header") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${activeFilter.label}（${filtered.size}）",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "门店复购率 ${formatPercent(snapshot.storeRepurchaseRate)}",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        if (filtered.isEmpty()) {
            item(key = "no_match_customers") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "未找到匹配的客户记录",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "尝试切换筛选标签或清除搜索关键词",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            items(filtered, key = { it.customer.id }) { cm ->
                GmailCustomerRow(
                    metrics = cm,
                    isTopRepurchase = snapshot.topRepurchaseCustomer?.customer?.id == cm.customer.id && cm.totalOrders >= 2,
                    churnAlert = churnAlertMap[cm.customer.id],
                    onClick = { onCustomerClick(cm.customer.id) },
                    onToggleStar = { onToggleStar(cm.customer.id, cm.customer.isStarred) }
                )
                HorizontalDivider(
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
                    modifier = Modifier.padding(start = 74.dp)
                )
            }
        }
    }
}

@Composable
private fun InboxInsightBanner(
    snapshot: StoreAnalyticsSnapshot,
    onOpenDashboard: () -> Unit,
    onOpenTopCustomer: () -> Unit,
    onOpenTopDrug: () -> Unit
) {
    val topCust = snapshot.topRepurchaseCustomer
    val topDrug = snapshot.topVolumeDrug
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onOpenDashboard)
                    .testTag("inbox_open_dashboard_row"),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.AutoGraph,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "门店经营速览 · 总营收 ${formatCurrency(snapshot.totalRevenue)}",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Text(
                    text = "趋势与看板 ›",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .weight(1f)
                        .clickable(enabled = topCust != null, onClick = onOpenTopCustomer)
                        .testTag("inbox_top_repurchase_card")
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.EmojiEvents,
                                contentDescription = null,
                                tint = StarGold,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "复购率最高客户",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = topCust?.let { "${it.customer.name} · ${formatPercent(it.skuRepurchaseRate)}" } ?: "暂无",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = topCust?.let { "消费 ${formatCurrency(it.totalSpend)} · ${it.totalOrders}单" } ?: "—",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .weight(1f)
                        .clickable(enabled = topDrug != null, onClick = onOpenTopDrug)
                        .testTag("inbox_top_drug_card")
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text(
                            text = "销量最高单品",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = topDrug?.drug?.name ?: "暂无",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = topDrug?.let { "${it.totalQuantitySold}盒 · 复购 ${formatPercent(it.drugRepurchaseRate)}" } ?: "—",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun GmailCustomerRow(
    metrics: CustomerMetrics,
    isTopRepurchase: Boolean,
    churnAlert: ChronicChurnAlert?,
    onClick: () -> Unit,
    onToggleStar: () -> Unit
) {
    val c = metrics.customer
    val topDrugsSummary = if (metrics.drugBreakdowns.isNotEmpty()) {
        val names = metrics.drugBreakdowns.take(2).joinToString("、") { it.drugName.substringBefore("(") }
        "常购：$names · 共${metrics.totalOrders}单"
    } else {
        "暂无采购记录 · 点击开单或查看档案"
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(start = 16.dp, end = 6.dp, top = 12.dp, bottom = 12.dp)
            .testTag("customer_row_${c.id}"),
        verticalAlignment = Alignment.Top
    ) {
        GmailCircleAvatar(
            text = c.name,
            seed = "${c.id}_${c.name}",
            size = 42.dp,
            modifier = Modifier.padding(top = 2.dp)
        )

        Spacer(modifier = Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = c.name,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "${c.age}岁 · ${c.gender}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (isTopRepurchase) {
                    Spacer(modifier = Modifier.width(6.dp))
                    GmailLabelChip(
                        text = "复购冠军",
                        containerColor = StarGold.copy(alpha = 0.18f),
                        contentColor = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = topDrugsSummary,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(6.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (churnAlert != null) {
                    val churnLabel = if (churnAlert.overdueDays > 0) {
                        "${churnAlert.riskLevel} · 超期${churnAlert.overdueDays}天"
                    } else {
                        churnAlert.riskLevel
                    }
                    GmailLabelChip(
                        text = churnLabel,
                        containerColor = RxBadgeBg,
                        contentColor = RxBadgeText
                    )
                }
                GmailLabelChip(
                    text = "复购率 ${formatPercent(metrics.skuRepurchaseRate)}",
                    containerColor = OtcBadgeBg,
                    contentColor = OtcBadgeText
                )
                val insLabel = if (c.insuranceCardLast4.isNotBlank()) {
                    "${c.insuranceType} · ${c.insuranceCardLast4}"
                } else {
                    c.insuranceType
                }
                GmailLabelChip(
                    text = insLabel,
                    containerColor = InsuranceBadgeBg,
                    contentColor = InsuranceBadgeText
                )
                c.chronicTags.split(",", "，").map { it.trim() }.filter { it.isNotEmpty() }.take(2).forEach { tag ->
                    GmailLabelChip(
                        text = tag,
                        containerColor = RxBadgeBg,
                        contentColor = RxBadgeText
                    )
                }
            }
        }

        Column(
            horizontalAlignment = Alignment.End,
            modifier = Modifier.padding(start = 6.dp)
        ) {
            Text(
                text = formatCurrency(metrics.totalSpend),
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(end = 10.dp)
            )
            Text(
                text = metrics.lastPurchasedAt?.let { formatShortDate(it) } ?: "新客",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(end = 10.dp, top = 2.dp)
            )
            IconButton(
                onClick = onToggleStar,
                modifier = Modifier.testTag("star_customer_${c.id}")
            ) {
                Icon(
                    imageVector = if (c.isStarred) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                    contentDescription = if (c.isStarred) "取消星标" else "设为星标客户",
                    tint = if (c.isStarred) StarGold else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}
