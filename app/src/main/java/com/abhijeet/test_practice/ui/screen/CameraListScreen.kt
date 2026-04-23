package com.abhijeet.test_practice.ui.screen

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.abhijeet.test_practice.data.model.TrafficCamera
import com.abhijeet.test_practice.ui.components.CameraCard
import com.abhijeet.test_practice.ui.components.QuadrantHeader
import com.abhijeet.test_practice.util.CameraSorter
import com.abhijeet.test_practice.viewmodel.CameraListViewModel
import com.abhijeet.test_practice.viewmodel.UiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CameraListScreen(viewModel: CameraListViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsState()
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Calgary Traffic Cameras",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    )
                },
                scrollBehavior = scrollBehavior,
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    scrolledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                ),
            )
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.Center,
        ) {
            when (val state = uiState) {
                is UiState.Loading -> CircularProgressIndicator()
                is UiState.Error   -> ErrorContent(message = state.message, onRetry = viewModel::loadCameras)
                is UiState.Success -> CameraList(cameras = state.cameras)
            }
        }
    }
}



@Composable
private fun CameraList(cameras: List<TrafficCamera>) {
    // Group in encounter order — the list is already sorted by the ViewModel.
    val grouped: Map<String, List<TrafficCamera>> = remember(cameras) {
        cameras.groupByTo(LinkedHashMap()) { CameraSorter.normalizeQuadrant(it.quadrant) }
    }

    // Flatten into a list of display items so LazyColumn can assign stable keys.
    val displayItems: List<ListItem> = remember(grouped) {
        buildList {
            grouped.entries.forEachIndexed { sectionIndex, (quadrant, groupCameras) ->
                add(ListItem.Header(quadrant, groupCameras.size, isFirst = sectionIndex == 0))
                groupCameras.forEach { add(ListItem.CameraEntry(it)) }
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 16.dp),
    ) {
        itemsIndexed(
            items = displayItems,
            key = { _, item ->
                when (item) {
                    is ListItem.Header      -> "header_${item.quadrant}"
                    is ListItem.CameraEntry -> item.camera.cameraLocation
                }
            },
        ) { _, item ->
            when (item) {
                is ListItem.Header -> QuadrantHeader(
                    quadrant = item.quadrant,
                    cameraCount = item.count,
                    topSpacing = if (item.isFirst) 0.dp else 16.dp,
                )
                is ListItem.CameraEntry -> CameraCard(
                    location = item.camera.cameraLocation,
                    imageUrl = item.camera.cameraUrl.url,
                )
            }
        }
    }
}

@Composable
private fun ErrorContent(message: String, onRetry: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.padding(horizontal = 32.dp),
    ) {
        Text(
            text = "Could not load cameras",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.error,
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = onRetry) {
            Text("Retry")
        }
    }
}

private sealed interface ListItem {
    data class Header(val quadrant: String, val count: Int, val isFirst: Boolean) : ListItem
    data class CameraEntry(val camera: TrafficCamera) : ListItem
}
