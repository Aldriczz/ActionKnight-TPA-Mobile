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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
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
    var maxMemberText by remember { mutableStateOf("10") }
    var maxGroupText by remember { mutableStateOf("5") }

    var nameError by remember { mutableStateOf<String?>(null) }
    var descriptionError by remember { mutableStateOf<String?>(null) }
    var briefDescriptionError by remember { mutableStateOf<String?>(null) }
    var imageError by remember { mutableStateOf<String?>(null) }
    var dateError by remember { mutableStateOf<String?>(null) }
    var locationError by remember { mutableStateOf<String?>(null) }
    var pointsError by remember { mutableStateOf<String?>(null) }
    var maxMemberError by remember { mutableStateOf<String?>(null) }
    var maxGroupError by remember { mutableStateOf<String?>(null) }
    var qualificationsError by remember { mutableStateOf<String?>(null) }
    var goalsError by remember { mutableStateOf<String?>(null) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        activityPictureUri = uri
        imageError = null
    }

    val dateFormatter = remember { SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()) }
    val timeFormatter = remember { SimpleDateFormat("HH:mm", Locale.getDefault()) }

    fun validateForm(): Boolean {
        var isValid = true

        nameError = null
        descriptionError = null
        briefDescriptionError = null
        imageError = null
        dateError = null
        locationError = null
        pointsError = null
        maxMemberError = null
        maxGroupError = null
        qualificationsError = null
        goalsError = null

        if (name.isBlank()) {
            nameError = "Activity name is required"
            isValid = false
        }

        if (description.isBlank()) {
            descriptionError = "Description is required"
            isValid = false
        }

        if (briefDescription.isBlank()) {
            briefDescriptionError = "Brief description is required"
            isValid = false
        }

        if (activityPictureUri == null) {
            imageError = "Activity image is required"
            isValid = false
        }

        if (selectedStartDateTime == null) {
            dateError = "Start date and time is required"
            isValid = false
        } else {
            val currentTime = Calendar.getInstance()
            if (selectedStartDateTime!!.timeInMillis <= currentTime.timeInMillis) {
                dateError = "Start date must be in the future"
                isValid = false
            }
        }

        if (selectedEndDateTime == null && selectedStartDateTime != null) {
            endTimeError = "End time is required"
            isValid = false
        }

        if (locationAddress.isBlank() || selectedLocation == null) {
            locationError = "Location is required"
            isValid = false
        }

        if (points <= 0) {
            pointsError = "Point reward must be greater than 0"
            isValid = false
        }

        if (maxMemberText.isEmpty()) {
            maxMemberError = "Max members is required"
            isValid = false
        } else {
            val memberValue = maxMemberText.toIntOrNull()
            if (memberValue == null || memberValue <= 0) {
                maxMemberError = "Max members must be a valid number greater than 0"
                isValid = false
            } else {
                maxMember = memberValue
            }
        }

        if (maxGroupText.isEmpty()) {
            maxGroupError = "Max group members is required"
            isValid = false
        } else {
            val groupValue = maxGroupText.toIntOrNull()
            val currentMaxMember = maxMemberText.toIntOrNull() ?: maxMember
            if (groupValue == null || groupValue <= 0) {
                maxGroupError = "Max group members must be a valid number greater than 0"
                isValid = false
            } else if (groupValue >= currentMaxMember) {
                maxGroupError = "Max group members must be less than max activity members"
                isValid = false
            } else {
                maxGroup = groupValue
            }
        }

        if (qualifications.isEmpty()) {
            qualificationsError = "At least one qualification is required"
            isValid = false
        }

        if (goals.isBlank()) {
            goalsError = "Goals are required"
            isValid = false
        }

        return isValid
    }

    LaunchedEffect(state) {
        if (state.isSuccess) {
            createActivityViewModel.clearState()
            onNavigateToHome()
        }
    }

    LaunchedEffect(selectedStartDateTime) {
        if (selectedStartDateTime != null) {
            selectedEndDateTime = null
            endTimeError = null
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.systemBars
    ) { paddingValues ->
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
                    .border(
                        1.dp,
                        if (imageError != null) MaterialTheme.colorScheme.error
                        else MaterialTheme.colorScheme.outline
                    )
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

            imageError?.let {
                Text(
                    text = it,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            TextField(
                value = name,
                onValueChange = {
                    name = it
                    nameError = null
                },
                label = { Text("Activities Name") },
                placeholder = { Text("Enter activity name") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                singleLine = true,
                isError = nameError != null,
                colors = TextFieldDefaults.colors(
                    focusedIndicatorColor = MaterialTheme.colorScheme.primary,
                    unfocusedIndicatorColor = MaterialTheme.colorScheme.outline,
                    errorIndicatorColor = MaterialTheme.colorScheme.error,
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                    errorContainerColor = MaterialTheme.colorScheme.errorContainer,
                    cursorColor = MaterialTheme.colorScheme.primary,
                    focusedLabelColor = MaterialTheme.colorScheme.primary,
                    unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    errorLabelColor = MaterialTheme.colorScheme.error
                )
            )

            nameError?.let {
                Text(
                    text = it,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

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
                                        dateError = null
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
                placeholder = { Text("Tap to select date and time") },
                enabled = false,
                isError = dateError != null,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                    errorBorderColor = MaterialTheme.colorScheme.error,
                    disabledBorderColor = if (dateError != null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.outline,
                    disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                    disabledLabelColor = if (dateError != null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                    disabledTextColor = MaterialTheme.colorScheme.onSurface
                )
            )

            dateError?.let {
                Text(
                    text = it,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            Spacer(Modifier.height(12.dp))

            val formattedEndTime = selectedEndDateTime?.let { timeFormatter.format(it.time) } ?: ""
            OutlinedTextField(
                value = formattedEndTime,
                onValueChange = {},
                readOnly = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        selectedStartDateTime?.let { startDateTime ->
                            TimePickerDialog(
                                context,
                                { _, hour, minute ->
                                    val endDateTime = Calendar.getInstance().apply {
                                        time = startDateTime.time
                                        set(Calendar.HOUR_OF_DAY, hour)
                                        set(Calendar.MINUTE, minute)
                                        set(Calendar.SECOND, 0)
                                        set(Calendar.MILLISECOND, 0)
                                    }

                                    if (endDateTime.timeInMillis <= startDateTime.timeInMillis) {
                                        endTimeError = "End time must be after start time."
                                        selectedEndDateTime = null
                                    } else {
                                        selectedEndDateTime = endDateTime
                                        endTimeError = null
                                    }
                                },
                                startDateTime.get(Calendar.HOUR_OF_DAY),
                                startDateTime.get(Calendar.MINUTE),
                                true
                            ).show()
                        } ?: run {
                            endTimeError = "Please select start date and time first."
                        }
                    },
                label = { Text("Select End Time") },
                placeholder = { Text("Tap to select end time") },
                enabled = false,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                    disabledBorderColor = MaterialTheme.colorScheme.outline,
                    disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                    disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    disabledTextColor = MaterialTheme.colorScheme.onSurface
                )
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

            TextField(
                value = locationAddress,
                onValueChange = {
                    locationAddress = it
                    locationError = null
                },
                label = { Text("Location") },
                placeholder = { Text("Enter location address") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                singleLine = true,
                isError = locationError != null,
                colors = TextFieldDefaults.colors(
                    focusedIndicatorColor = MaterialTheme.colorScheme.primary,
                    unfocusedIndicatorColor = MaterialTheme.colorScheme.outline,
                    errorIndicatorColor = MaterialTheme.colorScheme.error,
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                    errorContainerColor = MaterialTheme.colorScheme.errorContainer,
                    cursorColor = MaterialTheme.colorScheme.primary,
                    focusedLabelColor = MaterialTheme.colorScheme.primary,
                    unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    errorLabelColor = MaterialTheme.colorScheme.error
                )
            )

            locationError?.let {
                Text(
                    text = it,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            Spacer(Modifier.height(12.dp))

            TextField(
                value = briefDescription,
                onValueChange = {
                    briefDescription = it
                    briefDescriptionError = null
                },
                label = { Text("Brief Description") },
                placeholder = { Text("Enter a short description") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                singleLine = true,
                isError = briefDescriptionError != null,
                colors = TextFieldDefaults.colors(
                    focusedIndicatorColor = MaterialTheme.colorScheme.primary,
                    unfocusedIndicatorColor = MaterialTheme.colorScheme.outline,
                    errorIndicatorColor = MaterialTheme.colorScheme.error,
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                    errorContainerColor = MaterialTheme.colorScheme.errorContainer,
                    cursorColor = MaterialTheme.colorScheme.primary,
                    focusedLabelColor = MaterialTheme.colorScheme.primary,
                    unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    errorLabelColor = MaterialTheme.colorScheme.error
                )
            )

            briefDescriptionError?.let {
                Text(
                    text = it,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
            Spacer(Modifier.height(12.dp))

            TextField(
                value = description,
                onValueChange = {
                    description = it
                    descriptionError = null
                },
                label = { Text("Description") },
                placeholder = { Text("Enter detailed description") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3,
                isError = descriptionError != null,
                colors = TextFieldDefaults.colors(
                    focusedIndicatorColor = MaterialTheme.colorScheme.primary,
                    unfocusedIndicatorColor = MaterialTheme.colorScheme.outline,
                    errorIndicatorColor = MaterialTheme.colorScheme.error,
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                    errorContainerColor = MaterialTheme.colorScheme.errorContainer,
                    cursorColor = MaterialTheme.colorScheme.primary,
                    focusedLabelColor = MaterialTheme.colorScheme.primary,
                    unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    errorLabelColor = MaterialTheme.colorScheme.error
                )
            )

            descriptionError?.let {
                Text(
                    text = it,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
            Spacer(Modifier.height(12.dp))

            TextField(
                value = goals,
                onValueChange = {
                    goals = it
                    goalsError = null
                },
                label = { Text("Goals") },
                placeholder = { Text("Enter activity goals") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3,
                isError = goalsError != null,
                colors = TextFieldDefaults.colors(
                    focusedIndicatorColor = MaterialTheme.colorScheme.primary,
                    unfocusedIndicatorColor = MaterialTheme.colorScheme.outline,
                    errorIndicatorColor = MaterialTheme.colorScheme.error,
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                    errorContainerColor = MaterialTheme.colorScheme.errorContainer,
                    cursorColor = MaterialTheme.colorScheme.primary,
                    focusedLabelColor = MaterialTheme.colorScheme.primary,
                    unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    errorLabelColor = MaterialTheme.colorScheme.error
                )
            )

            goalsError?.let {
                Text(
                    text = it,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
            Spacer(Modifier.height(12.dp))

            Text("Points: ${points.toInt()}")
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Slider(
                    value = points,
                    onValueChange = {
                        points = it
                        pointsError = null
                    },
                    valueRange = 0f..100f,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(12.dp))
                OutlinedTextField(
                    value = points.toInt().toString(),
                    onValueChange = {
                        val value = it.toIntOrNull()
                        if (value != null && value in 0..100) {
                            points = value.toFloat()
                            pointsError = null
                        }
                    },
                    modifier = Modifier.width(80.dp),
                    singleLine = true,
                    isError = pointsError != null,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                        errorBorderColor = MaterialTheme.colorScheme.error,
                        focusedLabelColor = MaterialTheme.colorScheme.primary,
                        unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        errorLabelColor = MaterialTheme.colorScheme.error,
                        cursorColor = MaterialTheme.colorScheme.primary
                    )
                )
            }

            pointsError?.let {
                Text(
                    text = it,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            Spacer(Modifier.height(12.dp))

            TextField(
                value = maxMemberText,
                onValueChange = { input ->
                    maxMemberText = input
                    if (input.isEmpty()) {
                        maxMemberError = null
                    } else {
                        input.toIntOrNull()?.let { v ->
                            if (v > 0) {
                                maxMember = v
                                maxMemberError = null
                                if (maxGroup >= v) {
                                    maxGroup = maxOf(1, v - 1)
                                    maxGroupText = maxGroup.toString()
                                    maxGroupError = null
                                }
                            } else {
                                maxMemberError = "Must be greater than 0"
                            }
                        } ?: run {
                            maxMemberError = "Please enter a valid number"
                        }
                    }
                },
                label = { Text("Max Activity Members") },
                placeholder = { Text("Total members for activity (e.g., 20)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                isError = maxMemberError != null,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                colors = TextFieldDefaults.colors(
                    focusedIndicatorColor = MaterialTheme.colorScheme.primary,
                    unfocusedIndicatorColor = MaterialTheme.colorScheme.outline,
                    errorIndicatorColor = MaterialTheme.colorScheme.error,
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                    errorContainerColor = MaterialTheme.colorScheme.errorContainer,
                    cursorColor = MaterialTheme.colorScheme.primary,
                    focusedLabelColor = MaterialTheme.colorScheme.primary,
                    unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    errorLabelColor = MaterialTheme.colorScheme.error
                )
            )

            maxMemberError?.let {
                Text(
                    text = it,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
            Text(
                text = "Groups will be created: ${if (maxGroup > 0 && maxMember > 0) kotlin.math.ceil(maxMember.toDouble() / maxGroup).toInt() else 0} groups",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 4.dp)
            )

            Spacer(Modifier.height(12.dp))

            TextField(
                value = maxGroupText,
                onValueChange = { input ->
                    maxGroupText = input
                    if (input.isEmpty()) {
                        maxGroupError = null
                    } else {
                        input.toIntOrNull()?.let { v ->
                            if (v > 0) {
                                val currentMaxMember = maxMemberText.toIntOrNull() ?: maxMember
                                if (v < currentMaxMember) {
                                    maxGroup = v
                                    maxGroupError = null
                                } else {
                                    maxGroupError = "Must be less than total members (${currentMaxMember})"
                                }
                            } else {
                                maxGroupError = "Must be greater than 0"
                            }
                        } ?: run {
                            maxGroupError = "Please enter a valid number"
                        }
                    }
                },
                label = { Text("Max Members per Group") },
                placeholder = { Text("Members per group (e.g., ${maxMember/4})") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                isError = maxGroupError != null,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                colors = TextFieldDefaults.colors(
                    focusedIndicatorColor = MaterialTheme.colorScheme.primary,
                    unfocusedIndicatorColor = MaterialTheme.colorScheme.outline,
                    errorIndicatorColor = MaterialTheme.colorScheme.error,
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                    errorContainerColor = MaterialTheme.colorScheme.errorContainer,
                    cursorColor = MaterialTheme.colorScheme.primary,
                    focusedLabelColor = MaterialTheme.colorScheme.primary,
                    unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    errorLabelColor = MaterialTheme.colorScheme.error
                )
            )

            maxGroupError?.let {
                Text(
                    text = it,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
            Spacer(Modifier.height(12.dp))

            Text("Qualifications", style = MaterialTheme.typography.labelLarge)
            Row {
                OutlinedTextField(
                    value = qualificationInput,
                    onValueChange = { qualificationInput = it },
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("Type qualification here") },
                    isError = qualificationsError != null && qualifications.isEmpty(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                        errorBorderColor = MaterialTheme.colorScheme.error,
                        focusedLabelColor = MaterialTheme.colorScheme.primary,
                        unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        errorLabelColor = MaterialTheme.colorScheme.error,
                        cursorColor = MaterialTheme.colorScheme.primary
                    )
                )
                IconButton(onClick = {
                    if (qualificationInput.isNotBlank()) {
                        qualifications = qualifications + qualificationInput
                        qualificationInput = ""
                        qualificationsError = null
                    }
                }) {
                    Icon(Icons.Default.Add, contentDescription = "Add Qualification")
                }
            }
            qualifications.forEach {
                OutlinedTextField(
                    value = it,
                    onValueChange = {},
                    enabled = false,
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        disabledBorderColor = MaterialTheme.colorScheme.outline,
                        disabledTextColor = MaterialTheme.colorScheme.onSurface,
                        disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                )
            }

            qualificationsError?.let {
                Text(
                    text = it,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            Spacer(Modifier.height(24.dp))

            Button(
                onClick = {
                    if (validateForm()) {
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
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !state.isLoading,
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