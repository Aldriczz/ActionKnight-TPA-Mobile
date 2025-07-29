package edu.bluejack24_2.actionknight.domain.repository

import edu.bluejack24_2.actionknight.data.dto.ShopItems
import edu.bluejack24_2.actionknight.data.model.AvatarItem
import edu.bluejack24_2.actionknight.data.model.BannerItem
import edu.bluejack24_2.actionknight.data.model.OwnedAvatar
import edu.bluejack24_2.actionknight.data.model.OwnedBanner
import edu.bluejack24_2.actionknight.data.model.Resource

interface ShopRepository {
    suspend fun createAvatarBorder(avatarItem: AvatarItem): Resource<Unit>
    suspend fun createBanner(bannerItem: BannerItem): Resource<Unit>
    suspend fun getAvatarBorders(): Resource<List<AvatarItem>>
    suspend fun getBanners(): Resource<List<BannerItem>>
    suspend fun getAllShopItems(userId: String): Resource<ShopItems>
    suspend fun addAvatar(avatar: OwnedAvatar): Resource<Unit>
    suspend fun addBanner(banner: OwnedBanner): Resource<Unit>
    suspend fun getAvatar(avatarId: String): Resource<String>
    suspend fun getBanner(bannerId: String): Resource<String>
}