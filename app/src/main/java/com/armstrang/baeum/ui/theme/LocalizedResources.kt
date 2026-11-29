package com.armstrang.baeum.ui.theme

import android.content.Context
import android.content.ContextWrapper
import android.content.res.Configuration
import android.content.res.Resources
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import java.util.Locale

/**
 * Makes `stringResource(...)` follow BAEUM's in-app language (EN/ID) instead of the
 * phone's system language, so TalkBack labels and resource strings match the UI text.
 * The wrapper keeps the Activity as base context, so everything else keeps working.
 */
@Composable
fun ProvideInAppLanguageResources(lang: String, content: @Composable () -> Unit) {
    val base = LocalContext.current
    val localized = remember(base, lang) {
        val locale = if (lang.equals("ID", ignoreCase = true)) Locale.forLanguageTag("id") else Locale.ENGLISH
        val config = Configuration(base.resources.configuration).apply { setLocale(locale) }
        val res = base.createConfigurationContext(config).resources
        object : ContextWrapper(base) {
            override fun getResources(): Resources = res
        } as Context
    }
    CompositionLocalProvider(LocalContext provides localized, content = content)
}
