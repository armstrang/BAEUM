package com.armstrang.baeum

import org.junit.Assert.assertTrue
import org.junit.Test
import java.awt.Font
import java.io.File

/**
 * The bundled Pretendard fonts are subset (tools/subset_fonts.py). Fails if app code,
 * assets or strings use a character the subset dropped — rerun the script when it does.
 */
class FontCoverageTest {

    private fun root(): File = listOf(File("."), File("..")).first { File(it, "src/main").exists() || File(it, "app/src/main").exists() }
        .let { if (File(it, "app/src/main").exists()) File(it, "app") else it }

    @Test
    fun subsetFontsCoverEveryCharacterTheAppUses() {
        val app = root()
        val sources = (File(app, "src/main/java").walk().filter { it.extension == "kt" } +
            File(app, "src/main/assets").walk().filter { it.extension == "tsv" } +
            File(app, "src/main/res").walk().filter { it.name == "strings.xml" }).toList()
        val used = sources.flatMap { it.readText().asSequence() }
            .filter { it.code >= 0x20 && !Character.isSurrogate(it) && !Character.isISOControl(it) }
            .toSet()
        val font = Font.createFont(Font.TRUETYPE_FONT, File(app, "src/main/res/font/pretendard_regular.otf"))
        // Only hangul syllables + jamo matter: other symbols legitimately fall back to system fonts.
        val missing = used.filter { (it in '가'..'힣' || it in '㄰'..'㆏') && !font.canDisplay(it) }
        assertTrue("Font subset is missing: ${missing.joinToString("")} — run tools/subset_fonts.py", missing.isEmpty())
    }
}
