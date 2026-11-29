package com.armstrang.baeum.ui.screens

import androidx.compose.material.icons.filled.Lightbulb
import com.armstrang.baeum.ui.components.IconLabel
import com.armstrang.baeum.ui.components.korean
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.armstrang.baeum.domain.curriculum.BeginnerSyllabusCatalog
import com.armstrang.baeum.domain.curriculum.BossQuestionKind
import com.armstrang.baeum.domain.curriculum.StageBossEngine
import com.armstrang.baeum.domain.curriculum.SyllabusMistakeItem
import com.armstrang.baeum.ui.components.BaeumGlassCard
import com.armstrang.baeum.ui.components.BaeumGlassStyle
import com.armstrang.baeum.ui.components.BaeumPrimaryButton
import com.armstrang.baeum.ui.components.BaeumSecondaryButton
import com.armstrang.baeum.ui.components.BaeumTopBar
import com.armstrang.baeum.ui.components.LuxuryConfettiOverlay
import com.armstrang.baeum.ui.components.ProgressBarSlim
import com.armstrang.baeum.ui.components.SeoulCard
import com.armstrang.baeum.ui.theme.BaeumMotion
import com.armstrang.baeum.ui.theme.LocalBaeumColors
import com.armstrang.baeum.ui.theme.bText
import com.armstrang.baeum.ui.theme.breathingPulse
import com.armstrang.baeum.ui.theme.gentleShake
import com.armstrang.baeum.ui.theme.tactileClickable
import kotlinx.coroutines.delay
import kotlin.random.Random

// Part 3 of StageBossAndRedemptionScreens.kt, split to keep files reviewable.

@Composable
internal fun BossFeedbackStrip(
    isCorrect: Boolean,
    explanation: String,
    onNext: () -> Unit,
    isLast: Boolean
) {
    val extended = LocalBaeumColors.current
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SeoulCard(
            modifier = Modifier.fillMaxWidth(),
            borderColor = (if (isCorrect) extended.mint else extended.gold).copy(alpha = 0.55f)
        ) {
            Text(
                text = if (isCorrect) bText("Direct Hit!", "Tepat Sasaran!") else bText("Counter-Tip:", "Catatan Cepat:"),
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                color = if (isCorrect) extended.mint else extended.gold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = explanation,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        BaeumPrimaryButton(
            text = if (isLast) bText("Finish Boss Battle", "Akhiri Pertarungan Bos") else bText("Next Round →", "Ronde Berikutnya →"),
            onClick = onNext
        )
    }
}

/**
 * Mistake Redemption Vault ("Balas Dendam Kesalahan"):
 * Lets learners clear stored mistakes from Sentence Builders & Quick Checks for +20 XP each!
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MistakeRedemptionScreen(
    mistakeKeys: Set<String>,
    onBack: () -> Unit,
    onSpeakKorean: (String) -> Unit,
    onCheckSound: (Boolean, Int) -> Unit,
    onRedeemMistake: (String) -> Unit
) {
    val extended = LocalBaeumColors.current
    val primary = MaterialTheme.colorScheme.primary
    val items = remember(mistakeKeys) {
        mistakeKeys.mapNotNull { BeginnerSyllabusCatalog.resolveMistakeItem(it) }
    }
    var redeemedSessionCount by remember { mutableIntStateOf(0) }
    var activeKey by remember(items) { mutableStateOf(items.firstOrNull()?.key) }
    val currentItem = items.firstOrNull { it.key == activeKey } ?: items.firstOrNull()
    var shakeSeq by remember(currentItem?.key) { mutableIntStateOf(0) }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            BaeumTopBar(
                title = bText("Mistake Redemption Drill", "Balas Dendam Kesalahan"),
                subtitle = bText(
                    "${items.size} pending · +${BeginnerSyllabusCatalog.REDEMPTION_BONUS_XP} XP each",
                    "${items.size} tersisa · +${BeginnerSyllabusCatalog.REDEMPTION_BONUS_XP} XP per soal"
                ),
                onBack = onBack
            )

            Column(
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (currentItem == null) {
                    BaeumGlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        style = BaeumGlassStyle.HERO,
                        accentGlowColor = extended.mint,
                        contentPadding = PaddingValues(24.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = extended.mint,
                                modifier = Modifier.size(44.dp)
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = bText("Mistake Vault Cleared!", "Brankas Kesalahan Bersih!"),
                                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = if (redeemedSessionCount > 0) {
                                    bText(
                                        "You redeemed $redeemedSessionCount mistake(s) for +${redeemedSessionCount * BeginnerSyllabusCatalog.REDEMPTION_BONUS_XP} XP!",
                                        "Kamu menaklukkan $redeemedSessionCount kesalahan dengan +${redeemedSessionCount * BeginnerSyllabusCatalog.REDEMPTION_BONUS_XP} XP!"
                                    )
                                } else {
                                    bText(
                                        "Zero pending mistakes! Any slip during lessons will appear here for bonus XP redemption.",
                                        "Tidak ada kesalahan tersisa! Setiap soal yang sempat salah di pelajaran akan muncul di sini untuk ditaklukkan kembali."
                                    )
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                    BaeumPrimaryButton(
                        text = bText("Back to Syllabus", "Kembali ke Silabus"),
                        onClick = onBack
                    )
                } else {
                    when (currentItem) {
                        is SyllabusMistakeItem.SentenceBuildMistake -> {
                            val ex = currentItem.exercise
                            val bank = remember(currentItem.key) {
                                val combined = (ex.targetTokens + ex.distractorTokens).mapIndexed { i, t -> i to t }
                                combined.shuffled(Random(currentItem.key.hashCode()))
                            }
                            val placed = remember(currentItem.key) { mutableStateListOf<Int>() }
                            var wrongFlag by remember(currentItem.key) { mutableStateOf(false) }

                            BaeumGlassCard(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .gentleShake(shakeSeq),
                                style = BaeumGlassStyle.HERO,
                                accentGlowColor = extended.cherryPink,
                                contentPadding = PaddingValues(20.dp)
                            ) {
                                Text(
                                    text = bText(
                                        "🔥 REDEMPTION · ${currentItem.lesson.titleEn}",
                                        "🔥 BALAS DENDAM · ${currentItem.lesson.titleId}"
                                    ),
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                    color = extended.cherryPink
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = bText(ex.promptEn, ex.promptId),
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .defaultMinSize(minHeight = 68.dp)
                                        .clip(BossOptionShape)
                                        .background(extended.elevatedSurface.copy(alpha = 0.72f))
                                        .border(
                                            1.2.dp,
                                            if (wrongFlag) extended.cherryPink else extended.glassHighlightBorder,
                                            BossOptionShape
                                        )
                                        .padding(10.dp),
                                    contentAlignment = if (placed.isEmpty()) Alignment.Center else Alignment.CenterStart
                                ) {
                                    if (placed.isEmpty()) {
                                        Text(
                                            text = bText("Rebuild the Korean sentence cleanly...", "Susun ulang kalimat Korea dengan tepat..."),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    } else {
                                        FlowRow(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            placed.forEach { tid ->
                                                val tok = bank.firstOrNull { it.first == tid }?.second.orEmpty()
                                                Box(
                                                    modifier = Modifier
                                                        .defaultMinSize(minHeight = 44.dp)
                                                        .clip(BossTileShape)
                                                        .background(primary.copy(alpha = 0.2f))
                                                        .border(1.2.dp, primary, BossTileShape)
                                                        .tactileClickable(pressedScale = 0.94f) {
                                                            placed.remove(tid)
                                                            wrongFlag = false
                                                        }
                                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                    ) {
                                                        Text(tok, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold))
                                                        Icon(Icons.Filled.Close, contentDescription = null, modifier = Modifier.size(13.dp))
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                                if (wrongFlag) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    IconLabel(
                                        icon = Icons.Filled.Lightbulb,
                                        text = bText(ex.hintEn, ex.hintId),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = extended.gold
                                    )
                                }
                            }

                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                bank.forEach { (tid, tok) ->
                                    val used = tid in placed
                                    Box(
                                        modifier = Modifier
                                            .defaultMinSize(minWidth = 56.dp, minHeight = 48.dp)
                                            .clip(BossTileShape)
                                            .background(
                                                if (used) extended.elevatedSurface.copy(alpha = 0.25f)
                                                else extended.elevatedSurface.copy(alpha = 0.85f)
                                            )
                                            .border(
                                                1.2.dp,
                                                if (used) extended.glassHighlightBorder.copy(alpha = 0.3f)
                                                else primary.copy(alpha = 0.55f),
                                                BossTileShape
                                            )
                                            .tactileClickable(enabled = !used, pressedScale = 0.94f) {
                                                placed.add(tid)
                                                wrongFlag = false
                                            }
                                            .padding(horizontal = 14.dp, vertical = 10.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = tok,
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = if (used) MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f)
                                            else MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }

                            BaeumPrimaryButton(
                                text = bText("Redeem Mistake (+20 XP)", "Taklukkan Kesalahan (+20 XP)"),
                                enabled = placed.isNotEmpty(),
                                onClick = {
                                    val assembled = placed.mapNotNull { id -> bank.firstOrNull { it.first == id }?.second }
                                    if (assembled == ex.targetTokens) {
                                        redeemedSessionCount += 1
                                        onSpeakKorean(ex.fullSentenceKo)
                                        onRedeemMistake(currentItem.key)
                                        activeKey = items.firstOrNull { it.key != currentItem.key }?.key
                                    } else {
                                        wrongFlag = true
                                        shakeSeq += 1
                                        onCheckSound(false, 0)
                                    }
                                }
                            )
                        }

                        is SyllabusMistakeItem.MiniCheckMistake -> {
                            val chk = currentItem.check
                            var wrongOpt by remember(currentItem.key) { mutableStateOf<String?>(null) }

                            BaeumGlassCard(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .gentleShake(shakeSeq),
                                style = BaeumGlassStyle.HERO,
                                accentGlowColor = extended.cherryPink,
                                contentPadding = PaddingValues(20.dp)
                            ) {
                                Text(
                                    text = bText(
                                        "🔥 REDEMPTION · ${currentItem.lesson.titleEn}",
                                        "🔥 BALAS DENDAM · ${currentItem.lesson.titleId}"
                                    ),
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                    color = extended.cherryPink
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = bText(chk.promptEn, chk.promptId),
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = korean(chk.stimulusKo),
                                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                if (wrongOpt != null) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    IconLabel(
                                        icon = Icons.Filled.Lightbulb,
                                        text = bText(chk.explanationEn, chk.explanationId),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = extended.gold
                                    )
                                }
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                chk.options.forEach { opt ->
                                    val isBad = wrongOpt == opt
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .defaultMinSize(minHeight = 52.dp)
                                            .clip(BossOptionShape)
                                            .background(
                                                if (isBad) extended.cherryPink.copy(alpha = 0.16f)
                                                else extended.elevatedSurface.copy(alpha = 0.7f)
                                            )
                                            .border(
                                                1.2.dp,
                                                if (isBad) extended.cherryPink else extended.glassHighlightBorder,
                                                BossOptionShape
                                            )
                                            .tactileClickable(pressedScale = 0.97f) {
                                                if (opt == chk.correctOption) {
                                                    redeemedSessionCount += 1
                                                    onSpeakKorean(chk.speakOnTapKo)
                                                    onRedeemMistake(currentItem.key)
                                                    activeKey = items.firstOrNull { it.key != currentItem.key }?.key
                                                } else {
                                                    wrongOpt = opt
                                                    shakeSeq += 1
                                                    onCheckSound(false, 0)
                                                }
                                            }
                                            .padding(horizontal = 16.dp, vertical = 14.dp),
                                        contentAlignment = Alignment.CenterStart
                                    ) {
                                        Text(
                                            text = opt,
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        LuxuryConfettiOverlay(triggerKey = if (currentItem == null && redeemedSessionCount > 0) 1 else 0)
    }
}
