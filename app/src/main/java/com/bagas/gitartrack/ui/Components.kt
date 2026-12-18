package com.bagas.gitartrack.ui

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun GTCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(16.dp)
    val base = modifier.clip(shape).background(Surface1)
    val clickable = if (onClick != null) base.clickable(onClick = onClick) else base
    Column(modifier = clickable.padding(16.dp), content = content)
}

@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Orange, contentColor = Color.Black)
    ) {
        Text(text, fontWeight = FontWeight.Bold, fontSize = 16.sp)
    }
}

@Composable
fun Pill(text: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(if (selected) Orange else Surface2)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text,
            color = if (selected) Color.Black else Color.White,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.sp
        )
    }
}

@Composable
fun ScreenHeader(title: String, onBack: (() -> Unit)? = null) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (onBack != null) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Surface1)
                    .clickable(onClick = onBack),
                contentAlignment = Alignment.Center
            ) {
                Text("←", fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }
            Box(Modifier.size(12.dp))
        }
        Text(title, fontSize = 22.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun StatCard(label: String, value: String, emoji: String, modifier: Modifier = Modifier) {
    GTCard(modifier = modifier) {
        Text(emoji, fontSize = 22.sp)
        Box(Modifier.size(6.dp))
        Text(value, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Orange)
        Text(label, fontSize = 12.sp, color = MutedText)
    }
}

@Composable
fun ProgressBar(fraction: Float, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(8.dp)
            .clip(RoundedCornerShape(50))
            .background(Surface2)
    ) {
        Box(
            Modifier
                .fillMaxWidth(fraction.coerceIn(0f, 1f))
                .fillMaxHeight()
                .background(Orange)
        )
    }
}

@Composable
fun BarChart(
    values: List<Int>,
    labels: List<String>,
    modifier: Modifier = Modifier,
    chartHeight: Dp = 130.dp
) {
    val maxValue = (values.maxOrNull() ?: 0).coerceAtLeast(1)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(chartHeight + 44.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        values.forEachIndexed { index, v ->
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(if (v > 0) "$v" else "", fontSize = 10.sp, color = MutedText)
                Box(Modifier.size(2.dp))
                val barHeight = if (v > 0) maxOf(4.dp, chartHeight * (v.toFloat() / maxValue)) else 3.dp
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(barHeight)
                        .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                        .background(if (v > 0) Orange else Surface2)
                )
                Box(Modifier.size(4.dp))
                Text(labels.getOrElse(index) { "" }, fontSize = 11.sp, color = MutedText)
            }
        }
    }
}

fun loadScaledBitmap(path: String, maxSize: Int): Bitmap? {
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeFile(path, bounds)
    var sample = 1
    while (bounds.outWidth / sample > maxSize * 2 || bounds.outHeight / sample > maxSize * 2) {
        sample *= 2
    }
    val opts = BitmapFactory.Options().apply { inSampleSize = sample }
    return BitmapFactory.decodeFile(path, opts)
}

@Composable
fun Avatar(path: String?, name: String, size: Dp, modifier: Modifier = Modifier) {
    val bitmap by produceState<ImageBitmap?>(initialValue = null, path) {
        value = if (path == null) {
            null
        } else {
            withContext(Dispatchers.IO) { loadScaledBitmap(path, 512)?.asImageBitmap() }
        }
    }
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(Orange),
        contentAlignment = Alignment.Center
    ) {
        val bmp = bitmap
        if (bmp != null) {
            Image(
                bitmap = bmp,
                contentDescription = "Foto profil",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Text(
                name.take(1).uppercase(),
                color = Color.Black,
                fontWeight = FontWeight.Bold,
                fontSize = (size.value / 2).sp
            )
        }
    }
}

/** Diagram posisi jari. [code] = fret senar 6..1, contoh "x,3,2,0,1,0". */
@Composable
fun ChordDiagram(code: String, modifier: Modifier = Modifier) {
    val frets = remember(code) { code.split(",").map { it.trim().toIntOrNull() ?: -1 } }
    val valid = frets.size == 6
    val maxFret = frets.maxOrNull() ?: 0
    val baseFret = if (maxFret <= 4) {
        1
    } else {
        frets.filter { it > 0 }.minOrNull() ?: 1
    }

    Box(modifier = modifier) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            if (!valid) return@Canvas
            val padX = size.width * 0.14f
            val top = size.height * 0.2f
            val gridW = size.width - 2 * padX
            val gridH = size.height - top - size.height * 0.06f
            val fretH = gridH / 4f
            val stringGap = gridW / 5f
            val lineColor = Color(0xFF8A8A8A)

            // Garis fret (0..4)
            for (i in 0..4) {
                val y = top + i * fretH
                val thick = if (i == 0 && baseFret == 1) 6f else 2f
                drawLine(
                    color = if (i == 0 && baseFret == 1) Color.White else lineColor,
                    start = Offset(padX, y),
                    end = Offset(padX + gridW, y),
                    strokeWidth = thick
                )
            }
            // Garis senar
            for (s in 0..5) {
                val x = padX + s * stringGap
                drawLine(
                    color = lineColor,
                    start = Offset(x, top),
                    end = Offset(x, top + gridH),
                    strokeWidth = 2f
                )
            }
            // Penanda jari / senar kosong / senar mati
            val markerR = stringGap * 0.36f
            for (s in 0..5) {
                val x = padX + s * stringGap
                val f = frets[s]
                when {
                    f < 0 -> {
                        val cy = top * 0.5f
                        val d = markerR * 0.7f
                        drawLine(Color.White, Offset(x - d, cy - d), Offset(x + d, cy + d), 3f)
                        drawLine(Color.White, Offset(x - d, cy + d), Offset(x + d, cy - d), 3f)
                    }
                    f == 0 -> {
                        drawCircle(
                            color = Color.White,
                            radius = markerR * 0.8f,
                            center = Offset(x, top * 0.5f),
                            style = Stroke(width = 3f)
                        )
                    }
                    else -> {
                        val row = f - baseFret + 1
                        if (row in 1..4) {
                            drawCircle(
                                color = Orange,
                                radius = markerR,
                                center = Offset(x, top + (row - 0.5f) * fretH)
                            )
                        }
                    }
                }
            }
        }
        if (valid && baseFret > 1) {
            Text(
                "${baseFret}fr",
                fontSize = 10.sp,
                color = MutedText,
                modifier = Modifier.align(Alignment.TopStart)
            )
        }
    }
}
