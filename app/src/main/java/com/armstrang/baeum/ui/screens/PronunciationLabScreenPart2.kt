package com.armstrang.baeum.ui.screens

import com.armstrang.baeum.ui.components.korean
import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.armstrang.baeum.data.audio.SpeechRecognitionState
import com.armstrang.baeum.domain.hangul.HangulUnicodeEngine
import com.armstrang.baeum.domain.hangul.localizedExampleMeaning
import com.armstrang.baeum.domain.hangul.localizedExplanation
import com.armstrang.baeum.domain.hangul.localizedTitle
import com.armstrang.baeum.domain.speaking.KoreanPronunciationEvaluator
import com.armstrang.baeum.domain.speaking.PronunciationAttemptResult
import com.armstrang.baeum.domain.speaking.PronunciationDrillCategory
import com.armstrang.baeum.domain.speaking.PronunciationDrillItem
import com.armstrang.baeum.domain.speaking.SyllableMatchLevel
import com.armstrang.baeum.ui.components.BaeumGlassCard
import com.armstrang.baeum.ui.components.BaeumGlassStyle
import com.armstrang.baeum.ui.components.BaeumSecondaryButton
import com.armstrang.baeum.ui.components.BaeumTopBar
import com.armstrang.baeum.ui.components.RealWaveformBars
import com.armstrang.baeum.ui.components.SeoulCard
import com.armstrang.baeum.ui.theme.LocalBaeumColors
import com.armstrang.baeum.ui.theme.StaggeredEntrance
import com.armstrang.baeum.ui.theme.bText
import com.armstrang.baeum.ui.theme.isIndonesian
import com.armstrang.baeum.viewmodel.PronunciationPracticeState

// Part 2 of PronunciationLabScreen.kt, split to keep files reviewable.

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun PronunciationResultCard(
    attempt: PronunciationAttemptResult,
    isIndonesian: Boolean,
    onRetry: () -> Unit,
    onNext: () -> Unit
) {
    val extended = LocalBaeumColors.current
    val primary = MaterialTheme.colorScheme.primary
    val accent = if (attempt.passed) extended.mint else extended.gold

    BaeumGlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("pron_result_card"),
        style = BaeumGlassStyle.STANDARD,
        accentGlowColor = accent,
        contentPadding = PaddingValues(20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (attempt.passed) {
                        bText("Great pronunciation!", "Pelafalan sangat bagus!")
                    } else {
                        bText("Keep practicing", "Terus berlatih")
                    },
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = accent
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = bText("Recognized: \"${attempt.bestRecognizedText}\"", "Terdeteksi: \"${attempt.bestRecognizedText}\""),
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.testTag("pron_recognized_text")
                )
            }
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.16f))
                    .border(1.5.dp, accent, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "${attempt.matchScorePercent}%",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = accent,
                    modifier = Modifier.testTag("pron_score_percent")
                )
            }
        }

        if (attempt.syllableBreakdown.isNotEmpty()) {
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = bText("SYLLABLE-BY-SYLLABLE MATCH", "KECOCOKAN PER SUKU KATA"),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                attempt.syllableBreakdown.forEach { item ->
                    val chipColor = when (item.matchLevel) {
                        SyllableMatchLevel.EXACT -> extended.mint
                        SyllableMatchLevel.CLOSE -> extended.gold
                        SyllableMatchLevel.MISMATCH -> extended.cherryPink
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = chipColor.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, chipColor.copy(alpha = 0.55f))
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = item.targetSyllable.toString(),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = chipColor
                            )
                            Text(
                                text = item.recognizedSyllable?.toString() ?: "—",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = if (isIndonesian) attempt.feedbackId else attempt.feedbackEn,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = if (isIndonesian) attempt.phoneticHintId else attempt.phoneticHintEn,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(14.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            BaeumSecondaryButton(
                text = bText("Try again", "Coba lagi"),
                onClick = onRetry,
                modifier = Modifier.weight(1f),
                testTag = "pron_retry_button"
            )
            Button(
                onClick = onNext,
                modifier = Modifier
                    .weight(1f)
                    .height(54.dp)
                    .testTag("pron_next_button"),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (attempt.passed) extended.mint else primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Text(bText("Next drill", "Berikutnya"), fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.width(6.dp))
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Composable
internal fun PronunciationNoticeBanner(
    text: String,
    accent: Color
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = accent.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Warning,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = text,
                style = MaterialTheme.typography.bodySmall,
                color = accent
            )
        }
    }
}
