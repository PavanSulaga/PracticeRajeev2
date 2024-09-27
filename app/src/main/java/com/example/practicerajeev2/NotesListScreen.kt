package com.example.practicerajeev2

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteListScreen(navController: NavController, viewModel: NoteViewModel = hiltViewModel()) {
    val notes by viewModel.allNotes.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                modifier = Modifier
                    .wrapContentHeight()
                    .fillMaxWidth(),
                title = {
                    Text(text = "Note List")
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Yellow,
                    titleContentColor = Color.Black,
                    navigationIconContentColor = Color.Black
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                containerColor = Color.Yellow,
                onClick = { navController.navigate("add_note") }) {
                Icon(Icons.Default.Add, contentDescription = "Add Note", tint = Color.Blue)
            }
        }
    ) { parentPadding ->
        LazyColumn(modifier = Modifier
            .fillMaxSize()
            .padding(parentPadding)) {
            items(notes) { note ->
                displayRow(note.title,note.content)
            }
        }
    }
}

@Composable
fun displayRow(title: String, content: String) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(all = 12.dp)
    ) {

        Column {
            Text(
                modifier = Modifier.padding(all = 8.dp),
                text = title,
                style = MaterialTheme.typography.headlineLarge,
                color = Color.Blue
            )

            Text(
                modifier = Modifier.padding(all = 8.dp),
                text = content,
                style = MaterialTheme.typography.headlineSmall,
                color = Color.Black
            )
        }
    }
}


