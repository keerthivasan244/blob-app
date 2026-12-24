package com.blobapp.blob

import android.content.Context
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.animation.core.Animatable
import androidx.compose.runtime.key
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Constraints
import kotlinx.coroutines.delay

/** A page in the app: a tab, and maybe a page on top of it. Null means the house itself. */
typealias Dest = Pair<Tab, SubScreen>

/**
 * One stop on the tour.
 * [target] is the thing to light up in the house (see house.rectOf), on [floor].
 * [opens] is the page that thing opens; if the next stop is that page, Next (or tapping the
 * lit-up thing, with [tryIt]) opens it, so you get a real glimpse inside.
 * [page] makes this stop a card over that page instead of a spotlight in the house.
 * [climbTo] makes this stop wait for Mochi to reach that floor.
 */
class TourStep(
    val title: String,
    val body: String,
    val target: String? = null,
    val floor: String = "g",
    val opens: Dest? = null,
    val page: Dest? = null,
    val tryIt: Boolean = false,
    val climbTo: String? = null,
    val sheet: String? = null,
)

/** The tour runs once after setting up, and again whenever you ask for it in Settings. */
object Tour {
    /** The stop being shown, or -1 when the tour is not running. */
    var step by mutableIntStateOf(-1)
        private set

    fun isDone(context: Context) = prefs(context).getBoolean("tour_done", false)
    fun start() { step = 0 }
    fun go(to: Int) { step = to }
    fun finish(context: Context) {
        step = -1
        prefs(context).edit().putBoolean("tour_done", true).apply()
    }

    private fun prefs(context: Context) = context.applicationContext.getSharedPreferences("blob_settings", Context.MODE_PRIVATE)
}

private val TASKS = Dest(Tab.TASKS, SubScreen.NONE)
private val FOCUS = Dest(Tab.FOCUS, SubScreen.NONE)
private val STATS = Dest(Tab.TODAY, SubScreen.STATS)
private val GUARD = Dest(Tab.TODAY, SubScreen.GUARD)
private val FRIENDS = Dest(Tab.FRIENDS, SubScreen.NONE)
private val WARDROBE = Dest(Tab.BLOB, SubScreen.NONE)
private val DREAM = Dest(Tab.TODAY, SubScreen.DREAM)
private val SETTINGS = Dest(Tab.TODAY, SubScreen.SETTINGS)

/**
 * The tour follows a day with Blob: meet your blob, plan at the fridge, focus at the desk, check the
 * jar, then upstairs to guard your apps, dress up, and rest. Texts are templates, so they follow the
 * blob's name and the chosen language.
 */
fun tourSteps(name: String): List<TourStep> = listOf(
    TourStep(tr("Welcome to $name's house"), tr("Each thing in the house opens a part of the app.")),
    TourStep(tr("Say hi to $name"), tr("Tap $name to jump. Rub gently for a purr."), target = "mochi", tryIt = true),
    TourStep(tr("Your level"), tr("Good choices earn XP and unlock new things."), target = "level"),
    TourStep(tr("Your coins"), tr("Earn coins, then spend them in the shop."), target = "coins"),
    TourStep(tr("The fridge"), tr("Today's tasks. Tap it."), target = "fridge", opens = TASKS, tryIt = true),
    TourStep(tr("Your tasks"), tr("Add a task, then tick it when it's done."), page = TASKS),
    TourStep(tr("The desk"), tr("Where you focus. Tap it."), target = "desk", opens = FOCUS, tryIt = true),
    TourStep(tr("Focus"), tr("Pick a time and a task, then start."), page = FOCUS),
    TourStep(tr("The window"), tr("Tap it for the real weather outside."), target = "window", tryIt = true, sheet = "window"),
    TourStep(tr("The piggy bank"), tr("The shop for your house. Tap it."), target = "piggy", tryIt = true, sheet = "shop"),
    TourStep(tr("The firefly jar"), tr("Your numbers. Tap it."), target = "jar", opens = STATS, tryIt = true),
    TourStep(tr("Your numbers"), tr("Tap a bar for details. Swipe to go back in time."), page = STATS),
    TourStep(tr("The mailbox"), tr("Invite your friends. Tap it."), target = "mailbox", opens = FRIENDS, tryIt = true),
    TourStep(tr("Upstairs"), tr("Tap the stairs to climb up."), target = "stairsUp", tryIt = true, climbTo = "f"),
    TourStep(tr("The locker"), tr("It guards the apps that distract you. Tap it."), target = "locker", floor = "f", opens = GUARD, tryIt = true),
    TourStep(tr("Guard your apps"), tr("Add apps, then turn on Blob Watcher with the button here."), page = GUARD),
    TourStep(tr("When you open one"), tr("$name pauses you first. Walk away to earn XP."), page = GUARD),
    TourStep(tr("The wardrobe"), tr("Colours, hats and a new name. Tap it."), target = "wardrobe", floor = "f", opens = WARDROBE, tryIt = true),
    TourStep(tr("The bed"), tr("$name dreams of your week here. Tap it."), target = "bed", floor = "f", opens = DREAM, tryIt = true),
    TourStep(tr("Settings"), tr("Language, sound, vibration and this tour. Tap it."), target = "gear", floor = "f", opens = SETTINGS, tryIt = true),
    TourStep(tr("You're all set!"), tr("Have a lovely day with $name.")),
)

/**
 * The tour, drawn over everything. In the house it dims the room and lights up one thing, with the
 * card right next to it; over a page it is a card at the bottom and the page stays usable.
 * Each stop gets its own box: the old one goes, the new one fades in where its thing is. Nothing
 * slides across the screen.
 * [here] is where the app is now (null = the house); [navigate] moves there (null = the house).
 */
@Composable
fun TourOverlay(store: BlobStore, here: Dest?, navigate: (Dest?) -> Unit) {
    val index = Tour.step
    if (index < 0) return
    val context = LocalContext.current
    dataVersion()
    val steps = remember(store.name(), Lang.code) { tourSteps(store.name()) }
    if (index >= steps.size) { Tour.finish(context); return }
    val s = steps[index]
    val last = index == steps.size - 1
    val inHouse = here == null
    val floor = HouseControl.floor
    val moving = HouseControl.moving
    val sheet = HouseControl.sheet

    fun next() {
        when {
            last -> { Tour.finish(context); navigate(null) }
            s.climbTo != null && HouseControl.floor != s.climbTo -> HouseControl.climb(s.climbTo)
            s.page == null && s.opens != null && steps[index + 1].page == s.opens -> { navigate(s.opens); Tour.go(index + 1) }
            s.page != null && steps[index + 1].page == null -> { navigate(null); Tour.go(index + 1) }
            else -> Tour.go(index + 1)
        }
    }
    fun back() {
        // back to the previous stop in the house (pages are reached from their thing)
        var i = index - 1
        while (i > 0 && steps[i].page != null) i--
        if (i < 0) return
        if (!inHouse) navigate(null)
        Tour.go(i)
    }

    // ---- keep the tour and the app in step
    LaunchedEffect(index, here) {
        if (s.page != null) {
            // you went back to the house from a page stop: carry on from there
            if (inHouse) { delay(250); Tour.go(index + 1) }
        } else if (!inHouse && here == s.opens && steps.getOrNull(index + 1)?.page == s.opens) {
            // you tapped the lit-up thing yourself
            Tour.go(index + 1)
        }
    }

    // ---- you tapped the lit-up thing and it opened (a page or a sheet): when you come back, carry on
    var visited by remember(index) { mutableStateOf(false) }
    LaunchedEffect(index, here, sheet) {
        if (s.page != null || !s.tryIt) return@LaunchedEffect
        val opened = (s.sheet != null && sheet == s.sheet) ||
            (s.opens != null && here == s.opens && steps.getOrNull(index + 1)?.page != s.opens)
        if (opened) visited = true
        else if (visited && inHouse && sheet == null) { delay(450); Tour.go(index + 1) }
    }

    // ---- floors: Mochi walks up or down, and the tour waits until he stands in his spot
    LaunchedEffect(index, floor, inHouse, moving) {
        if (!inHouse || s.page != null || moving) return@LaunchedEffect
        if (s.climbTo != null) {
            if (floor == s.climbTo) {
                // let the room be seen for a moment before the next stop
                delay(1700)
                Tour.go(index + 1)
            }
        } else if (floor != s.floor) {
            delay(200)
            HouseControl.climb(s.floor)
        }
    }

    // ---- where the lit-up thing is (only looked for once Mochi has stopped moving)
    var hole by remember(index) { mutableStateOf<Rect?>(null) }
    var searched by remember(index) { mutableStateOf(false) }
    LaunchedEffect(index, floor, inHouse, moving) {
        hole = null
        searched = false
        val key = s.target ?: return@LaunchedEffect
        if (!inHouse || moving || (s.climbTo == null && floor != s.floor)) return@LaunchedEffect
        delay(150)
        repeat(12) {
            var found: Rect? = null
            var answered = false
            HouseControl.rect(key) { found = it; answered = true }
            var waited = 0
            while (!answered && waited < 1000) { delay(40); waited += 40 }
            if (found != null) { hole = found; searched = true; return@LaunchedEffect }
            delay(300)
        }
        searched = true
    }

    if (s.page != null) {
        if (here == s.page) PageCard(s, index, steps.size, nextIsHouse = steps.getOrNull(index + 1)?.page == null, onNext = ::next, onBack = ::back, onSkip = { Tour.finish(context) })
        return
    }
    if (!inHouse) return
    // a sheet the lit-up thing opened (the window, the shop): stay out of its way
    if (sheet != null) return

    val block = Modifier.pointerInput(Unit) { awaitPointerEventScope { while (true) awaitPointerEvent().changes.forEach { it.consume() } } }
    // Mochi on the stairs, and the moment after he arrives upstairs: just the room, nothing over it
    if (moving || (s.climbTo != null && floor == s.climbTo)) {
        Box(Modifier.fillMaxSize().then(block))
        return
    }

    val ready = s.target == null || hole != null || searched
    val canBack = steps.getOrNull(index - 1)?.climbTo == null
    key(index) {
        TourStage(hole = if (s.target == null) null else hole, ready = ready, tryIt = s.tryIt) {
            CardBody(s, index, steps.size, ::next, ::back, { Tour.finish(context); navigate(null) }, Modifier, canBack = canBack)
        }
    }
}

/**
 * One stop in the house: the dimmed room with its thing lit up, and the card beside it.
 * The box and the card fade in together, in place, once the thing has been found.
 */
@Composable
private fun TourStage(hole: Rect?, ready: Boolean, tryIt: Boolean, card: @Composable () -> Unit) {
    val fade = remember { Animatable(0f) }
    LaunchedEffect(ready) { if (ready) fade.animateTo(1f, tween(320, easing = FastOutSlowInEasing)) }
    val appear = fade.value
    val dens = LocalDensity.current
    val insetTop = WindowInsets.safeDrawing.getTop(dens)
    val insetBottom = WindowInsets.safeDrawing.getBottom(dens)

    BoxWithConstraints(Modifier.fillMaxSize()) {
        val w = maxWidth.value
        val h = maxHeight.value
        // the lit-up area: the thing's own drawn box with the same room on every side. A thing cut
        // off by the edge of the screen is boxed around the part you can see, border kept on screen.
        val pad = 10f
        val edge = 1.5f
        fun span(lo: Float, hi: Float, max: Float): Pair<Float, Float> =
            if (lo < 0f || hi > max) Pair(if (lo < 0f) edge else lo - edge, if (hi > max) max - edge else hi + edge)
            else Pair(lo - pad, hi + pad)
        val target = hole?.let {
            val (l0, r0) = span(it.left, it.right, w)
            val (t0, b0) = span(it.top, it.bottom, h)
            Rect(l0, t0, r0, b0)
        }

        Canvas(Modifier.fillMaxSize()) {
            val k = density
            val dimColor = Color(0xFF1F1B4D).copy(alpha = 0.66f)
            if (target == null) {
                drawRect(dimColor)
                return@Canvas
            }
            val rect = Rect(target.left * k, target.top * k, target.right * k, target.bottom * k)
            val radius = CornerRadius(18.dp.toPx())
            val dim = Path().apply {
                fillType = PathFillType.EvenOdd
                addRect(Rect(Offset.Zero, size))
                addRoundRect(RoundRect(rect, radius))
            }
            drawPath(dim, dimColor)
            // the hole opens by fading the dim away inside it: it never moves or grows
            drawRoundRect(dimColor, rect.topLeft, rect.size, radius, alpha = 1f - appear)
            drawRoundRect(Color.White, rect.topLeft, rect.size, radius, style = Stroke(3.dp.toPx()), alpha = 0.95f * appear)
            val g = 5.dp.toPx()
            drawRoundRect(
                Color(0xFFFFD66B),
                Offset(rect.left - g, rect.top - g),
                Size(rect.width + 2 * g, rect.height + 2 * g),
                CornerRadius(22.dp.toPx()),
                style = Stroke(2.dp.toPx()),
                alpha = 0.7f * appear,
            )
        }

        // touches: with "try it", only the lit-up thing can be touched; otherwise nothing in the house
        val block = Modifier.pointerInput(Unit) { awaitPointerEventScope { while (true) awaitPointerEvent().changes.forEach { it.consume() } } }
        if (tryIt && target != null && ready) {
            val hl = target.left.coerceIn(0f, w)
            val hr = target.right.coerceIn(hl, w)
            val ht = target.top.coerceIn(0f, h)
            val hb = target.bottom.coerceIn(ht, h)
            Box(Modifier.offset(0.dp, 0.dp).size(maxWidth, ht.dp).then(block))
            Box(Modifier.offset(0.dp, hb.dp).size(maxWidth, (h - hb).dp).then(block))
            Box(Modifier.offset(0.dp, ht.dp).size(hl.dp, (hb - ht).dp).then(block))
            Box(Modifier.offset(hr.dp, ht.dp).size((w - hr).dp, (hb - ht).dp).then(block))
        } else {
            Box(Modifier.fillMaxSize().then(block))
        }

        if (!ready) return@BoxWithConstraints

        // the card: just below the box if it fits, otherwise just above it, with a small notch
        // pointing at the box. With no box (the first and last stops) it sits in the middle.
        val holePx = target?.let { Rect(it.left * dens.density, it.top * dens.density, it.right * dens.density, it.bottom * dens.density) }
        Layout(
            content = {
                card()
                Notch(pointsUp = true)
                Notch(pointsUp = false)
            },
            modifier = Modifier.fillMaxSize().alpha(appear),
        ) { measurables, constraints ->
            val margin = 14.dp.roundToPx()
            val gap = 14.dp.roundToPx()
            val cardW = minOf(constraints.maxWidth - 2 * margin, 520.dp.roundToPx())
            val placed = measurables[0].measure(Constraints.fixedWidth(cardW))
            val up = measurables[1].measure(Constraints())
            val down = measurables[2].measure(Constraints())
            val maxH = constraints.maxHeight
            layout(constraints.maxWidth, maxH) {
                val x = (constraints.maxWidth - cardW) / 2
                val minY = insetTop + margin
                val maxY = maxH - insetBottom - margin - placed.height
                if (holePx == null) {
                    placed.place(x, ((maxH - placed.height) / 2).coerceIn(minY, maxOf(minY, maxY)))
                    return@layout
                }
                val below = holePx.bottom.toInt() + gap
                val above = holePx.top.toInt() - gap - placed.height
                val roomBelow = maxH - insetBottom - margin - below
                val roomAbove = holePx.top.toInt() - gap - minY
                val goBelow = roomBelow >= placed.height || roomBelow >= roomAbove
                val wanted = if (goBelow) below else above
                val y = wanted.coerceIn(minY, maxOf(minY, maxY))
                placed.place(x, y)
                if (y == wanted) {
                    val nx = holePx.center.x.toInt().coerceIn(x + 28.dp.roundToPx(), x + cardW - 28.dp.roundToPx()) - up.width / 2
                    if (goBelow) up.place(nx, y - up.height + 1) else down.place(nx, y + placed.height - 1)
                }
            }
        }
    }
}

/** The little white triangle joining the card to the box it explains. */
@Composable
private fun Notch(pointsUp: Boolean) {
    Canvas(Modifier.size(22.dp, 11.dp)) {
        val p = Path().apply {
            if (pointsUp) { moveTo(0f, size.height); lineTo(size.width / 2f, 0f); lineTo(size.width, size.height) }
            else { moveTo(0f, 0f); lineTo(size.width / 2f, size.height); lineTo(size.width, 0f) }
            close()
        }
        drawPath(p, Color.White)
    }
}

@Composable
private fun PageCard(s: TourStep, index: Int, total: Int, nextIsHouse: Boolean, onNext: () -> Unit, onBack: () -> Unit, onSkip: () -> Unit) {
    Box(
        Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing).padding(14.dp),
        contentAlignment = Alignment.BottomCenter,
    ) {
        AnimatedContent(
            targetState = index,
            transitionSpec = { (fadeIn(tween(280, 120)) + slideInVertically(tween(340)) { it / 3 }) togetherWith fadeOut(tween(150)) },
            label = "pagecard",
        ) { _ ->
            CardBody(s, index, total, onNext, onBack, onSkip, Modifier, nextLabel = if (nextIsHouse) "Back to the house" else null)
        }
    }
}

@Composable
private fun CardBody(
    s: TourStep,
    index: Int,
    total: Int,
    onNext: () -> Unit,
    onBack: () -> Unit,
    onSkip: () -> Unit,
    modifier: Modifier,
    nextLabel: String? = null,
    canBack: Boolean = true,
) {
    val last = index == total - 1
    val back = canBack && index > 0 && !last
    val shape = RoundedCornerShape(24.dp)
    Column(
        modifier
            .widthIn(max = 520.dp)
            .fillMaxWidth()
            .shadow(18.dp, shape, ambientColor = Palette.Ink, spotColor = Palette.Ink)
            .clip(shape)
            .background(Palette.Card)
            // a card never lets a touch through to what's under it
            .pointerInput(Unit) { awaitPointerEventScope { while (true) awaitPointerEvent() } }
            .padding(horizontal = 18.dp, vertical = 16.dp),
    ) {
        // title with a quiet "Skip" beside it: no step count, no progress bar
        Row(verticalAlignment = Alignment.Top) {
            androidx.compose.material3.Text(s.title, style = Type.Heading, modifier = Modifier.weight(1f).padding(top = 2.dp))
            if (!last) {
                Text(
                    "Skip",
                    style = Type.Label.copy(color = Palette.Muted),
                    modifier = Modifier.clip(RoundedCornerShape(10.dp)).clickable(role = Role.Button, onClick = onSkip).padding(horizontal = 8.dp, vertical = 6.dp),
                )
            }
        }
        Spacer(Modifier.height(4.dp))
        androidx.compose.material3.Text(s.body, style = Type.Body)
        Spacer(Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            if (back) {
                SoftButton("Back", Modifier.weight(1f), height = 48.dp, onClick = onBack)
            }
            Box(
                Modifier
                    .weight(if (back) 1.6f else 1f)
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(Palette.Plum)
                    .clickable(role = Role.Button, onClick = onNext)
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    when { last -> "Let's go!"; nextLabel != null -> nextLabel; index == 0 -> "Show me around"; else -> "Next" },
                    style = Type.BodyBold.copy(color = Color.White),
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}
