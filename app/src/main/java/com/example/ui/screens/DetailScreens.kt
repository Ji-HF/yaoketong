package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AddShoppingCart
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.Medication
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.CustomerEntity
import com.example.domain.CustomerMetrics
import com.example.domain.DrugMetrics
import com.example.domain.EnrichedPurchase
import com.example.ui.components.GmailCircleAvatar
import com.example.ui.components.GmailLabelChip
import com.example.ui.components.RepurchaseRingGauge
import com.example.ui.components.formatCurrency
import com.example.ui.components.formatFullDate
import com.example.ui.components.formatPercent
import com.example.ui.theme.InsuranceBadgeBg
import com.example.ui.theme.InsuranceBadgeText
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.OtcBadgeBg
import com.example.ui.theme.OtcBadgeText
import com.example.ui.theme.RxBadgeBg
import com.example.ui.theme.RxBadgeText
import com.example.ui.theme.StarGold

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CustomerDetailScreen(
    metrics: CustomerMetrics,
    orders: List<EnrichedPurchase>,
    onBack: () -> Unit,
    onEditCustomer: (CustomerEntity) -> Unit,
    onToggleStar: () -> Unit,
    onDeleteCustomer: () -> Unit,
    onAddPurchaseForCustomer: () -> Unit,
    onOpenDrugDetail: (Long) -> Unit
) {
    BackHandler(onBack = onBack)
    val c = metrics.customer

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "客户档案与复购分析",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("customer_detail_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "返回"
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = onToggleStar,
                        modifier = Modifier.testTag("customer_detail_star_button")
                    ) {
                        Icon(
                            imageVector = if (c.isStarred) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                            contentDescription = if (c.isStarred) "取消星标" else "设为星标",
                            tint = if (c.isStarred) StarGold else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = { onEditCustomer(c) },
                        modifier = Modifier.testTag("customer_detail_edit_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = "编辑客户"
                        )
                    }
                    IconButton(
                        onClick = onDeleteCustomer,
                        modifier = Modifier.testTag("customer_detail_delete_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "删除客户"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Gmail-style thread header for customer identity
            item(key = "cust_header") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GmailCircleAvatar(text = c.name, seed = "${c.id}_${c.name}", size = 54.dp)
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = c.name,
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${c.gender} · ${c.age}岁 · ${c.phone.ifBlank { "未填写电话" }}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (c.chronicTags.isNotBlank() || c.allergyNote.isNotBlank()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                c.chronicTags.split(",", "，").map { it.trim() }.filter { it.isNotEmpty() }.forEach { tag ->
                                    GmailLabelChip(tag, RxBadgeBg, RxBadgeText)
                                }
                                if (c.allergyNote.isNotBlank() && c.allergyNote != "无" && c.allergyNote != "无已知过敏") {
                                    GmailLabelChip("过敏：${c.allergyNote}", StarGold.copy(alpha = 0.22f), MaterialTheme.colorScheme.onSurface)
                                }
                            }
                        }
                    }
                }
            }

            // Per-Customer Repurchase Rate Card (某个客户的复购率)
            item(key = "cust_repurchase_card") {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "该客户复购率分析",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RepurchaseRingGauge(
                                percent = metrics.skuRepurchaseRate,
                                label = "单品复购率",
                                size = 92.dp
                            )
                            Spacer(modifier = Modifier.width(16.dp))
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                MetricLine("复购药品品种", "${metrics.repurchasedDrugCount} / ${metrics.distinctDrugCount} 款")
                                MetricLine("复购订单占比", formatPercent(metrics.repeatOrderRatio))
                                MetricLine("累计采购消费", "${formatCurrency(metrics.totalSpend)}（${metrics.totalOrders}单）")
                                MetricLine(
                                    "平均复购间隔",
                                    metrics.avgRepurchaseDays?.let { "${it} 天/次" } ?: "待二次购药计算"
                                )
                            }
                        }
                    }
                }
            }

            // Social Security / Medical Insurance Card (社保信息)
            item(key = "cust_insurance_card") {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = InsuranceBadgeBg.copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.HealthAndSafety,
                                contentDescription = null,
                                tint = InsuranceBadgeText,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "社保 / 医保档案信息",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = InsuranceBadgeText
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        MetricLine("医保类型", c.insuranceType)
                        MetricLine("参保地 / 统筹区", c.insuranceCity.ifBlank { "未填写" })
                        MetricLine(
                            "社保卡号(脱敏)",
                            if (c.insuranceCardLast4.isNotBlank()) "**** **** ${c.insuranceCardLast4}" else "未绑定"
                        )
                        MetricLine("个人账户参考余额", formatCurrency(c.insuranceBalance))
                        MetricLine("门诊慢特病认定", if (c.chronicCertActive) "已开通慢特病资格" else "未开通")
                        Spacer(modifier = Modifier.height(6.dp))
                        HorizontalDivider(color = InsuranceBadgeText.copy(alpha = 0.15f))
                        Spacer(modifier = Modifier.height(6.dp))
                        MetricLine(
                            "历史医保支付 / 自费",
                            "${formatCurrency(metrics.insurancePaidTotal)} / ${formatCurrency(metrics.selfPaidTotal)}"
                        )
                    }
                }
            }

            // Quick Action: Record Purchase for this Customer
            item(key = "cust_quick_order_btn") {
                Button(
                    onClick = onAddPurchaseForCustomer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("customer_detail_add_order_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AddShoppingCart,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("为「${c.name}」新增采购/处方开单")
                }
            }

            // Per-Drug Breakdown for this customer
            item(key = "cust_drugs_title") {
                Text(
                    text = "已购药品复购明细（${metrics.drugBreakdowns.size}款）",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            if (metrics.drugBreakdowns.isEmpty()) {
                item {
                    Text(
                        text = "暂无购药品种记录",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                items(metrics.drugBreakdowns, key = { "cd_${it.drugId}" }) { stat ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenDrugDetail(stat.drugId) }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = stat.drugName,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    GmailLabelChip(
                                        text = if (stat.isRepurchased) "已复购 ×${stat.purchaseCount}" else "首购 ×1",
                                        containerColor = if (stat.isRepurchased) OtcBadgeBg else MaterialTheme.colorScheme.surfaceVariant,
                                        contentColor = if (stat.isRepurchased) OtcBadgeText else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "${stat.specification} · 累计 ${stat.totalQuantity}盒",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = formatCurrency(stat.totalSpend),
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            // Purchase History Timeline
            item(key = "cust_history_title") {
                Text(
                    text = "历史采购与处方记录（${orders.size}笔）",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
            items(orders, key = { "co_${it.record.id}" }) { ep ->
                val r = ep.record
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 1.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${ep.drugName} × ${r.quantity}盒",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                modifier = Modifier.weight(1f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = formatCurrency(r.totalAmount),
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${formatFullDate(r.purchasedAt)} · ${r.paymentMethod}（医保${formatCurrency(r.insurancePaidAmount)} / 自费${formatCurrency(r.selfPaidAmount)}）",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (ep.isRxDrug && (r.prescriptionNumber.isNotBlank() || r.diagnosis.isNotBlank())) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "处方：${r.prescriptionNumber.ifBlank { "已登记" }} · ${r.diseaseCategory} · ${r.prescribingHospital} ${r.prescribingDoctor}",
                                style = MaterialTheme.typography.labelSmall,
                                color = RxBadgeText
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun DrugDetailScreen(
    metrics: DrugMetrics,
    onBack: () -> Unit,
    onDeleteDrug: () -> Unit,
    onUpdateStock: (Int) -> Unit,
    onAddPurchaseForDrug: () -> Unit,
    onOpenCustomerDetail: (Long) -> Unit
) {
    BackHandler(onBack = onBack)
    val d = metrics.drug

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "单品复购率与销售分析",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("drug_detail_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "返回"
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = onDeleteDrug,
                        modifier = Modifier.testTag("drug_detail_delete_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "删除药品"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item(key = "drug_header") {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Medication,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = d.name,
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        GmailLabelChip(
                            text = if (d.isPrescription) "处方药 Rx" else "非处方 OTC",
                            containerColor = if (d.isPrescription) RxBadgeBg else OtcBadgeBg,
                            contentColor = if (d.isPrescription) RxBadgeText else OtcBadgeText
                        )
                        GmailLabelChip(d.insuranceGrade, InsuranceBadgeBg, InsuranceBadgeText)
                        GmailLabelChip("对应疾病：${d.diseaseCategory}", RxBadgeBg, RxBadgeText)
                        GmailLabelChip("常规周期 ${d.standardDosageDays}天", MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            // Per-Drug Repurchase Rate Card (某个药品的复购率)
            item(key = "drug_repurchase_card") {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "该药品复购率与销售表现",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RepurchaseRingGauge(
                                percent = metrics.drugRepurchaseRate,
                                label = "药品复购率",
                                accentColor = OtcBadgeText,
                                size = 92.dp
                            )
                            Spacer(modifier = Modifier.width(16.dp))
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                MetricLine("复购客户 / 购药客户", "${metrics.repeatBuyerCount} / ${metrics.distinctBuyerCount} 人")
                                MetricLine("累计销量", "${metrics.totalQuantitySold} 盒（${metrics.totalOrders}单）")
                                MetricLine("累计销售额", formatCurrency(metrics.totalRevenue))
                                MetricLine("人均购买次数", String.format(java.util.Locale.CHINA, "%.1f 次", metrics.avgOrdersPerBuyer))
                            }
                        }
                    }
                }
            }

            // Inventory & Slow-Moving Health Card (库存与滞销状态 + 快速盘点)
            item(key = "drug_inventory_card") {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (metrics.isSlowMoving) {
                            RxBadgeBg.copy(alpha = 0.55f)
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                        }
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "库存与动销监测",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                            )
                            GmailLabelChip(
                                text = if (metrics.isSlowMoving) "滞销预警" else "动销正常",
                                containerColor = if (metrics.isSlowMoving) RxBadgeBg else OtcBadgeBg,
                                contentColor = if (metrics.isSlowMoving) RxBadgeText else OtcBadgeText
                            )
                        }
                        MetricLine("当前在库数量", "${metrics.stockQuantity} 盒")
                        MetricLine("库存占用货值", formatCurrency(metrics.stockValue))
                        MetricLine("近60天动销销量", "${metrics.salesLast60Days} 盒")
                        MetricLine(
                            "距上次售出",
                            metrics.daysSinceLastSale?.let { "${it} 天前" } ?: "从未售出"
                        )
                        if (metrics.isSlowMoving) {
                            Text(
                                text = "诊断提示：${metrics.slowMovingReason}，建议开展促销清库或暂缓补货。",
                                style = MaterialTheme.typography.labelSmall,
                                color = RxBadgeText,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilledTonalButton(
                                onClick = { onUpdateStock((metrics.stockQuantity - 10).coerceAtLeast(0)) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("stock_minus_10_button")
                            ) { Text("-10盒") }
                            FilledTonalButton(
                                onClick = { onUpdateStock(metrics.stockQuantity + 10) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("stock_plus_10_button")
                            ) { Text("+10盒") }
                            FilledTonalButton(
                                onClick = { onUpdateStock(metrics.stockQuantity + 50) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("stock_plus_50_button")
                            ) { Text("补货+50") }
                        }
                    }
                }
            }

            // Drug specs card
            item(key = "drug_specs_card") {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "药品基础档案",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                        )
                        MetricLine("规格包装", d.specification)
                        MetricLine("零售单价", formatCurrency(d.unitPrice))
                        MetricLine("生产企业", d.manufacturer.ifBlank { "未填写" })
                        MetricLine("国药准字", d.approvalNumber.ifBlank { "未填写" })
                        MetricLine("医保支付累计", formatCurrency(metrics.insurancePaidTotal))
                    }
                }
            }

            item(key = "drug_order_btn") {
                Button(
                    onClick = onAddPurchaseForDrug,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("drug_detail_add_order_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AddShoppingCart,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("为该药品登记采购记录")
                }
            }

            // Buyers breakdown
            item(key = "drug_buyers_title") {
                Text(
                    text = "购药客户复购明细（${metrics.buyerBreakdowns.size}人）",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            }
            if (metrics.buyerBreakdowns.isEmpty()) {
                item {
                    Text(
                        text = "暂无客户采购该药品",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                items(metrics.buyerBreakdowns, key = { "db_${it.customerId}" }) { buyer ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenCustomerDetail(buyer.customerId) }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            GmailCircleAvatar(text = buyer.customerName, seed = "${buyer.customerId}_${buyer.customerName}", size = 38.dp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "${buyer.customerName} (${buyer.customerAge}岁)",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    GmailLabelChip(
                                        text = if (buyer.isRepeatBuyer) "复购 ×${buyer.purchaseCount}" else "单次购",
                                        containerColor = if (buyer.isRepeatBuyer) OtcBadgeBg else MaterialTheme.colorScheme.surfaceVariant,
                                        contentColor = if (buyer.isRepeatBuyer) OtcBadgeText else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = "${buyer.insuranceType} · 累计 ${buyer.totalQuantity}盒",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = formatCurrency(buyer.totalSpend),
                                style = MaterialTheme.typography.titleSmall.copy(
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
private fun MetricLine(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge.copy(
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.SemiBold
            ),
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
