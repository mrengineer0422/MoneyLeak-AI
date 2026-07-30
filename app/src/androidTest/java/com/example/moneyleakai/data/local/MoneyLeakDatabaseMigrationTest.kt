package com.example.moneyleakai.data.local

import androidx.room.testing.MigrationTestHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.IOException

@RunWith(AndroidJUnit4::class)
class MoneyLeakDatabaseMigrationTest {
    @get:Rule
    val helper = MigrationTestHelper(
        InstrumentationRegistry.getInstrumentation(),
        MoneyLeakDatabase::class.java,
        emptyList(),
        FrameworkSQLiteOpenHelperFactory()
    )

    @Test
    @Throws(IOException::class)
    fun migratesFromVersion1ToVersion3() {
        helper.createDatabase(TEST_DB, 1).apply {
            execSQL(
                """
                INSERT INTO expenses (
                    id, merchant, category, amountPaise, paymentMode, createdAtMillis
                ) VALUES (1, 'SWIGGY', 'Food', 25000, 'UPI', 1735689600000)
                """.trimIndent()
            )
            close()
        }

        helper.runMigrationsAndValidate(
            TEST_DB,
            3,
            true,
            MIGRATION_1_2,
            MIGRATION_2_3
        )
    }

    @Test
    @Throws(IOException::class)
    fun migratesFromVersion2ToVersion3() {
        helper.createDatabase(TEST_DB, 2).apply {
            execSQL(
                """
                INSERT INTO categories (
                    id, name, icon, color, isDefault
                ) VALUES (1, 'Food', 'restaurant', '#F97316', 1)
                """.trimIndent()
            )
            execSQL(
                """
                INSERT INTO budgets (
                    id, categoryId, monthlyLimit, month, alertThreshold, createdAt
                ) VALUES (1, 1, 1000000, '2026-06', 0.8, 1735689600000)
                """.trimIndent()
            )
            close()
        }

        helper.runMigrationsAndValidate(
            TEST_DB,
            3,
            true,
            MIGRATION_2_3
        )
    }

    private companion object {
        const val TEST_DB = "migration-test"
    }
}
