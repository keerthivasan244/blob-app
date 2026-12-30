package com.blobapp.blob

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.IndicationNodeFactory
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.material3.ripple
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.node.DelegatableNode
import androidx.compose.ui.node.DelegatingNode
import kotlinx.coroutines.launch
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// ---------------------------------------------------------------- Colours

object Palette {
    // the themed colours follow the chosen theme (see [Themes]); reading them in a composable
    // recomposes it when the theme changes
    private val t get() = Themes.current
    val Lavender get() = t.bg          // the app background
    val Scene get() = t.scene
    val SceneDeep get() = t.sceneDeep
    val Ink get() = t.ink
    val Muted get() = t.muted
    val Plum get() = t.accent          // the accent (buttons, selections)
    val PlumDark get() = t.accentDark
    val Lilac get() = t.chip
    val LilacLine get() = t.line
    val LilacSoft get() = t.soft
    val Periwinkle get() = t.second
    val Card get() = t.card
    val Cream get() = t.paper
    // the meaning colours (good, warning, reward) stay the same in every theme
    val PeachTint = Color(0xFFFFF1E8)
    val PeachDeep = Color(0xFFFFE3D2)
    val Orange = Color(0xFFA6431A)
    val MintTint = Color(0xFFDDF3E8)
    val MintBg = Color(0xFFEAF6EF)
    val MintText = Color(0xFF1F7A50)
    val Mint = Color(0xFF7FD3A6)
    val Rose = Color(0xFFA0294F)
    val RoseTint = Color(0xFFFFD9E4)
    val Butter = Color(0xFFFFF4CC)
}

// ---------------------------------------------------------------- Type

val Fredoka = FontFamily(
    Font(R.font.fredoka_semibold, FontWeight.SemiBold),
    Font(R.font.fredoka_bold, FontWeight.Bold),
)

val Nunito = FontFamily(
    Font(R.font.nunito_semibold, FontWeight.SemiBold),
    Font(R.font.nunito_bold, FontWeight.Bold),
    Font(R.font.nunito_extrabold, FontWeight.ExtraBold),
)

object Type {
    val Title get() = TextStyle(fontFamily = Fredoka, fontWeight = FontWeight.Bold, fontSize = 30.sp, letterSpacing = (-0.5).sp, color = Palette.Ink)
    val Heading get() = TextStyle(fontFamily = Fredoka, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = Palette.Ink)
    val Section get() = TextStyle(fontFamily = Fredoka, fontWeight = FontWeight.SemiBold, fontSize = 18.sp, color = Palette.Ink)
    val Body get() = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, lineHeight = 21.sp, color = Palette.Ink)
    val BodyBold get() = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp, lineHeight = 21.sp, color = Palette.Ink)
    val Small get() = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = 13.sp, lineHeight = 18.sp, color = Palette.Muted)
    val Label get() = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp, color = Palette.Ink)
    val Big get() = TextStyle(fontFamily = Fredoka, fontWeight = FontWeight.Bold, fontSize = 26.sp, color = Palette.Ink)
}

@Composable
fun BlobTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Palette.Plum,
            onPrimary = Color.White,
            background = Palette.Lavender,
            surface = Color.White,
            onSurface = Palette.Ink,
        ),
    ) {
        // Every button press gives a soft, short tick (on top of the usual ripple).
        CompositionLocalProvider(LocalIndication provides TapSoundIndication, content = content)
    }
}

/** The normal Material ripple, plus [Sound.tap] when a press is released (not when it is cancelled). */
private object TapSoundIndication : IndicationNodeFactory {
    private val rippleFactory = ripple()
    override fun create(interactionSource: InteractionSource): DelegatableNode =
        TapSoundNode(interactionSource, rippleFactory.create(interactionSource))
    override fun equals(other: Any?) = other === this
    override fun hashCode() = 0x7A9
}

private class TapSoundNode(private val source: InteractionSource, ripple: DelegatableNode) : DelegatingNode() {
    init { delegate(ripple) }
    override fun onAttach() {
        coroutineScope.launch {
            source.interactions.collect { if (it is PressInteraction.Release) Sound.tap() }
        }
    }
}

// ---------------------------------------------------------------- Icons (rounded line icons)

private fun lineIcon(name: String, vararg paths: String): ImageVector {
    val builder = ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    )
    paths.forEach { d ->
        builder.addPath(
            pathData = addPathNodes(d),
            fill = null,
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 2.2f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        )
    }
    return builder.build()
}

object Icons {
    val Home = lineIcon("home", "M3 11l9-7 9 7v9a1 1 0 0 1-1 1h-5v-6h-6v6H4a1 1 0 0 1-1-1z")
    val Timer = lineIcon("timer", "M12 5a8 8 0 1 0 0.01 0", "M12 9v4l2.5 2.5M9 2h6")
    val Tasks = lineIcon("tasks", "M9 6h11M9 12h11M9 18h11", "M3.5 6l1.2 1.2L7 5M3.5 12l1.2 1.2L7 11M3.5 18l1.2 1.2L7 17")
    val Blob = lineIcon("blob", "M12 4c5 0 8 3.5 8 8.5S16.5 20 12 20s-8-2.5-8-7.5S7 4 12 4z", "M9.5 11.5h0.01M14.5 11.5h0.01")
    val Friends = lineIcon("friends", "M9 4.5a3.5 3.5 0 1 0 0.01 0", "M2.5 20a6.5 6.5 0 0 1 13 0", "M16 4.5a3.5 3.5 0 0 1 0 7M18 14a6 6 0 0 1 3.5 6")
    val Shield = lineIcon("shield", "M12 3l7 3v5c0 5-3 8-7 10-4-2-7-5-7-10V6z", "M9 12l2 2 4-4")
    val Back = lineIcon("back", "M15 5l-7 7 7 7")
    val Plus = lineIcon("plus", "M12 5v14M5 12h14")
    val Check = lineIcon("check", "M5 12l5 5L20 7")
    val WalkAway = lineIcon("walk", "M9 14l-4-4 4-4", "M5 10h9a5 5 0 0 1 0 10h-2")
    val Lock = lineIcon("lock", "M5 11h14v10H5z", "M8 11V8a4 4 0 0 1 8 0v3")
    val Share = lineIcon("share", "M12 3v12M7 8l5-5 5 5M5 14v5a2 2 0 0 0 2 2h10a2 2 0 0 0 2-2v-5")
    val Trash = lineIcon("trash", "M4 7h16M10 11v6M14 11v6M6 7l1 13h10l1-13M9 7V4h6v3")
    val Heart = lineIcon("heart", "M20.8 5.6a5 5 0 0 0-7.1 0L12 7.3l-1.7-1.7a5 5 0 0 0-7.1 7.1L12 21.5l8.8-8.8a5 5 0 0 0 0-7.1z")
    val Sprout = lineIcon("sprout", "M12 21c-4-3-7-6-7-10a7 7 0 0 1 14 0c0 4-3 7-7 10z", "M12 14V8M9 11l3-3 3 3")
    val PauseCircle = lineIcon("pausec", "M12 3a9 9 0 1 0 0.01 0", "M9 9v6M15 9v6")
    val Clock = lineIcon("clock", "M12 3a9 9 0 1 0 0.01 0", "M12 7v5l3 2")
    val Star = lineIcon("star", "M12 3l2.6 5.6 6 .7-4.5 4.1 1.2 6L12 16.5 6.7 19.4l1.2-6L3.4 9.3l6-.7z")
    val AddFriend = lineIcon("addfriend", "M9 4.5a3.5 3.5 0 1 0 0.01 0", "M2.5 20a6.5 6.5 0 0 1 13 0M19 8v6M16 11h6")
    val Pencil = lineIcon("pencil", "M4 20h4L19 9l-4-4L4 16z", "M13.5 6.5l4 4")
}

@Composable
fun LineIcon(icon: ImageVector, tint: Color, size: Dp = 22.dp, contentDescription: String? = null) {
    Icon(icon, contentDescription = contentDescription?.let { tr(it) }, tint = tint, modifier = Modifier.size(size))
}

// ---------------------------------------------------------------- Building blocks

@Composable
fun BlobCard(
    modifier: Modifier = Modifier,
    color: Color = Palette.Card,
    padding: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(22.dp)
    var m = modifier.fillMaxWidth().clip(shape).background(color)
    if (onClick != null) m = m.clickable(role = Role.Button, onClick = onClick)
    Column(m.padding(padding), content = content)
}

@Composable
fun PrimaryButton(text: String, modifier: Modifier = Modifier, enabled: Boolean = true, onClick: () -> Unit) {
    val shape = RoundedCornerShape(20.dp)
    Box(
        modifier
            .fillMaxWidth()
            .height(56.dp)
            .shadow(if (enabled) 10.dp else 0.dp, shape, ambientColor = Palette.Plum, spotColor = Palette.Plum)
            .clip(shape)
            .background(if (enabled) Palette.Plum else Palette.Periwinkle)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, style = TextStyle(fontFamily = Fredoka, fontWeight = FontWeight.SemiBold, fontSize = 18.sp, color = Color.White))
    }
}

@Composable
fun SoftButton(
    text: String,
    modifier: Modifier = Modifier,
    subtext: String? = null,
    height: Dp = 52.dp,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(18.dp)
    Column(
        modifier
            .heightIn(min = height)
            .clip(shape)
            .background(Palette.Card)
            .border(2.dp, Palette.LilacLine, shape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(text, style = Type.BodyBold.copy(fontSize = 14.sp), textAlign = TextAlign.Center)
        if (subtext != null) Text(subtext, style = Type.Small.copy(fontSize = 12.sp))
    }
}

@Composable
fun Pill(text: String, background: Color, color: Color, modifier: Modifier = Modifier) {
    Text(
        text,
        style = Type.Label.copy(fontSize = 12.sp, color = color),
        modifier = modifier.clip(RoundedCornerShape(50)).background(background).padding(horizontal = 9.dp, vertical = 3.dp),
    )
}

@Composable
fun IconLabel(icon: ImageVector, text: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        LineIcon(icon, color, 16.dp)
        Text(text, style = Type.Label.copy(color = color))
    }
}

@Composable
fun SquareIconButton(icon: ImageVector, contentDescription: String, onClick: () -> Unit) {
    Box(
        Modifier
            .size(48.dp)
            .shadow(6.dp, RoundedCornerShape(16.dp), ambientColor = Palette.Ink.copy(alpha = 0.2f), spotColor = Palette.Ink.copy(alpha = 0.2f))
            .clip(RoundedCornerShape(16.dp))
            .background(Palette.Card)
            .clickable(role = Role.Button, onClickLabel = contentDescription, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        LineIcon(icon, Palette.Plum, 22.dp, contentDescription)
    }
}

@Composable
fun BackLink(label: String, onClick: () -> Unit) {
    Row(
        Modifier
            .heightIn(min = 44.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(end = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        LineIcon(Icons.Back, Palette.Plum, 18.dp)
        Text(label, style = Type.Label.copy(fontSize = 14.sp, color = Palette.Plum))
    }
}

@Composable
fun ProgressBar(fraction: Float, modifier: Modifier = Modifier, height: Dp = 10.dp, track: Color = Palette.Scene) {
    Box(modifier.fillMaxWidth().height(height).clip(RoundedCornerShape(50)).background(track)) {
        Box(
            Modifier
                .fillMaxWidth(fraction.coerceIn(0f, 1f))
                .height(height)
                .clip(RoundedCornerShape(50))
                .background(Palette.Plum)
        )
    }
}

/** A selectable segment in a row of options. */
@Composable
fun RowScope.Segment(title: String, subtitle: String?, selected: Boolean, onClick: () -> Unit) {
    Column(
        Modifier
            .weight(1f)
            .height(50.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(if (selected) Palette.Plum else Color.White)
            .clickable(role = Role.RadioButton, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(title, style = Type.BodyBold.copy(fontSize = 14.sp, color = if (selected) Color.White else Palette.Ink))
        if (subtitle != null) {
            Text(subtitle, style = Type.Small.copy(fontSize = 11.sp, color = if (selected) Color.White else Palette.Muted))
        }
    }
}

// ---------------------------------------------------------------- Scenery

/** Four-point sparkle, centred on [center]. */
fun DrawScope.sparkle(center: Offset, size: Float, color: Color) {
    val s = size / 2f
    val p = Path().apply {
        moveTo(center.x, center.y - s)
        cubicTo(center.x + s * 0.08f, center.y - s * 0.4f, center.x + s * 0.4f, center.y - s * 0.08f, center.x + s, center.y)
        cubicTo(center.x + s * 0.4f, center.y + s * 0.08f, center.x + s * 0.08f, center.y + s * 0.4f, center.x, center.y + s)
        cubicTo(center.x - s * 0.08f, center.y + s * 0.4f, center.x - s * 0.4f, center.y + s * 0.08f, center.x - s, center.y)
        cubicTo(center.x - s * 0.4f, center.y - s * 0.08f, center.x - s * 0.08f, center.y - s * 0.4f, center.x, center.y - s)
        close()
    }
    drawPath(p, color)
}

/** The soft lavender scene behind the blob: clouds, sparkles, a little plant and a ground shadow. */
@Composable
fun SceneBox(
    modifier: Modifier = Modifier,
    background: Color = Palette.Scene,
    plant: Boolean = true,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(modifier.clip(RoundedCornerShape(28.dp)).background(background)) {
        Canvas(Modifier.matchParentSize()) {
            val w = size.width
            val h = size.height
            val cloud = Color.White.copy(alpha = 0.55f)
            drawOval(cloud, Offset(w * 0.05f, h * 0.16f), Size(w * 0.3f, h * 0.17f))
            drawOval(cloud, Offset(w * 0.17f, h * 0.12f), Size(w * 0.17f, h * 0.15f))
            drawOval(cloud.copy(alpha = 0.5f), Offset(w * 0.72f, h * 0.55f), Size(w * 0.26f, h * 0.14f))
            sparkle(Offset(w * 0.88f, h * 0.14f), w * 0.06f, Color(0xFFE9A94B))
            sparkle(Offset(w * 0.12f, h * 0.66f), w * 0.035f, Color.White)
            drawCircle(Color.White, w * 0.016f, Offset(w * 0.9f, h * 0.78f))
            drawOval(Palette.Periwinkle.copy(alpha = 0.8f), Offset(w * 0.32f, h * 0.88f), Size(w * 0.36f, h * 0.07f))
            if (plant) {
                val potTop = h * 0.8f
                val px = w * 0.14f
                val pot = Path().apply {
                    moveTo(px - w * 0.045f, potTop); lineTo(px + w * 0.045f, potTop)
                    lineTo(px + w * 0.035f, h * 0.92f); lineTo(px - w * 0.035f, h * 0.92f); close()
                }
                drawPath(pot, Color.White)
                val stem = Stroke(width = w * 0.009f, cap = StrokeCap.Round)
                val leaf = Path().apply {
                    moveTo(px, potTop)
                    cubicTo(px, potTop - h * 0.06f, px - w * 0.01f, potTop - h * 0.09f, px - w * 0.04f, potTop - h * 0.11f)
                    moveTo(px, potTop)
                    cubicTo(px, potTop - h * 0.05f, px + w * 0.01f, potTop - h * 0.08f, px + w * 0.04f, potTop - h * 0.1f)
                }
                drawPath(leaf, Color(0xFF5DBB8A), style = stem)
                drawCircle(Color(0xFFFF9AB0), w * 0.02f, Offset(px - w * 0.04f, potTop - h * 0.12f))
            }
        }
        content()
    }
}

@Composable
fun SpeechBubble(text: String, modifier: Modifier = Modifier) {
    Text(
        text,
        style = Type.Label.copy(lineHeight = 18.sp),
        modifier = modifier
            .widthIn(max = 180.dp)
            .shadow(6.dp, RoundedCornerShape(16.dp), ambientColor = Palette.Ink.copy(alpha = 0.15f), spotColor = Palette.Ink.copy(alpha = 0.15f))
            .clip(RoundedCornerShape(16.dp))
            .background(Palette.Cream)
            .padding(horizontal = 12.dp, vertical = 9.dp),
    )
}

/** A round letter tile standing in for an app's icon. */
@Composable
fun LetterTile(letter: String, background: Color, color: Color, size: Dp = 40.dp) {
    Box(
        Modifier.size(size).clip(RoundedCornerShape(size * 0.32f)).background(background),
        contentAlignment = Alignment.Center,
    ) {
        Text(letter, style = TextStyle(fontFamily = Fredoka, fontWeight = FontWeight.Bold, fontSize = (size.value * 0.45f).sp, color = color))
    }
}

private val tileColors = listOf(
    Palette.RoseTint to Palette.Rose,
    Color(0xFFFFE1DA) to Color(0xFFB23A1C),
    Color(0xFFDDEEFF) to Color(0xFF1F5C99),
    Color(0xFFFFE7CF) to Palette.Orange,
    Palette.MintTint to Palette.MintText,
    Palette.Lilac to Palette.PlumDark,
)

fun tileColorsFor(key: String): Pair<Color, Color> = tileColors[(key.hashCode() and 0x7fffffff) % tileColors.size]

@Composable
fun CircleDot(color: Color, size: Dp = 8.dp) {
    Box(Modifier.size(size).clip(CircleShape).background(color))
}
