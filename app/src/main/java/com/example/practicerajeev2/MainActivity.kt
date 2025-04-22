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
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.unit.dp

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
                    BarChart(
                        modifier = Modifier
                            .padding(16.dp)
                            .fillMaxWidth()
                            .requiredHeight(300.dp),
                        data   = listOf(500f, 300f, 800f, 150f, 650f, 950f),
                        labels = listOf("Jan","Feb","Mar","Apr","May","Jun")
                    )
                }
            }
        }
    }
}

@Composable
fun BarChart(
    modifier: Modifier = Modifier,              // ① lets the caller control sizing/position
    data: List<Float>,                          // ② the Y‑values for each bar
    labels: List<String>,                       // ③ the X‑axis labels under each bar
    barColor: Color = Color(0xFF3F51B5),  // ④ default fill color for bars
    ySteps: Int = 5                             // ⑤ how many horizontal grid/tick steps
) {
    // ⑥ place a Canvas inside your Compose layout, sized by `modifier`
    Canvas(modifier = modifier) {
        // ─── 1. Read the canvas size ─────────────────────────────────────────
        val fullW = size.width               // ⑦ total drawable width in pixels
        val fullH = size.height              // ⑧ total drawable height in pixels

        // ─── 2. Reserve space for axis labels ───────────────────────────────
        val yLabelArea   = 50f               // ⑨ left padding for Y labels (px)
        val xLabelPadding = 40f              // ⑩ bottom padding for X labels (px)

        // ─── 3. Compute the actual chart “box” inside those paddings ────────
        val chartLeft   = yLabelArea                         // ⑪ X origin of chart area
        val chartTop    = 0f                                 // ⑫ Y origin of chart area
        val chartWidth  = fullW - chartLeft                  // ⑬ width available for bars & grid
        val chartHeight = fullH - xLabelPadding              // ⑭ height available for bars & grid

        // ─── 4. Figure out scaling ────────────────────────────────────────
        val maxValue = data.maxOrNull() ?: 0f                // ⑮ highest Y‑value (to normalize heights)
        val stepValue = if (ySteps > 0) maxValue / ySteps    // ⑯ value difference between each horizontal step
        else 0f

        // ─── 5. Prepare a Paint for light grid lines ─────────────────────
        val gridPaint = Paint().apply {
            color = android.graphics.Color.LTGRAY           // ⑰ very light gray
            strokeWidth = 1f                                // ⑱ thin line
        }

        // ─── 6. Draw horizontal grid lines at each Y‑step ───────────────
        for (i in 0..ySteps) {
            // ⑲ compute the Y position for this step (0 at bottom, stepValue at chartHeight/ySteps intervals)
            val y = chartHeight - (chartHeight / ySteps) * i

            // ⑳ draw a light gray line from left edge of chart to right edge
            drawContext.canvas.nativeCanvas.drawLine(
                chartLeft,
                y,
                fullW,
                y,
                gridPaint
            )
        }

        // ─── 7. Draw vertical grid lines at each bar boundary ─────────────
        val slotW = chartWidth / data.size                    // ㉑ width of one “slot” per bar
        for (i in 0..data.size) {
            // ㉒ X position at each slot boundary
            val x = chartLeft + slotW * i

            // ㉓ draw a vertical light gray line from top of chart to bottom
            drawContext.canvas.nativeCanvas.drawLine(
                x,
                chartTop,
                x,
                chartHeight,
                gridPaint
            )
        }

        // ─── 8. Draw the main axes over the grid ─────────────────────────
        // Y‑axis (thicker, black)
        drawLine(
            color = Color.Red,
            start = Offset(chartLeft, chartTop),
            end   = Offset(chartLeft, chartHeight),
            strokeWidth = 4f
        )
        // X‑axis (thicker, black)
        drawLine(
            color = Color.Cyan,
            start = Offset(chartLeft, chartHeight),
            end   = Offset(fullW,    chartHeight),
            strokeWidth = 4f
        )

        // ─── 9. Draw small Y ticks and numeric labels ─────────────────────
        val textPaint = Paint().apply {
            textSize = 28f                               // ㉔ font size in px
            color = android.graphics.Color.BLACK        // ㉕ black text
            textAlign = Paint.Align.RIGHT               // ㉖ right‑aligned for Y labels
        }
        for (i in 0..ySteps) {
            // ㉗ same Y position as grid line
            val yPosition = chartHeight - (chartHeight / ySteps) * i

            // ㉘ small black tick left of the Y‑axis
            drawLine(
                color = Color.Black,
                start = Offset(chartLeft - 8f, yPosition),
                end   = Offset(chartLeft,      yPosition),
                strokeWidth = 2f
            )
            // ㉙ draw the numeric label (e.g. “200”, “400”) just left of the tick
            drawContext.canvas.nativeCanvas.drawText(
                String.format("%.0f", stepValue * i),
                chartLeft - 12f,
                yPosition + textPaint.textSize / 3f,  // adjust baseline
                textPaint
            )
        }

        // ─── 10. Draw each bar and its X‑axis label ───────────────────────
        val barW     = slotW * 0.6f                            // ㉚ each bar is 60% of its slot
        val barSpace = (slotW - barW) / 2f                      // ㉛ horizontal padding on each side of bar

        data.forEachIndexed { idx, value ->
            // ㉜ scale the bar’s height relative to maxValue
            val barH = if (maxValue > 0) (value / maxValue) * chartHeight else 0f
            // ㉝ left X of the bar
            val left = chartLeft + idx * slotW + barSpace
            // ㉞ top Y of the bar (chartHeight minus its scaled height)
            val top  = chartHeight - barH

            // ㉟ draw the colored bar rectangle
            drawRect(
                color   = barColor,
                topLeft = Offset(left, top),
                size    = Size(barW, barH)
            )

            // ㊱ draw the month label (“Jan”, “Feb”, …) centered under the bar
            drawContext.canvas.nativeCanvas.drawText(
                labels.getOrNull(idx) ?: "",
                left + barW / 2f,
                fullH - 8f,  // a few pixels above the bottom
                Paint().apply {
                    textAlign = Paint.Align.CENTER
                    textSize   = 32f
                    color      = android.graphics.Color.BLACK
                }
            )
        }
    }
}


