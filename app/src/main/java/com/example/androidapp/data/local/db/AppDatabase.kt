package com.example.androidapp.data.local.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.androidapp.data.auth.LocalAuthRepositoryImpl
import com.example.androidapp.data.local.dao.BranchDao
import com.example.androidapp.data.local.dao.OperationDao
import com.example.androidapp.data.local.dao.OrganizationDao
import com.example.androidapp.data.local.dao.ShiftDao
import com.example.androidapp.data.local.dao.UserDao
import com.example.androidapp.data.local.dao.VehicleDao
import com.example.androidapp.data.local.entity.BranchEntity
import com.example.androidapp.data.local.entity.OperationEntity
import com.example.androidapp.data.local.entity.OrganizationEntity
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

private val MIGRATION_4_5 = object : Migration(4, 5) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS organizations (
                id INTEGER NOT NULL PRIMARY KEY AUTOINCREMENT,
                rut TEXT NOT NULL,
                name TEXT NOT NULL,
                address TEXT NOT NULL,
                phone TEXT NOT NULL,
                email TEXT NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS branches (
                id INTEGER NOT NULL PRIMARY KEY AUTOINCREMENT,
                organizationId INTEGER NOT NULL,
                name TEXT NOT NULL,
                businessHours TEXT NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL("ALTER TABLE users ADD COLUMN branchId INTEGER NOT NULL DEFAULT 1")
    }
}

@Database(
    entities = [
        VehicleEntity::class,
        OperationEntity::class,
        UserEntity::class,
        ShiftEntity::class,
        OrganizationEntity::class,
        BranchEntity::class,
    ],
    version = 5,
    exportSchema = true,
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun vehicleDao(): VehicleDao
    abstract fun operationDao(): OperationDao
    abstract fun userDao(): UserDao
    abstract fun shiftDao(): ShiftDao
    abstract fun organizationDao(): OrganizationDao
    abstract fun branchDao(): BranchDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "parking_pos.db"
                )
                .addMigrations(MIGRATION_3_4, MIGRATION_4_5)
                .fallbackToDestructiveMigration(true)
                .addCallback(object : Callback() {
                    override fun onOpen(db: SupportSQLiteDatabase) {
                        super.onOpen(db)
                        seedOrganizationIfEmpty(db)
                        seedOperatorIfEmpty(db)
                    }
                })
                .build()
                .also { INSTANCE = it }
            }

        private fun seedOrganizationIfEmpty(db: SupportSQLiteDatabase) {
            val count = db.query("SELECT COUNT(*) FROM organizations").use {
                if (it.moveToFirst()) it.getInt(0) else 0
            }
            if (count > 0) return
            db.execSQL(
                "INSERT INTO organizations (rut, name, address, phone, email) " +
                "VALUES ('76.123.456-7', 'Estacionamientos Pacífico Ltda.', " +
                "'Av. Providencia 1234, Santiago', '+56 2 2345 6789', 'contacto@estpacifico.cl')"
            )
            db.execSQL(
                "INSERT INTO branches (organizationId, name, businessHours) " +
                "VALUES (1, 'Sede Central', 'Lun-Vie 08:00-20:00 / Sab 09:00-14:00')"
            )
        }

        private fun seedOperatorIfEmpty(db: SupportSQLiteDatabase) {
            val count = db.query("SELECT COUNT(*) FROM users").use {
                if (it.moveToFirst()) it.getInt(0) else 0
            }
            if (count > 0) return
            val hash = LocalAuthRepositoryImpl.hashPassword("tuu2024")
            db.execSQL(
                "INSERT OR IGNORE INTO users (username, passwordHash, role, createdAt, isActive, branchId) " +
                "VALUES ('operator', '$hash', 'OPERATOR', ${System.currentTimeMillis()}, 1, 1)"
            )
        }
    }
}
