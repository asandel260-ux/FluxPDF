package com.example.ui.home

import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.text.TextStyle
import androidx.compose.material.icons.filled.Add
import androidx.compose.foundation.layout.statusBarsPadding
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
    listOnly: Boolean = false,
    searching: Boolean = false,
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
    val context = androidx.compose.ui.platform.LocalContext.current
    val categories = remember { Categories(context) }
    var menuFor by remember { mutableStateOf<DocumentEntity?>(null) }
    var deleting by remember { mutableStateOf<DocumentEntity?>(null) }
    var removing by remember { mutableStateOf<String?>(null) }
    var newName by remember { mutableStateOf<String?>(null) }
    var filling by remember { mutableStateOf<String?>(null) }
    var newFor by remember { mutableStateOf<DocumentEntity?>(null) }
    val docs = uiState.filteredDocuments
    val hero = if (listOnly || searching) null else uiState.continueReadingDoc ?: docs.firstOrNull()
    val soft = Color.White.copy(alpha = .72f)

    Box(modifier.fillMaxSize().background(Night)) {
        if (hero != null) {
            DocArt(hero.title, Modifier.fillMaxSize())
            Box(Modifier.fillMaxSize().background(Brush.verticalGradient(.3f to Color.Transparent, 1f to Night.copy(alpha = .8f))))
        }
        LazyColumn(Modifier.fillMaxSize(), contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = if (hero == null) 110.dp else 0.dp)) {
            item {
                Column(Modifier.statusBarsPadding().padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                        Text(if (listOnly) "Library" else "FluxPDF", color = Color.White, fontWeight = FontWeight.Bold,
                            fontSize = if (listOnly) 30.sp else 19.sp)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (listOnly) TextButton({ newFor = null; newName = "" }) { Text("New category", color = Pink) }
                            IconButton(onImportPdfClick, Modifier.testTag("open_pdf_fab")) {
                                Icon(Icons.Default.Add, "Add PDF", tint = Color.White)
                            }
                        }
                    }
                    if (uiState.isImporting) LinearProgressIndicator(Modifier.fillMaxWidth(), color = Pink)
                    if (searching) OutlinedTextField(
                        value = uiState.searchQuery,
                        onValueChange = onSearchQueryChange,
                        placeholder = { Text("Search titles and authors", color = soft) },
                        singleLine = true,
                        textStyle = TextStyle(color = Color.White),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    if (hero != null) {
                        Spacer(Modifier.height(180.dp))
                        Column(Modifier.clickable { onOpenDocument(hero.id) }, Arrangement.spacedBy(8.dp)) {
                            Text(if (hero.lastPageIndex > 0) "Continue reading" else "Start reading", color = soft)
                            Text(displayTitle(hero.title), color = Color.White, fontSize = 36.sp, lineHeight = 40.sp,
                                fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                SlimBar(hero.progressFraction, Modifier.weight(1f))
                                Text("p. ${hero.lastPageIndex + 1}", color = soft, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
            if (docs.isEmpty()) {
                item {
                    if (uiState.documents.isEmpty()) EmptyStack(onImportPdfClick)
                    else Text("Nothing matches.", color = soft, modifier = Modifier.padding(18.dp))
                }
            } else if (listOnly && !searching) {
                item { Shelf("All", docs, onOpenDocument, { menuFor = it }) }
                items(categories.names()) { name ->
                    Shelf(name, docs.filter { categories.contains(name, it.id) }, onOpenDocument, { menuFor = it }, onAdd = { filling = name }) {
                        removing = name
                    }
                }
            } else {
                if (hero != null) {
                    item {
                        Box(
                            Modifier.fillMaxWidth().clip(RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp))
                                .background(Color(0x9914121F)).padding(top = 12.dp, bottom = 6.dp),
                            Alignment.Center,
                        ) { Box(Modifier.size(36.dp, 4.dp).background(soft)) }
                    }
                }
                if (hero != null && docs.size == 1) {
                    item {
                        Box(Modifier.fillMaxWidth().background(Color(0x9914121F)).padding(horizontal = 10.dp, vertical = 5.dp)) {
                            Text(
                                "+  Add another PDF", color = Color.White,
                                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp))
                                    .background(Color.White.copy(alpha = .09f))
                                    .clickable(onClick = onImportPdfClick).padding(20.dp),
                            )
                        }
                    }
                }
                items(docs.filter { it.id != hero?.id }, key = { it.id }) { doc ->
                    Row(
                        Modifier.background(if (hero != null) Color(0x9914121F) else Color.Transparent)
                            .padding(horizontal = 10.dp, vertical = 5.dp).fillMaxWidth()
                            .clip(RoundedCornerShape(22.dp)).background(Color.White.copy(alpha = .09f))
                            .combinedClickable(onClick = { onOpenDocument(doc.id) }, onLongClick = { menuFor = doc })
                            .padding(9.dp),
                        Arrangement.spacedBy(12.dp),
                        Alignment.CenterVertically,
                    ) {
                        DocArt(doc.title, Modifier.size(52.dp, 70.dp).clip(RoundedCornerShape(11.dp)))
                        Column(Modifier.weight(1f)) {
                            Text(displayTitle(doc.title), color = Color.White, fontWeight = FontWeight.SemiBold,
                                maxLines = 2, overflow = TextOverflow.Ellipsis)
                            Text("${doc.pageCount} pages", color = soft, fontSize = 12.sp)
                        }
                    }
                }
                if (hero != null) {
                    item { Box(Modifier.fillMaxWidth().fillParentMaxHeight(.45f).background(Color(0x9914121F))) }
                }
            }
        }
    }

    menuFor?.let { held ->
        val doc = uiState.documents.firstOrNull { it.id == held.id } ?: held
        LiftedMenu(
            doc, categories,
            onDismiss = { menuFor = null },
            onPin = { onTogglePin(doc) },
            onDelete = { menuFor = null; deleting = doc },
            onNewCategory = { newFor = doc; newName = "" },
        )
    }
    newName?.let { typed ->
        CentreCard(
            "New category", "Create",
            onConfirm = {
                val name = typed.trim()
                if (name.isNotEmpty() && !name.equals("All", ignoreCase = true)) {
                    categories.add(name)
                    newFor?.let { if (!categories.contains(name, it.id)) categories.toggle(name, it.id) }
                    newName = null
                }
            },
            onDismiss = { newName = null },
        ) {
            OutlinedTextField(typed, { newName = it }, singleLine = true,
                textStyle = TextStyle(color = Color.White), placeholder = { Text("Name", color = soft) })
        }
    }
    filling?.let { name ->
        CentreCard("Add to $name", "Done", { filling = null }, { filling = null }) {
            Column(Modifier.height(280.dp).verticalScroll(rememberScrollState())) {
                uiState.documents.forEach { d ->
                    Row(Modifier.fillMaxWidth().clickable { categories.toggle(name, d.id) }, verticalAlignment = Alignment.CenterVertically) {
                        androidx.compose.material3.Checkbox(categories.contains(name, d.id), { categories.toggle(name, d.id) })
                        Text(displayTitle(d.title), color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
    }
    deleting?.let { doc ->
        CentreCard("Delete this document?", "Delete", { onDeleteDocument(doc); deleting = null }, { deleting = null }) {
            Text("“${displayTitle(doc.title)}” and its notes and bookmarks are removed.", color = soft)
        }
    }
    removing?.let { name ->
        CentreCard("Delete “$name”?", "Delete", { categories.remove(name); removing = null }, { removing = null }) {
            Text("Its PDFs stay in All.", color = soft)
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
