package com.example.ui.home

import com.example.ui.theme.underWhite
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.CreateNewFolder
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.Icons
import android.content.Context
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.DocumentEntity

private val Soft = Color(0xB8FFFFFF)

/** Custom categories. "All" is implicit, and a document can sit in several. */
class Categories(context: Context) {
    private val prefs = context.getSharedPreferences("categories", Context.MODE_PRIVATE)
    private var version by mutableIntStateOf(0)
    private fun read(key: String): Set<String> = prefs.getStringSet(key, null).orEmpty().toSet()
    private fun save(key: String, value: Set<String>) {
        prefs.edit().putStringSet(key, value).apply()
        version++
    }
    fun names(): List<String> { version; return read("names").sorted() }
    fun contains(name: String, id: Long): Boolean { version; return id.toString() in read("in:$name") }
    fun add(name: String) = save("names", read("names") + name)
    fun remove(name: String) {
        prefs.edit().remove("in:$name").apply()
        save("names", read("names") - name)
    }
    fun toggle(name: String, id: Long) {
        val ids = read("in:$name")
        save("in:$name", if (id.toString() in ids) ids - id.toString() else ids + id.toString())
    }
}

@Composable
private fun PillButton(label: String, modifier: Modifier, colors: List<Color>, onClick: () -> Unit) {
    Box(
        modifier.clip(RoundedCornerShape(30.dp)).background(Brush.linearGradient(colors))
            .clickable(onClick = onClick).padding(horizontal = 24.dp, vertical = 12.dp),
        Alignment.Center,
    ) { Text(label, color = Color.White, fontWeight = FontWeight.SemiBold) }
}

/** The one pop-up style used for every question the app asks. */
@Composable
fun CentreCard(
    title: String, confirm: String, onConfirm: () -> Unit, onDismiss: () -> Unit,
    content: @Composable () -> Unit,
) {
    Dialog(onDismissRequest = onDismiss) {
        Column(
            Modifier.clip(RoundedCornerShape(30.dp)).background(Panel).padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 19.sp)
            content()
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                val quiet = Color.White.copy(alpha = .1f)
                PillButton("Cancel", Modifier.weight(1f), listOf(quiet, quiet), onDismiss)
                PillButton(confirm, Modifier.weight(1f), listOf(Violet.underWhite(), Pink.underWhite()), onConfirm)
            }
        }
    }
}

@Composable
fun EmptyStack(onAdd: () -> Unit) {
    Column(
        Modifier.fillMaxWidth().padding(top = 60.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            val shape = RoundedCornerShape(18.dp)
            DocArt("a", Modifier.size(90.dp, 130.dp).clip(shape))
            DocArt("b", Modifier.size(116.dp, 168.dp).clip(shape))
            DocArt("c", Modifier.size(90.dp, 130.dp).clip(shape))
        }
        Text("Nothing here yet", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 26.sp)
        Text("Your PDFs will appear here.", color = Soft)
        PillButton("Add a PDF", Modifier, listOf(Violet.underWhite(), Pink.underWhite()), onAdd)
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun Shelf(
    name: String, docs: List<DocumentEntity>, onOpen: (Long) -> Unit,
    onHold: (DocumentEntity) -> Unit, onAdd: (() -> Unit)? = null, onHoldName: (() -> Unit)? = null,
) {
    Column(Modifier.padding(top = 8.dp)) {
        Text(
            name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 17.sp,
            modifier = Modifier.padding(horizontal = 18.dp).combinedClickable(onClick = {}, onLongClick = onHoldName),
        )
        if (docs.isEmpty()) {
            Text("Empty so far. Tap Add PDFs.", color = Soft, fontSize = 12.sp,
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp))
        }
        LazyRow(
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (onAdd != null) {
                item {
                    Box(
                        Modifier.size(96.dp, 130.dp).clip(RoundedCornerShape(14.dp))
                            .background(Color.White.copy(alpha = .1f)).clickable(onClick = onAdd),
                        Alignment.Center,
                    ) { Text("+ Add PDFs", color = Color.White, fontSize = 12.sp) }
                }
            }
            items(docs, key = { it.id }) { doc ->
                Column(
                    Modifier.width(96.dp)
                        .combinedClickable(onClick = { onOpen(doc.id) }, onLongClick = { onHold(doc) }),
                ) {
                    DocArt(doc.title, Modifier.size(96.dp, 130.dp).clip(RoundedCornerShape(14.dp)))
                    Text(displayTitle(doc.title), color = Color.White, fontSize = 12.sp, lineHeight = 15.sp,
                        maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 6.dp))
                }
            }
        }
    }
}

@Composable
private fun MenuLine(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 18.dp, vertical = 13.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, null, Modifier.size(20.dp), Color.White)
        Text(label, color = Color.White)
    }
}

private fun sharePdf(context: Context, doc: DocumentEntity) {
    runCatching {
        val uri = androidx.core.content.FileProvider.getUriForFile(
            context, "${context.packageName}.fileprovider", java.io.File(doc.localFilePath))
        val send = android.content.Intent(android.content.Intent.ACTION_SEND)
            .setType("application/pdf")
            .putExtra(android.content.Intent.EXTRA_STREAM, uri)
            .addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
        context.startActivity(android.content.Intent.createChooser(send, "Share PDF"))
    }
}

/** Press-and-hold menu: the cover lifts to the middle with its actions underneath. */
@Composable
fun LiftedMenu(
    doc: DocumentEntity, categories: Categories, onDismiss: () -> Unit,
    onPin: () -> Unit, onDelete: () -> Unit, onNewCategory: () -> Unit,
) {
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Column(
            Modifier.fillMaxSize().background(Night.copy(alpha = .96f)).clickable(onClick = onDismiss)
                .verticalScroll(rememberScrollState()).padding(36.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            DocArt(doc.title, Modifier.size(170.dp, 230.dp).clip(RoundedCornerShape(24.dp)))
            Text(displayTitle(doc.title), color = Color.White, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            Text("${doc.pageCount} pages · ${formatFileSize(doc.fileSizeBytes)}", color = Soft, fontSize = 12.sp)
            val context = androidx.compose.ui.platform.LocalContext.current
            Column(Modifier.widthIn(max = 300.dp).fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(Panel).padding(vertical = 4.dp)) {
                MenuLine(Icons.Default.PushPin, if (doc.isPinned) "Unpin" else "Pin to top", onPin)
            categories.names().forEach { name ->
                Row(
                    Modifier.fillMaxWidth().clickable { categories.toggle(name, doc.id) },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Checkbox(
                        checked = categories.contains(name, doc.id),
                        onCheckedChange = { categories.toggle(name, doc.id) },
                        colors = CheckboxDefaults.colors(checkedColor = Pink, uncheckedColor = Color.White),
                    )
                    Text(name, color = Color.White)
                }
            }
                MenuLine(Icons.Default.CreateNewFolder, "New category", onNewCategory)
                MenuLine(Icons.Default.Share, "Share") { sharePdf(context, doc) }
                MenuLine(Icons.Default.Delete, "Delete", onDelete)
            }
        }
    }
}
