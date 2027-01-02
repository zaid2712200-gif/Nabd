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
    val voice by animateFloatAsState(level.coerceIn(0f, 1f), label = "voice")
    val loop = rememberInfiniteTransition(label = "nabd")
    val time by loop.animateFloat(0f, 1f, infiniteRepeatable(tween(12000, easing = LinearEasing)), label = "flow")
    val breath by loop.animateFloat(.96f, 1.04f, infiniteRepeatable(tween(1800, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "breath")
    val listening = status.phase == Phase.LISTENING
    val ice = Color(0xFFB7F4FF)
    val blue = Color(0xFF538BFF)
    val violet = Color(0xFFAE70FF)
    Box(Modifier.fillMaxSize().background(Color(0xFF070A14))) {
        Canvas(Modifier.fillMaxSize()) {
            val c = Offset(size.width * .5f, size.height * .38f)
            val radius = size.width * .75f
            drawCircle(Brush.radialGradient(listOf(Color(0x55422A91), Color(0x2218336A), Color.Transparent), c, radius), radius, c)
            for (i in 0..65) {
                val x = ((i * 137 + 29) % 997) / 997f * size.width
                val y = ((i * 263 + 71) % 991) / 991f * size.height
                val a = .12f + .16f * (1f + sin(time * 6.283f + i)) / 2f
                drawCircle(ice.copy(alpha = a), (1 + i % 3).dp.toPx() * .5f, Offset(x,y))
            }
        }
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 22.dp, vertical = 18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(10.dp).background(ice, CircleShape))
                Spacer(Modifier.width(8.dp))
                Text("NABD  /  AI", color = ice, fontWeight = FontWeight.Bold, letterSpacing = 2.sp, fontSize = 14.sp)
                Spacer(Modifier.weight(1f))
                Text("VOICE STUDIO", color = Color(0xFF929CB9), fontSize = 10.sp, letterSpacing = 2.sp)
            }
            Spacer(Modifier.height(12.dp))
            Canvas(Modifier.fillMaxWidth().height(300.dp)) {
                val c = center
                val r = size.minDimension * .30f * breath * (1f + if (listening) voice * .14f else 0f)
                val angle = time * 2f * PI.toFloat()
                drawCircle(Brush.radialGradient(listOf(blue.copy(alpha=.45f), violet.copy(alpha=.15f), Color.Transparent), c, r*1.85f), r*1.85f, c)
                for (j in 0..2) {
                    val rr = r * (1.13f + j * .13f)
                    drawCircle(blue.copy(alpha=.18f - j*.035f), rr, c, style=Stroke(1.dp.toPx()))
                    for (k in 0..1) {
                        val a = angle * (if (j == 1) -1f else 1f) * 57.2958f + j*90f + k*180f
                        drawArc(Brush.sweepGradient(listOf(Color.Transparent, blue, ice, Color.Transparent), c), a, 62f, false, Offset(c.x-rr,c.y-rr), androidx.compose.ui.geometry.Size(rr*2,rr*2), style=Stroke(2.dp.toPx(), cap=StrokeCap.Round))
                        val rad = a * PI.toFloat()/180f
                        drawCircle(ice, 3.dp.toPx(), Offset(c.x+cos(rad)*rr,c.y+sin(rad)*rr))
                    }
                }
                drawCircle(Brush.radialGradient(listOf(Color(0xFFDEFBFF), Color(0xFF71A9FF), Color(0xFF5145BD), Color(0xFF15153F)), c-Offset(r*.36f,r*.4f), r*1.65f), r, c)
                for (j in 0..8) {
                    val path = Path()
                    for (i in 0..120) {
                        val a = i/120f * 2f*PI.toFloat()
                        val rr = r*(.67f + j*.035f + .035f*sin(a*5f+angle*2f+j*.6f))
                        val x=c.x+cos(a+angle*.15f)*rr
                        val y=c.y+sin(a+angle*.15f)*rr
                        if(i==0) path.moveTo(x,y) else path.lineTo(x,y)
                    }
                    drawPath(path, ice.copy(alpha=.12f), style=Stroke(1.dp.toPx()))
                }
                drawCircle(Brush.sweepGradient(listOf(ice, blue, violet, ice), c), r, c, style=Stroke(2.dp.toPx()))
                if(listening) for(j in 0..2) {
                    val p=(time*4f+j/3f)%1f
                    drawCircle(ice.copy(alpha=(1f-p)*.5f),r*(1.03f+p*.5f),c,style=Stroke(2.dp.toPx()))
                }
            }
            Text(status.phase.label, fontSize = 30.sp, fontWeight = FontWeight.Bold, color = Color.White)
            Text(if(listening) "نبض يستمع لصوتك الآن" else "مساعدك الذكي جاهز", color = Color(0xFFADB9D6), fontSize = 15.sp)
            Spacer(Modifier.height(14.dp))
            Canvas(Modifier.fillMaxWidth().height(42.dp)) {
                val n= fortyBars()
                val step=size.width/n
                for(i in 0 until n) {
                    val wave=(.2f+.8f*abs(sin(i*.47f+time*PI.toFloat()*12f)))*(if(listening) .25f+.75f*voice else .20f)
                    val h=size.height*wave
                    drawLine(Brush.horizontalGradient(listOf(blue,violet)),Offset(i*step,(size.height-h)/2),Offset(i*step,(size.height+h)/2),strokeWidth=3.dp.toPx(),cap=StrokeCap.Round)
                }
            }
            Spacer(Modifier.height(18.dp))
            Button(onClick=onListen, modifier=Modifier.fillMaxWidth().height(60.dp), shape=RoundedCornerShape(22.dp), colors=ButtonDefaults.buttonColors(containerColor=Color(0xFF5367D9))) {
                Text("🎙  تكلّم مع نبض", fontSize=19.sp, fontWeight=FontWeight.Bold)
            }
            Spacer(Modifier.height(10.dp))
            OutlinedButton(onClick=onCommands, modifier=Modifier.fillMaxWidth().height(50.dp), shape=RoundedCornerShape(18.dp), colors=ButtonDefaults.outlinedButtonColors(contentColor=ice)) {
                Text("الأوامر والسجل", fontSize=15.sp)
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}
private fun fortyBars() = 40
