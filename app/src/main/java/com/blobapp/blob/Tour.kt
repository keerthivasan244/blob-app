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

/**
 * The tour follows a day with Blob: meet your blob, plan at the fridge, focus at the desk, check the
 * jar, then upstairs to guard your apps, dress up, and rest. Texts are templates, so they follow the
 * blob's name and the chosen language.
 */
fun tourSteps(name: String): List<TourStep> = listOf(
    TourStep(
        tr("Welcome to $name's house"),
        tr("Everything in Blob happens here. Each thing in the house opens one part of the app. Let's take a quick walk around: it takes about a minute."),
    ),
    TourStep(
        tr("Say hi to $name"),
        tr("Tap $name to make them jump. Rub gently with your finger and they purr: you'll hear it and feel it."),
        target = "mochi", tryIt = true,
    ),
    TourStep(
        tr("Your level"),
        tr("$name grows with every good choice you make. XP fills this bar, and each new level unlocks colours, hats and more."),
        target = "level",
    ),
    TourStep(
        tr("Your coins"),
        tr("Tasks, focus and walk-aways also earn coins. Spend them in the shop."),
        target = "coins",
    ),
    TourStep(
        tr("Start the day at the fridge"),
        tr("The fridge holds today's tasks. Tap it to look inside."),
        target = "fridge", opens = TASKS, tryIt = true,
    ),
    TourStep(
        tr("Your tasks"),
        tr("Write what you want to do today and tick it off when it's done. Each task gives XP and coins, and the notes on the fridge fill up as you add them."),
        page = TASKS,
    ),
    TourStep(
        tr("Focus at the desk"),
        tr("When it's time to get something done, the desk is where you focus. Tap it."),
        target = "desk", opens = FOCUS, tryIt = true,
    ),
    TourStep(
        tr("Focus sessions"),
        tr("Pick how long and which task, then start. $name sits at the desk and works with you. Finishing earns bonus XP and coins; ending early still counts your minutes."),
        page = FOCUS,
    ),
    TourStep(
        tr("The window"),
        tr("It shows the time of day and the weather. Tap it any time to see the real weather where you are."),
        target = "window",
    ),
    TourStep(
        tr("The piggy bank"),
        tr("This is the shop. Spend your coins on new things for the house."),
        target = "piggy",
    ),
    TourStep(
        tr("The firefly jar"),
        tr("The jar keeps your numbers. Tap it to see how you're doing."),
        target = "jar", opens = STATS, tryIt = true,
    ),
    TourStep(
        tr("Today and your history"),
        tr("See today at a glance. Further down, pick Day, Week, Month, 3M, 6M or Year, tap a bar for its number, and swipe the chart to go back in time."),
        page = STATS,
    ),
    TourStep(
        tr("The mailbox"),
        tr("Invite friends so your blobs can meet and keep a streak together."),
        target = "mailbox",
    ),
    TourStep(
        tr("Upstairs"),
        tr("Tap the stairs and $name climbs up to the bedroom."),
        target = "stairsUp", tryIt = true, climbTo = "f",
    ),
    TourStep(
        tr("The locker: the heart of Blob"),
        tr("The locker guards the apps you open without thinking. Tap it."),
        target = "locker", floor = "f", opens = GUARD, tryIt = true,
    ),
    TourStep(
        tr("Guard your apps"),
        tr("Add the apps you want to use less. Then switch on Blob Watcher in your phone's Accessibility settings, using the button on this page, so $name can notice when one opens. It only sees which app opens, never what's on screen, and nothing leaves your phone."),
        page = GUARD,
    ),
    TourStep(
        tr("When you open a guarded app"),
        tr("$name pauses you for a moment first. Tap “No, take me back” and stay away for 20 minutes: that's a walk-away, worth XP and coins. If you really need the app, take 2 or 10 minutes."),
        page = GUARD,
    ),
    TourStep(
        tr("The wardrobe"),
        tr("Dress $name up here: colours, hats and a new name. More unlock as you level up."),
        target = "wardrobe", floor = "f",
    ),
    TourStep(
        tr("The bed"),
        tr("Each week $name dreams about what you did together. You can share your week from here."),
        target = "bed", floor = "f",
    ),
    TourStep(
        tr("Settings"),
        tr("Change the language, music and sound volume, and vibration. You can take this tour again from here."),
        target = "gear", floor = "f",
    ),
    TourStep(
        tr("You're all set!"),
        tr("A good day with Blob: plan at the fridge, focus at the desk, walk away when $name pauses you, and peek in the jar in the evening. Have fun!"),
    ),
)

/**
 * The tour, drawn over everything. In the house it dims the room and lights up one thing; over a
 * page it is a card at the bottom and the page stays usable.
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
    val floor = HouseControl.floor
    LaunchedEffect(index, floor, inHouse) {
        if (!inHouse || s.page != null) return@LaunchedEffect
        if (s.climbTo != null) {
            if (floor == s.climbTo) Tour.go(index + 1)
        } else if (floor != s.floor) {
            delay(200)
            HouseControl.climb(s.floor)
        }
    }

    // ---- where the lit-up thing is
    var hole by remember { mutableStateOf<Rect?>(null) }
    LaunchedEffect(index, floor, inHouse) {
        hole = null
        val key = s.target ?: return@LaunchedEffect
        if (!inHouse || (s.climbTo == null && floor != s.floor)) return@LaunchedEffect
        delay(120)
        repeat(12) {
            var found: Rect? = null
            var answered = false
            HouseControl.rect(key) { found = it; answered = true }
            var waited = 0
            while (!answered && waited < 1000) { delay(40); waited += 40 }
            if (found != null) { hole = found; return@LaunchedEffect }
            delay(300)
        }
    }

    if (s.page != null) {
        if (here == s.page) PageCard(s, index, steps.size, nextIsHouse = steps.getOrNull(index + 1)?.page == null, onNext = ::next, onBack = ::back, onSkip = { Tour.finish(context) })
        return
    }
    if (!inHouse) return

    SpotlightLayer(hole, s.tryIt) {
        Card(s, index, steps.size, hole, onNext = ::next, onBack = ::back, onSkip = { Tour.finish(context); navigate(null) })
    }
}

/** The dimmed room with one thing lit up and gently pulsing, and touches kept off everything else. */
@Composable
private fun SpotlightLayer(hole: Rect?, tryIt: Boolean, card: @Composable (Float) -> Unit) {
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val w = maxWidth.value
        val h = maxHeight.value
        // the lit-up area: the thing's own drawn box with the same room on every side, so the thing
        // sits exactly in the middle. It is never pushed in from one side only; a thing that runs
        // past the edge of the screen keeps its box running past the edge with it.
        val pad = 10f
        val target = hole?.let { Rect(it.left - pad, it.top - pad, it.right + pad, it.bottom + pad) }
        val shown = target != null
        val anim = tween<Float>(480, easing = FastOutSlowInEasing)
        val l by animateFloatAsState(target?.left ?: w / 2f, anim, label = "l")
        val t by animateFloatAsState(target?.top ?: h / 2f, anim, label = "t")
        val r by animateFloatAsState(target?.right ?: w / 2f, anim, label = "r")
        val b by animateFloatAsState(target?.bottom ?: h / 2f, anim, label = "b")
        val open by animateFloatAsState(if (shown) 1f else 0f, tween(360), label = "open")
        val pulse by rememberInfiniteTransition(label = "pulse").animateFloat(
            0f, 1f, infiniteRepeatable(tween(1300, easing = FastOutSlowInEasing), RepeatMode.Restart), label = "p",
        )
        Canvas(Modifier.fillMaxSize()) {
            val k = density
            val cx = (l + r) / 2f
            val cy = (t + b) / 2f
            val hw = (r - l) / 2f * open
            val hh = (b - t) / 2f * open
            val rect = Rect((cx - hw) * k, (cy - hh) * k, (cx + hw) * k, (cy + hh) * k)
            val radius = CornerRadius(18.dp.toPx())
            val dim = Path().apply {
                fillType = PathFillType.EvenOdd
                addRect(Rect(Offset.Zero, size))
                if (open > 0.01f) addRoundRect(RoundRect(rect, radius))
            }
            drawPath(dim, Color(0xFF1F1B4D).copy(alpha = 0.66f))
            if (open > 0.01f) {
                drawRoundRect(Color.White, rect.topLeft, rect.size, radius, style = Stroke(3.dp.toPx()), alpha = 0.95f * open)
                val grow = 1f + 0.08f * pulse
                val pr = Rect(cx * k - hw * k * grow - 4.dp.toPx() * pulse, cy * k - hh * k * grow - 4.dp.toPx() * pulse, cx * k + hw * k * grow + 4.dp.toPx() * pulse, cy * k + hh * k * grow + 4.dp.toPx() * pulse)
                drawRoundRect(Color(0xFFFFD66B), pr.topLeft, pr.size, CornerRadius(22.dp.toPx()), style = Stroke(3.dp.toPx()), alpha = (1f - pulse) * open)
            }
        }
        // touches: with "try it", only the lit-up thing can be touched; otherwise nothing in the house
        val block = Modifier.pointerInput(Unit) { awaitPointerEventScope { while (true) awaitPointerEvent().changes.forEach { it.consume() } } }
        if (tryIt && target != null) {
            // the touchable hole, kept to the screen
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
        card(h)
    }
}

@Composable
private fun Card(s: TourStep, index: Int, total: Int, hole: Rect?, onNext: () -> Unit, onBack: () -> Unit, onSkip: () -> Unit) {
    BoxWithConstraints(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing).padding(14.dp)) {
        // the card goes on the side away from the lit-up thing
        val atTop = hole != null && (hole.top + hole.bottom) / 2f > maxHeight.value * 0.5f
        AnimatedContent(
            targetState = Triple(index, atTop, s),
            transitionSpec = { (fadeIn(tween(280, 90)) + slideInVertically(tween(320)) { it / 8 }) togetherWith fadeOut(tween(160)) },
            modifier = Modifier.fillMaxSize(),
            label = "card",
        ) { (i, top, step) ->
            Box(Modifier.fillMaxSize(), contentAlignment = if (top) Alignment.TopCenter else Alignment.BottomCenter) {
                CardBody(step, i, total, onNext, onBack, onSkip, Modifier.padding(top = if (top) 64.dp else 0.dp))
            }
        }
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
) {
    val last = index == total - 1
    val shape = RoundedCornerShape(24.dp)
    Column(
        modifier
            .widthIn(max = 520.dp)
            .fillMaxWidth()
            .shadow(18.dp, shape, ambientColor = Palette.Ink, spotColor = Palette.Ink)
            .clip(shape)
            .background(Color.White)
            // a card never lets a touch through to what's under it
            .pointerInput(Unit) { awaitPointerEventScope { while (true) awaitPointerEvent() } }
            .padding(horizontal = 18.dp, vertical = 16.dp),
    ) {
        // progress
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Step ${index + 1} of $total", style = Type.Small.copy(fontSize = 12.sp, color = Palette.Plum), modifier = Modifier.weight(1f))
            if (!last) {
                Text(
                    "Skip tour",
                    style = Type.Label.copy(color = Palette.Muted),
                    modifier = Modifier.clip(RoundedCornerShape(10.dp)).clickable(role = Role.Button, onClick = onSkip).padding(horizontal = 8.dp, vertical = 6.dp),
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        Box(Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(3.dp)).background(Palette.Lilac)) {
            val p by animateFloatAsState((index + 1f) / total, tween(400), label = "progress")
            Box(Modifier.fillMaxWidth(p).height(5.dp).clip(RoundedCornerShape(3.dp)).background(Palette.Plum))
        }
        Spacer(Modifier.height(12.dp))
        androidx.compose.material3.Text(s.title, style = Type.Heading)
        Spacer(Modifier.height(6.dp))
        androidx.compose.material3.Text(s.body, style = Type.Body)
        if (s.tryIt) {
            Spacer(Modifier.height(6.dp))
            Text("Try it: tap the glowing spot, or press Next", style = Type.Small.copy(color = Palette.Plum))
        }
        Spacer(Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            if (index > 0 && !last) {
                SoftButton("Back", Modifier.weight(1f), height = 48.dp, onClick = onBack)
            }
            Box(
                Modifier
                    .weight(if (index > 0 && !last) 1.6f else 1f)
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
