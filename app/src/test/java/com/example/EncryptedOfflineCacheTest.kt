package com.example

import android.content.Context
import android.util.Base64
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.EncryptedOfflineCacheStore
import com.example.data.local.EncryptedStorageManager
import com.example.data.local.OfflineWardrobeDatabase
import com.example.data.model.FeedbackAction
import com.example.data.model.Garment
import com.example.data.model.PlannerEntry
import com.example.data.model.SavedOutfit
import com.example.data.model.UserProfile
import com.example.data.model.WishlistEntry
import com.example.data.preferences.UserPreferencesStore
import com.example.data.repository.EncryptedOfflineWardrobeDataSource
import com.example.data.repository.GarmentFlagUpdate
import com.example.data.repository.WardrobeDataSource
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class EncryptedOfflineCacheTest {

    private lateinit var context: Context
    private lateinit var db: OfflineWardrobeDatabase
    private lateinit var storageManager: EncryptedStorageManager
    private lateinit var cacheStore: EncryptedOfflineCacheStore

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        val prefs = context.getSharedPreferences("zari_test_enc_prefs", Context.MODE_PRIVATE)
        prefs.edit().clear().commit()
        storageManager = EncryptedStorageManager.createForTesting(prefs)
        db = OfflineWardrobeDatabase.createInMemoryForTesting(context)
        cacheStore = EncryptedOfflineCacheStore(db.wardrobeDao(), storageManager)
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun `EncryptedStorageManager generates 256-bit passphrase, unique GCM IVs, and rejects tampered or cross-AAD payloads`() {
        val pass1 = storageManager.getOrCreateDatabasePassphraseBytes()
        val pass2 = storageManager.getOrCreateDatabasePassphraseBytes()
        assertEquals(32, pass1.size) // 256-bit key
        assertArrayEquals(pass1, pass2)

        val plain = """{"name":"Royal Banarasi Saree","color":"Crimson"}"""
        val sealed1 = storageManager.sealJson("uid_a", "garment", "g_1", plain)
        val sealed2 = storageManager.sealJson("uid_a", "garment", "g_1", plain)

        assertTrue(sealed1.startsWith("v1:"))
        assertNotEquals("Each encryption must use a fresh random 96-bit IV", sealed1, sealed2)
        assertFalse("Ciphertext must not leak plaintext garment name", sealed1.contains("Banarasi"))
        assertFalse("Ciphertext must not leak plaintext color", sealed1.contains("Crimson"))

        assertEquals(plain, storageManager.unsealJson("uid_a", "garment", "g_1", sealed1))
        assertEquals(plain, storageManager.unsealJson("uid_a", "garment", "g_1", sealed2))

        // Tamper one byte of the GCM ciphertext/tag -> must fail authentication
        val parts = sealed1.split(":", limit = 3)
        val cipherBytes = Base64.decode(parts[2], Base64.NO_WRAP)
        cipherBytes[cipherBytes.lastIndex] = (cipherBytes.lastIndex.toByte().toInt() xor 0xFF).toByte()
        val tampered = "${parts[0]}:${parts[1]}:${Base64.encodeToString(cipherBytes, Base64.NO_WRAP)}"
        assertNull("Tampered GCM ciphertext must be rejected", storageManager.unsealJson("uid_a", "garment", "g_1", tampered))

        // AAD mismatch -> wrong user, wrong entityType, or wrong entityId must be rejected
        assertNull(storageManager.unsealJson("uid_b", "garment", "g_1", sealed1))
        assertNull(storageManager.unsealJson("uid_a", "outfit", "g_1", sealed1))
        assertNull(storageManager.unsealJson("uid_a", "garment", "g_2", sealed1))

        // Encrypted preference helpers & wipe
        storageManager.putEncryptedBoolean("privacy_shield", true)
        storageManager.putEncryptedString("token_meta", "sealed_val")
        assertTrue(storageManager.getEncryptedBoolean("privacy_shield", false))
        assertEquals("sealed_val", storageManager.getEncryptedString("token_meta"))

        storageManager.clearAll()
        assertFalse(storageManager.getEncryptedBoolean("privacy_shield", false))
        assertNull(storageManager.getEncryptedString("token_meta"))
    }

    @Test
    fun `EncryptedOfflineCacheStore persists all entities encrypted at rest in Room and clears cleanly`() = runBlocking {
        val uid = "uid_owner_1"
        val ts = Timestamp(1_765_000_000L, 123_000_000)

        val profile = UserProfile(
            userId = uid,
            preferredName = "Meera Nair",
            climateCity = "Jaipur",
            aesthetics = listOf("Heritage", "Minimal"),
            onboardingCompleted = true,
            updatedAt = ts
        )
        val garment = Garment(
            id = "g_kanjeevaram",
            userId = uid,
            name = "Gold Zari Kanjeevaram",
            category = "Ethnic",
            color = "Antique Gold",
            fabric = "Mulberry Silk",
            wearCount = 7L,
            favorite = true,
            updatedAt = ts
        )
        val outfit = SavedOutfit(
            id = "o_diwali",
            userId = uid,
            title = "Diwali Twilight Look",
            occasion = "Festive",
            garmentIds = listOf("g_kanjeevaram"),
            favorite = true,
            wearCount = 2L,
            updatedAt = ts
        )
        val planner = PlannerEntry(
            id = "p_nov12",
            userId = uid,
            dateKey = "2026-11-12",
            occasion = "Wedding",
            outfitId = "o_diwali",
            outfitTitle = "Diwali Twilight Look",
            garmentIds = listOf("g_kanjeevaram"),
            worn = true,
            destinationCity = "Udaipur",
            updatedAt = ts
        )
        val wishlist = WishlistEntry(
            id = "wish_prod_01",
            userId = uid,
            productId = "prod_01",
            productName = "Chanderi Stole",
            brand = "Raw Mango",
            targetPriceInr = 8500L,
            currentBestPriceInr = 7900L,
            alertEnabled = true,
            updatedAt = ts
        )

        cacheStore.cacheProfile(uid, profile)
        cacheStore.cacheGarments(uid, listOf(garment))
        cacheStore.cacheOutfits(uid, listOf(outfit))
        cacheStore.cachePlanner(uid, listOf(planner))
        cacheStore.cacheWishlist(uid, listOf(wishlist))

        // Verify raw Room rows never store plaintext attributes
        val rawProfile = db.wardrobeDao().getProfileOnce(uid)!!
        val rawGarment = db.wardrobeDao().getGarmentsOnce(uid).single()
        val rawOutfit = db.wardrobeDao().getOutfitsOnce(uid).single()
        val rawPlanner = db.wardrobeDao().getPlannerOnce(uid).single()
        val rawWish = db.wardrobeDao().getWishlistOnce(uid).single()

        assertTrue(rawProfile.sealedPayload.startsWith("v1:"))
        assertFalse(rawProfile.sealedPayload.contains("Meera Nair"))
        assertFalse(rawProfile.sealedPayload.contains("Jaipur"))
        assertFalse(rawGarment.sealedPayload.contains("Kanjeevaram"))
        assertFalse(rawGarment.sealedPayload.contains("Mulberry Silk"))
        assertFalse(rawOutfit.sealedPayload.contains("Diwali Twilight Look"))
        assertFalse(rawPlanner.sealedPayload.contains("Udaipur"))
        assertFalse(rawWish.sealedPayload.contains("Raw Mango"))

        // Verify round-trip decrypted reads via Flows
        val decProfile = cacheStore.observeProfile(uid).first()
        val decGarment = cacheStore.observeGarments(uid).first().single()
        val decOutfit = cacheStore.observeOutfits(uid).first().single()
        val decPlanner = cacheStore.observePlanner(uid).first().single()
        val decWish = cacheStore.observeWishlist(uid).first().single()

        assertEquals("Meera Nair", decProfile?.preferredName)
        assertEquals("Jaipur", decProfile?.climateCity)
        assertEquals(ts, decProfile?.updatedAt)
        assertEquals("Gold Zari Kanjeevaram", decGarment.name)
        assertEquals(7L, decGarment.wearCount)
        assertEquals("Diwali Twilight Look", decOutfit.title)
        assertEquals("Udaipur", decPlanner.destinationCity)
        assertEquals("Raw Mango", decWish.brand)

        val status = cacheStore.getEncryptionStatus(uid)
        assertTrue(status.aes256RecordEncryptionActive)
        assertEquals(1, status.cachedGarmentCount)
        assertTrue(status.lastSyncedEpochMs > 0L)

        // Verify isolation between users
        assertTrue(cacheStore.getGarmentsOnce("other_user").isEmpty())

        cacheStore.clearUserCache(uid)
        assertNull(cacheStore.getProfileOnce(uid))
        assertTrue(cacheStore.getGarmentsOnce(uid).isEmpty())
        assertTrue(cacheStore.getOutfitsOnce(uid).isEmpty())
        assertTrue(cacheStore.getPlannerOnce(uid).isEmpty())
        assertTrue(cacheStore.getWishlistOnce(uid).isEmpty())
    }

    @Test
    fun `EncryptedOfflineWardrobeDataSource serves cached data offline and wipes cache on auth failure`() = runBlocking {
        val uid = "uid_offline_test"
        val seededGarment = Garment(
            id = "g_sync_1",
            userId = uid,
            name = "Ivory Bandhgala",
            category = "Ethnic",
            color = "Ivory",
            wearCount = 3L
        )
        val seededProfile = UserProfile(userId = uid, preferredName = "Aarav", climateCity = "Delhi")

        // Phase 1: Online remote source populates the encrypted Room cache
        val onlineRemote = FakeRemoteDataSource(
            profileFlow = flowOf(seededProfile),
            garmentsFlow = flowOf(listOf(seededGarment))
        )
        val onlineRepo = EncryptedOfflineWardrobeDataSource(onlineRemote, cacheStore)
        assertEquals("Aarav", onlineRepo.observeProfile(uid).first()?.preferredName)
        assertEquals(1, onlineRepo.observeGarments(uid).first().size)

        // Write-through check
        val addedId = onlineRepo.addGarment(uid, Garment(name = "Linen Kurta", category = "Ethnic", color = "Sage")).getOrThrow()
        assertEquals(2, cacheStore.getGarmentsOnce(uid).size)
        onlineRepo.saveOutfit(uid, SavedOutfit(title = "Sangeet Edit", garmentIds = listOf(addedId))).getOrThrow()
        assertEquals(1, cacheStore.getOutfitsOnce(uid).size)

        // Phase 2: Offline launch (remote fails with FirebaseNetworkException) -> immediate hydration + Room fallback!
        val offlineRemote = FakeRemoteDataSource(
            profileFlow = flow { throw FirebaseNetworkException("Offline") },
            garmentsFlow = flow { throw FirebaseNetworkException("Offline") }
        )
        val offlineRepo = EncryptedOfflineWardrobeDataSource(offlineRemote, cacheStore)
        val offlineProfileEmissions = offlineRepo.observeProfile(uid).take(2).toList()
        val offlineGarmentsEmissions = offlineRepo.observeGarments(uid).take(2).toList()
        assertEquals("Aarav", offlineProfileEmissions.last()?.preferredName)
        assertEquals(2, offlineGarmentsEmissions.last().size)

        // Phase 3: Remote rejects with PERMISSION_DENIED -> cache must wipe and exception must propagate
        val unauthorizedRemote = FakeRemoteDataSource(
            profileFlow = flow {
                throw FirebaseFirestoreException("Denied", FirebaseFirestoreException.Code.PERMISSION_DENIED)
            },
            garmentsFlow = flow {
                throw FirebaseFirestoreException("Denied", FirebaseFirestoreException.Code.PERMISSION_DENIED)
            }
        )
        val authFailRepo = EncryptedOfflineWardrobeDataSource(unauthorizedRemote, cacheStore)
        var thrownCode: FirebaseFirestoreException.Code? = null
        try {
            authFailRepo.observeGarments(uid).take(2).toList()
        } catch (e: FirebaseFirestoreException) {
            thrownCode = e.code
        }
        assertEquals(FirebaseFirestoreException.Code.PERMISSION_DENIED, thrownCode)
        assertTrue("Cache must be wiped after PERMISSION_DENIED", cacheStore.getGarmentsOnce(uid).isEmpty())

        // Phase 4: Re-populate and verify deleteAllUserData wipes encrypted storage completely
        onlineRepo.observeOutfits(uid).first()
        onlineRepo.saveOutfit(uid, SavedOutfit(title = "Post-Recovery Look", garmentIds = listOf("g_1"))).getOrThrow()
        assertEquals(1, cacheStore.getOutfitsOnce(uid).size)
        onlineRepo.deleteAllUserData(uid).getOrThrow()
        assertTrue(cacheStore.getOutfitsOnce(uid).isEmpty())
    }

    @Test
    fun `UserPreferencesStore mirrors privacy preferences and wipes EncryptedStorageManager on clearAll`() = runBlocking {
        val prefsStore = UserPreferencesStore(context)
        prefsStore.setAiPhotoConsent(true)
        prefsStore.setPrivacyScreenShield(true)

        val encManager = EncryptedStorageManager.getInstance(context)
        assertTrue(encManager.getEncryptedBoolean("ai_photo_consent", false))
        assertTrue(encManager.getEncryptedBoolean("privacy_screen_shield", false))

        prefsStore.clearAll()
        assertFalse(prefsStore.preferences.first().aiPhotoConsent)
        assertFalse(prefsStore.preferences.first().privacyScreenShield)
        assertFalse(encManager.getEncryptedBoolean("ai_photo_consent", false))
        assertFalse(encManager.getEncryptedBoolean("privacy_screen_shield", false))
    }

    private class FakeRemoteDataSource(
        private val profileFlow: Flow<UserProfile?> = flowOf(null),
        private val garmentsFlow: Flow<List<Garment>> = flowOf(emptyList()),
        private val outfitsFlow: Flow<List<SavedOutfit>> = flowOf(emptyList()),
        private val plannerFlow: Flow<List<PlannerEntry>> = flowOf(emptyList()),
        private val wishlistFlow: Flow<List<WishlistEntry>> = flowOf(emptyList())
    ) : WardrobeDataSource {
        override val isGuest: Boolean = false
        override fun observeProfile(userId: String) = profileFlow
        override fun observeGarments(userId: String) = garmentsFlow
        override fun observeOutfits(userId: String) = outfitsFlow
        override fun observePlanner(userId: String) = plannerFlow
        override fun observeWishlist(userId: String) = wishlistFlow
        override suspend fun saveProfile(userId: String, profile: UserProfile) = Result.success(Unit)
        override suspend fun addGarment(userId: String, garment: Garment) = Result.success("remote_g_new")
        override suspend fun updateGarment(userId: String, garment: Garment) = Result.success(Unit)
        override suspend fun toggleGarmentFlags(
            userId: String,
            garmentId: String,
            favorite: Boolean,
            inLaundry: Boolean,
            archived: Boolean,
            wearCount: Long,
            lastWornDate: String
        ) = Result.success(Unit)
        override suspend fun batchUpdateGarmentFlags(userId: String, updates: List<GarmentFlagUpdate>) =
            Result.success(updates.size)
        override suspend fun deleteGarment(userId: String, garmentId: String) = Result.success(Unit)
        override suspend fun seedStarterCapsule(userId: String) = Result.success(Unit)
        override suspend fun saveOutfit(userId: String, outfit: SavedOutfit) = Result.success("remote_o_new")
        override suspend fun toggleOutfitFavorite(userId: String, outfitId: String, favorite: Boolean, wearCount: Long) =
            Result.success(Unit)
        override suspend fun deleteOutfit(userId: String, outfitId: String) = Result.success(Unit)
        override suspend fun savePlannerEntry(userId: String, entry: PlannerEntry) = Result.success("remote_p_new")
        override suspend fun markPlannerWorn(userId: String, entry: PlannerEntry) = Result.success(Unit)
        override suspend fun deletePlannerEntry(userId: String, entryId: String) = Result.success(Unit)
        override suspend fun saveWishlistEntry(userId: String, entry: WishlistEntry) = Result.success(Unit)
        override suspend fun deleteWishlistEntry(userId: String, wishlistId: String) = Result.success(Unit)
        override suspend fun recordFeedback(userId: String, signature: String, action: FeedbackAction, occasion: String) =
            Result.success(Unit)
        override suspend fun exportUserDataJson(userId: String) = Result.success("{}")
        override suspend fun deleteAllUserData(userId: String) = Result.success(Unit)
    }
}
