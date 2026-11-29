package com.armstrang.baeum.ui.screens

import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.armstrang.baeum.data.local.CurriculumPathway
import com.armstrang.baeum.data.local.VocabEntity
import com.armstrang.baeum.domain.curriculum.BeginnerSyllabusCatalog
import com.armstrang.baeum.domain.curriculum.SyllabusTrack
import com.armstrang.baeum.ui.components.BaeumBrandHeader
import com.armstrang.baeum.ui.components.BaeumGlassCard
import com.armstrang.baeum.ui.components.BaeumGlassStyle
import com.armstrang.baeum.ui.components.BaeumSecondaryButton
import com.armstrang.baeum.ui.components.BaeumTopBar
import com.armstrang.baeum.ui.components.ProgressBarSlim
import com.armstrang.baeum.ui.components.SeoulCard
import com.armstrang.baeum.ui.theme.BaeumMotion
import com.armstrang.baeum.ui.theme.LocalBaeumColors
import com.armstrang.baeum.ui.theme.StaggeredEntrance
import com.armstrang.baeum.ui.theme.bText
import com.armstrang.baeum.ui.theme.isIndonesian
import com.armstrang.baeum.ui.theme.tactileClickable

// Part 2 of LearningHubScreens.kt, split to keep files reviewable.

@Composable
internal fun TopikLevelTile(
    levelKo: String,
    status: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    SeoulCard(
        modifier = modifier.testTag("topik_level_$levelKo"),
        onClick = onClick
    ) {
        Text(
            text = levelKo,
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = status,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

// SCREEN 08 / 24 — EPS-TOPIK Center (Employment-oriented Korean)
@Composable
fun EpsTopikCenterScreen(
    allVocab: List<VocabEntity>,
    onBack: () -> Unit,
    onOpenCategoryVocab: (String) -> Unit,
    onStartEpsFlashcards: () -> Unit,
    onOpenEpsExam: () -> Unit
) {
    val isId = isIndonesian()
    val epsCategories = remember {
        listOf(
            Triple("Daily communication", "Komunikasi harian", "일상생활"),
            Triple("Manufacturing", "Manufaktur", "제조업"),
            Triple("Workplace safety", "Keselamatan kerja", "산업안전"),
            Triple("Agriculture", "Pertanian", "농업"),
            Triple("Fisheries", "Perikanan", "어업"),
            Triple("Workplace culture", "Budaya kerja", "직장문화")
        )
    }
    val epsCountsBySubCat = remember(allVocab) {
        val map = HashMap<String, Int>(8)
        for (item in allVocab) {
            if (item.curriculum == CurriculumPathway.EPS_TOPIK) {
                map[item.subCategory] = (map[item.subCategory] ?: 0) + 1
            }
        }
        map
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        BaeumTopBar(
            title = "EPS-TOPIK",
            subtitle = bText("Employment-oriented Korean", "Bahasa Korea dunia kerja"),
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SeoulCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "한국에서 일하기",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "EPS",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = LocalBaeumColors.current.gold
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = bText(
                        "Your career in Korea — workplace safety terminology, industrial communication, and independent EPS-TOPIK exam prep.",
                        "Karier Anda di Korea — istilah keselamatan kerja, komunikasi industri, dan persiapan ujian EPS-TOPIK mandiri."
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            epsCategories.forEach { (eng, idLabel, kor) ->
                val count = epsCountsBySubCat[eng] ?: 0
                SeoulCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("eps_cat_$eng"),
                    onClick = { onOpenCategoryVocab(eng) }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isId) idLabel else eng,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = if (isId) "$kor • $count istilah kunci" else "$kor • $count key terms",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                BaeumSecondaryButton(
                    text = bText("EPS Flashcards", "Flashcard EPS"),
                    onClick = onStartEpsFlashcards,
                    modifier = Modifier.weight(1f)
                )
                BaeumSecondaryButton(
                    text = bText("EPS Mock Exam", "Simulasi EPS"),
                    onClick = onOpenEpsExam,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

// Practical Korean & Speech Level Lab (Blueprint Page 31 differentiation feature)
@Composable
fun EverydayKoreanScreen(
    allVocab: List<VocabEntity>,
    onBack: () -> Unit,
    onSpeakKorean: (String) -> Unit,
    onOpenCategoryVocab: (String) -> Unit,
    onStartConversation: () -> Unit
) {
    val isId = isIndonesian()
    val extended = LocalBaeumColors.current
    var selectedSituation by remember { mutableIntStateOf(0) }
    val speechComparisons = remember(isId) {
        listOf(
            Triple(if (isId) "Sapaan" else "Greeting", "안녕? 잘 지냈어?", "안녕하세요? 잘 지내셨어요?  |  안녕하십니까?"),
            Triple(if (isId) "Makan" else "Eating", "밥 먹었어?", if (isId) "밥 먹었어요?  |  진지 드셨습니까? (Honorifik)" else "밥 먹었어요?  |  진지 드셨습니까? (Honorific)"),
            Triple(if (isId) "Terima kasih" else "Thanking", "고마워!", "고마워요.  |  정말 감사합니다."),
            Triple(if (isId) "Maaf" else "Apologizing", "미안해.", "죄송해요.  |  대단히 죄송합니다.")
        )
    }
    val categories = remember {
        listOf(
            Triple("Cafe & Dining", "Kafe & Makan", "카페 • 식당"),
            Triple("Shopping", "Belanja", "쇼핑 • 계산"),
            Triple("Transportation", "Transportasi", "지하철 • 택시"),
            Triple("Travel", "Perjalanan", "여행 • 예약"),
            Triple("Interviews", "Wawancara Kerja", "면접 • 직장"),
            Triple("Social & Honorifics", "Sosial & Honorifik", "높임말 • 예절")
        )
    }
    val everydayCountsBySubCat = remember(allVocab) {
        val map = HashMap<String, Int>(8)
        for (item in allVocab) {
            if (item.curriculum == CurriculumPathway.EVERYDAY) {
                map[item.subCategory] = (map[item.subCategory] ?: 0) + 1
            }
        }
        map
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        BaeumTopBar(
            title = bText("Everyday Korean", "Korea Sehari-hari"),
            subtitle = bText("Seoul Life & Speech Level Lab", "Kehidupan Seoul & Lab Kesopanan"),
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Speech Level Lab Interactive Card
            SeoulCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = bText("SPEECH LEVEL LAB", "LAB TINGKAT KESOPANAN"),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = bText(
                        "Compare 반말 (Casual) vs. 해요체 / 합니다체 (Polite & Formal)",
                        "Bandingkan 반말 (Santai) vs. 해요체 / 합니다체 (Sopan & Formal)"
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    speechComparisons.forEachIndexed { idx, (label, _, _) ->
                        val active = idx == selectedSituation
                        SeoulCard(
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp),
                            cornerRadius = 14.dp,
                            containerColor = if (active) MaterialTheme.colorScheme.primary else extended.elevatedSurface,
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 12.dp, horizontal = 6.dp),
                            onClick = { selectedSituation = idx }
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                AnimatedContent(
                    targetState = selectedSituation,
                    transitionSpec = { BaeumMotion.subtleCrossfadeTransform(extended.reducedMotion) },
                    label = "everyday_speech_level"
                ) { sitIdx ->
                    val (_, casual, formal) = speechComparisons[sitIdx]
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SeoulCard(
                            containerColor = extended.elevatedSurface,
                            cornerRadius = 14.dp,
                            onClick = { onSpeakKorean(casual) }
                        ) {
                            Text(
                                bText("반말 (Close friends / younger)", "반말 (Teman akrab / lebih muda)"),
                                style = MaterialTheme.typography.labelSmall,
                                color = extended.gold
                            )
                            Text(casual, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                        }
                        SeoulCard(
                            containerColor = extended.elevatedSurface,
                            cornerRadius = 14.dp,
                            onClick = { onSpeakKorean(formal.substringBefore("|").trim()) }
                        ) {
                            Text(
                                bText("해요체 / 합니다체 (Polite & Honorific)", "해요체 / 합니다체 (Sopan & Honorifik)"),
                                style = MaterialTheme.typography.labelSmall,
                                color = extended.mint
                            )
                            Text(formal, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }
            }

            Text(
                text = bText("Seoul Life Categories", "Kategori Kehidupan Seoul"),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            categories.forEach { (cat, idLabel, ko) ->
                val count = everydayCountsBySubCat[cat] ?: 0
                SeoulCard(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { onOpenCategoryVocab(cat) }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(if (isId) idLabel else cat, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                            Text(
                                if (isId) "$ko • $count frasa" else "$ko • $count phrases",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            BaeumSecondaryButton(
                text = bText("Practice Seoul Life Conversations", "Latihan Percakapan Kehidupan Seoul"),
                onClick = onStartConversation
            )
        }
    }
}
