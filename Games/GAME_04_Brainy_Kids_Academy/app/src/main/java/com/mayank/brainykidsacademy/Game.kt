package com.mayank.brainykidsacademy

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mayank.gamekit.BigButton
import com.mayank.gamekit.Confetti
import com.mayank.gamekit.GameBackground
import com.mayank.gamekit.Kid
import com.mayank.gamekit.LocalKit
import com.mayank.gamekit.PopupPanel
import com.mayank.gamekit.RoundButton
import com.mayank.gamekit.Stars
import com.mayank.gamekit.Title
import com.mayank.gamekit.darker
import com.mayank.gamekit.lighter
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin

val SubjectColors = mapOf(
    Subject.COUNT to Color(0xFFFF8A3D), Subject.ADD_SUB to Color(0xFF3D8BFF), Subject.TIMES to Color(0xFFA259FF),
    Subject.MEMORY to Color(0xFF2ECC71), Subject.PATTERN to Color(0xFFFF4D6D),
)

fun starKey(s: Subject, l: Level) = "stars_${s.name}_${l.name}"

/** Seed for a new lesson; instrumented tests pin it with the "test_seed" pref to know the answers. */
fun newSeed(prefs: com.mayank.gamekit.Prefs): Long = prefs.int("test_seed", 0).takeIf { it != 0 }?.toLong() ?: System.nanoTime()

@Composable
fun BrainyGame(daily: Boolean, exit: () -> Unit) {
    val kit = LocalKit.current
    var subject by remember { mutableStateOf<Subject?>(null) }
    var level by remember { mutableStateOf<Level?>(null) }
    var picking by remember { mutableStateOf<Subject?>(null) }
    var round by remember { mutableIntStateOf(0) }   // new seed on Play again / Next

    if (daily) {
        val day = remember { System.currentTimeMillis() / 86_400_000L }
        val qs = remember(round) { Questions.daily(day) }
        Quiz(qs, "Daily quiz", Color(0xFFFFC233).darker(0.1f), hasNext = false,
            onFinish = { stars -> if (stars > kit.prefs.int("daily_$day")) kit.prefs.putInt("daily_$day", stars) },
            onAgain = { round++ }, onNext = {}, onQuit = exit)
        return
    }
    val s = subject; val l = level
    if (s == null || l == null) {
        SubjectSelect(onPick = { picking = it }, onBack = exit)
        picking?.let { p -> LevelPick(p, onClose = { picking = null }) { lv -> subject = p; level = lv; picking = null } }
        return
    }
    val seed = remember(s, l, round) { newSeed(kit.prefs) }
    val color = SubjectColors.getValue(s)
    val save: (Int) -> Unit = { stars -> if (stars > kit.prefs.int(starKey(s, l))) kit.prefs.putInt(starKey(s, l), stars) }
    val next: () -> Unit = { val n = Level.entries.getOrNull(l.ordinal + 1); if (n != null) { level = n; round++ } else { subject = null; level = null } }
    val back: () -> Unit = { subject = null; level = null }
    if (s == Subject.MEMORY) MemoryGame(l, seed, color, onFinish = save, onAgain = { round++ }, onNext = next, onQuit = back)
    else Quiz(remember(seed) { Questions.lesson(s, l, seed) }, "${s.title} · ${l.title}", color, hasNext = l != Level.HARD,
        onFinish = save, onAgain = { round++ }, onNext = next, onQuit = back)
}

// ---------------------------------------------------------------- subject + level choice

@Composable
fun SubjectSelect(onPick: (Subject) -> Unit, onBack: () -> Unit) {
    val kit = LocalKit.current
    BackHandler(onBack = onBack)
    GameBackground(kit.p) {
        Column(Modifier.fillMaxSize().safeDrawingPadding()) {
            Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                RoundButton("◀️", kit.p.primary, size = 50.dp, tag = "subjects_back", onClick = onBack)
                Spacer(Modifier.width(12.dp))
                Text("Pick a lesson", style = Kid.copy(color = Color.White, fontSize = 26.sp), modifier = Modifier.weight(1f))
                Owl(Mood.IDLE, 0, Modifier.size(64.dp))
            }
            LazyColumn(Modifier.weight(1f).testTag("subjects"), contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp, 4.dp, 16.dp, 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)) {
                items(Subject.entries) { s -> SubjectCard(s) { kit.sound.play("tap"); onPick(s) } }
            }
            kit.ads.Banner()
        }
    }
}

@Composable
fun SubjectCard(s: Subject, onClick: () -> Unit) {
    val kit = LocalKit.current
    val c = SubjectColors.getValue(s)
    val stars = Level.entries.sumOf { kit.prefs.int(starKey(s, it)) }
    Row(
        Modifier.fillMaxWidth().shadow(8.dp, RoundedCornerShape(28.dp)).clip(RoundedCornerShape(28.dp))
            .background(Brush.horizontalGradient(listOf(c.lighter(0.15f), c))).clickable(onClick = onClick)
            .testTag("subject_${s.name}").padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(74.dp).clip(RoundedCornerShape(22.dp)).background(Color.White.copy(alpha = .92f)), contentAlignment = Alignment.Center) {
            SubjectIcon(s, Modifier.size(62.dp))
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(s.title, style = Kid.copy(color = Color.White, fontSize = 23.sp))
            Text(s.sub, style = Kid.copy(color = Color.White.copy(alpha = .9f), fontSize = 15.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold))
        }
        Text("⭐ $stars/9", style = Kid.copy(color = Color.White, fontSize = 17.sp))
    }
}

/** Drawn subject icons (no emoji: old phones draw some emoji blank). */
@Composable
fun SubjectIcon(s: Subject, modifier: Modifier) {
    val c = SubjectColors.getValue(s)
    when (s) {
        Subject.COUNT -> Canvas(modifier) {
            val r = size.minDimension * .2f
            drawThing(0, TokenColors[0], Offset(size.width * .28f, size.height * .35f), r)
            drawThing(0, TokenColors[3], Offset(size.width * .72f, size.height * .35f), r)
            drawThing(0, TokenColors[2], Offset(size.width * .5f, size.height * .72f), r)
        }
        Subject.MEMORY -> Canvas(modifier) {
            val w = size.width * .42f; val h = size.height * .6f
            drawRoundRect(c.darker(0.1f), Offset(size.width * .06f, size.height * .25f), androidx.compose.ui.geometry.Size(w, h), androidx.compose.ui.geometry.CornerRadius(10f))
            drawRoundRect(Color.White, Offset(size.width * .52f, size.height * .15f), androidx.compose.ui.geometry.Size(w, h), androidx.compose.ui.geometry.CornerRadius(10f))
            drawRoundRect(c, Offset(size.width * .52f, size.height * .15f), androidx.compose.ui.geometry.Size(w, h), androidx.compose.ui.geometry.CornerRadius(10f), style = androidx.compose.ui.graphics.drawscope.Stroke(5f))
            drawThing(6, TokenColors[0], Offset(size.width * .73f, size.height * .45f), size.minDimension * .15f)
        }
        Subject.PATTERN -> Canvas(modifier) {
            val r = size.minDimension * .13f
            listOf(1 to 2, 6 to 0, 1 to 2).forEachIndexed { i, (t, col) -> drawThing(t, TokenColors[col], Offset(size.width * (.2f + i * .3f), size.height * .5f), r) }
        }
        else -> Box(modifier, contentAlignment = Alignment.Center) {
            Text(if (s == Subject.ADD_SUB) "+ −" else "× ÷", style = Kid.copy(color = c, fontSize = 30.sp))
        }
    }
}

@Composable
fun LevelPick(s: Subject, onClose: () -> Unit, onPick: (Level) -> Unit) {
    val kit = LocalKit.current
    PopupPanel(onClose) {
        Title(s.title, size = 28)
        Text(s.sub, style = Kid.copy(fontSize = 16.sp, color = Color(0xFF6B6580)))
        Spacer(Modifier.height(6.dp))
        Level.entries.forEachIndexed { i, l ->
            val open = i == 0 || kit.prefs.int(starKey(s, Level.entries[i - 1])) > 0
            val st = kit.prefs.int(starKey(s, l))
            val label = if (open) l.title + (if (st > 0) "  " + "★".repeat(st) + "☆".repeat(3 - st) else "") else "${l.title}  (win ${Level.entries[i - 1].title} first)"
            BigButton(label, listOf(Color(0xFF2ECC71), Color(0xFFFF8A3D), Color(0xFFFF4D6D))[i], Modifier.fillMaxWidth(),
                emoji = if (open) null else "🔒", height = 56.dp, fontSize = if (open) 21 else 15, enabled = open, tag = "lvl_${l.name}") {
                kit.sound.play("click"); onPick(l)
            }
        }
        BigButton("Close", Color(0xFF8E8AA0), Modifier.fillMaxWidth(), height = 48.dp, fontSize = 17) { onClose() }
    }
}

// ---------------------------------------------------------------- quiz

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun Quiz(
    questions: List<Question>, title: String, color: Color, hasNext: Boolean,
    onFinish: (Int) -> Unit, onAgain: () -> Unit, onNext: () -> Unit, onQuit: () -> Unit,
) {
    val kit = LocalKit.current
    val p = kit.p
    val scope = rememberCoroutineScope()
    var index by remember(questions) { mutableIntStateOf(0) }
    var mistakes by remember(questions) { mutableIntStateOf(0) }
    val results = remember(questions) { mutableStateListOf<Boolean?>().apply { repeat(questions.size) { add(null) } } }
    val wrongPicked = remember(questions) { mutableStateListOf<Int>() }
    var correctPicked by remember(questions) { mutableStateOf<Int?>(null) }
    var mood by remember { mutableStateOf(Mood.IDLE) }
    var beat by remember { mutableIntStateOf(0) }
    var done by remember(questions) { mutableStateOf(false) }
    var stars by remember(questions) { mutableIntStateOf(0) }
    var paused by remember { mutableStateOf(false) }
    val shake = remember { Animatable(0f) }
    BackHandler { if (!done) paused = true }

    val q = questions[index.coerceAtMost(questions.lastIndex)]
    fun answer(i: Int) {
        if (correctPicked != null || i in wrongPicked || done) return
        if (q.options[i] == q.answer) {
            correctPicked = i; mood = Mood.HAPPY; beat++
            if (results[index] == null) results[index] = true
            kit.sound.play("complete", 1f + index * 0.03f)
            scope.launch {
                delay(900)
                if (index == questions.lastIndex) {
                    stars = Questions.stars(mistakes, questions.size); onFinish(stars)
                    done = true; mood = Mood.CHEER; beat++; kit.sound.play("win")
                } else { index++; correctPicked = null; wrongPicked.clear(); mood = Mood.IDLE }
            }
        } else {
            wrongPicked += i; mistakes++; results[index] = false; mood = Mood.OOPS; beat++
            kit.sound.play("error"); kit.sound.buzz(60)
            scope.launch { for (x in listOf(18f, -14f, 10f, -6f, 0f)) shake.animateTo(x, tween(55)) }
        }
    }

    GameBackground(p) {
        Column(Modifier.fillMaxSize().safeDrawingPadding().padding(horizontal = 14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Row(Modifier.fillMaxWidth().padding(top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                RoundButton("⏸️", p.primary, size = 50.dp, tag = "btn_pause") { kit.sound.play("click"); paused = true }
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(title, style = Kid.copy(color = Color.White, fontSize = 19.sp), maxLines = 1)
                    Spacer(Modifier.height(6.dp))
                    ProgressDots(results, index)
                }
            }
            Row(Modifier.fillMaxWidth().padding(top = 6.dp), verticalAlignment = Alignment.Bottom) {
                Owl(mood, beat, Modifier.size(96.dp))
                SpeechBubble(when (mood) {
                    Mood.HAPPY -> listOf("Great job!", "Super!", "Yes, well done!", "You got it!", "Brilliant!")[beat % 5]
                    Mood.OOPS -> listOf("Oops, try again!", "Almost! Look again.", "Try another one!")[beat % 3]
                    Mood.CHEER -> "You did it!"
                    Mood.IDLE -> q.text
                }, Modifier.weight(1f).padding(bottom = 30.dp))
            }
            // question card
            Box(Modifier.weight(1f).fillMaxWidth().padding(vertical = 8.dp).shadow(10.dp, RoundedCornerShape(30.dp))
                .clip(RoundedCornerShape(30.dp)).background(Color.White).padding(14.dp), contentAlignment = Alignment.Center) {
                QuestionArt(q, index, color)
            }
            // answers
            Row(Modifier.fillMaxWidth().graphicsLayer { translationX = shake.value }.padding(bottom = 18.dp, top = 6.dp),
                horizontalArrangement = Arrangement.SpaceEvenly) {
                q.options.forEachIndexed { i, o ->
                    AnswerBubble(o, state = when (i) { correctPicked -> 1; in wrongPicked -> -1; else -> 0 },
                        color = listOf(Color(0xFF3D8BFF), Color(0xFFFF8A3D), Color(0xFFA259FF), Color(0xFF2ECC71))[i % 4],
                        size = if (q.options.size > 3) 76.dp else 90.dp, tag = "opt_$i") { kit.sound.play("tap"); answer(i) }
                }
            }
        }
        if (done) Confetti(TokenColors)
    }
    if (paused) PopupPanel({ paused = false }) {
        Title("Paused")
        BigButton("Resume", p.secondary, Modifier.fillMaxWidth(), emoji = "▶️", height = 56.dp, fontSize = 21, tag = "pause_resume") { paused = false }
        BigButton("Leave lesson", p.accent.darker(0.15f), Modifier.fillMaxWidth(), emoji = "🏠", height = 52.dp, fontSize = 19, tag = "pause_quit") { paused = false; onQuit() }
    }
    if (done) ResultPanel(stars, "${questions.size - results.count { it == false }} of ${questions.size} right first time", hasNext, onAgain, onNext, onQuit)
}

@Composable
fun ProgressDots(results: List<Boolean?>, current: Int) {
    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        results.forEachIndexed { i, r ->
            val c = when { r == true -> Color(0xFF2ECC71); r == false -> Color(0xFFFF8A3D); i == current -> Color.White; else -> Color.White.copy(alpha = .35f) }
            val s by animateFloatAsState(if (i == current) 1.35f else 1f, spring(0.4f), label = "dot")
            Box(Modifier.size(13.dp).graphicsLayer { scaleX = s; scaleY = s }.clip(CircleShape).background(c))
        }
    }
}

@Composable
fun SpeechBubble(text: String, modifier: Modifier) {
    val pop = remember { Animatable(0.6f) }
    LaunchedEffect(text) { pop.snapTo(0.7f); pop.animateTo(1f, spring(0.45f, 400f)) }
    Box(modifier.graphicsLayer { scaleX = pop.value; scaleY = pop.value; transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0f, 1f) }
        .shadow(6.dp, RoundedCornerShape(22.dp)).clip(RoundedCornerShape(22.dp, 22.dp, 22.dp, 4.dp)).background(Color.White)
        .padding(horizontal = 16.dp, vertical = 10.dp)) {
        Text(text, style = Kid.copy(fontSize = 22.sp), modifier = Modifier.testTag("speech"))
    }
}

/** Pictures / sum / pattern for one question; every picture pops in one after another. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun QuestionArt(q: Question, index: Int, color: Color) {
    BoxWithConstraints(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        val total = q.groups.sumOf { it.size }
        val maxW = maxWidth
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            when {
                q.sequence.isNotEmpty() -> {
                    // Long patterns wrap onto two rows so every picture stays big enough for small fingers and eyes.
                    val perRow = if (q.sequence.size > 5) (q.sequence.size + 1) / 2 else q.sequence.size
                    val cell = minOf(maxW / perRow - 8.dp, 72.dp)
                    FlowRow(horizontalArrangement = Arrangement.Center, verticalArrangement = Arrangement.spacedBy(6.dp), maxItemsInEachRow = perRow) {
                        q.sequence.forEachIndexed { i, t -> PopIn(index, i) { if (t.thing < 0 && t.number == null) QuestionMark(cell) else TokenView(t, cell, color) } }
                    }
                }
                q.groups.isNotEmpty() -> {
                    val cell = when { total <= 5 -> 62.dp; total <= 10 -> 50.dp; total <= 15 -> 42.dp; else -> 36.dp }.coerceAtMost(maxW / 6)
                    var k = 0
                    q.groups.forEachIndexed { gi, g ->
                        if (gi > 0) Text(q.operator ?: "", style = Kid.copy(fontSize = 34.sp, color = color))
                        FlowRow(horizontalArrangement = Arrangement.Center, modifier = Modifier.fillMaxWidth()) {
                            g.forEach { t -> val n = k++; PopIn(index, n) { TokenView(t, cell, color) } }
                        }
                    }
                    if (q.operator != null) { Spacer(Modifier.height(10.dp)); Text(q.text, style = Kid.copy(fontSize = 38.sp, color = color), modifier = Modifier.testTag("q_text")) }
                }
                else -> PopIn(index, 0) { Text(q.text, style = Kid.copy(fontSize = 56.sp, color = color), textAlign = TextAlign.Center, modifier = Modifier.testTag("q_text")) }
            }
        }
    }
}

@Composable
fun PopIn(question: Int, i: Int, content: @Composable () -> Unit) {
    val s = remember(question) { Animatable(0f) }
    LaunchedEffect(question) { delay(60L * i); s.animateTo(1f, spring(0.45f, 380f)) }
    Box(Modifier.graphicsLayer { scaleX = s.value; scaleY = s.value; alpha = s.value.coerceIn(0f, 1f) }) { content() }
}

@Composable
fun QuestionMark(cell: Dp) {
    val t = rememberInfiniteTransition(label = "q")
    val s by t.animateFloat(0.9f, 1.08f, infiniteRepeatable(tween(600), RepeatMode.Reverse), label = "qs")
    Box(Modifier.padding(3.dp).size(cell).graphicsLayer { scaleX = s; scaleY = s }.clip(RoundedCornerShape(16.dp))
        .background(Color(0xFFFFF3C4)).border(3.dp, Color(0xFFFFC233), RoundedCornerShape(16.dp)), contentAlignment = Alignment.Center) {
        Text("?", style = Kid.copy(fontSize = (cell.value * .55f).sp, color = Color(0xFFFF8A3D)))
    }
}

@Composable
fun TokenView(t: Token, cell: Dp, color: Color) {
    if (t.number != null) {
        Box(Modifier.padding(3.dp).size(cell).clip(RoundedCornerShape(16.dp)).background(color.lighter(0.8f)), contentAlignment = Alignment.Center) {
            Text("${t.number}", style = Kid.copy(fontSize = (cell.value * (if (t.number > 99) .32f else .45f)).sp, color = color.darker(0.2f)))
        }
    } else Canvas(Modifier.padding(3.dp).size(cell)) { drawThing(t.thing, TokenColors[t.color], center, size.minDimension * .45f) }
}

/** Big answer bubble: [state] 1 = right (green, bounces), -1 = wrong (faded), 0 = open. */
@Composable
fun AnswerBubble(t: Token, state: Int, color: Color, size: Dp, tag: String, onClick: () -> Unit) {
    val bounce = remember { Animatable(1f) }
    LaunchedEffect(state) { if (state == 1) { bounce.animateTo(1.25f, tween(120)); bounce.animateTo(1f, spring(0.3f, 300f)) } }
    val c = when (state) { 1 -> Color(0xFF2ECC71); -1 -> Color(0xFFCFCBD8); else -> color }
    val sparkle = remember { Animatable(0f) }
    LaunchedEffect(state) { if (state == 1) { sparkle.snapTo(0f); sparkle.animateTo(1f, tween(700)) } }
    Box(contentAlignment = Alignment.Center) {
        if (state == 1) Canvas(Modifier.size(size * 1.8f)) {
            for (k in 0 until 10) {
                val a = k * 2 * PI / 10; val d = size.toPx() * (.5f + .45f * sparkle.value)
                drawCircle(TokenColors[k % TokenColors.size].copy(alpha = 1f - sparkle.value), size.toPx() * .07f,
                    center + Offset((d * kotlin.math.cos(a)).toFloat(), (d * sin(a)).toFloat()))
            }
        }
        Box(Modifier.graphicsLayer { scaleX = bounce.value; scaleY = bounce.value }.size(size).shadow(if (state == -1) 0.dp else 8.dp, CircleShape)
            .clip(CircleShape).background(Brush.radialGradient(listOf(c.lighter(0.35f), c), Offset(size.value * .9f, size.value * .8f)))
            .border(4.dp, Color.White.copy(alpha = .85f), CircleShape).clickable(enabled = state == 0, onClick = onClick).testTag(tag),
            contentAlignment = Alignment.Center) {
            if (t.number != null) Text("${t.number}", style = Kid.copy(color = Color.White, fontSize = (size.value * (if (t.number > 99) .3f else .4f)).sp))
            else Canvas(Modifier.size(size * .78f).clip(CircleShape).background(Color.White)) { drawThing(t.thing, TokenColors[t.color], center, this.size.minDimension * .4f) }
        }
    }
}

@Composable
fun ResultPanel(stars: Int, line: String, hasNext: Boolean, onAgain: () -> Unit, onNext: () -> Unit, onQuit: () -> Unit) {
    val kit = LocalKit.current
    val p = kit.p
    LaunchedEffect(Unit) { repeat(stars) { delay(380); kit.sound.play("star", 1f + it * .12f) } }
    PopupPanel({}, dismissible = false) {
        Owl(Mood.CHEER, 1, Modifier.size(90.dp))
        Title(when (stars) { 3 -> "Superstar!"; 2 -> "Great work!"; else -> "Well done!" })
        Stars(stars)
        Text(line, style = Kid.copy(fontSize = 16.sp, color = Color(0xFF6B6580)), modifier = Modifier.testTag("result_line"))
        if (hasNext) BigButton("Next level", p.secondary, Modifier.fillMaxWidth(), emoji = "▶️", height = 58.dp, fontSize = 22, tag = "win_next") {
            kit.ads.levelBreak(kit.activity) { onNext() }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            BigButton("Again", p.primary, Modifier.weight(1f), height = 52.dp, fontSize = 18, tag = "win_again") { onAgain() }
            BigButton("Lessons", p.accent.darker(0.15f), Modifier.weight(1f), height = 52.dp, fontSize = 18, tag = "win_lessons") {
                kit.ads.levelBreak(kit.activity) { onQuit() }
            }
        }
    }
}

// ---------------------------------------------------------------- memory

@Composable
fun MemoryGame(level: Level, seed: Long, color: Color, onFinish: (Int) -> Unit, onAgain: () -> Unit, onNext: () -> Unit, onQuit: () -> Unit) {
    val kit = LocalKit.current
    val p = kit.p
    val scope = rememberCoroutineScope()
    val cards = remember(seed) { Questions.memory(level, seed) }
    val pairs = cards.size / 2
    val up = remember(seed) { mutableStateListOf<Int>() }        // face up, not yet matched
    val matched = remember(seed) { mutableStateListOf<Int>() }
    var misses by remember(seed) { mutableIntStateOf(0) }
    var busy by remember(seed) { mutableStateOf(false) }
    var mood by remember { mutableStateOf(Mood.IDLE) }
    var beat by remember { mutableIntStateOf(0) }
    var done by remember(seed) { mutableStateOf(false) }
    var stars by remember(seed) { mutableIntStateOf(0) }
    var paused by remember { mutableStateOf(false) }
    BackHandler { if (!done) paused = true }

    fun flip(i: Int) {
        if (busy || i in up || i in matched || done) return
        kit.sound.play("tap"); up += i
        if (up.size == 2) {
            val (a, b) = up[0] to up[1]
            busy = true
            scope.launch {
                delay(450)
                if (cards[a] == cards[b]) {
                    matched += a; matched += b; up.clear(); mood = Mood.HAPPY; beat++
                    kit.sound.play("complete", 1f + matched.size * .02f)
                    if (matched.size == cards.size) {
                        delay(500); stars = Questions.memoryStars(misses, pairs); onFinish(stars)
                        done = true; mood = Mood.CHEER; kit.sound.play("win")
                    }
                } else {
                    misses++; mood = Mood.OOPS; beat++; kit.sound.play("drop", .8f)
                    delay(550); up.clear()
                }
                busy = false
            }
        }
    }

    GameBackground(p) {
        Column(Modifier.fillMaxSize().safeDrawingPadding().padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                RoundButton("⏸️", p.primary, size = 50.dp, tag = "btn_pause") { kit.sound.play("click"); paused = true }
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text("Memory · ${level.title}", style = Kid.copy(color = Color.White, fontSize = 20.sp))
                    Text("Pairs ${matched.size / 2}/$pairs", style = Kid.copy(color = Color.White.copy(alpha = .9f), fontSize = 16.sp))
                }
                Owl(mood, beat, Modifier.size(80.dp))
            }
            Spacer(Modifier.height(10.dp))
            val cols = if (cards.size <= 6) 3 else 4
            val rows = (cards.size + cols - 1) / cols
            BoxWithConstraints(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                val cw = minOf((maxWidth - 10.dp * (cols - 1)) / cols, ((maxHeight - 10.dp * (rows - 1)) / rows) / 1.25f)
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    for (r in 0 until rows) Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        for (c in 0 until cols) {
                            val i = r * cols + c
                            if (i < cards.size) FlipCard(cards[i], i in up || i in matched, i in matched, color, cw, "card_$i") { flip(i) }
                        }
                    }
                }
            }
        }
        if (done) Confetti(TokenColors)
    }
    if (paused) PopupPanel({ paused = false }) {
        Title("Paused")
        BigButton("Resume", p.secondary, Modifier.fillMaxWidth(), emoji = "▶️", height = 56.dp, fontSize = 21, tag = "pause_resume") { paused = false }
        BigButton("Leave lesson", p.accent.darker(0.15f), Modifier.fillMaxWidth(), emoji = "🏠", height = 52.dp, fontSize = 19, tag = "pause_quit") { paused = false; onQuit() }
    }
    if (done) ResultPanel(stars, "Found all $pairs pairs with $misses misses", level != Level.HARD, onAgain, onNext, onQuit)
}

/** A card that turns over in 3D; matched cards do a little hop. */
@Composable
fun FlipCard(t: Token, faceUp: Boolean, matched: Boolean, color: Color, w: Dp, tag: String, onClick: () -> Unit) {
    val rot by animateFloatAsState(if (faceUp) 180f else 0f, tween(320), label = "flip")
    val hop = remember { Animatable(0f) }
    LaunchedEffect(matched) { if (matched) { hop.animateTo(-14f, tween(120)); hop.animateTo(0f, spring(0.35f, 300f)) } }
    Box(Modifier.size(w, w * 1.25f).graphicsLayer { rotationY = rot; cameraDistance = 12f * density; translationY = hop.value * density }
        .shadow(6.dp, RoundedCornerShape(18.dp)).clip(RoundedCornerShape(18.dp))
        .background(if (rot > 90f) (if (matched) Color(0xFFE8FFF0) else Color.White) else color)
        .border(4.dp, if (rot > 90f && matched) Color(0xFF2ECC71) else Color.White, RoundedCornerShape(18.dp))
        .clickable(onClick = onClick).testTag(tag), contentAlignment = Alignment.Center) {
        if (rot > 90f) Canvas(Modifier.fillMaxSize().padding(10.dp).graphicsLayer { rotationY = 180f }) { drawThing(t.thing, TokenColors[t.color], center, size.minDimension * .42f) }
        else Canvas(Modifier.fillMaxSize().padding(14.dp)) {
            // card back: a little star badge
            drawCircle(Color.White.copy(alpha = .25f), size.minDimension * .42f)
            drawThing(1, Color(0xFFFFE082), center, size.minDimension * .3f)
        }
    }
}

/** Drawn logo for splash and menu: the owl professor. */
@Composable
fun LogoOwl(modifier: Modifier) = Owl(Mood.IDLE, 0, modifier)
