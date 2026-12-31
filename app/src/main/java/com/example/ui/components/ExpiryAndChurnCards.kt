package com.example.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.EventBusy
import androidx.compose.material.icons.rounded.PersonOff
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.ChronicChurnAlert
import com.example.domain.DrugMetrics
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.OtcBadgeText
import com.example.ui.theme.RxBadgeBg
import com.example.ui.theme.RxBadgeText
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val WarnAmberBg = Color(0xFFFFF4E0)
private val WarnAmberText = Color(0xFFB45309)

/**
 * Near-Expiry Drug Warning Card (近效期预警)
 */
@Composable
fun NearExpiryWarningCard(
    nearExpiryDrugs: List<DrugMetrics>,
    nearExpiryStockValue: Double,
    onClickDrug: (Long) -> Unit,
    onViewAllNearExpiry: () -> Unit,
    modifier: Modifier = Modifier
) {
    val urgentCount = nearExpiryDrugs.count { (it.daysUntilExpiry ?: Int.MAX_VALUE) <= 30 }
    val ninetyCount = nearExpiryDrugs.count { (it.daysUntilExpiry ?: Int.MAX_VALUE) in 31..90 }
    val dateFmt = SimpleDateFormat("yyyy-MM-dd", Locale.CHINA)

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("near_expiry_warning_card")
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
                        imageVector = Icons.Rounded.EventBusy,
                        contentDescription = null,
                        tint = RxBadgeText,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "近效期预警（${nearExpiryDrugs.size}款）",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                if (nearExpiryDrugs.isNotEmpty()) {
                    Text(
                        text = "全部近效期 ›",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onViewAllNearExpiry)
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                            .testTag("view_all_near_expiry_btn")
                    )
                }
            }

            Text(
                text = if (nearExpiryDrugs.isNotEmpty()) {
                    "180天内到期在库药品 · 风险货值 ${formatCurrency(nearExpiryStockValue)}"
                } else {
                    "当前所有在库药品效期健康，无180天内近效期风险"
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 2.dp, bottom = 10.dp)
            )

            if (nearExpiryDrugs.isEmpty()) {
                Text(
                    text = "暂无近效期药品，建议新增药品时填写有效期以持续监控效期安全。",
                    style = MaterialTheme.typography.bodyMedium,
                    color = OtcBadgeText
                )
            } else {
                // Urgency summary chips
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (urgentCount > 0) {
                        GmailLabelChip(
                            text = "30天内急预警 ${urgentCount}款",
                            containerColor = RxBadgeBg,
                            contentColor = RxBadgeText
                        )
                    }
                    if (ninetyCount > 0) {
                        GmailLabelChip(
                            text = "90天内近效期 ${ninetyCount}款",
                            containerColor = WarnAmberBg,
                            contentColor = WarnAmberText
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))

                nearExpiryDrugs.take(5).forEachIndexed { idx, dm ->
                    val days = dm.daysUntilExpiry ?: 0
                    val isUrgent = days <= 30
                    val badgeBg = if (isUrgent) RxBadgeBg else WarnAmberBg
                    val badgeFg = if (isUrgent) RxBadgeText else WarnAmberText
                    val countdownText = when {
                        days < 0 -> "已过期${-days}天"
                        days == 0 -> "今日到期"
                        else -> "剩${days}天"
                    }
                    val expStr = dm.drug.expiryDateMillis?.let { dateFmt.format(Date(it)) } ?: "—"

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onClickDrug(dm.drug.id) }
                            .padding(vertical = 8.dp)
                            .testTag("near_expiry_drug_${dm.drug.id}"),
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
                                    text = countdownText,
                                    containerColor = badgeBg,
                                    contentColor = badgeFg
                                )
                            }
                            Spacer(modifier = Modifier.height(3.dp))
                            val batchInfo = if (dm.drug.batchNumber.isNotBlank()) "批号 ${dm.drug.batchNumber} · " else ""
                            Text(
                                text = "${batchInfo}效期至 $expStr · ${dm.expiryAlertLevel}",
                                style = MaterialTheme.typography.labelSmall,
                                color = badgeFg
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
                                text = formatCurrency(dm.stockValue),
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    if (idx < nearExpiryDrugs.take(5).lastIndex) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                    }
                }
            }
        }
    }
}

/**
 * Chronic Disease Customer Churn Warning Card (慢病流失预警)
 */
@Composable
fun ChronicChurnWarningCard(
    alerts: List<ChronicChurnAlert>,
    onClickCustomer: (Long) -> Unit,
    onViewAllChurn: () -> Unit,
    modifier: Modifier = Modifier
) {
    val highRiskCount = alerts.count { it.riskLevel == "高危流失" }
    val mediumRiskCount = alerts.count { it.riskLevel == "中度预警" }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("chronic_churn_warning_card")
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
                        imageVector = Icons.Rounded.PersonOff,
                        contentDescription = null,
                        tint = RxBadgeText,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "慢病流失预警（${alerts.size}人）",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                if (alerts.isNotEmpty()) {
                    Text(
                        text = "全部预警客户 ›",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onViewAllChurn)
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                            .testTag("view_all_chronic_churn_btn")
                    )
                }
            }

            Text(
                text = if (alerts.isNotEmpty()) {
                    "按慢病用药周期自动监测超期未续方或即将断药客户，及时回访防流失"
                } else {
                    "当前所有慢病档案客户均在正常用药续方周期内，暂无流失风险"
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 2.dp, bottom = 10.dp)
            )

            if (alerts.isEmpty()) {
                Text(
                    text = "慢病客户复购稳定，暂无超期未回访人员。",
                    style = MaterialTheme.typography.bodyMedium,
                    color = OtcBadgeText
                )
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (highRiskCount > 0) {
                        GmailLabelChip(
                            text = "高危流失 ${highRiskCount}人",
                            containerColor = RxBadgeBg,
                            contentColor = RxBadgeText
                        )
                    }
                    if (mediumRiskCount > 0) {
                        GmailLabelChip(
                            text = "中度预警 ${mediumRiskCount}人",
                            containerColor = WarnAmberBg,
                            contentColor = WarnAmberText
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))

                alerts.take(5).forEachIndexed { idx, alert ->
                    val isHigh = alert.riskLevel == "高危流失"
                    val badgeBg = if (isHigh) RxBadgeBg else WarnAmberBg
                    val badgeFg = if (isHigh) RxBadgeText else WarnAmberText
                    val overdueText = when {
                        alert.overdueDays > 0 -> "超期${alert.overdueDays}天 · ${alert.riskLevel}"
                        else -> "${-alert.overdueDays}天后断药 · ${alert.riskLevel}"
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onClickCustomer(alert.customer.id) }
                            .padding(vertical = 8.dp)
                            .testTag("chronic_churn_customer_${alert.customer.id}"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        GmailCircleAvatar(
                            text = alert.customer.name,
                            seed = "${alert.customer.id}_${alert.customer.name}",
                            size = 38.dp
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "${alert.customer.name}（${alert.customer.age}岁）",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                GmailLabelChip(
                                    text = overdueText,
                                    containerColor = badgeBg,
                                    contentColor = badgeFg
                                )
                            }
                            Spacer(modifier = Modifier.height(3.dp))
                            val tagsText = alert.customer.chronicTags.ifBlank { "慢病用药" }
                            Text(
                                text = "$tagsText · 上次购 ${alert.lastDrugName.substringBefore("(")}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "已隔${alert.daysSinceLastPurchase}天未购（预计周期${alert.expectedCycleDays}天）· 累计 ${formatCurrency(alert.totalSpend)}",
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                color = badgeFg
                            )
                        }
                    }
                    if (idx < alerts.take(5).lastIndex) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                    }
                }
            }
        }
    }
}
