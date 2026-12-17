package com.example.capacenotes.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.capacenotes.data.local.entity.CategoryEntity
import com.example.capacenotes.data.local.entity.NoteEntity
import com.example.capacenotes.ui.util.CategoryVisuals
import com.example.capacenotes.ui.util.DateFormatter

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun NoteCard(
    note: NoteEntity,
    categories: List<CategoryEntity>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onLongClick: (() -> Unit)? = null,
    highlightQuery: String = "",
    compactGridLayout: Boolean = true
) {
    val colorKey = CategoryVisuals.colorKeyForCategory(note.category, categories)
    val cardColor = CategoryVisuals.cardBackgroundColor(colorKey)
    val accentColor = CategoryVisuals.iconTintColor(colorKey)
    val titleColor = CategoryVisuals.cardPrimaryTextColor()
    val mutedColor = CategoryVisuals.cardMutedTextColor()
    val pillBackground = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f)
    val pillText = MaterialTheme.colorScheme.onSurface
    val highlightBackground = MaterialTheme.colorScheme.surface
    val highlightText = MaterialTheme.colorScheme.onPrimaryContainer

    val displayTitle = note.title.ifBlank { "Untitled Note" }
    val displayContent = note.content.ifBlank { "No additional text" }

    val cardShape = RoundedCornerShape(20.dp)

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(cardShape)
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            ),
        shape = cardShape,
        color = cardColor,
        border = BorderStroke(
            width = 1.dp,
            color = accentColor.copy(alpha = 0.16f)
        ),
        tonalElevation = 0.dp,
        shadowElevation = 1.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(if (compactGridLayout) 12.dp else 10.dp)
        ) {
            if (compactGridLayout) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = buildHighlightedText(
                            text = displayTitle,
                            query = highlightQuery,
                            highlightBackground = highlightBackground,
                            highlightText = highlightText
                        ),
                        style = MaterialTheme.typography.titleMedium,
                        color = titleColor,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = buildHighlightedText(
                            text = displayContent,
                            query = highlightQuery,
                            highlightBackground = highlightBackground,
                            highlightText = highlightText
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = mutedColor,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CategoryPill(
                        category = note.category,
                        dotColor = accentColor,
                        backgroundColor = pillBackground,
                        textColor = pillText
                    )
                    Text(
                        text = DateFormatter.formatShortDate(note.updatedAt),
                        style = MaterialTheme.typography.bodySmall,
                        color = mutedColor,
                        maxLines = 1
                    )
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Text(
                        text = buildHighlightedText(
                            text = displayTitle,
                            query = highlightQuery,
                            highlightBackground = highlightBackground,
                            highlightText = highlightText
                        ),
                        style = MaterialTheme.typography.titleMedium,
                        color = titleColor,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 8.dp)
                    )
                    Text(
                        text = DateFormatter.formatShortDate(note.updatedAt),
                        style = MaterialTheme.typography.bodySmall,
                        color = mutedColor,
                        maxLines = 1
                    )
                }

                Text(
                    text = buildHighlightedText(
                        text = displayContent,
                        query = highlightQuery,
                        highlightBackground = highlightBackground,
                        highlightText = highlightText
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = mutedColor,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )

                CategoryPill(
                    category = note.category,
                    dotColor = accentColor,
                    backgroundColor = pillBackground,
                    textColor = pillText
                )
            }
        }
    }
}

@Composable
private fun CategoryPill(
    category: String,
    dotColor: Color,
    backgroundColor: Color,
    textColor: Color
) {
    Surface(
        shape = CircleShape,
        color = backgroundColor
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .background(dotColor, CircleShape)
            )
            Text(
                text = category,
                style = MaterialTheme.typography.labelMedium,
                color = textColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

fun buildHighlightedText(
    text: String,
    query: String,
    highlightBackground: Color,
    highlightText: Color
): AnnotatedString {
    val trimmed = query.trim()
    if (trimmed.isEmpty()) return AnnotatedString(text)

    return buildAnnotatedString {
        append(text)
        val lowerText = text.lowercase()
        val lowerQuery = trimmed.lowercase()
        var startIndex = 0

        while (startIndex < lowerText.length) {
            val matchIndex = lowerText.indexOf(lowerQuery, startIndex)
            if (matchIndex == -1) break
            addStyle(
                style = SpanStyle(
                    background = highlightBackground,
                    color = highlightText,
                    fontWeight = FontWeight.SemiBold
                ),
                start = matchIndex,
                end = matchIndex + lowerQuery.length
            )
            startIndex = matchIndex + lowerQuery.length
        }
    }
}
