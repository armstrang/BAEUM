package com.armstrang.baeum.ui.theme

import com.armstrang.baeum.ui.icons.HanjiIcons

/**
 * Feature icon registry. Feature icons are BAEUM's own "Hanji Line" set (duotone,
 * 1.75dp round strokes; see tools/hanji_icons.py). Material Rounded icons are used only
 * for system affordances (back, close, check, chevrons, play/stop).
 * `*Off` = unselected state of a toggle or nav tab (no tone layer).
 */
object BaeumIcons {
    val Home = HanjiIcons.Home
    val HomeOff = HanjiIcons.HomeOff
    val Learn = HanjiIcons.Learn
    val LearnOff = HanjiIcons.LearnOff
    val Speak = HanjiIcons.Speak
    val SpeakOff = HanjiIcons.SpeakOff
    val Exam = HanjiIcons.Exam
    val ExamOff = HanjiIcons.ExamOff
    val Progress = HanjiIcons.Progress
    val ProgressOff = HanjiIcons.ProgressOff

    val Words = HanjiIcons.Words
    val Cards = HanjiIcons.Cards
    val Quiz = HanjiIcons.Quiz
    val Grammar = HanjiIcons.Grammar
}
