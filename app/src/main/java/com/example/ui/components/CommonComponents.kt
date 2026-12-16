package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.theme.BurnishedGold
import com.example.ui.theme.CelestialIndigo
import com.example.ui.theme.DeepJade
import com.example.ui.theme.TerracottaClay

@Composable
fun StudioCard(
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            content = content
        )
    }
}

@Composable
fun PillBadge(
    text: String,
    containerColor: Color = MaterialTheme.colorScheme.primaryContainer,
    contentColor: Color = MaterialTheme.colorScheme.onPrimaryContainer,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = containerColor
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = contentColor,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
        )
    }
}

@Composable
fun SectionHeader(
    title: String,
    subtitle: String? = null,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        if (trailing != null) {
            Spacer(Modifier.width(8.dp))
            trailing()
        }
    }
}

@Composable
fun EmptyFacilityCard(
    icon: ImageVector,
    title: String,
    body: String,
    action: (@Composable () -> Unit)? = null
) {
    StudioCard(containerColor = MaterialTheme.colorScheme.surfaceContainerLow) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(48.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(
                    body,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        if (action != null) {
            Spacer(Modifier.height(4.dp))
            action()
        }
    }
}

/**
 * Custom Canvas rendering the 9 Human Design centers & subtle connecting channels
 * based on the user's defined centers.
 */
@Composable
fun BodyGraphMiniCanvas(
    definedCenters: List<String>,
    modifier: Modifier = Modifier
) {
    val active = definedCenters.map { it.lowercase() }.toSet()
    val outlineColor = MaterialTheme.colorScheme.outline
    val inactiveFill = MaterialTheme.colorScheme.surfaceVariant
    val channelColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w * 0.5f

        val head = Offset(cx, h * 0.10f)
        val ajna = Offset(cx, h * 0.24f)
        val throat = Offset(cx, h * 0.40f)
        val gCenter = Offset(cx, h * 0.56f)
        val heart = Offset(cx + w * 0.22f, h * 0.60f)
        val spleen = Offset(cx - w * 0.28f, h * 0.72f)
        val solar = Offset(cx + w * 0.28f, h * 0.72f)
        val sacral = Offset(cx, h * 0.75f)
        val root = Offset(cx, h * 0.90f)

        val connections = listOf(
            head to ajna,
            ajna to throat,
            throat to gCenter,
            throat to spleen,
            throat to solar,
            gCenter to sacral,
            gCenter to heart,
            spleen to sacral,
            spleen to root,
            sacral to root,
            solar to root
        )
        connections.forEach { (a, b) ->
            drawLine(
                color = channelColor,
                start = a,
                end = b,
                strokeWidth = 2.5f
            )
        }

        fun centerColor(name: String, activeColor: Color): Color =
            if (active.any { it.contains(name.lowercase()) }) activeColor else inactiveFill

        fun drawTriangle(center: Offset, r: Float, pointUp: Boolean, fill: Color) {
            val path = Path().apply {
                if (pointUp) {
                    moveTo(center.x, center.y - r)
                    lineTo(center.x - r, center.y + r * 0.75f)
                    lineTo(center.x + r, center.y + r * 0.75f)
                } else {
                    moveTo(center.x, center.y + r)
                    lineTo(center.x - r, center.y - r * 0.75f)
                    lineTo(center.x + r, center.y - r * 0.75f)
                }
                close()
            }
            drawPath(path, color = fill)
            drawPath(path, color = outlineColor, style = Stroke(width = 2f))
        }

        fun drawDiamond(center: Offset, r: Float, fill: Color) {
            val path = Path().apply {
                moveTo(center.x, center.y - r)
                lineTo(center.x + r, center.y)
                lineTo(center.x, center.y + r)
                lineTo(center.x - r, center.y)
                close()
            }
            drawPath(path, color = fill)
            drawPath(path, color = outlineColor, style = Stroke(width = 2f))
        }

        fun drawSquare(center: Offset, r: Float, fill: Color) {
            val topLeft = Offset(center.x - r * 0.85f, center.y - r * 0.85f)
            val sz = androidx.compose.ui.geometry.Size(r * 1.7f, r * 1.7f)
            drawRect(color = fill, topLeft = topLeft, size = sz)
            drawRect(color = outlineColor, topLeft = topLeft, size = sz, style = Stroke(width = 2f))
        }

        val unit = minOf(w, h) * 0.085f
        drawTriangle(head, unit, pointUp = true, fill = centerColor("head", BurnishedGold))
        drawTriangle(ajna, unit, pointUp = false, fill = centerColor("ajna", DeepJade))
        drawSquare(throat, unit, fill = centerColor("throat", CelestialIndigo))
        drawDiamond(gCenter, unit * 1.05f, fill = centerColor("g", BurnishedGold))
        drawTriangle(heart, unit * 0.82f, pointUp = true, fill = centerColor("heart", TerracottaClay))
        drawTriangle(spleen, unit * 0.9f, pointUp = true, fill = centerColor("spleen", DeepJade))
        drawTriangle(solar, unit * 0.9f, pointUp = true, fill = centerColor("solar", TerracottaClay))
        drawSquare(sacral, unit, fill = centerColor("sacral", TerracottaClay))
        drawSquare(root, unit, fill = centerColor("root", DeepJade))
    }
}

@Composable
fun GrowthStageMeter(stage: Int) {
    val stages = listOf("Seed", "Sprout", "Bloom", "Harvest")
    Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        stages.forEachIndexed { idx, label ->
            val reached = idx + 1 <= stage
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = if (reached) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = if (reached) FontWeight.Bold else FontWeight.Normal,
                    color = if (reached) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
    }
}
