package com.example.berliner_notfallrettung_sop.ui.pdf

import android.graphics.Bitmap
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntSize
import com.example.berliner_notfallrettung_sop.data.WordBox
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

@Composable
fun PdfPageViewer(
    pdfFile: File,
    pageIndex: Int,
    externalScale: Float,
    highlightQuery: String = "",
    wordBoxes: List<WordBox> = emptyList(),
    onScaleChanged: (Float) -> Unit,
) {
    var bitmap by remember { mutableStateOf<Bitmap?>(null) }
    var isLoading by remember { mutableStateOf(true) }

    val scaleAnimatable = remember { Animatable(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }
    var containerSize by remember { mutableStateOf(IntSize.Zero) }

    val coroutineScope = rememberCoroutineScope()

    val matchingWordBoxes = remember(highlightQuery, wordBoxes) {
        if (highlightQuery.isBlank() || wordBoxes.isEmpty()) emptyList()
        else {
            val queryWords = highlightQuery.trim().lowercase().split(Regex("\\s+")).filter { it.length >= 2 }
            if (queryWords.isEmpty()) emptyList()
            else {
                wordBoxes.filter { box ->
                    queryWords.any { q -> box.word.contains(q) || q.contains(box.word) }
                }
            }
        }
    }

    LaunchedEffect(externalScale) {
        if (scaleAnimatable.targetValue != externalScale) {
            coroutineScope.launch {
                scaleAnimatable.animateTo(
                    targetValue = externalScale,
                    animationSpec = tween(durationMillis = 200)
                )
            }
            if (externalScale == 1f) {
                offset = Offset.Zero
            }
        }
    }

    LaunchedEffect(pageIndex) {
        isLoading = true
        withContext(Dispatchers.IO) {
            bitmap = PdfRendererHelper.renderPdfPage(pdfFile, pageIndex, densityMultiplier = 3.0f)
        }
        isLoading = false
    }

    val currentScale = scaleAnimatable.value

    fun clampOffset(proposedOffset: Offset, scale: Float, size: IntSize): Offset {
        if (scale <= 1f || size.width == 0 || size.height == 0) return Offset.Zero
        val maxX = (size.width * (scale - 1f)) / 2f
        val maxY = (size.height * (scale - 1f)) / 2f
        return Offset(
            x = proposedOffset.x.coerceIn(-maxX, maxX),
            y = proposedOffset.y.coerceIn(-maxY, maxY)
        )
    }

    val transformModifier = if (currentScale > 1f) {
        Modifier
            .pointerInput(Unit) {
                detectTapGestures(
                    onDoubleTap = {
                        coroutineScope.launch {
                            offset = Offset.Zero
                            scaleAnimatable.animateTo(1f, animationSpec = tween(220))
                            onScaleChanged(1f)
                        }
                    }
                )
            }
            .pointerInput(Unit) {
                detectTransformGestures { _, pan, zoom, _ ->
                    coroutineScope.launch {
                        val newScale = (scaleAnimatable.value * zoom).coerceIn(1f, 5f)
                        scaleAnimatable.snapTo(newScale)
                        onScaleChanged(newScale)
                        if (newScale > 1f) {
                            val proposed = offset + pan
                            offset = clampOffset(proposed, newScale, containerSize)
                        } else {
                            offset = Offset.Zero
                        }
                    }
                }
            }
    } else {
        Modifier
            .pointerInput(Unit) {
                detectTapGestures(
                    onDoubleTap = { tapOffset ->
                        coroutineScope.launch {
                            val targetScale = 2.5f
                            val center = Offset(containerSize.width / 2f, containerSize.height / 2f)
                            val proposed = (center - tapOffset) * (targetScale - 1f)
                            offset = clampOffset(proposed, targetScale, containerSize)
                            scaleAnimatable.animateTo(targetScale, animationSpec = tween(220))
                            onScaleChanged(targetScale)
                        }
                    }
                )
            }
            .pointerInput(Unit) {
                detectPinchZoomOnly { zoomChange ->
                    coroutineScope.launch {
                        val newScale = (scaleAnimatable.value * zoomChange).coerceIn(1f, 5f)
                        scaleAnimatable.snapTo(newScale)
                        onScaleChanged(newScale)
                    }
                }
            }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clipToBounds()
            .onSizeChanged { containerSize = it }
            .then(transformModifier),
        contentAlignment = Alignment.Center
    ) {
        if (isLoading) {
            CircularProgressIndicator(color = Color.White)
        } else bitmap?.let { b ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer(
                        scaleX = currentScale,
                        scaleY = currentScale,
                        translationX = offset.x,
                        translationY = offset.y
                    ),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    bitmap = b.asImageBitmap(),
                    contentDescription = "PDF Seite ${pageIndex + 1}",
                    modifier = Modifier.fillMaxSize()
                )

                if (matchingWordBoxes.isNotEmpty()) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val containerW = size.width
                        val containerH = size.height
                        val imgW = b.width.toFloat()
                        val imgH = b.height.toFloat()

                        if (containerW > 0f && containerH > 0f && imgW > 0f && imgH > 0f) {
                            val bitmapAspect = imgW / imgH
                            val containerAspect = containerW / containerH

                            val displayedW: Float
                            val displayedH: Float
                            val leftOffset: Float
                            val topOffset: Float

                            if (bitmapAspect > containerAspect) {
                                displayedW = containerW
                                displayedH = containerW / bitmapAspect
                                leftOffset = 0f
                                topOffset = (containerH - displayedH) / 2f
                            } else {
                                displayedH = containerH
                                displayedW = containerH * bitmapAspect
                                leftOffset = (containerW - displayedW) / 2f
                                topOffset = 0f
                            }

                            matchingWordBoxes.forEach { box ->
                                val rx = leftOffset + (box.x * displayedW)
                                val ry = topOffset + (box.y * displayedH)
                                val rw = box.w * displayedW
                                val rh = box.h * displayedH

                                drawRoundRect(
                                    color = Color(0xCCFFEB3B), // High Visibility Translucent Yellow
                                    topLeft = Offset(rx - 2f, ry - 1f),
                                    size = Size(rw + 4f, rh + 2f),
                                    cornerRadius = CornerRadius(4f, 4f)
                                )
                            }
                        }
                    }
                }
            }
        } ?: Text("PDF konnte nicht geladen werden.", color = Color.White)
    }
}
