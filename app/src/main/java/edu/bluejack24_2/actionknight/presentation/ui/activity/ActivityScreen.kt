package edu.bluejack24_2.actionknight.presentation.ui.activity

import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Email
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.rememberAsyncImagePainter
import edu.bluejack24_2.actionknight.presentation.component.activity.DetailTabContent
import edu.bluejack24_2.actionknight.presentation.component.activity.GroupsTabContent
import edu.bluejack24_2.actionknight.presentation.component.activity.MembersTabContent
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Scaffold

@Composable
fun ActivityScreen(
    uid: String,
    onNavigateToHome : () -> Unit,
    onNavigateToChat: (chatId: String) -> Unit = {},
    onNavigateToProfile: (userId: String) -> Unit = {}
) {
    val activityViewModel: ActivityViewModel = hiltViewModel()
    val activity by activityViewModel.activity.collectAsState()
    val activityGroups by activityViewModel.activityGroups.collectAsState()
    val user by activityViewModel.user.collectAsState()
    val activityMembers by activityViewModel.activityMembers.collectAsState()
    val activityState = activityViewModel.activityState.collectAsState().value
    val userGroupNumber by activityViewModel.userGroupNumber.collectAsState()
    val joinActivityState = activityViewModel.joinActivityState.collectAsState().value
    val joinGroupState = activityViewModel.joinGroupState.collectAsState().value
    val leaveGroupState = activityViewModel.leaveGroupState.collectAsState().value
    val leaveActivityState = activityViewModel.leaveActivityState.collectAsState().value
    val kickUserState = activityViewModel.kickUserState.collectAsState().value
    val acceptReportState = activityViewModel.acceptReportState.collectAsState().value
    val submitReportState = activityViewModel.submitReportState.collectAsState().value
    val activityPhotos by activityViewModel.activityPhotos.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }

    val isUserMember = remember(user, activityMembers) {
        user?.let { currentUser ->
            activityMembers.any { member -> member.user!!.userId == currentUser.userId }
        } == true
    }
    val context = LocalContext.current

    val tabTitles = remember(activity, isUserMember) {
        if (activity != null && isUserMember) {
            val totalGroups = if (activity!!.maxGroup > 0) {
                Log.d("Max Member", "Value : ${activity!!.maxMember.toFloat()}")
                Log.d("Max group", "Value : ${activity!!.maxGroup}")
                Log.d("Divide", "Value : ${activity!!.maxMember.toFloat() / activity!!.maxGroup}")
                Log.d("Group count", "Value : ${kotlin.math.ceil(activity!!.maxMember.toFloat() / activity!!.maxGroup)}")
                Log.d("Group count to int", "Value : ${kotlin.math.ceil(activity!!.maxMember.toFloat() / activity!!.maxGroup).toInt()}")
                kotlin.math.ceil(activity!!.maxMember.toFloat() / activity!!.maxGroup).toInt()
            } else {
                1
            }
            if (totalGroups > 1) {
                listOf("Detail", "Members", "Groups")
            } else {
                listOf("Detail", "Members")
            }
        } else {
            listOf("Detail", "Members")
        }
    }

    var selectedTabIndex by remember { mutableStateOf(0) }

    LaunchedEffect(tabTitles) {
        if (selectedTabIndex >= tabTitles.size) {
            selectedTabIndex = 0
        }
    }

    LaunchedEffect(Unit) {
        activityViewModel.getActivity(uid)
        activityViewModel.getCurrentUserInfo()
    }

    LaunchedEffect(activityState.isSuccess) {
        if (activityState.isSuccess) {
            activityViewModel.getActivityMembers(uid)
        }
    }

    LaunchedEffect(user, activity) {
        if (user != null && activity != null && tabTitles.contains("Groups")) {
            activityViewModel.getUserGroup(uid, user!!.userId)
        }
    }

    LaunchedEffect(joinGroupState.isSuccess) {
        if (joinGroupState.isSuccess && user != null) {
            activityViewModel.getUserGroup(uid, user!!.userId)
        }
        activityViewModel.getActivityMembers(uid)
    }

    LaunchedEffect(joinActivityState.isSuccess) {
        if (joinActivityState.isSuccess && user != null) {
            activityViewModel.getUserGroup(uid, user!!.userId)
        }
        activityViewModel.getActivityMembers(uid)
    }

    LaunchedEffect(leaveGroupState.isSuccess) {
        if (leaveGroupState.isSuccess && user != null) {
            activityViewModel.getUserGroup(uid, user!!.userId)
        }
        activityViewModel.getActivityMembers(uid)
    }

    LaunchedEffect(kickUserState.isSuccess) {
        if (kickUserState.isSuccess) {
            Toast.makeText(context, "User kicked successfully", Toast.LENGTH_SHORT).show()
            activityViewModel.getActivityMembers(uid)
        }
    }

    LaunchedEffect(kickUserState.errorMessage) {
        kickUserState.errorMessage?.let { error ->
            Toast.makeText(context, error, Toast.LENGTH_SHORT).show()
        }
    }

    LaunchedEffect(leaveActivityState.isSuccess) {
        if (leaveActivityState.isSuccess && user != null) {
            activityViewModel.getUserGroup(uid, user!!.userId)
        }
        activityViewModel.getActivityMembers(uid)
    }

    LaunchedEffect(acceptReportState.isSuccess) {
        if (acceptReportState.isSuccess && user != null) {
            activityViewModel.getUserGroup(uid, user!!.userId)
        }
        activityViewModel.getActivityMembers(uid)
    }

    LaunchedEffect(activity) {
        if (activity != null) {
            val currentTime = System.currentTimeMillis()
            val endTime = activity!!.endDatetime.toDate().time

            if (currentTime > endTime) {
                activityViewModel.getActivityPhotos(uid)
            }
        }
    }

    LaunchedEffect(submitReportState.isSuccess) {
        if (submitReportState.isSuccess) {
            snackbarHostState.showSnackbar("Report submitted successfully!")
            activityViewModel.getActivity(uid)
            activityViewModel.getActivityMembers(uid)
            if (user != null) {
                activityViewModel.getUserGroup(uid, user!!.userId)
            }
            activityViewModel.clearSubmitReportState()
        }
    }

    LaunchedEffect(submitReportState.errorMessage) {
        submitReportState.errorMessage?.let { errorMessage ->
            snackbarHostState.showSnackbar("Failed to submit report: $errorMessage")
            activityViewModel.clearSubmitReportState()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        contentWindowInsets = WindowInsets.systemBars
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            if (activityState.isSuccess && activity != null) {
                Column(
                    modifier = Modifier.fillMaxSize()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(280.dp)
                    ) {
                        Image(
                            painter = rememberAsyncImagePainter(model = activity!!.pictureUrl),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
                        )

                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    androidx.compose.ui.graphics.Brush.verticalGradient(
                                        colors = listOf(
                                            androidx.compose.ui.graphics.Color.Black.copy(alpha = 0.3f),
                                            androidx.compose.ui.graphics.Color.Transparent,
                                            androidx.compose.ui.graphics.Color.Black.copy(alpha = 0.6f)
                                        )
                                    ),
                                    shape = RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp)
                                )
                        )

                        IconButton(
                            onClick = {
                                onNavigateToHome()
                                activityViewModel.clearState()
                            },
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(16.dp)
                                .background(
                                    MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
                                    CircleShape
                                )
                        ) {
                            Icon(
                                imageVector = Icons.Default.ArrowBack,
                                contentDescription = "Back",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(24.dp)
                        ) {
                            Text(
                                text = activity!!.name,
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Bold,
                                color = androidx.compose.ui.graphics.Color.White
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "By ${activity!!.creator?.username ?: "Unknown"}",
                                fontSize = 16.sp,
                                color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.9f),
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }

                    Spacer(Modifier.height(24.dp))

                    TabRow(
                        selectedTabIndex = selectedTabIndex,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        indicator = { tabPositions ->
                            Box(
                                modifier = Modifier
                                    .tabIndicatorOffset(tabPositions[selectedTabIndex])
                                    .height(4.dp)
                                    .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                                    .background(MaterialTheme.colorScheme.primary)
                            )
                        }
                    ) {
                        tabTitles.forEachIndexed { index, title ->
                            Tab(
                                selected = selectedTabIndex == index,
                                onClick = { selectedTabIndex = index },
                                text = {
                                    Text(
                                        text = title,
                                        fontWeight = if (selectedTabIndex == index) FontWeight.Bold else FontWeight.Medium,
                                        fontSize = 16.sp
                                    )
                                },
                                selectedContentColor = MaterialTheme.colorScheme.primary,
                                unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.background)
                    ) {
                        when (selectedTabIndex) {
                            0 -> DetailTabContent(
                                activity = activity!!,
                                activityViewModel = activityViewModel,
                                activityPhotos = activityPhotos
                            )
                            1 -> MembersTabContent(
                                activity = activity!!,
                                currentUser = user!!,
                                activityMembers = activityMembers,
                                creatorId = activity!!.creatorId,
                                shouldShowAction = tabTitles.size <= 2,
                                onAcceptReportClick = { groupNumber ->
                                    activityViewModel.acceptReport(uid, groupNumber)
                                },
                                onDownloadReportClick = { reportUrl ->
                                    activityViewModel.viewReport(reportUrl, context)
                                },
                                isSubmittingReport = submitReportState.isLoading,
                                onSubmitReportClick = { groupNumber, pdfUri, reportUri ->
                                    activityViewModel.submitReportGroup(uid, groupNumber, pdfUri, reportUri)
                                },
                                onUserClick = onNavigateToProfile,
                                onKickUser = { userId ->
                                    activityViewModel.kickUser(uid, userId)
                                },
                                activityGroup = activityGroups.find { it.groupNumber == 0 },
                            )
                            2 -> {
                                if (tabTitles.size > 2) {
                                    GroupsTabContent(
                                        activity = activity!!,
                                        activityId = uid,
                                        currentUser = user!!,
                                        groupNumber = userGroupNumber,
                                        onJoinClick = { groupNumber ->
                                            activityViewModel.joinActivityGroup(uid, groupNumber)
                                        },
                                        onLeaveClick = { groupNumber ->
                                            activityViewModel.leaveActivityGroup(uid)
                                        } ,
                                        activityMembers = activityMembers,
                                        onNavigateToChat = onNavigateToChat,
                                        onSubmitReportClick = { groupNumber, pdfUri, reportUri ->
                                            activityViewModel.submitReportGroup(uid, groupNumber, pdfUri, reportUri)
                                        },
                                        isSubmittingReport = submitReportState.isLoading,
                                        isAcceptingReport = acceptReportState.isLoading,
                                        activityGroups = activityGroups,
                                        onAcceptReportClick = { groupNumber ->
                                            activityViewModel.acceptReport(uid, groupNumber)
                                        },
                                        onDownloadReportClick = { reportUrl ->
                                            activityViewModel.viewReport(reportUrl, context)
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (activityState.isSuccess && activity != null && isUserMember) {
                FloatingActionButton(
                    onClick = {
                        val defaultGroupChatId = "${uid}-00"
                        onNavigateToChat(defaultGroupChatId)
                    },
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(16.dp),
                    containerColor = MaterialTheme.colorScheme.primary
                ) {
                    Icon(
                        imageVector = Icons.Default.Email,
                        contentDescription = "Group Chat",
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }

            if (activityState.isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.8f)),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.primary,
                        strokeWidth = 4.dp
                    )
                }
            }
        }
    }
}