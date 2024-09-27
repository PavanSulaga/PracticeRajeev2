package com.example.practicerajeev2

import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController

@Composable
fun AddNoteScreen(navController: NavController, viewModel: NoteViewModel = hiltViewModel()) {
    val title by remember { viewModel.title }
    val content by remember { viewModel.content }

    Scaffold(
        topBar = {
            DetailsTopBar()
        }
    ) { parentPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(parentPadding)) {
            Column(modifier = Modifier.fillMaxSize().padding(12.dp)) {
                TextField(
                    value = title,
                    onValueChange = { newTitle ->
                        viewModel.onTitleChange(newTitle)
                                    },
                    label = { Text("Title") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(16.dp))
                TextField(
                    value = content,
                    onValueChange = { newContent ->
                        viewModel.onContentChange(newContent) },
                    label = { Text("Content") },
                    modifier = Modifier.fillMaxWidth().weight(0.6f)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Yellow,
                        contentColor = Color.Black
                    ),
                    onClick = {
                        viewModel.addNote()
                        navController.popBackStack()
                    },
                    modifier = Modifier.fillMaxWidth().wrapContentHeight().align(Alignment.CenterHorizontally)
                ) {
                    Text("Save")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailsTopBar() {
    val dispatcher = LocalOnBackPressedDispatcherOwner.current?.onBackPressedDispatcher

    TopAppBar(
        title = { Text("Add Your Notes") },
        navigationIcon = {
            Icon(
                painter = painterResource(id = R.drawable.baseline_arrow_back_24),
                contentDescription = "Back",
                tint = Color.Black,
                modifier = Modifier
                    .padding(end = 20.dp)
                    .clickable {
                        dispatcher?.onBackPressed()
                    }
            )
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Color.Yellow,
            titleContentColor = Color.Black,
            navigationIconContentColor = Color.Black
        )
    )
}