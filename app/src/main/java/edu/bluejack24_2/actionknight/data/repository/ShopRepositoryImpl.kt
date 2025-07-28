package edu.bluejack24_2.actionknight.data.repository

import android.util.Log
import edu.bluejack24_2.actionknight.data.model.AvatarItem
import edu.bluejack24_2.actionknight.data.model.Resource
import edu.bluejack24_2.actionknight.domain.repository.ShopRepository
import kotlinx.coroutines.tasks.await
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener
import com.google.firebase.firestore.FirebaseFirestore
import edu.bluejack24_2.actionknight.data.model.BannerItem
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
}