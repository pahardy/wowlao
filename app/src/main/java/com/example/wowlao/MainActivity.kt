package com.example.wowlao

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.wowlao.ui.theme.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WowLaoTheme {
                WowLaoScreen()
            }
        }
    }
}

@Composable
fun WowLaoScreen(viewModel: MainViewModel = viewModel()) {
    val state by viewModel.appState.collectAsState()
    val translatedText by viewModel.translatedText.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()
    val context = LocalContext.current
    val activity = LocalContext.current as? Activity

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> if (granted) viewModel.onButtonTapped() }

    fun onSpeakTapped() {
        val hasPermission = ContextCompat.checkSelfPermission(
            context, Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        if (hasPermission) viewModel.onButtonTapped()
        else permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF1E0C00), Color(0xFF0D0500))))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .padding(horizontal = 28.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // ── Header ───────────────────────────────────────────────────────
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = { activity?.finish() }) {
                        Text("✕", color = LaoGoldLight, fontSize = 22.sp, fontWeight = FontWeight.Normal)
                    }
                }
                DiamondBorderRow()
                Spacer(Modifier.height(22.dp))
                Text(
                    text = "WowLao",
                    color = LaoGold,
                    fontSize = 44.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Serif,
                    letterSpacing = 5.sp
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "ຄຳແປພາສາ  ·  Translator",
                    color = LaoCreamDim,
                    fontSize = 13.sp,
                    fontFamily = FontFamily.Serif,
                    fontStyle = FontStyle.Italic,
                    letterSpacing = 1.sp
                )
                Spacer(Modifier.height(20.dp))
                GoldLine()
            }

            // ── Centre ───────────────────────────────────────────────────────
            if (state == AppState.TRANSLATED && translatedText != null) {
                TranslationResult(laoText = translatedText!!)
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    DokChampaFlower(state = state)
                    Spacer(Modifier.height(28.dp))
                    Text(
                        text = statusMessage(state),
                        color = statusColor(state),
                        fontSize = 19.sp,
                        fontFamily = FontFamily.Serif,
                        fontStyle = if (state == AppState.IDLE) FontStyle.Italic else FontStyle.Normal,
                        textAlign = TextAlign.Center,
                        lineHeight = 28.sp
                    )
                }
            }

            // ── Footer ───────────────────────────────────────────────────────
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                if (state == AppState.ERROR) {
                    Text(
                        text = errorMessage ?: "An unknown error occurred.",
                        color = LaoError,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )
                    Spacer(Modifier.height(12.dp))
                    OutlinedButton(
                        onClick = { viewModel.dismissError() },
                        border = androidx.compose.foundation.BorderStroke(1.dp, LaoGold),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = LaoGold)
                    ) {
                        Text("Try Again", fontFamily = FontFamily.Serif, letterSpacing = 1.sp)
                    }
                    Spacer(Modifier.height(12.dp))
                }

                if (state == AppState.IDLE || state == AppState.LISTENING) {
                    GoldButton(
                        text = if (state == AppState.LISTENING) "STOP" else "SPEAK",
                        onClick = { onSpeakTapped() }
                    )
                    Spacer(Modifier.height(20.dp))
                }

                if (state == AppState.TRANSLATED) {
                    GoldButton(text = "SPEAK AGAIN", onClick = { viewModel.reset() })
                    Spacer(Modifier.height(20.dp))
                }

                GoldLine()
                Spacer(Modifier.height(14.dp))
                DiamondBorderRow()
                Spacer(Modifier.height(20.dp))
            }
        }
    }
}

// ── Translation result display ────────────────────────────────────────────────

@Composable
fun TranslationResult(laoText: String) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.padding(vertical = 8.dp)
    ) {
        Text(
            text = "ການແປ · Translation",
            color = LaoCreamDim,
            fontSize = 12.sp,
            fontFamily = FontFamily.Serif,
            fontStyle = FontStyle.Italic,
            letterSpacing = 1.sp
        )
        Spacer(Modifier.height(16.dp))
        GoldLine()
        Spacer(Modifier.height(20.dp))
        Text(
            text = laoText,
            color = LaoGoldLight,
            fontSize = 30.sp,
            fontFamily = FontFamily.Serif,
            fontWeight = FontWeight.Normal,
            textAlign = TextAlign.Center,
            lineHeight = 42.sp,
            modifier = Modifier.padding(horizontal = 8.dp)
        )
        Spacer(Modifier.height(20.dp))
        GoldLine()
    }
}

// ── Flower ────────────────────────────────────────────────────────────────────

@Composable
fun DokChampaFlower(state: AppState) {
    val petalColor by animateColorAsState(
        targetValue = when (state) {
            AppState.IDLE        -> Color(0xFFFFF8E7)
            AppState.LISTENING   -> Color(0xFFFFEFB8)
            AppState.TRANSCRIBING -> Color(0xFFFFE090)
            AppState.TRANSLATING -> Color(0xFFFFD166)
            AppState.TRANSLATED  -> Color(0xFFE8C97A)
            AppState.ERROR       -> Color(0xFFE57373)
        },
        animationSpec = tween(600),
        label = "petalColor"
    )
    Image(
        painter = painterResource(id = R.drawable.ic_dok_champa),
        contentDescription = "Dok Champa — national flower of Laos",
        modifier = Modifier.size(140.dp),
        colorFilter = ColorFilter.tint(petalColor, BlendMode.Modulate)
    )
}

// ── Decorative elements ───────────────────────────────────────────────────────

@Composable
fun DiamondBorderRow() {
    Canvas(modifier = Modifier.fillMaxWidth().height(18.dp)) {
        val gold = Color(0xFFC9A84C)
        val cy = size.height / 2f
        val dHalf = 6.dp.toPx()
        val step = 22.dp.toPx()
        drawLine(gold, Offset(0f, cy), Offset(size.width, cy), strokeWidth = 0.8.dp.toPx())
        var x = step / 2f
        while (x <= size.width) {
            drawPath(Path().apply {
                moveTo(x, cy - dHalf); lineTo(x + dHalf, cy)
                lineTo(x, cy + dHalf); lineTo(x - dHalf, cy); close()
            }, color = gold)
            x += step
        }
    }
}

@Composable
fun GoldLine() {
    Canvas(modifier = Modifier.fillMaxWidth(0.72f).height(1.dp)) {
        drawLine(Color(0xFFC9A84C), Offset(0f, 0f), Offset(size.width, 0f),
            strokeWidth = size.height.coerceAtLeast(1f))
    }
}

@Composable
fun GoldButton(text: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(containerColor = LaoGold, contentColor = LaoDark),
        shape = RoundedCornerShape(6.dp),
        modifier = Modifier.fillMaxWidth(0.6f).height(54.dp)
    ) {
        Text(text, fontSize = 17.sp, fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Serif, letterSpacing = 3.sp)
    }
}

// ── Helpers ───────────────────────────────────────────────────────────────────

@Composable
private fun statusColor(state: AppState): Color =
    animateColorAsState(
        targetValue = if (state == AppState.ERROR) LaoError
                      else if (state == AppState.IDLE) Color(0xFFBBAA88)
                      else LaoCream,
        animationSpec = tween(400),
        label = "statusColor"
    ).value

private fun statusMessage(state: AppState): String = when (state) {
    AppState.IDLE         -> "Tap Speak to begin"
    AppState.LISTENING    -> "Listening…\nTap Stop when done"
    AppState.TRANSCRIBING -> "Processing…"
    AppState.TRANSLATING  -> "Translating…"
    AppState.TRANSLATED   -> ""
    AppState.ERROR        -> "Something went wrong"
}
