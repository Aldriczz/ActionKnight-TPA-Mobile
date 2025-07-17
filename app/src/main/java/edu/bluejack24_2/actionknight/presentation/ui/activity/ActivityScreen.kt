package edu.bluejack24_2.actionknight.presentation.ui.activity

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import edu.bluejack24_2.actionknight.ui.theme.ActionKnightTheme

@Composable
fun ActivityScreen(
    uid: String
) {
    val activityViewModel: ActivityViewModel = hiltViewModel()
}

@Preview(showBackground = true)
@Composable
fun ActivityScreenPreview() {
    ActionKnightTheme {
        ActivityScreen("sampleUid")
    }
}