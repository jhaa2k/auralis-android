package com.vexo.studio.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vexo.studio.R

private val startupTypeface = FontFamily(
    Font(R.font.poppins_bold, FontWeight.Bold),
    Font(R.font.poppins_medium, FontWeight.Medium)
)

/** This layer is visible only while initial settings load; no animation delays the editor. */
@Composable
internal fun VexoStartupBrand() {
    val ink = colorResource(R.color.vexo_launch_ink)
    val detail = Color(0xFFC4BDFF)
    var entered by remember { mutableStateOf(false) }
    val entrance by animateFloatAsState(if (entered) 1f else 0f, tween(320), label = "startup identity")
    LaunchedEffect(Unit) { entered = true }

    BoxWithConstraints(Modifier.fillMaxSize().background(ink), contentAlignment = Alignment.Center) {
        val short = maxHeight < 360.dp
        Box(
            Modifier.size(if (short) 235.dp else 310.dp)
                .background(Brush.radialGradient(listOf(Color(0xFF332C67), ink)))
        )
        Image(
            painterResource(R.drawable.ic_vexo_launcher),
            contentDescription = null,
            modifier = Modifier.size(if (short) 112.dp else 144.dp).graphicsLayer {
                scaleX = .91f + .09f * entrance
                scaleY = scaleX
            }
        )
        if (maxHeight >= 240.dp) {
            Column(
                modifier = Modifier.align(Alignment.Center).offset(y = if (short) 76.dp else 99.dp)
                    .padding(horizontal = 20.dp).graphicsLayer {
                        alpha = .45f + .55f * entrance
                        translationY = 6.dp.toPx() * (1f - entrance)
                    },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Box(Modifier.width(24.dp).height(2.dp).background(detail, CircleShape))
                Text(
                    text = "AURALIS",
                    color = Color(0xFFF2F6ED),
                    fontFamily = startupTypeface,
                    fontWeight = FontWeight.Bold,
                    fontSize = if (short) 21.sp else 25.sp,
                    letterSpacing = 6.sp,
                    textAlign = TextAlign.Center,
                    maxLines = 1
                )
                Text(
                    text = "AUDIO VISUALIZATION STUDIO",
                    color = Color(0xFFDFD3F8),
                    fontFamily = startupTypeface,
                    fontWeight = FontWeight.Medium,
                    fontSize = 10.sp,
                    letterSpacing = 1.5.sp,
                    textAlign = TextAlign.Center,
                    maxLines = 1
                )
            }
        }
    }
}
