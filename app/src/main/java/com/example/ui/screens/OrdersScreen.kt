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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.PendingActions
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
import com.example.data.local.PurchaseRecordEntity
import com.example.domain.EnrichedPurchase
import com.example.domain.StoreAnalyticsSnapshot
import com.example.ui.OrderFilter
import com.example.ui.components.EmptyLedgerState
import com.example.ui.components.GmailCircleAvatar
import com.example.ui.components.GmailLabelChip
import com.example.ui.components.formatCurrency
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
fun OrdersScreen(
    snapshot: StoreAnalyticsSnapshot,
    searchQuery: String,
    activeFilter: OrderFilter,
    onFilterChange: (OrderFilter) -> Unit,
    onOpenCustomer: (Long) -> Unit,
    onToggleVerified: (Long, Boolean) -> Unit,
    onDeleteOrder: (PurchaseRecordEntity) -> Unit,
    onLoadDemo: () -> Unit,
    onAddPurchase: () -> Unit,
    modifier: Modifier = Modifier
) {
    val q = searchQuery.trim().lowercase()
    val filtered = snapshot.enrichedPurchases.filter { item ->
        val r = item.record
        val matchesFilter = when (activeFilter) {
            OrderFilter.ALL -> true
            OrderFilter.RX_ONLY -> item.isRxDrug
            OrderFilter.INSURANCE_ONLY -> r.insurancePaidAmount > 0.0
            OrderFilter.PENDING_VERIFY -> item.isRxDrug && !r.pharmacistVerified
        }
        val matchesQ = q.isEmpty() ||
            item.customerName.lowercase().contains(q) ||
            item.drugName.lowercase().contains(q) ||
            r.prescriptionNumber.lowercase().contains(q) ||
            r.prescribingHospital.lowercase().contains(q) ||
            r.prescribingDoctor.lowercase().contains(q) ||
            r.diseaseCategory.lowercase().contains(q) ||
            r.diagnosis.lowercase().contains(q)
        matchesFilter && matchesQ
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 96.dp)
    ) {
        item(key = "order_filter_chips") {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(OrderFilter.entries) { filter ->
                    val suffix = if (filter == OrderFilter.PENDING_VERIFY && snapshot.pendingVerifyRxCount > 0) {
                        " (${snapshot.pendingVerifyRxCount})"
                    } else {
                        ""
                    }
                    FilterChip(
                        selected = activeFilter == filter,
                        onClick = { onFilterChange(filter) },
                        label = { Text("${filter.label}$suffix") },
                        modifier = Modifier.testTag("order_filter_${filter.name.lowercase()}")
                    )
                }
            }
        }

        if (snapshot.isEmpty) {
            item(key = "empty_orders") {
                EmptyLedgerState(
                    title = "暂无采购与处方记录",
                    subtitle = "记录客户购药明细、处方编号、开方医院医师、适应症疾病种类及医保拆分金额。",
                    onLoadDemo = onLoadDemo,
                    onCreatePrimary = onAddPurchase,
                    primaryActionLabel = "立即采购开单"
                )
            }
            return@LazyColumn
        }

        item(key = "orders_section_header") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${activeFilter.label}（${filtered.size}笔）",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "处方单 ${snapshot.rxOrderCount} · 待审方 ${snapshot.pendingVerifyRxCount}",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (snapshot.pendingVerifyRxCount > 0) RxBadgeText else MaterialTheme.colorScheme.primary
                )
            }
        }

        items(filtered, key = { it.record.id }) { item ->
            GmailOrderRow(
                item = item,
                onClickCustomer = { onOpenCustomer(item.record.customerId) },
                onToggleVerified = { onToggleVerified(item.record.id, item.record.pharmacistVerified) },
                onDelete = { onDeleteOrder(item.record) }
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
private fun GmailOrderRow(
    item: EnrichedPurchase,
    onClickCustomer: () -> Unit,
    onToggleVerified: () -> Unit,
    onDelete: () -> Unit
) {
    val r = item.record
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClickCustomer)
            .padding(start = 16.dp, end = 6.dp, top = 12.dp, bottom = 12.dp)
            .testTag("order_row_${r.id}"),
        verticalAlignment = Alignment.Top
    ) {
        GmailCircleAvatar(
            text = if (item.isRxDrug) "处" else item.customerName,
            seed = "${r.customerId}_${item.customerName}",
            size = 40.dp,
            backgroundColor = if (item.isRxDrug) RxBadgeText else null,
            modifier = Modifier.padding(top = 2.dp)
        )
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${item.customerName} · ${item.drugName}",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = formatCurrency(r.totalAmount),
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(end = 8.dp)
                )
            }

            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "${item.drugSpec} × ${r.quantity}盒 · ${r.paymentMethod}（医保 ${formatCurrency(r.insurancePaidAmount)} / 自费 ${formatCurrency(r.selfPaidAmount)}）",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            if (item.isRxDrug) {
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = RxBadgeBg.copy(alpha = 0.65f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                        val rxHeader = buildString {
                            if (r.prescriptionNumber.isNotBlank()) append("处方号 ${r.prescriptionNumber}")
                            if (r.prescribingHospital.isNotBlank()) {
                                if (isNotEmpty()) append(" · ")
                                append(r.prescribingHospital)
                            }
                            if (r.prescribingDoctor.isNotBlank()) append(" ${r.prescribingDoctor}")
                        }.ifBlank { "处方药登记记录" }
                        Text(
                            text = rxHeader,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = RxBadgeText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        val rxDetail = buildString {
                            if (r.diagnosis.isNotBlank()) append("诊断：${r.diagnosis}")
                            if (r.dosageInstruction.isNotBlank()) {
                                if (isNotEmpty()) append(" | ")
                                append("用法：${r.dosageInstruction}")
                            }
                        }
                        if (rxDetail.isNotBlank()) {
                            Text(
                                text = rxDetail,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    GmailLabelChip(
                        text = formatShortDate(r.purchasedAt),
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (r.diseaseCategory.isNotBlank()) {
                        GmailLabelChip(
                            text = r.diseaseCategory,
                            containerColor = RxBadgeBg,
                            contentColor = RxBadgeText
                        )
                    }
                    if (r.insurancePaidAmount > 0.0) {
                        GmailLabelChip(
                            text = "医保 ${formatCurrency(r.insurancePaidAmount)}",
                            containerColor = InsuranceBadgeBg,
                            contentColor = InsuranceBadgeText
                        )
                    }
                    if (item.isRxDrug) {
                        GmailLabelChip(
                            text = if (r.pharmacistVerified) "已审方" else "待审方",
                            containerColor = if (r.pharmacistVerified) OtcBadgeBg else StarGold.copy(alpha = 0.2f),
                            contentColor = if (r.pharmacistVerified) OtcBadgeText else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                Row {
                    if (item.isRxDrug) {
                        IconButton(
                            onClick = onToggleVerified,
                            modifier = Modifier.testTag("verify_rx_${r.id}")
                        ) {
                            Icon(
                                imageVector = if (r.pharmacistVerified) Icons.Rounded.CheckCircle else Icons.Rounded.PendingActions,
                                contentDescription = if (r.pharmacistVerified) "已审方，点击切换" else "点击标记药师审方通过",
                                tint = if (r.pharmacistVerified) OtcBadgeText else StarGold,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.testTag("delete_order_${r.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "删除记录",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}
