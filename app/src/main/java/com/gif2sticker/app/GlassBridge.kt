package com.gif2sticker.app

import android.view.View
import android.view.ViewGroup
import androidx.compose.ui.viewinterop.AndroidView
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


private val tabs = listOf("Import", "Studio", "Library", "Settings")
private val order = listOf(0,3,1,2)
class GlassBridge {
    private var selectedSection by mutableIntStateOf(0)
    fun setSection(value: Int) { selectedSection = value }
    fun mount(activity: MainActivity, shell: View, dark: Boolean, initial: Int) {
        selectedSection = initial
        activity.setContent { MaterialTheme(colorScheme = if(dark) darkColorScheme() else lightColorScheme()) {
            Host(activity, shell, dark)
        } }
    }
    @Composable private fun Host(activity: MainActivity, shell: View, dark: Boolean) {
        val backdrop = rememberLayerBackdrop()
        val selected = order.indexOf(selectedSection).coerceAtLeast(0)
        val haptics = LocalHapticFeedback.current
        val selectedNow by rememberUpdatedState(selected)
        val shape = RoundedCornerShape(32.dp)
        val enabled = true
        val softness = 8f
        val refraction = 22f
        val ink = if(dark) Color.White else Color(0xFF17233B)
        Box(Modifier.fillMaxSize()) {
            key(shell) {
                AndroidView(factory = { (shell.parent as? ViewGroup)?.removeView(shell); shell }, modifier = Modifier.fillMaxSize().layerBackdrop(backdrop))
            }
        BoxWithConstraints(Modifier.align(Alignment.BottomCenter).padding(horizontal=16.dp,vertical=12.dp).fillMaxWidth().height(68.dp)
            .then(if(enabled) Modifier.drawBackdrop(backdrop=backdrop, shape={shape}, effects={blur(softness); lens(refractionHeight=refraction,refractionAmount=refraction)}, highlight={Highlight(width=1.dp)}) else Modifier.background(if(dark) Color(0xFF303039) else Color(0xFFE3E7EF),shape))
            .padding(6.dp)) {
            val cell = maxWidth / 4
            val slide by animateDpAsState(cell * selected.toFloat(), spring(dampingRatio=.72f, stiffness=340f), label="glass selection")
            Box(Modifier.offset(x=slide).width(cell).fillMaxHeight().background(Brush.verticalGradient(listOf(Color.White.copy(alpha=.30f),Color.White.copy(alpha=.09f))),RoundedCornerShape(28.dp)))
            Row(Modifier.fillMaxSize().pointerInput(activity) {
                var x = 0f
                detectHorizontalDragGestures(onDragStart={x=it.x}, onHorizontalDrag={change, _ ->
                    change.consume(); x=change.position.x
                    val next=(x/(size.width/4f)).toInt().coerceIn(0,3)
                    if(next!=selectedNow){activity.select(order[next]);haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)}
                })
            }) {
                tabs.forEachIndexed { index, title ->
                    Column(Modifier.weight(1f).fillMaxHeight().clip(RoundedCornerShape(28.dp)).clickable(role=Role.Tab){activity.select(order[index]);haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)}, horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.Center) {
                        Text(listOf("↓","✂","▦","⚙")[index], color=ink, fontSize=21.sp)
                        Text(title,color=if(index==selected)ink else ink.copy(alpha=.72f),fontSize=11.sp,fontWeight=if(index==selected)FontWeight.SemiBold else FontWeight.Normal)
                    }
                }
            }
        }
        }
    }
}
