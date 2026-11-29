package com.armstrang.baeum.ui.components

import android.content.ActivityNotFoundException
import android.content.Intent
import android.provider.Settings
import android.speech.tts.TextToSpeech
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.armstrang.baeum.data.audio.TtsStatus
import com.armstrang.baeum.data.audio.TtsUnavailableKind
import com.armstrang.baeum.ui.theme.LocalBaeumColors
import com.armstrang.baeum.ui.theme.bText

/**
 * Localized explanation of why Korean audio can't play, with a one-tap fix when the
 * Korean voice pack (or a TTS engine) is missing.
 */
@Composable
fun TtsUnavailableNotice(status: TtsStatus.Unavailable, modifier: Modifier = Modifier) {
    val extended = LocalBaeumColors.current
    val context = LocalContext.current
    val message = when (status.kind) {
        TtsUnavailableKind.MISSING_VOICE -> bText(
            "The Korean voice isn't installed on this phone, so audio can't play yet. Install it once (free, works offline).",
            "Suara bahasa Korea belum terpasang di HP ini, jadi audio belum bisa diputar. Pasang sekali saja (gratis, bisa offline)."
        )
        TtsUnavailableKind.ENGINE_UNAVAILABLE -> bText(
            "No text-to-speech engine found. Install \"Speech Services by Google\" to hear Korean audio.",
            "Mesin text-to-speech tidak ditemukan. Pasang \"Speech Services by Google\" agar audio Korea bisa diputar."
        )
        TtsUnavailableKind.PLAYBACK_FAILED -> bText(
            "Couldn't play Korean audio. Tap play to try again.",
            "Audio Korea gagal diputar. Ketuk putar untuk mencoba lagi."
        )
    }
    SeoulCard(
        modifier = modifier,
        borderColor = extended.gold.copy(alpha = 0.6f),
        contentPadding = PaddingValues(12.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(text = message, style = MaterialTheme.typography.bodySmall, color = extended.gold)
            if (status.kind != TtsUnavailableKind.PLAYBACK_FAILED) {
                BaeumSecondaryButton(
                    text = bText("Install Korean voice", "Pasang suara Korea"),
                    onClick = {
                        val install = Intent(TextToSpeech.Engine.ACTION_INSTALL_TTS_DATA)
                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        val fallback = Intent("com.android.settings.TTS_SETTINGS")
                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        try {
                            context.startActivity(install)
                        } catch (_: ActivityNotFoundException) {
                            runCatching { context.startActivity(fallback) }
                                .onFailure {
                                    runCatching {
                                        context.startActivity(
                                            Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                        )
                                    }
                                }
                        }
                    },
                    testTag = "tts_install_voice"
                )
            }
        }
    }
}
