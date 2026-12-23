package com.example.ui.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.*
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DocumentEntity
import com.example.data.FluxDocumentRepository
import com.example.ui.theme.EditorialSerifFamily

// The identity: a reading room. Library green, one highlighter, documents that are books.
object Brand {
    val Green = Color(0xFF17523E)
    val Ivory = Color(0xFFF3F1E4)
    val Highlight = Color(0xFFFFD23F)
    val Cloth = listOf(0xFF7A2E2E, 0xFF1F3A5F, 0xFF3F5B2A, 0xFF8A5A14, 0xFF4B2E5A, 0xFF14535A).map { Color(it) }
}

fun displayTitle(raw: String) = raw.replace('_', ' ').replace('-', ' ').trim()
    .replaceFirstChar { it.uppercase() }

/** A screen title struck through its lower third with highlighter. */
@Composable
fun HighlightTitle(text: String) {
    Text(
        text,
        fontFamily = EditorialSerifFamily,
        fontSize = 46.sp,
        color = MaterialTheme.colorScheme.onBackground,
        modifier = Modifier.drawBehind {
            drawRoundRect(
                Brand.Highlight.copy(alpha = 0.5f),
                topLeft = Offset(-4.dp.toPx(), size.height * 0.57f),
                size = Size(size.width + 12.dp.toPx(), size.height * 0.27f),
                cornerRadius = CornerRadius(3.dp.toPx()),
            )
        },
    )
}

@Composable
fun BookCover(doc: DocumentEntity, repository: FluxDocumentRepository, modifier: Modifier) {
    val bitmap by produceState<android.graphics.Bitmap?>(null, doc.id) {
        value = repository.renderCoverThumbnail(doc)
    }
    val cloth = Brand.Cloth[(doc.title.hashCode() and 0x7fffffff) % Brand.Cloth.size]
    val shape = RoundedCornerShape(topStart = 3.dp, bottomStart = 3.dp, topEnd = 9.dp, bottomEnd = 9.dp)
    Box(
        modifier
            .aspectRatio(0.70f)
            .shadow(10.dp, shape)
            .clip(shape)
            .background(cloth)
            .drawWithContent {
                drawContent()
                // spine shading and crease make the page read as a bound book
                val spine = size.width * 0.09f
                drawRect(
                    Brush.horizontalGradient(listOf(Color.Black.copy(alpha = 0.32f), Color.Transparent), endX = spine),
                    size = Size(spine, size.height),
                )
                drawRect(Color.White.copy(alpha = 0.28f), Offset(spine, 0f), Size(1.dp.toPx(), size.height))
                if (doc.lastPageIndex > 0) {
                    val h = 4.dp.toPx()
                    drawRect(Brand.Highlight, Offset(0f, size.height - h), Size(size.width * doc.progressFraction.coerceIn(0f, 1f), h))
                }
                if (doc.isPinned) {
                    val w = size.width * 0.13f
                    val x = size.width - w * 1.8f
                    val tail = Path().apply {
                        moveTo(x, 0f); lineTo(x + w, 0f); lineTo(x + w, w * 2.2f)
                        lineTo(x + w / 2f, w * 1.7f); lineTo(x, w * 2.2f); close()
                    }
                    drawPath(tail, Brand.Highlight)
                }
            },
    ) {
        val page = bitmap
        if (page != null) {
            Image(page.asImageBitmap(), null, Modifier.fillMaxSize(), Alignment.TopCenter, ContentScale.Crop)
        } else {
            Column(Modifier.padding(start = 14.dp, top = 14.dp, end = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(Modifier.width(22.dp).height(3.dp).background(Brand.Highlight))
                Text(
                    displayTitle(doc.title),
                    fontFamily = EditorialSerifFamily,
                    fontSize = 13.sp,
                    lineHeight = 16.sp,
                    color = Brand.Ivory,
                    maxLines = 4,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
