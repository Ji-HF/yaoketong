package com.example.ui.components

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.TrendingDown
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Payments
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.AovAnalytics
import com.example.domain.AovPoint
import com.example.ui.theme.InsuranceBadgeText
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.OtcBadgeBg
import com.example.ui.theme.OtcBadgeText
import com.example.ui.theme.RxBadgeBg
import com.example.ui.theme.RxBadgeText
import java.util.Locale

/**
 * Full-Horizon Average Order Value (客单价) Analytics Card:
 * - Current KPI tiles: 本周客单价 / 本月客单价 / 本年客单价
 * - Interactive Historical Trends: 历周客单价 / 历月客单价 / 历年客单价
 */
@Composable
fun AovAnalyticsCard(
    aov: AovAnalytics,
    modifier: Modifier = Modifier
) {
    var historyTab by remember { mutableIntStateOf(0) } // 0 = 历周, 1 = 历月, 2 = 历年
    val activeSeries = when (historyTab) {
        0 -> aov.weeklyHistory
        1 -> aov.monthlyHistory
        else -> aov.yearlyHistory
    }
    var selectedIdx by remember(historyTab, activeSeries.size) {
        mutableIntStateOf((activeSeries.lastIndex).coerceAtLeast(0))
    }
    val selected = activeSeries.getOrNull(selectedIdx) ?: activeSeries.lastOrNull()

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("aov_analytics_card")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.Payments,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "客单价全周期分析",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Text(
                text = "按「单笔订单平均金额 = 销售额 ÷ 订单数」统计本周、本月、本年及历周/历月/历年客单价走势",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 2.dp, bottom = 12.dp)
            )

            // 1. Top 3 Headline KPI Tiles: 本周客单价 / 本月客单价 / 本年客单价
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AovHeadlineTile(
                    title = "本周客单价",
                    point = aov.thisWeek,
                    deltaPercent = aov.thisWeekDeltaPercent,
                    deltaLabel = "较上周",
                    accentColor = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("aov_this_week_tile")
                )
                AovHeadlineTile(
                    title = "本月客单价",
                    point = aov.thisMonth,
                    deltaPercent = aov.thisMonthDeltaPercent,
                    deltaLabel = "较上月",
                    accentColor = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("aov_this_month_tile")
                )
                AovHeadlineTile(
                    title = "本年客单价",
                    point = aov.thisYear,
                    deltaPercent = aov.thisYearDeltaPercent,
                    deltaLabel = "较去年",
                    accentColor = OtcBadgeText,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("aov_this_year_tile")
                )
            }

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            Spacer(modifier = Modifier.height(10.dp))

            // 2. Historical Tabs: 历周客单价 / 历月客单价 / 历年客单价
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = historyTab == 0,
                        onClick = { historyTab = 0 },
                        label = { Text("历周客单价") },
                        modifier = Modifier.testTag("aov_tab_weekly")
                    )
                }
                item {
                    FilterChip(
                        selected = historyTab == 1,
                        onClick = { historyTab = 1 },
                        label = { Text("历月客单价") },
                        modifier = Modifier.testTag("aov_tab_monthly")
                    )
                }
                item {
                    FilterChip(
                        selected = historyTab == 2,
                        onClick = { historyTab = 2 },
                        label = { Text("历年客单价") },
                        modifier = Modifier.testTag("aov_tab_yearly")
                    )
                }
            }

            if (selected != null) {
                Spacer(modifier = Modifier.height(8.dp))
                // Selected Period Readout Strip
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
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
                                text = "${selected.label}（${selected.subLabel}）客单价",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = if (selected.orderCount > 0) formatCurrency(selected.aov) else "¥0",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "总营收 ${formatCurrency(selected.revenue)}",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${selected.orderCount}单 · ${selected.distinctCustomers}位客户",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // 3. Canvas Bar + Line Chart for active history series
                AovHistoryChart(
                    points = activeSeries,
                    selectedIdx = selectedIdx,
                    onSelectIndex = { selectedIdx = it }
                )

                Spacer(modifier = Modifier.height(12.dp))

                // 4. Compact Period Breakdown List (newest first)
                val nonEmptyOrAll = activeSeries.reversed().let { rev ->
                    val withSales = rev.filter { it.orderCount > 0 }
                    if (withSales.isNotEmpty()) withSales.take(6) else rev.take(4)
                }
                val maxAov = (activeSeries.maxOfOrNull { it.aov } ?: 1.0).coerceAtLeast(1.0)
                nonEmptyOrAll.forEach { pt ->
                    Column(modifier = Modifier.padding(vertical = 4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${pt.label} · ${pt.subLabel}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${formatCurrency(pt.aov)}/单（${pt.orderCount}单）",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = InsuranceBadgeText
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        HorizontalStatBar(
                            fraction = (pt.aov / maxAov).toFloat(),
                            color = MaterialTheme.colorScheme.secondary,
                            height = 6.dp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AovHeadlineTile(
    title: String,
    point: AovPoint,
    deltaPercent: Double?,
    deltaLabel: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = if (point.orderCount > 0) formatCurrency(point.aov) else "¥0",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = accentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "${point.orderCount}单",
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(4.dp))
            AovDeltaTag(deltaPercent = deltaPercent, prefix = deltaLabel)
        }
    }
}

@Composable
private fun AovDeltaTag(deltaPercent: Double?, prefix: String) {
    val (bg, fg, icon, text) = when {
        deltaPercent == null -> AovQuad(
            MaterialTheme.colorScheme.surface,
            MaterialTheme.colorScheme.onSurfaceVariant,
            Icons.Rounded.Remove,
            "${prefix}无基期"
        )
        deltaPercent > 0.0 -> AovQuad(
            OtcBadgeBg,
            OtcBadgeText,
            Icons.AutoMirrored.Rounded.TrendingUp,
            "+${String.format(Locale.CHINA, "%.1f%%", deltaPercent)}"
        )
        deltaPercent < 0.0 -> AovQuad(
            RxBadgeBg,
            RxBadgeText,
            Icons.AutoMirrored.Rounded.TrendingDown,
            String.format(Locale.CHINA, "%.1f%%", deltaPercent)
        )
        else -> AovQuad(
            MaterialTheme.colorScheme.surface,
            MaterialTheme.colorScheme.onSurfaceVariant,
            Icons.Rounded.Remove,
            "持平"
        )
    }

    Surface(shape = RoundedCornerShape(6.dp), color = bg) {
        Row(
            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = fg,
                modifier = Modifier.size(11.dp)
            )
            Spacer(modifier = Modifier.width(2.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = fg,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun AovHistoryChart(
    points: List<AovPoint>,
    selectedIdx: Int,
    onSelectIndex: (Int) -> Unit
) {
    if (points.isEmpty()) return
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val primaryColor = MaterialTheme.colorScheme.primary
    val gridColor = MaterialTheme.colorScheme.outlineVariant
    val surfaceColor = MaterialTheme.colorScheme.surface

    Column(modifier = Modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(126.dp)
                .padding(horizontal = 8.dp)
        ) {
            val w = size.width
            val h = size.height
            val topPad = 12.dp.toPx()
            val bottomPad = 8.dp.toPx()
            val chartH = (h - topPad - bottomPad).coerceAtLeast(1f)
            val maxAov = (points.maxOfOrNull { it.aov } ?: 0.0).coerceAtLeast(50.0)

            for (step in 0..2) {
                val y = topPad + chartH * (step / 2f)
                drawLine(
                    color = gridColor.copy(alpha = 0.5f),
                    start = Offset(0f, y),
                    end = Offset(w, y),
                    strokeWidth = 1.dp.toPx()
                )
            }

            val count = points.size
            val stepX = if (count > 1) w / (count - 1) else w / 2f
            val barW = when {
                count <= 3 -> 28.dp.toPx()
                count <= 6 -> 16.dp.toPx()
                else -> 10.dp.toPx()
            }

            val coords = points.mapIndexed { idx, pt ->
                val x = if (count > 1) {
                    val pad = barW / 2f
                    pad + ((w - barW) * idx / (count - 1).toFloat())
                } else {
                    w / 2f
                }
                val ratio = (pt.aov / maxAov).toFloat().coerceIn(0f, 1f)
                val y = topPad + chartH * (1f - ratio)
                Offset(x, y)
            }

            // Bars representing AOV height
            coords.forEachIndexed { idx, pt ->
                val barH = (topPad + chartH - pt.y).coerceAtLeast(0f)
                val isSel = idx == selectedIdx
                if (barH > 0f) {
                    drawRoundRect(
                        color = if (isSel) secondaryColor else secondaryColor.copy(alpha = 0.28f),
                        topLeft = Offset(pt.x - barW / 2f, pt.y),
                        size = Size(barW, barH),
                        cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                    )
                }
            }

            // Connecting trend line
            if (coords.size >= 2) {
                val path = Path().apply {
                    moveTo(coords.first().x, coords.first().y)
                    for (i in 0 until coords.lastIndex) {
                        val p0 = coords[i]
                        val p1 = coords[i + 1]
                        val midX = (p0.x + p1.x) / 2f
                        cubicTo(midX, p0.y, midX, p1.y, p1.x, p1.y)
                    }
                }
                drawPath(
                    path = path,
                    color = primaryColor,
                    style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
            }

            // Dots
            coords.forEachIndexed { idx, pt ->
                val isSel = idx == selectedIdx
                drawCircle(color = surfaceColor, radius = if (isSel) 5.5.dp.toPx() else 3.2.dp.toPx(), center = pt)
                drawCircle(
                    color = if (isSel) secondaryColor else primaryColor,
                    radius = if (isSel) 3.8.dp.toPx() else 2.2.dp.toPx(),
                    center = pt
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Scrollable 48dp tappable period chips
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            itemsIndexed(points) { idx, pt ->
                val isSel = idx == selectedIdx
                Box(
                    modifier = Modifier
                        .height(48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onSelectIndex(idx) }
                        .testTag("aov_period_chip_${pt.key}"),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isSel) MaterialTheme.colorScheme.secondaryContainer else Color.Transparent
                    ) {
                        Text(
                            text = pt.label,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal
                            ),
                            color = if (isSel) {
                                MaterialTheme.colorScheme.onSecondaryContainer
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
}

private data class AovQuad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
