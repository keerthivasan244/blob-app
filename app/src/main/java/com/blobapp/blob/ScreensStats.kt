package com.blobapp.blob

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.time.temporal.TemporalAdjusters
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.roundToInt

/** The week starts on Sunday everywhere in Blob. */
fun weekStart(day: LocalDate): LocalDate = day.with(TemporalAdjusters.previousOrSame(DayOfWeek.SUNDAY))

enum class Range(val label: String) { DAY("Day"), WEEK("Week"), MONTH("Month"), M3("3M"), M6("6M"), YEAR("Year") }

enum class Metric(val label: String, val tint: Color, val bg: Color) {
    WALK("Walk-aways", Palette.MintText, Palette.MintBg),
    FOCUS("Focus", Palette.Orange, Palette.PeachTint),
    TASKS("Tasks", Palette.PlumDark, Palette.Lilac),
    XP("XP", Color(0xFFB07A00), Palette.Butter);

    fun of(d: DayStats): Int = when (this) {
        WALK -> d.resisted
        FOCUS -> d.focusMinutes
        TASKS -> d.tasksDone
        XP -> d.xpGained
    }

    fun format(v: Int): String = if (this == FOCUS) formatMinutes(v) else "$v"
}

/** One bar of the chart: the days it covers and a short label under it ("" for none). */
private class Bucket(val from: LocalDate, val to: LocalDate, val label: String, val isNow: Boolean)

/** A period on screen: its title, its days and how the chart splits them. */
private class Period(val title: String, val from: LocalDate, val to: LocalDate, val buckets: List<Bucket>, val per: String)

private fun fmt(pattern: String) = DateTimeFormatter.ofPattern(pattern, Lang.locale)
private fun dayLetter(d: LocalDate) = d.dayOfWeek.getDisplayName(TextStyle.SHORT, Lang.locale).take(2)
private fun monthShort(d: LocalDate) = d.month.getDisplayName(TextStyle.SHORT, Lang.locale).take(3)

/** The period [offset] steps back from now (0 = the current one). */
private fun period(range: Range, offset: Int, today: LocalDate): Period {
    fun days(from: LocalDate, to: LocalDate, label: (LocalDate) -> String) =
        generateSequence(from) { it.plusDays(1) }.takeWhile { !it.isAfter(to) }.map { Bucket(it, it, label(it), it == today) }.toList()
    fun weeks(from: LocalDate, to: LocalDate): List<Bucket> {
        var w = weekStart(from)
        val out = ArrayList<Bucket>()
        while (!w.isAfter(to)) {
            val end = w.plusDays(6)
            val first = out.isEmpty() || w.month != w.minusDays(7).month
            out += Bucket(maxOf(w, from), minOf(end, to), if (first) monthShort(if (w.isBefore(from)) from else w) else "", !today.isBefore(w) && !today.isAfter(end))
            w = w.plusDays(7)
        }
        return out
    }
    fun months(from: LocalDate, count: Int) = (0 until count).map { i ->
        val m = from.plusMonths(i.toLong())
        val end = m.with(TemporalAdjusters.lastDayOfMonth())
        Bucket(m, end, monthShort(m), today.year == m.year && today.month == m.month)
    }
    return when (range) {
        Range.DAY -> {
            val d = today.minusDays(offset.toLong())
            val title = when (offset) { 0 -> tr("Today"); 1 -> tr("Yesterday"); else -> d.format(fmt("EEE, d MMM yyyy")) }
            val ws = weekStart(d)
            // the chart shows the whole week around that day, the day itself picked out
            Period(title, d, d, days(ws, ws.plusDays(6)) { dayLetter(it) }.map { Bucket(it.from, it.to, it.label, it.from == d) }, "per day")
        }
        Range.WEEK -> {
            val ws = weekStart(today).minusWeeks(offset.toLong())
            val we = ws.plusDays(6)
            val title = when (offset) { 0 -> tr("This week"); 1 -> tr("Last week"); else -> "${ws.format(fmt("d MMM"))} – ${we.format(fmt("d MMM yyyy"))}" }
            Period(title, ws, we, days(ws, we) { dayLetter(it) }, "per day")
        }
        Range.MONTH -> {
            val ms = today.withDayOfMonth(1).minusMonths(offset.toLong())
            val me = ms.with(TemporalAdjusters.lastDayOfMonth())
            Period(ms.format(fmt("MMMM yyyy")), ms, me, days(ms, me) { if (it.dayOfMonth == 1 || it.dayOfMonth % 7 == 1) "${it.dayOfMonth}" else "" }, "per day")
        }
        Range.M3, Range.M6 -> {
            val n = if (range == Range.M3) 3L else 6L
            val end = today.withDayOfMonth(1).minusMonths(offset * n).with(TemporalAdjusters.lastDayOfMonth())
            val start = end.withDayOfMonth(1).minusMonths(n - 1)
            Period("${start.format(fmt("MMM yyyy"))} – ${end.format(fmt("MMM yyyy"))}", start, end, weeks(start, end), "per week")
        }
        Range.YEAR -> {
            val ys = today.withDayOfYear(1).minusYears(offset.toLong())
            Period(ys.format(fmt("yyyy")), ys, ys.plusYears(1).minusDays(1), months(ys, 12), "per month")
        }
    }
}

/** Sums per bar and in total, read from the day-by-day history the store keeps. */
private class Totals(val bars: IntArray, val total: Map<Metric, Int>, val activeDays: Int)

private fun totals(store: BlobStore, p: Period, metric: Metric, today: LocalDate): Totals {
    val cache = HashMap<LocalDate, DayStats>()
    fun day(d: LocalDate) = cache.getOrPut(d) { store.stats(d) }
    fun span(a: LocalDate, b: LocalDate) = generateSequence(a) { it.plusDays(1) }.takeWhile { !it.isAfter(b) && !it.isAfter(today) }
    val bars = IntArray(p.buckets.size) { i -> span(p.buckets[i].from, p.buckets[i].to).sumOf { metric.of(day(it)) } }
    val total = Metric.entries.associateWith { m -> span(p.from, p.to).sumOf { m.of(day(it)) } }
    val active = span(p.from, p.to).count { d -> Metric.entries.any { it.of(day(d)) > 0 } }
    return Totals(bars, total, active)
}

/** Your history in the jar: pick a time span, step back through it, and see how each part went. */
@Composable
fun StatsHistory(store: BlobStore) {
    dataVersion()
    var range by rememberSaveable { mutableStateOf(Range.WEEK) }
    var offset by rememberSaveable { mutableIntStateOf(0) }
    var metric by rememberSaveable { mutableStateOf(Metric.WALK) }
    var picked by remember { mutableStateOf<Int?>(null) }
    var direction by remember { mutableIntStateOf(0) }
    val today = LocalDate.now()
    val p = remember(range, offset, today, Lang.code) { period(range, offset, today) }
    val previous = remember(range, offset, today) { period(range, offset + 1, today) }
    val t = totals(store, p, metric, today)
    val before = totals(store, previous, metric, today)
    // nothing to step back to before the day Blob was installed
    val canGoBack = !previous.to.isBefore(store.firstDay())
    fun step(by: Int) {
        val next = (offset + by).coerceAtLeast(0)
        if (next != offset && (by < 0 || canGoBack)) { direction = by; offset = next; picked = null }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Your history", style = Type.Section)

        RangeTabs(range) { range = it; offset = 0; picked = null; direction = 0 }

        BlobCard(padding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp, vertical = 12.dp)) {
            // ‹ period ›
            Row(verticalAlignment = Alignment.CenterVertically) {
                Arrow(left = true, enabled = canGoBack) { step(1) }
                AnimatedContent(
                    targetState = p.title,
                    transitionSpec = {
                        val dir = if (direction > 0) -1 else 1
                        (slideInHorizontally(tween(260)) { it / 3 * dir } + fadeIn(tween(220))) togetherWith
                            (slideOutHorizontally(tween(220)) { -it / 3 * dir } + fadeOut(tween(160)))
                    },
                    modifier = Modifier.weight(1f),
                    label = "period",
                ) { title ->
                    androidx.compose.material3.Text(title, style = Type.BodyBold, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                }
                Arrow(left = false, enabled = offset > 0) { step(-1) }
            }
            Spacer(Modifier.height(12.dp))

            // the four numbers for this period; tap one to chart it
            Row(Modifier.padding(horizontal = 4.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Metric.entries.forEach { m ->
                    MetricTile(m, t.total[m] ?: 0, m == metric, Modifier.weight(1f)) { metric = m; picked = null }
                }
            }
            Spacer(Modifier.height(14.dp))

            // the chart
            Bars(p, t.bars, metric, range, offset, picked, onPick = { picked = if (picked == it) null else it }, onSwipe = { step(it) })

            Spacer(Modifier.height(10.dp))
            Summary(p, t, before, metric, picked, range)
        }
    }
}

@Composable
private fun RangeTabs(range: Range, onPick: (Range) -> Unit) {
    BoxWithConstraints(
        Modifier
            .fillMaxWidth()
            .height(44.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(Palette.Card)
            .padding(4.dp),
    ) {
        val w = maxWidth / Range.entries.size
        val x by animateDpAsState(w * range.ordinal, tween(320, easing = FastOutSlowInEasing), label = "tab")
        Box(Modifier.offset(x = x).width(w).fillMaxHeight().clip(RoundedCornerShape(18.dp)).background(Palette.Plum))
        Row(Modifier.fillMaxWidth().fillMaxHeight()) {
            Range.entries.forEach { r ->
                Box(
                    Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(18.dp))
                        .clickable(role = Role.Tab) { onPick(r) },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(r.label, style = Type.Label.copy(fontSize = 13.sp, color = if (r == range) Color.White else Palette.Muted), maxLines = 1)
                }
            }
        }
    }
}

@Composable
private fun Arrow(left: Boolean, enabled: Boolean, onClick: () -> Unit) {
    Box(
        Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(if (enabled) Palette.Lilac else Color.Transparent)
            .clickable(enabled = enabled, role = Role.Button, onClickLabel = tr(if (left) "Earlier" else "Later"), onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        val tint = if (enabled) Palette.Plum else Palette.LilacLine
        Canvas(Modifier.size(16.dp)) {
            val s = size.width
            val a = if (left) 0.62f else 0.38f
            val b = if (left) 0.32f else 0.68f
            drawLine(tint, Offset(s * a, s * 0.2f), Offset(s * b, s * 0.5f), 2.6.dp.toPx(), androidx.compose.ui.graphics.StrokeCap.Round)
            drawLine(tint, Offset(s * b, s * 0.5f), Offset(s * a, s * 0.8f), 2.6.dp.toPx(), androidx.compose.ui.graphics.StrokeCap.Round)
        }
    }
}

@Composable
private fun MetricTile(m: Metric, value: Int, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val shown by animateIntAsState(value, tween(500, easing = FastOutSlowInEasing), label = "count")
    Column(
        modifier
            .clip(RoundedCornerShape(16.dp))
            .background(if (selected) m.bg else Palette.LilacSoft)
            .then(if (selected) Modifier.background(m.tint.copy(alpha = 0.06f)) else Modifier)
            .clickable(role = Role.Tab, onClick = onClick)
            .padding(vertical = 10.dp, horizontal = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        androidx.compose.material3.Text(
            m.format(shown),
            style = Type.Heading.copy(fontSize = 18.sp, color = if (selected) m.tint else Palette.Ink),
            maxLines = 1,
        )
        Text(m.label, style = Type.Small.copy(fontSize = 11.sp, color = if (selected) m.tint else Palette.Muted), maxLines = 1, textAlign = TextAlign.Center)
        Spacer(Modifier.height(4.dp))
        Box(Modifier.width(if (selected) 18.dp else 0.dp).height(3.dp).clip(RoundedCornerShape(2.dp)).background(m.tint))
    }
}

@Composable
private fun Bars(
    p: Period,
    bars: IntArray,
    metric: Metric,
    range: Range,
    offset: Int,
    picked: Int?,
    onPick: (Int) -> Unit,
    onSwipe: (Int) -> Unit,
) {
    // grow the bars in, one after another, whenever what is shown changes
    val grow = remember { Animatable(0f) }
    LaunchedEffect(range, offset, metric) {
        grow.snapTo(0f)
        grow.animateTo(1f, tween(750, easing = FastOutSlowInEasing))
    }
    val max = max(bars.maxOrNull() ?: 0, if (metric == Metric.FOCUS) 30 else 3)
    val n = bars.size
    val avg = if (n > 0) bars.sum().toFloat() / n else 0f
    val labelStyle = Type.Label.copy(fontSize = 10.sp, color = Palette.Muted)
    Column {
        Box(Modifier.fillMaxWidth().height(150.dp)) {
            Canvas(
                Modifier
                    .fillMaxWidth()
                    .height(150.dp)
                    .pointerInput(n) {
                        detectTapGestures { pos -> onPick((pos.x / (size.width / n.toFloat())).toInt().coerceIn(0, n - 1)) }
                    }
                    .pointerInput(Unit) {
                        var dx = 0f
                        detectHorizontalDragGestures(
                            onDragStart = { dx = 0f },
                            onDragEnd = { if (abs(dx) > 80f) onSwipe(if (dx > 0) 1 else -1) },
                        ) { change, amount -> dx += amount; change.consume() }
                    },
            ) {
                val slot = size.width / n
                val barW = (slot * if (n > 20) 0.62f else 0.5f).coerceAtMost(26.dp.toPx())
                val top = 22.dp.toPx()
                val h = size.height - top
                // guide lines
                for (i in 0..2) {
                    val y = top + h * i / 2f
                    drawLine(Palette.LilacLine, Offset(0f, y), Offset(size.width, y), 1.dp.toPx())
                }
                for (i in 0 until n) {
                    val stagger = (grow.value * 1.35f - i.toFloat() / n * 0.35f).coerceIn(0f, 1f)
                    val v = bars[i] / max.toFloat() * stagger
                    val bh = (h * v).coerceAtLeast(if (bars[i] > 0) 4.dp.toPx() else 2.dp.toPx())
                    val x = slot * i + (slot - barW) / 2f
                    val on = picked == i || (picked == null && p.buckets[i].isNow)
                    val col = when {
                        bars[i] == 0 -> Palette.LilacLine
                        on -> metric.tint
                        else -> metric.tint.copy(alpha = 0.38f)
                    }
                    drawRoundRect(col, Offset(x, top + h - bh), Size(barW, bh), CornerRadius(barW / 2.2f))
                }
                // the average, dashed
                if (avg > 0f) {
                    val y = top + h - h * (avg / max) * grow.value
                    drawLine(
                        metric.tint.copy(alpha = 0.55f), Offset(0f, y), Offset(size.width, y), 1.5.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f)),
                    )
                }
            }
            // the picked bar's value, floating above it
            val shown = picked ?: p.buckets.indexOfFirst { it.isNow }.takeIf { it >= 0 }
            if (shown != null && shown in 0 until n) {
                BoxWithConstraints(Modifier.fillMaxWidth()) {
                    val slot = maxWidth / n
                    val x = (slot * shown + slot / 2 - 28.dp).coerceIn(0.dp, maxWidth - 56.dp)
                    Box(
                        Modifier
                            .offset(x = x)
                            .width(56.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(metric.tint),
                        contentAlignment = Alignment.Center,
                    ) {
                        androidx.compose.material3.Text(metric.format(bars[shown]), style = Type.Label.copy(fontSize = 11.sp, color = Color.White), maxLines = 1)
                    }
                }
            }
        }
        Spacer(Modifier.height(4.dp))
        Row(Modifier.fillMaxWidth()) {
            p.buckets.forEachIndexed { i, b ->
                Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    if (b.label.isNotEmpty()) {
                        androidx.compose.material3.Text(
                            b.label,
                            style = labelStyle.copy(color = if (picked == i || (picked == null && b.isNow)) metric.tint else Palette.Muted),
                            maxLines = 1,
                            softWrap = false,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun Summary(p: Period, t: Totals, before: Totals, metric: Metric, picked: Int?, range: Range) {
    val now = t.total[metric] ?: 0
    val was = before.total[metric] ?: 0
    val line: String = when {
        picked != null -> {
            val b = p.buckets[picked]
            val what = if (b.from == b.to) b.from.format(fmt("EEE, d MMM")) else "${b.from.format(fmt("d MMM"))} – ${b.to.format(fmt("d MMM"))}"
            "$what: ${metric.format(t.bars[picked])}"
        }
        now == 0 && was == 0 -> tr("Nothing here yet. Every walk-away, focus and task shows up here.")
        was == 0 -> tr("A fresh start: nothing in the time before this one.")
        else -> {
            val pct = ((now - was) * 100f / was).roundToInt()
            when {
                pct > 0 -> tr("Up $pct% from the time before")
                pct < 0 -> tr("Down ${-pct}% from the time before")
                else -> tr("The same as the time before")
            }
        }
    }
    val avgLine = if (range != Range.DAY && t.bars.isNotEmpty()) {
        val avg = (t.bars.sum().toFloat() / t.bars.size).roundToInt()
        val a = metric.format(avg)
        val line = when (p.per) { "per week" -> tr("Average per week: $a"); "per month" -> tr("Average per month: $a"); else -> tr("Average per day: $a") }
        line + " · " + tr("${t.activeDays} active days")
    } else null
    Column(Modifier.padding(horizontal = 6.dp)) {
        AnimatedContent(targetState = line, transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(150)) }, label = "summary") {
            androidx.compose.material3.Text(it, style = Type.BodyBold.copy(color = metric.tint))
        }
        if (avgLine != null) androidx.compose.material3.Text(avgLine, style = Type.Small)
        Text("Tap a bar for its number. Swipe the chart to go back in time.", style = Type.Small.copy(fontSize = 12.sp))
    }
}
