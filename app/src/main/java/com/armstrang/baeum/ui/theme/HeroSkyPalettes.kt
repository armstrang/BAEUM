package com.armstrang.baeum.ui.theme

import androidx.compose.ui.graphics.Color

/** Design tokens for the time-of-day hero card on the Home dashboard. */
internal data class HeroSkyPalette(
    val scrimColors: List<Color>,
    val borderColors: List<Color>,
    val eyebrowColor: Color,
    val countColor: Color,
    val subCountColor: Color,
    val streakBg: Color,
    val streakBorder: Color,
    val streakText: Color,
    val dueIconTint: Color,
    val dueText: Color,
    val ringAccent: Color,
    val ringTrack: Color,
    val skyPillBg: Color,
    val skyPillBorder: Color,
    val skyPillContent: Color
)

/** Home hero card colors for the morning Seoul sky. */
internal val HeroSkyMorning = HeroSkyPalette(
    scrimColors = listOf(Color(0xEBFFF7F4), Color(0xC8F7EEFB), Color(0x58F6DDD5)),
    borderColors = listOf(Color(0xD8FFFFFF), Color(0x88E5B8D8), Color(0x66F5CBA7)),
    eyebrowColor = Color(0xFF5B46C8),
    countColor = Color(0xFF192138),
    subCountColor = Color(0xFF4E5A74),
    streakBg = Color(0x30D97B29),
    streakBorder = Color(0x66D97B29),
    streakText = Color(0xFF8C4600),
    dueIconTint = Color(0xFF0B7469),
    dueText = Color(0xFF165650),
    ringAccent = Color(0xFF5B46C8),
    ringTrack = Color(0x28192138),
    skyPillBg = Color(0xB8FFFFFF),
    skyPillBorder = Color(0xE0FFFFFF),
    skyPillContent = Color(0xFF4B37B0)
)

/** Home hero card colors for the day Seoul sky. */
internal val HeroSkyDay = HeroSkyPalette(
    scrimColors = listOf(Color(0xEBF3FAFF), Color(0xC6E8F4FD), Color(0x50D4ECFA)),
    borderColors = listOf(Color(0xE6FFFFFF), Color(0x887AC4F0), Color(0x667CE0D3)),
    eyebrowColor = Color(0xFF1A548E),
    countColor = Color(0xFF102238),
    subCountColor = Color(0xFF3E5670),
    streakBg = Color(0x30DF941A),
    streakBorder = Color(0x66D98B14),
    streakText = Color(0xFF824B00),
    dueIconTint = Color(0xFF0B7469),
    dueText = Color(0xFF12544F),
    ringAccent = Color(0xFF1D74B8),
    ringTrack = Color(0x26102238),
    skyPillBg = Color(0xB8FFFFFF),
    skyPillBorder = Color(0xE0FFFFFF),
    skyPillContent = Color(0xFF184F84)
)

/** Home hero card colors for the night Seoul sky. */
internal val HeroSkyNight = HeroSkyPalette(
    scrimColors = listOf(Color(0xEE0B1020), Color(0xCC111930), Color(0x8818223E)),
    borderColors = listOf(Color(0x50D8D0FF), Color(0x5CA99BFF), Color(0x3867D8CB)),
    eyebrowColor = Color(0xFFC4BAFF),
    countColor = Color(0xFFF4F5FC),
    subCountColor = Color(0xFFBAC4DF),
    streakBg = Color(0x2CF3C77B),
    streakBorder = Color(0x55F3C77B),
    streakText = Color(0xFFF9DC9E),
    dueIconTint = Color(0xFF67D8CB),
    dueText = Color(0xFFD5F5F0),
    ringAccent = Color(0xFFA99BFF),
    ringTrack = Color(0x5A2E3C5C),
    skyPillBg = Color(0x78151D32),
    skyPillBorder = Color(0x4AD8D0FF),
    skyPillContent = Color(0xFFE5DFFF)
)
