package com.example.berliner_notfallrettung_sop.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.berliner_notfallrettung_sop.data.SopCategoryItem
import com.example.berliner_notfallrettung_sop.data.SopSubItem

@Composable
fun buildHighlightedText(
    text: String,
    query: String,
): AnnotatedString {
    if (query.isBlank()) return AnnotatedString(text)
    val builder = AnnotatedString.Builder()
    val lowerText = text.lowercase()
    val lowerQuery = query.lowercase()
    var startIndex = 0

    while (true) {
        val matchIndex = lowerText.indexOf(lowerQuery, startIndex)
        if (matchIndex == -1) {
            builder.append(text.substring(startIndex))
            break
        }
        if (matchIndex > startIndex) {
            builder.append(text.substring(startIndex, matchIndex))
        }
        val endIndex = matchIndex + query.length
        builder.pushStyle(
            SpanStyle(
                background = Color(0xFFFFEB3B), // Yellow Highlight
                color = Color(0xFF000000), // Black Text on Yellow
                fontWeight = FontWeight.Bold
            )
        )
        builder.append(text.substring(matchIndex, endIndex))
        builder.pop()
        startIndex = endIndex
    }
    return builder.toAnnotatedString()
}

@Composable
fun SearchResultItemRow(
    subItem: SopSubItem,
    category: SopCategoryItem,
    searchQuery: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        color = category.cardBackgroundColor,
        shadowElevation = 2.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = category.badgeColor,
                modifier = Modifier.padding(end = 12.dp)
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
                    text = category.title.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = category.badgeColor
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = buildHighlightedText(subItem.title, searchQuery),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF111827)
                )
                if (subItem.description.isNotBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = buildHighlightedText(subItem.description, searchQuery),
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF4B5563)
                    )
                }
            }

            Text(
                text = "📄 S.${subItem.pageNumber}",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = category.badgeColor,
                modifier = Modifier.padding(start = 8.dp)
            )
        }
    }
}
