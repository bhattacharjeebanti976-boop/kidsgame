package com.latencybustersstudio.candyslide

import android.app.Activity
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.android.ump.ConsentInformation
import com.google.android.ump.ConsentRequestParameters
import com.google.android.ump.UserMessagingPlatform

private val Bg = Color(0xFF3A1C71)
private val Panel = Color(0xFF5B2A9E)
private val Accent = Color(0xFFFF4FA3)
private val TileColors = listOf(Color(0xFFFF4FA3), Color(0xFFFFB400), Color(0xFF2ED1A5), Color(0xFF3FA9F5), Color(0xFFA55EEA), Color(0xFFFF7043))

class MainActivity : ComponentActivity() {
    private lateinit var consentInfo: ConsentInformation

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestConsentThenInitAds()
        setContent { MaterialTheme { GameScreen(this) } }
    }

    /** GDPR / EEA consent via Google's UMP SDK, then start ads. Required for AdMob in Europe. */
    private fun requestConsentThenInitAds() {
        consentInfo = UserMessagingPlatform.getConsentInformation(this)
        consentInfo.requestConsentInfoUpdate(this, ConsentRequestParameters.Builder().build(), {
            UserMessagingPlatform.loadAndShowConsentFormIfRequired(this) {
                if (consentInfo.canRequestAds()) AdManager.initialize(this)
            }
        }, {
            // consent request failed - still allow ads if a previous consent state permits it
            if (consentInfo.canRequestAds()) AdManager.initialize(this)
        })
        // If consent was gathered in an earlier session, start right away.
        if (consentInfo.canRequestAds()) AdManager.initialize(this)
    }
}

@Composable
fun GameScreen(activity: Activity) {
    val ctx = LocalContext.current
    val prefs = remember { Prefs(ctx) }
    var level by remember { mutableIntStateOf(prefs.level) }
    var puzzle by remember(level) { mutableStateOf(Puzzle(Levels.sizeFor(level), Levels.shuffleFor(level))) }
    var tiles by remember(puzzle) { mutableStateOf(puzzle.copyTiles()) }
    var moves by remember(puzzle) { mutableIntStateOf(0) }
    var solved by remember(puzzle) { mutableStateOf(false) }

    fun refresh() { tiles = puzzle.copyTiles(); moves = puzzle.moves }
    fun newLevel(l: Int) { level = l; prefs.level = l }

    Column(
        Modifier.fillMaxSize().background(Bg).statusBarsPadding().navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            Modifier.weight(1f).fillMaxWidth().padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text("🍭 CANDY SLIDE 🍭", color = Accent, fontSize = 28.sp, fontWeight = FontWeight.Black)
            Spacer(Modifier.height(4.dp))
            Text("Level $level  •  ${puzzle.size}x${puzzle.size}", color = Color.White, fontSize = 18.sp)
            val best = prefs.best(level)
            Text(
                "Moves: $moves" + if (best != Int.MAX_VALUE) "   Best: $best" else "",
                color = Color(0xFFFFE0F2), fontSize = 16.sp
            )
            Spacer(Modifier.height(20.dp))

            Board(puzzle.size, tiles) { index ->
                if (!solved && puzzle.tap(index)) {
                    refresh()
                    if (puzzle.isSolved()) {
                        solved = true
                        prefs.saveBest(level, puzzle.moves)
                    }
                }
            }

            Spacer(Modifier.height(24.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                GameButton("Undo") { if (!solved && puzzle.undo()) refresh() }
                GameButton("Restart") { newLevel(level); puzzle = Puzzle(Levels.sizeFor(level), Levels.shuffleFor(level)) }
                GameButton("Skip (Ad)") {
                    AdManager.showRewarded(activity,
                        onReward = { newLevel(level + 1) },
                        onUnavailable = { Toast.makeText(ctx, "Ad not ready, try again in a moment", Toast.LENGTH_SHORT).show() })
                }
            }
        }
        AdBanner()
    }

    if (solved) {
        AlertDialog(
            onDismissRequest = {},
            containerColor = Panel,
            title = { Text("Level $level complete! 🎉", color = Color.White) },
            text = { Text("Solved in ${puzzle.moves} moves.", color = Color(0xFFFFE0F2)) },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = Accent),
                    onClick = { AdManager.onLevelCompleted(activity) { newLevel(level + 1) } }
                ) { Text("Next level") }
            }
        )
    }
}

@Composable
fun GameButton(text: String, onClick: () -> Unit) {
    Button(onClick = onClick, colors = ButtonDefaults.buttonColors(containerColor = Accent)) { Text(text) }
}

@Composable
fun Board(size: Int, tiles: IntArray, onTap: (Int) -> Unit) {
    BoxWithConstraints(Modifier.fillMaxWidth().aspectRatio(1f).clip(RoundedCornerShape(16.dp)).background(Panel)) {
        val gap = 6.dp
        val cell: Dp = (maxWidth - gap * (size + 1)) / size
        // One animated box per tile *value* so tiles slide smoothly.
        for (value in 1 until size * size) {
            val index = tiles.indexOf(value)
            val x by animateDpAsState(gap + (cell + gap) * (index % size), tween(120), label = "x")
            val y by animateDpAsState(gap + (cell + gap) * (index / size), tween(120), label = "y")
            Box(
                Modifier.offset(x, y).size(cell).clip(RoundedCornerShape(10.dp)).background(TileColors[value % TileColors.size])
                    .clickable { onTap(tiles.indexOf(value)) },
                contentAlignment = Alignment.Center
            ) {
                Text("$value", color = Color.White, fontWeight = FontWeight.Bold,
                    fontSize = (cell.value * 0.4f).sp)
            }
        }
    }
}
