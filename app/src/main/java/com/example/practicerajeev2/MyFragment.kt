package com.example.practicerajeev2

import android.widget.Toast
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController

@Composable
fun MyFragment(navController: NavController) {

    val viewModel: MyViewModel = hiltViewModel()
    val viewState by viewModel.viewState.collectAsState()

    // Trigger data fetch on initial composition
    LaunchedEffect(Unit) {
        viewModel.dispatch(MyViewAction.LoadData)
    }

    Scaffold(
        topBar = { MyTopBar() },
        content = { _ ->
            Box(modifier = Modifier.fillMaxSize()) {
                when (viewState) {
                    is MyViewState.Loading -> {
                        BeatingHeatIcon()
                    }
                    is MyViewState.Error -> {
                        val errorState = viewState as MyViewState.Error
                        Text(
                            text = errorState.message,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(16.dp)
                        )
                    }
                    is MyViewState.DataLoaded -> {
                        val dataLoadedState = viewState as MyViewState.DataLoaded
                        var textInput by remember { mutableStateOf(dataLoadedState.textInput) }

                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(top = 65.dp)
                        ) {
                            item {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .wrapContentHeight()
                                        .padding(all = 6.dp)
                                        .background(color = MaterialTheme.colorScheme.primary),
                                    contentAlignment = Alignment.Center
                                ) {
                                    TextField(
                                        value = textInput,
                                        onValueChange = {
                                            textInput = it
                                            viewModel.dispatch(MyViewAction.UpdateTextInput(it))
                                        },
                                        label = { Text("Enter text") },
                                        modifier = Modifier.fillMaxWidth().padding(16.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.height(8.dp))
                                Button(
                                    onClick = {
                                        // Navigate to detail using deep link
                                        if (textInput.isEmpty()) navController.navigate("detail/${"No Message To Show"}")
                                        else navController.navigate("detail/$textInput")
                                    },
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp)
                                ) {
                                    Text("Go to Details screen directly")
                                }
                            }
                            items(dataLoadedState.data) { item ->
                                displayRow(dataItem = item, navController = navController)
                            }
                        }
                    }
                }
            }
        },
        floatingActionButton = { MyFAB() },
        floatingActionButtonPosition = FabPosition.End,
        bottomBar = { MyBottomBar() }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyTopBar() {
    var expanded by remember { mutableStateOf(false) }
    val context = LocalContext.current

    TopAppBar(
        title = { Text(text = "MyApp") },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.primary,
            titleContentColor = Color.White,
            navigationIconContentColor = Color.White
        ),
        actions = {
            IconButton(onClick = { expanded = true }) {
                Icon(
                    Icons.Default.MoreVert,
                    contentDescription = "More Options",
                    tint = Color.White
                )
            }
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier.background(color = MaterialTheme.colorScheme.onPrimaryContainer)
            ) {
                DropdownMenuItem(
                    text = { Text("Option 1", color = Color.White) },
                    onClick = {
                        expanded = false
                        Toast.makeText(context, "Option 1 clicked", Toast.LENGTH_SHORT).show()
                    }
                )
                DropdownMenuItem(
                    text = { Text("Option 2",color = Color.White) },
                    onClick = {
                        expanded = false
                        Toast.makeText(context, "Option 2 clicked", Toast.LENGTH_SHORT).show()
                    }
                )
                DropdownMenuItem(
                    text = { Text("Option 3",color = Color.White) },
                    onClick = {
                        expanded = false
                        Toast.makeText(context, "Option 3 clicked", Toast.LENGTH_SHORT).show()
                    }
                )
            }
        }
    )
}

@Composable
fun displayRow(dataItem: DataItem, navController: NavController) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(all = 8.dp)
            .clickable {
                navController.navigate("detail/${dataItem.title}")
            }
    ) {
        Text(
            modifier = Modifier.padding(all = 8.dp),
            text = dataItem.title,
            style = MaterialTheme.typography.headlineSmall,
            color = Color.Blue
        )
    }
}

@Composable
fun MyFAB() {
    ExtendedFloatingActionButton(
        onClick = { /* Handle FAB click here */ },
        containerColor = MaterialTheme.colorScheme.surfaceTint
    ) {
        Text(text = "Extended FAB ")
        Icon(Icons.Default.Add, contentDescription = "Add")
    }
}

@Composable
fun MyBottomBar() {
    val items = listOf(
        BottomBarItem(Icons.Default.Home, "Home"),
        BottomBarItem(Icons.Default.Search, "Search"),
        BottomBarItem(Icons.Default.Notifications, "Notifications"),
        BottomBarItem(Icons.Default.AccountCircle, "Profile")
    )
    BottomAppBar(
        modifier = Modifier.wrapContentHeight(),
        containerColor = MaterialTheme.colorScheme.primary
    ) {
        items.forEach { item ->
            IconButton(
                modifier = Modifier.weight(1f),
                onClick = {}) {
                Icon(
                    imageVector = item.icon,
                    contentDescription = item.contentDescription
                )
            }
        }
    }
}

@Composable
fun BeatingHeatIcon() {
    val infiniteTransition = rememberInfiniteTransition(label = "")
    val scale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(
            animation = tween(500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = ""
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(color = Color.Transparent)
    ) {
        Image(
            painter = painterResource(id = R.drawable.baseline_heart_broken_24),
            contentDescription = "Beating Heat Icon",
            modifier = Modifier.scale(scale),
            colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.primary)
        )
    }
}
