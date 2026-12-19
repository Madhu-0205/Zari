package com.example.data.local

import android.content.Context
import android.os.Build
import androidx.annotation.VisibleForTesting
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteOpenHelper
import net.zetetic.database.sqlcipher.SupportOpenHelperFactory

@Database(
    entities = [
        CachedUserProfileEntity::class,
        CachedGarmentEntity::class,
        CachedOutfitEntity::class,
        CachedPlannerEntity::class,
        CachedWishlistEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class OfflineWardrobeDatabase : RoomDatabase() {
    abstract fun wardrobeDao(): OfflineWardrobeDao

    companion object {
        const val DATABASE_NAME = "zari_offline_wardrobe.db"

        @Volatile
        private var instance: OfflineWardrobeDatabase? = null

        @Volatile
        private var sqlCipherLoaded = false

        fun getInstance(
            context: Context,
            storageManager: EncryptedStorageManager = EncryptedStorageManager.getInstance(context)
        ): OfflineWardrobeDatabase {
            return instance ?: synchronized(this) {
                instance ?: buildDatabase(
                    appContext = context.applicationContext,
                    storageManager = storageManager
                ).also { instance = it }
            }
        }

        private fun buildDatabase(
            appContext: Context,
            storageManager: EncryptedStorageManager,
            factoryOverride: SupportSQLiteOpenHelper.Factory? = null
        ): OfflineWardrobeDatabase {
            val builder = Room.databaseBuilder(
                appContext,
                OfflineWardrobeDatabase::class.java,
                DATABASE_NAME
            ).fallbackToDestructiveMigration(dropAllTables = true)

            val factory = factoryOverride ?: createSqlCipherFactoryIfSupported(storageManager)
            if (factory != null) {
                builder.openHelperFactory(factory)
            }
            return builder.build()
        }

        private fun createSqlCipherFactoryIfSupported(
            storageManager: EncryptedStorageManager
        ): SupportSQLiteOpenHelper.Factory? {
            if (Build.FINGERPRINT.equals("robolectric", ignoreCase = true)) {
                // Native Android ABIs inside sqlcipher-android AAR do not run on host JVM Robolectric;
                // AES-256-GCM record sealing remains active for Robolectric test verification.
                return null
            }
            if (!sqlCipherLoaded) {
                System.loadLibrary("sqlcipher")
                sqlCipherLoaded = true
            }
            val passphraseBytes = storageManager.getOrCreateDatabasePassphraseBytes()
            return SupportOpenHelperFactory(passphraseBytes)
        }

        @VisibleForTesting
        fun createInMemoryForTesting(context: Context): OfflineWardrobeDatabase {
            return Room.inMemoryDatabaseBuilder(
                context.applicationContext,
                OfflineWardrobeDatabase::class.java
            ).allowMainThreadQueries().build()
        }
    }
}
