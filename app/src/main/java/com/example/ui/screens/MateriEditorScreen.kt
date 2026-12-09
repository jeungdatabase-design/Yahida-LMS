package com.example.ui.screens

import android.content.ClipboardManager
import android.content.Context
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.FormatListBulleted
import androidx.compose.material.icons.automirrored.rounded.Notes
import androidx.compose.material.icons.rounded.Audiotrack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FormatBold
import androidx.compose.material.icons.rounded.FormatItalic
import androidx.compose.material.icons.rounded.FormatListNumbered
import androidx.compose.material.icons.rounded.FormatQuote
import androidx.compose.material.icons.rounded.FormatUnderlined
import androidx.compose.material.icons.rounded.HorizontalRule
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Slideshow
import androidx.compose.material.icons.rounded.TableChart
import androidx.compose.material.icons.rounded.TextFormat
import androidx.compose.material.icons.rounded.Title
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import com.example.domain.HtmlContent
import com.example.domain.LmsHelpers
import com.example.domain.model.Materi
import com.example.ui.components.BadgeTone
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.MateriBodyContent
import com.example.ui.components.SecondaryOutlineButton
import com.example.ui.components.StatusBadge
import com.example.ui.components.YahidaActiveSwitch
import com.example.ui.components.YahidaPanel
import com.example.ui.theme.Navy900
import com.example.ui.theme.YahidaTheme

private enum class MateriMediaKind(
    val label: String,
    val fieldTitle: String,
    val hint: String,
    val placeholder: String,
    val icon: ImageVector
) {
    VIDEO(
        label = "Video",
        fieldTitle = "Link Video Pembelajaran",
        hint = "YouTube, Google Drive, atau file .mp4",
        placeholder = "https://youtu.be/... atau drive.google.com/...",
        icon = Icons.Rounded.PlayArrow
    ),
    PDF(
        label = "PDF",
        fieldTitle = "Dokumen PDF",
        hint = "Link PDF Google Drive atau URL langsung",
        placeholder = "https://drive.google.com/file/d/.../view",
        icon = Icons.Rounded.PictureAsPdf
    ),
    SLIDE(
        label = "Slide",
        fieldTitle = "Slide Presentasi",
        hint = "Google Slides, PowerPoint (.pptx), atau Canva",
        placeholder = "https://docs.google.com/presentation/...",
        icon = Icons.Rounded.Slideshow
    ),
    IMAGE(
        label = "Gambar",
        fieldTitle = "Gambar Ilustrasi",
        hint = "URL gambar (.jpg/.png) atau Google Drive",
        placeholder = "https://...",
        icon = Icons.Rounded.Image
    ),
    AUDIO(
        label = "Audio",
        fieldTitle = "Audio Materi",
        hint = "File .mp3, .m4a, .ogg, atau Google Drive",
        placeholder = "https://...",
        icon = Icons.Rounded.Audiotrack
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
internal fun MateriEditorDialog(
    courseName: String,
    materi: Materi?,
    busy: Boolean,
    onDismiss: () -> Unit,
    onSave: (
        title: String,
        video: String,
        pdfUrl: String,
        slideUrl: String,
        imageUrl: String,
        audioUrl: String,
        isActive: Boolean,
        body: String
    ) -> Unit,
    onDelete: (() -> Unit)?
) {
    val yColors = YahidaTheme.colors
    val context = LocalContext.current

    val initialPdf = remember(materi) {
        if (materi?.pdf?.startsWith("data:") == true) "" else materi?.pdf.orEmpty()
    }
    var title by remember(materi?.id) { mutableStateOf(materi?.title.orEmpty()) }
    var video by remember(materi?.id) { mutableStateOf(materi?.video.orEmpty()) }
    var pdfUrl by remember(materi?.id) { mutableStateOf(initialPdf) }
    var slideUrl by remember(materi?.id) { mutableStateOf(materi?.slideUrl.orEmpty()) }
    var imageUrl by remember(materi?.id) { mutableStateOf(materi?.imageUrl.orEmpty()) }
    var audioUrl by remember(materi?.id) { mutableStateOf(materi?.audioUrl.orEmpty()) }
    var isActive by remember(materi?.id) { mutableStateOf(materi?.isActive ?: true) }
    var bodyField by remember(materi?.id) {
        mutableStateOf(TextFieldValue(materi?.body.orEmpty()))
    }
    val body = bodyField.text
    var showPreview by remember(materi?.id) { mutableStateOf(false) }
    var showFormatBar by remember(materi?.id) {
        mutableStateOf(!HtmlContent.isFullHtmlDocument(materi?.body.orEmpty()))
    }

    var expandedMedia by remember(materi?.id) {
        mutableStateOf(
            buildSet {
                if (materi?.video?.isNotBlank() == true) add(MateriMediaKind.VIDEO)
                if (initialPdf.isNotBlank()) add(MateriMediaKind.PDF)
                if (materi?.slideUrl?.isNotBlank() == true) add(MateriMediaKind.SLIDE)
                if (materi?.imageUrl?.isNotBlank() == true) add(MateriMediaKind.IMAGE)
                if (materi?.audioUrl?.isNotBlank() == true) add(MateriMediaKind.AUDIO)
            }
        )
    }

    var showDeleteConfirm by remember { mutableStateOf(false) }
    var showDiscardConfirm by remember { mutableStateOf(false) }

    val hasUnsavedChanges = remember(
        title, video, pdfUrl, slideUrl, imageUrl, audioUrl, isActive, body, materi, initialPdf
    ) {
        title != materi?.title.orEmpty() ||
            video != materi?.video.orEmpty() ||
            pdfUrl != initialPdf ||
            slideUrl != materi?.slideUrl.orEmpty() ||
            imageUrl != materi?.imageUrl.orEmpty() ||
            audioUrl != materi?.audioUrl.orEmpty() ||
            isActive != (materi?.isActive ?: true) ||
            body != materi?.body.orEmpty()
    }

    val handleCloseRequest = {
        if (hasUnsavedChanges && !busy) {
            showDiscardConfirm = true
        } else {
            onDismiss()
        }
    }

    val doSave = {
        onSave(title, video, pdfUrl, slideUrl, imageUrl, audioUrl, isActive, body)
    }

    val attachedMediaCount = remember(video, pdfUrl, slideUrl, imageUrl, audioUrl) {
        listOf(video, pdfUrl, slideUrl, imageUrl, audioUrl).count { it.isNotBlank() }
    }

    val isFullHtml = remember(body) { HtmlContent.isFullHtmlDocument(body) }

    val wordCount = remember(body) {
        HtmlContent.countReadableWords(body)
    }

    Dialog(
        onDismissRequest = handleCloseRequest,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        BackHandler(enabled = !busy) { handleCloseRequest() }

        // Memastikan dialog menyusut di atas keyboard sehingga tombol Simpan/Batal tetap terjangkau.
        val dialogWindow = (LocalView.current.parent as? DialogWindowProvider)?.window
        SideEffect {
            @Suppress("DEPRECATION")
            dialogWindow?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
        }

        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.background,
            border = BorderStroke(1.dp, yColors.line),
            tonalElevation = 6.dp,
            modifier = Modifier
                .safeDrawingPadding()
                .padding(start = 8.dp, end = 8.dp, top = 12.dp, bottom = 32.dp)
                .fillMaxWidth()
                .widthIn(max = 840.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Header tetap di atas kartu
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerLow
                ) {
                    Column {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 16.dp, end = 6.dp, top = 10.dp, bottom = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (materi == null) "Tambah Materi" else "Edit Materi",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = yColors.ink,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = courseName,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = yColors.muted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(Modifier.width(6.dp))
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = yColors.goldSoft,
                                border = BorderStroke(1.dp, yColors.goldInk.copy(alpha = 0.35f)),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable(
                                        enabled = !busy,
                                        role = Role.Button,
                                        onClick = doSave
                                    )
                                    .testTag("materi_save_top_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = null,
                                        tint = yColors.goldInk,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = if (busy) "Menyimpan…" else "Simpan",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = yColors.goldInk,
                                        maxLines = 1
                                    )
                                }
                            }
                            if (onDelete != null) {
                                Spacer(Modifier.width(2.dp))
                                IconButton(
                                    onClick = { showDeleteConfirm = true },
                                    enabled = !busy,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("materi_editor_delete_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Delete,
                                        contentDescription = "Hapus materi",
                                        tint = yColors.crimson
                                    )
                                }
                            }
                            IconButton(
                                onClick = handleCloseRequest,
                                enabled = !busy,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("materi_editor_close_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Tutup editor materi",
                                    tint = yColors.ink
                                )
                            }
                        }
                        HorizontalDivider(color = yColors.line)
                    }
                }

                // Konten formulir yang dapat digulir
                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 10.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                        // 1. Primary Lesson Content
                        YahidaPanel(contentPadding = PaddingValues(horizontal = 12.dp, vertical = 14.dp)) {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = "Konten Utama Materi",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = yColors.ink
                                    )
                                    Text(
                                        text = "Isi judul dan catatan pelajaran yang mudah dibaca siswa.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = yColors.muted
                                    )
                                }

                                OutlinedTextField(
                                    value = title,
                                    onValueChange = { title = it },
                                    label = { Text("Judul materi *") },
                                    placeholder = { Text("Contoh: Bab 1 · Pengertian Thaharah") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(
                                        capitalization = KeyboardCapitalization.Sentences,
                                        imeAction = ImeAction.Next
                                    ),
                                    trailingIcon = if (title.isNotEmpty()) {
                                        {
                                            IconButton(onClick = { title = "" }) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Close,
                                                    contentDescription = "Bersihkan judul",
                                                    tint = yColors.muted
                                                )
                                            }
                                        }
                                    } else null,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("materi_title_input")
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    // Segmented Switch: Tulis | Pratinjau
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = yColors.surfaceElevated,
                                        border = BorderStroke(1.dp, yColors.line)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(3.dp),
                                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            EditorModePill(
                                                label = "Tulis",
                                                icon = Icons.Rounded.Edit,
                                                selected = !showPreview,
                                                onClick = { showPreview = false },
                                                testTag = "materi_mode_write"
                                            )
                                            EditorModePill(
                                                label = "Pratinjau",
                                                icon = Icons.Rounded.Visibility,
                                                selected = showPreview,
                                                onClick = { showPreview = true },
                                                testTag = "materi_mode_preview"
                                            )
                                        }
                                    }

                                    if (!showPreview) {
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            // Toggle toolbar format agar tidak mengganggu saat mengetik
                                            Surface(
                                                shape = RoundedCornerShape(10.dp),
                                                color = if (showFormatBar) yColors.goldSoft else yColors.surfaceElevated,
                                                border = BorderStroke(
                                                    1.dp,
                                                    if (showFormatBar) yColors.goldInk.copy(alpha = 0.35f) else yColors.line
                                                ),
                                                modifier = Modifier
                                                    .minimumInteractiveComponentSize()
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .clickable(
                                                        role = Role.Button,
                                                        onClick = { showFormatBar = !showFormatBar }
                                                    )
                                                    .testTag("materi_toggle_format_bar")
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.TextFormat,
                                                        contentDescription = if (showFormatBar) "Sembunyikan toolbar format" else "Tampilkan toolbar format",
                                                        tint = if (showFormatBar) yColors.goldInk else yColors.muted,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                    Text(
                                                        text = "Format",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = if (showFormatBar) yColors.goldInk else yColors.muted
                                                    )
                                                }
                                            }

                                            IconButton(
                                                onClick = {
                                                    val pasted = readClipboardText(context)
                                                    if (!pasted.isNullOrEmpty()) {
                                                        bodyField = bodyField.insertAtCursor(pasted)
                                                    }
                                                },
                                                modifier = Modifier
                                                    .size(48.dp)
                                                    .testTag("materi_paste_body_button")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.ContentPaste,
                                                    contentDescription = "Tempel teks atau kode HTML",
                                                    tint = yColors.goldInk,
                                                    modifier = Modifier.size(19.dp)
                                                )
                                            }
                                        }
                                    }
                                }

                                if (!showPreview) {
                                    AnimatedVisibility(
                                        visible = showFormatBar,
                                        enter = expandVertically() + fadeIn(),
                                        exit = shrinkVertically() + fadeOut()
                                    ) {
                                        MateriFormatToolbar(
                                            onSelectSnippet = { snippet ->
                                                bodyField = bodyField.applySnippet(snippet)
                                            }
                                        )
                                    }

                                    if (isFullHtml) {
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = yColors.goldSoft.copy(alpha = 0.7f),
                                            border = BorderStroke(1.dp, yColors.goldInk.copy(alpha = 0.25f)),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Code,
                                                    contentDescription = null,
                                                    tint = yColors.goldInk,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Text(
                                                    text = "Dokumen HTML penuh (dengan CSS) siap ditampilkan.",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = yColors.goldInk,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                TextButton(
                                                    onClick = { showPreview = true },
                                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                                                    modifier = Modifier.heightIn(min = 32.dp)
                                                ) {
                                                    Text(
                                                        text = "Pratinjau",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    OutlinedTextField(
                                        value = bodyField,
                                        onValueChange = { bodyField = it },
                                        label = { Text("Isi / kode HTML materi") },
                                        placeholder = {
                                            Text("Tulis ringkasan materi, atau tempel kode HTML lengkap (<!DOCTYPE html>…)")
                                        },
                                        minLines = 5,
                                        maxLines = 12,
                                        keyboardOptions = KeyboardOptions(
                                            capitalization = KeyboardCapitalization.Sentences
                                        ),
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("materi_body_input")
                                    )
                                } else {
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = yColors.surfaceElevated,
                                        border = BorderStroke(1.dp, yColors.line),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = if (isFullHtml) 260.dp else 160.dp)
                                            .testTag("materi_body_preview")
                                    ) {
                                        Box(
                                            modifier = Modifier.padding(
                                                if (isFullHtml && body.isNotBlank()) 0.dp else 12.dp
                                            )
                                        ) {
                                            if (body.isBlank()) {
                                                Text(
                                                    text = "Belum ada isi untuk dipratinjau.",
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = yColors.muted
                                                )
                                            } else {
                                                MateriBodyContent(
                                                    body = body,
                                                    clipFullDocument = false
                                                )
                                            }
                                        }
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = when {
                                            body.isBlank() && attachedMediaCount == 0 ->
                                                "Isi penjelasan teks atau minimal satu lampiran media."
                                            isFullHtml ->
                                                "Tag <style> dan tata letak HTML5 didukung penuh."
                                            else ->
                                                "Blok teks lalu ketuk B, I, U di bilah format, atau sembunyikan bilah saat mengetik."
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = yColors.muted,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = "$wordCount kata",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Medium,
                                        color = yColors.muted
                                    )
                                }
                            }
                        }

                        // 2. Optional Media Attachments (Expandable Chips -> Clean Link Cards)
                        YahidaPanel(contentPadding = PaddingValues(16.dp)) {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Lampiran Media (Opsional)",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = yColors.ink
                                        )
                                        Text(
                                            text = "Pilih jenis media yang ingin ditambahkan ke materi ini.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = yColors.muted
                                        )
                                    }
                                    if (attachedMediaCount > 0) {
                                        Spacer(Modifier.width(8.dp))
                                        StatusBadge(
                                            text = "$attachedMediaCount link",
                                            tone = BadgeTone.GOLD
                                        )
                                    }
                                }

                                FlowRow(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    MateriMediaKind.entries.forEach { kind ->
                                        val currentVal = when (kind) {
                                            MateriMediaKind.VIDEO -> video
                                            MateriMediaKind.PDF -> pdfUrl
                                            MateriMediaKind.SLIDE -> slideUrl
                                            MateriMediaKind.IMAGE -> imageUrl
                                            MateriMediaKind.AUDIO -> audioUrl
                                        }
                                        val hasValue = currentVal.isNotBlank()
                                        val isOpen = kind in expandedMedia || hasValue

                                        FilterChip(
                                            selected = isOpen,
                                            onClick = {
                                                expandedMedia = if (kind in expandedMedia && !hasValue) {
                                                    expandedMedia - kind
                                                } else if (kind !in expandedMedia) {
                                                    expandedMedia + kind
                                                } else {
                                                    expandedMedia - kind
                                                }
                                            },
                                            leadingIcon = {
                                                Icon(
                                                    imageVector = if (hasValue) Icons.Rounded.Check else kind.icon,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            },
                                            label = {
                                                Text(kind.label)
                                            },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = if (hasValue) Navy900 else yColors.goldSoft,
                                                selectedLabelColor = if (hasValue) Color.White else yColors.goldInk,
                                                selectedLeadingIconColor = if (hasValue) Color.White else yColors.goldInk
                                            ),
                                            modifier = Modifier.testTag("materi_media_chip_${kind.name.lowercase()}")
                                        )
                                    }
                                }

                                MateriMediaKind.entries.forEach { kind ->
                                    val value = when (kind) {
                                        MateriMediaKind.VIDEO -> video
                                        MateriMediaKind.PDF -> pdfUrl
                                        MateriMediaKind.SLIDE -> slideUrl
                                        MateriMediaKind.IMAGE -> imageUrl
                                        MateriMediaKind.AUDIO -> audioUrl
                                    }
                                    val visible = kind in expandedMedia || value.isNotBlank()
                                    AnimatedVisibility(
                                        visible = visible,
                                        enter = expandVertically() + fadeIn(),
                                        exit = shrinkVertically() + fadeOut()
                                    ) {
                                        MediaLinkInputCard(
                                            kind = kind,
                                            value = value,
                                            onValueChange = { updated ->
                                                when (kind) {
                                                    MateriMediaKind.VIDEO -> video = updated
                                                    MateriMediaKind.PDF -> pdfUrl = updated
                                                    MateriMediaKind.SLIDE -> slideUrl = updated
                                                    MateriMediaKind.IMAGE -> imageUrl = updated
                                                    MateriMediaKind.AUDIO -> audioUrl = updated
                                                }
                                            },
                                            onPasteFromClipboard = {
                                                val pasted = readClipboardText(context)
                                                if (!pasted.isNullOrBlank()) {
                                                    when (kind) {
                                                        MateriMediaKind.VIDEO -> video = pasted.trim()
                                                        MateriMediaKind.PDF -> pdfUrl = pasted.trim()
                                                        MateriMediaKind.SLIDE -> slideUrl = pasted.trim()
                                                        MateriMediaKind.IMAGE -> imageUrl = pasted.trim()
                                                        MateriMediaKind.AUDIO -> audioUrl = pasted.trim()
                                                    }
                                                }
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        // 3. Visibility Switch Card
                        YahidaPanel(contentPadding = PaddingValues(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Tampilkan materi untuk siswa",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = yColors.ink
                                    )
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = if (isActive) {
                                            "Materi langsung terlihat dan dapat dipelajari siswa"
                                        } else {
                                            "Disimpan sebagai draf (disembunyikan dari siswa)"
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = yColors.muted
                                    )
                                }
                                Spacer(Modifier.width(12.dp))
                                YahidaActiveSwitch(
                                    checked = isActive,
                                    onCheckedChange = { isActive = it },
                                    testTag = "materi_editor_active_switch"
                                )
                            }
                        }

                        Spacer(Modifier.height(4.dp))
                    }

                // Bilah tombol Batal & Simpan selalu menempel di bawah kartu, aman dari nav bar & keyboard
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    tonalElevation = 2.dp
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        HorizontalDivider(color = yColors.line)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 18.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SecondaryOutlineButton(
                                text = "Batal",
                                enabled = !busy,
                                onClick = handleCloseRequest,
                                modifier = Modifier.weight(1f),
                                testTag = "materi_cancel_button"
                            )
                            GoldPrimaryButton(
                                text = if (busy) "Menyimpan…" else "Simpan",
                                icon = Icons.Rounded.Check,
                                enabled = !busy,
                                onClick = doSave,
                                modifier = Modifier.weight(1.6f),
                                testTag = "materi_save_button"
                            )
                        }
                    }
                }
            }
        }
    }

    if (showDeleteConfirm && onDelete != null) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Hapus materi ini?") },
            text = {
                Text("Materi “${title.ifBlank { materi?.title.orEmpty() }}” akan dihapus permanen dari modul.")
            },
            confirmButton = {
                SecondaryOutlineButton(
                    text = "Ya, hapus",
                    isDanger = true,
                    enabled = !busy,
                    onClick = {
                        showDeleteConfirm = false
                        onDelete()
                    },
                    testTag = "confirm_delete_materi_button"
                )
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text("Batal") }
            }
        )
    }

    if (showDiscardConfirm) {
        AlertDialog(
            onDismissRequest = { showDiscardConfirm = false },
            title = { Text("Buang perubahan?") },
            text = {
                Text("Perubahan pada materi ini belum disimpan. Yakin ingin keluar?")
            },
            confirmButton = {
                SecondaryOutlineButton(
                    text = "Buang",
                    isDanger = true,
                    onClick = {
                        showDiscardConfirm = false
                        onDismiss()
                    }
                )
            },
            dismissButton = {
                TextButton(onClick = { showDiscardConfirm = false }) { Text("Lanjut edit") }
            }
        )
    }
}

@Composable
private fun MediaLinkInputCard(
    kind: MateriMediaKind,
    value: String,
    onValueChange: (String) -> Unit,
    onPasteFromClipboard: () -> Unit
) {
    val yColors = YahidaTheme.colors
    val trimmed = value.trim()
    val hasUrlError = trimmed.isNotEmpty() && !LmsHelpers.isValidHttpUrl(trimmed)

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = yColors.surfaceElevated,
        border = BorderStroke(
            1.dp,
            when {
                hasUrlError -> yColors.crimson.copy(alpha = 0.55f)
                trimmed.isNotEmpty() -> yColors.emerald.copy(alpha = 0.45f)
                else -> yColors.line
            }
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .background(yColors.goldSoft),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = kind.icon,
                        contentDescription = null,
                        tint = yColors.goldInk,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = kind.fieldTitle,
                        style = MaterialTheme.typography.titleSmall,
                        color = yColors.ink
                    )
                    Text(
                        text = kind.hint,
                        style = MaterialTheme.typography.labelSmall,
                        color = yColors.muted
                    )
                }
            }

            OutlinedTextField(
                value = value,
                onValueChange = onValueChange,
                placeholder = { Text(kind.placeholder, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                singleLine = true,
                isError = hasUrlError,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Uri,
                    imeAction = ImeAction.Done
                ),
                trailingIcon = {
                    if (value.isNotEmpty()) {
                        IconButton(onClick = { onValueChange("") }) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Hapus link ${kind.label}",
                                tint = yColors.muted
                            )
                        }
                    } else {
                        IconButton(onClick = onPasteFromClipboard) {
                            Icon(
                                imageVector = Icons.Rounded.ContentPaste,
                                contentDescription = "Tempel link ${kind.label}",
                                tint = yColors.goldInk
                            )
                        }
                    }
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("materi_input_${kind.name.lowercase()}")
            )

            if (hasUrlError) {
                Text(
                    text = "Link harus diawali http:// atau https://",
                    style = MaterialTheme.typography.labelSmall,
                    color = yColors.crimson
                )
            } else if (trimmed.isNotEmpty()) {
                Text(
                    text = "Link valid siap disimpan",
                    style = MaterialTheme.typography.labelSmall,
                    color = yColors.emerald
                )
            }
        }
    }
}

@Composable
private fun EditorModePill(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    val yColors = YahidaTheme.colors
    Surface(
        shape = RoundedCornerShape(9.dp),
        color = if (selected) Navy900 else Color.Transparent,
        modifier = Modifier
            .clip(RoundedCornerShape(9.dp))
            .clickable(
                role = Role.Tab,
                onClick = onClick
            )
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) Color.White else yColors.muted,
                modifier = Modifier.size(15.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                color = if (selected) Color.White else yColors.muted
            )
        }
    }
}

@Composable
private fun MateriFormatToolbar(
    onSelectSnippet: (HtmlSnippet) -> Unit
) {
    val yColors = YahidaTheme.colors
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = yColors.surfaceElevated,
        border = BorderStroke(1.dp, yColors.line),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 6.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            HTML_SNIPPETS.forEachIndexed { index, snippet ->
                if (snippet.startsGroup && index > 0) {
                    VerticalDivider(
                        color = yColors.line,
                        modifier = Modifier
                            .padding(horizontal = 4.dp)
                            .height(20.dp)
                    )
                }
                FormatToolButton(
                    snippet = snippet,
                    onClick = { onSelectSnippet(snippet) }
                )
            }
        }
    }
}

@Composable
private fun FormatToolButton(
    snippet: HtmlSnippet,
    onClick: () -> Unit
) {
    val yColors = YahidaTheme.colors
    val interactionSource = remember { MutableInteractionSource() }
    Box(
        modifier = Modifier
            .heightIn(min = 38.dp)
            .widthIn(min = 36.dp)
            .clip(RoundedCornerShape(8.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = yColors.goldInk),
                role = Role.Button,
                onClick = onClick
            )
            .padding(horizontal = if (snippet.showTextLabel) 9.dp else 8.dp, vertical = 7.dp)
            .testTag("materi_html_${snippet.label}"),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = snippet.icon,
                contentDescription = snippet.description,
                tint = yColors.ink,
                modifier = Modifier.size(17.dp)
            )
            if (snippet.showTextLabel) {
                Text(
                    text = snippet.label,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Medium,
                    color = yColors.ink
                )
            }
        }
    }
}

private fun readClipboardText(context: Context): String? {
    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return null
    val clip = cm.primaryClip ?: return null
    if (clip.itemCount <= 0) return null
    return clip.getItemAt(0).coerceToText(context)?.toString()
}

private data class HtmlSnippet(
    val label: String,
    val description: String,
    val icon: ImageVector,
    val open: String,
    val close: String,
    val placeholder: String,
    val showTextLabel: Boolean = true,
    val startsGroup: Boolean = false
)

private val HTML_SNIPPETS = listOf(
    HtmlSnippet(
        label = "B",
        description = "Tebal",
        icon = Icons.Rounded.FormatBold,
        open = "<b>",
        close = "</b>",
        placeholder = "teks tebal",
        showTextLabel = false
    ),
    HtmlSnippet(
        label = "I",
        description = "Miring",
        icon = Icons.Rounded.FormatItalic,
        open = "<i>",
        close = "</i>",
        placeholder = "teks miring",
        showTextLabel = false
    ),
    HtmlSnippet(
        label = "U",
        description = "Garis bawah",
        icon = Icons.Rounded.FormatUnderlined,
        open = "<u>",
        close = "</u>",
        placeholder = "teks bergaris bawah",
        showTextLabel = false
    ),
    HtmlSnippet(
        label = "Judul",
        description = "Judul bagian",
        icon = Icons.Rounded.Title,
        open = "<h3>",
        close = "</h3>",
        placeholder = "Judul bagian",
        startsGroup = true
    ),
    HtmlSnippet(
        label = "Paragraf",
        description = "Paragraf",
        icon = Icons.AutoMirrored.Rounded.Notes,
        open = "<p>",
        close = "</p>",
        placeholder = "isi paragraf"
    ),
    HtmlSnippet(
        label = "Daftar",
        description = "Daftar poin",
        icon = Icons.AutoMirrored.Rounded.FormatListBulleted,
        open = "<ul>\n<li>",
        close = "</li>\n</ul>",
        placeholder = "poin"
    ),
    HtmlSnippet(
        label = "Nomor",
        description = "Daftar bernomor",
        icon = Icons.Rounded.FormatListNumbered,
        open = "<ol>\n<li>",
        close = "</li>\n</ol>",
        placeholder = "langkah"
    ),
    HtmlSnippet(
        label = "Arab",
        description = "Teks Arab kanan-ke-kiri",
        icon = Icons.Rounded.Translate,
        open = "<div dir=\"rtl\" lang=\"ar\">",
        close = "</div>",
        placeholder = "السَّلَامُ عَلَيْكُمْ",
        startsGroup = true
    ),
    HtmlSnippet(
        label = "Kutipan",
        description = "Kutipan atau dalil",
        icon = Icons.Rounded.FormatQuote,
        open = "<blockquote>",
        close = "</blockquote>",
        placeholder = "kutipan / dalil"
    ),
    HtmlSnippet(
        label = "Tautan",
        description = "Tautan",
        icon = Icons.Rounded.Link,
        open = "<a href=\"https://\">",
        close = "</a>",
        placeholder = "teks tautan"
    ),
    HtmlSnippet(
        label = "Tabel",
        description = "Tabel",
        icon = Icons.Rounded.TableChart,
        open = "<table>\n<tr><th>Kolom 1</th><th>Kolom 2</th></tr>\n<tr><td>",
        close = "</td><td>isi</td></tr>\n</table>",
        placeholder = "isi"
    ),
    HtmlSnippet(
        label = "Garis",
        description = "Garis pemisah",
        icon = Icons.Rounded.HorizontalRule,
        open = "<hr>",
        close = "",
        placeholder = "",
        showTextLabel = false
    )
)

/** Membungkus teks terpilih dengan tag; jika tidak ada pilihan, menyisipkan contoh teks. */
private fun TextFieldValue.applySnippet(snippet: HtmlSnippet): TextFieldValue {
    val start = selection.min.coerceIn(0, text.length)
    val end = selection.max.coerceIn(0, text.length)
    val chosen = if (start == end) snippet.placeholder else text.substring(start, end)
    val newText = text.substring(0, start) + snippet.open + chosen + snippet.close + text.substring(end)
    val selStart = start + snippet.open.length
    val selEnd = selStart + chosen.length
    return copy(text = newText, selection = TextRange(selStart, selEnd))
}

private fun TextFieldValue.insertAtCursor(inserted: String): TextFieldValue {
    if (text.isBlank()) {
        return copy(text = inserted, selection = TextRange(inserted.length))
    }
    val start = selection.min.coerceIn(0, text.length)
    val end = selection.max.coerceIn(0, text.length)
    val newText = text.substring(0, start) + inserted + text.substring(end)
    val cursor = start + inserted.length
    return copy(text = newText, selection = TextRange(cursor))
}
