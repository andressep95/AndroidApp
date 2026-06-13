package com.example.androidapp.data.local.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.androidapp.data.auth.LocalAuthRepositoryImpl
import com.example.androidapp.data.local.dao.OperationDao
import com.example.androidapp.data.local.dao.ShiftDao
import com.example.androidapp.data.local.dao.UserDao
import com.example.androidapp.data.local.dao.VehicleDao
import com.example.androidapp.data.local.entity.OperationEntity
import com.example.androidapp.data.local.entity.ShiftEntity
import com.example.androidapp.data.local.entity.UserEntity
import com.example.androidapp.data.local.entity.VehicleEntity

private val MIGRATION_3_4 = object : Migration(3, 4) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS shifts (
                id TEXT NOT NULL PRIMARY KEY,
                userId INTEGER NOT NULL,
                username TEXT NOT NULL,
                openedAt INTEGER NOT NULL,
                closedAt INTEGER,
                initialCash INTEGER NOT NULL,
                countedCash INTEGER,
                expectedCash INTEGER,
                cashOpsTotal INTEGER,
                difference INTEGER,
                status TEXT NOT NULL
            )
            """.trimIndent()
        )
    }
}

@Database(
    entities = [VehicleEntity::class, OperationEntity::class, UserEntity::class, ShiftEntity::class],
    version = 4,
    exportSchema = true,
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun vehicleDao(): VehicleDao
    abstract fun operationDao(): OperationDao
    abstract fun userDao(): UserDao
    abstract fun shiftDao(): ShiftDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "parking_pos.db"
                )
                .addMigrations(MIGRATION_3_4)
                .fallbackToDestructiveMigration(true)
                .addCallback(object : Callback() {
                    // onOpen fires after all schema operations are complete (onCreate AND
                    // destructive migration), so it's the safe place to seed initial data.
                    override fun onOpen(db: SupportSQLiteDatabase) {
                        super.onOpen(db)
                        val cursor = db.query("SELECT COUNT(*) FROM users")
                        val count = if (cursor.moveToFirst()) cursor.getInt(0) else 0
                        cursor.close()
                        if (count == 0) {
                            val hash = LocalAuthRepositoryImpl.hashPassword("tuu2024")
                            db.execSQL(
                                "INSERT OR IGNORE INTO users (username, passwordHash, role, createdAt, isActive) " +
                                "VALUES ('operator', '$hash', 'OPERATOR', ${System.currentTimeMillis()}, 1)"
                            )
                        }
                    }
                })
                .build()
                .also { INSTANCE = it }
            }
    }
}
