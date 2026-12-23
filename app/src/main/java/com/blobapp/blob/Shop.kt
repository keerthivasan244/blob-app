package com.blobapp.blob

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.delay
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import kotlin.math.cos
import kotlin.math.sin

/** Each item's picture: res/drawable/shop_<id>.xml, made by design/house/items.py. */
private fun pictureOf(id: String): Int = when (id) {
    "cactus" -> R.drawable.shop_cactus
    "balloons" -> R.drawable.shop_balloons
    "sunny" -> R.drawable.shop_sunny
    "bookshelf" -> R.drawable.shop_bookshelf
    "lights" -> R.drawable.shop_lights
    "glowstars" -> R.drawable.shop_glowstars
    "starrug" -> R.drawable.shop_starrug
    "beanbag" -> R.drawable.shop_beanbag
    "portrait" -> R.drawable.shop_portrait
    "lavalamp" -> R.drawable.shop_lavalamp
    "neon" -> R.drawable.shop_neon
    "fishbowl" -> R.drawable.shop_fishbowl
    "record" -> R.drawable.shop_record
    "moonlamp" -> R.drawable.shop_moonlamp
    "kitty" -> R.drawable.shop_kitty
    "disco" -> R.drawable.shop_disco
    else -> R.drawable.shop_trophy
}

/** The backdrop behind each picture: cosy things warm, glowing things at night, fun things bright. */
private fun backdrop(item: ShopItem): List<Color> = when {
    item.rarity == Rarity.LEGENDARY -> listOf(Color(0xFFFFF3C4), Color(0xFFFFC870))
    item.shelf == ShopShelf.GLOW -> listOf(Color(0xFF2E2560), Color(0xFF5B4BB0))
    item.shelf == ShopShelf.FUN -> listOf(Color(0xFFDDF5FF), Color(0xFFC8EBD9))
    else -> listOf(Color(0xFFFFF1E8), Color(0xFFFFD9E4))
}

private fun rarityColors(r: Rarity): Pair<Brush, Color> = when (r) {
    Rarity.COMMON -> Brush.linearGradient(listOf(Color.White, Color.White)) to Palette.Muted
    Rarity.RARE -> Brush.linearGradient(listOf(Color(0xFF5AAEF0), Color(0xFF3D8CE0))) to Color.White
    Rarity.EPIC -> Brush.linearGradient(listOf(Color(0xFFB06BF0), Color(0xFF7A4BE0))) to Color.White
    Rarity.LEGENDARY -> Brush.linearGradient(listOf(Color(0xFFFFD66B), Color(0xFFF59A12))) to Color(0xFF6A3A00)
}

/**
 * Mochi's shop, opened from the piggy bank: your coins and how full your house is, today's deal,
 * the next thing to save for, and shelves of things for the house. Buying one shows a little
 * celebration; [onSee] takes you to it in the house.
 */
@Composable
fun ShopSheet(store: BlobStore, onSee: (ShopItem) -> Unit = {}) {
    dataVersion()
    val context = LocalContext.current
    val coins = store.coins()
    val level = store.level()
    val owned = store.ownedItems()
    val deal = store.dealToday()
    var shelf by rememberSaveable { mutableStateOf<String?>(null) }
    var bought by remember { mutableStateOf<ShopItem?>(null) }
    val buy: (ShopItem) -> Unit = { item ->
        if (store.buy(item)) {
            bought = item
            Sound.play("buy", 0.7f)
            if (Settings.haptics) Haptics.purr(context)
        }
    }

    Column(
        Modifier
            .fillMaxWidth()
            .widthIn(max = 640.dp)
            .verticalScrollCompat()
            .padding(horizontal = 18.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Header(store, coins, owned.count { id -> HouseShop.any { it.id == id } })

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            EarnChip(Modifier.weight(1f), "+${BlobStore.TASK_COINS}", "a task", Color(0xFFFFF1BF), Color(0xFF8A5A0A))
            EarnChip(Modifier.weight(1f), "+${BlobStore.FOCUS_COINS}", "a focus", Color(0xFFFFE3D2), Palette.Orange)
            EarnChip(Modifier.weight(1f), "+${BlobStore.WALK_AWAY_COINS}", "a walk-away", Palette.MintTint, Palette.MintText)
        }

        if (deal != null) DealCard(deal, store.priceOf(deal), coins, deal.id in owned) { buy(deal) }
        GoalCard(store, coins, level, owned)

        Text("For the house", style = Type.Section, modifier = Modifier.padding(top = 4.dp))
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ShelfChip("All", HouseShop.size, shelf == null) { shelf = null }
            ShopShelf.entries.forEach { s ->
                ShelfChip(s.label, HouseShop.count { it.shelf == s }, shelf == s.name) { shelf = s.name }
            }
        }
        val shown = HouseShop.filter { shelf == null || it.shelf.name == shelf }
        shown.chunked(2).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.Top) {
                row.forEach { item ->
                    ItemCard(Modifier.weight(1f), item, store.priceOf(item), coins, level, item.id in owned, deal?.id == item.id) { buy(item) }
                }
                if (row.size == 1) ComingSoon(Modifier.weight(1f))
            }
        }
    }

    bought?.let { item ->
        Celebration(item, onSee = { bought = null; onSee(item) }, onDismiss = { bought = null })
    }
}

@Composable
private fun Header(store: BlobStore, coins: Int, have: Int) {
    Box(
        Modifier
            .fillMaxWidth()
            .shadow(10.dp, RoundedCornerShape(28.dp), ambientColor = Palette.Plum, spotColor = Palette.Plum)
            .clip(RoundedCornerShape(28.dp))
            .background(Brush.linearGradient(listOf(Color(0xFF5E6B47), Color(0xFF7A7448), Color(0xFFB46A42)))),
    ) {
        Canvas(Modifier.matchParentSize()) { confetti() }
        Column(Modifier.padding(start = 20.dp, top = 18.dp, bottom = 16.dp, end = 130.dp)) {
            Text("${store.name()}'s shop", style = Type.Label.copy(color = Color.White.copy(alpha = 0.85f), fontSize = 14.sp))
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Coin(30.dp)
                Spacer(Modifier.width(10.dp))
                androidx.compose.material3.Text("$coins", style = Type.Title.copy(color = Color.White, fontSize = 38.sp))
            }
            Text("coins to spend", style = Type.Small.copy(color = Color.White.copy(alpha = 0.85f)))
            Spacer(Modifier.height(12.dp))
            Text("$have of ${HouseShop.size} in your house", style = Type.Label.copy(color = Color.White, fontSize = 12.sp))
            Spacer(Modifier.height(5.dp))
            Box(Modifier.fillMaxWidth().height(8.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.25f))) {
                Box(
                    Modifier.fillMaxWidth(have / HouseShop.size.toFloat()).fillMaxHeight().clip(CircleShape)
                        .background(Brush.horizontalGradient(listOf(Color(0xFFFFE38A), Color(0xFFFFC43D)))),
                )
            }
        }
        StaticBlob(
            Modifier.size(118.dp).align(Alignment.BottomEnd).padding(end = 10.dp, bottom = 4.dp),
            mood = BlobMood.HAPPY,
            color = store.color(),
            hat = store.hat(),
        )
    }
}

/** The item's picture, gently alive: things that move bob, things that glow glow. */
@Composable
private fun Picture(item: ShopItem, modifier: Modifier, size: Dp) {
    val t = rememberInfiniteTransition(label = "pic")
    val bob by t.animateFloat(0f, 1f, infiniteRepeatable(tween(1600), RepeatMode.Reverse), label = "bob")
    Box(modifier, contentAlignment = Alignment.Center) {
        if (item.shelf == ShopShelf.GLOW || item.rarity == Rarity.LEGENDARY) {
            val glow = if (item.rarity == Rarity.LEGENDARY) Color(0xFFFFF6C8) else Color(0xFFFFE9A8)
            Canvas(Modifier.size(size * 1.3f)) {
                drawCircle(Brush.radialGradient(listOf(glow.copy(alpha = 0.35f + 0.25f * bob), Color.Transparent)))
            }
        }
        Image(
            painterResource(pictureOf(item.id)),
            contentDescription = tr(item.name),
            modifier = Modifier.size(size).graphicsLayer { if (item.alive) translationY = -3.dp.toPx() * bob },
        )
    }
}

@Composable
private fun DealCard(item: ShopItem, price: Int, coins: Int, have: Boolean, onBuy: () -> Unit) {
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) { while (true) { delay(30_000); now = System.currentTimeMillis() } }
    val left = remember(now) { Duration.between(LocalDateTime.now(), LocalDate.now().plusDays(1).atStartOfDay()) }
    val shape = RoundedCornerShape(26.dp)
    Row(
        Modifier
            .fillMaxWidth()
            .shadow(8.dp, shape, ambientColor = Color(0xFFF07F5F), spotColor = Color(0xFFF07F5F))
            .clip(shape)
            .background(Brush.linearGradient(listOf(Color(0xFFFFB86B), Color(0xFFFF7FA8))))
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(104.dp).clip(RoundedCornerShape(20.dp)).background(Brush.verticalGradient(backdrop(item)))) {
            Picture(item, Modifier.matchParentSize(), 84.dp)
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Today's deal", style = Type.Label.copy(color = Color.White))
                Spacer(Modifier.width(6.dp))
                Box(Modifier.clip(CircleShape).background(Palette.Card).padding(horizontal = 7.dp, vertical = 2.dp)) {
                    Text("${BlobStore.DEAL_OFF}% off", style = Type.Label.copy(color = Color(0xFFE0457A), fontSize = 11.sp))
                }
            }
            Text(item.name, style = Type.Heading.copy(color = Color.White, fontSize = 19.sp), maxLines = 1)
            if (have) {
                Text("Yours! A new deal comes tomorrow.", style = Type.Small.copy(color = Color.White))
            } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Coin(16.dp)
                    Spacer(Modifier.width(4.dp))
                    androidx.compose.material3.Text("$price", style = Type.BodyBold.copy(color = Color.White, fontSize = 17.sp))
                    Spacer(Modifier.width(6.dp))
                    androidx.compose.material3.Text(
                        "${item.price}",
                        style = Type.Small.copy(color = Color.White.copy(alpha = 0.75f), textDecoration = TextDecoration.LineThrough),
                    )
                }
                Text("Ends in ${left.toHours()} h ${left.toMinutes() % 60} min", style = Type.Small.copy(color = Color.White.copy(alpha = 0.9f), fontSize = 12.sp))
                Spacer(Modifier.height(4.dp))
                BuyButton(price, coins, lockedAt = 0, have = false, light = true, name = item.name, onBuy = onBuy)
            }
        }
    }
}

/** The next thing to save for: the cheapest you can't buy yet, and how close you are. */
@Composable
private fun GoalCard(store: BlobStore, coins: Int, level: Int, owned: Set<String>) {
    val open = HouseShop.filter { it.id !in owned && it.level <= level }.sortedBy { store.priceOf(it) }
    if (open.isEmpty()) {
        if (HouseShop.all { it.id in owned }) {
            Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(Palette.Butter).padding(16.dp)) {
                Text("Everything's yours! What a house.", style = Type.BodyBold)
            }
        }
        return
    }
    val canBuy = open.count { store.priceOf(it) <= coins }
    val goal = open.firstOrNull { store.priceOf(it) > coins }
    val shape = RoundedCornerShape(22.dp)
    Row(
        Modifier.fillMaxWidth().clip(shape).background(Palette.LilacSoft).border(1.5.dp, Palette.LilacLine, shape).padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val shownItem = goal ?: open.first()
        Box(Modifier.size(52.dp).clip(RoundedCornerShape(14.dp)).background(Brush.verticalGradient(backdrop(shownItem))), contentAlignment = Alignment.Center) {
            Image(painterResource(pictureOf(shownItem.id)), null, Modifier.size(42.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            if (goal == null || canBuy > 0) {
                Text(if (canBuy == 1) "You can buy 1 thing right now!" else "You can buy $canBuy things right now!", style = Type.BodyBold)
                if (goal != null) Text("Next up: ${goal.name}", style = Type.Small)
            } else {
                val price = store.priceOf(goal)
                Text("${price - coins} more coins for ${goal.name}", style = Type.BodyBold)
                Spacer(Modifier.height(6.dp))
                Box(Modifier.fillMaxWidth().height(8.dp).clip(CircleShape).background(Palette.Lilac)) {
                    Box(
                        Modifier.fillMaxWidth((coins / price.toFloat()).coerceIn(0.03f, 1f)).fillMaxHeight().clip(CircleShape)
                            .background(Brush.horizontalGradient(listOf(Color(0xFFFFD66B), Color(0xFFF5A623)))),
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text("Finish a focus for +${BlobStore.FOCUS_COINS}", style = Type.Small.copy(fontSize = 12.sp))
            }
        }
    }
}

@Composable
private fun ShelfChip(label: String, count: Int, on: Boolean, onClick: () -> Unit) {
    Row(
        Modifier
            .clip(CircleShape)
            .background(if (on) Palette.Plum else Palette.Lilac)
            .clickable(role = Role.Tab, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, style = Type.Label.copy(color = if (on) Color.White else Palette.Ink))
        Spacer(Modifier.width(6.dp))
        androidx.compose.material3.Text("$count", style = Type.Label.copy(color = if (on) Color.White.copy(alpha = 0.75f) else Palette.Muted, fontSize = 12.sp))
    }
}

@Composable
private fun ItemCard(modifier: Modifier, item: ShopItem, price: Int, coins: Int, level: Int, have: Boolean, onDeal: Boolean, onBuy: () -> Unit) {
    val locked = !have && level < item.level
    val shape = RoundedCornerShape(24.dp)
    val (badgeBg, badgeFg) = rarityColors(item.rarity)
    Column(
        modifier
            .shadow(6.dp, shape, ambientColor = Palette.Periwinkle, spotColor = Palette.Periwinkle)
            .clip(shape)
            .background(Palette.Card)
            .then(if (item.rarity == Rarity.LEGENDARY) Modifier.border(2.dp, Color(0xFFF5BF3C), shape) else Modifier),
    ) {
        Box(Modifier.fillMaxWidth().height(132.dp).background(Brush.verticalGradient(backdrop(item)))) {
            if (item.shelf == ShopShelf.GLOW) Canvas(Modifier.matchParentSize()) { nightSky() }
            Picture(item, Modifier.matchParentSize().padding(top = 18.dp, bottom = 6.dp), 92.dp)
            Box(Modifier.align(Alignment.TopStart).padding(8.dp).clip(CircleShape).background(badgeBg).padding(horizontal = 8.dp, vertical = 3.dp)) {
                Text(item.rarity.label, style = Type.Label.copy(color = badgeFg, fontSize = 11.sp))
            }
            when {
                have -> Box(Modifier.align(Alignment.TopEnd).padding(8.dp).size(26.dp).clip(CircleShape).background(Palette.Mint), contentAlignment = Alignment.Center) {
                    LineIcon(Icons.Check, Color.White, 15.dp, "Owned")
                }
                onDeal -> Box(Modifier.align(Alignment.TopEnd).padding(8.dp).clip(CircleShape).background(Color(0xFFFF6F91)).padding(horizontal = 7.dp, vertical = 3.dp)) {
                    androidx.compose.material3.Text("-${BlobStore.DEAL_OFF}%", style = Type.Label.copy(color = Color.White, fontSize = 11.sp))
                }
            }
            if (item.alive && !locked) {
                Row(
                    Modifier.align(Alignment.BottomStart).padding(8.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.85f)).padding(horizontal = 7.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    androidx.compose.material3.Text("✦ ", style = Type.Label.copy(color = Color(0xFFE0A82E), fontSize = 11.sp))
                    Text("Moves", style = Type.Label.copy(color = Palette.Ink, fontSize = 11.sp))
                }
            }
            if (locked) {
                Box(Modifier.matchParentSize().background(Color(0xA63B2F6E)), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        LineIcon(Icons.Lock, Color.White, 22.dp, "Locked")
                        Text("Level ${item.level}", style = Type.Label.copy(color = Color.White))
                    }
                }
            }
        }
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(item.name, style = Type.BodyBold, maxLines = 1)
            Text(item.where, style = Type.Small.copy(fontSize = 11.sp, color = Palette.Plum))
            Text(item.description, style = Type.Small.copy(fontSize = 12.sp, lineHeight = 16.sp), minLines = 3, maxLines = 3)
            Spacer(Modifier.height(4.dp))
            BuyButton(price, coins, if (locked) item.level else 0, have, light = false, name = item.name, onBuy = onBuy)
        }
    }
}

@Composable
private fun BuyButton(price: Int, coins: Int, lockedAt: Int, have: Boolean, light: Boolean, name: String, onBuy: () -> Unit) {
    val locked = lockedAt > 0
    val short = !have && !locked && coins < price
    val btn = RoundedCornerShape(14.dp)
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 42.dp)
            .clip(btn)
            .background(
                when {
                    have -> Brush.linearGradient(listOf(Palette.MintTint, Palette.MintTint))
                    light && short -> Brush.linearGradient(listOf(Color.White.copy(alpha = 0.35f), Color.White.copy(alpha = 0.35f)))
                    locked || short -> Brush.linearGradient(listOf(Palette.Lilac, Palette.Lilac))
                    light -> Brush.linearGradient(listOf(Color.White, Color.White))
                    else -> Brush.linearGradient(listOf(Color(0xFF8A9A6B), Palette.Plum))
                },
            )
            .clickable(enabled = !have && !locked && !short, role = Role.Button, onClickLabel = tr("Buy $name")) { onBuy() },
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        when {
            have -> Text("In your house", style = Type.Label.copy(color = Palette.MintText))
            locked -> Text("Unlocks at level $lockedAt", style = Type.Label.copy(color = Palette.Muted, fontSize = 12.sp))
            short -> Text("Need ${price - coins} more", style = Type.Label.copy(color = if (light) Color.White else Palette.Muted))
            else -> {
                Coin(18.dp)
                Spacer(Modifier.width(6.dp))
                Text("Buy · $price", style = Type.Label.copy(color = if (light) Color(0xFFE0457A) else Color.White))
            }
        }
    }
}

@Composable
private fun ComingSoon(modifier: Modifier) {
    val shape = RoundedCornerShape(24.dp)
    Column(
        modifier
            .height(300.dp)
            .clip(shape)
            .border(2.dp, Palette.LilacLine, shape)
            .background(Palette.LilacSoft)
            .padding(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        androidx.compose.material3.Text("✨", fontSize = 30.sp)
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
            androidx.compose.material3.Text(amount, style = Type.Section.copy(color = fg, fontWeight = FontWeight.Bold))
        }
        Text(what, style = Type.Small.copy(color = fg, fontSize = 12.sp))
    }
}

/** Just bought: the thing pops in over turning rays and falling confetti. */
@Composable
private fun Celebration(item: ShopItem, onSee: () -> Unit, onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        val pop = remember { Animatable(0.3f) }
        LaunchedEffect(Unit) { pop.animateTo(1f, spring(dampingRatio = 0.45f, stiffness = Spring.StiffnessLow)) }
        val t = rememberInfiniteTransition(label = "yay")
        val turn by t.animateFloat(0f, 360f, infiniteRepeatable(tween(14000, easing = LinearEasing)), label = "turn")
        val fall by t.animateFloat(0f, 1f, infiniteRepeatable(tween(3200, easing = LinearEasing)), label = "fall")
        Box(Modifier.fillMaxSize().clickable(onClick = onDismiss), contentAlignment = Alignment.Center) {
            Canvas(Modifier.fillMaxSize()) { falling(fall) }
            Column(
                Modifier
                    .padding(28.dp)
                    .widthIn(max = 380.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(32.dp))
                    .background(Palette.Card)
                    .pointerInput(Unit) { detectTapGestures { } }
                    .padding(bottom = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(Modifier.fillMaxWidth().height(220.dp).background(Brush.verticalGradient(backdrop(item))), contentAlignment = Alignment.Center) {
                    Canvas(Modifier.size(300.dp).rotate(turn)) { rays() }
                    Image(painterResource(pictureOf(item.id)), tr(item.name), Modifier.size(150.dp).scale(pop.value))
                }
                Spacer(Modifier.height(16.dp))
                Text("It's yours!", style = Type.Title.copy(fontSize = 28.sp))
                Spacer(Modifier.height(4.dp))
                Text("${item.name} is in your house now.", style = Type.Body.copy(color = Palette.Muted), textAlign = TextAlign.Center, modifier = Modifier.padding(horizontal = 20.dp))
                Spacer(Modifier.height(18.dp))
                Box(
                    Modifier.padding(horizontal = 20.dp).fillMaxWidth().heightIn(min = 50.dp).clip(RoundedCornerShape(16.dp))
                        .background(Brush.linearGradient(listOf(Color(0xFF8A9A6B), Palette.Plum)))
                        .clickable(role = Role.Button, onClick = onSee),
                    contentAlignment = Alignment.Center,
                ) { Text("See it in the house", style = Type.BodyBold.copy(color = Color.White)) }
                Spacer(Modifier.height(8.dp))
                Box(
                    Modifier.padding(horizontal = 20.dp).fillMaxWidth().heightIn(min = 46.dp).clip(RoundedCornerShape(16.dp))
                        .clickable(role = Role.Button, onClick = onDismiss),
                    contentAlignment = Alignment.Center,
                ) { Text("Keep shopping", style = Type.BodyBold.copy(color = Palette.Plum)) }
            }
        }
    }
}

private fun DrawScope.rays() {
    val c = center
    val r = size.minDimension / 2
    for (k in 0 until 12) {
        val a0 = Math.PI * 2 / 12 * k
        val a1 = a0 + Math.PI / 14
        val p = Path().apply {
            moveTo(c.x, c.y)
            lineTo(c.x + (r * cos(a0)).toFloat(), c.y + (r * sin(a0)).toFloat())
            lineTo(c.x + (r * cos(a1)).toFloat(), c.y + (r * sin(a1)).toFloat())
            close()
        }
        drawPath(p, Brush.radialGradient(listOf(Color.White.copy(alpha = 0.7f), Color.Transparent), center = c, radius = r))
    }
}

/** Confetti falling over the whole screen, [t] going 0..1 and round again. */
private fun DrawScope.falling(t: Float) {
    val colors = listOf(Color(0xFFFFD66B), Color(0xFFFF8FB1), Color(0xFF8FCFFF), Color(0xFF7FD3A6), Color(0xFFB9ABF7), Color.White)
    for (i in 0 until 40) {
        val x = ((i * 0.6180339f) % 1f) * size.width
        val speed = 0.6f + (i % 5) * 0.15f
        val y = (((t * speed) + (i * 0.37f) % 1f) % 1f) * (size.height + 40.dp.toPx()) - 20.dp.toPx()
        val sway = (sin((t * 6.28f * 2 + i).toDouble()) * 10.dp.toPx()).toFloat()
        val c = colors[i % colors.size]
        rotate((t * 720f + i * 40f) % 360f, Offset(x + sway, y)) {
            drawRect(c, Offset(x + sway - 4.dp.toPx(), y - 2.5.dp.toPx()), Size(8.dp.toPx(), 5.dp.toPx()))
        }
    }
}

/** A few faint stars behind glowing things. */
private fun DrawScope.nightSky() {
    listOf(0.1f to 0.2f, 0.85f to 0.15f, 0.7f to 0.8f, 0.2f to 0.75f, 0.9f to 0.55f, 0.4f to 0.1f).forEachIndexed { i, (x, y) ->
        drawCircle(Color.White.copy(alpha = 0.35f + (i % 3) * 0.15f), (1.2f + (i % 2)).dp.toPx(), Offset(size.width * x, size.height * y))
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

