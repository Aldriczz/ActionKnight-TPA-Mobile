package edu.bluejack24_2.actionknight.domain.service

import android.net.Uri
import edu.bluejack24_2.actionknight.data.dto.ShopItems
import edu.bluejack24_2.actionknight.data.model.AvatarItem
import edu.bluejack24_2.actionknight.data.model.BannerItem
import edu.bluejack24_2.actionknight.data.model.OwnedAvatar
import edu.bluejack24_2.actionknight.data.model.OwnedBanner
import edu.bluejack24_2.actionknight.data.model.Resource
import edu.bluejack24_2.actionknight.domain.contract.CloudinaryService
import edu.bluejack24_2.actionknight.domain.contract.ShopService
import edu.bluejack24_2.actionknight.domain.repository.ShopRepository
import java.util.UUID
import javax.inject.Inject

class ShopServiceImpl @Inject constructor(
    private val cloudinaryService: CloudinaryService,
    private val repository: ShopRepository,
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
}