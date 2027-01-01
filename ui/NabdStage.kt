package com.nabd

import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import kotlin.math.*

@Composable
fun NabdStage(onListen: () -> Unit, onCommands: () -> Unit) {
    val status by Hub.status.collectAsState()
    val level by Hub.level.collectAsState()
    val pulse by animateFloatAsState(level.coerceIn(0f, 1f), label = "voice")
    val loop = rememberInfiniteTransition(label = "stage")
    val t by loop.animateFloat(0f, 1f, infiniteRepeatable(tween(4200, easing = LinearEasing)), label = "orbit")
    val breath by loop.animateFloat(.96f, 1.04f, infiniteRepeatable(tween(1200), RepeatMode.Reverse), label = "breath")
    val accent = Color(0xFF7797FF)
    Column(Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text("NABD", fontSize = 48.sp, fontWeight = FontWeight.Black, letterSpacing = 5.sp, color = Color.White)
        Text("مساعدك الصوتي", fontSize = 13.sp, color = Color(0xFFADB7D2))
        Canvas(Modifier.fillMaxWidth().height(300.dp)) {
            val r = size.minDimension * .32f * breath * (1f + if (status.phase == Phase.LISTENING) pulse * .12f else 0f)
            val c = center
            drawCircle(Brush.radialGradient(listOf(Color(0x665D64FF), Color(0x224E39CC), Color.Transparent), c, r * 1.65f), r * 1.65f, c)
            drawCircle(Brush.radialGradient(listOf(Color(0xFFB4D7FF), Color(0xFF6A83FF), Color(0xFF5335B8), Color(0xFF20143E)), c - Offset(r*.35f,r*.42f), r*1.65f), r, c)
            drawCircle(Brush.sweepGradient(listOf(Color(0xFFBCE6FF), Color(0xFF8273FF), Color(0xFF3A266D), Color(0xFFBCE6FF)), c), r, c, style = Stroke(3.dp.toPx()))
            repeat(3) { i ->
                val a = (t*360f + i*120f) * PI / 180
                val x = c.x + cos(a).toFloat()*r*1.13f
                val y = c.y + sin(a).toFloat()*r*1.13f
                drawCircle(accent.copy(alpha=.75f), 3.dp.toPx(), Offset(x,y))
            }
            if (status.phase == Phase.LISTENING) repeat(3) { i ->
                val p = (t + i/3f)%1f
                drawCircle(accent.copy(alpha=(1f-p)*.6f), r*(1.05f+p*.38f), c, style=Stroke(2.dp.toPx()))
            }
        }
        Text(status.phase.label, fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Color.White)
        Text("اضغط المايك واحكي مع نبض", fontSize = 14.sp, color = Color(0xFFADB7D2))
        Spacer(Modifier.height(20.dp))
        Button(onClick = onListen, modifier = Modifier.fillMaxWidth().height(58.dp), shape = RoundedCornerShape(30.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF5369D9))) {
            Text("🎙  تكلّم مع نبض", fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }
        TextButton(onClick = onCommands) { Text("الأوامر والسجل", color = accent) }
    }
}
