package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Computer
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.FullscreenExit
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Slideshow
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import coil.compose.AsyncImage
import com.example.domain.DateUtils
import com.example.domain.HtmlContent
import com.example.domain.LmsHelpers
import com.example.domain.MateriStudyProgress
import com.example.domain.StudyChecklistStatus
import com.example.domain.StudyMediaKind
import com.example.domain.StudyProtection
import com.example.domain.model.Course
import com.example.domain.model.Exam
import com.example.domain.model.Materi
import com.example.ui.components.AnimatedProgressRing
import com.example.ui.components.FormAlertDialog
import com.example.ui.components.BadgeTone
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.MateriBodyContent
import com.example.ui.components.InAppWebMediaPlayer
import com.example.ui.components.MediaViewerDialog
import com.example.ui.components.OfflineStatusBanner
import com.example.ui.components.PremiumAudioPlayer
import com.example.ui.components.SecondaryOutlineButton
import com.example.ui.components.StatusBadge
import com.example.ui.components.YahidaActiveSwitch
import com.example.ui.components.YahidaCompactSearchField
import com.example.ui.components.YahidaPanel
import com.example.ui.components.ZoomableImageDialog
import com.example.ui.components.openExternalUrl
import com.example.ui.components.resolveDirectImageUrl
import com.example.ui.theme.Navy900
import com.example.ui.theme.YahidaTheme
import com.example.ui.viewmodel.AppUiState
import kotlinx.coroutines.delay

@Composable
fun ModulesScreen(
    uiState: AppUiState,
    onSearchChange: (String) -> Unit,
    onStatusFilterChange: (String) -> Unit,
    onOpenCourse: (String) -> Unit,
    onCloseCourse: () -> Unit,
    onSelectMateri: (String) -> Unit,
    onToggleMateriDone: (courseId: String, materiId: String) -> Unit,
    onTickMateriStudy: (materiId: String, videoActive: Boolean, slideActive: Boolean, pdfActive: Boolean) -> Unit,
    onRecordMateriMediaOpened: (materiId: String, kind: StudyMediaKind) -> Unit,
    onCreditMateriExternalView: (materiId: String, kind: StudyMediaKind, awaySeconds: Int) -> Unit,
    onRecordMateriVideoProgress: (materiId: String, positionMs: Long, durationMs: Long, isPlaying: Boolean, completed: Boolean) -> Unit,
    onRecordMateriAudioProgress: (materiId: String, positionMs: Long, durationMs: Long, isPlaying: Boolean, completed: Boolean) -> Unit,
    onToggleCourseActive: (courseId: String, active: Boolean) -> Unit,
    onToggleMateriActive: (materiId: String, active: Boolean) -> Unit,
    onSaveCourse: (id: String?, name: String, cat: String, kelas: String, isActive: Boolean, onDone: () -> Unit) -> Unit,
    onDeleteCourse: (id: String, onDone: () -> Unit) -> Unit,
    onSaveMateri: (
        courseId: String,
        materiId: String?,
        title: String,
        video: String,
        pdfUrl: String,
        slideUrl: String,
        imageUrl: String,
        audioUrl: String,
        isActive: Boolean,
        body: String,
        onDone: () -> Unit
    ) -> Unit,
    onDeleteMateri: (materiId: String, onDone: () -> Unit) -> Unit,
    onStartOrResumeExam: (String) -> Unit,
    onLoadExamReview: (examId: String, userId: String?) -> Unit,
    onToggleExamActive: (examId: String, active: Boolean) -> Unit,
    onSaveExam: (
        id: String?, title: String, courseId: String, openDate: String,
        untilDate: String, durText: String, rev: Boolean, qsText: String,
        isLocked: Boolean, isModuleTest: Boolean, onDone: () -> Unit
    ) -> Unit,
    onDeleteExam: (id: String, onDone: () -> Unit) -> Unit,
    onSyncNow: () -> Unit,
    onToast: (String) -> Unit
) {
    val selectedCourseId = uiState.selectedCourseId
    if (selectedCourseId != null) {
        BackHandler { onCloseCourse() }
        CourseDetailScreen(
            uiState = uiState,
            courseId = selectedCourseId,
            onBack = onCloseCourse,
            onSelectMateri = onSelectMateri,
            onToggleMateriDone = onToggleMateriDone,
            onTickMateriStudy = onTickMateriStudy,
            onRecordMateriMediaOpened = onRecordMateriMediaOpened,
            onCreditMateriExternalView = onCreditMateriExternalView,
            onRecordMateriVideoProgress = onRecordMateriVideoProgress,
            onRecordMateriAudioProgress = onRecordMateriAudioProgress,
            onToggleCourseActive = onToggleCourseActive,
            onToggleMateriActive = onToggleMateriActive,
            onSaveCourse = onSaveCourse,
            onDeleteCourse = onDeleteCourse,
            onSaveMateri = onSaveMateri,
            onDeleteMateri = onDeleteMateri,
            onStartOrResumeExam = onStartOrResumeExam,
            onLoadExamReview = onLoadExamReview,
            onToggleExamActive = onToggleExamActive,
            onSaveExam = onSaveExam,
            onDeleteExam = onDeleteExam,
            onToast = onToast
        )
        return
    }

    val me = uiState.currentUser ?: return
    val snapshot = uiState.snapshot
    val yColors = YahidaTheme.colors
    var showCourseDialog by remember { mutableStateOf(false) }
    var guruKelasFilter by rememberSaveable { mutableStateOf("Semua") }

    val visibleCourses = remember(snapshot.courses, me) {
        LmsHelpers.visibleCourses(snapshot, me)
    }
    val moduleTestsByCourse = remember(snapshot.exams, me.isGuru) {
        snapshot.exams
            .filter { it.isModuleTest && (me.isGuru || it.isActive) }
            .groupBy { it.courseId }
    }
    val filtered = remember(
        visibleCourses,
        snapshot.progressByUser,
        me,
        uiState.moduleSearch,
        uiState.moduleStatusFilter,
        guruKelasFilter
    ) {
        val q = uiState.moduleSearch.trim()
        visibleCourses.filter { c ->
            val matchesQuery = q.isEmpty() || c.name.contains(q, ignoreCase = true)
            if (!matchesQuery) return@filter false
            if (me.isGuru) {
                return@filter guruKelasFilter == "Semua" || c.kelas == guruKelasFilter
            }
            if (uiState.moduleStatusFilter == "Semua") return@filter true
            val pct = LmsHelpers.courseProgressPct(snapshot, me.id, c)
            val statusLabel = when (pct) {
                100 -> "Selesai"
                0 -> "Belum mulai"
                else -> "Berjalan"
            }
            statusLabel == uiState.moduleStatusFilter
        }
    }

    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 260.dp),
        modifier = Modifier
            .fillMaxSize()
            .testTag("modules_grid"),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                if (!me.isGuru && (!uiState.isOnline || snapshot.pendingActionCount > 0 || uiState.isSyncing)) {
                    OfflineStatusBanner(
                        isOnline = uiState.isOnline,
                        isSyncing = uiState.isSyncing,
                        pendingCount = snapshot.pendingActionCount,
                        onRetrySync = onSyncNow
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    YahidaCompactSearchField(
                        value = uiState.moduleSearch,
                        onValueChange = onSearchChange,
                        placeholder = if (me.isGuru) "Cari mapel (${visibleCourses.size})" else "Cari mapel Kelas ${me.kelas}",
                        modifier = Modifier.weight(1f),
                        testTag = "module_search_input"
                    )
                    if (me.isGuru) {
                        GoldPrimaryButton(
                            text = "Tambah",
                            icon = Icons.Rounded.Add,
                            onClick = { showCourseDialog = true },
                            testTag = "add_course_button"
                        )
                    }
                }

                val chipItems = if (me.isGuru) {
                    listOf("Semua", "VII", "VIII", "IX")
                } else {
                    listOf("Semua", "Berjalan", "Selesai", "Belum mulai")
                }
                val activeChip = if (me.isGuru) guruKelasFilter else uiState.moduleStatusFilter
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    chipItems.forEach { chip ->
                        val selected = activeChip == chip
                        FilterChip(
                            selected = selected,
                            onClick = {
                                if (me.isGuru) guruKelasFilter = chip
                                else onStatusFilterChange(chip)
                            },
                            label = {
                                Text(if (me.isGuru && chip != "Semua") "Kelas $chip" else chip)
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Navy900,
                                selectedLabelColor = Color.White
                            ),
                            modifier = Modifier.testTag("module_filter_$chip")
                        )
                    }
                }
            }
        }

        if (filtered.isEmpty() && uiState.isSyncing && visibleCourses.isEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                YahidaPanel {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 18.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            strokeWidth = 2.5.dp,
                            color = yColors.gold
                        )
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = "Memuat daftar modul…",
                            style = MaterialTheme.typography.bodyMedium,
                            color = yColors.muted
                        )
                    }
                }
            }
        } else if (filtered.isEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                EmptyStatePanel(
                    icon = Icons.AutoMirrored.Rounded.MenuBook,
                    title = if (visibleCourses.isNotEmpty()) "Tidak ada hasil" else "Belum ada mapel",
                    subtitle = when {
                        visibleCourses.isNotEmpty() -> "Tidak ada mata pelajaran yang cocok. Ubah kata kunci atau pilih filter Semua."
                        me.isGuru -> "Klik Tambah untuk membuat mata pelajaran pertama."
                        else -> "Belum ada modul aktif untuk Kelas ${me.kelas}."
                    }
                )
            }
        } else {
            items(filtered, key = { it.id }) { course ->
                val activeCount = remember(course.materi) {
                    course.materi.count { it.isActive }
                }
                val courseTests = moduleTestsByCourse[course.id].orEmpty()
                val testSuffix = if (courseTests.isNotEmpty()) " · ${courseTests.size} tes" else ""
                if (me.isGuru) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { onOpenCourse(course.id) }
                            .testTag("course_card_${course.id}"),
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            1.dp,
                            if (!course.isActive) yColors.crimson.copy(alpha = 0.45f) else yColors.line
                        ),
                        tonalElevation = 1.dp
                    ) {
                        Row(
                            modifier = Modifier
                                .padding(horizontal = 14.dp, vertical = 12.dp)
                                .alpha(if (course.isActive) 1f else 0.78f),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(yColors.surfaceElevated)
                                    .border(1.dp, yColors.line, RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                                    contentDescription = null,
                                    tint = if (yColors.isDark) yColors.gold else yColors.ink,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = course.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = yColors.ink,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = "Kelas ${course.kelas} · ${course.cat} · $activeCount/${course.materi.size} materi$testSuffix",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = yColors.muted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            YahidaActiveSwitch(
                                checked = course.isActive,
                                onCheckedChange = { checked -> onToggleCourseActive(course.id, checked) },
                                testTag = "course_active_switch_${course.id}"
                            )
                        }
                    }
                } else {
                    val pct = remember(course, snapshot.progressByUser, me.id) {
                        LmsHelpers.courseProgressPct(snapshot, me.id, course)
                    }
                    val doneCount = remember(course, snapshot.progressByUser, me.id) {
                        val activeList = LmsHelpers.activeMateriList(course, isGuru = false)
                        LmsHelpers.doneMateriIds(snapshot, me.id, course.id)
                            .count { id -> activeList.any { it.id == id } }
                    }

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { onOpenCourse(course.id) }
                            .testTag("course_card_${course.id}"),
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, yColors.line),
                        tonalElevation = 1.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(yColors.surfaceElevated)
                                    .border(1.dp, yColors.line, RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                                    contentDescription = null,
                                    tint = if (yColors.isDark) yColors.gold else yColors.ink,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = course.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = yColors.ink,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    StatusBadge(text = course.cat, tone = BadgeTone.GOLD)
                                }
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = when {
                                        activeCount == 0 -> "Kelas ${course.kelas} · belum ada materi$testSuffix"
                                        pct == 100 -> "Kelas ${course.kelas} · semua $activeCount materi selesai$testSuffix"
                                        else -> "Kelas ${course.kelas} · $doneCount/$activeCount materi selesai$testSuffix"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = yColors.muted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(Modifier.width(10.dp))
                            AnimatedProgressRing(progressPct = pct, size = 44.dp)
                        }
                    }
                }
            }
        }
    }

    if (showCourseDialog) {
        CourseEditorDialog(
            course = null,
            busy = uiState.actionBusy,
            onDismiss = { showCourseDialog = false },
            onSave = { name, cat, kelas, isActive ->
                onSaveCourse(null, name, cat, kelas, isActive) { showCourseDialog = false }
            },
            onDelete = null
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CourseDetailScreen(
    uiState: AppUiState,
    courseId: String,
    onBack: () -> Unit,
    onSelectMateri: (String) -> Unit,
    onToggleMateriDone: (courseId: String, materiId: String) -> Unit,
    onTickMateriStudy: (materiId: String, videoActive: Boolean, slideActive: Boolean, pdfActive: Boolean) -> Unit,
    onRecordMateriMediaOpened: (materiId: String, kind: StudyMediaKind) -> Unit,
    onCreditMateriExternalView: (materiId: String, kind: StudyMediaKind, awaySeconds: Int) -> Unit,
    onRecordMateriVideoProgress: (materiId: String, positionMs: Long, durationMs: Long, isPlaying: Boolean, completed: Boolean) -> Unit,
    onRecordMateriAudioProgress: (materiId: String, positionMs: Long, durationMs: Long, isPlaying: Boolean, completed: Boolean) -> Unit,
    onToggleCourseActive: (courseId: String, active: Boolean) -> Unit,
    onToggleMateriActive: (materiId: String, active: Boolean) -> Unit,
    onSaveCourse: (id: String?, name: String, cat: String, kelas: String, isActive: Boolean, onDone: () -> Unit) -> Unit,
    onDeleteCourse: (id: String, onDone: () -> Unit) -> Unit,
    onSaveMateri: (
        courseId: String,
        materiId: String?,
        title: String,
        video: String,
        pdfUrl: String,
        slideUrl: String,
        imageUrl: String,
        audioUrl: String,
        isActive: Boolean,
        body: String,
        onDone: () -> Unit
    ) -> Unit,
    onDeleteMateri: (materiId: String, onDone: () -> Unit) -> Unit,
    onStartOrResumeExam: (String) -> Unit,
    onLoadExamReview: (examId: String, userId: String?) -> Unit,
    onToggleExamActive: (examId: String, active: Boolean) -> Unit,
    onSaveExam: (
        id: String?, title: String, courseId: String, openDate: String,
        untilDate: String, durText: String, rev: Boolean, qsText: String,
        isLocked: Boolean, isModuleTest: Boolean, onDone: () -> Unit
    ) -> Unit,
    onDeleteExam: (id: String, onDone: () -> Unit) -> Unit,
    onToast: (String) -> Unit
) {
    val me = uiState.currentUser ?: return
    val snapshot = uiState.snapshot
    val yColors = YahidaTheme.colors
    val context = LocalContext.current

    val course = remember(snapshot.courses, courseId) {
        snapshot.courses.firstOrNull { it.id == courseId }
    }
    if (course == null || (!me.isGuru && !course.isActive)) {
        Column(modifier = Modifier.padding(16.dp)) {
            EmptyStatePanel(
                icon = Icons.AutoMirrored.Rounded.MenuBook,
                title = "Mapel tidak tersedia",
                subtitle = if (course != null && !course.isActive) "Modul ini sedang dinonaktifkan oleh guru." else "Mata pelajaran ini tidak tersedia.",
                action = {
                    GoldPrimaryButton(text = "Kembali", onClick = onBack)
                }
            )
        }
        return
    }

    val materiList = remember(course, me.isGuru) {
        LmsHelpers.activeMateriList(course, me.isGuru)
    }
    val doneSet = remember(snapshot.progressByUser, me.id, course.id) {
        LmsHelpers.doneMateriIds(snapshot, me.id, course.id)
    }
    val firstUnlocked = remember(materiList, doneSet, me.isGuru) {
        if (me.isGuru) materiList.size
        else {
            val idx = materiList.indexOfFirst { it.id !in doneSet }
            if (idx < 0) materiList.size else idx
        }
    }
    val canAccess = remember(me.isGuru, firstUnlocked) {
        { idx: Int -> me.isGuru || idx <= firstUnlocked }
    }
    val activeMateri = remember(materiList, uiState.selectedMateriId, firstUnlocked) {
        materiList.firstOrNull { it.id == uiState.selectedMateriId }
            ?: materiList.getOrNull(if (firstUnlocked < materiList.size) firstUnlocked else 0)
    }
    val activeIdx = remember(materiList, activeMateri?.id) {
        activeMateri?.let { m -> materiList.indexOfFirst { it.id == m.id } } ?: -1
    }

    val moduleTests = remember(snapshot.exams, course.id, me.isGuru) {
        LmsHelpers.moduleTestsForCourse(snapshot, course.id, me.isGuru)
    }
    val (doneActiveCount, totalActiveCount) = remember(course, snapshot.progressByUser, me.id) {
        LmsHelpers.moduleMateriDoneAndTotal(snapshot, me.id, course)
    }
    val allMateriCompleted = totalActiveCount > 0 && doneActiveCount >= totalActiveCount
    val myResultByExam = remember(snapshot.results, me.id, me.isGuru) {
        if (me.isGuru) emptyMap()
        else snapshot.results.filter { it.userId == me.id }.associateBy { it.examId }
    }
    val resultCountByExam = remember(snapshot.results, me.isGuru) {
        if (me.isGuru) snapshot.results.groupingBy { it.examId }.eachCount() else emptyMap()
    }
    val today = remember { DateUtils.todayIso() }

    var showEditCourse by remember { mutableStateOf(false) }
    var editingMateri by remember { mutableStateOf<Pair<Boolean, Materi?>>(false to null) }
    var mediaViewer by remember { mutableStateOf<Triple<String, String, StudyMediaKind>?>(null) }
    var zoomImage by remember { mutableStateOf<Pair<String, String>?>(null) }
    var fullscreenReaderMateri by remember { mutableStateOf<Materi?>(null) }
    var detailTab by rememberSaveable(course.id) { mutableIntStateOf(0) }
    var playInlineVideoForMateriId by remember(course.id) { mutableStateOf<String?>(null) }
    var showInlineSlideForMateriId by remember(course.id) { mutableStateOf<String?>(null) }
    var pendingExternalView by remember { mutableStateOf<Triple<String, StudyMediaKind, Long>?>(null) }

    val lifecycleOwner = LocalLifecycleOwner.current
    var isResumed by remember {
        mutableStateOf(lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED))
    }
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> {
                    isResumed = true
                    pendingExternalView?.let { (matId, kind, startedAt) ->
                        val awaySec = ((System.currentTimeMillis() - startedAt) / 1000L).toInt()
                        if (awaySec >= 2) {
                            onCreditMateriExternalView(matId, kind, awaySec)
                        }
                        pendingExternalView = null
                    }
                }
                Lifecycle.Event.ON_PAUSE -> {
                    isResumed = false
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val isReaderTabActive = materiList.isNotEmpty() && !me.isGuru && detailTab == 0
    val trackedMateri = fullscreenReaderMateri ?: if (isReaderTabActive) activeMateri else null
    val trackedMateriDone = trackedMateri?.id?.let { it in doneSet } ?: false

    LaunchedEffect(
        me.isGuru,
        isResumed,
        trackedMateri?.id,
        trackedMateriDone,
        playInlineVideoForMateriId,
        showInlineSlideForMateriId,
        mediaViewer
    ) {
        val target = trackedMateri ?: return@LaunchedEffect
        if (me.isGuru || !isResumed || trackedMateriDone) return@LaunchedEffect
        val targetId = target.id
        val videoActive = playInlineVideoForMateriId == targetId || mediaViewer?.third == StudyMediaKind.VIDEO
        val slideActive = showInlineSlideForMateriId == targetId || mediaViewer?.third == StudyMediaKind.SLIDE
        val pdfActive = mediaViewer?.third == StudyMediaKind.PDF
        while (true) {
            delay(1000L)
            onTickMateriStudy(targetId, videoActive, slideActive, pdfActive)
        }
    }

    var pendingStartTest by remember { mutableStateOf<Exam?>(null) }
    var reviewTest by remember { mutableStateOf<Exam?>(null) }
    var teacherTestResults by remember { mutableStateOf<Exam?>(null) }
    var editingTest by remember { mutableStateOf<Pair<Boolean, Exam?>>(false to null) }

    val coursePct = remember(course, snapshot.progressByUser, me.id) {
        LmsHelpers.courseProgressPct(snapshot, me.id, course)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("course_detail_list"),
        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        item(key = "header") {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("course_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Kembali ke daftar mapel",
                            tint = yColors.ink
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = course.name,
                            style = MaterialTheme.typography.titleLarge,
                            color = yColors.ink,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Kelas ${course.kelas} · ${course.cat} · ${materiList.size} materi",
                            style = MaterialTheme.typography.bodySmall,
                            color = yColors.muted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (me.isGuru) {
                        IconButton(
                            onClick = { showEditCourse = true },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("edit_course_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = "Edit mata pelajaran",
                                tint = yColors.goldInk
                            )
                        }
                        YahidaActiveSwitch(
                            checked = course.isActive,
                            onCheckedChange = { onToggleCourseActive(course.id, it) },
                            testTag = "detail_course_active_switch"
                        )
                    } else {
                        Spacer(Modifier.width(8.dp))
                        AnimatedProgressRing(progressPct = coursePct, size = 44.dp)
                    }
                }

                if (me.isGuru) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        GoldPrimaryButton(
                            text = "Materi",
                            icon = Icons.Rounded.Add,
                            onClick = { editingMateri = true to null },
                            modifier = Modifier.weight(1f),
                            testTag = "add_materi_button"
                        )
                        SecondaryOutlineButton(
                            text = "Buat Tes",
                            icon = Icons.Rounded.Add,
                            onClick = { editingTest = true to null },
                            modifier = Modifier.weight(1f),
                            testTag = "add_module_test_button_top"
                        )
                    }
                    val guruTabs = remember(materiList.size, moduleTests.size) {
                        if (materiList.isNotEmpty()) {
                            listOf(
                                "Materi (${materiList.size})" to "guru_tab_materi",
                                "Tes (${moduleTests.size})" to "guru_tab_tes",
                                "Pratinjau" to "guru_tab_pratinjau"
                            )
                        } else {
                            listOf(
                                "Materi (0)" to "guru_tab_materi",
                                "Tes (${moduleTests.size})" to "guru_tab_tes"
                            )
                        }
                    }
                    val activeGuruTab = detailTab.coerceIn(0, guruTabs.lastIndex)
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        guruTabs.forEachIndexed { idx, (label, tag) ->
                            SegmentedButton(
                                selected = activeGuruTab == idx,
                                onClick = { detailTab = idx },
                                shape = SegmentedButtonDefaults.itemShape(index = idx, count = guruTabs.size),
                                modifier = Modifier.testTag(tag)
                            ) {
                                Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                } else if (materiList.isNotEmpty()) {
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        listOf("Materi Aktif", "Daftar (${materiList.size})").forEachIndexed { idx, label ->
                            SegmentedButton(
                                selected = detailTab == idx,
                                onClick = { detailTab = idx },
                                shape = SegmentedButtonDefaults.itemShape(index = idx, count = 2)
                            ) {
                                Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            }
        }

        val activeGuruTab = if (materiList.isNotEmpty()) detailTab.coerceIn(0, 2) else detailTab.coerceIn(0, 1)

        if (materiList.isEmpty()) {
            if (!me.isGuru || activeGuruTab == 0) {
                item(key = "empty_materi") {
                    EmptyStatePanel(
                        icon = Icons.AutoMirrored.Rounded.MenuBook,
                        title = "Belum ada materi",
                        subtitle = if (me.isGuru) "Tambahkan materi pertama untuk mapel ini." else "Guru belum menambahkan materi aktif."
                    )
                }
            }
            if ((me.isGuru && activeGuruTab == 1) || (!me.isGuru && moduleTests.isNotEmpty())) {
                item(key = "module_tests_section_empty") {
                    ModuleTestsSection(
                        isGuru = me.isGuru,
                        tests = moduleTests,
                        allMateriCompleted = allMateriCompleted,
                        doneActiveCount = doneActiveCount,
                        totalActiveCount = totalActiveCount,
                        today = today,
                        myResultByExam = myResultByExam,
                        resultCountByExam = resultCountByExam,
                        attempts = snapshot.attempts,
                        meId = me.id,
                        actionBusy = uiState.actionBusy,
                        onCreateTest = { editingTest = true to null },
                        onTeacherOpenResults = { test ->
                            onLoadExamReview(test.id, null)
                            teacherTestResults = test
                        },
                        onToggleTestActive = onToggleExamActive,
                        onStudentClickTest = { test, res, hasAttempt, isOpen, unlocked ->
                            val isClosed = test.isActive && !isOpen && test.until.isNotBlank() && today > test.until
                            when {
                                res != null -> {
                                    onLoadExamReview(test.id, me.id)
                                    reviewTest = test
                                }
                                !unlocked -> onToast("Selesaikan semua materi dulu ($doneActiveCount/$totalActiveCount)")
                                hasAttempt -> onStartOrResumeExam(test.id)
                                isOpen -> pendingStartTest = test
                                isClosed -> onToast("Tes pemahaman sudah ditutup")
                                else -> onToast("Tes dibuka ${DateUtils.formatShortDate(test.date)}")
                            }
                        }
                    )
                }
            }
        } else {
            val showList = (me.isGuru && activeGuruTab == 0) || (!me.isGuru && detailTab == 1)
            val showTestsForGuru = me.isGuru && activeGuruTab == 1
            val showReader = (me.isGuru && activeGuruTab == 2) || (!me.isGuru && detailTab == 0)
            if (showList) {
                item(key = "materi_list") {
                    YahidaPanel(contentPadding = PaddingValues(10.dp)) {
                        Column {
                            materiList.forEachIndexed { idx, item ->
                                key(item.id) {
                                    val isSelected = item.id == activeMateri?.id
                                    val isDone = !me.isGuru && item.id in doneSet
                                    val unlocked = canAccess(idx)
                                    val tags = listOfNotNull(
                                        item.video.takeIf { it.isNotBlank() }?.let { "Video" },
                                        item.slideUrl.takeIf { it.isNotBlank() }?.let { "Slide" },
                                        item.imageUrl.takeIf { it.isNotBlank() }?.let { "Gambar" },
                                        item.audioUrl.takeIf { it.isNotBlank() }?.let { "Audio" },
                                        item.pdf.takeIf { it.isNotBlank() }?.let { "PDF" }
                                    ).joinToString(" · ")

                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(if (isSelected) yColors.goldSoft else Color.Transparent)
                                            .alpha(if (unlocked && (item.isActive || me.isGuru)) 1f else 0.55f)
                                            .clickable {
                                                onSelectMateri(item.id)
                                                detailTab = if (me.isGuru) 2 else 0
                                            }
                                            .testTag("materi_item_${item.id}")
                                            .padding(horizontal = 10.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(24.dp)
                                                .clip(CircleShape)
                                                .background(if (isDone) yColors.emerald else Color.Transparent)
                                                .border(
                                                    1.5.dp,
                                                    if (isDone) yColors.emerald else yColors.line,
                                                    CircleShape
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            when {
                                                isDone -> Icon(
                                                    imageVector = Icons.Rounded.Check,
                                                    contentDescription = "Selesai",
                                                    tint = Color.White,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                                !unlocked -> Icon(
                                                    imageVector = Icons.Rounded.Lock,
                                                    contentDescription = "Terkunci",
                                                    tint = yColors.muted,
                                                    modifier = Modifier.size(13.dp)
                                                )
                                                else -> Text(
                                                    text = "${idx + 1}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = yColors.muted
                                                )
                                            }
                                        }
                                        Spacer(Modifier.width(10.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Text(
                                                    text = item.title,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    color = if (isSelected) yColors.ink else MaterialTheme.colorScheme.onSurface,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.weight(1f, fill = false)
                                                )
                                                if (me.isGuru && !item.isActive) {
                                                    StatusBadge(text = "Nonaktif", tone = BadgeTone.RED)
                                                }
                                            }
                                            if (tags.isNotBlank()) {
                                                Text(
                                                    text = tags,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = yColors.muted
                                                )
                                            }
                                        }
                                        if (me.isGuru) {
                                            IconButton(
                                                onClick = { editingMateri = true to item },
                                                modifier = Modifier.size(48.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Edit,
                                                    contentDescription = "Edit materi ${item.title}",
                                                    tint = yColors.goldInk,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                            YahidaActiveSwitch(
                                                checked = item.isActive,
                                                onCheckedChange = { checked -> onToggleMateriActive(item.id, checked) },
                                                testTag = "materi_active_switch_${item.id}"
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Materi Reader Panel (diperlebar agar topik nyaman dibaca)
            if (activeMateri != null && showReader) {
                item(key = "materi_reader_${activeMateri.id}") {
                    val isDone = activeMateri.id in doneSet
                    val isFullHtmlDoc = remember(activeMateri.body) {
                        HtmlContent.isFullHtmlDocument(activeMateri.body)
                    }
                    YahidaPanel(highlighted = true, contentPadding = PaddingValues(0.dp)) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 12.dp, end = 12.dp, top = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Materi ${activeIdx + 1} dari ${materiList.size}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = yColors.goldInk,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        if (activeMateri.body.isNotBlank()) {
                                            SecondaryOutlineButton(
                                                text = if (me.isGuru) "Penuh" else "Layar penuh",
                                                icon = Icons.Rounded.Fullscreen,
                                                onClick = { fullscreenReaderMateri = activeMateri },
                                                testTag = "expand_materi_reader_button"
                                            )
                                        }
                                        if (me.isGuru) {
                                            GoldPrimaryButton(
                                                text = "Edit",
                                                icon = Icons.Rounded.Edit,
                                                onClick = { editingMateri = true to activeMateri },
                                                testTag = "edit_materi_top_button"
                                            )
                                        }
                                    }
                                }
                                if (me.isGuru && !activeMateri.isActive) {
                                    StatusBadge(
                                        text = "Materi sedang dinonaktifkan (tersembunyi dari siswa)",
                                        tone = BadgeTone.RED
                                    )
                                }

                                Text(
                                    text = activeMateri.title,
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = yColors.ink
                                )
                            }

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {

                            // 1. Video block (inline player on tap + fullscreen & external fallback)
                            if (activeMateri.video.isNotBlank()) {
                                val ytId = LmsHelpers.extractYouTubeId(activeMateri.video)
                                val playInlineVideo = playInlineVideoForMateriId == activeMateri.id

                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Surface(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .aspectRatio(16f / 9f)
                                            .clip(RoundedCornerShape(14.dp))
                                            .then(
                                                if (!playInlineVideo) {
                                                    Modifier.clickable {
                                                        playInlineVideoForMateriId = activeMateri.id
                                                        onRecordMateriMediaOpened(activeMateri.id, StudyMediaKind.VIDEO)
                                                    }
                                                } else {
                                                    Modifier
                                                }
                                            )
                                            .testTag("materi_video_card"),
                                        shape = RoundedCornerShape(14.dp),
                                        color = Navy900
                                    ) {
                                        if (playInlineVideo && mediaViewer == null) {
                                            InAppWebMediaPlayer(
                                                url = activeMateri.video,
                                                autoplay = true,
                                                modifier = Modifier.fillMaxSize(),
                                                onVideoProgress = { pos, dur, playing, completed ->
                                                    if (!me.isGuru) {
                                                        onRecordMateriVideoProgress(activeMateri.id, pos, dur, playing, completed)
                                                    }
                                                }
                                            )
                                        } else {
                                            Box(
                                                modifier = Modifier.fillMaxSize(),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                if (ytId != null) {
                                                    AsyncImage(
                                                        model = "https://i.ytimg.com/vi/$ytId/hqdefault.jpg",
                                                        contentDescription = "Pratinjau video materi",
                                                        contentScale = ContentScale.Crop,
                                                        modifier = Modifier
                                                            .fillMaxSize()
                                                            .alpha(0.75f)
                                                    )
                                                }
                                                Surface(
                                                    shape = CircleShape,
                                                    color = Color.Black.copy(alpha = 0.72f)
                                                ) {
                                                    Row(
                                                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Rounded.PlayArrow,
                                                            contentDescription = "Putar video",
                                                            tint = Color.White
                                                        )
                                                        Spacer(Modifier.width(6.dp))
                                                        Text(
                                                            text = "Putar Video Materi",
                                                            style = MaterialTheme.typography.labelLarge,
                                                            color = Color.White
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        SecondaryOutlineButton(
                                            text = "Layar penuh",
                                            icon = Icons.Rounded.Fullscreen,
                                            onClick = {
                                                playInlineVideoForMateriId = null
                                                onRecordMateriMediaOpened(activeMateri.id, StudyMediaKind.VIDEO)
                                                mediaViewer = Triple(activeMateri.title, activeMateri.video, StudyMediaKind.VIDEO)
                                            },
                                            modifier = Modifier.weight(1f),
                                            testTag = "materi_video_fullscreen"
                                        )
                                        SecondaryOutlineButton(
                                            text = "Buka Luar",
                                            icon = Icons.AutoMirrored.Rounded.OpenInNew,
                                            onClick = {
                                                onRecordMateriMediaOpened(activeMateri.id, StudyMediaKind.VIDEO)
                                                pendingExternalView = Triple(activeMateri.id, StudyMediaKind.VIDEO, System.currentTimeMillis())
                                                openExternalUrl(context, activeMateri.video)
                                            },
                                            modifier = Modifier.weight(1f),
                                            testTag = "materi_video_external"
                                        )
                                    }
                                }
                            }

                            // 2. Slide PowerPoint Block
                            if (activeMateri.slideUrl.isNotBlank()) {
                                val showInlineSlide = showInlineSlideForMateriId == activeMateri.id
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = yColors.surfaceElevated,
                                    border = BorderStroke(1.dp, yColors.line),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Box(
                                                modifier = Modifier
                                                    .size(38.dp)
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .background(yColors.goldSoft),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Slideshow,
                                                    contentDescription = null,
                                                    tint = yColors.goldInk
                                                )
                                            }
                                            Spacer(Modifier.width(10.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "Slide Presentasi PowerPoint",
                                                    style = MaterialTheme.typography.titleSmall,
                                                    color = yColors.ink
                                                )
                                                Text(
                                                    text = "Google Slides, PowerPoint, atau Canva",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = yColors.muted
                                                )
                                            }
                                        }

                                        if (showInlineSlide && mediaViewer == null) {
                                            InAppWebMediaPlayer(
                                                url = activeMateri.slideUrl,
                                                autoplay = false,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .aspectRatio(16f / 10f)
                                                    .clip(RoundedCornerShape(12.dp))
                                            )
                                        }

                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            GoldPrimaryButton(
                                                text = if (showInlineSlide) "Tutup Preview" else "Lihat Slide",
                                                icon = Icons.Rounded.Slideshow,
                                                onClick = {
                                                    val nextShow = !showInlineSlide
                                                    showInlineSlideForMateriId = if (nextShow) activeMateri.id else null
                                                    if (nextShow) {
                                                        onRecordMateriMediaOpened(activeMateri.id, StudyMediaKind.SLIDE)
                                                    }
                                                },
                                                modifier = Modifier.weight(1f),
                                                testTag = "toggle_inline_slide"
                                            )
                                            SecondaryOutlineButton(
                                                text = "Layar penuh",
                                                icon = Icons.Rounded.Fullscreen,
                                                onClick = {
                                                    showInlineSlideForMateriId = null
                                                    onRecordMateriMediaOpened(activeMateri.id, StudyMediaKind.SLIDE)
                                                    mediaViewer = Triple(
                                                        "${activeMateri.title} · Slide",
                                                        activeMateri.slideUrl,
                                                        StudyMediaKind.SLIDE
                                                    )
                                                },
                                                testTag = "open_slide_fullscreen"
                                            )
                                        }
                                        SecondaryOutlineButton(
                                            text = "Buka Slide di Browser",
                                            icon = Icons.AutoMirrored.Rounded.OpenInNew,
                                            onClick = {
                                                onRecordMateriMediaOpened(activeMateri.id, StudyMediaKind.SLIDE)
                                                pendingExternalView = Triple(activeMateri.id, StudyMediaKind.SLIDE, System.currentTimeMillis())
                                                openExternalUrl(context, activeMateri.slideUrl)
                                            },
                                            modifier = Modifier.fillMaxWidth(),
                                            testTag = "open_slide_external"
                                        )
                                    }
                                }
                            }

                            // 3. Gambar Block (with Pinch-to-Zoom Lightbox)
                            if (activeMateri.imageUrl.isNotBlank()) {
                                val resolvedImg = remember(activeMateri.imageUrl) {
                                    resolveDirectImageUrl(activeMateri.imageUrl)
                                }
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = yColors.surfaceElevated,
                                    border = BorderStroke(1.dp, yColors.line),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Rounded.Image,
                                                contentDescription = null,
                                                tint = yColors.goldInk
                                            )
                                            Spacer(Modifier.width(8.dp))
                                            Text(
                                                text = "Gambar Ilustrasi Materi",
                                                style = MaterialTheme.typography.titleSmall,
                                                color = yColors.ink
                                            )
                                        }

                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .heightIn(min = 160.dp, max = 260.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(Navy900)
                                                .clickable {
                                                    onRecordMateriMediaOpened(activeMateri.id, StudyMediaKind.IMAGE)
                                                    zoomImage = activeMateri.title to activeMateri.imageUrl
                                                }
                                                .testTag("materi_image_preview")
                                        ) {
                                            AsyncImage(
                                                model = resolvedImg,
                                                contentDescription = "Gambar materi ${activeMateri.title}",
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                            Surface(
                                                shape = CircleShape,
                                                color = Color.Black.copy(alpha = 0.65f),
                                                modifier = Modifier
                                                    .align(Alignment.BottomEnd)
                                                    .padding(10.dp)
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.ZoomIn,
                                                        contentDescription = null,
                                                        tint = Color.White,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                    Spacer(Modifier.width(4.dp))
                                                    Text(
                                                        text = "Perbesar",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = Color.White
                                                    )
                                                }
                                            }
                                        }

                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            GoldPrimaryButton(
                                                text = "Perbesar Gambar",
                                                icon = Icons.Rounded.ZoomIn,
                                                onClick = {
                                                    onRecordMateriMediaOpened(activeMateri.id, StudyMediaKind.IMAGE)
                                                    zoomImage = activeMateri.title to activeMateri.imageUrl
                                                },
                                                modifier = Modifier.weight(1f),
                                                testTag = "open_image_zoom"
                                            )
                                            SecondaryOutlineButton(
                                                text = "Browser",
                                                icon = Icons.AutoMirrored.Rounded.OpenInNew,
                                                onClick = {
                                                    onRecordMateriMediaOpened(activeMateri.id, StudyMediaKind.IMAGE)
                                                    pendingExternalView = Triple(activeMateri.id, StudyMediaKind.IMAGE, System.currentTimeMillis())
                                                    openExternalUrl(context, activeMateri.imageUrl)
                                                },
                                                testTag = "open_image_external"
                                            )
                                        }
                                    }
                                }
                            }

                            // 4. Studio Audio Player Block
                            if (activeMateri.audioUrl.isNotBlank()) {
                                PremiumAudioPlayer(
                                    url = activeMateri.audioUrl,
                                    title = "Audio · ${activeMateri.title}",
                                    onPlaybackTick = { pos, dur, playing ->
                                        onRecordMateriAudioProgress(activeMateri.id, pos, dur, playing, false)
                                    },
                                    onAudioCompleted = { dur ->
                                        onRecordMateriAudioProgress(activeMateri.id, dur, dur, false, true)
                                    },
                                    onOpenExternal = {
                                        pendingExternalView = Triple(activeMateri.id, StudyMediaKind.AUDIO, System.currentTimeMillis())
                                    }
                                )
                            }

                            }

                            // 5. Body text (dokumen HTML penuh mengisi seluruh lebar kartu agar lega dibaca)
                            if (activeMateri.body.isNotBlank()) {
                                MateriBodyContent(
                                    body = activeMateri.body,
                                    clipFullDocument = false,
                                    modifier = if (isFullHtmlDoc) {
                                        Modifier.fillMaxWidth()
                                    } else {
                                        Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp)
                                    }
                                )
                            }

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 12.dp, end = 12.dp, bottom = 14.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {

                            // 6. PDF block
                            if (activeMateri.pdf.isNotBlank()) {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = yColors.surfaceElevated,
                                    border = BorderStroke(1.dp, yColors.line),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Rounded.PictureAsPdf,
                                                contentDescription = null,
                                                tint = yColors.crimson
                                            )
                                            Spacer(Modifier.width(10.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "Dokumen PDF Materi",
                                                    style = MaterialTheme.typography.titleSmall,
                                                    color = yColors.ink
                                                )
                                                if (activeMateri.pdfName.isNotBlank()) {
                                                    Text(
                                                        text = activeMateri.pdfName,
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = yColors.muted
                                                    )
                                                }
                                            }
                                        }
                                        Spacer(Modifier.height(10.dp))
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            GoldPrimaryButton(
                                                text = "Baca PDF",
                                                onClick = {
                                                    onRecordMateriMediaOpened(activeMateri.id, StudyMediaKind.PDF)
                                                    mediaViewer = Triple(activeMateri.title, activeMateri.pdf, StudyMediaKind.PDF)
                                                },
                                                modifier = Modifier.weight(1f),
                                                testTag = "open_pdf_inapp"
                                            )
                                            SecondaryOutlineButton(
                                                text = "Browser",
                                                onClick = {
                                                    onRecordMateriMediaOpened(activeMateri.id, StudyMediaKind.PDF)
                                                    pendingExternalView = Triple(activeMateri.id, StudyMediaKind.PDF, System.currentTimeMillis())
                                                    openExternalUrl(context, activeMateri.pdf)
                                                },
                                                testTag = "open_pdf_external"
                                            )
                                        }
                                    }
                                }
                            }

                            val activeStudyStatus = if (!me.isGuru && !isDone) {
                                val prog = uiState.studyProgressByMateriId[activeMateri.id] ?: MateriStudyProgress()
                                remember(activeMateri, prog) {
                                    StudyProtection.evaluate(activeMateri, prog)
                                }
                            } else null

                            if (activeStudyStatus != null) {
                                StudyProtectionCard(status = activeStudyStatus)
                            }

                            HorizontalDivider(color = yColors.line)

                            // Bottom Actions
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                if (me.isGuru) {
                                    GoldPrimaryButton(
                                        text = "Edit materi",
                                        icon = Icons.Rounded.Edit,
                                        onClick = { editingMateri = true to activeMateri },
                                        modifier = Modifier.weight(1f),
                                        testTag = "edit_materi_button"
                                    )
                                } else {
                                    if (isDone) {
                                        SecondaryOutlineButton(
                                            text = "Batalkan selesai",
                                            onClick = { onToggleMateriDone(course.id, activeMateri.id) },
                                            modifier = Modifier.weight(1f),
                                            testTag = "toggle_done_button"
                                        )
                                    } else if (activeStudyStatus == null || activeStudyStatus.canMarkDone) {
                                        GoldPrimaryButton(
                                            text = "Tandai selesai",
                                            icon = Icons.Rounded.Check,
                                            onClick = { onToggleMateriDone(course.id, activeMateri.id) },
                                            modifier = Modifier.weight(1f),
                                            testTag = "toggle_done_button"
                                        )
                                    } else {
                                        val pct = (activeStudyStatus.overallProgress * 100f).toInt()
                                        SecondaryOutlineButton(
                                            text = "Pelajari dulu ($pct%)",
                                            icon = Icons.Rounded.Lock,
                                            onClick = { onToast(activeStudyStatus.blockingMessage) },
                                            modifier = Modifier.weight(1f),
                                            testTag = "toggle_done_button"
                                        )
                                    }

                                    if (activeIdx in 0 until materiList.lastIndex) {
                                        val nextMateri = materiList[activeIdx + 1]
                                        val nextUnlocked = canAccess(activeIdx + 1)
                                        SecondaryOutlineButton(
                                            text = if (nextUnlocked) "Berikutnya" else "Terkunci",
                                            icon = if (nextUnlocked) Icons.AutoMirrored.Rounded.ArrowForward else Icons.Rounded.Lock,
                                            enabled = nextUnlocked,
                                            onClick = { onSelectMateri(nextMateri.id) },
                                            testTag = "next_materi_button"
                                        )
                                    }
                                }
                            }
                        }
                        }
                    }
                }
            }

            if (showTestsForGuru || (!me.isGuru && moduleTests.isNotEmpty())) {
                item(key = "module_tests_section") {
                    ModuleTestsSection(
                        isGuru = me.isGuru,
                        tests = moduleTests,
                        allMateriCompleted = allMateriCompleted,
                        doneActiveCount = doneActiveCount,
                        totalActiveCount = totalActiveCount,
                        today = today,
                        myResultByExam = myResultByExam,
                        resultCountByExam = resultCountByExam,
                        attempts = snapshot.attempts,
                        meId = me.id,
                        actionBusy = uiState.actionBusy,
                        onCreateTest = { editingTest = true to null },
                        onTeacherOpenResults = { test ->
                            onLoadExamReview(test.id, null)
                            teacherTestResults = test
                        },
                        onToggleTestActive = onToggleExamActive,
                        onStudentClickTest = { test, res, hasAttempt, isOpen, unlocked ->
                            val isClosed = test.isActive && !isOpen && test.until.isNotBlank() && today > test.until
                            when {
                                res != null -> {
                                    onLoadExamReview(test.id, me.id)
                                    reviewTest = test
                                }
                                !unlocked -> onToast("Selesaikan semua materi dulu ($doneActiveCount/$totalActiveCount)")
                                hasAttempt -> onStartOrResumeExam(test.id)
                                isOpen -> pendingStartTest = test
                                isClosed -> onToast("Tes pemahaman sudah ditutup")
                                else -> onToast("Tes dibuka ${DateUtils.formatShortDate(test.date)}")
                            }
                        }
                    )
                }
            }
        }
    }

    pendingStartTest?.let { test ->
        StartExamConfirmDialog(
            exam = test,
            busy = uiState.actionBusy,
            onDismiss = { pendingStartTest = null },
            onConfirm = {
                val id = test.id
                pendingStartTest = null
                onStartOrResumeExam(id)
            }
        )
    }

    reviewTest?.let { test ->
        StudentExamReviewDialog(
            snapshot = snapshot,
            meId = me.id,
            exam = test,
            onLoadExamReview = onLoadExamReview,
            onDismiss = { reviewTest = null }
        )
    }

    teacherTestResults?.let { test ->
        val freshTest = snapshot.exams.firstOrNull { it.id == test.id }
        if (freshTest == null) {
            teacherTestResults = null
        } else {
            TeacherExamResultsDialog(
                uiState = uiState,
                exam = freshTest,
                onDismiss = { teacherTestResults = null },
                onToggleActive = { active -> onToggleExamActive(freshTest.id, active) },
                onEdit = {
                    teacherTestResults = null
                    editingTest = true to freshTest
                },
                onDelete = {
                    onDeleteExam(freshTest.id) { teacherTestResults = null }
                }
            )
        }
    }

    if (editingTest.first) {
        val target = editingTest.second
        val isLocked = remember(snapshot.attempts, snapshot.results, target?.id) {
            target != null && LmsHelpers.isExamUsed(snapshot, target.id)
        }
        val editorCourses = remember(snapshot.courses, me) {
            LmsHelpers.visibleCourses(snapshot, me)
        }
        ExamEditorDialog(
            courses = editorCourses,
            exam = target,
            isLocked = isLocked,
            busy = uiState.actionBusy,
            isModuleTest = true,
            fixedCourseId = course.id,
            onDismiss = { editingTest = false to null },
            onSave = { title, cId, open, until, dur, rev, qsText ->
                onSaveExam(target?.id, title, cId, open, until, dur, rev, qsText, isLocked, true) {
                    editingTest = false to null
                    if (me.isGuru) detailTab = 1
                }
            }
        )
    }

    if (showEditCourse) {
        CourseEditorDialog(
            course = course,
            busy = uiState.actionBusy,
            onDismiss = { showEditCourse = false },
            onSave = { name, cat, kelas, isActive ->
                onSaveCourse(course.id, name, cat, kelas, isActive) { showEditCourse = false }
            },
            onDelete = {
                onDeleteCourse(course.id) { showEditCourse = false }
            }
        )
    }

    if (editingMateri.first) {
        MateriEditorDialog(
            courseName = "Kelas ${course.kelas} · ${course.name}",
            materi = editingMateri.second,
            busy = uiState.actionBusy,
            onDismiss = { editingMateri = false to null },
            onSave = { title, video, pdfUrl, slideUrl, imageUrl, audioUrl, isActive, body ->
                onSaveMateri(
                    course.id,
                    editingMateri.second?.id,
                    title,
                    video,
                    pdfUrl,
                    slideUrl,
                    imageUrl,
                    audioUrl,
                    isActive,
                    body
                ) {
                    editingMateri = false to null
                }
            },
            onDelete = editingMateri.second?.let { m ->
                {
                    onDeleteMateri(m.id) { editingMateri = false to null }
                }
            }
        )
    }

    mediaViewer?.let { (title, url, kind) ->
        val viewerMateriId = activeMateri?.id
        MediaViewerDialog(
            title = title,
            url = url,
            onDismiss = { mediaViewer = null },
            onOpenExternal = viewerMateriId?.let { mId ->
                { pendingExternalView = Triple(mId, kind, System.currentTimeMillis()) }
            },
            onVideoProgress = if (!me.isGuru && kind == StudyMediaKind.VIDEO && viewerMateriId != null) {
                { pos, dur, playing, completed ->
                    onRecordMateriVideoProgress(viewerMateriId, pos, dur, playing, completed)
                }
            } else null
        )
    }

    zoomImage?.let { (title, url) ->
        ZoomableImageDialog(
            title = title,
            url = url,
            onDismiss = { zoomImage = null }
        )
    }

    fullscreenReaderMateri?.let { targetMateri ->
        val targetIdx = materiList.indexOfFirst { it.id == targetMateri.id }
        val targetDone = targetMateri.id in doneSet
        val nextItem = materiList.getOrNull(targetIdx + 1)
        val nextUnlocked = targetIdx >= 0 && nextItem != null && canAccess(targetIdx + 1)
        val fullscreenStudyStatus = if (!me.isGuru && !targetDone) {
            val prog = uiState.studyProgressByMateriId[targetMateri.id] ?: MateriStudyProgress()
            remember(targetMateri, prog) {
                StudyProtection.evaluate(targetMateri, prog)
            }
        } else null
        MateriFullscreenReaderDialog(
            courseName = course.name,
            materi = targetMateri,
            indexLabel = if (targetIdx >= 0) "Materi ${targetIdx + 1} dari ${materiList.size}" else course.name,
            isGuru = me.isGuru,
            isDone = targetDone,
            studyStatus = fullscreenStudyStatus,
            hasNext = nextItem != null,
            nextUnlocked = nextUnlocked,
            onDismiss = { fullscreenReaderMateri = null },
            onEdit = {
                fullscreenReaderMateri = null
                editingMateri = true to targetMateri
            },
            onToggleDone = { onToggleMateriDone(course.id, targetMateri.id) },
            onBlockedToggle = onToast,
            onNext = {
                if (nextItem != null && nextUnlocked) {
                    onSelectMateri(nextItem.id)
                    fullscreenReaderMateri = nextItem
                }
            }
        )
    }
}

@Composable
private fun StudyProtectionCard(
    status: StudyChecklistStatus,
    modifier: Modifier = Modifier
) {
    val yColors = YahidaTheme.colors
    val pct = (status.overallProgress * 100f).toInt()
    val containerBg = if (status.canMarkDone) yColors.emeraldSoft else yColors.goldSoft.copy(alpha = 0.72f)
    val containerBorder = if (status.canMarkDone) yColors.emerald.copy(alpha = 0.4f) else yColors.goldInk.copy(alpha = 0.3f)
    val accent = if (status.canMarkDone) yColors.emerald else yColors.goldInk

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("study_protection_card"),
        shape = RoundedCornerShape(14.dp),
        color = containerBg,
        border = BorderStroke(1.dp, containerBorder)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = if (status.canMarkDone) Icons.Rounded.CheckCircle else Icons.Rounded.Schedule,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (status.canMarkDone) "Syarat belajar terpenuhi" else "Syarat belajar materi",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = accent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = "$pct%",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = accent
                )
            }

            LinearProgressIndicator(
                progress = { status.overallProgress.coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(999.dp)),
                color = accent,
                trackColor = Color.White.copy(alpha = 0.45f)
            )

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                status.items.forEach { item ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = if (item.satisfied) Icons.Rounded.Check else Icons.Rounded.Schedule,
                                contentDescription = null,
                                tint = if (item.satisfied) yColors.emerald else yColors.muted,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = item.label,
                                style = MaterialTheme.typography.bodySmall,
                                color = yColors.ink,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = item.statusText,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = if (item.satisfied) yColors.emerald else yColors.muted
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MateriFullscreenReaderDialog(
    courseName: String,
    materi: Materi,
    indexLabel: String,
    isGuru: Boolean,
    isDone: Boolean,
    studyStatus: StudyChecklistStatus?,
    hasNext: Boolean,
    nextUnlocked: Boolean,
    onDismiss: () -> Unit,
    onEdit: () -> Unit,
    onToggleDone: () -> Unit,
    onBlockedToggle: (String) -> Unit,
    onNext: () -> Unit
) {
    val yColors = YahidaTheme.colors
    val isHtml = remember(materi.body) { HtmlContent.looksLikeHtml(materi.body) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        BackHandler { onDismiss() }
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding(),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Surface(color = MaterialTheme.colorScheme.surfaceContainerLow) {
                    Column {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 6.dp, end = 8.dp, top = 6.dp, bottom = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = onDismiss,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("fullscreen_reader_close")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.FullscreenExit,
                                    contentDescription = "Keluar dari layar penuh",
                                    tint = yColors.ink
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = materi.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = yColors.ink,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "$courseName · $indexLabel",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = yColors.muted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (isGuru) {
                                IconButton(
                                    onClick = onEdit,
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Edit,
                                        contentDescription = "Edit materi",
                                        tint = yColors.goldInk
                                    )
                                }
                            }
                            IconButton(
                                onClick = onDismiss,
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Tutup",
                                    tint = yColors.ink
                                )
                            }
                        }
                        HorizontalDivider(color = yColors.line)
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    if (isHtml) {
                        MateriBodyContent(
                            body = materi.body,
                            fillHeight = true,
                            enableZoom = true,
                            clipFullDocument = false,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .padding(horizontal = 18.dp, vertical = 16.dp)
                        ) {
                            MateriBodyContent(body = materi.body)
                        }
                    }
                }

                if (!isGuru) {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        tonalElevation = 2.dp
                    ) {
                        Column {
                            HorizontalDivider(color = yColors.line)
                            if (!isDone && studyStatus != null && !studyStatus.canMarkDone) {
                                val nextPending = studyStatus.items.firstOrNull { !it.satisfied }
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(start = 14.dp, end = 14.dp, top = 8.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    if (nextPending != null) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = nextPending.label,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = yColors.ink,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Spacer(Modifier.width(8.dp))
                                            Text(
                                                text = nextPending.statusText,
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = yColors.goldInk
                                            )
                                        }
                                    }
                                    LinearProgressIndicator(
                                        progress = { studyStatus.overallProgress.coerceIn(0f, 1f) },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(4.dp)
                                            .clip(RoundedCornerShape(999.dp)),
                                        color = yColors.goldInk,
                                        trackColor = yColors.goldSoft
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (isDone) {
                                    SecondaryOutlineButton(
                                        text = "Batalkan selesai",
                                        onClick = onToggleDone,
                                        modifier = Modifier.weight(1f)
                                    )
                                } else if (studyStatus == null || studyStatus.canMarkDone) {
                                    GoldPrimaryButton(
                                        text = "Tandai selesai",
                                        icon = Icons.Rounded.Check,
                                        onClick = onToggleDone,
                                        modifier = Modifier.weight(1f)
                                    )
                                } else {
                                    val pct = (studyStatus.overallProgress * 100f).toInt()
                                    SecondaryOutlineButton(
                                        text = "Pelajari dulu ($pct%)",
                                        icon = Icons.Rounded.Lock,
                                        onClick = { onBlockedToggle(studyStatus.blockingMessage) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                if (hasNext) {
                                    SecondaryOutlineButton(
                                        text = if (nextUnlocked) "Berikutnya" else "Terkunci",
                                        icon = if (nextUnlocked) Icons.AutoMirrored.Rounded.ArrowForward else Icons.Rounded.Lock,
                                        enabled = nextUnlocked,
                                        onClick = onNext
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ModuleTestsSection(
    isGuru: Boolean,
    tests: List<Exam>,
    allMateriCompleted: Boolean,
    doneActiveCount: Int,
    totalActiveCount: Int,
    today: String,
    myResultByExam: Map<String, com.example.domain.model.ExamResult>,
    resultCountByExam: Map<String, Int>,
    attempts: Map<String, com.example.domain.model.ExamAttempt>,
    meId: String,
    actionBusy: Boolean,
    onCreateTest: () -> Unit,
    onTeacherOpenResults: (Exam) -> Unit,
    onToggleTestActive: (String, Boolean) -> Unit,
    onStudentClickTest: (
        test: Exam,
        res: com.example.domain.model.ExamResult?,
        hasAttempt: Boolean,
        isOpen: Boolean,
        unlocked: Boolean
    ) -> Unit
) {
    val yColors = YahidaTheme.colors
    YahidaPanel(
        highlighted = !isGuru && allMateriCompleted && tests.any { myResultByExam[it.id] == null },
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 10.dp, bottom = 12.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (!isGuru && !allMateriCompleted) yColors.surfaceElevated else yColors.goldSoft
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = when {
                                isGuru -> Icons.Rounded.Computer
                                allMateriCompleted -> Icons.Rounded.LockOpen
                                else -> Icons.Rounded.Lock
                            },
                            contentDescription = null,
                            tint = if (!isGuru && !allMateriCompleted) yColors.muted else yColors.goldInk,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = if (isGuru) "Tes Pemahaman (${tests.size})" else "Tes Pemahaman Modul",
                        style = MaterialTheme.typography.titleMedium,
                        color = yColors.ink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (isGuru) {
                    Spacer(Modifier.width(8.dp))
                    GoldPrimaryButton(
                        text = "Buat Tes",
                        icon = Icons.Rounded.Add,
                        onClick = onCreateTest,
                        testTag = "add_module_test_button"
                    )
                }
            }

            Text(
                text = when {
                    isGuru -> "Terbuka otomatis setelah siswa selesai materi"
                    allMateriCompleted -> "Semua materi selesai · Tes siap dikerjakan"
                    totalActiveCount == 0 -> "Menunggu materi aktif tersedia"
                    else -> "Terkunci · Selesaikan $doneActiveCount/$totalActiveCount materi terlebih dahulu"
                },
                style = MaterialTheme.typography.bodySmall,
                color = if (!isGuru && allMateriCompleted) yColors.emerald else yColors.muted
            )

            if (tests.isEmpty()) {
                if (isGuru) {
                    Text(
                        text = "Belum ada tes pemahaman untuk modul ini. Klik Buat Tes untuk menambahkan soal pilihan ganda CBT.",
                        style = MaterialTheme.typography.bodySmall,
                        color = yColors.muted
                    )
                }
            } else {
                tests.forEach { test ->
                    val qCount = if (test.qs.isNotEmpty()) test.qs.size else test.qcount
                    if (isGuru) {
                        val resultCount = resultCountByExam[test.id] ?: 0
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onTeacherOpenResults(test) }
                                .testTag("module_test_row_${test.id}"),
                            shape = RoundedCornerShape(14.dp),
                            color = yColors.surfaceElevated,
                            border = BorderStroke(
                                1.dp,
                                if (!test.isActive) yColors.crimson.copy(alpha = 0.45f) else yColors.line
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .padding(horizontal = 12.dp, vertical = 10.dp)
                                    .alpha(if (test.isActive) 1f else 0.78f),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = test.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = yColors.ink,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f, fill = false)
                                        )
                                        StatusBadge(
                                            text = if (test.isActive) "Aktif" else "Nonaktif",
                                            tone = if (test.isActive) BadgeTone.GREEN else BadgeTone.RED
                                        )
                                    }
                                    Text(
                                        text = "$qCount soal · ${test.dur} mnt · $resultCount peserta",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = yColors.muted
                                    )
                                }
                                Spacer(Modifier.width(8.dp))
                                YahidaActiveSwitch(
                                    checked = test.isActive,
                                    onCheckedChange = { onToggleTestActive(test.id, it) },
                                    testTag = "module_test_switch_${test.id}"
                                )
                            }
                        }
                    } else {
                        val res = myResultByExam[test.id]
                        val hasAttempt = attempts.containsKey("${meId}_${test.id}")
                        val isOpen = test.isActive && (LmsHelpers.isExamOpen(test, today) || hasAttempt)
                        val isClosed = test.isActive && !isOpen && test.until.isNotBlank() && today > test.until
                        val unlocked = allMateriCompleted || hasAttempt || res != null

                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .alpha(if (unlocked) 1f else 0.72f)
                                .clickable(enabled = !actionBusy) {
                                    onStudentClickTest(test, res, hasAttempt, isOpen, unlocked)
                                }
                                .testTag("module_test_row_${test.id}"),
                            shape = RoundedCornerShape(14.dp),
                            color = yColors.surfaceElevated,
                            border = BorderStroke(
                                1.dp,
                                when {
                                    res != null -> yColors.emerald.copy(alpha = 0.4f)
                                    unlocked && isOpen -> yColors.gold.copy(alpha = 0.55f)
                                    else -> yColors.line
                                }
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = test.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = yColors.ink,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = when {
                                            res != null -> "${res.ok}/${res.total} benar · Ketuk untuk pembahasan"
                                            !unlocked -> "$qCount soal · ${test.dur} menit · Materi belum selesai"
                                            hasAttempt -> "Sedang berlangsung · Ketuk untuk lanjutkan"
                                            isOpen -> "$qCount soal · ${test.dur} menit · CBT siap dimulai"
                                            isClosed -> "Waktu tes sudah berakhir"
                                            else -> "Dibuka ${DateUtils.formatShortDate(test.date)}"
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = yColors.muted
                                    )
                                }
                                Spacer(Modifier.width(8.dp))
                                when {
                                    res != null -> StatusBadge("Skor ${res.score}", BadgeTone.GREEN)
                                    !unlocked -> StatusBadge("Terkunci", BadgeTone.NEUTRAL)
                                    hasAttempt -> GoldPrimaryButton(
                                        text = "Lanjutkan",
                                        enabled = !actionBusy,
                                        onClick = { onStudentClickTest(test, res, hasAttempt, isOpen, unlocked) },
                                        testTag = "start_module_test_${test.id}"
                                    )
                                    isOpen -> GoldPrimaryButton(
                                        text = "Mulai Tes",
                                        enabled = !actionBusy,
                                        onClick = { onStudentClickTest(test, res, hasAttempt, isOpen, unlocked) },
                                        testTag = "start_module_test_${test.id}"
                                    )
                                    isClosed -> StatusBadge("Ditutup", BadgeTone.RED)
                                    else -> StatusBadge("Terjadwal", BadgeTone.NEUTRAL)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CourseEditorDialog(
    course: Course?,
    busy: Boolean,
    onDismiss: () -> Unit,
    onSave: (name: String, cat: String, kelas: String, isActive: Boolean) -> Unit,
    onDelete: (() -> Unit)?
) {
    val yColors = YahidaTheme.colors
    var name by remember { mutableStateOf(course?.name.orEmpty()) }
    var cat by remember { mutableStateOf(course?.cat ?: "Agama") }
    var kelas by remember { mutableStateOf(course?.kelas ?: "VIII") }
    var isActive by remember { mutableStateOf(course?.isActive ?: true) }
    var catExpanded by remember { mutableStateOf(false) }
    var kelasExpanded by remember { mutableStateOf(false) }
    var confirmDel by remember { mutableStateOf(false) }

    FormAlertDialog(
        scrollContent = false,
        onDismissRequest = onDismiss,
        title = { Text(if (course == null) "Tambah mata pelajaran" else "Edit mata pelajaran") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nama mata pelajaran") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                ExposedDropdownMenuBox(
                    expanded = catExpanded,
                    onExpandedChange = { catExpanded = !catExpanded }
                ) {
                    OutlinedTextField(
                        value = cat,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Kategori") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(catExpanded) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                    )
                    ExposedDropdownMenu(expanded = catExpanded, onDismissRequest = { catExpanded = false }) {
                        listOf("Agama", "Bahasa", "Umum").forEach { item ->
                            DropdownMenuItem(text = { Text(item) }, onClick = { cat = item; catExpanded = false })
                        }
                    }
                }
                ExposedDropdownMenuBox(
                    expanded = kelasExpanded,
                    onExpandedChange = { kelasExpanded = !kelasExpanded }
                ) {
                    OutlinedTextField(
                        value = kelas,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Kelas") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(kelasExpanded) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                    )
                    ExposedDropdownMenu(expanded = kelasExpanded, onDismissRequest = { kelasExpanded = false }) {
                        listOf("VII", "VIII", "IX").forEach { item ->
                            DropdownMenuItem(text = { Text(item) }, onClick = { kelas = item; kelasExpanded = false })
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Aktifkan modul untuk siswa", style = MaterialTheme.typography.titleSmall)
                        Text(
                            text = if (isActive) "Modul tampil & dapat dipelajari" else "Modul disembunyikan dari siswa",
                            style = MaterialTheme.typography.bodySmall,
                            color = yColors.muted
                        )
                    }
                    YahidaActiveSwitch(
                        checked = isActive,
                        onCheckedChange = { isActive = it }
                    )
                }
                if (onDelete != null) {
                    if (!confirmDel) {
                        TextButton(onClick = { confirmDel = true }) {
                            Icon(Icons.Rounded.Delete, contentDescription = null, tint = yColors.crimson)
                            Spacer(Modifier.width(6.dp))
                            Text("Hapus mapel", color = yColors.crimson)
                        }
                    } else {
                        Text(
                            text = "Hapus mapel beserta materi, tugas, dan ujiannya?",
                            style = MaterialTheme.typography.bodySmall,
                            color = yColors.crimson
                        )
                        TextButton(onClick = onDelete, enabled = !busy) {
                            Text("Ya, hapus permanen", color = yColors.crimson)
                        }
                    }
                }
            }
        },
        confirmButton = {
            GoldPrimaryButton(
                text = "Simpan",
                enabled = !busy,
                onClick = { onSave(name, cat, kelas, isActive) }
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        }
    )
}
