package edu.bluejack24_2.actionknight.domain.contract

import android.net.Uri

interface CloudinaryService {
    suspend fun uploadImageToCloudinary(uri: Uri): String?
    suspend fun uploadPdfToCloudinary(uri: Uri): String?
}