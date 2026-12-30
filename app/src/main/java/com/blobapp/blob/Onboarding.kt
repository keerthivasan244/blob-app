package com.blobapp.blob

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/*
 * The first time Blob opens: calm and simple. One idea per screen, a lot of white space,
 * Mochi in the middle, and one big button at the bottom. Screens glide into each other,
 * and a slim progress bar shows how far along you are.
 */

/** The warm paper white the first-run screens (and the launch splash) sit on. */
val OnboardingPaper get() = Palette.Cream
private val FieldTint get() = Palette.LilacSoft
private val Hairline get() = Palette.LilacLine
private val Smooth = CubicBezierEasing(0.2f, 0f, 0f, 1f)

private enum class Step { WELCOME, NAME, HELLO, COLOUR, GOALS, APPS, READY }

private data class Goal(val id: String, val emoji: String, val label: String, val task: String, val tag: String)

private val Goals = listOf(
    Goal("scroll", "📱", "Scroll less", "Leave my phone in another room for an hour", "Me"),
    Goal("focus", "🎯", "Focus deeper", "Do one 25 minute focus session", "Work"),
    Goal("tasks", "✅", "Get my tasks done", "Write down three things to do today", "Home"),
    Goal("study", "📚", "Study better", "Study for 25 minutes without my phone", "Study"),
    Goal("sleep", "🌙", "Wind down at night", "No phone for 30 minutes before bed", "Me"),
)

private val NameIdeas = listOf(
    "Mochi", "Pudding", "Bean", "Dumpling", "Peanut", "Biscuit", "Noodle",
    "Pebble", "Muffin", "Tofu", "Bubbles", "Sprout", "Marshmallow", "Pip",
)

@Composable
fun Onboarding(store: BlobStore) {
    val context = LocalContext.current
    var step by rememberSaveable { mutableStateOf(Step.WELCOME) }
    var forward by remember { mutableStateOf(true) }
    var name by rememberSaveable { mutableStateOf("Mochi") }
    var colorId by rememberSaveable { mutableStateOf(BlobColors[0].id) }
    var goals by rememberSaveable { mutableStateOf(listOf<String>()) }
    val shownName = name.trim().ifBlank { "Mochi" }
    val color = BlobColors.first { it.id == colorId }

    fun go(to: Step) {
        forward = to.ordinal > step.ordinal
        step = to
        Sound.tap()
    }

    fun finish() {
        store.setName(shownName)
        store.setColor(colorId)
        Goals.filter { it.id in goals }.forEach { store.addTask(tr(it.task), it.tag) }
        store.claimWelcomeXpOnce()
        store.setOnboarded()
    }

    BackHandler(enabled = step != Step.WELCOME && step != Step.READY) { go(Step.entries[step.ordinal - 1]) }

    Column(Modifier.fillMaxSize().background(OnboardingPaper)) {
        val withBar = step != Step.WELCOME && step != Step.READY
        AnimatedVisibility(
            withBar,
            enter = fadeIn(tween(300)) + expandVertically(tween(420, easing = Smooth)),
            exit = fadeOut(tween(200)) + shrinkVertically(tween(420, easing = Smooth)),
        ) {
            ProgressHeader(progress = step.ordinal / 6f, onBack = { go(Step.entries[step.ordinal - 1]) })
        }

        AnimatedContent(
            targetState = step,
            modifier = Modifier.weight(1f).fillMaxWidth(),
            transitionSpec = {
                val dir = if (forward) 1 else -1
                (slideInHorizontally(tween(460, easing = Smooth)) { it * dir / 5 } + fadeIn(tween(340, delayMillis = 80)))
                    .togetherWith(slideOutHorizontally(tween(460, easing = Smooth)) { -it * dir / 5 } + fadeOut(tween(180)))
            },
            label = "onboarding",
        ) { s ->
            when (s) {
                Step.WELCOME -> WelcomePage(onStart = { go(Step.NAME) }, onPrivacy = {
                    runCatching {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(PRIVACY_POLICY_URL)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                    }
                })
                Step.NAME -> NamePage(name, { name = it.take(16) }, color, onNext = { if (name.isNotBlank()) go(Step.HELLO) })
                Step.HELLO -> HelloPage(shownName, color, onNext = { go(Step.COLOUR) })
                Step.COLOUR -> ColourPage(shownName, colorId, { colorId = it; Sound.tap() }, onNext = { go(Step.GOALS) })
                Step.GOALS -> GoalsPage(
                    color = color,
                    picked = goals,
                    onToggle = { id -> goals = if (id in goals) goals - id else goals + id; Sound.tap() },
                    onNext = { go(Step.APPS) },
                )
                Step.APPS -> AppPicker(
                    store = store,
                    title = "Which apps should $shownName guard?",
                    subtitle = "Pick the ones you open without thinking. $shownName will pause you first. You can change this any time.",
                    doneLabel = "Done",
                    background = OnboardingPaper,
                    showBack = false,
                    onDone = { picked ->
                        store.setLimitedApps(picked)
                        go(Step.READY)
                    },
                    onBack = { go(Step.GOALS) },
                )
                Step.READY -> ReadyPage(shownName, color, Goals.filter { it.id in goals }, onGo = { Sound.play("jump", 0.45f); finish() })
            }
        }
    }
}

// ---------------------------------------------------------------- screens

/** The welcome only plays its entrance once; coming back to it shows it settled. */
private var welcomePlayed = false

/**
 * The very first screen. At first there is only Mochi, in the middle: he wobbles into being like
 * jelly, waves hello, then floats up, and only then do the words and the button arrive. There is
 * nothing to tap until he has finished, so nobody skips his hello.
 */
@Composable
private fun WelcomePage(onStart: () -> Unit, onPrivacy: () -> Unit) {
    val grow = remember { Animatable(if (welcomePlayed) 1f else 0f) }
    val rise = remember { Animatable(if (welcomePlayed) 1f else 0f) }
    val words = remember { Animatable(if (welcomePlayed) 1f else 0f) }
    val button = remember { Animatable(if (welcomePlayed) 1f else 0f) }
    val wave = remember { Animatable(0f) }

    // One continuous movement, each part flowing into the next: he wobbles up out of the floor
    // beaming, his little arm pops out and waves at you for a good while, he tucks it away as he
    // floats up, and only then do the words follow him. His face never changes, so nothing jumps.
    LaunchedEffect(Unit) {
        if (welcomePlayed) return@LaunchedEffect
        delay(120)
        Sound.play("hop", 0.3f)
        // one unbroken movement: the arm starts lifting while he is still springing up, so the
        // entrance flows straight into the wave, and the wave flows straight into the rise
        coroutineScope {
            launch { grow.animateTo(1f, spring(dampingRatio = 0.42f, stiffness = 140f)) }
            // no sway: as he wobbles up he is already beaming, and his little arm pops out to wave
            delay(150)
            wave.animateTo(1f, tween(500, easing = Smooth))
            // a good long, happy hello before anything else appears
            delay(3200)
            launch { wave.animateTo(0f, tween(650, easing = Smooth)) }
            launch { rise.animateTo(1f, tween(1100, easing = Smooth)) }
            // the words wait until his arm is tucked away
            delay(700)
            launch { words.animateTo(1f, tween(750, easing = Smooth)) }
            delay(520)
            button.animateTo(1f, tween(650, easing = Smooth))
        }
        welcomePlayed = true
    }

    BoxWithConstraints(Modifier.fillMaxSize()) {
        val size = 196.dp
        val restY = maxHeight * 0.34f
        val centre = lerp(maxHeight / 2, restY, rise.value)
        val g = grow.value
        Blob(
            Modifier
                .size(size)
                .align(Alignment.TopCenter)
                .offset(y = centre - size / 2)
                .graphicsLayer {
                    // jelly: grows from the floor, and overshoots taller than wide, then settles
                    transformOrigin = TransformOrigin(0.5f, 1f)
                    scaleX = g.coerceAtLeast(0f)
                    scaleY = (g + (g - 1f) * 0.7f).coerceAtLeast(0f)
                    alpha = (g * 3f).coerceIn(0f, 1f)
                },
            mood = BlobMood.CALM,
            color = BlobColors[0],
            description = "Mochi",
            wave = wave.value,
            joy = 1f, // beaming from his very first frame, so his face never changes mid-entrance
        )
        Column(
            Modifier
                .align(Alignment.TopCenter)
                .offset(y = restY + 112.dp)
                .padding(horizontal = 32.dp)
                .alpha(words.value)
                .graphicsLayer { translationY = (1f - words.value) * 44f },
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text("Blob", style = Type.Title.copy(fontSize = 44.sp, letterSpacing = (-1).sp), textAlign = TextAlign.Center)
            Spacer(Modifier.height(6.dp))
            Text(
                "Your cosy little focus friend.",
                style = Type.Body.copy(fontSize = 17.sp, color = Palette.Muted),
                textAlign = TextAlign.Center,
            )
        }
        if (button.value > 0f) {
            Column(
                Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 20.dp)
                    .alpha(button.value)
                    .graphicsLayer { translationY = (1f - button.value) * 60f },
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                ChunkyButton("Get started", onClick = onStart)
                Spacer(Modifier.height(14.dp))
                Text("No account. Everything stays on your phone.", style = Type.Small, textAlign = TextAlign.Center)
                Text(
                    "Privacy policy",
                    style = Type.Small.copy(color = Palette.Plum, textDecoration = TextDecoration.Underline),
                    modifier = Modifier.clip(RoundedCornerShape(8.dp)).clickable(role = Role.Button, onClick = onPrivacy).padding(6.dp),
                )
            }
        }
    }
}

@Composable
private fun NamePage(name: String, onName: (String) -> Unit, color: BlobColor, onNext: () -> Unit) {
    val keyboard = LocalSoftwareKeyboardController.current
    val focus = LocalFocusManager.current
    val next = {
        keyboard?.hide()
        focus.clearFocus()
        onNext()
    }
    PageWithButton(button = { ChunkyButton("Next", enabled = name.isNotBlank(), onClick = next) }) {
        Spacer(Modifier.height(8.dp))
        Bubble("Hi! I'm a little blob, and I'd love to move in with you. What would you like to call me?")
        Spacer(Modifier.height(14.dp))
        Blob(Modifier.size(156.dp), mood = BlobMood.HAPPY, color = color)
        Spacer(Modifier.height(24.dp))
        NameInput(name, onName, onDone = next)
        Spacer(Modifier.height(6.dp))
        Row(
            Modifier
                .clip(RoundedCornerShape(50))
                .clickable(role = Role.Button) {
                    onName(NameIdeas.filter { it != name.trim() }.random())
                    Sound.tap()
                }
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("🎲", fontSize = 16.sp)
            Spacer(Modifier.width(6.dp))
            Text("Shuffle", style = Type.BodyBold.copy(color = Palette.Plum))
        }
        Text("You can change it later.", style = Type.Small)
    }
}

/**
 * Right after you name your blob: Mochi crouches, springs up into a twirl, lands with a squash and a
 * little bounce, and a burst of confetti goes off. Then the new name pops in.
 */
@Composable
private fun HelloPage(name: String, color: BlobColor, onNext: () -> Unit) {
    val jump = remember { Animatable(0f) }      // 0 on the floor .. 1 at the top
    val squash = remember { Animatable(1f) }    // body height; width follows so the volume stays
    val spin = remember { Animatable(0f) }      // degrees
    val burst = remember { Animatable(0f) }     // confetti, 0..1
    val title = remember { Animatable(0f) }
    val button = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        delay(350)
        squash.animateTo(0.78f, tween(220, easing = FastOutSlowInEasing))           // crouch
        Sound.play("jump", 0.4f)
        val effect = this
        coroutineScope {
            launch { squash.animateTo(1.14f, tween(160)) }                           // stretch on take-off
            launch { spin.animateTo(360f, tween(720, easing = Smooth)) }             // twirl in the air
            jump.animateTo(1f, tween(360, easing = CubicBezierEasing(0.2f, 0.7f, 0.4f, 1f)))
            effect.launch { burst.animateTo(1f, tween(1300, easing = LinearEasing)) } // confetti at the top
            launch { squash.animateTo(1f, tween(200)) }
            jump.animateTo(0f, tween(320, easing = CubicBezierEasing(0.6f, 0f, 0.8f, 0.4f)))
        }
        Sound.play("hop", 0.3f)
        squash.snapTo(0.8f)                                                          // land
        launch { squash.animateTo(1f, spring(dampingRatio = 0.3f, stiffness = 420f)) }
        delay(160)
        title.animateTo(1f, spring(dampingRatio = 0.55f, stiffness = 260f))
        delay(250)
        button.animateTo(1f, tween(500, easing = Smooth))
    }

    Column(Modifier.fillMaxSize()) {
        Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.size(300.dp), contentAlignment = Alignment.BottomCenter) {
                    Confetti(Modifier.matchParentSize(), burst.value)
                    val sq = squash.value
                    Blob(
                        Modifier
                            .size(190.dp)
                            .graphicsLayer {
                                // the leap and the twirl turn round his middle
                                translationY = -jump.value * 120.dp.toPx()
                                rotationZ = spin.value
                            }
                            .graphicsLayer {
                                // the squash and stretch stay anchored at his feet
                                transformOrigin = TransformOrigin(0.5f, 0.9f)
                                scaleY = sq
                                scaleX = 1f / kotlin.math.sqrt(sq)
                            },
                        mood = BlobMood.HAPPY,
                        color = color,
                    )
                }
                Spacer(Modifier.height(18.dp))
                Column(
                    Modifier.padding(horizontal = 28.dp).graphicsLayer {
                        alpha = title.value.coerceIn(0f, 1f)
                        scaleX = 0.7f + 0.3f * title.value
                        scaleY = 0.7f + 0.3f * title.value
                    },
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text("$name!", style = Type.Title.copy(fontSize = 38.sp), textAlign = TextAlign.Center)
                    Spacer(Modifier.height(6.dp))
                    Text("I love my new name.", style = Type.Body.copy(fontSize = 17.sp, color = Palette.Muted), textAlign = TextAlign.Center)
                }
            }
        }
        Box(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(top = 8.dp, bottom = 20.dp)
                .alpha(button.value)
                .graphicsLayer { translationY = (1f - button.value) * 40f },
        ) {
            if (button.value > 0f) ChunkyButton("Next", onClick = onNext)
            else Spacer(Modifier.height(63.dp))
        }
    }
}

/** A quick, tidy burst: soft dots and little stars flying out and falling, in the app's colours. */
@Composable
private fun Confetti(modifier: Modifier, t: Float) {
    if (t <= 0f || t >= 1f) return
    val colours = listOf(Color(0xFFFF9466), Palette.Plum, Color(0xFF5FCF95), Color(0xFFF5BF3C), Color(0xFFF06FA8), Color(0xFF5AAEF0))
    Canvas(modifier) {
        val origin = Offset(size.width / 2f, size.height * 0.42f)
        val count = 18
        for (i in 0 until count) {
            val a = (i / count.toFloat()) * 2f * Math.PI.toFloat() + (i % 3) * 0.21f
            val speed = size.minDimension * (0.42f + 0.14f * ((i * 7) % 5) / 4f)
            val ease = 1f - (1f - t) * (1f - t)
            val x = origin.x + kotlin.math.cos(a) * speed * ease
            val y = origin.y + kotlin.math.sin(a) * speed * ease + size.height * 0.35f * t * t
            val fade = if (t < 0.65f) 1f else (1f - t) / 0.35f
            val c = colours[i % colours.size].copy(alpha = fade)
            val r = 5.dp.toPx() * (1f - 0.35f * t)
            if (i % 3 == 0) {
                // a little four-point star
                val p = Path().apply {
                    moveTo(x, y - r * 1.8f); lineTo(x + r * 0.5f, y - r * 0.5f); lineTo(x + r * 1.8f, y)
                    lineTo(x + r * 0.5f, y + r * 0.5f); lineTo(x, y + r * 1.8f); lineTo(x - r * 0.5f, y + r * 0.5f)
                    lineTo(x - r * 1.8f, y); lineTo(x - r * 0.5f, y - r * 0.5f); close()
                }
                drawPath(p, c)
            } else {
                drawCircle(c, r, Offset(x, y))
            }
        }
        // a soft ring that opens out and fades
        val ring = size.minDimension * 0.2f + size.minDimension * 0.35f * t
        drawCircle(Color(0xFFFFD66B).copy(alpha = (1f - t) * 0.6f), ring, origin, style = androidx.compose.ui.graphics.drawscope.Stroke(3.dp.toPx()))
    }
}

@Composable
private fun ColourPage(name: String, colorId: String, onPick: (String) -> Unit, onNext: () -> Unit) {
    val target = BlobColors.first { it.id == colorId }
    val light by animateColorAsState(target.light, tween(450), label = "light")
    val main by animateColorAsState(target.main, tween(450), label = "main")
    val pop = remember { Animatable(1f) }
    LaunchedEffect(colorId) {
        pop.snapTo(0.9f)
        pop.animateTo(1f, spring(dampingRatio = 0.42f, stiffness = 380f))
    }

    PageWithButton(button = { ChunkyButton("Next", onClick = onNext) }) {
        Spacer(Modifier.height(8.dp))
        Text("Pick a colour for $name", style = Type.Title.copy(fontSize = 26.sp), textAlign = TextAlign.Center)
        Spacer(Modifier.height(6.dp))
        Text("More colours unlock as $name grows.", style = Type.Body.copy(color = Palette.Muted), textAlign = TextAlign.Center)
        Spacer(Modifier.height(28.dp))
        Box(Modifier.size(230.dp), contentAlignment = Alignment.Center) {
            Box(Modifier.size(210.dp).clip(CircleShape).background(light.copy(alpha = 0.55f)))
            Blob(
                Modifier.size(180.dp).graphicsLayer { scaleX = pop.value; scaleY = 2f - pop.value },
                mood = BlobMood.HAPPY,
                color = BlobColor(target.id, target.name, light, main, 1),
            )
        }
        Spacer(Modifier.height(32.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            BlobColors.filter { it.unlockLevel <= 1 }.forEach { c -> Swatch(c, c.id == colorId) { onPick(c.id) } }
        }
        Spacer(Modifier.height(12.dp))
        Text(target.name, style = Type.BodyBold.copy(color = Palette.Muted))
    }
}

@Composable
private fun GoalsPage(color: BlobColor, picked: List<String>, onToggle: (String) -> Unit, onNext: () -> Unit) {
    PageWithButton(button = {
        if (picked.isEmpty()) ChunkyButton("Skip", secondary = true, onClick = onNext)
        else ChunkyButton("Next", onClick = onNext)
    }) {
        Spacer(Modifier.height(4.dp))
        Blob(Modifier.size(112.dp), mood = BlobMood.CALM, color = color)
        Spacer(Modifier.height(14.dp))
        Text("What would you like help with?", style = Type.Title.copy(fontSize = 26.sp), textAlign = TextAlign.Center)
        Spacer(Modifier.height(6.dp))
        Text("Pick as many as you like.", style = Type.Body.copy(color = Palette.Muted), textAlign = TextAlign.Center)
        Spacer(Modifier.height(22.dp))
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Goals.forEach { g -> ChoiceRow(g.emoji, g.label, g.id in picked) { onToggle(g.id) } }
        }
    }
}

@Composable
private fun ReadyPage(name: String, color: BlobColor, goals: List<Goal>, onGo: () -> Unit) {
    var shown by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { delay(120); shown = true }
    val t by animateFloatAsState(if (shown) 1f else 0f, tween(700, easing = Smooth), label = "ready")

    PageWithButton(button = { ChunkyButton("Let's go", onClick = onGo) }) {
        Spacer(Modifier.height(36.dp))
        Box(Modifier.size(230.dp), contentAlignment = Alignment.BottomCenter) {
            FloatingHearts(Modifier.matchParentSize())
            Blob(Modifier.size(190.dp).graphicsLayer { scaleX = 0.8f + 0.2f * t; scaleY = 0.8f + 0.2f * t }, mood = BlobMood.HAPPY, color = color)
        }
        Spacer(Modifier.height(20.dp))
        Column(Modifier.alpha(t).graphicsLayer { translationY = (1f - t) * 30f }, horizontalAlignment = Alignment.CenterHorizontally) {
            Text("$name has moved in!", style = Type.Title.copy(fontSize = 28.sp), textAlign = TextAlign.Center)
            Spacer(Modifier.height(6.dp))
            Text("Your cosy house is ready. Let's go and see it.", style = Type.Body.copy(color = Palette.Muted), textAlign = TextAlign.Center)
            if (goals.isNotEmpty()) {
                Spacer(Modifier.height(24.dp))
                Column(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(Color.White)
                        .border(1.5.dp, Hairline, RoundedCornerShape(22.dp))
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text("Your first steps", style = Type.Section)
                    goals.forEach { g ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(g.emoji, fontSize = 18.sp)
                            Spacer(Modifier.width(12.dp))
                            Text(g.task, style = Type.Body, modifier = Modifier.weight(1f))
                        }
                    }
                    Text("Added to your tasks.", style = Type.Small)
                }
            }
        }
    }
}

// ---------------------------------------------------------------- pieces

/** A screen's content, centred and scrollable, with its button pinned to the bottom. */
@Composable
private fun PageWithButton(button: @Composable () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxSize()) {
        Column(
            Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            content = content,
        )
        Box(Modifier.fillMaxWidth().padding(horizontal = 24.dp).padding(top = 8.dp, bottom = 20.dp)) { button() }
    }
}

@Composable
private fun ProgressHeader(progress: Float, onBack: () -> Unit) {
    val shown by animateFloatAsState(progress, spring(dampingRatio = 0.8f, stiffness = 120f), label = "progress")
    Row(
        Modifier.fillMaxWidth().height(56.dp).padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.size(40.dp).clip(CircleShape).clickable(role = Role.Button, onClickLabel = "Back", onClick = onBack),
            contentAlignment = Alignment.Center,
        ) { LineIcon(Icons.Back, Palette.Muted, 20.dp, contentDescription = "Back") }
        Spacer(Modifier.width(8.dp))
        Box(Modifier.weight(1f).height(10.dp).clip(RoundedCornerShape(50)).background(Hairline)) {
            Box(Modifier.fillMaxHeight().fillMaxWidth(shown.coerceIn(0.04f, 1f)).clip(RoundedCornerShape(50)).background(Palette.Plum))
        }
        Spacer(Modifier.width(48.dp))
    }
}

/** The main button: a soft, chunky pill that presses down when you touch it. */
@Composable
private fun ChunkyButton(text: String, enabled: Boolean = true, secondary: Boolean = false, onClick: () -> Unit) {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val lip = 5.dp
    val down by animateDpAsState(if (pressed && enabled) lip else 0.dp, tween(70), label = "press")
    val shape = RoundedCornerShape(20.dp)
    val face = when { !enabled -> FieldTint; secondary -> Color.White; else -> Palette.Plum }
    val edge = when { !enabled -> Hairline; secondary -> Hairline; else -> Palette.PlumDark }
    val ink = when { !enabled -> Palette.Muted.copy(alpha = 0.6f); secondary -> Palette.Ink; else -> Color.White }
    Box(Modifier.fillMaxWidth().height(58.dp + lip)) {
        Box(Modifier.fillMaxWidth().height(58.dp).align(Alignment.BottomCenter).clip(shape).background(edge))
        Box(
            Modifier
                .fillMaxWidth()
                .height(58.dp)
                .offset(y = down)
                .clip(shape)
                .background(face)
                .then(if (secondary) Modifier.border(1.5.dp, Hairline, shape) else Modifier)
                .clickable(source, indication = null, enabled = enabled, role = Role.Button, onClick = onClick),
            contentAlignment = Alignment.Center,
        ) {
            Text(text, style = TextStyle(fontFamily = Fredoka, fontWeight = FontWeight.SemiBold, fontSize = 18.sp, color = ink))
        }
    }
}

/** Mochi talking: a soft rounded bubble with a little tail pointing down at Mochi. */
@Composable
private fun Bubble(text: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text,
            style = Type.Body.copy(fontSize = 16.sp, lineHeight = 23.sp),
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(FieldTint)
                .padding(horizontal = 20.dp, vertical = 16.dp),
        )
        Canvas(Modifier.size(22.dp, 11.dp)) {
            val p = Path().apply {
                moveTo(0f, 0f); lineTo(size.width, 0f); lineTo(size.width / 2f, size.height); close()
            }
            drawPath(p, FieldTint)
        }
    }
}

@Composable
private fun NameInput(value: String, onChange: (String) -> Unit, onDone: () -> Unit) {
    val source = remember { MutableInteractionSource() }
    var focused by remember { mutableStateOf(false) }
    val border by animateColorAsState(if (focused) Palette.Plum else Hairline, tween(200), label = "border")
    val shape = RoundedCornerShape(18.dp)
    BasicTextField(
        value = value,
        onValueChange = onChange,
        singleLine = true,
        interactionSource = source,
        textStyle = TextStyle(fontFamily = Fredoka, fontWeight = FontWeight.SemiBold, fontSize = 22.sp, color = Palette.Ink, textAlign = TextAlign.Center),
        cursorBrush = SolidColor(Palette.Plum),
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Done),
        keyboardActions = KeyboardActions(onDone = { onDone() }),
        modifier = Modifier
            .fillMaxWidth()
            .onFocusChanged { focused = it.hasFocus || it.isFocused },
        decorationBox = { inner ->
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(62.dp)
                    .clip(shape)
                    .background(Color.White)
                    .border(2.dp, border, shape)
                    .padding(horizontal = 48.dp),
                contentAlignment = Alignment.Center,
            ) {
                if (value.isEmpty()) {
                    Text("Name your blob", style = TextStyle(fontFamily = Fredoka, fontSize = 20.sp, color = Palette.Muted.copy(alpha = 0.5f)))
                }
                inner()
            }
        },
    )
}

@Composable
private fun Swatch(c: BlobColor, selected: Boolean, onClick: () -> Unit) {
    val ring by animateColorAsState(if (selected) Palette.Ink else Color.Transparent, tween(200), label = "ring")
    val scale by animateFloatAsState(if (selected) 1f else 0.86f, spring(dampingRatio = 0.5f), label = "swatch")
    Box(
        Modifier
            .size(54.dp)
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .clip(CircleShape)
            .border(3.dp, ring, CircleShape)
            .padding(6.dp)
            .clip(CircleShape)
            .background(androidx.compose.ui.graphics.Brush.radialGradient(listOf(c.light, c.main)))
            .clickable(role = Role.RadioButton, onClickLabel = c.name, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        AnimatedVisibility(selected, enter = scaleIn(spring(dampingRatio = 0.5f)) + fadeIn(), exit = scaleOut() + fadeOut()) {
            LineIcon(Icons.Check, Color.White, 20.dp)
        }
    }
}

@Composable
private fun ChoiceRow(emoji: String, label: String, selected: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(18.dp)
    val border by animateColorAsState(if (selected) Palette.Plum else Hairline, tween(180), label = "choiceBorder")
    val fill by animateColorAsState(if (selected) Palette.LilacSoft else Color.White, tween(180), label = "choiceFill")
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 62.dp)
            .clip(shape)
            .background(fill)
            .border(if (selected) 2.dp else 1.5.dp, border, shape)
            .clickable(role = Role.Checkbox, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(emoji, fontSize = 22.sp)
        Spacer(Modifier.width(14.dp))
        Text(label, style = Type.BodyBold.copy(fontSize = 16.sp), modifier = Modifier.weight(1f))
        Box(
            Modifier
                .size(26.dp)
                .clip(CircleShape)
                .background(if (selected) Palette.Plum else Color.White)
                .border(2.dp, if (selected) Palette.Plum else Hairline, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            if (selected) LineIcon(Icons.Check, Color.White, 16.dp)
        }
    }
}

/** A few soft hearts drifting up around Mochi on the last screen. */
@Composable
private fun FloatingHearts(modifier: Modifier) {
    val motion = rememberInfiniteTransition(label = "hearts")
    val t by motion.animateFloat(0f, 1f, infiniteRepeatable(tween(3600, easing = LinearEasing), RepeatMode.Restart), label = "t")
    val pink = Color(0xFFFF6F95)
    Canvas(modifier) {
        val spots = listOf(0.16f to 0f, 0.84f to 0.33f, 0.3f to 0.66f, 0.7f to 0.15f)
        spots.forEach { (x, phase) ->
            val p = (t + phase) % 1f
            val alpha = when { p < 0.2f -> p / 0.2f; p > 0.7f -> (1f - p) / 0.3f; else -> 1f }
            val s = size.minDimension * 0.07f * (0.8f + 0.4f * p)
            val c = Offset(size.width * x, size.height * (0.75f - 0.6f * p))
            val h = Path().apply {
                moveTo(c.x, c.y + s * 0.9f)
                cubicTo(c.x - s * 1.3f, c.y + s * 0.1f, c.x - s * 0.9f, c.y - s * 0.9f, c.x, c.y - s * 0.3f)
                cubicTo(c.x + s * 0.9f, c.y - s * 0.9f, c.x + s * 1.3f, c.y + s * 0.1f, c.x, c.y + s * 0.9f)
                close()
            }
            drawPath(h, pink.copy(alpha = alpha.coerceIn(0f, 1f) * 0.85f))
        }
    }
}
