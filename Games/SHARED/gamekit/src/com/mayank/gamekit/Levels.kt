package com.mayank.gamekit

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Level map shared by the level-based games: 5 bubbles per row, stars, locks, pulse on the next level.
 *  Tags: levels (grid), level_N, levels_back. Stars come from [Prefs.stars]. */
@Composable
fun LevelSelect(count: Int, onBack: () -> Unit, onPick: (Int) -> Unit) {
    val kit = LocalKit.current
    val p = kit.p
    val first = (1..count).firstOrNull { kit.prefs.stars(it) == 0 } ?: count
    val grid = rememberLazyGridState(initialFirstVisibleItemIndex = ((first - 1) / 5 * 5 - 10).coerceAtLeast(0))
    BackHandler(onBack = onBack)
    GameBackground(p) {
        Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
            Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                RoundButton("◀️", p.primary, size = 50.dp, tag = "levels_back", onClick = onBack)
                Text("Levels", style = Kid.copy(color = Color.White, fontSize = 30.sp, textAlign = TextAlign.Center), modifier = Modifier.weight(1f))
                Box(Modifier.clip(RoundedCornerShape(20.dp)).background(Color.White.copy(alpha = 0.25f)).padding(horizontal = 14.dp, vertical = 8.dp)) {
                    Text("⭐ ${kit.prefs.totalStars(count)}", style = Kid.copy(color = Color.White, fontSize = 18.sp))
                }
            }
            LazyVerticalGrid(
                GridCells.Fixed(5), state = grid, modifier = Modifier.weight(1f).testTag("levels"),
                contentPadding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items((1..count).toList()) { n -> LevelBubble(n, kit.prefs.unlocked(n), kit.prefs.stars(n), n == first) { onPick(n) } }
            }
            kit.ads.Banner()
        }
    }
}

@Composable
fun LevelBubble(n: Int, open: Boolean, stars: Int, current: Boolean, onClick: () -> Unit) {
    val p = LocalKit.current.p
    val t = rememberInfiniteTransition(label = "cur")
    val pulse by t.animateFloat(1f, if (current) 1.08f else 1f, infiniteRepeatable(tween(700), RepeatMode.Reverse), label = "p")
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.scale(pulse)) {
        Box(
            Modifier.fillMaxWidth().aspectRatio(1f).clip(CircleShape)
                .background(
                    when {
                        !open -> Brush.verticalGradient(listOf(Color(0xFFBFB6D6), Color(0xFF9C92B8)))
                        stars > 0 -> Brush.verticalGradient(listOf(p.secondary.lighter(0.3f), p.secondary))
                        else -> Brush.verticalGradient(listOf(Color(0xFFFFE27A), p.accent))
                    }
                )
                .testTag("level_$n")
                .clickable(enabled = open, onClick = onClick),
            contentAlignment = Alignment.Center,
        ) {
            if (open) Text("$n", style = Kid.copy(color = Color.White, fontSize = 22.sp)) else Text("🔒", fontSize = 20.sp)
        }
        Text(if (stars > 0) "★".repeat(stars) + "☆".repeat(3 - stars) else " ", style = Kid.copy(color = Color(0xFFFFE27A), fontSize = 13.sp))
    }
}

