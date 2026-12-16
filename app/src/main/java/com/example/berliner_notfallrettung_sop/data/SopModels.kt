package com.example.berliner_notfallrettung_sop.data

import androidx.compose.ui.graphics.Color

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
    val cardBackgroundColor: Color,
    val subItemBackgroundColor: Color,
    val subItems: List<SopSubItem>,
)

data class SopSearchResult(
    val subItem: SopSubItem,
    val category: SopCategoryItem,
    val snippet: String = "",
)

data class PdfPageText(
    val page: Int,
    val text: String,
)

data class WordBox(
    val word: String,
    val x: Float,
    val y: Float,
    val w: Float,
    val h: Float,
)
