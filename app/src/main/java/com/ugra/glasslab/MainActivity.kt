package com.ugra.glasslab

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.highlight.Highlight
import kotlin.math.roundToInt

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { MaterialTheme(colorScheme = darkColorScheme()) { GlassLab() } }
    }
}

private val tabs = listOf("Import", "Studio", "Library", "Settings")
private val colors = listOf(0xFF427FA9,0xFFCE765F,0xFF497D72,0xFF816BB5,0xFFB89150,0xFF4266B8,0xFFB04D77,0xFF248C94)

@Composable private fun GlassLab() {
    val backdrop = rememberLayerBackdrop()
    var selected by remember { mutableIntStateOf(0) }
    var refraction by remember { mutableFloatStateOf(22f) }
    var softness by remember { mutableFloatStateOf(8f) }
    var enabled by remember { mutableStateOf(true) }
    val haptics = LocalHapticFeedback.current
    val scroll = rememberScrollState()
    val shape = RoundedCornerShape(32.dp)
    Box(Modifier.fillMaxSize().background(Color(0xFF101014))) {
        Column(Modifier.fillMaxSize().layerBackdrop(backdrop)
            .background(Color(0xFF101014)).verticalScroll(scroll)
            .statusBarsPadding().padding(horizontal = 20.dp).padding(top = 24.dp, bottom = 140.dp)) {
            Text("U G R A   /   V 1 1   L A B", color = Color(0xFFABB4C4), fontSize = 11.sp, letterSpacing = 2.sp)
            Spacer(Modifier.height(10.dp))
            Text(tabs[selected], color = Color.White, fontSize = 38.sp, fontWeight = FontWeight.Bold)
            Text("Live glass rendering prototype", color = Color(0xFFB3B6C2), fontSize = 15.sp)
            Spacer(Modifier.height(24.dp))
            if (selected == 3) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text("Live backdrop", Modifier.weight(1f), color = Color.White)
                    Switch(checked = enabled, onCheckedChange = { enabled = it })
                }
                Text("Refraction strength: ${refraction.roundToInt()}", color = Color.White)
                Slider(value = refraction, onValueChange = { refraction = it }, valueRange = 0f..40f)
                Text("Blur: ${softness.roundToInt()}", color = Color.White)
                Slider(value = softness, onValueChange = { softness = it }, valueRange = 0f..30f)
                Text("These controls change the live navigation glass. Scroll the samples underneath it.", color = Color.LightGray)
                Spacer(Modifier.height(16.dp))
            } else {
                Text("DESIGN SAMPLES  ·  NO MEDIA IMPORT", color = Color.LightGray, fontSize = 12.sp)
                Spacer(Modifier.height(12.dp))
            }
            colors.chunked(2).forEachIndexed { row, pair ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    pair.forEachIndexed { col, color ->
                        val base = Color(color)
                        Column(Modifier.weight(1f)) {
                            Canvas(Modifier.fillMaxWidth().aspectRatio(1.12f).clip(RoundedCornerShape(20.dp))) {
                                drawRect(brush = Brush.linearGradient(listOf(base, Color(0xFF14141D))))
                                val r = size.minDimension * .30f
                                drawCircle(Color.White.copy(alpha=.8f), r, Offset(size.width*.67f,size.height*.35f))
                                drawCircle(base, r*.9f, Offset(size.width*.42f,size.height*.68f))
                                for(i in 0..5) drawLine(Color.White.copy(alpha=.30f), Offset(size.width*i/5f,0f), Offset(0f,size.height*i/5f), 2f)
                            }
                            Text("Sample ${row*2+col+1}", color = Color.White, fontSize = 14.sp, modifier = Modifier.padding(top=8.dp,bottom=14.dp))
                        }
                    }
                }
            }
            Text("Scroll to see the shapes refract through the floating bar.", color = Color.LightGray)
        }
        BoxWithConstraints(Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(horizontal=16.dp,vertical=12.dp).fillMaxWidth().height(68.dp)
            .then(if(enabled) Modifier.drawBackdrop(backdrop=backdrop, shape={shape}, effects={blur(softness); lens(refractionHeight=refraction,refractionAmount=refraction)}, highlight={Highlight(width=1.dp)}) else Modifier.background(Color(0xFF303039),shape))
            .padding(6.dp)) {
            val cell = maxWidth / 4
            val slide by animateDpAsState(cell * selected.toFloat(), spring(dampingRatio=.72f, stiffness=340f), label="glass selection")
            Box(Modifier.offset(x=slide).width(cell).fillMaxHeight().background(Brush.verticalGradient(listOf(Color.White.copy(alpha=.30f),Color.White.copy(alpha=.09f))),RoundedCornerShape(28.dp)))
            Row(Modifier.fillMaxSize().pointerInput(Unit) {
                var x = 0f
                detectHorizontalDragGestures(onDragStart={x=it.x}, onHorizontalDrag={change, _ ->
                    change.consume(); x=change.position.x
                    val next=(x/(size.width/4f)).toInt().coerceIn(0,3)
                    if(next!=selected){selected=next;haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)}
                })
            }) {
                tabs.forEachIndexed { index, title ->
                    Column(Modifier.weight(1f).fillMaxHeight().clip(RoundedCornerShape(28.dp)).clickable(role=Role.Tab){selected=index;haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)}, horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.Center) {
                        Text(listOf("↓","✂","▦","⚙")[index], color=Color.White, fontSize=21.sp)
                        Text(title,color=if(index==selected)Color.White else Color(0xFFD2D2DA),fontSize=11.sp,fontWeight=if(index==selected)FontWeight.SemiBold else FontWeight.Normal)
                    }
                }
            }
        }
    }
}
