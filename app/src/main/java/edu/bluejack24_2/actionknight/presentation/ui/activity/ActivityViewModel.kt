package edu.bluejack24_2.actionknight.presentation.ui.activity

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import edu.bluejack24_2.actionknight.domain.contract.ActivityService
import javax.inject.Inject

@HiltViewModel
class ActivityViewModel @Inject constructor(
    private val activityService: ActivityService
) : ViewModel(){
}