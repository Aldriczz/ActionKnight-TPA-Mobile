package edu.bluejack24_2.actionknight.domain.repository

import edu.bluejack24_2.actionknight.data.model.AvatarItem
import edu.bluejack24_2.actionknight.data.model.BannerItem
import edu.bluejack24_2.actionknight.data.model.Resource

interface ShopRepository {
    suspend fun createAvatarBorder(avatarItem: AvatarItem): Resource<Unit>
    suspend fun createBanner(bannerItem: BannerItem): Resource<Unit>
    suspend fun getAvatarBorders(): Resource<List<AvatarItem>>
    suspend fun getBanners(): Resource<List<BannerItem>>
}