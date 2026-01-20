package com.s4nj1th.yapnote

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.snapping.SnapPosition
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.io.File

class EditorActivity : ComponentActivity() {
    private lateinit var file: File

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val filePath = intent.getStringExtra("file_path") ?: return finish()
        file = File(filePath)

        setContent {
            YapNoteTheme {
                EditorScreen(
                    file = file,
                    onBack = { finish() }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditorScreen(file: File, onBack: () -> Unit) {
    var content by remember { mutableStateOf(file.readText()) }
    val lines = content.lines()
    val title = lines.firstOrNull()?.removePrefix("#")?.trim() ?: "Untitled"
    val bodyContent = lines.drop(1).joinToString("\n")

    DisposableEffect(Unit) {
        onDispose {
            file.writeText(content)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        title,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF1F2937)
                    )
                },
                navigationIcon = {
                    IconButton(onClick = {
                        file.writeText(content)
                        onBack()
                    }) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color(0xFFA079FF)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.White
                )
            )
        },
        bottomBar = {
            Surface(
                // color = Color(0xFFFAFAFA),
                modifier = Modifier.fillMaxWidth()
            ) {
                val words = bodyContent.split(Regex("\\s+")).filter { it.isNotBlank() }.size
                val chars = bodyContent.length

                Text(
                    text = "$words words • $chars characters",
                    fontSize = 12.sp,
                    color = Color.DarkGray,
                    modifier = Modifier.padding(12.dp),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            }
        },
        containerColor = Color.White
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            BasicTextField(
                value = title,
                onValueChange = { newTitle ->
                    val newContent = "# $newTitle\n${lines.drop(1).joinToString("\n")}"
                    content = newContent
                },
                textStyle = TextStyle(
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1F2937)
                ),
                cursorBrush = SolidColor(Color(0xFFA079FF)),
                decorationBox = { innerTextField ->
                    Box {
                        if (title.isEmpty()) {
                            Text(
                                "Title",
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.LightGray
                            )
                        }
                        innerTextField()
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            BasicTextField(
                value = bodyContent,
                onValueChange = { newBody ->
                    val firstLine = lines.firstOrNull() ?: "# Untitled"
                    content = "$firstLine\n$newBody"
                },
                textStyle = TextStyle(
                    fontSize = 18.sp,
                    color = Color(0xFF374151),
                    // fontFamily = FontFamily.Monospace
                ),
                cursorBrush = SolidColor(Color(0xFFA079FF)),
                decorationBox = { innerTextField ->
                    Box {
                        if (bodyContent.isEmpty()) {
                            Text(
                                "Start yapping...",
                                fontSize = 18.sp,
                                color = Color.LightGray,
                                // fontFamily = FontFamily.Monospace
                            )
                        }
                        innerTextField()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight()
            )
        }
    }
}