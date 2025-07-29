package edu.bluejack24_2.actionknight.domain.contract

import android.net.Uri
import edu.bluejack24_2.actionknight.data.dto.ShopItems
import edu.bluejack24_2.actionknight.data.model.AvatarItem
import edu.bluejack24_2.actionknight.data.model.BannerItem
import edu.bluejack24_2.actionknight.data.model.Resource

interface ShopService
{
    suspend fun createAvatarBorder(pictureUri : Uri, price : Int, name: String): Resource<Unit>
    suspend fun createBanner(pictureUri : Uri, price: Int, name: String): Resource<Unit>
    suspend fun getAvatarBorders(): Resource<List<AvatarItem>>
    suspend fun getBanners(): Resource<List<BannerItem>>
    suspend fun initializeDefault(uid: String): Resource<Unit>
    suspend fun getAvatar(avatarId: String): Resource<String>
    suspend fun getBanner(bannerId: String): Resource<String>
    suspend fun getAllShopItems(userId: String): Resource<ShopItems>
    suspend fun purchaseAvatarBorder(avatarId:String): Resource<String>
    suspend fun purchaseBanner(bannerId:String): Resource<String>

}