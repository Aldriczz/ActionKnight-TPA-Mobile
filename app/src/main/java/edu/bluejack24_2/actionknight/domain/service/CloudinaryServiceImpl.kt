package edu.bluejack24_2.actionknight.domain.service

import android.net.Uri
import android.util.Log
import com.cloudinary.android.MediaManager
import com.cloudinary.android.callback.ErrorInfo
import com.cloudinary.android.callback.UploadCallback
import edu.bluejack24_2.actionknight.domain.contract.CloudinaryService
import javax.inject.Inject
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine

class CloudinaryServiceImpl @Inject constructor() : CloudinaryService {
    override fun uploadImageToCloudinary(uri: Uri, onComplete: (String?) -> Unit) {
        MediaManager.get().upload(uri).callback(object : UploadCallback {
            override fun onStart(requestId: String?) {
                Log.d("CloudinaryUpload", "Upload started with requestId: $requestId")
            }

            override fun onProgress(requestId: String?, bytes: Long, totalBytes: Long) {
                val progress = (bytes * 100 / totalBytes)
                Log.d("CloudinaryUpload", "Upload progress: $progress%")
            }

            override fun onSuccess(requestId: String?, resultData: Map<*, *>?) {
                val url = resultData?.get("secure_url") as? String
                Log.d("CloudinaryUpload", "Upload successful! URL: $url")
                Log.d("CloudinaryUpload", "Full result data: $resultData")
                onComplete(url)
            }

            override fun onError(requestId: String?, error: ErrorInfo?) {
                Log.e("CloudinaryUpload", "Upload failed: ${error?.description}")
                onComplete(null)
            }

            override fun onReschedule(requestId: String?, error: ErrorInfo?) {
                Log.w("CloudinaryUpload", "Upload rescheduled: ${error?.description}")
                onComplete(null)
            }
        }).dispatch()
    }

    override suspend fun uploadImageToCloudinary(uri: Uri): String? {
        return suspendCoroutine { continuation ->
            MediaManager.get().upload(uri).callback(object : UploadCallback {
                override fun onStart(requestId: String?) {
                    Log.d("CloudinaryUpload", "Upload started with requestId: $requestId")
                }

                override fun onProgress(requestId: String?, bytes: Long, totalBytes: Long) {
                    val progress = (bytes * 100 / totalBytes)
                    Log.d("CloudinaryUpload", "Upload progress: $progress%")
                }

                override fun onSuccess(requestId: String?, resultData: Map<*, *>?) {
                    val url = resultData?.get("secure_url") as? String
                    Log.d("CloudinaryUpload", "Upload successful! URL: $url")
                    Log.d("CloudinaryUpload", "Full result data: $resultData")
                    continuation.resume(url)
                }

                override fun onError(requestId: String?, error: ErrorInfo?) {
                    Log.e("CloudinaryUpload", "Upload failed: ${error?.description}")
                    continuation.resume(null)
                }

                override fun onReschedule(requestId: String?, error: ErrorInfo?) {
                    Log.w("CloudinaryUpload", "Upload rescheduled: ${error?.description}")
                    continuation.resume(null)
                }
            }).dispatch()
        }
    }
}