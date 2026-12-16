package com.example.berliner_notfallrettung_sop.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.berliner_notfallrettung_sop.data.PdfIndexRepository
import com.example.berliner_notfallrettung_sop.data.PdfPageText
import com.example.berliner_notfallrettung_sop.data.SopRepository
import com.example.berliner_notfallrettung_sop.data.SopSearchResult
import com.example.berliner_notfallrettung_sop.data.SopSubItem
import com.example.berliner_notfallrettung_sop.data.WordBox
import com.example.berliner_notfallrettung_sop.ui.components.ExpandableCategoryCard
import com.example.berliner_notfallrettung_sop.ui.components.SearchResultItemRow
import com.example.berliner_notfallrettung_sop.ui.pdf.PdfViewerDialog
import com.example.berliner_notfallrettung_sop.ui.theme.BerlinerNotfallrettungSOPTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun SopScreen(
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var activeSubItem by remember { mutableStateOf<SopSubItem?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var activeHighlightQuery by remember { mutableStateOf("") }
    var pdfTextIndex by remember { mutableStateOf<List<PdfPageText>>(emptyList()) }
    var pdfWordsIndex by remember { mutableStateOf<Map<Int, List<WordBox>>>(emptyMap()) }

    LaunchedEffect(Unit) {
        withContext(Dispatchers.IO) {
            pdfTextIndex = PdfIndexRepository.loadPdfTextIndex(context)
            pdfWordsIndex = PdfIndexRepository.loadPdfWordsIndex(context)
        }
    }

    val categories = remember { SopRepository.getCategories() }

    val searchResults = remember(searchQuery, categories, pdfTextIndex) {
        if (searchQuery.isBlank()) emptyList()
        else {
            val q = searchQuery.trim().lowercase()
            val resultList = mutableListOf<SopSearchResult>()
            val matchedPages = mutableSetOf<Int>()

            categories.forEach { category ->
                category.subItems.forEach { sub ->
                    if (sub.code.lowercase().contains(q) ||
                        sub.title.lowercase().contains(q) ||
                        sub.description.lowercase().contains(q) ||
                        category.title.lowercase().contains(q)
                    ) {
                        resultList.add(SopSearchResult(subItem = sub, category = category, snippet = sub.description))
                        matchedPages.add(sub.pageNumber)
                    }
                }
            }

            pdfTextIndex.forEach { pageText ->
                if (pageText.text.lowercase().contains(q) && !matchedPages.contains(pageText.page)) {
                    val associatedCategory = categories.firstOrNull { cat ->
                        cat.subItems.any { it.pageNumber == pageText.page }
                    } ?: categories.first()

                    val associatedSubItem = associatedCategory.subItems.firstOrNull {
                        it.pageNumber == pageText.page
                    } ?: SopSubItem(
                        code = "S.${pageText.page}",
                        title = "Handbuch Seite ${pageText.page}",
                        description = PdfIndexRepository.extractSnippet(pageText.text, searchQuery),
                        pageNumber = pageText.page
                    )

                    val snippetText = PdfIndexRepository.extractSnippet(pageText.text, searchQuery)
                    resultList.add(
                        SopSearchResult(
                            subItem = associatedSubItem.copy(description = snippetText),
                            category = associatedCategory,
                            snippet = snippetText
                        )
                    )
                    matchedPages.add(pageText.page)
                }
            }

            resultList
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFE5E7EB)) // Normal Neutral Grey App Background
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                if (searchQuery.isNotBlank()) {
                    if (searchResults.isEmpty()) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Keine SOPs für „$searchQuery“ gefunden.",
                                style = MaterialTheme.typography.bodyLarge,
                                color = Color.Gray
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(searchResults, key = { "${it.category.id}_${it.subItem.code}_${it.subItem.pageNumber}" }) { res ->
                                SearchResultItemRow(
                                    subItem = res.subItem,
                                    category = res.category,
                                    searchQuery = searchQuery,
                                    onClick = {
                                        activeSubItem = res.subItem
                                        activeHighlightQuery = searchQuery
                                    }
                                )
                            }
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(categories, key = { it.id }) { category ->
                            ExpandableCategoryCard(
                                category = category,
                                onSubItemClick = { subItem ->
                                    activeSubItem = subItem
                                    activeHighlightQuery = searchQuery
                                }
                            )
                        }
                    }
                }
            }

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(12.dp),
                shape = RoundedCornerShape(28.dp),
                color = Color.White, // White Search Bar Surface
                shadowElevation = 8.dp
            ) {
                TextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = {
                        Text(
                            text = "SOPs & Handbuch durchsuchen...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.Gray
                        )
                    },
                    leadingIcon = {
                        Text(
                            text = "🔍",
                            fontSize = 18.sp,
                            modifier = Modifier.padding(start = 8.dp)
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = {
                                searchQuery = ""
                                activeHighlightQuery = ""
                            }) {
                                Text(
                                    text = "✕",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.Gray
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
                        focusedTextColor = Color(0xFF111827),
                        unfocusedTextColor = Color(0xFF111827)
                    ),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }

    activeSubItem?.let { subItem ->
        PdfViewerDialog(
            subItem = subItem,
            highlightQuery = activeHighlightQuery,
            wordsIndex = pdfWordsIndex,
            onDismiss = { activeSubItem = null }
        )
    }
}

@Preview(showBackground = true, name = "SOP Categories Light Theme")
@Composable
fun SopScreenPreview() {
    BerlinerNotfallrettungSOPTheme {
        SopScreen()
    }
}
