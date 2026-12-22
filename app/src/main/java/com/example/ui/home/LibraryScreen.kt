package com.example.ui.home

import android.graphics.Bitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.automirrored.filled.ViewList
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Label
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.DocumentEntity
import com.example.data.FluxDocumentRepository
import com.example.ui.theme.TechnicalMonoFamily
import com.example.viewmodel.LibraryFilter
import com.example.viewmodel.LibrarySort
import com.example.viewmodel.LibraryUiState
import java.text.DecimalFormat
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import com.example.ui.theme.EditorialSerifFamily
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalFoundationApi::class, androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun LibraryScreen(
    uiState: LibraryUiState,
    isGridView: Boolean,
    repository: FluxDocumentRepository,
    onOpenDocument: (Long) -> Unit,
    onImportPdfClick: () -> Unit,
    onGenerateStressPdf: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onFilterChange: (LibraryFilter) -> Unit,
    onTagSelect: (String?) -> Unit,
    onSortChange: (LibrarySort) -> Unit,
    onToggleGridView: (Boolean) -> Unit,
    onTogglePin: (DocumentEntity) -> Unit,
    onSetCollectionTag: (Long, String) -> Unit,
    onDeleteDocument: (DocumentEntity) -> Unit,
    onBenchmarkDocument: (DocumentEntity) -> Unit,
    modifier: Modifier = Modifier,
) {
    var menuFor by remember { mutableStateOf<DocumentEntity?>(null) }
    var tagFor by remember { mutableStateOf<DocumentEntity?>(null) }
    var deleting by remember { mutableStateOf<DocumentEntity?>(null) }
    var sortOpen by remember { mutableStateOf(false) }
    val serif = EditorialSerifFamily
    val muted = MaterialTheme.colorScheme.onSurfaceVariant

    LazyVerticalGrid(
        columns = GridCells.Adaptive(if (isGridView) 104.dp else 320.dp),
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 24.dp, end = 24.dp, top = 24.dp, bottom = 112.dp),
        horizontalArrangement = Arrangement.spacedBy(20.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text("Library", fontFamily = serif, fontSize = 44.sp, color = MaterialTheme.colorScheme.onBackground)
                OutlinedTextField(
                    value = uiState.searchQuery,
                    onValueChange = onSearchQueryChange,
                    placeholder = { Text("Search titles and authors") },
                    singleLine = true,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(
                    Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    LibraryFilter.entries.forEach {
                        FilterChip(uiState.activeFilter == it, { onFilterChange(it) }, { Text(it.label) })
                    }
                    uiState.availableTags.forEach { tag ->
                        val on = uiState.activeTag == tag
                        FilterChip(on, { onTagSelect(if (on) null else tag) }, { Text(tag) })
                    }
                    Box {
                        TextButton({ sortOpen = true }) { Text("Sort: ${uiState.sortOrder.label}") }
                        DropdownMenu(sortOpen, { sortOpen = false }) {
                            LibrarySort.entries.forEach {
                                DropdownMenuItem({ Text(it.label) }, { sortOpen = false; onSortChange(it) })
                            }
                        }
                    }
                    TextButton({ onToggleGridView(!isGridView) }) { Text(if (isGridView) "List" else "Covers") }
                }
                if (uiState.isImporting) LinearProgressIndicator(Modifier.fillMaxWidth())
            }
        }

        val current = uiState.continueReadingDoc
        if (current != null && uiState.searchQuery.isBlank()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer)
                        .clickable { onOpenDocument(current.id) }
                        .padding(20.dp),
                    horizontalArrangement = Arrangement.spacedBy(20.dp),
                ) {
                    Cover(current, repository, Modifier.width(96.dp))
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        val ink = MaterialTheme.colorScheme.onPrimaryContainer
                        Text(current.title, fontFamily = serif, fontSize = 22.sp, color = ink, maxLines = 3, overflow = TextOverflow.Ellipsis)
                        Text("Page ${current.lastPageIndex + 1} of ${current.pageCount}", color = ink)
                        LinearProgressIndicator(progress = { current.progressFraction }, modifier = Modifier.fillMaxWidth())
                    }
                }
            }
        }

        if (uiState.filteredDocuments.isEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Column(Modifier.padding(top = 48.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(if (uiState.documents.isEmpty()) "Your shelf is empty" else "Nothing matches", fontFamily = serif, fontSize = 24.sp)
                    Text(if (uiState.documents.isEmpty()) "Add a PDF to start reading." else "Try another search or filter.", color = muted)
                    if (uiState.documents.isEmpty()) TextButton(onImportPdfClick) { Text("Add a PDF") }
                }
            }
        }

        items(uiState.filteredDocuments, key = { it.id }) { doc ->
            val press = Modifier.combinedClickable(
                onClick = { onOpenDocument(doc.id) },
                onLongClick = { menuFor = doc },
            )
            Box {
                val details = @Composable {
                    Text(doc.title, fontFamily = serif, fontSize = 15.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    Text(
                        if (doc.isPinned) "Pinned" else "${doc.pageCount} pages, ${formatFileSize(doc.fileSizeBytes)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = muted,
                    )
                }
                if (isGridView) {
                    Column(press, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Cover(doc, repository, Modifier.fillMaxWidth())
                        details()
                    }
                } else {
                    Row(press.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        Cover(doc, repository, Modifier.width(56.dp))
                        Column { details() }
                    }
                }
                DropdownMenu(menuFor?.id == doc.id, { menuFor = null }) {
                    DropdownMenuItem({ Text(if (doc.isPinned) "Unpin" else "Pin") }, { menuFor = null; onTogglePin(doc) })
                    DropdownMenuItem({ Text("Set collection") }, { menuFor = null; tagFor = doc })
                    DropdownMenuItem({ Text("Delete from library") }, { menuFor = null; deleting = doc })
                }
            }
        }
    }

    deleting?.let { doc ->
        AlertDialog(
            onDismissRequest = { deleting = null },
            title = { Text("Delete from library?") },
            text = { Text("“${doc.title}” and its notes and bookmarks will be removed from FluxPDF.") },
            confirmButton = { TextButton({ onDeleteDocument(doc); deleting = null }) { Text("Delete") } },
            dismissButton = { TextButton({ deleting = null }) { Text("Cancel") } },
        )
    }

    tagFor?.let { doc ->
        var tag by remember(doc.id) { mutableStateOf(doc.collectionTag) }
        AlertDialog(
            onDismissRequest = { tagFor = null },
            title = { Text("Collection") },
            text = { OutlinedTextField(tag, { tag = it }, singleLine = true) },
            confirmButton = { TextButton({ onSetCollectionTag(doc.id, tag.trim()); tagFor = null }) { Text("Save") } },
            dismissButton = { TextButton({ tagFor = null }) { Text("Cancel") } },
        )
    }
}

@Composable
private fun Cover(doc: DocumentEntity, repository: FluxDocumentRepository, modifier: Modifier) {
    val bitmap by produceState<android.graphics.Bitmap?>(null, doc.id) {
        value = repository.renderCoverThumbnail(doc)
    }
    val ribbon = androidx.compose.ui.graphics.Color(0xFFF2B33D)
    Box(
        modifier
            .aspectRatio(0.72f)
            .shadow(8.dp, RoundedCornerShape(6.dp))
            .clip(RoundedCornerShape(6.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .drawWithContent {
                drawContent()
                if (doc.progressFraction > 0f && doc.lastPageIndex > 0) {
                    val h = 4.dp.toPx()
                    drawRect(ribbon, Offset(0f, size.height - h), Size(size.width * doc.progressFraction.coerceIn(0f, 1f), h))
                }
                if (doc.isPinned) {
                    val w = size.width * 0.14f
                    val x = size.width - w * 1.8f
                    val tail = Path().apply {
                        moveTo(x, 0f); lineTo(x + w, 0f); lineTo(x + w, w * 2.2f)
                        lineTo(x + w / 2f, w * 1.7f); lineTo(x, w * 2.2f); close()
                    }
                    drawPath(tail, ribbon)
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        val page = bitmap
        if (page != null) {
            Image(page.asImageBitmap(), null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        } else {
            Text(doc.title.take(1).uppercase(), fontFamily = EditorialSerifFamily, fontSize = 28.sp)
        }
    }
}

fun formatFileSize(bytes: Long): String {
    if (bytes < 1024L) return "$bytes B"
    val kb = bytes / 1024.0
    if (kb < 1024.0) return "${DecimalFormat("0.#").format(kb)} KB"
    val mb = kb / 1024.0
    return "${DecimalFormat("0.00").format(mb)} MB"
}
