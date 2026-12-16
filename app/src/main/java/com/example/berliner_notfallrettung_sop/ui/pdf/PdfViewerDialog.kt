package com.example.berliner_notfallrettung_sop.ui.pdf

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.berliner_notfallrettung_sop.data.SopSubItem
import com.example.berliner_notfallrettung_sop.data.WordBox
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

@Composable
fun ArrowLeftIcon(
    tint: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier.size(24.dp)) {
        val path = Path().apply {
            moveTo(size.width * 0.6f, size.height * 0.25f)
            lineTo(size.width * 0.35f, size.height * 0.5f)
            lineTo(size.width * 0.6f, size.height * 0.75f)
        }
        drawPath(
            path = path,
            color = tint,
            style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

@Composable
fun ArrowRightIcon(
    tint: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier.size(24.dp)) {
        val path = Path().apply {
            moveTo(size.width * 0.4f, size.height * 0.25f)
            lineTo(size.width * 0.65f, size.height * 0.5f)
            lineTo(size.width * 0.4f, size.height * 0.75f)
        }
        drawPath(
            path = path,
            color = tint,
            style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PdfViewerDialog(
    subItem: SopSubItem,
    highlightQuery: String = "",
    wordsIndex: Map<Int, List<WordBox>> = emptyMap(),
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val initialPageIndex = (subItem.pageNumber - 1).coerceIn(0, 151)

    val pagerState = rememberPagerState(
        initialPage = initialPageIndex,
        pageCount = { 152 }
    )

    var currentScale by remember { mutableFloatStateOf(1f) }
    var offsetY by remember { mutableFloatStateOf(0f) }
    var inPageQuery by remember { mutableStateOf(highlightQuery) }
    var pdfFile by remember { mutableStateOf<File?>(null) }

    LaunchedEffect(highlightQuery) {
        inPageQuery = highlightQuery
    }

    LaunchedEffect(Unit) {
        withContext(Dispatchers.IO) {
            pdfFile = PdfRendererHelper.loadPdfFile(context)
        }
    }

    val swipeDownModifier = if (currentScale == 1f) {
        Modifier.pointerInput(Unit) {
            detectVerticalDragGestures(
                onDragEnd = {
                    if (offsetY > 200f) {
                        onDismiss()
                    } else {
                        offsetY = 0f
                    }
                },
                onDragCancel = {
                    offsetY = 0f
                },
                onVerticalDrag = { change, dragAmount ->
                    if (dragAmount > 0 || offsetY > 0) {
                        offsetY = (offsetY + dragAmount).coerceAtLeast(0f)
                        change.consume()
                    }
                }
            )
        }
    } else {
        Modifier
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = Color.Black.copy(alpha = (1f - (offsetY / 1000f)).coerceIn(0.2f, 1f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer(
                        translationY = offsetY,
                        alpha = (1f - (offsetY / 1200f)).coerceIn(0.1f, 1f)
                    )
                    .then(swipeDownModifier)
            ) {
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                text = "${subItem.code}: ${subItem.title}",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "Seite ${pagerState.currentPage + 1} / 152",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.LightGray
                                )
                                if (inPageQuery.isNotBlank()) {
                                    Spacer(modifier = Modifier.padding(start = 8.dp))
                                    Surface(
                                        shape = RoundedCornerShape(4.dp),
                                        color = Color(0xFFFFEB3B)
                                    ) {
                                        Text(
                                            text = "🔍 $inPageQuery",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.Black,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = onDismiss) {
                            Text(
                                text = "✕",
                                color = Color.White,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    },
                    actions = {
                        IconButton(onClick = { currentScale = (currentScale + 0.5f).coerceAtMost(5f) }) {
                            Text(text = "+", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                        }
                        IconButton(onClick = { currentScale = (currentScale - 0.5f).coerceAtLeast(1f) }) {
                            Text(text = "-", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                        }
                        IconButton(onClick = { currentScale = 1f }) {
                            Text(text = "⟲", color = Color.White, fontSize = 18.sp)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF1E1E1E))
                )

                // In-Page Search Bar Overlay
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(20.dp),
                    color = Color(0xFF2B2B2B)
                ) {
                    TextField(
                        value = inPageQuery,
                        onValueChange = { inPageQuery = it },
                        placeholder = {
                            Text(
                                text = "In dieser Seite / Dokument suchen...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.LightGray
                            )
                        },
                        leadingIcon = {
                            Text(
                                text = "🔍",
                                fontSize = 16.sp,
                                modifier = Modifier.padding(start = 8.dp)
                            )
                        },
                        trailingIcon = {
                            if (inPageQuery.isNotEmpty()) {
                                IconButton(onClick = { inPageQuery = "" }) {
                                    Text(
                                        text = "✕",
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.LightGray
                                    )
                                }
                            }
                        },
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            disabledContainerColor = Color.Transparent,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    if (pdfFile == null) {
                        CircularProgressIndicator(color = Color.White)
                    } else {
                        HorizontalPager(
                            state = pagerState,
                            userScrollEnabled = (currentScale == 1f),
                            modifier = Modifier.fillMaxSize()
                        ) { page ->
                            PdfPageViewer(
                                pdfFile = pdfFile!!,
                                pageIndex = page,
                                externalScale = if (page == pagerState.currentPage) currentScale else 1f,
                                highlightQuery = inPageQuery,
                                wordBoxes = wordsIndex[page + 1] ?: emptyList(),
                                onScaleChanged = { newScale ->
                                    if (page == pagerState.currentPage) {
                                        currentScale = newScale
                                    }
                                }
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF1E1E1E))
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = {
                            if (pagerState.currentPage > 0) {
                                coroutineScope.launch {
                                    pagerState.animateScrollToPage(pagerState.currentPage - 1)
                                }
                            }
                        },
                        enabled = pagerState.currentPage > 0
                    ) {
                        ArrowLeftIcon(
                            tint = if (pagerState.currentPage > 0) Color.White else Color.Gray
                        )
                    }

                    Text(
                        text = "Seite ${pagerState.currentPage + 1} / 152",
                        color = Color.LightGray,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )

                    IconButton(
                        onClick = {
                            if (pagerState.currentPage < 151) {
                                coroutineScope.launch {
                                    pagerState.animateScrollToPage(pagerState.currentPage + 1)
                                }
                            }
                        },
                        enabled = pagerState.currentPage < 151
                    ) {
                        ArrowRightIcon(
                            tint = if (pagerState.currentPage < 151) Color.White else Color.Gray
                        )
                    }
                }
            }
        }
    }
}
