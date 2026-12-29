package com.elitonluiz1989.data

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        ItemEntity::class,
        ShoppingListEntity::class,
        ItemHistoryEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun itemsDao(): ItemsDao

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE items ADD COLUMN isChecked INTEGER NOT NULL DEFAULT 0")
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `shopping_lists` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `name` TEXT NOT NULL,
                        `budgetCents` INTEGER
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "INSERT OR IGNORE INTO `shopping_lists` (`id`, `name`, `budgetCents`) VALUES (1, 'Shoppist', NULL)"
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `item_history` (
                        `normalizedName` TEXT NOT NULL,
                        `displayName` TEXT NOT NULL,
                        `lastPrice` INTEGER NOT NULL,
                        `lastUnitType` TEXT NOT NULL DEFAULT 'UNIT',
                        `lastWeightGrams` INTEGER NOT NULL DEFAULT 1000,
                        `updatedAt` INTEGER NOT NULL DEFAULT 0,
                        PRIMARY KEY(`normalizedName`)
                    )
                    """.trimIndent()
                )
                db.execSQL("ALTER TABLE `items` ADD COLUMN `unitType` TEXT NOT NULL DEFAULT 'UNIT'")
                db.execSQL("ALTER TABLE `items` ADD COLUMN `weightGrams` INTEGER NOT NULL DEFAULT 1000")
                db.execSQL("ALTER TABLE `items` ADD COLUMN `listId` INTEGER NOT NULL DEFAULT 1")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_items_listId` ON `items` (`listId`)")
            }
        }
    }
}
