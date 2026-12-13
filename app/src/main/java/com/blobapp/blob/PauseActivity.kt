package com.blobapp.blob

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * The screen Blob shows before a limited app. Unskippable for a few seconds
 * (longer the more often you open that app today), then asks if you really want in.
 */
class PauseActivity : ComponentActivity() {

    companion object {
        const val EXTRA_PACKAGE = "target_package"
    }

    private var target by mutableStateOf("")
    private var visit by mutableIntStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val pkg = intent.getStringExtra(EXTRA_PACKAGE)
        if (pkg == null) {
            finish()
            return
        }
        target = pkg

        // Back never sneaks you into the app: it takes you home instead.
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() = goHome()
        })

        val store = BlobStore(this)
        setContent {
            BlobTheme {
                key(target, visit) {
                    val opens = store.opensToday(target)
                    PauseScreen(
                        appName = PhoneAccess.appLabel(this, target),
                        opensToday = opens,
                        countdownSeconds = when {
                            opens >= 10 -> 15
                            opens >= 5 -> 10
                            else -> 5
                        },
                        level = BlobLevel.levelFor(store.xp()),
                        color = BlobColors[store.colorIndex() % BlobColors.size],
                        onEnter = { minutes ->
                            store.grantPass(target, minutes)
                            finish() // the app underneath comes back
                        },
                        onWalkAway = {
                            store.scheduleResistReward(target)
                            goHome()
                        },
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        intent.getStringExtra(EXTRA_PACKAGE)?.let {
            target = it
            visit++
        }
    }

    private fun goHome() {
        startActivity(
            Intent(Intent.ACTION_MAIN)
                .addCategory(Intent.CATEGORY_HOME)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
        finish()
    }
}

@Composable
private fun PauseScreen(
    appName: String,
    opensToday: Int,
    countdownSeconds: Int,
    level: Int,
    color: BlobColor,
    onEnter: (minutes: Int) -> Unit,
    onWalkAway: () -> Unit,
) {
    var remaining by remember { mutableIntStateOf(countdownSeconds) }
    var leaving by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        while (remaining > 0) {
            delay(1000)
            remaining--
        }
    }

    val mood = when {
        leaving -> BlobMood.HAPPY
        remaining > 0 -> BlobMood.CALM
        else -> BlobMood.WORRIED
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF1E1830))
            .safeDrawingPadding()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = when {
                leaving -> "Yay! Proud of you 💛"
                remaining > 0 -> "Breathe with me…"
                else -> "Do you really want to open $appName?"
            },
            color = Color.White,
            fontSize = 24.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = when {
                leaving -> "Stay away for ${BlobStore.RESIST_HOLD_MINUTES} min and I'll grow +${BlobStore.RESIST_XP} XP"
                else -> "This is your ${ordinal(opensToday)} time opening $appName today"
            },
            color = Color.White.copy(alpha = 0.7f),
            fontSize = 15.sp,
            textAlign = TextAlign.Center,
        )

        Blob(
            modifier = Modifier.size(280.dp),
            level = level,
            mood = mood,
            color = color,
            breathing = remaining > 0 && !leaving,
        )

        if (remaining > 0) {
            Text(
                text = remaining.toString(),
                color = Color.White,
                fontSize = 48.sp,
                fontWeight = FontWeight.Bold,
            )
        }

        AnimatedVisibility(visible = remaining == 0 && !leaving, enter = fadeIn()) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Button(
                    onClick = {
                        leaving = true
                        scope.launch {
                            delay(1500)
                            onWalkAway()
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = color.main),
                ) {
                    Text("No, take me back", fontSize = 17.sp, color = Color(0xFF1E1830))
                }
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedButton(onClick = { onEnter(2) }, modifier = Modifier.weight(1f)) {
                        Text("Quick (2 min)", color = Color.White)
                    }
                    OutlinedButton(onClick = { onEnter(10) }, modifier = Modifier.weight(1f)) {
                        Text("Yes, 10 min", color = Color.White)
                    }
                }
            }
        }
    }
}

private fun ordinal(n: Int): String {
    val suffix = if (n % 100 in 11..13) "th" else when (n % 10) {
        1 -> "st"
        2 -> "nd"
        3 -> "rd"
        else -> "th"
    }
    return "$n$suffix"
}
