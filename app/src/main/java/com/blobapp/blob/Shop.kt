package com.blobapp.blob

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.cos
import kotlin.math.sin

/** How each shop item looks: its card colours. The picture itself is drawn by [ItemPicture]. */
private class ShopLook(val top: Color, val bottom: Color, val accent: Color, val tint: Color)

private fun lookFor(id: String) = when (id) {
    "lights" -> ShopLook(Color(0xFF2E2560), Color(0xFF6A58C9), Color(0xFFFFC43D), Color(0xFFFFF6DA))
    "sunny" -> ShopLook(Color(0xFFFFE9A8), Color(0xFFFFC870), Color(0xFFE58A12), Color(0xFFFFF4DC))
    else -> ShopLook(Color(0xFFE6D3FF), Color(0xFFC6A9F5), Color(0xFF7A5CE0), Color(0xFFF4EDFF))
}

/**
 * Mochi's shop, opened from the piggy bank: a bright header with your coins, how to earn more,
 * and a card for each thing you can buy for the house, each with its own picture.
 */
@Composable
fun ShopSheet(store: BlobStore) {
    dataVersion()
    val coins = store.coins()
    val level = store.level()
    val owned = store.ownedItems()

    Column(
        Modifier
            .fillMaxWidth()
            .widthIn(max = 640.dp)
            .verticalScrollCompat()
            .padding(horizontal = 18.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // header: coins, and Mochi minding the shop
        Box(
            Modifier
                .fillMaxWidth()
                .height(150.dp)
                .shadow(10.dp, RoundedCornerShape(28.dp), ambientColor = Palette.Plum, spotColor = Palette.Plum)
                .clip(RoundedCornerShape(28.dp))
                .background(Brush.linearGradient(listOf(Color(0xFF5B4BD6), Color(0xFF9B6BE8), Color(0xFFF07FB0)))),
        ) {
            Canvas(Modifier.matchParentSize()) { confetti() }
            Column(Modifier.align(Alignment.CenterStart).padding(start = 20.dp)) {
                Text("${store.name()}'s shop", style = Type.Label.copy(color = Color.White.copy(alpha = 0.85f), fontSize = 14.sp))
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Coin(30.dp)
                    Spacer(Modifier.width(10.dp))
                    Text("$coins", style = Type.Title.copy(color = Color.White, fontSize = 38.sp))
                }
                Text("coins to spend", style = Type.Small.copy(color = Color.White.copy(alpha = 0.85f)))
            }
            StaticBlob(
                Modifier.size(118.dp).align(Alignment.BottomEnd).padding(end = 10.dp, bottom = 4.dp),
                mood = BlobMood.HAPPY,
                color = store.color(),
                hat = store.hat(),
            )
        }

        // how to earn
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            EarnChip(Modifier.weight(1f), "+${BlobStore.TASK_COINS}", "a task", Color(0xFFFFF1BF), Color(0xFF8A5A0A))
            EarnChip(Modifier.weight(1f), "+${BlobStore.FOCUS_COINS}", "a focus", Color(0xFFFFE3D2), Palette.Orange)
            EarnChip(Modifier.weight(1f), "+${BlobStore.WALK_AWAY_COINS}", "a walk-away", Palette.MintTint, Palette.MintText)
        }

        Text("For the house", style = Type.Section, modifier = Modifier.padding(top = 4.dp))
        HouseShop.chunked(2).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.Top) {
                row.forEach { item ->
                    ItemCard(Modifier.weight(1f), item, coins, level, item.id in owned) { store.buy(item) }
                }
                if (row.size == 1) ComingSoon(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun ItemCard(modifier: Modifier, item: ShopItem, coins: Int, level: Int, have: Boolean, onBuy: () -> Unit) {
    val look = lookFor(item.id)
    val locked = !have && level < item.level
    val short = !have && !locked && coins < item.price
    val shape = RoundedCornerShape(24.dp)
    Column(
        modifier
            .shadow(6.dp, shape, ambientColor = look.accent, spotColor = look.accent)
            .clip(shape)
            .background(Color.White),
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(124.dp)
                .background(Brush.verticalGradient(listOf(look.top, look.bottom))),
        ) {
            Canvas(Modifier.matchParentSize()) { ItemPicture(item.id) }
            if (have) {
                Box(Modifier.align(Alignment.TopEnd).padding(8.dp).size(28.dp).clip(CircleShape).background(Palette.Mint), contentAlignment = Alignment.Center) {
                    LineIcon(Icons.Check, Color.White, 16.dp, "Owned")
                }
            }
            if (locked) {
                Box(Modifier.matchParentSize().background(Color(0x993B2F6E)), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        LineIcon(Icons.Lock, Color.White, 22.dp, "Locked")
                        Text("Level ${item.level}", style = Type.Label.copy(color = Color.White))
                    }
                }
            }
        }
        Column(Modifier.background(look.tint).padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(item.name, style = Type.BodyBold, maxLines = 1)
            Text(item.description, style = Type.Small.copy(fontSize = 12.sp, lineHeight = 16.sp), minLines = 3, maxLines = 3)
            Spacer(Modifier.height(4.dp))
            val btn = RoundedCornerShape(14.dp)
            Row(
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = 44.dp)
                    .clip(btn)
                    .background(
                        when {
                            have -> Brush.linearGradient(listOf(Palette.MintTint, Palette.MintTint))
                            locked || short -> Brush.linearGradient(listOf(Palette.Lilac, Palette.Lilac))
                            else -> Brush.linearGradient(listOf(look.accent, Palette.Plum))
                        },
                    )
                    .clickable(enabled = !have && !locked && !short, role = Role.Button, onClickLabel = "Buy ${item.name}") { onBuy() },
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                when {
                    have -> Text("In your house", style = Type.Label.copy(color = Palette.MintText))
                    locked -> Text("Unlocks at level ${item.level}", style = Type.Label.copy(color = Palette.Muted, fontSize = 12.sp))
                    else -> {
                        Coin(18.dp)
                        Spacer(Modifier.width(6.dp))
                        Text(
                            if (short) "${item.price} · need ${item.price - coins}" else "Buy · ${item.price}",
                            style = Type.Label.copy(color = if (short) Palette.Muted else Color.White),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ComingSoon(modifier: Modifier) {
    val shape = RoundedCornerShape(24.dp)
    Column(
        modifier
            .height(268.dp)
            .clip(shape)
            .border(2.dp, Palette.LilacLine, shape)
            .background(Palette.LilacSoft)
            .padding(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text("✨", fontSize = 30.sp)
        Spacer(Modifier.height(6.dp))
        Text("More soon", style = Type.BodyBold)
        Text("New things for the house arrive as your blob grows.", style = Type.Small.copy(fontSize = 12.sp), textAlign = TextAlign.Center)
    }
}

@Composable
private fun EarnChip(modifier: Modifier, amount: String, what: String, bg: Color, fg: Color) {
    Column(
        modifier.clip(RoundedCornerShape(18.dp)).background(bg).padding(vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Coin(16.dp)
            Spacer(Modifier.width(4.dp))
            Text(amount, style = Type.Section.copy(color = fg, fontWeight = FontWeight.Bold))
        }
        Text(what, style = Type.Small.copy(color = fg, fontSize = 12.sp))
    }
}

/** The gold coin from the house's top bar. */
@Composable
fun Coin(size: Dp) {
    Canvas(Modifier.size(size)) {
        val r = this.size.minDimension / 2
        drawCircle(Brush.radialGradient(listOf(Color(0xFFFFF1B8), Color(0xFFFFC43D), Color(0xFFE59A12)), center = Offset(r * 0.7f, r * 0.6f), radius = r * 1.3f), r)
        drawCircle(Color(0xFFE59A12), r - r * 0.06f, style = Stroke(r * 0.12f))
        drawCircle(Color(0xFFC98A12), r * 0.52f, style = Stroke(r * 0.12f))
        drawLine(Color.White.copy(alpha = 0.7f), Offset(r * 0.55f, r * 0.45f), Offset(r * 0.75f, r * 0.3f), r * 0.14f, StrokeCap.Round)
    }
}

private fun DrawScope.confetti() {
    val dots = listOf(0.08f to 0.2f, 0.32f to 0.12f, 0.5f to 0.85f, 0.62f to 0.18f, 0.9f to 0.1f, 0.2f to 0.88f, 0.44f to 0.42f)
    dots.forEachIndexed { i, (x, y) ->
        val c = listOf(Color(0xFFFFD66B), Color.White, Color(0xFFFFB3D1))[i % 3].copy(alpha = 0.55f)
        star(Offset(size.width * x, size.height * y), 5.dp.toPx() + (i % 3) * 2.dp.toPx(), c)
    }
}

private fun DrawScope.star(c: Offset, r: Float, color: Color) {
    val p = Path()
    for (k in 0 until 8) {
        val a = Math.PI / 4 * k - Math.PI / 2
        val rr = if (k % 2 == 0) r else r * 0.32f
        val x = c.x + (rr * cos(a)).toFloat()
        val y = c.y + (rr * sin(a)).toFloat()
        if (k == 0) p.moveTo(x, y) else p.lineTo(x, y)
    }
    p.close()
    drawPath(p, color)
}

/** A little picture of each item, as it looks in the house. */
private fun DrawScope.ItemPicture(id: String) {
    val w = size.width
    val h = size.height
    when (id) {
        "lights" -> {
            // stars in the night, and a string of glowing bulbs
            listOf(0.12f to 0.18f, 0.4f to 0.1f, 0.7f to 0.2f, 0.88f to 0.12f, 0.25f to 0.32f).forEach { (x, y) ->
                drawCircle(Color.White.copy(alpha = 0.6f), 1.6.dp.toPx(), Offset(w * x, h * y))
            }
            val wire = Path().apply {
                moveTo(-4f, h * 0.38f)
                quadraticTo(w * 0.25f, h * 0.72f, w * 0.5f, h * 0.5f)
                quadraticTo(w * 0.75f, h * 0.28f, w + 4f, h * 0.62f)
            }
            drawPath(wire, Color(0xFF1F1B4D), style = Stroke(2.dp.toPx()))
            val bulbs = listOf(Color(0xFFFFD66B), Color(0xFF7FD3A6), Color(0xFFFF8FB1), Color(0xFF8FCFFF), Color(0xFFFFD66B), Color(0xFFB9ABF7))
            val pts = listOf(0.08f to 0.47f, 0.24f to 0.58f, 0.4f to 0.55f, 0.58f to 0.45f, 0.74f to 0.42f, 0.9f to 0.53f)
            pts.forEachIndexed { i, (x, y) ->
                val c = Offset(w * x, h * y + 9.dp.toPx())
                drawCircle(Brush.radialGradient(listOf(bulbs[i].copy(alpha = 0.55f), Color.Transparent), center = c, radius = 22.dp.toPx()), 22.dp.toPx(), c)
                drawRoundRect(Color(0xFF4E4A70), Offset(c.x - 3.dp.toPx(), c.y - 11.dp.toPx()), Size(6.dp.toPx(), 5.dp.toPx()), CornerRadius(1.dp.toPx()))
                drawOval(bulbs[i], Offset(c.x - 5.dp.toPx(), c.y - 7.dp.toPx()), Size(10.dp.toPx(), 13.dp.toPx()))
                drawCircle(Color.White.copy(alpha = 0.8f), 1.8.dp.toPx(), Offset(c.x - 1.6.dp.toPx(), c.y - 2.dp.toPx()))
            }
        }
        "sunny" -> {
            // a swatch of the warm wallpaper, with a sun peeping in
            val step = 22.dp.toPx()
            var row = 0
            var y = 10.dp.toPx()
            while (y < h + step) {
                var x = if (row % 2 == 0) 10.dp.toPx() else 10.dp.toPx() + step / 2
                while (x < w + step) {
                    for (k in 0 until 4) {
                        val a = Math.PI / 2 * k
                        drawCircle(Color.White.copy(alpha = 0.7f), 2.6.dp.toPx(), Offset(x + (3.dp.toPx() * cos(a)).toFloat(), y + (3.dp.toPx() * sin(a)).toFloat()))
                    }
                    drawCircle(Color(0xFFF5A623), 1.8.dp.toPx(), Offset(x, y))
                    x += step
                }
                y += step; row++
            }
            val sun = Offset(w * 0.78f, h * 0.42f)
            drawCircle(Brush.radialGradient(listOf(Color(0xFFFFF3B0), Color.Transparent), center = sun, radius = 52.dp.toPx()), 52.dp.toPx(), sun)
            rotate(0f, sun) {
                for (k in 0 until 10) {
                    val a = Math.PI * 2 / 10 * k
                    val s = Offset(sun.x + (26.dp.toPx() * cos(a)).toFloat(), sun.y + (26.dp.toPx() * sin(a)).toFloat())
                    val e = Offset(sun.x + (34.dp.toPx() * cos(a)).toFloat(), sun.y + (34.dp.toPx() * sin(a)).toFloat())
                    drawLine(Color(0xFFF5A623), s, e, 3.dp.toPx(), StrokeCap.Round)
                }
            }
            drawCircle(Color(0xFFFFC43D), 20.dp.toPx(), sun)
            drawCircle(Color(0xFFFFE07A), 14.dp.toPx(), Offset(sun.x - 3.dp.toPx(), sun.y - 3.dp.toPx()))
        }
        else -> {
            // wooden floor and the star rug
            val planks = listOf(Color(0xFFD49C73), Color(0xFFDDA880), Color(0xFFCF956B), Color(0xFFD8A47C))
            val pw = w / 6
            for (i in 0 until 6) drawRect(planks[i % 4], Offset(i * pw, h * 0.45f), Size(pw + 1, h * 0.55f))
            val c = Offset(w / 2, h * 0.68f)
            val rw = w * 0.42f
            val rh = h * 0.24f
            drawOval(Color(0x223B2A6B), Offset(c.x - rw, c.y - rh + 4.dp.toPx()), Size(rw * 2, rh * 2))
            drawOval(Brush.radialGradient(listOf(Color(0xFFF1EBFF), Color(0xFFD7CBFA)), center = c, radius = rw), Offset(c.x - rw, c.y - rh), Size(rw * 2, rh * 2))
            drawOval(Color.White, Offset(c.x - rw * 0.82f, c.y - rh * 0.76f), Size(rw * 1.64f, rh * 1.52f),
                style = Stroke(2.5.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 5.dp.toPx()))))
            star(c, 16.dp.toPx(), Color(0xFFFFC43D))
            listOf(-0.55f to -0.2f, 0.55f to 0.15f, -0.25f to 0.45f, 0.3f to -0.45f).forEach { (dx, dy) ->
                star(Offset(c.x + rw * dx, c.y + rh * dy), 6.dp.toPx(), Color(0xFFFFD66B))
            }
            listOf(0.1f to 0.15f, 0.5f to 0.08f, 0.85f to 0.22f).forEach { (x, y) ->
                star(Offset(w * x, h * y), 5.dp.toPx(), Color.White.copy(alpha = 0.8f))
            }
        }
    }
}
