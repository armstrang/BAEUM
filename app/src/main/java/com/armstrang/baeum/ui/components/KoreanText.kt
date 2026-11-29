package com.armstrang.baeum.ui.components

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.intl.LocaleList

private val KoreanLocaleStyle = SpanStyle(localeList = LocaleList("ko-KR"))

/**
 * Marks [text] as Korean so TalkBack reads it with a Korean voice instead of the
 * device language (otherwise Hangul is spelled out or read with Indonesian phonetics).
 * Compose maps `localeList` to an Android LocaleSpan for accessibility services.
 */
fun korean(text: String): AnnotatedString = AnnotatedString(text, KoreanLocaleStyle)
