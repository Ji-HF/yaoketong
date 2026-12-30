package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.TrendingDown
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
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
import com.example.data.local.StorePromotionEntity
import com.example.domain.PromotionImpactStat
import com.example.domain.PromotionOverview
import com.example.ui.theme.GoldMedal
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.OtcBadgeBg
import com.example.ui.theme.OtcBadgeText
import com.example.ui.theme.RxBadgeBg
import com.example.ui.theme.RxBadgeText
import com.example.ui.theme.StarGold
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val PromoAmberBg = Color(0xFFFFF4E0)
private val PromoAmberText = Color(0xFFB45309)

/**
 * Compact 1-tap banner for the main Home / Customers screen so store staff can
 * mark "今天搞活动" immediately without even leaving the home inbox.
 */
@Composable
fun TodayPromotionStrip(
    overview: PromotionOverview,
    onQuickMarkToday: () -> Unit,
    onOpenPromotionEditor: (StorePromotionEntity?) -> Unit,
    onOpenDashboard: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeToday = overview.todayActivePromotions.firstOrNull()
    val hasActiveToday = activeToday != null

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .testTag("home_today_promo_strip"),
        shape = RoundedCornerShape(16.dp),
        color = if (hasActiveToday) {
            PromoAmberBg
        } else {
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    if (hasActiveToday) onOpenDashboard() else onQuickMarkToday()
                }
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(
                            if (hasActiveToday) GoldMedal else MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Campaign,
                        contentDescription = null,
                        tint = if (hasActiveToday) Color.White else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (hasActiveToday) {
                            "今日活动进行中 · ${activeToday.title}"
                        } else {
                            "门店活动标记（观察促销拉动效果）"
                        },
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = if (hasActiveToday) PromoAmberText else MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (hasActiveToday) {
                            "今日营收 ${formatCurrency(overview.todayRevenue)}（${overview.todayOrders}单）· 点击查看增效"
                        } else if (overview.overallLiftPercent != null) {
                            val sign = if (overview.overallLiftPercent >= 0) "+" else ""
                            "历史活动日均营收 ${sign}${String.format(Locale.CHINA, "%.1f%%", overview.overallLiftPercent)} vs 平时"
                        } else {
                            "一键标记今天搞活动，系统自动对比平时日均营收"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (hasActiveToday) PromoAmberText.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            if (hasActiveToday) {
                FilledTonalButton(
                    onClick = { onOpenPromotionEditor(activeToday) },
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("home_edit_today_promo_btn")
                ) {
                    Text("编辑", style = MaterialTheme.typography.labelMedium)
                }
            } else {
                Button(
                    onClick = onQuickMarkToday,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GoldMedal,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("home_quick_mark_today_btn")
                ) {
                    Text("今日搞活动", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                }
            }
        }
    }
}

/**
 * Full Dashboard card for Store Promotions Log & Sales Lift Effectiveness Analytics.
 */
@Composable
fun StorePromotionCard(
    overview: PromotionOverview,
    onQuickMarkToday: () -> Unit,
    onCancelTodayPromotion: (StorePromotionEntity) -> Unit,
    onAddPromotion: () -> Unit,
    onEditPromotion: (StorePromotionEntity) -> Unit,
    onDeletePromotion: (StorePromotionEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val activeToday = overview.todayActivePromotions.firstOrNull()

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("store_promotion_card")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header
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
                        imageVector = Icons.Rounded.Campaign,
                        contentDescription = null,
                        tint = GoldMedal,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "门店活动记录与增效分析",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                GmailLabelChip(
                    text = "共 ${overview.totalPromotions} 场",
                    containerColor = PromoAmberBg,
                    contentColor = PromoAmberText
                )
            }

            Text(
                text = "手动标记今天搞活动或补录历史促销，自动对比「活动日均」与「平时日均」判断活动是否拉动销售",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 3.dp, bottom = 12.dp)
            )

            // 1. Today's Quick Toggle Strip
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = if (activeToday != null) PromoAmberBg else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    if (activeToday != null) {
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
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = PromoAmberText,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "今日已标记活动：${activeToday.title}",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = PromoAmberText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            GmailLabelChip(
                                text = activeToday.promoType,
                                containerColor = Color.White,
                                contentColor = PromoAmberText
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "今日实时销售：${formatCurrency(overview.todayRevenue)}（${overview.todayOrders}单）" +
                                if (overview.normalDailyAvgRevenue > 0.0) {
                                    " · 平时日均 ${formatCurrency(overview.normalDailyAvgRevenue)}"
                                } else "",
                            style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                            color = PromoAmberText.copy(alpha = 0.9f)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilledTonalButton(
                                onClick = { onEditPromotion(activeToday) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("edit_today_promo_btn")
                            ) {
                                Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("完善活动说明")
                            }
                            OutlinedButton(
                                onClick = { onCancelTodayPromotion(activeToday) },
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("cancel_today_promo_btn")
                            ) {
                                Text("取消今日标记", color = RxBadgeText)
                            }
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = onQuickMarkToday,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = GoldMedal,
                                    contentColor = Color.White
                                ),
                                modifier = Modifier
                                    .weight(1.25f)
                                    .height(48.dp)
                                    .testTag("quick_mark_today_promo_btn")
                            ) {
                                Icon(Icons.Rounded.EventAvailable, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("一键标记今天搞活动", fontWeight = FontWeight.Bold)
                            }
                            FilledTonalButton(
                                onClick = onAddPromotion,
                                modifier = Modifier
                                    .weight(0.9f)
                                    .height(48.dp)
                                    .testTag("add_custom_promo_btn")
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("记历史/多日")
                            }
                        }
                    }
                }
            }

            if (activeToday != null) {
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = onAddPromotion,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("add_more_promo_btn")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("补录其他日期 / 多日活动")
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 2. Overall Effectiveness Comparison: 活动日均 vs 平时日均
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "活动拉动效果评估",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        PromotionLiftPill(liftPercent = overview.overallLiftPercent, showVerdict = true)
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    val maxAvg = maxOf(overview.promoDailyAvgRevenue, overview.normalDailyAvgRevenue, 1.0)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "活动期间日均（${overview.promoDaysWithSales}个动销日 · 共${overview.promoTotalOrders}单）",
                            style = MaterialTheme.typography.labelSmall,
                            color = PromoAmberText
                        )
                        Text(
                            text = "${formatCurrency(overview.promoDailyAvgRevenue)}/天",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = GoldMedal
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    HorizontalStatBar(
                        fraction = (overview.promoDailyAvgRevenue / maxAvg).toFloat(),
                        color = GoldMedal,
                        height = 8.dp
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "平时非活动日均（${overview.normalSalesDaysCount}个基准日）",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${formatCurrency(overview.normalDailyAvgRevenue)}/天",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    HorizontalStatBar(
                        fraction = (overview.normalDailyAvgRevenue / maxAvg).toFloat(),
                        color = MaterialTheme.colorScheme.outline,
                        height = 6.dp
                    )

                    if (overview.promoTotalRevenue > 0.0) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "活动累计产出营收 ${formatCurrency(overview.promoTotalRevenue)}，对比基准可直观判断是否值得复办活动。",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // 3. Recorded Promotions Timeline List
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "已记录门店活动明细（点击可编辑）",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(6.dp))

            if (overview.promotionStats.isEmpty()) {
                Text(
                    text = "暂未记录任何门店活动。点击上方「一键标记今天搞活动」即可开始追踪活动日销售额变化。",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 6.dp)
                )
            } else {
                overview.promotionStats.forEachIndexed { idx, stat ->
                    PromotionStatRow(
                        stat = stat,
                        onEdit = { onEditPromotion(stat.promotion) },
                        onDelete = { onDeletePromotion(stat.promotion) }
                    )
                    if (idx < overview.promotionStats.lastIndex) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                    }
                }
            }
        }
    }
}

@Composable
private fun PromotionStatRow(
    stat: PromotionImpactStat,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val promo = stat.promotion
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onEdit)
            .padding(vertical = 10.dp)
            .testTag("promo_row_${promo.id}"),
        verticalAlignment = Alignment.Top
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = promo.title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                GmailLabelChip(
                    text = promo.promoType,
                    containerColor = PromoAmberBg,
                    contentColor = PromoAmberText
                )
                if (stat.isActiveToday) {
                    GmailLabelChip(
                        text = "今日进行中",
                        containerColor = StarGold.copy(alpha = 0.25f),
                        contentColor = PromoAmberText
                    )
                }
            }

            Spacer(modifier = Modifier.height(3.dp))

            val dateRangeText = formatPromoDateRange(promo.startDateMillis, promo.endDateMillis, stat.durationDays)
            Text(
                text = if (promo.discountRule.isNotBlank()) {
                    "$dateRangeText · ${promo.discountRule}"
                } else {
                    dateRangeText
                },
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "期间营收 ${formatCurrency(stat.revenueDuringPromo)} · ${stat.ordersDuringPromo}单 · ${stat.unitsDuringPromo}盒",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = MaterialTheme.colorScheme.primary
                )
                PromotionLiftPill(liftPercent = stat.liftPercent, showVerdict = false)
            }
        }

        IconButton(
            onClick = onDelete,
            modifier = Modifier.testTag("delete_promo_${promo.id}")
        ) {
            Icon(
                imageVector = Icons.Rounded.DeleteOutline,
                contentDescription = "删除活动记录",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun PromotionLiftPill(
    liftPercent: Double?,
    showVerdict: Boolean
) {
    val (bg, fg, icon, text) = when {
        liftPercent == null -> PromoQuad(
            MaterialTheme.colorScheme.surfaceVariant,
            MaterialTheme.colorScheme.onSurfaceVariant,
            Icons.Rounded.Remove,
            if (showVerdict) "待对比平时数据" else "暂无基准"
        )
        liftPercent >= 15.0 -> PromoQuad(
            OtcBadgeBg,
            OtcBadgeText,
            Icons.AutoMirrored.Rounded.TrendingUp,
            if (showVerdict) "+${String.format(Locale.CHINA, "%.1f%%", liftPercent)} 增效显著"
            else "+${String.format(Locale.CHINA, "%.1f%%", liftPercent)}"
        )
        liftPercent > 0.0 -> PromoQuad(
            OtcBadgeBg,
            OtcBadgeText,
            Icons.AutoMirrored.Rounded.TrendingUp,
            if (showVerdict) "+${String.format(Locale.CHINA, "%.1f%%", liftPercent)} 小幅提升"
            else "+${String.format(Locale.CHINA, "%.1f%%", liftPercent)}"
        )
        liftPercent < 0.0 -> PromoQuad(
            RxBadgeBg,
            RxBadgeText,
            Icons.AutoMirrored.Rounded.TrendingDown,
            if (showVerdict) "${String.format(Locale.CHINA, "%.1f%%", liftPercent)} 暂未拉动"
            else String.format(Locale.CHINA, "%.1f%%", liftPercent)
        )
        else -> PromoQuad(
            MaterialTheme.colorScheme.surfaceVariant,
            MaterialTheme.colorScheme.onSurfaceVariant,
            Icons.Rounded.Remove,
            if (showVerdict) "0.0% 与平时持平" else "0.0%"
        )
    }

    Surface(shape = RoundedCornerShape(8.dp), color = bg) {
        Row(
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = fg,
                modifier = Modifier.size(13.dp)
            )
            Spacer(modifier = Modifier.width(3.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = fg
            )
        }
    }
}

private fun formatPromoDateRange(startMillis: Long, endMillis: Long, durationDays: Int): String {
    val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.CHINA)
    val startStr = fmt.format(Date(startMillis))
    val endStr = fmt.format(Date(endMillis))
    return if (startStr == endStr) {
        "$startStr（1天）"
    } else {
        "$startStr 至 $endStr（${durationDays}天）"
    }
}

private data class PromoQuad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
