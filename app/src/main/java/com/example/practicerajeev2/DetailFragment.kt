package com.example.practicerajeev2

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import androidx.media3.common.MediaItem
import coil.compose.AsyncImage
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailFragment(text: String?, viewModel: StudentViewModel) {

    var roomCardExpandedState by remember { mutableStateOf(false) }
    val roomCardRrotationState by animateFloatAsState(
        targetValue = if (roomCardExpandedState) 180f else 0f
    )

    var showSheet by remember { mutableStateOf(false) }
    var selectedCountry by remember { mutableStateOf("") }

    if (showSheet) {
        BottomSheet(
            onCountrySelected = { country ->
                selectedCountry = country
                showSheet = false
            }
        )
    }


    Scaffold(
        topBar = {
            DetailsTopBar()
        },
        content = { _ ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                text?.let {
                    Card(
                        modifier = Modifier
                            .wrapContentSize()
                            .padding(top = 80.dp, start = 8.dp, end = 8.dp, bottom = 10.dp)
                    ) {
                        Text(
                            modifier = Modifier.padding(horizontal = 10.dp),
                            text = it,
                            style = androidx.compose.material.MaterialTheme.typography.h6
                        )
                    }
                }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .animateContentSize(
                            animationSpec = tween(
                                durationMillis = 300,
                                easing = LinearOutSlowInEasing
                            )
                        ),
                    onClick = {
                        roomCardExpandedState = !roomCardExpandedState
                    }
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp)
                    ) {
                        Row( modifier = Modifier.background(color = MaterialTheme.colorScheme.primary),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Room DB DropDown",
                                fontSize = 25.sp,
                                fontWeight = FontWeight.Normal,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(6f),
                                color = Color.White
                            )

                            IconButton(
                                modifier = Modifier
                                    .weight(1f)
                                    .rotate(roomCardRrotationState),
                                onClick = {
                                    roomCardExpandedState = !roomCardExpandedState
                                }) {
                                Icon(
                                    imageVector = Icons.Default.ArrowDropDown,
                                    contentDescription = "Drop-Down Arrow",
                                    tint = Color.White
                                )
                            }
                        }

                        if (roomCardExpandedState) {
                            StudentCard(viewModel = viewModel)
                        }
                    }

                }

                ExoPlayerView()
                Carousel()
                BottomSheet(selectedCountry) {
                    showSheet = true
                }
                DatePickerExample()
                DateTimePickerExample()
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BottomSheet(onCountrySelected: (String) -> Unit) {
    val modalBottomSheetState = rememberModalBottomSheetState()

    ModalBottomSheet(
        onDismissRequest = { onCountrySelected("") },
        sheetState = modalBottomSheetState,
        dragHandle = { BottomSheetDefaults.DragHandle() },
    ) {
        CountryList(onCountrySelected)
    }
}

@Composable
fun CountryList(onCountrySelected: (String) -> Unit) {
    val countries = listOf(
        Pair("United States", "\uD83C\uDDFA\uD83C\uDDF8"),
        Pair("Canada", "\uD83C\uDDE8\uD83C\uDDE6"),
        Pair("India", "\uD83C\uDDEE\uD83C\uDDF3"),
        Pair("Germany", "\uD83C\uDDE9\uD83C\uDDEA"),
        Pair("France", "\uD83C\uDDEB\uD83C\uDDF7"),
        Pair("Japan", "\uD83C\uDDEF\uD83C\uDDF5"),
        Pair("China", "\uD83C\uDDE8\uD83C\uDDF3"),
        Pair("Brazil", "\uD83C\uDDE7\uD83C\uDDF7"),
        Pair("Australia", "\uD83C\uDDE6\uD83C\uDDFA"),
        Pair("Russia", "\uD83C\uDDF7\uD83C\uDDFA"),
        Pair("United Kingdom", "\uD83C\uDDEC\uD83C\uDDE7"),
    )

    LazyColumn {
        items(countries) { (country, flag) ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 10.dp, horizontal = 20.dp)
                    .clickable {
                        onCountrySelected("$flag $country")
                    }
            ) {
                Text(
                    text = flag,
                    modifier = Modifier.padding(end = 20.dp)
                )
                Text(text = country)
            }
        }
    }
}

@Composable
fun StudentCard(viewModel: StudentViewModel) {
    val state = viewModel.state.collectAsState().value

    Column(modifier = Modifier.padding(16.dp)) {
        // Clear All Button
        Button(
            onClick = {
                viewModel.onAction(StudentAction.ClearAllStudents)
            },
            modifier = Modifier.padding(bottom = 16.dp)
        ) {
            Text("Clear All Data")
        }

        // Name input
        var name by remember { mutableStateOf("") }
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Name") },
            modifier = Modifier.fillMaxWidth()
        )

        // Age input
        var age by remember { mutableStateOf("") }
        OutlinedTextField(
            value = age,
            onValueChange = { age = it },
            label = { Text("Age") },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )

        // Insert Button
        Button(
            onClick = {
                viewModel.onAction(StudentAction.InsertStudent(name, age.toInt()))
            },
            modifier = Modifier.padding(top = 16.dp)
        ) {
            Text("Save Student")
        }

        // Age input for retrieval
        var searchAge by remember { mutableStateOf("") }
        OutlinedTextField(
            value = searchAge,
            onValueChange = { searchAge = it },
            label = { Text("Search Age") },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )

        // Retrieve Button
        Button(
            onClick = {
                viewModel.onAction(StudentAction.GetStudentsByAge(searchAge.toInt()))
            },
            modifier = Modifier.padding(top = 16.dp)
        ) {
            Text("Retrieve Students")
        }

        // Handle Different States
        when (state) {
            is StudentState.Loading -> {
                CircularProgressIndicator()
            }

            is StudentState.Success -> {
                state.students.forEach { student ->
                    Text("Name: ${student.name}, Age: ${student.age}")
                }
            }

            is StudentState.Error -> {
                Text("Error: ${state.message}", color = Color.Red)
            }

            is StudentState.Empty -> {
                Text("No data available.")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailsTopBar() {
    val dispatcher = LocalOnBackPressedDispatcherOwner.current?.onBackPressedDispatcher

    TopAppBar(
        title = { Text("Details Screen") },
        navigationIcon = {
            Icon(
                painter = painterResource(id = R.drawable.baseline_arrow_back_24),
                contentDescription = "Back",
                tint = Color.White,
                modifier = Modifier
                    .padding(end = 20.dp)
                    .clickable {
                        dispatcher?.onBackPressed()
                    }
            )
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.primary,
            titleContentColor = Color.White,
            navigationIconContentColor = Color.White
        )
    )
}

@Composable
fun ExoPlayerView() {
    // Get the current context
    val context = LocalContext.current
    val EXAMPLE_VIDEO_URI =
        "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4"

    // Initialize ExoPlayer
    val exoPlayer = ExoPlayer.Builder(context).build()

    // Create a MediaSource
    val mediaSource = remember(EXAMPLE_VIDEO_URI) {
        MediaItem.fromUri(EXAMPLE_VIDEO_URI)
    }

    // Set MediaSource to ExoPlayer
    LaunchedEffect(mediaSource) {
        exoPlayer.setMediaItem(mediaSource)
        exoPlayer.prepare()
    }

    // Manage lifecycle events
    DisposableEffect(Unit) {
        onDispose {
            exoPlayer.release()
        }
    }

    // Use AndroidView to embed an Android View (PlayerView) into Compose
    AndroidView(
        factory = { ctx ->
            PlayerView(ctx).apply {
                player = exoPlayer
            }
        },
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp)
            .padding(vertical = 16.dp)
    )
}

@Composable
fun Carousel() {
    val imageUrls = listOf(
        "https://images.unsplash.com/photo-1593642634367-d91a135587b5?crop=entropy&cs=tinysrgb&fit=max&fm=jpg&ixid=MnwzNjUyOXwwfDF8c2VhcmNofDJ8fG5hdHVyZXxlbnwwfHx8fDE2MjI1OTIzNTI&ixlib=rb-1.2.1&q=80&w=400",
        "https://images.unsplash.com/photo-1506748686214-e9df14d4d9d0?crop=entropy&cs=tinysrgb&fit=max&fm=jpg&ixid=MnwzNjUyOXwwfDF8c2VhcmNofDEwfHxuYXR1cmV8ZW58MHx8fHwxNjIyNTkyMzUy&ixlib=rb-1.2.1&q=80&w=400",
        "https://images.unsplash.com/photo-1529070538774-1843cb3265df?crop=entropy&cs=tinysrgb&fit=max&fm=jpg&ixid=MnwzNjUyOXwwfDF8c2VhcmNofDIwfHxuYXR1cmV8ZW58MHx8fHwxNjIyNTkyMzUy&ixlib=rb-1.2.1&q=80&w=400",
        "https://images.unsplash.com/photo-1506748686214-e9df14d4d9d0?crop=entropy&cs=tinysrgb&fit=max&fm=jpg&ixid=MnwzNjUyOXwwfDF8c2VhcmNofDEyfHxuYXR1cmV8ZW58MHx8fHwxNjIyNTkyMzUy&ixlib=rb-1.2.1&q=80&w=400",
        "https://images.unsplash.com/photo-1506748686214-e9df14d4d9d0?crop=entropy&cs=tinysrgb&fit=max&fm=jpg&ixid=MnwzNjUyOXwwfDF8c2VhcmNofDEyfHxuYXR1cmV8ZW58MHx8fHwxNjIyNTkyMzUy&ixlib=rb-1.2.1&q=80&w=400",
        "https://images.unsplash.com/photo-1506748686214-e9df14d4d9d0?crop=entropy&cs=tinysrgb&fit=max&fm=jpg&ixid=MnwzNjUyOXwwfDF8c2VhcmNofDEyfHxuYXR1cmV8ZW58MHx8fHwxNjIyNTkyMzUy&ixlib=rb-1.2.1&q=80&w=400",
        "https://images.unsplash.com/photo-1506748686214-e9df14d4d9d0?crop=entropy&cs=tinysrgb&fit=max&fm=jpg&ixid=MnwzNjUyOXwwfDF8c2VhcmNofDEyfHxuYXR1cmV8ZW58MHx8fHwxNjIyNTkyMzUy&ixlib=rb-1.2.1&q=80&w=400",
        "https://images.unsplash.com/photo-1506748686214-e9df14d4d9d0?crop=entropy&cs=tinysrgb&fit=max&fm=jpg&ixid=MnwzNjUyOXwwfDF8c2VhcmNofDEyfHxuYXR1cmV8ZW58MHx8fHwxNjIyNTkyMzUy&ixlib=rb-1.2.1&q=80&w=400",
    )

    LazyRow(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(imageUrls) { imageUrl ->
            AsyncImage(
                model = imageUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .width(300.dp)
                    .height(200.dp)
                    .clip(RoundedCornerShape(16.dp))
            )
        }
    }
}

@Composable
fun BottomSheet(selectedCountry: String, showSheet: () -> Unit) {
    Row(
        modifier = Modifier.padding(vertical = 20.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        TextField(
            value = selectedCountry,
            onValueChange = {},
            modifier = Modifier
                .padding(end = 16.dp)
                .weight(0.4f)
        )
        Button(
            modifier = Modifier.weight(0.6f),
            onClick = { showSheet() }
        ) {
            Text(text = "Show BottomSheet")
        }
    }
}

@Composable
fun DatePickerExample() {
    var selectedDate by remember { mutableStateOf("") }

    val context = LocalContext.current
    val calendar = Calendar.getInstance()

    val datePickerDialog = DatePickerDialog(
        context,
        { _, year, month, dayOfMonth ->
            val formattedDate = SimpleDateFormat("MM/dd/yyyy", Locale.getDefault())
                .format(calendar.apply { set(year, month, dayOfMonth) }.time)
            selectedDate = formattedDate
        },
        calendar.get(Calendar.YEAR),
        calendar.get(Calendar.MONTH),
        calendar.get(Calendar.DAY_OF_MONTH)
    )

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextField(
                value = selectedDate,
                onValueChange = {},
                modifier = Modifier.padding(end = 16.dp).weight(0.4f)
            )
            Button(modifier = Modifier.weight(0.6f),
                onClick = {
                datePickerDialog.show()
            }) {
                Text(text = "Pick Date")
            }
        }
    }
}

@Composable
fun DateTimePickerExample() {
    var selectedDateTime by remember { mutableStateOf("") }

    val context = LocalContext.current
    val calendar = Calendar.getInstance()
    // TimePickerDialog
    val timePickerDialog = TimePickerDialog(
        context,
        { _, hourOfDay, minute ->
            calendar.set(Calendar.HOUR_OF_DAY, hourOfDay)
            calendar.set(Calendar.MINUTE, minute)
            val formattedDateTime = SimpleDateFormat("HH:mm", Locale.getDefault())
                .format(calendar.time)
            selectedDateTime = formattedDateTime
        },
        calendar.get(Calendar.HOUR_OF_DAY),
        calendar.get(Calendar.MINUTE),
        false
    )

    Column(
        modifier = Modifier
            .fillMaxSize().padding(vertical = 14.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextField(
                value = selectedDateTime,
                onValueChange = {},
                modifier = Modifier.padding(end = 16.dp).weight(0.4f)
            )
            Button(modifier = Modifier.weight(0.6f),onClick = {
                timePickerDialog.show()
            }) {
                Text(text = "Pick Time")
            }
        }
    }
}

