package com.armstrang.baeum.ui.theme

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.Assignment
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Spellcheck
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MicNone

/**
 * Single source of truth for feature icons, so the same feature always shows the same
 * glyph everywhere. Style rule: Material "Filled" for active/static icons, "Outlined"
 * only for the unselected state of a toggle (nav tab, bookmark, flag, star).
 */
object BaeumIcons {
    // Bottom navigation (selected / unselected)
    val Home = Icons.Filled.Home
    val HomeOff = Icons.Outlined.Home
    val Learn = Icons.AutoMirrored.Filled.MenuBook
    val LearnOff = Icons.AutoMirrored.Outlined.MenuBook
    val Speak = Icons.Filled.Mic
    val SpeakOff = Icons.Outlined.MicNone
    val Exam = Icons.AutoMirrored.Filled.Assignment
    val ExamOff = Icons.AutoMirrored.Outlined.Assignment
    val Progress = Icons.Filled.BarChart
    val ProgressOff = Icons.Outlined.BarChart

    // Study tools — each distinct from the "Learn" book
    val Words = Icons.Filled.Translate
    val Cards = Icons.Filled.Style
    val Quiz = Icons.Filled.Quiz
    val Grammar = Icons.Filled.Spellcheck
}
