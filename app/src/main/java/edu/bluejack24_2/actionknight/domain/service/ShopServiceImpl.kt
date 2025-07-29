package edu.bluejack24_2.actionknight.domain.service

import android.net.Uri
import edu.bluejack24_2.actionknight.data.dto.ShopItems
import edu.bluejack24_2.actionknight.data.model.AvatarItem
import edu.bluejack24_2.actionknight.data.model.BannerItem
import edu.bluejack24_2.actionknight.data.model.OwnedAvatar
import edu.bluejack24_2.actionknight.data.model.OwnedBanner
import edu.bluejack24_2.actionknight.data.model.Resource
import edu.bluejack24_2.actionknight.data.model.User
import edu.bluejack24_2.actionknight.domain.contract.CloudinaryService
import edu.bluejack24_2.actionknight.domain.contract.ShopService
import edu.bluejack24_2.actionknight.domain.contract.UserService
import edu.bluejack24_2.actionknight.domain.repository.ShopRepository
import java.util.UUID
import javax.inject.Inject

class ShopServiceImpl @Inject constructor(
    private val cloudinaryService: CloudinaryService,
    private val repository: ShopRepository,
    private val userService: UserService
): ShopService {
    override suspend fun createAvatarBorder(
        pictureUri: Uri,
        price: Int,
        name: String
    ): Resource<Unit> {
        val pictureUrl = cloudinaryService.uploadImageToCloudinary(pictureUri) ?: ""
        val newAvatar = AvatarItem(
            avatarId = UUID.randomUUID().toString(),
            name = name,
            price = price,
            pictureUrl = pictureUrl,
        )
        return repository.createAvatarBorder(newAvatar)
    }

    override suspend fun createBanner(
        pictureUri: Uri,
        price: Int,
        name: String
    ): Resource<Unit> {
        val pictureUrl = cloudinaryService.uploadImageToCloudinary(pictureUri) ?: ""
        val newBanner = BannerItem(
            bannerId = UUID.randomUUID().toString(),
            name = name,
            price = price,
            pictureUrl = pictureUrl,
        )
        return repository.createBanner(newBanner)
    }

    override suspend fun getAvatarBorders(): Resource<List<AvatarItem>> {
        return repository.getAvatarBorders()
    }

    override suspend fun getBanners(): Resource<List<BannerItem>> {
        return repository.getBanners()
    }

    override suspend fun initializeDefault(uid: String): Resource<Unit> {
        repository.addBanner(OwnedBanner(userId = uid, bannerId = "14aba60e-373b-4c0a-bc2b-6bd43eaf4f21"))
        repository.addAvatar(OwnedAvatar(userId = uid, avatarId = "be422815-80ae-47a3-b421-7a401d24455a"))
        return Resource.Success(Unit)
    }

    override suspend fun getAvatar(avatarId: String): Resource<String> {
        return repository.getAvatar(avatarId)
    }

    override suspend fun getBanner(bannerId: String): Resource<String> {
        return repository.getBanner(bannerId)
    }

    override suspend fun getAllShopItems(userId: String): Resource<ShopItems> {
        return repository.getAllShopItems(userId)
    }

    override suspend fun purchaseAvatarBorder(
        avatarId: String
    ): Resource<String> {
        return try {
            val avatarResult = repository.getAvatarData(avatarId)
            val avatar = (avatarResult as? Resource.Success)?.data
                ?: return Resource.Error("Failed to fetch avatar")

            val userResult = userService.getCurrentUserInfo()
            val user = userResult.data
                ?: return Resource.Error("Failed to fetch user")

            val userId = user.userId

            val pointResult = userService.checkUserPoints(userId)
            val userPoints = (pointResult as? Resource.Success)?.data
                ?: return Resource.Error("Failed to fetch user points")

            if (userPoints < avatar.price) {
                return Resource.Error("Not enough points")
            }

            val purchaseResult = repository.purchaseAvatarBorder(userId, avatarId)
            if (purchaseResult is Resource.Error) return purchaseResult

            val deductResult = userService.deductPoints(userId, avatar.price)
            if (deductResult is Resource.Error) return deductResult

            Resource.Success("Avatar border purchased successfully")
        } catch (e: Exception) {
            Resource.Error("Failed to purchase: ${e.message}")
        }
    }


    override suspend fun purchaseBanner(
        bannerId: String
    ): Resource<String> {
        return try {
            val bannerResult = repository.getBannerData(bannerId)
            val banner = (bannerResult as? Resource.Success)?.data
                ?: return Resource.Error("Failed to fetch banner")

            val userResult = userService.getCurrentUserInfo()
            val user = userResult.data
                ?: return Resource.Error("Failed to fetch user")

            val userId = user.userId

            val pointResult = userService.checkUserPoints(userId)
            val userPoints = (pointResult as? Resource.Success)?.data
                ?: return Resource.Error("Failed to fetch user points")

            if (userPoints < banner.price) {
                return Resource.Error("Not enough points")
            }

            val purchaseResult = repository.purchaseBanner(userId, bannerId)
            if (purchaseResult is Resource.Error) return purchaseResult

            val deductResult = userService.deductPoints(userId, banner.price)
            if (deductResult is Resource.Error) return deductResult

            Resource.Success("Banner purchased successfully")
        } catch (e: Exception) {
            Resource.Error("Failed to purchase: ${e.message}")
        }
    }
}