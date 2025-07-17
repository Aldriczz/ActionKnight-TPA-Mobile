package edu.bluejack24_2.actionknight.presentation.ui.activity

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import edu.bluejack24_2.actionknight.ui.theme.ActionKnightTheme

@Composable
fun ActivityScreen(
    uid: String
) {
    val activityViewModel: ActivityViewModel = hiltViewModel()
    val activity by activityViewModel.activity.collectAsState()
    val state = activityViewModel.activityState.collectAsState().value
    LaunchedEffect(Unit) {
        activityViewModel.getActivity(uid)
    }

    Box(modifier = Modifier.fillMaxSize()){
        Text(activity!!.name, fontSize = 26.sp, fontWeight = FontWeight.Bold)
    }

}

@Preview(showBackground = true)
@Composable
fun ActivityScreenPreview() {
    ActionKnightTheme {
        ActivityScreen("sampleUid")
    }
}