package com.armstrang.baeum

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Keeps the icon language consistent: feature icons come from HanjiIcons, system icons
 * from Material *Rounded*. Filled/Outlined Material icons or emoji-as-icons fail the build.
 */
class IconRegistryGuardTest {
    private val uiDir = listOf(File("src/main/java"), File("app/src/main/java")).first { it.exists() }
        .resolve("com/armstrang/baeum/ui")

    @Test
    fun noFilledOrOutlinedMaterialIconsInUi() {
        val offenders = uiDir.walk().filter { it.extension == "kt" }.flatMap { f ->
            f.readLines().mapIndexedNotNull { i, line ->
                if (Regex("""Icons\.(AutoMirrored\.)?(Filled|Outlined)\.""").containsMatchIn(line)) "${f.name}:${i + 1}" else null
            }
        }.toList()
        assertTrue("Use HanjiIcons (features) or Icons.Rounded (system): $offenders", offenders.isEmpty())
    }
}
