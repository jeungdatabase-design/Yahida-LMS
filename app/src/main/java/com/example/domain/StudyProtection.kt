package com.example.domain

import androidx.compose.runtime.Immutable
import com.example.domain.model.Materi
import kotlin.math.roundToInt

enum class StudyMediaKind {
    VIDEO,
    AUDIO,
    PDF,
    SLIDE,
    IMAGE
}

@Immutable
data class MateriStudyPlan(
    val hasText: Boolean,
    val wordCount: Int,
    val requiredReadSeconds: Int,
    val hasVideo: Boolean,
    val requiredVideoSeconds: Int,
    val hasAudio: Boolean,
    val requiredAudioSeconds: Int,
    val hasPdf: Boolean,
    val requiredPdfSeconds: Int,
    val hasSlide: Boolean,
    val requiredSlideSeconds: Int,
    val hasImage: Boolean,
    val requiredImageSeconds: Int,
    val requiredFallbackSeconds: Int
)

@Immutable
data class MateriStudyProgress(
    val readSeconds: Int = 0,
    val videoOpened: Boolean = false,
    val videoSeconds: Int = 0,
    val videoPlayedSeconds: Int = 0,
    val videoMaxPositionMs: Long = 0L,
    val videoDurationMs: Long = 0L,
    val videoCompleted: Boolean = false,
    val videoExternalSeconds: Int = 0,
    val audioPlayedSeconds: Int = 0,
    val audioMaxPositionMs: Long = 0L,
    val audioDurationMs: Long = 0L,
    val audioCompleted: Boolean = false,
    val audioExternalSeconds: Int = 0,
    val pdfOpened: Boolean = false,
    val pdfSeconds: Int = 0,
    val slideOpened: Boolean = false,
    val slideSeconds: Int = 0,
    val imageZoomed: Boolean = false
)

@Immutable
data class StudyRequirementItem(
    val key: String,
    val label: String,
    val statusText: String,
    val progress: Float,
    val satisfied: Boolean
)

@Immutable
data class StudyChecklistStatus(
    val items: List<StudyRequirementItem>,
    val overallProgress: Float,
    val canMarkDone: Boolean,
    val blockingMessage: String
)

object StudyProtection {

    const val VIDEO_MIN_SECONDS = 15 * 60
    const val VIDEO_MIN_MILLIS = VIDEO_MIN_SECONDS * 1000L
    const val AUDIO_MIN_SECONDS = 15
    const val AUDIO_EXTERNAL_MIN_SECONDS = 10
    const val PDF_MIN_SECONDS = 5 * 60
    const val SLIDE_MIN_SECONDS = 5 * 60
    const val IMAGE_MIN_SECONDS = 3 * 60
    const val EMPTY_FALLBACK_SECONDS = 5

    fun formatClock(seconds: Int): String {
        val safe = seconds.coerceAtLeast(0)
        val mins = safe / 60
        val secs = safe % 60
        return "%02d:%02d".format(mins, secs)
    }

    fun buildPlan(materi: Materi): MateriStudyPlan {
        val hasText = materi.body.isNotBlank()
        val words = if (hasText) HtmlContent.countReadableWords(materi.body) else 0
        val readSec = if (hasText) {
            (words / 4.5f).roundToInt().coerceIn(10, 45)
        } else {
            0
        }
        return MateriStudyPlan(
            hasText = hasText,
            wordCount = words,
            requiredReadSeconds = readSec,
            hasVideo = materi.video.isNotBlank(),
            requiredVideoSeconds = if (materi.video.isNotBlank()) VIDEO_MIN_SECONDS else 0,
            hasAudio = materi.audioUrl.isNotBlank(),
            requiredAudioSeconds = if (materi.audioUrl.isNotBlank()) AUDIO_MIN_SECONDS else 0,
            hasPdf = materi.pdf.isNotBlank(),
            requiredPdfSeconds = if (materi.pdf.isNotBlank()) PDF_MIN_SECONDS else 0,
            hasSlide = materi.slideUrl.isNotBlank(),
            requiredSlideSeconds = if (materi.slideUrl.isNotBlank()) SLIDE_MIN_SECONDS else 0,
            hasImage = materi.imageUrl.isNotBlank(),
            requiredImageSeconds = if (materi.imageUrl.isNotBlank()) IMAGE_MIN_SECONDS else 0,
            requiredFallbackSeconds = if (
                !hasText &&
                materi.video.isBlank() &&
                materi.audioUrl.isBlank() &&
                materi.pdf.isBlank() &&
                materi.slideUrl.isBlank() &&
                materi.imageUrl.isBlank()
            ) EMPTY_FALLBACK_SECONDS else 0
        )
    }

    fun evaluate(materi: Materi, progress: MateriStudyProgress): StudyChecklistStatus {
        val plan = buildPlan(materi)
        val items = mutableListOf<StudyRequirementItem>()

        if (plan.hasText) {
            val done = progress.readSeconds >= plan.requiredReadSeconds
            val frac = (progress.readSeconds.toFloat() / plan.requiredReadSeconds.coerceAtLeast(1)).coerceIn(0f, 1f)
            val status = if (done) {
                "Selesai dibaca"
            } else {
                "${progress.readSeconds}/${plan.requiredReadSeconds} dtk"
            }
            items.add(
                StudyRequirementItem(
                    key = "text",
                    label = if (plan.wordCount >= 120) "Baca teks materi" else "Baca ringkasan materi",
                    statusText = status,
                    progress = if (done) 1f else frac,
                    satisfied = done
                )
            )
        }

        if (plan.hasVideo) {
            val isShortVideo = progress.videoDurationMs in 1L until VIDEO_MIN_MILLIS
            val item = if (isShortVideo) {
                val shortDurationSec = (progress.videoDurationMs / 1000L).toInt().coerceAtLeast(1)
                val endThresholdMs = (progress.videoDurationMs - 2_000L)
                    .coerceAtLeast((progress.videoDurationMs * 0.92f).roundToInt().toLong())
                val curSec = maxOf(
                    (progress.videoMaxPositionMs / 1000L).toInt(),
                    progress.videoPlayedSeconds + progress.videoExternalSeconds
                )
                val done = progress.videoCompleted ||
                    progress.videoMaxPositionMs >= endThresholdMs ||
                    curSec >= shortDurationSec
                val frac = if (done) 1f else (curSec.toFloat() / shortDurationSec.coerceAtLeast(1)).coerceIn(0f, 1f)
                val status = when {
                    done -> "Video selesai disimak"
                    !progress.videoOpened && curSec == 0 -> "Putar video · ${formatClock(shortDurationSec)}"
                    else -> "Menyimak · ${formatClock(curSec.coerceAtMost(shortDurationSec))} / ${formatClock(shortDurationSec)}"
                }
                StudyRequirementItem(
                    key = "video",
                    label = "Simak video hingga selesai",
                    statusText = status,
                    progress = frac,
                    satisfied = done
                )
            } else {
                val hasPlaybackTelemetry = progress.videoDurationMs >= VIDEO_MIN_MILLIS ||
                    progress.videoPlayedSeconds > 0 ||
                    progress.videoCompleted
                val curSec = if (hasPlaybackTelemetry) {
                    progress.videoPlayedSeconds + progress.videoExternalSeconds
                } else {
                    maxOf(progress.videoSeconds, progress.videoExternalSeconds)
                }
                val done = progress.videoOpened && curSec >= plan.requiredVideoSeconds
                val frac = if (!progress.videoOpened && curSec == 0) {
                    0f
                } else {
                    (curSec.toFloat() / plan.requiredVideoSeconds.coerceAtLeast(1)).coerceIn(0f, 1f)
                }
                val status = when {
                    done -> "Video disimak"
                    !progress.videoOpened && curSec == 0 -> "Putar video · min ${formatClock(plan.requiredVideoSeconds)}"
                    else -> "Menyimak · ${formatClock(curSec.coerceAtMost(plan.requiredVideoSeconds))} / ${formatClock(plan.requiredVideoSeconds)}"
                }
                StudyRequirementItem(
                    key = "video",
                    label = "Simak video materi",
                    statusText = status,
                    progress = if (done) 1f else frac,
                    satisfied = done
                )
            }
            items.add(item)
        }

        if (plan.hasAudio) {
            val shortClipTargetMs = if (progress.audioDurationMs in 1..25_000L) {
                (progress.audioDurationMs * 0.6f).roundToInt().toLong().coerceAtLeast(2_000L)
            } else {
                Long.MAX_VALUE
            }
            val doneByInApp = progress.audioCompleted ||
                progress.audioPlayedSeconds >= plan.requiredAudioSeconds ||
                progress.audioMaxPositionMs >= shortClipTargetMs
            val doneByExternal = progress.audioExternalSeconds >= AUDIO_EXTERNAL_MIN_SECONDS
            val done = doneByInApp || doneByExternal

            val inAppFrac = if (progress.audioDurationMs in 1..25_000L) {
                (progress.audioMaxPositionMs.toFloat() / shortClipTargetMs.coerceAtLeast(1L)).coerceIn(0f, 1f)
            } else {
                (progress.audioPlayedSeconds.toFloat() / plan.requiredAudioSeconds.coerceAtLeast(1)).coerceIn(0f, 1f)
            }
            val extFrac = (progress.audioExternalSeconds.toFloat() / AUDIO_EXTERNAL_MIN_SECONDS).coerceIn(0f, 1f)
            val frac = maxOf(inAppFrac, extFrac)

            val targetSeconds = if (progress.audioDurationMs in 1..25_000L) {
                (shortClipTargetMs / 1000L).toInt().coerceAtLeast(2)
            } else {
                plan.requiredAudioSeconds
            }
            val curSeconds = if (progress.audioDurationMs in 1..25_000L) {
                (progress.audioMaxPositionMs / 1000L).toInt()
            } else {
                maxOf(progress.audioPlayedSeconds, progress.audioExternalSeconds)
            }
            val status = when {
                done -> "Audio disimak"
                curSeconds == 0 -> "Putar audio · min $targetSeconds dtk"
                else -> "Mendengarkan · ${curSeconds.coerceAtMost(targetSeconds)}/$targetSeconds dtk"
            }
            items.add(
                StudyRequirementItem(
                    key = "audio",
                    label = "Dengarkan audio materi",
                    statusText = status,
                    progress = if (done) 1f else frac,
                    satisfied = done
                )
            )
        }

        if (plan.hasPdf) {
            val done = progress.pdfOpened && progress.pdfSeconds >= plan.requiredPdfSeconds
            val frac = if (!progress.pdfOpened) {
                0f
            } else {
                (progress.pdfSeconds.toFloat() / plan.requiredPdfSeconds.coerceAtLeast(1)).coerceIn(0f, 1f)
            }
            val status = when {
                done -> "PDF dibaca"
                !progress.pdfOpened -> "Buka PDF · min ${formatClock(plan.requiredPdfSeconds)}"
                else -> "Membaca PDF · ${formatClock(progress.pdfSeconds.coerceAtMost(plan.requiredPdfSeconds))} / ${formatClock(plan.requiredPdfSeconds)}"
            }
            items.add(
                StudyRequirementItem(
                    key = "pdf",
                    label = "Baca dokumen PDF",
                    statusText = status,
                    progress = if (done) 1f else frac,
                    satisfied = done
                )
            )
        }

        if (plan.hasSlide) {
            val done = progress.slideOpened && progress.slideSeconds >= plan.requiredSlideSeconds
            val frac = if (!progress.slideOpened) {
                0f
            } else {
                (progress.slideSeconds.toFloat() / plan.requiredSlideSeconds.coerceAtLeast(1)).coerceIn(0f, 1f)
            }
            val status = when {
                done -> "Slide dipelajari"
                !progress.slideOpened -> "Buka slide · min ${formatClock(plan.requiredSlideSeconds)}"
                else -> "Menyimak slide · ${formatClock(progress.slideSeconds.coerceAtMost(plan.requiredSlideSeconds))} / ${formatClock(plan.requiredSlideSeconds)}"
            }
            items.add(
                StudyRequirementItem(
                    key = "slide",
                    label = "Lihat slide presentasi",
                    statusText = status,
                    progress = if (done) 1f else frac,
                    satisfied = done
                )
            )
        }

        if (plan.hasImage) {
            val done = progress.readSeconds >= plan.requiredImageSeconds
            val frac = (progress.readSeconds.toFloat() / plan.requiredImageSeconds.coerceAtLeast(1)).coerceIn(0f, 1f)
            val status = when {
                done -> "Gambar diamati"
                else -> "Amati gambar · ${formatClock(progress.readSeconds.coerceAtMost(plan.requiredImageSeconds))} / ${formatClock(plan.requiredImageSeconds)}"
            }
            items.add(
                StudyRequirementItem(
                    key = "image",
                    label = "Amati gambar materi",
                    statusText = status,
                    progress = if (done) 1f else frac,
                    satisfied = done
                )
            )
        }

        if (plan.requiredFallbackSeconds > 0 && items.isEmpty()) {
            val done = progress.readSeconds >= plan.requiredFallbackSeconds
            val frac = (progress.readSeconds.toFloat() / plan.requiredFallbackSeconds).coerceIn(0f, 1f)
            items.add(
                StudyRequirementItem(
                    key = "fallback",
                    label = "Pelajari materi",
                    statusText = if (done) "Selesai dipelajari" else "${progress.readSeconds}/${plan.requiredFallbackSeconds} dtk",
                    progress = if (done) 1f else frac,
                    satisfied = done
                )
            )
        }

        val canMarkDone = items.all { it.satisfied }
        val overallProgress = if (items.isEmpty()) 1f else (items.sumOf { it.progress.toDouble() } / items.size).toFloat().coerceIn(0f, 1f)
        val pending = items.filterNot { it.satisfied }
        val blockingMessage = if (pending.isEmpty()) {
            ""
        } else {
            val details = pending.joinToString(", ") { "${it.label} (${it.statusText})" }
            "Pelajari materi dulu: $details"
        }

        return StudyChecklistStatus(
            items = items,
            overallProgress = if (canMarkDone) 1f else overallProgress,
            canMarkDone = canMarkDone,
            blockingMessage = blockingMessage
        )
    }
}
