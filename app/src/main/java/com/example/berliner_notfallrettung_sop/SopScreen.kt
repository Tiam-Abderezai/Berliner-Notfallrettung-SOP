package com.example.berliner_notfallrettung_sop

import android.content.Context
import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateCentroidSize
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.berliner_notfallrettung_sop.ui.theme.BerlinerNotfallrettungSOPTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

data class SopSubItem(
    val code: String,
    val title: String,
    val description: String = "",
    val pageNumber: Int = 1,
)

data class SopCategoryItem(
    val id: String,
    val title: String,
    val prefix: String,
    val badgeColor: Color,
    val backgroundColor: Color,
    val subItems: List<SopSubItem>,
)

@Composable
fun SopScreen(
    modifier: Modifier = Modifier,
) {
    var activeSubItem by remember { mutableStateOf<SopSubItem?>(null) }

    val categories = remember {
        listOf(
            SopCategoryItem(
                id = "U",
                title = "Untersuchung und Beurteilung",
                prefix = "SOP U",
                badgeColor = Color(0xFF0288D1),
                backgroundColor = Color(0xFFE1F5FE),
                subItems = listOf(
                    SopSubItem("U 01", "Einsatzablauf", "Scene / Impression, cABCDE-Schema, 10/10, Zweituntersuchung", 10),
                    SopSubItem("U 02", "cABCDE-Schema", "Systematische Erfassung lebensbedrohlicher Zustände", 11),
                    SopSubItem("U 03", "Grundsätze Untersuchung & Beurteilung", "Standardisierte Erst- und Zweitbeurteilung im Rettungsdienst", 12)
                )
            ),
            SopCategoryItem(
                id = "V",
                title = "Versorgung (Behandlung & Notfälle)",
                prefix = "SOP V",
                badgeColor = Color(0xFFD32F2F),
                backgroundColor = Color(0xFFFFEBEE),
                subItems = listOf(
                    SopSubItem("V 01", "ALS Erwachsene", "Reanimation Erwachsene nach ERC-Guidelines", 14),
                    SopSubItem("V 02", "ALS Kinder", "Pädiatrische Reanimation & Algorithmen", 17),
                    SopSubItem("V 08", "Gefährdeter Atemweg", "AB-Probleme, Atemwegsmanagement", 28),
                    SopSubItem("V 09", "Obstruktive Atemnot", "Asthma bronchiale & COPD-Exazerbation", 30),
                    SopSubItem("V 12", "Anaphylaxie", "Allergischer Schock & Adrenalingabe i.m.", 36),
                    SopSubItem("V 13", "Akutes Koronarsyndrom (ACS)", "12-Kanal EKG, ASS, Heparin & Nitraspray", 38),
                    SopSubItem("V 21", "Schlaganfall", "FAST-Schema, BZ-Kontrolle & Stroke-Unit Voranmeldung", 54),
                    SopSubItem("V 26", "Schwerstverletztenversorgung", "Polytrauma & cABCDE Notfalltherapie", 64),
                    SopSubItem("V 30", "Starke Schmerzen", "Analgesie mit Esketamin / Morphin / Fentanyl", 72),
                    SopSubItem("V 35", "Intoxikation / Ingestion", "Giftnotruf & Antidote", 82),
                    SopSubItem("V 40", "Grundsätze Kindernotfall", "Beurteilung & Dosierungen im Kindesalter", 148)
                )
            ),
            SopCategoryItem(
                id = "T",
                title = "Transport",
                prefix = "SOP T",
                badgeColor = Color(0xFFF57C00),
                backgroundColor = Color(0xFFFFF3E0),
                subItems = listOf(
                    SopSubItem("T 01", "Transportentscheidung", "Kriterien für Notfall- vs. Standardtransport", 94),
                    SopSubItem("T 02", "Auswahl Transportziel", "Klinikauswahl & Bettennachweis", 95),
                    SopSubItem("T 03", "Schockraumkriterien Trauma", "Indikationskriterien für Traumazentrum", 96),
                    SopSubItem("T 04", "Schockraumkriterien Non-Trauma", "Kardiale, neurologische & internistische Notaufnahme", 97),
                    SopSubItem("T 05", "Ambulante Versorgung", "Voraussetzungen für Verbleib an der Einsatzstelle", 98),
                    SopSubItem("T 06", "Transportverweigerung", "Aufklärung, Einwilligungsfähigkeit & Dokumentation", 99),
                    SopSubItem("T 07", "Abweisung von Rettungsmitteln", "Verfahrensanweisung bei Abweisung", 100),
                    SopSubItem("T 08", "Besonderheiten Transport", "Sonderrechte, Infektionstransport & Begleitpersonen", 101),
                    SopSubItem("T 09", "Übergabeschema SBAR", "Strukturierte Patientenübergabe im Krankenhaus", 102)
                )
            ),
            SopCategoryItem(
                id = "E",
                title = "Einsatztaktik",
                prefix = "SOP E",
                badgeColor = Color(0xFF388E3C),
                backgroundColor = Color(0xFFE8F5E9),
                subItems = listOf(
                    SopSubItem("E 01", "Checkliste Ersteintreffend bei MANV", "Erstmeldung, Raumstruktur & Führung", 104),
                    SopSubItem("E 02", "Checkliste Vorsichtung MANV", "mSTaRT-Schema & Kennzeichnung", 105),
                    SopSubItem("E 03", "Debriefing", "Einsatznachbesprechung im Team", 106),
                    SopSubItem("E 04", "Psychosoziale Notfallversorgung (PSNV)", "Betreuung Angehörige & Einsatzkräfte", 107),
                    SopSubItem("E 05", "Gewalt & Kindeswohlgefährdung", "Handlungsschema bei Verdacht auf Misshandlung", 108),
                    SopSubItem("E 06", "Umgang mit Leichen", "Todesfeststellung & Kriminalpolizei", 110)
                )
            ),
            SopCategoryItem(
                id = "A",
                title = "Arbeitstechniken",
                prefix = "SOP A",
                badgeColor = Color(0xFF7B1FA2),
                backgroundColor = Color(0xFFF3E5F5),
                subItems = listOf(
                    SopSubItem("A 01", "Supraglottischer Atemweg SGA i-gel®", "Indikation & Platzierung der i-gel Maske", 112),
                    SopSubItem("A 04", "Endotracheale Intubation", "Narkosevorbereitung & Atemwegssicherung", 115),
                    SopSubItem("A 09", "Thoraxentlastungspunktion", "Entlastung Spannungspneumothorax (Moni-Linie)", 120),
                    SopSubItem("A 18", "12-Kanal-EKG", "Kabelanlage & Ableitungen", 129),
                    SopSubItem("A 21", "Intravenöser Zugang", "Peripher-venöser Zugang (i.v.)", 132),
                    SopSubItem("A 22", "Intraossärer Zugang EZ-IO®", "Punktionsorte Tibia & Humeruskopf", 133)
                )
            ),
            SopCategoryItem(
                id = "G",
                title = "Grundsätze",
                prefix = "SOP G",
                badgeColor = Color(0xFF455A64),
                backgroundColor = Color(0xFFECEFF1),
                subItems = listOf(
                    SopSubItem("G 01", "Rahmenbedingungen SOP", "Rechtliche Grundlagen & Algorithmenbindung", 140),
                    SopSubItem("G 02", "Maßnahmen & Qualifikationsniveaus", "RettSan, RettAss, NotSan & Notarzt Kompetenzen", 141),
                    SopSubItem("G 03", "Medizinisch Verantwortliche Einsatzkraft", "MVE-Rolle & Führungsfunktion", 142),
                    SopSubItem("G 04", "Einbeziehung Notarztmittel", "Nachforderungskriterien für Notarzt / NEF / RTH", 143),
                    SopSubItem("G 06", "Patientendokumentation", "Mindestanforderungen DIVI-Protokoll", 145),
                    SopSubItem("G 07", "Einwilligungsfähigkeit", "Rechtliche Prüfung der Einsichts- und Urteilsfähigkeit", 146)
                )
            )
        )
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        items(categories, key = { it.id }) { category ->
            ExpandableCategoryCard(
                category = category,
                onSubItemClick = { subItem -> activeSubItem = subItem }
            )
        }
    }

    activeSubItem?.let { subItem ->
        PdfViewerDialog(
            subItem = subItem,
            onDismiss = { activeSubItem = null }
        )
    }
}

@Composable
fun ExpandableCategoryCard(
    category: SopCategoryItem,
    onSubItemClick: (SopSubItem) -> Unit,
    modifier: Modifier = Modifier,
    initiallyExpanded: Boolean = false,
) {
    var expanded by remember { mutableStateOf(initiallyExpanded) }

    val rotationState by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        label = "ArrowRotation"
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable { expanded = !expanded }
            .animateContentSize(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessLow
                )
            ),
        shape = RoundedCornerShape(14.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = category.badgeColor,
                        modifier = Modifier.padding(end = 12.dp)
                    ) {
                        Text(
                            text = category.prefix,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }

                    Column {
                        Text(
                            text = category.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "${category.subItems.size} SOPs",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Text(
                    text = "▼",
                    fontSize = 14.sp,
                    modifier = Modifier
                        .padding(start = 8.dp)
                        .rotate(rotationState),
                    color = category.badgeColor
                )
            }

            if (expanded) {
                HorizontalDivider(
                    color = MaterialTheme.colorScheme.outlineVariant,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth(0.92f)
                        .align(Alignment.CenterHorizontally)
                        .padding(vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    category.subItems.forEach { subItem ->
                        SopSubItemRow(
                            subItem = subItem,
                            accentColor = category.badgeColor,
                            bgColor = category.backgroundColor,
                            onClick = { onSubItemClick(subItem) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SopSubItemRow(
    subItem: SopSubItem,
    accentColor: Color,
    bgColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(10.dp),
        color = bgColor
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = accentColor,
                modifier = Modifier.padding(end = 10.dp)
            ) {
                Text(
                    text = subItem.code,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = subItem.title,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (subItem.description.isNotBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = subItem.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Text(
                text = "📄",
                fontSize = 16.sp,
                modifier = Modifier.padding(start = 6.dp)
            )
        }
    }
}

private fun loadPdfFile(context: Context): File? {
    val file = File(context.cacheDir, "sop_2026.pdf")
    if (file.exists() && (file.length() > 0)) return file
    return try {
        val assetStream = try {
            context.assets.open("Medizinische_Handlungsanweisungen_Berliner_Notfallrettung_2026.pdf")
        } catch (_: Exception) {
            context.classLoader.getResourceAsStream("Medizinische_Handlungsanweisungen_Berliner_Notfallrettung_2026.pdf")
        }
        if (assetStream == null) return null
        assetStream.use { input ->
            FileOutputStream(file).use { output ->
                input.copyTo(output)
            }
        }
        file
    } catch (_: Exception) {
        null
    }
}

private fun renderPdfPage(pdfFile: File, pageIndex: Int, densityMultiplier: Float = 3.0f): Bitmap? {
    return try {
        val descriptor = ParcelFileDescriptor.open(pdfFile, ParcelFileDescriptor.MODE_READ_ONLY)
        val renderer = PdfRenderer(descriptor)
        if ((pageIndex < 0) || (pageIndex >= renderer.pageCount)) {
            renderer.close()
            descriptor.close()
            return null
        }
        val page = renderer.openPage(pageIndex)
        val width = (page.width * densityMultiplier).toInt()
        val height = (page.height * densityMultiplier).toInt()
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        bitmap.eraseColor(android.graphics.Color.WHITE)
        page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
        page.close()
        renderer.close()
        descriptor.close()
        bitmap
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}

suspend fun PointerInputScope.detectPinchZoomOnly(
    onZoom: (zoomChange: Float) -> Unit,
) {
    awaitEachGesture {
        var zoom = 1f
        var pastTouchSlop = false
        val touchSlop = viewConfiguration.touchSlop

        awaitFirstDown(requireUnconsumed = false)
        do {
            val event = awaitPointerEvent()
            val canceled = event.changes.any { it.isConsumed }
            if (!canceled) {
                val zoomChange = event.calculateZoom()
                if (!pastTouchSlop) {
                    zoom *= zoomChange
                    val centroidSize = event.calculateCentroidSize()
                    val zoomMotion = kotlin.math.abs(1f - zoom) * centroidSize
                    if (zoomMotion > touchSlop) {
                        pastTouchSlop = true
                    }
                }
                if (pastTouchSlop && (zoomChange != 1f)) {
                    onZoom(zoomChange)
                    event.changes.forEach { it.consume() }
                }
            }
        } while (!canceled && event.changes.any { it.pressed })
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PdfViewerDialog(
    subItem: SopSubItem,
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
    var pdfFile by remember { mutableStateOf<File?>(null) }

    LaunchedEffect(Unit) {
        withContext(Dispatchers.IO) {
            pdfFile = loadPdfFile(context)
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = Color.Black
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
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
                            Text(
                                text = "Seite ${pagerState.currentPage + 1} / 152",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.LightGray
                            )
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
                    TextButton(
                        onClick = {
                            if (pagerState.currentPage > 0) {
                                coroutineScope.launch {
                                    pagerState.animateScrollToPage(pagerState.currentPage - 1)
                                }
                            }
                        },
                        enabled = pagerState.currentPage > 0
                    ) {
                        Text(
                            text = "◄",
                            color = if (pagerState.currentPage > 0) Color.White else Color.Gray
                        )
                    }

                    Text(
                        text = "",
                        color = Color.LightGray,
                        style = MaterialTheme.typography.labelSmall
                    )

                    TextButton(
                        onClick = {
                            if (pagerState.currentPage < 151) {
                                coroutineScope.launch {
                                    pagerState.animateScrollToPage(pagerState.currentPage + 1)
                                }
                            }
                        },
                        enabled = pagerState.currentPage < 151
                    ) {
                        Text(
                            text = "►",
                            color = if (pagerState.currentPage < 151) Color.White else Color.Gray
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PdfPageViewer(
    pdfFile: File,
    pageIndex: Int,
    externalScale: Float,
    onScaleChanged: (Float) -> Unit,
) {
    var bitmap by remember { mutableStateOf<Bitmap?>(null) }
    var isLoading by remember { mutableStateOf(true) }

    val scaleAnimatable = remember { Animatable(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }
    var containerSize by remember { mutableStateOf(IntSize.Zero) }

    val coroutineScope = rememberCoroutineScope()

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
            bitmap = renderPdfPage(pdfFile, pageIndex, densityMultiplier = 3.0f)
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
            Image(
                bitmap = b.asImageBitmap(),
                contentDescription = "PDF Seite ${pageIndex + 1}",
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer(
                        scaleX = currentScale,
                        scaleY = currentScale,
                        translationX = offset.x,
                        translationY = offset.y
                    )
            )
        } ?: Text("PDF konnte nicht geladen werden.", color = Color.White)
    }
}

@Preview(showBackground = true, name = "SOP Categories Collapsed")
@Composable
fun SopScreenPreview() {
    BerlinerNotfallrettungSOPTheme {
        SopScreen()
    }
}

@Preview(showBackground = true, name = "Transport Category Expanded")
@Composable
fun SopTransportExpandedPreview() {
    BerlinerNotfallrettungSOPTheme {
        Surface(modifier = Modifier.padding(16.dp)) {
            ExpandableCategoryCard(
                category = SopCategoryItem(
                    id = "T",
                    title = "Transport",
                    prefix = "SOP T",
                    badgeColor = Color(0xFFF57C00),
                    backgroundColor = Color(0xFFFFF3E0),
                    subItems = listOf(
                        SopSubItem("T 01", "Transportentscheidung", "Kriterien für Notfall- vs. Standardtransport", 94),
                        SopSubItem("T 02", "Auswahl Transportziel", "Klinikauswahl & Bettennachweis", 95),
                        SopSubItem("T 03", "Schockraumkriterien Trauma", "Indikationskriterien für Traumazentrum", 96),
                        SopSubItem("T 04", "Schockraumkriterien Non-Trauma", "Kardiale, neurologische & internistische Notaufnahme", 97),
                        SopSubItem("T 05", "Ambulante Versorgung", "Voraussetzungen für Verbleib an der Einsatzstelle", 98)
                    )
                ),
                onSubItemClick = {},
                initiallyExpanded = true
            )
        }
    }
}
