package com.example.android.storageprovider

import android.widget.ScrollView
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

@Composable
fun TerminalWindow(
    terminalLines:List<String>,
) {
    // 1. Collect the StateFlow as Compose state
    // 2. Track scroll position
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    // 3. Auto-scroll to the bottom on new line emissions
    LaunchedEffect(terminalLines.size) {
        if (terminalLines.isNotEmpty()) {
            coroutineScope.launch {
                listState.animateScrollToItem(terminalLines.size - 1)
            }
        }
    }

    // 4. Render the Terminal UI
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize()
        ) {
            items(
                items = terminalLines,
            ) { line ->
                Text(
                    text = line,
                    color = Color.Black,
                    fontFamily = FontFamily.Monospace,
                    modifier = Modifier.padding(vertical = 2.dp)
                )
            }
        }
    }
}