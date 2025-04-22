package com.example.practicerajeev2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.practicerajeev2.ui.theme.PracticeRajeev2Theme
import android.graphics.Paint
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Color
import kotlin.math.min
import kotlin.math.roundToInt
import androidx.compose.ui.graphics.drawscope.Stroke

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            PracticeRajeev2Theme {
                // A surface container using the 'background' color from the theme
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {

                   val accounts =  listOf(
                        Account("USAA One", 3500f),
                        Account("USAA Two", 9345f),
                        Account("Amex Account", 12500f),
                        Account("Citi Account", 4500f),
                        Account("BOFA Account", 5080f),
                        // …more entries added at runtime…
                    )

                    val sliceColors = generatePalette(accounts.size)
                    val slices = accounts.mapIndexed { i, acct ->
                        Slice(
                            label = acct.name,
                            value = acct.balance,
                            color = sliceColors[i]
                        )
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.Top,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        PieChart(
                            modifier = Modifier.wrapContentSize(),
                            slices   = slices,
                            animated = true
                        )

                        Spacer(Modifier.height(24.dp))

                        // Legend
                        Column {
                            slices.forEach { slice ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(vertical = 4.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(width = 24.dp, height = 4.dp)
                                            .background(slice.color, shape = RoundedCornerShape(2.dp))
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = slice.label,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private fun generatePalette(size: Int): List<Color> {
        // either pick from a predefined set, cycling if you run out:
        val base = listOf(
            Color(0xFFE57373), Color(0xFF81C784),
            Color(0xFF64B5F6), Color(0xFFFFB74D),
            Color(0xFFBA68C8)
        )
        return List(size) { i -> base[i % base.size] }
    }

    private fun List<Float>.toPercent(): List<Float> {
        // 1️⃣ Turn any negative into 0
        val nonNeg = map { value -> maxOf(0f, value) }
        val total  = nonNeg.sum()
        if (total <= 0f) {
            // avoids division by zero or negative total
            return List(size) { 0f }
        }
        // 2️⃣ Now do the normal percent math
        return nonNeg.map { value ->
            (value / total) * 100f
        }
    }

    @Composable
    internal fun PieChart(
        modifier: Modifier = Modifier,
        slices: List<Slice>,
        textColor: Color = MaterialTheme.colorScheme.onBackground,
        animated: Boolean = true
    ) {

        require(slices.isNotEmpty()) { "Need at least one slice" }

        // start drawing clockwise (top to right)
        val startAngle = 270f

        val values      = slices.map { it.value }
        val colors      = slices.map { it.color }
        val labels      = slices.map { it.label }
        // calculate each input percentage List of percentages (e.g. [30%, 50%, 20%]).
        val proportions = values.toPercent()
        // calculate each input slice degrees
        // Converts percentages into degrees out of 360 (e.g. 360 * 30/100 = 108°).
        val angleProgress = proportions.map { prop ->
            CHART_DEGREES * prop / 100
        }

        // clicked slice in chart
        var clickedItemIndex by remember { mutableStateOf(EMPTY_INDEX) }

        // calculate each slice end point in degrees, for handling click position
        val progressSize = mutableListOf<Float>()

        LaunchedEffect(angleProgress) {
            progressSize.add(angleProgress.first())
            for (x in 1 until angleProgress.size) {
                // Builds a running total of degrees—> [108°, 108+180=288°, 288+72=360°].
                progressSize.add(angleProgress[x] + progressSize[x - 1])
            }
        }

        // used for animating each slice
        // Controls drawing progress from 0→1 (no arc → full arc)
        val pathPortion = remember { Animatable(initialValue = 0f) }

        // animate chart slices on composition
        LaunchedEffect(values) {
            // Animate from 0 to 1 over `animationDuration` ms
            pathPortion.animateTo(1f, animationSpec = tween(if (animated) ANIMATION_DURATION else 0))
        }

        // text style
        val density = LocalDensity.current
//        val textFontSize = with(density) { 16.dp.toPx() }
//        val textPaint = remember {
//            Paint().apply {
//                color = textColor.toArgb()
//                textSize = textFontSize
//                textAlign = Paint.Align.CENTER
//            }
//        }

        BoxWithConstraints(
            modifier = modifier.padding(all = 20.dp).wrapContentSize(),
            contentAlignment = Alignment.Center
        ) {

            val canvasSize = min(constraints.maxWidth, constraints.maxHeight)
            val size = Size(canvasSize.toFloat(), canvasSize.toFloat())
            val canvasSizeDp = with(density) { canvasSize.toDp() }

            Canvas(
                modifier = Modifier
                    .size(canvasSizeDp)
                    .pointerInput(values) {

                        detectTapGestures { offset ->
                            val clickedAngle = touchPointToAngle(
                                width = canvasSize.toFloat(),
                                height = canvasSize.toFloat(),
                                touchX = offset.x,
                                touchY = offset.y,
                                chartDegrees = CHART_DEGREES
                            )
                            progressSize.forEachIndexed { index, item ->
                                if (clickedAngle <= item) {
                                    clickedItemIndex = index
                                    return@detectTapGestures
                                }
                            }
                        }
                    }
            ) {

                var currentStart = startAngle
                angleProgress.forEachIndexed { index, angle ->
                    drawArc(
                        color = colors[index],
                        startAngle = currentStart,
                        sweepAngle = angle * pathPortion.value,
                        useCenter = true,
                        size = size,
                        style = Fill
                    )
                    currentStart += angle
                }

                //  Draw a thin white border around each slice
                currentStart = startAngle
                val borderWidth = 4.dp.toPx()  // adjust as needed
                angleProgress.forEachIndexed { index, angle ->
                    drawArc(
                        color = Color.White,        // or any border color
                        startAngle = currentStart,
                        sweepAngle = angle * pathPortion.value,
                        useCenter = true,
                        size = size,
                        style = Stroke(width = borderWidth)
                    )
                    currentStart += angle
                }

//                val radius = size.minDimension / 2
//                drawCircle(
//                    color = Color.Black,             // border color
//                    radius = radius,
//                    style = Stroke(width = 2.dp.toPx())
//                )

              //  If a slice is clicked, draw only that slice’s border
                if (clickedItemIndex != EMPTY_INDEX) {
                    // Recompute the selected slice’s start:
                    val selectedStart = startAngle +
                            angleProgress.take(clickedItemIndex).sum()
                    // And its animated sweep:
                    val selectedSweep = angleProgress[clickedItemIndex] * pathPortion.value

                    // Draw the stroked outline (wedge shape) of that slice:
                    drawArc(
                        color      = Color.LightGray,                    // border color
                        startAngle = selectedStart,
                        sweepAngle = selectedSweep,
                        useCenter  = true,                           // include the center spoke lines
                        size       = size,
                        style      = Stroke(width = 4.dp.toPx())     // adjust thickness
                    )
                }

//                if (clickedItemIndex != emptyIndex) {
//                    drawIntoCanvas { canvas ->
//                        canvas.nativeCanvas.drawText(
//                            "${proportions[clickedItemIndex].roundToInt()}%",
//                            (canvasSize / 2) + textFontSize / 4,
//                            (canvasSize / 2) + textFontSize / 4,
//                            textPaint
//                        )
//                    }
//                }
            }
        }

        if (clickedItemIndex != EMPTY_INDEX) {
            // Left: account name (if you have labels)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    modifier = modifier.weight(0.5f),
                    text = labels[clickedItemIndex],
                    color = textColor,
                    style = MaterialTheme.typography.bodyLarge
                )

                // Right: show both the balance and percent
                val balance = values[clickedItemIndex].roundToInt()
                val percent = proportions[clickedItemIndex].roundToInt()
                Text(
                    modifier = modifier.weight(0.5f),
                    text = "$$balance($percent%)",
                    color = textColor,
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }
    }
    companion object{
        private const val ANIMATION_DURATION = 2000
        private const val CHART_DEGREES = 360f
        private const val EMPTY_INDEX = -1
    }
}

data class Account(
    val name: String,
    val balance: Float,
    // maybe other fields: id, type, accountNumber…
)

data class Slice(
    val label: String,
    val value: Float,
    val color: Color
)
