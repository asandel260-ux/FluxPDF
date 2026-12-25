package com.example.ui.home

import com.example.ui.theme.underWhite
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.*

val Night = Color(0xFF0A0912)
val Panel = Color(0xFF1B1928)
val Pink = Color(0xFFFF4D94)
val Violet = Color(0xFF8A2CF6)
val ReaderNight = darkColorScheme(
    primary = Pink, onPrimary = Color.White,
    primaryContainer = Color(0xFF3B2466), onPrimaryContainer = Color.White,
    background = Night, surface = Night, onSurface = Color(0xFFF4F3F8),
    onSurfaceVariant = Color(0xFFA9A6BC), surfaceContainerHigh = Panel,
    surfaceContainerLow = Panel, outline = Color(0xFF4A4666),
)
private val ArtColors = listOf(
    0xFF8A2CF6 to 0xFFFF2D8A, 0xFF12B5A5 to 0xFF14235C,
    0xFFFF9A1F to 0xFFB3124F, 0xFF2F9BFF to 0xFF0A0E38,
)

/** Cover art drawn from the title, so every document looks distinct even if page 1 is blank. */
@Composable
fun DocArt(title: String, modifier: Modifier) {
    val h = title.hashCode() and 0x7fffffff
    Canvas(modifier.clipToBounds()) {
        val (a, b) = ArtColors[h % 4]
        drawRect(Brush.linearGradient(listOf(Color(a).underWhite(3f), Color(b).underWhite(3f)), Offset.Zero, Offset(size.width, size.height)))
        val u = if (size.height > 900f) size.width / 100f else size.maxDimension / 100f
        when ((h / 4) % 4) {
            0 -> for (k in 1..if (size.height > 900f) 520 else 170) {
                val t = k * 2.39996f
                val d = 4.2f * sqrt(k.toFloat()) * u
                drawCircle(Color.White.copy(alpha = (1f - k / 620f)), (.5f + (k % 170) / 190f) * u * .7f,
                    Offset(size.width * .62f + d * cos(t), size.height * .36f + d * sin(t)))
            }
            1 -> for (k in 0..10) {
                val y = size.height * (.2f + k * .05f)
                val rise = (22 - k * 2) * u
                val wave = Path().apply {
                    moveTo(0f, y)
                    quadraticBezierTo(size.width * .25f, y - rise, size.width * .5f, y)
                    quadraticBezierTo(size.width * .75f, y + rise, size.width, y)
                }
                drawPath(wave, Color.White.copy(alpha = .12f + k * .05f), style = Stroke(.5f * u))
            }
            2 -> for (k in 1..7) drawCircle(Color(0xFFFFE7B0).copy(alpha = 1f - k * .11f), k * 7f * u,
                Offset(size.width * .75f - k * 2 * u, size.height * .22f + k * 3 * u), style = Stroke(1.6f * u))
            else -> rotate(24f) {
                for (k in 0..6) drawRoundRect(Color.White.copy(alpha = .08f + k * .06f),
                    Offset((k * 18 - 10) * u, size.height * .25f - k * 8 * u),
                    Size(9 * u, size.height), CornerRadius(4 * u))
            }
        }
    }
}

class Tab(val icon: ImageVector, val label: String, val tag: String, val on: Boolean, val click: () -> Unit)

/** A floating pill of tabs with one round action beside it. */
@Composable
fun FloatingTabs(tabs: List<Tab>, action: Tab, modifier: Modifier = Modifier) {
    Row(
        modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val pill = RoundedCornerShape(40.dp)
        Row(
            Modifier.weight(1f).height(64.dp).clip(pill).background(Panel)
                .border(1.dp, Color.White.copy(alpha = .14f), pill).padding(6.dp),
        ) {
            tabs.forEach { t ->
                val tint = if (t.on) Color.White else Color(0xFFBDBAD0)
                Column(
                    Modifier.weight(1f).fillMaxHeight().clip(pill)
                        .background(if (t.on) Color.White.copy(alpha = .14f) else Color.Transparent)
                        .clickable(onClick = t.click).testTag(t.tag),
                    Arrangement.Center,
                    Alignment.CenterHorizontally,
                ) {
                    Icon(t.icon, null, Modifier.size(22.dp), tint)
                    Text(t.label, fontSize = 10.sp, color = tint)
                }
            }
        }
        Box(
            Modifier.size(64.dp).clip(CircleShape).background(Brush.linearGradient(listOf(Violet, Pink)))
                .clickable(onClick = action.click).testTag(action.tag),
            Alignment.Center,
        ) { Icon(action.icon, action.label, tint = Color.White) }
    }
}
