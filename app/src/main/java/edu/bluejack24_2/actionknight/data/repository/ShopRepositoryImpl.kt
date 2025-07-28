package edu.bluejack24_2.actionknight.data.repository

import android.util.Log
import edu.bluejack24_2.actionknight.data.model.AvatarItem
import edu.bluejack24_2.actionknight.data.model.Resource
import edu.bluejack24_2.actionknight.domain.repository.ShopRepository
import kotlinx.coroutines.tasks.await
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.firestore.FirebaseFirestore
import edu.bluejack24_2.actionknight.data.model.Activity
import edu.bluejack24_2.actionknight.data.model.BannerItem
import edu.bluejack24_2.actionknight.data.model.OwnedAvatar
import edu.bluejack24_2.actionknight.data.model.OwnedBanner
import javax.inject.Inject

class ShopRepositoryImpl @Inject constructor(
    private val database: FirebaseDatabase,
    private val firestore: FirebaseFirestore
): ShopRepository {
    override suspend fun createAvatarBorder(avatarItem: AvatarItem): Resource<Unit> {
        return try {
            firestore.collection("avatarBorders")
                .document(avatarItem.avatarId)
                .set(avatarItem)
                .await()

            Log.d("Firestore", "Avatar successfully added!")
            Resource.Success(Unit)
        } catch (e: Exception) {
            Log.w("Firestore", "Error adding avatar", e)
            Resource.Error(e.message ?: "Error creating avatar")
        }
    }

    override suspend fun createBanner(bannerItem: BannerItem): Resource<Unit> {
        return try {
            firestore.collection("banners")
                .document(bannerItem.bannerId)
                .set(bannerItem)
                .await()

            Log.d("Firestore", "Banner successfully added!")
            Resource.Success(Unit)
        } catch (e: Exception) {
            Log.w("Firestore", "Error adding banner", e)
            Resource.Error(e.message ?: "Error creating banner")
        }
    }

    override suspend fun getAvatarBorders(): Resource<List<AvatarItem>> {
        return try {
            val documents = firestore.collection("avatarBorders")
                .get()
                .await()

            var avatarItems = documents.map { document ->
                document.toObject(AvatarItem::class.java)
            }

            Resource.Success(avatarItems)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Error fetching avatarItems")
        }
    }

    override suspend fun getBanners(): Resource<List<BannerItem>> {
        return try {
            val documents = firestore.collection("banners")
                .get()
                .await()

            var bannerItems = documents.map { document ->
                document.toObject(BannerItem::class.java)
            }

            Resource.Success(bannerItems)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Error fetching avatarItems")
        }
    }

    override suspend fun addAvatar(avatar: OwnedAvatar): Resource<Unit> {
        return try {
            firestore.collection("ownedAvatars")
                .document("${avatar.userId}_${avatar.avatarId}")
                .set(avatar)
                .await()

            Log.d("Firestore", "Avatar successfully added!")
            Resource.Success(Unit)
        } catch (e: Exception) {
            Log.w("Firestore", "Error adding avatar", e)
            Resource.Error(e.message ?: "Error adding avatar")
        }
    }

    override suspend fun addBanner(banner: OwnedBanner): Resource<Unit> {
        return try {
            firestore.collection("ownedBanners")
                .document("${banner.userId}_${banner.bannerId}")
                .set(banner)
                .await()

            Log.d("Firestore", "Banner successfully added!")
            Resource.Success(Unit)
        } catch (e: Exception) {
            Log.w("Firestore", "Error adding banner", e)
            Resource.Error(e.message ?: "Error adding banner")
        }
    }

    override suspend fun getAvatar(avatarId: String): Resource<String> {
        return try {
            val document = firestore.collection("ownedAvatars")
                .document(avatarId)
                .get()
                .await()

            if (document.exists()) {
                val avatar = document.toObject(OwnedAvatar::class.java)
                avatar?.let {
                    Resource.Success(it.avatarId)
                } ?: Resource.Error("Failed to parse avatar data")
            } else {
                Resource.Error("avatar not found")
            }
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Error fetching avatar")
        }
    }

    override suspend fun getBanner(bannerId: String): Resource<String> {
        return try {
            val document = firestore.collection("ownedBanners")
                .document(bannerId)
                .get()
                .await()

            if (document.exists()) {
                val banner = document.toObject(OwnedBanner::class.java)
                banner?.let {
                    Resource.Success(it.bannerId)
                } ?: Resource.Error("Failed to parse banner data")
            } else {
                Resource.Error("banner not found")
            }
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Error fetching banner")
        }
    }
}