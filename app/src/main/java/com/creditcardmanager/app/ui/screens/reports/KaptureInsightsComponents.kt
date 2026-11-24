package com.creditcardmanager.app.ui.screens.reports

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.creditcardmanager.app.domain.calculation.CurrencyFormatter
import com.creditcardmanager.app.domain.model.Category
import com.creditcardmanager.app.ui.theme.KaptureAmberWarning
import com.creditcardmanager.app.ui.theme.KaptureLightPurple
import com.creditcardmanager.app.ui.theme.KaptureOrangeAccent
import com.creditcardmanager.app.ui.theme.KapturePinkAccent
import com.creditcardmanager.app.ui.theme.KapturePrimaryPurple
import com.creditcardmanager.app.ui.theme.KaptureSecondaryPurple
import com.creditcardmanager.app.ui.theme.KaptureTealSuccess

enum class InsightsPeriodPill(val label: String, val subtitle: String) {
    SEVEN_DAYS("7D", "Last 7 days"),
    FOUR_WEEKS("4W", "Last 4 weeks"),
    THREE_MONTHS("3M", "Last 3 months"),
    SIX_MONTHS("6M", "Last 6 months"),
    ONE_YEAR("1Y", "Last 1 year")
}

val KAPTURE_INSIGHTS_CHART_COLORS = listOf(
    KaptureSecondaryPurple, // #965CFF
    KaptureOrangeAccent,    // #FF7A00
    KapturePinkAccent,      // #E83EB5
    KaptureTealSuccess,     // #16B89A
    KaptureAmberWarning,    // #FFB547
    Color(0xFF6366F1),      // Indigo
    Color(0xFF06B6D4)       // Cyan
)

/**
 * Period selector pills (7D, 4W, 3M, 6M, 1Y) matching reference screenshot.
 */
@Composable
fun InsightsPeriodSelector(
    selectedPeriod: InsightsPeriodPill,
    onPeriodSelected: (InsightsPeriodPill) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        InsightsPeriodPill.values().forEach { period ->
            val isSelected = period == selectedPeriod
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = if (isSelected) KapturePrimaryPurple else MaterialTheme.colorScheme.surface,
                border = BorderStroke(
                    1.dp,
                    if (isSelected) KapturePrimaryPurple else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                ),
                modifier = Modifier
                    .weight(1f)
                    .clickable { onPeriodSelected(period) }
            ) {
                Box(
                    modifier = Modifier.padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = period.label,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 13.sp,
                            color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                }
            }
        }
    }
}

/**
 * "Your spending" Card matching reference screenshots 2 and 3:
 * - Top Left: Total Spend (Formatted currency) & Period subtitle (e.g. "Last 7 days")
 * - Top Right: Highest Day (Formatted currency) & Day label (e.g. "Thu, 22 Oct")
 * - Spending Trend Line Chart with smooth curve, dots, and gradient area.
 */
@Composable
fun YourSpendingCard(
    totalSpendMinor: Long,
    periodSubtitle: String,
    highestDaySpendMinor: Long,
    highestDayLabel: String,
    trendPoints: List<Pair<String, Long>>,
    currencySymbol: String,
    currencyCode: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
        tonalElevation = 2.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(18.dp)
        ) {
            // Header: Total Spend & Highest Day
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                // Left: Total Spend
                Column {
                    Text(
                        text = "Total spend",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 12.sp
                        )
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = CurrencyFormatter.format(totalSpendMinor, currencySymbol, currencyCode),
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground,
                            fontSize = 26.sp
                        )
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = periodSubtitle,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 11.5.sp
                        )
                    )
                }

                // Right: Highest Day
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "Highest day",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 12.sp
                        )
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = CurrencyFormatter.format(highestDaySpendMinor, currencySymbol, currencyCode),
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground,
                            fontSize = 20.sp
                        )
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = highestDayLabel.ifBlank { "—" },
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 11.5.sp
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            // Spending Trend Line Chart
            SpendingTrendLineChart(
                points = trendPoints,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
            )

            Spacer(modifier = Modifier.height(10.dp))

            // X-Axis Day/Period Labels
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                trendPoints.forEach { (label, _) ->
                    Text(
                        text = label,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

/**
 * Spending trend line chart with smooth cubic bezier curve, data dots, and purple gradient area.
 */
@Composable
fun SpendingTrendLineChart(
    points: List<Pair<String, Long>>,
    modifier: Modifier = Modifier,
    lineColor: Color = KaptureSecondaryPurple,
    pointColor: Color = KaptureSecondaryPurple
) {
    val animProgress by animateFloatAsState(
        targetValue = 1f,
        animationSpec = tween(durationMillis = 850, easing = FastOutSlowInEasing),
        label = "spendingChartAnim"
    )

    Canvas(modifier = modifier) {
        if (points.isEmpty()) return@Canvas

        val maxVal = points.maxOfOrNull { it.second }?.takeIf { it > 0L } ?: 100_000L
        val width = size.width
        val height = size.height
        val paddingHorizontal = 16.dp.toPx()
        val paddingTop = 12.dp.toPx()
        val paddingBottom = 16.dp.toPx()
        val graphWidth = width - (paddingHorizontal * 2f)
        val graphHeight = height - paddingTop - paddingBottom

        // Draw 3 subtle horizontal gridlines
        val gridLineColor = Color.Gray.copy(alpha = 0.15f)
        repeat(3) { i ->
            val y = paddingTop + (graphHeight / 2f) * i
            drawLine(
                color = gridLineColor,
                start = Offset(paddingHorizontal, y),
                end = Offset(width - paddingHorizontal, y),
                strokeWidth = 1.dp.toPx()
            )
        }

        // Calculate (x, y) coordinates for each point
        val coords = points.mapIndexed { index, (_, amount) ->
            val x = if (points.size > 1) {
                paddingHorizontal + (index.toFloat() / (points.size - 1).toFloat()) * graphWidth
            } else {
                width / 2f
            }
            val normalized = (amount.toFloat() / maxVal.toFloat()).coerceIn(0f, 1f) * animProgress
            val y = paddingTop + graphHeight - (normalized * graphHeight)
            Offset(x, y)
        }

        // Build smooth cubic bezier path
        val strokePath = Path()
        val fillPath = Path()

        if (coords.isNotEmpty()) {
            strokePath.moveTo(coords[0].x, coords[0].y)
            fillPath.moveTo(coords[0].x, coords[0].y)

            for (i in 0 until coords.size - 1) {
                val p0 = coords[i]
                val p1 = coords[i + 1]
                val controlX1 = p0.x + (p1.x - p0.x) / 2f
                val controlY1 = p0.y
                val controlX2 = p0.x + (p1.x - p0.x) / 2f
                val controlY2 = p1.y

                strokePath.cubicTo(controlX1, controlY1, controlX2, controlY2, p1.x, p1.y)
                fillPath.cubicTo(controlX1, controlY1, controlX2, controlY2, p1.x, p1.y)
            }

            // Close fill path to bottom of chart
            fillPath.lineTo(coords.last().x, height - paddingBottom)
            fillPath.lineTo(coords.first().x, height - paddingBottom)
            fillPath.close()

            // 1. Draw gradient fill under curve
            drawPath(
                path = fillPath,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        lineColor.copy(alpha = 0.28f),
                        lineColor.copy(alpha = 0.04f),
                        Color.Transparent
                    ),
                    startY = paddingTop,
                    endY = height - paddingBottom
                )
            )

            // 2. Draw smooth stroke line
            drawPath(
                path = strokePath,
                color = lineColor,
                style = Stroke(
                    width = 3.dp.toPx(),
                    cap = StrokeCap.Round
                )
            )

            // 3. Draw circular dots on points
            coords.forEach { pt ->
                // Outer glow / border
                drawCircle(
                    color = pointColor,
                    radius = 5.dp.toPx(),
                    center = pt
                )
                // Inner center dot
                drawCircle(
                    color = Color.White,
                    radius = 2.dp.toPx(),
                    center = pt
                )
            }
        }
    }
}

/**
 * "Weekdays and weekends" Section matching reference screenshots 2 and 3.
 * Two equal-width cards side by side:
 * - Left card: Weekdays (Average spend per day)
 * - Right card: Weekends (Average spend per day)
 */
@Composable
fun WeekdaysWeekendsCard(
    weekdaysAvgSpendMinor: Long,
    weekendsAvgSpendMinor: Long,
    currencySymbol: String,
    currencyCode: String,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = "Weekdays and weekends",
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                fontSize = 17.sp
            )
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Weekdays Card
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
                tonalElevation = 2.dp,
                modifier = Modifier.weight(1f)
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Text(
                        text = "Weekdays",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 12.sp
                        )
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = CurrencyFormatter.format(weekdaysAvgSpendMinor, currencySymbol, currencyCode),
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground,
                            fontSize = 19.sp
                        )
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "average per day",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 11.sp
                        )
                    )
                }
            }

            // Weekends Card
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
                tonalElevation = 2.dp,
                modifier = Modifier.weight(1f)
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Text(
                        text = "Weekends",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 12.sp
                        )
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = CurrencyFormatter.format(weekendsAvgSpendMinor, currencySymbol, currencyCode),
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground,
                            fontSize = 19.sp
                        )
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "average per day",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 11.sp
                        )
                    )
                }
            }
        }
    }
}

/**
 * "Where your money went" Card matching reference screenshots 2 and 3:
 * - Header: "Where your money went" & period label with right chevron
 * - Donut Chart on left with category slices, center hole showing "Top", Category Name, and Percentage.
 * - Ranked category list on right with colored circles and percentages.
 */
@Composable
fun WhereYourMoneyWentCard(
    categoryTotals: List<Pair<Category, Long>>,
    totalPurchasesMinor: Long,
    periodLabel: String,
    onSeeAllCategories: () -> Unit,
    modifier: Modifier = Modifier
) {
    val animatedProgress by animateFloatAsState(
        targetValue = 1f,
        animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing),
        label = "donutChartAnim"
    )

    val topCategory = categoryTotals.firstOrNull()
    val topPercentage = if (totalPurchasesMinor > 0L && topCategory != null) {
        ((topCategory.second.toFloat() / totalPurchasesMinor.toFloat()) * 100f).toInt()
    } else 0

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
        tonalElevation = 2.dp,
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onSeeAllCategories)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            // Header with Right Chevron
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Where your money went",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground,
                            fontSize = 17.sp
                        )
                    )
                    Text(
                        text = periodLabel,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 11.5.sp
                        )
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
                    contentDescription = "View all",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(15.dp)
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            if (categoryTotals.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No categorized transactions recorded for this period.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Left: Donut Chart
                    Box(
                        modifier = Modifier.size(140.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.size(130.dp)) {
                            val strokeWidth = 18.dp.toPx()
                            val radius = (size.minDimension - strokeWidth) / 2f
                            val centerOffset = Offset(size.width / 2f, size.height / 2f)

                            var currentAngle = -90f

                            categoryTotals.take(5).forEachIndexed { index, (_, sum) ->
                                val color = KAPTURE_INSIGHTS_CHART_COLORS[index % KAPTURE_INSIGHTS_CHART_COLORS.size]
                                val sweep = if (totalPurchasesMinor > 0L) {
                                    (sum.toFloat() / totalPurchasesMinor.toFloat()) * 360f * animatedProgress
                                } else 0f

                                if (sweep > 0.5f) {
                                    drawArc(
                                        color = color,
                                        startAngle = currentAngle,
                                        sweepAngle = sweep,
                                        useCenter = false,
                                        topLeft = Offset(centerOffset.x - radius, centerOffset.y - radius),
                                        size = Size(radius * 2f, radius * 2f),
                                        style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
                                    )
                                    currentAngle += sweep
                                }
                            }
                        }

                        // Center Hole text: "Top", Category Name, Percentage
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "Top",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 10.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                            Text(
                                text = topCategory?.first?.name ?: "Spends",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.5.sp,
                                    color = MaterialTheme.colorScheme.onBackground
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "$topPercentage%",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 14.sp,
                                    color = KapturePrimaryPurple
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    // Right: Category List with percentage
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        categoryTotals.take(4).forEachIndexed { index, (cat, sum) ->
                            val color = KAPTURE_INSIGHTS_CHART_COLORS[index % KAPTURE_INSIGHTS_CHART_COLORS.size]
                            val pct = if (totalPurchasesMinor > 0L) {
                                ((sum.toFloat() / totalPurchasesMinor.toFloat()) * 100f).toInt()
                            } else 0

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(color)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = cat.name,
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.onSurface
                                        ),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Text(
                                    text = "$pct%",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Functional "Ask Me" Financial Assistant Bottom Sheet.
 * Directly answers the user's spending queries using live calculated data.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AskMeAssistantBottomSheet(
    onDismiss: () -> Unit,
    totalSpendingFormatted: String,
    highestCategoryName: String,
    highestCategoryPercentage: Int,
    creditUtilizationPercentage: Float,
    urgentBillText: String?,
    bestCardNickname: String?
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        dragHandle = null
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Sheet Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(KaptureLightPurple),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = KapturePrimaryPurple,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "Kapture Assistant",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        )
                        Text(
                            text = "Instant answers about your money & cards",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 11.5.sp
                            )
                        )
                    }
                }

                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Close")
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

            // Insight 1: Current Spending
            AssistantInsightCard(
                icon = Icons.AutoMirrored.Filled.TrendingUp,
                iconTint = KaptureSecondaryPurple,
                question = "How's my spending this period?",
                answer = "You have spent a total of $totalSpendingFormatted. Your highest spending was in $highestCategoryName ($highestCategoryPercentage% of total)."
            )

            // Insight 2: Credit Score & Utilization
            AssistantInsightCard(
                icon = if (creditUtilizationPercentage <= 30f) Icons.Default.CheckCircle else Icons.Default.Warning,
                iconTint = if (creditUtilizationPercentage <= 30f) KaptureTealSuccess else KaptureAmberWarning,
                question = "How is my credit utilization?",
                answer = if (creditUtilizationPercentage <= 30f) {
                    "Great job! Your credit utilization is ${"%.1f".format(creditUtilizationPercentage)}%, well within the safe 30% boundary to protect your credit score."
                } else {
                    "Your credit utilization is ${"%.1f".format(creditUtilizationPercentage)}%. Paying down current balances before statement generation will help optimize your credit score."
                }
            )

            // Insight 3: Upcoming Due Dates
            if (urgentBillText != null) {
                AssistantInsightCard(
                    icon = Icons.Default.DateRange,
                    iconTint = KaptureAmberWarning,
                    question = "Any upcoming payment deadlines?",
                    answer = urgentBillText
                )
            }

            // Insight 4: Best Card to Swipe
            if (bestCardNickname != null) {
                AssistantInsightCard(
                    icon = Icons.Default.CreditCard,
                    iconTint = KapturePrimaryPurple,
                    question = "Which card should I swipe today?",
                    answer = "Swipe $bestCardNickname today to maximize your interest-free grace period based on your billing schedules."
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun AssistantInsightCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconTint: Color,
    question: String,
    answer: String
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(iconTint.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(18.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = question,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 13.sp
                    )
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = answer,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 12.sp,
                        lineHeight = 16.sp
                    )
                )
            }
        }
    }
}
