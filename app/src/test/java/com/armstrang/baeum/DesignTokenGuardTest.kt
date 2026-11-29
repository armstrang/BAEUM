package com.armstrang.baeum

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Keeps "Soft Atelier" consistent: corner shapes only from BaeumShapes, animation
 * specs only from Motion tokens. Each failure lists file:line to fix.
 */
class DesignTokenGuardTest {
    private val src = listOf(File("src/main/java"), File("app/src/main/java")).first { it.exists() }
        .resolve("com/armstrang/baeum")

    private fun offenders(pattern: Regex, allowFiles: Set<String>): List<String> =
        src.walk().filter { it.extension == "kt" && it.name !in allowFiles }.flatMap { f ->
            f.readLines().mapIndexedNotNull { i, line ->
                val code = line.substringBefore("//")
                if (pattern.containsMatchIn(code)) "${f.name}:${i + 1}" else null
            }
        }.toList()

    @Test
    fun cornersComeFromBaeumShapes() {
        val bad = offenders(Regex("""\bRoundedCornerShape\("""), setOf("BaeumShapes.kt"))
        assertTrue("Use BaeumShapes.{Pill,XL,L,M,S,Seal,Circle} instead of RoundedCornerShape: $bad", bad.isEmpty())
    }

    @Test
    fun animationSpecsComeFromMotionTokens() {
        val bad = offenders(Regex("""(?<![\w.])(tween|spring)(<[^>]+>)?\("""), setOf("BaeumMotionTokens.kt", "BaeumMotion.kt"))
        assertTrue("Use Motion.* tokens instead of raw tween()/spring(): $bad", bad.isEmpty())
    }
}
