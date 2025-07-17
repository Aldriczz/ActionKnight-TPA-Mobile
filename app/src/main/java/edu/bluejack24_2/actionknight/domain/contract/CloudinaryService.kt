package edu.bluejack24_2.actionknight.domain.contract

import android.net.Uri

interface CloudinaryService {
    fun uploadImageToCloudinary(uri: Uri, onComplete: (String?) -> Unit)
    suspend fun uploadImageToCloudinary(uri: Uri): String?
}