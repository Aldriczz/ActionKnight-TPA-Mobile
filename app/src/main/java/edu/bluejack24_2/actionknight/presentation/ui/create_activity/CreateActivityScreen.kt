package edu.bluejack24_2.actionknight.presentation.ui.home

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.location.Geocoder
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.firebase.Timestamp
import com.google.maps.android.compose.*
import edu.bluejack24_2.actionknight.presentation.ui.create_activity.CreateActivityViewModel
import edu.bluejack24_2.actionknight.ui.theme.ActionKnightTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateActivityScreen(
    onNavigateToHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    val createActivityViewModel: CreateActivityViewModel = hiltViewModel()
    val state = createActivityViewModel.createActivityState.collectAsState().value

    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var briefDescription by remember { mutableStateOf("") }
    var goals by remember { mutableStateOf("") }
    var points by remember { mutableStateOf(0f) }
    var qualifications by remember { mutableStateOf(listOf<String>()) }
    var qualificationInput by remember { mutableStateOf("") }
    var activityPictureUri by remember { mutableStateOf<Uri?>(null) }
    var selectedStartDateTime by remember { mutableStateOf<Calendar?>(null) }
    var selectedEndDateTime by remember { mutableStateOf<Calendar?>(null) }
    var selectedLocation by remember { mutableStateOf<LatLng?>(null) }
    var locationAddress by remember { mutableStateOf("") }
    var endTimeError by remember { mutableStateOf<String?>(null) }
    var maxMember by remember { mutableStateOf(10) }
    var maxGroup by remember { mutableStateOf(5) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri -> activityPictureUri = uri }

    val dateFormatter = remember { SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()) }
    val timeFormatter = remember { SimpleDateFormat("HH:mm", Locale.getDefault()) }

    LaunchedEffect(state) {
        if (state.isSuccess) {
            createActivityViewModel.clearState()
            onNavigateToHome()
        }
    }

    Scaffold(containerColor = MaterialTheme.colorScheme.background) { paddingValues ->
        Column(
            modifier = modifier
                .padding(paddingValues)
                .fillMaxSize()
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Create Activities", style = MaterialTheme.typography.headlineSmall)

            Box(
                modifier = Modifier
                    .padding(vertical = 16.dp)
                    .size(160.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .border(1.dp, MaterialTheme.colorScheme.outline)
                    .clickable {
                        photoPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                contentAlignment = Alignment.Center
            ) {
                if (activityPictureUri != null) {
                    AsyncImage(
                        model = activityPictureUri,
                        contentDescription = "Uploaded Photo",
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Text("Upload Photo", color = MaterialTheme.colorScheme.outline)
                }
            }

            TextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Activities Name") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(12.dp))

            val formattedStartDate = selectedStartDateTime?.let { dateFormatter.format(it.time) } ?: ""
            OutlinedTextField(
                value = formattedStartDate,
                onValueChange = {},
                readOnly = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        val calendar = Calendar.getInstance()
                        DatePickerDialog(
                            context,
                            { _, y, m, d ->
                                TimePickerDialog(
                                    context,
                                    { _, h, min ->
                                        calendar.set(y, m, d, h, min)
                                        selectedStartDateTime = calendar
                                    },
                                    calendar.get(Calendar.HOUR_OF_DAY),
                                    calendar.get(Calendar.MINUTE),
                                    true
                                ).show()
                            },
                            calendar.get(Calendar.YEAR),
                            calendar.get(Calendar.MONTH),
                            calendar.get(Calendar.DAY_OF_MONTH)
                        ).show()
                    },
                label = { Text("Select Start Date and Time") },
                enabled = false
            )

            Spacer(Modifier.height(12.dp))

            val formattedEndTime = selectedEndDateTime?.let { timeFormatter.format(it.time) } ?: ""
            OutlinedTextField(
                value = formattedEndTime,
                onValueChange = {},
                readOnly = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        val calendar = Calendar.getInstance()
                        TimePickerDialog(
                            context,
                            { _, hour, minute ->
                                val cal = Calendar.getInstance()
                                cal.set(Calendar.HOUR_OF_DAY, hour)
                                cal.set(Calendar.MINUTE, minute)
                                cal.set(Calendar.SECOND, 0)
                                cal.set(Calendar.MILLISECOND, 0)

                                selectedStartDateTime?.let { startCal ->
                                    val endTimeOnly = Calendar.getInstance().apply {
                                        time = cal.time
                                    }
                                    val startTimeOnly = Calendar.getInstance().apply {
                                        set(Calendar.HOUR_OF_DAY, startCal.get(Calendar.HOUR_OF_DAY))
                                        set(Calendar.MINUTE, startCal.get(Calendar.MINUTE))
                                    }
                                    if (endTimeOnly.before(startTimeOnly) || endTimeOnly == startTimeOnly) {
                                        endTimeError = "End time must be after start time."
                                        selectedEndDateTime = null
                                    } else {
                                        selectedEndDateTime = cal
                                        endTimeError = null
                                    }
                                } ?: run {
                                    selectedEndDateTime = cal
                                    endTimeError = null
                                }
                            },
                            calendar.get(Calendar.HOUR_OF_DAY),
                            calendar.get(Calendar.MINUTE),
                            true
                        ).show()
                    },
                label = { Text("Select End Time") },
                enabled = false
            )

            Spacer(Modifier.height(8.dp))

            endTimeError?.let {
                Text(
                    text = it,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.align(Alignment.Start).padding(top = 4.dp)
                )
            }

            Spacer(Modifier.height(12.dp))

            Text("Select Location", style = MaterialTheme.typography.labelLarge)

            val cameraPositionState = rememberCameraPositionState {
                position = CameraPosition.fromLatLngZoom(LatLng(-6.2, 106.8), 10f)
            }

            GoogleMap(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp),
                cameraPositionState = cameraPositionState,
                onMapClick = { latLng ->
                    selectedLocation = latLng
                    coroutineScope.launch(Dispatchers.IO) {
                        val geocoder = Geocoder(context, Locale.getDefault())
                        try {
                            val addresses = geocoder.getFromLocation(latLng.latitude, latLng.longitude, 1)
                            locationAddress = addresses?.firstOrNull()?.getAddressLine(0) ?: "Unknown location"
                        } catch (e: Exception) {
                            locationAddress = "Location lookup failed"
                        }
                    }
                }
            ) {
                selectedLocation?.let {
                    Marker(state = MarkerState(position = it))
                }
            }

            Spacer(Modifier.height(8.dp))

            TextField(value = locationAddress, onValueChange = { locationAddress = it }, label = { Text("Location") }, modifier = Modifier.fillMaxWidth())

            Spacer(Modifier.height(12.dp))

            TextField(value = briefDescription, onValueChange = { briefDescription = it }, label = { Text("Brief Description") }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(12.dp))

            TextField(value = description, onValueChange = { description = it }, label = { Text("Description") }, modifier = Modifier.fillMaxWidth(), minLines = 3)
            Spacer(Modifier.height(12.dp))

            TextField(value = goals, onValueChange = { goals = it }, label = { Text("Goals") }, modifier = Modifier.fillMaxWidth(), minLines = 3)
            Spacer(Modifier.height(12.dp))

            Text("Points: ${points.toInt()}")
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Slider(value = points, onValueChange = { points = it }, valueRange = 0f..100f, modifier = Modifier.weight(1f))
                Spacer(modifier = Modifier.width(12.dp))
                OutlinedTextField(
                    value = points.toInt().toString(),
                    onValueChange = {
                        val value = it.toIntOrNull()
                        if (value != null && value in 0..100) points = value.toFloat()
                    },
                    modifier = Modifier.width(64.dp),
                    singleLine = true
                )
            }

            Spacer(Modifier.height(12.dp))

            TextField(
                value = maxMember.toString(), 
                onValueChange = { 
                    it.toIntOrNull()?.let { v -> 
                        if (v > 0) maxMember = v 
                    }
                }, 
                label = { Text("Max Members") }, 
                modifier = Modifier.fillMaxWidth(), 
                singleLine = true,
                placeholder = { Text("Enter number of members (e.g., 10)") }
            )
            Spacer(Modifier.height(12.dp))

            TextField(
                value = maxGroup.toString(), 
                onValueChange = { 
                    it.toIntOrNull()?.let { v -> 
                        if (v > 0) maxGroup = v 
                    }
                }, 
                label = { Text("Max Members per Group") }, 
                modifier = Modifier.fillMaxWidth(), 
                singleLine = true,
                placeholder = { Text("Enter members per group (e.g., 5)") }
            )
            Spacer(Modifier.height(12.dp))

            Text("Qualifications", style = MaterialTheme.typography.labelLarge)
            Row {
                OutlinedTextField(value = qualificationInput, onValueChange = { qualificationInput = it }, modifier = Modifier.weight(1f), placeholder = { Text("Type here") })
                IconButton(onClick = {
                    if (qualificationInput.isNotBlank()) {
                        qualifications = qualifications + qualificationInput
                        qualificationInput = ""
                    }
                }) {
                    Icon(Icons.Default.Add, contentDescription = "Add Qualification")
                }
            }
            qualifications.forEach {
                OutlinedTextField(value = it, onValueChange = {}, enabled = false, modifier = Modifier.fillMaxWidth().padding(top = 4.dp))
            }

            Spacer(Modifier.height(24.dp))

            val isFormValid = name.isNotBlank() && description.isNotBlank() && goals.isNotBlank() &&
                    activityPictureUri != null && selectedStartDateTime != null && selectedLocation != null && 
                    endTimeError == null && maxMember > 0 && maxGroup > 0

            Button(
                onClick = {
                    createActivityViewModel.createActivity(
                        name = name,
                        location = locationAddress,
                        description = description,
                        pictureUri = activityPictureUri!!,
                        goals = goals,
                        pointRewards = points.toInt(),
                        qualifications = qualifications.joinToString(", "),
                        briefDescription = briefDescription,
                        startDateTime = Timestamp(selectedStartDateTime!!.time),
                        endDateTime = Timestamp(selectedEndDateTime!!.time),
                        maxMember = maxMember,
                        maxGroup = maxGroup,
                        context = context
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = isFormValid && !state.isLoading,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                shape = RoundedCornerShape(12.dp)
            ) {
                if (state.isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), color = MaterialTheme.colorScheme.onPrimary)
                } else {
                    Text("Create Event", color = MaterialTheme.colorScheme.onPrimary)
                }
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}

@Preview(showBackground = true)
@Composable
fun CreateActivityScreenPreview() {
    ActionKnightTheme {
        CreateActivityScreen(onNavigateToHome = {})
    }
}
