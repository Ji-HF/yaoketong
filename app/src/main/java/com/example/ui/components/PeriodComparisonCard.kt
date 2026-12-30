package com.example.ui.components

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.TrendingDown
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.CompareArrows
import androidx.compose.material.icons.rounded.Remove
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.PurchaseRecordEntity
import com.example.domain.ComparisonMetric
import com.example.domain.PharmacyAnalytics
import com.example.ui.theme.InsuranceBadgeText
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.OtcBadgeBg
import com.example.ui.theme.OtcBadgeText
import com.example.ui.theme.RxBadgeBg
import com.example.ui.theme.RxBadgeText
import java.util.Calendar
import java.util.Locale
import kotlin.math.abs

/**
 * Interactive Period Comparison Card supporting:
 * 1) Specified Year + Month -> 同月比 (Same-Month YoY) & 环比 (MoM)
 * 2) Specified Year -> 同年比 (Full-Year YoY) + 12-Month YoY Breakdown
 */
@Composable
fun PeriodComparisonCard(
    records: List<PurchaseRecordEntity>,
    modifier: Modifier = Modifier
) {
    val nowCal = remember { Calendar.getInstance() }
    val defaultYear = nowCal.get(Calendar.YEAR)
    val defaultMonth = nowCal.get(Calendar.MONTH) + 1

    val years = remember(records) { PharmacyAnalytics.availableYears(records) }
    var mode by remember { mutableIntStateOf(0) } // 0 = 指定某年某月(同月比/环比), 1 = 指定某年(同年比)
    var selectedYear by remember(years) {
        mutableIntStateOf(if (defaultYear in years) defaultYear else years.firstOrNull() ?: defaultYear)
    }
    var selectedMonth by remember { mutableIntStateOf(defaultMonth) }

    val monthReport = remember(records, selectedYear, selectedMonth) {
        PharmacyAnalytics.computeMonthComparison(records, selectedYear, selectedMonth)
    }
    val yearReport = remember(records, selectedYear) {
        PharmacyAnalytics.computeYearComparison(records, selectedYear)
    }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("period_comparison_card")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.CompareArrows,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "同比 / 环比周期对比",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Text(
                text = "支持指定某年某月查看同月比与环比，或指定某年查看全年同年比",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 2.dp, bottom = 10.dp)
            )

            // Mode switch: 按月 vs 按年
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = mode == 0,
                    onClick = { mode = 0 },
                    label = { Text("指定某年某月（同月比 / 环比）") },
                    modifier = Modifier.testTag("compare_mode_month_chip")
                )
                FilterChip(
                    selected = mode == 1,
                    onClick = { mode = 1 },
                    label = { Text("指定某年（同年比）") },
                    modifier = Modifier.testTag("compare_mode_year_chip")
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Year picker row
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                item {
                    Text(
                        text = "年份：",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                items(years) { yr ->
                    FilterChip(
                        selected = selectedYear == yr,
                        onClick = { selectedYear = yr },
                        label = { Text("${yr}年") },
                        modifier = Modifier.testTag("compare_year_$yr")
                    )
                }
            }

            // Month picker row (only in Month mode)
            if (mode == 0) {
                Spacer(modifier = Modifier.height(4.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    item {
                        Text(
                            text = "月份：",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(end = 2.dp)
                        )
                    }
                    items((1..12).toList()) { m ->
                        val isSel = selectedMonth == m
                        Box(
                            modifier = Modifier
                                .height(48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { selectedMonth = m }
                                .testTag("compare_month_$m"),
                            contentAlignment = Alignment.Center
                        ) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (isSel) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                }
                            ) {
                                Text(
                                    text = "${m}月",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal
                                    ),
                                    color = if (isSel) {
                                        MaterialTheme.colorScheme.onPrimaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (mode == 0) {
                // Selected Month summary strip
                PeriodSummaryBanner(
                    periodLabel = monthReport.current.label,
                    revenue = monthReport.current.revenue,
                    orders = monthReport.current.orderCount,
                    units = monthReport.current.unitsSold,
                    insurancePaid = monthReport.current.insurancePaid
                )
                Spacer(modifier = Modifier.height(10.dp))
                // 同月比 & 环比 cards side-by-side
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ComparisonHighlightTile(
                        badge = "同月比 (YoY)",
                        metric = monthReport.sameMonthYoY,
                        modifier = Modifier.weight(1f)
                    )
                    ComparisonHighlightTile(
                        badge = "环比 (MoM)",
                        metric = monthReport.momComparison,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                ComparisonDetailBars(
                    metric = monthReport.sameMonthYoY,
                    accentColor = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(10.dp))
                ComparisonDetailBars(
                    metric = monthReport.momComparison,
                    accentColor = MaterialTheme.colorScheme.secondary
                )
            } else {
                // Selected Year summary strip
                PeriodSummaryBanner(
                    periodLabel = "${yearReport.current.label}全年",
                    revenue = yearReport.current.revenue,
                    orders = yearReport.current.orderCount,
                    units = yearReport.current.unitsSold,
                    insurancePaid = yearReport.current.insurancePaid
                )
                Spacer(modifier = Modifier.height(10.dp))
                ComparisonHighlightTile(
                    badge = "同年比 (${yearReport.year}年 vs ${yearReport.year - 1}年)",
                    metric = yearReport.yoyComparison,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(12.dp))
                ComparisonDetailBars(
                    metric = yearReport.yoyComparison,
                    accentColor = MaterialTheme.colorScheme.primary
                )

                // Month-by-month YoY table for the selected year
                Spacer(modifier = Modifier.height(14.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "${yearReport.year}年逐月同月比明细（对比${yearReport.year - 1}年）",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(6.dp))
                val maxMonthRev = (yearReport.monthlyBreakdown.maxOfOrNull {
                    maxOf(it.currentRevenue, it.baselineRevenue)
                } ?: 1.0).coerceAtLeast(1.0)

                yearReport.monthlyBreakdown.forEach { row ->
                    if (row.currentRevenue > 0.0 || row.baselineRevenue > 0.0) {
                        Column(modifier = Modifier.padding(vertical = 5.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${row.month}月",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${formatCurrency(row.currentRevenue)} vs ${formatCurrency(row.baselineRevenue)}",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = JetBrainsMonoFontFamily
                                    ),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                GrowthRatePill(ratePercent = row.ratePercent)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            HorizontalStatBar(
                                fraction = (row.currentRevenue / maxMonthRev).toFloat(),
                                color = MaterialTheme.colorScheme.primary,
                                height = 5.dp
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            HorizontalStatBar(
                                fraction = (row.baselineRevenue / maxMonthRev).toFloat(),
                                color = MaterialTheme.colorScheme.outline,
                                height = 4.dp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PeriodSummaryBanner(
    periodLabel: String,
    revenue: Double,
    orders: Int,
    units: Int,
    insurancePaid: Double
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "${periodLabel}销售额",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = formatCurrency(revenue),
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "${orders}单 · ${units}盒",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "医保 ${formatCurrency(insurancePaid)}",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                    color = InsuranceBadgeText
                )
            }
        }
    }
}

@Composable
private fun ComparisonHighlightTile(
    badge: String,
    metric: ComparisonMetric,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = badge,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(6.dp))
            GrowthRatePill(ratePercent = metric.revenueRatePercent)
            Spacer(modifier = Modifier.height(6.dp))
            val deltaPrefix = if (metric.revenueDelta >= 0) "+" else "-"
            Text(
                text = "差额 $deltaPrefix${formatCurrency(abs(metric.revenueDelta))}",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.SemiBold
                ),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "对比期 ${metric.baseline.label}：${formatCurrency(metric.baseline.revenue)}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ComparisonDetailBars(
    metric: ComparisonMetric,
    accentColor: Color
) {
    val maxRev = maxOf(metric.current.revenue, metric.baseline.revenue, 1.0)
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = metric.title,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                val orderRateText = metric.orderRatePercent?.let {
                    val sign = if (it >= 0) "+" else ""
                    "订单 $sign${String.format(Locale.CHINA, "%.1f%%", it)}"
                } ?: "订单 ${metric.current.orderCount} vs ${metric.baseline.orderCount}"
                Text(
                    text = orderRateText,
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "本期 ${metric.current.label}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${formatCurrency(metric.current.revenue)} · ${metric.current.unitsSold}盒",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = accentColor
                )
            }
            HorizontalStatBar(
                fraction = (metric.current.revenue / maxRev).toFloat(),
                color = accentColor,
                height = 7.dp
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "基期 ${metric.baseline.label}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "${formatCurrency(metric.baseline.revenue)} · ${metric.baseline.unitsSold}盒",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            HorizontalStatBar(
                fraction = (metric.baseline.revenue / maxRev).toFloat(),
                color = MaterialTheme.colorScheme.outline,
                height = 6.dp
            )
        }
    }
}

@Composable
private fun GrowthRatePill(ratePercent: Double?) {
    val (bg, fg, icon, text) = when {
        ratePercent == null -> Quad(
            MaterialTheme.colorScheme.surfaceVariant,
            MaterialTheme.colorScheme.onSurfaceVariant,
            Icons.Rounded.Remove,
            "无基期数据"
        )
        ratePercent > 0.0 -> Quad(
            OtcBadgeBg,
            OtcBadgeText,
            Icons.AutoMirrored.Rounded.TrendingUp,
            "+${String.format(Locale.CHINA, "%.1f%%", ratePercent)}"
        )
        ratePercent < 0.0 -> Quad(
            RxBadgeBg,
            RxBadgeText,
            Icons.AutoMirrored.Rounded.TrendingDown,
            String.format(Locale.CHINA, "%.1f%%", ratePercent)
        )
        else -> Quad(
            MaterialTheme.colorScheme.surfaceVariant,
            MaterialTheme.colorScheme.onSurfaceVariant,
            Icons.Rounded.Remove,
            "0.0%"
        )
    }

    Surface(
        shape = RoundedCornerShape(8.dp),
        color = bg
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = fg,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = fg
            )
        }
    }
}

private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
