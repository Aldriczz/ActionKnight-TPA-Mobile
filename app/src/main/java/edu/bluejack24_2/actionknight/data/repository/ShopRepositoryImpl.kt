package edu.bluejack24_2.actionknight.data.repository

import android.util.Log
import edu.bluejack24_2.actionknight.data.model.AvatarItem
import edu.bluejack24_2.actionknight.data.model.Resource
import edu.bluejack24_2.actionknight.domain.repository.ShopRepository
import kotlinx.coroutines.tasks.await
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.firestore.FirebaseFirestore
import edu.bluejack24_2.actionknight.data.dto.ShopAvatarItem
import edu.bluejack24_2.actionknight.data.dto.ShopBannerItem
import edu.bluejack24_2.actionknight.data.dto.ShopItems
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

    override suspend fun getAllShopItems(userId: String): Resource<ShopItems> {
        return try {
            val avatarBordersTask = firestore.collection("avatarBorders").get()
            val bannersTask = firestore.collection("banners").get()
            val ownedAvatarsTask = firestore.collection("ownedAvatars")
                .whereEqualTo("userId", userId)
                .get()
            val ownedBannersTask = firestore.collection("ownedBanners")
                .whereEqualTo("userId", userId)
                .get()

            val avatarBordersSnapshot = avatarBordersTask.await()
            val bannersSnapshot = bannersTask.await()
            val ownedAvatarsSnapshot = ownedAvatarsTask.await()
            val ownedBannersSnapshot = ownedBannersTask.await()

            val ownedAvatarIds = ownedAvatarsSnapshot.documents.mapNotNull {
                it.getString("avatarId")
            }.toSet()

            val ownedBannerIds = ownedBannersSnapshot.documents.mapNotNull {
                it.getString("bannerId")
            }.toSet()

            val shopAvatarItems = avatarBordersSnapshot.documents.mapNotNull { document ->
                document.toObject(AvatarItem::class.java)?.let { avatarItem ->
                    ShopAvatarItem(
                        avatarItem = avatarItem,
                        owned = ownedAvatarIds.contains(avatarItem.avatarId)
                    )
                }
            }

            val shopBannerItems = bannersSnapshot.documents.mapNotNull { document ->
                document.toObject(BannerItem::class.java)?.let { bannerItem ->
                    ShopBannerItem(
                        bannerItem = bannerItem,
                        owned = ownedBannerIds.contains(bannerItem.bannerId)
                    )
                }
            }

            Resource.Success(ShopItems(shopAvatarItems, shopBannerItems))
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Error fetching all shop items")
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
            val ownedAvatarQuery = firestore.collection("ownedAvatars")
                .whereEqualTo("avatarId", avatarId)
                .get()
                .await()

            if (!ownedAvatarQuery.isEmpty) {
                val ownedAvatar = ownedAvatarQuery.documents.first().toObject(OwnedAvatar::class.java)
                ownedAvatar?.let { owned ->
                    val avatarBorderDocument = firestore.collection("avatarBorders")
                        .document(owned.avatarId)
                        .get()
                        .await()

                    if (avatarBorderDocument.exists()) {
                        val avatarBorder = avatarBorderDocument.toObject(AvatarItem::class.java)
                        avatarBorder?.let { border ->
                            Resource.Success(border.pictureUrl)
                        } ?: Resource.Error("Failed to parse avatar border data")
                    } else {
                        Resource.Error("Avatar border not found")
                    }
                } ?: Resource.Error("Failed to parse owned avatar data")
            } else {
                Resource.Error("Owned avatar not found")
            }
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Error fetching avatar")
        }
    }

    override suspend fun getBanner(bannerId: String): Resource<String> {
        return try {
            val ownedBannerQuery = firestore.collection("ownedBanners")
                .whereEqualTo("bannerId", bannerId)
                .get()
                .await()

            if (!ownedBannerQuery.isEmpty) {
                val ownedBanner = ownedBannerQuery.documents.first().toObject(OwnedBanner::class.java)
                ownedBanner?.let { owned ->
                    val bannerDocument = firestore.collection("banners")
                        .document(owned.bannerId)
                        .get()
                        .await()

                    if (bannerDocument.exists()) {
                        val banner = bannerDocument.toObject(BannerItem::class.java)
                        banner?.let { bannerItem ->
                            Resource.Success(bannerItem.pictureUrl)
                        } ?: Resource.Error("Failed to parse banner data")
                    } else {
                        Resource.Error("Banner not found")
                    }
                } ?: Resource.Error("Failed to parse owned banner data")
            } else {
                Resource.Error("Owned banner not found")
            }
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Error fetching banner")
        }
    }

    override suspend fun getAvatarData(avatarId: String): Resource<AvatarItem> {
        return try {
            val snapshot = firestore.collection("avatarBorders")
                .whereEqualTo("avatarId", avatarId)
                .get()
                .await()

            if (snapshot.isEmpty) {
                Resource.Error("Avatar not found")
            } else {
                val avatar = snapshot.documents.first().toObject(AvatarItem::class.java)
                if (avatar != null) {
                    Resource.Success(avatar)
                } else {
                    Resource.Error("Failed to parse avatar data")
                }
            }
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Error fetching avatar")
        }
    }

    override suspend fun getBannerData(bannerId: String): Resource<BannerItem> {
        return try {
            val snapshot = firestore.collection("banners")
                .whereEqualTo("bannerId", bannerId)
                .get()
                .await()

            if (snapshot.isEmpty) {
                Resource.Error("Banner not found")
            } else {
                val banner = snapshot.documents.first().toObject(BannerItem::class.java)
                if (banner != null) {
                    Resource.Success(banner)
                } else {
                    Resource.Error("Failed to parse banner data")
                }
            }
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Error fetching banner")
        }
    }

    override suspend fun purchaseAvatarBorder(userId: String, avatarId: String): Resource<String> {
        return try {
            val ownedAvatar = OwnedAvatar(userId = userId, avatarId = avatarId)

            firestore.collection("ownedAvatars")
                .add(ownedAvatar)
                .await()

            Resource.Success("Avatar border purchased successfully")
        } catch (e: Exception) {
            Resource.Error("Failed to purchase avatar border: ${e.message}")
        }
    }

    override suspend fun purchaseBanner(userId: String, bannerId: String): Resource<String> {
        return try {
            val ownedBanner = OwnedBanner(userId = userId, bannerId = bannerId)

            firestore.collection("ownedBanners")
                .add(ownedBanner)
                .await()

            Resource.Success("Banner purchased successfully")
        } catch (e: Exception) {
            Resource.Error("Failed to purchase banner: ${e.message}")
        }
    }

}