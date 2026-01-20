package com.s4nj1th.yapnote

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

data class Note(
    val file: File,
    val title: String,
    val preview: String,
    val modified: Long
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val notesDir = File(getExternalFilesDir(null), "notes")
        if (!notesDir.exists()) {
            notesDir.mkdirs()
        }

        setContent {
            YapNoteTheme {
                NotesListScreen(
                    notesDir = notesDir,
                    onNoteClick = { file ->
                        startActivity(Intent(this, EditorActivity::class.java).apply {
                            putExtra("file_path", file.absolutePath)
                        })
                    },
                    onNewNote = {
                        val newFile = File(notesDir, "Note_${System.currentTimeMillis()}.md")
                        newFile.writeText("# Untitled\n\n")
                        startActivity(Intent(this, EditorActivity::class.java).apply {
                            putExtra("file_path", newFile.absolutePath)
                        })
                    }
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotesListScreen(
    notesDir: File,
    onNoteClick: (File) -> Unit,
    onNewNote: () -> Unit
) {
    val notes = remember {
        mutableStateOf(loadNotes(notesDir))
    }

    LaunchedEffect(Unit) {
        notes.value = loadNotes(notesDir)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "YapNote",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                },
                actions = {
                    IconButton(onClick = onNewNote) {
                        Icon(
                            Icons.Default.Add,
                            contentDescription = "New Note",
                            tint = Color(0xFFA079FF)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.White
                )
            )
        },
        containerColor = Color(0xFFFAFAFA)
    ) { padding ->
        if (notes.value.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        "No notes yet",
                        fontSize = 18.sp,
                        color = Color.Gray
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Tap + to create your first note",
                        fontSize = 14.sp,
                        color = Color.LightGray
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                items(notes.value) { note ->
                    NoteItem(note = note, onClick = { onNoteClick(note.file) })
                    HorizontalDivider(color = Color(0xFFE5E5E5), thickness = 0.5.dp)
                }
            }
        }
    }
}

@Composable
fun NoteItem(note: Note, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .clickable(onClick = onClick)
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Text(
                text = note.title,
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF1F2937),
                modifier = Modifier.weight(1f)
            )
            Text(
                text = formatDate(note.modified),
                fontSize = 12.sp,
                color = Color.Gray
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = note.preview,
            fontSize = 14.sp,
            color = Color.Gray,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

fun loadNotes(notesDir: File): List<Note> {
    return notesDir.listFiles { file -> file.extension == "md" }
        ?.map { file ->
            val content = file.readText()
            val lines = content.lines().filter { it.isNotBlank() }
            val title = lines.firstOrNull()?.removePrefix("#")?.trim() ?: "Untitled"
            val preview = lines.drop(1).firstOrNull() ?: "No additional text"
            Note(file, title, preview, file.lastModified())
        }
        ?.sortedByDescending { it.modified }
        ?: emptyList()
}

fun formatDate(timestamp: Long): String {
    val now = System.currentTimeMillis()
    val diff = now - timestamp
    val days = diff / (1000 * 60 * 60 * 24)

    return when {
        days == 0L -> "Today"
        days == 1L -> "Yesterday"
        days < 7 -> "$days days ago"
        else -> SimpleDateFormat("MMM d", Locale.getDefault()).format(Date(timestamp))
    }
}

@Composable
fun YapNoteTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Color(0xFFA079FF),
            background = Color.White,
            surface = Color.White
        ),
        content = content
    )
}