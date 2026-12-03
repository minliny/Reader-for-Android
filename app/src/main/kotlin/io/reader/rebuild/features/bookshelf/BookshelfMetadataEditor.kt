package io.reader.rebuild.features.bookshelf

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.reader.core.protocol.BookshelfEntryData
import com.reader.core.protocol.PatchField
import io.reader.rebuild.design.ReaderDialog

@Composable
internal fun BookshelfMetadataEditor(
    book: BookshelfEntryData,
    onDismiss: () -> Unit,
    onSave: (BookshelfMetadataPatch) -> Unit,
) {
    var author by remember(book.sourceId, book.bookId) { mutableStateOf(book.author) }
    var coverUrl by remember(book.sourceId, book.bookId) { mutableStateOf(book.coverUrl.orEmpty()) }
    var intro by remember(book.sourceId, book.bookId) { mutableStateOf(book.intro.orEmpty()) }
    val patch = BookshelfMetadataPatch(
        author = metadataPatchField(book.author, author),
        coverUrl = metadataPatchField(book.coverUrl, coverUrl),
        intro = metadataPatchField(book.intro, intro),
    )
    ReaderDialog(
        title = "编辑书籍信息",
        onDismiss = onDismiss,
        confirmTitle = "保存",
        onConfirm = { onSave(patch) },
        confirmEnabled = patch != BookshelfMetadataPatch(),
        modifier = Modifier.testTag("shelf.metadata.dialog"),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                author, { author = it }, Modifier.fillMaxWidth(),
                label = { Text("作者") }, singleLine = true,
            )
            OutlinedTextField(
                coverUrl, { coverUrl = it }, Modifier.fillMaxWidth(),
                label = { Text("封面地址") }, singleLine = true,
            )
            OutlinedTextField(
                intro, { intro = it }, Modifier.fillMaxWidth(),
                label = { Text("简介") }, minLines = 3, maxLines = 6,
            )
            Text("留空会清除原值；未修改字段不会写入。")
        }
    }
}

internal fun metadataPatchField(original: String?, edited: String): PatchField<String> {
    val value = edited.trim()
    return when {
        value == original.orEmpty().trim() -> PatchField.Absent
        value.isEmpty() -> PatchField.Null
        else -> PatchField.Value(value)
    }
}
