package com.armstrang.baeum

import com.armstrang.baeum.data.local.BaeumDatabase
import com.armstrang.baeum.data.local.BaeumMigrations
import com.armstrang.baeum.data.local.BAEUM_DB_VERSION
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Guards against silent data loss on app updates: every Room schema version must have
 * its exported JSON committed, and every version step must have a migration.
 */
class RoomSchemaGuardTest {

    private val version = BAEUM_DB_VERSION

    private fun schemaDir(): File {
        val rel = "schemas/${BaeumDatabase::class.java.name}"
        return listOf(File(rel), File("app/$rel")).first { it.exists() || it.parentFile?.exists() == true }
    }

    @Test
    fun everySchemaVersionIsCommitted() {
        for (v in 1..version) {
            val f = File(schemaDir(), "$v.json")
            assertTrue("Missing Room schema $f — build once and commit it", f.exists())
        }
    }

    @Test
    fun everyVersionStepHasAMigration() {
        val covered = BaeumMigrations.ALL.map { it.startVersion to it.endVersion }.toSet()
        for (v in 1 until version) {
            assertTrue("No Migration($v, ${v + 1}) registered in BaeumMigrations", (v to v + 1) in covered)
        }
    }
}
