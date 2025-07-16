package edu.bluejack24_2.actionknight.presentation.ui.create_activity

import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cloudinary.android.MediaManager
import com.cloudinary.android.callback.ErrorInfo
import com.cloudinary.android.callback.UploadCallback
import com.google.firebase.Timestamp
import dagger.hilt.android.lifecycle.HiltViewModel
import edu.bluejack24_2.actionknight.data.model.Activity
import edu.bluejack24_2.actionknight.data.model.Resource
import edu.bluejack24_2.actionknight.domain.repository.ActivityRepository
import edu.bluejack24_2.actionknight.domain.repository.UserRepository
import edu.bluejack24_2.actionknight.presentation.ui.state.UIState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class CreateActivityViewModel @Inject constructor(
    private val activityRepository: ActivityRepository,
    private val userRepository: UserRepository,
) : ViewModel() {

    private val _createActivityState = MutableStateFlow(UIState())
    val createActivityState: StateFlow<UIState> = _createActivityState.asStateFlow()

    fun createActivity(name : String, pictureUri : Uri,
                       location : String,
                       dateTime: Timestamp,
                       description : String,
                       briefDescription : String,
                       goals : String,
                       qualifications : String,
                       pointRewards : Int
    ) {
        viewModelScope.launch {
            _createActivityState.value = UIState(isLoading = true)

            var creatorId =  userRepository.getCurrentUserInfo().data?.userId
            if(creatorId == null){
                creatorId = "anonymous"
            }

            uploadImageToCloudinary(pictureUri) { pictureUrl ->
                viewModelScope.launch {
                    val newActivity = Activity(
                        activtyId = UUID.randomUUID().toString(),
                        name = name,
                        creatorId = creatorId,
                        pictureUrl = pictureUrl ?: "",
                        location = location,
                        datetime = dateTime,
                        description = description,
                        briefDescription = briefDescription,
                        goals = goals,
                        qualifications = qualifications,
                        pointRewards = pointRewards,
                        score = pointRewards,
                        status = "pending"
                    )

                    when (val result = activityRepository.createActivity(newActivity)) {
                        is Resource.Success -> {
                            _createActivityState.value = UIState(isSuccess = true)
                        }
                        is Resource.Error -> {
                            _createActivityState.value = UIState(errorMessage = result.message)
                        }
                        is Resource.Loading -> {
                            _createActivityState.value = UIState(isLoading = true)
                        }
                    }
                }
            }
        }
    }

    private fun uploadImageToCloudinary(uri: Uri, onComplete: (String?) -> Unit) {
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

    fun clearState() {
        _createActivityState.value = UIState()
    }

    fun signOut() {
        _createActivityState.value = UIState(isSuccess = false)
    }
}