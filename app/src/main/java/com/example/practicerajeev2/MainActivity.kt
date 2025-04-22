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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import kotlin.math.min
import kotlin.math.roundToInt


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

                    val sliceColors = listOf(
                        Color(0xFFE57373), // red
                        Color(0xFF81C784), // green
                        Color(0xFF64B5F6)  // blue
                    )
                    val sliceValues = listOf(25f, 40f, 35f)
                    val sliceLabels = listOf(
                        "USAA Account One",
                        "USAA Account Two",
                        "Amex Account"
                    )

                    DonutWithLegend(
                        modifier = Modifier
                            .height(400.dp)
                            .fillMaxWidth()
                            .padding(16.dp),
                        colors = sliceColors,
                        values = sliceValues,
                        labels = sliceLabels,
                        textColor = MaterialTheme.colorScheme.onBackground
                    )
                }
            }
        }
    }

    @Composable
    fun DonutWithLegend(
        modifier: Modifier = Modifier,
        colors: List<Color>,
        values: List<Float>,
        labels: List<String>,
        textColor: Color = MaterialTheme.colorScheme.onBackground,
        sliceWidthDp: Dp = 20.dp,
        slicePaddingDp: Dp = 5.dp,
        sliceClickPaddingDp: Dp = 10.dp,
        animated: Boolean = true
    ) {
        Column(
            modifier = modifier,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Your existing DonutChart
            DonutChart(
                modifier = modifier,
                colors = colors,
                inputValues = values,
                textColor = textColor,
                sliceWidthDp = sliceWidthDp,
                slicePaddingDp = slicePaddingDp,
                sliceClickPaddingDp = sliceClickPaddingDp,
                animated = animated
            )

            Spacer(Modifier.height(24.dp))

            // Legend
            Column {
                colors.zip(labels).forEach { (color, label) ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(vertical = 4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(width = 24.dp, height = 4.dp)
                                .background(color, shape = RoundedCornerShape(2.dp))
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = label,
                            style = MaterialTheme.typography.bodyMedium,
                            color = textColor
                        )
                    }
                }
            }
        }
    }


    fun List<Float>.toPercent(): List<Float> {
        val total = this.sum()
        if (total <= 0f) {
            // avoid division by zero — return zeros
            return List(size) { 0f }
        }
        return map { value ->
            (value / total) * 100f
        }
    }

    @Composable
    internal fun DonutChart(
        modifier: Modifier = Modifier,
        colors: List<Color>,
        inputValues: List<Float>,
        textColor: Color = MaterialTheme.colorScheme.primary,
        sliceWidthDp: Dp = defaultSliceWidth,
        slicePaddingDp: Dp = defaultSlicePadding,
        sliceClickPaddingDp: Dp = defaultSliceClickPadding,
        borderColor: Color = Color.Black,
        borderWidthDp: Dp = 1.dp,
        animated: Boolean = true
    ) {

        assert(inputValues.isNotEmpty() && inputValues.size == colors.size) {
            "Input values count must be equal to colors size"
        }

        // calculate each input percentage
        val proportions = inputValues.toPercent()

        // calculate each input slice degrees
        val angleProgress = proportions.map { prop ->
            chartDegrees * prop / 100
        }

        // start drawing clockwise (top to right)
        var startAngle = 270f

        // used for animating each slice
        val pathPortion = remember {
            Animatable(initialValue = 0f)
        }

        // clicked slice in chart
        var clickedItemIndex by remember {
            mutableStateOf(emptyIndex)
        }

        // calculate each slice end point in degrees, for handling click position
        val progressSize = mutableListOf<Float>()

        LaunchedEffect(angleProgress) {
            progressSize.add(angleProgress.first())
            for (x in 1 until angleProgress.size) {
                progressSize.add(angleProgress[x] + progressSize[x - 1])
            }
        }

        val density = LocalDensity.current

        //convert dp values to pixels
        val sliceWidthPx = with(density) { sliceWidthDp.toPx() }
        val slicePaddingPx = with(density) { slicePaddingDp.toPx() }
        val sliceClickPaddingPx = with(density) { sliceClickPaddingDp.toPx() }
        val borderWidthPx     = with(density) { borderWidthDp.toPx() }

        // text style
        val textFontSize = with(density) { 50.dp.toPx() }
        val textPaint = remember {
            Paint().apply {
                color = textColor.toArgb()
                textSize = textFontSize
                textAlign = Paint.Align.CENTER
            }
        }

        // slice width when clicked
        val selectedSliceWidth = sliceWidthPx + sliceClickPaddingPx

        // animate chart slices on composition
        LaunchedEffect(inputValues) {
            pathPortion.animateTo(1f, animationSpec = tween(if (animated) animationDuration else 0))
        }

        BoxWithConstraints(modifier = modifier.padding(all = 20.dp), contentAlignment = Alignment.Center) {

            val canvasSize = min(constraints.maxWidth, constraints.maxHeight)
            val padding = canvasSize * slicePaddingPx / 100f
            val size = Size(canvasSize.toFloat() - padding, canvasSize.toFloat() - padding)
            val canvasSizeDp = with(density) { canvasSize.toDp() }

            Canvas(
                modifier = Modifier
                    .size(canvasSizeDp)
                    .pointerInput(inputValues) {

                        detectTapGestures { offset ->
                            val clickedAngle = touchPointToAngle(
                                width = canvasSize.toFloat(),
                                height = canvasSize.toFloat(),
                                touchX = offset.x,
                                touchY = offset.y,
                                chartDegrees = chartDegrees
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

                angleProgress.forEachIndexed { index, angle ->
                    val sweep        = angle * pathPortion.value
                    val sliceStroke  = if (clickedItemIndex == index)
                        sliceWidthPx + sliceClickPaddingPx
                    else
                        sliceWidthPx

                    // border
                    drawArc(
                        color      = borderColor,
                        startAngle = startAngle,
                        sweepAngle = sweep,
                        useCenter  = false,
                        topLeft    = Offset(padding/2, padding/2),
                        size       = size,
                        style      = Stroke(width = sliceStroke + borderWidthPx*2)
                    )

                    //slice
                    drawArc(
                        color = colors[index],
                        startAngle = startAngle,
                        sweepAngle = sweep,
                        useCenter = false,
                        size = size,
                        style = Stroke(width = sliceStroke),
                        topLeft = Offset(padding / 2, padding / 2)
                    )
                    startAngle += angle
                }

                if (clickedItemIndex != emptyIndex) {
                    drawIntoCanvas { canvas ->
                        canvas.nativeCanvas.drawText(
                            "${proportions[clickedItemIndex].roundToInt()}%",
                            (canvasSize / 2) + textFontSize / 4,
                            (canvasSize / 2) + textFontSize / 4,
                            textPaint
                        )
                    }
                }
            }
        }
    }

    companion object{
        private const val animationDuration = 800
        private const val chartDegrees = 360f
        private const val emptyIndex = -1
        private val defaultSliceWidth = 20.dp
        private val defaultSlicePadding = 5.dp
        private val defaultSliceClickPadding = 10.dp
    }
}

