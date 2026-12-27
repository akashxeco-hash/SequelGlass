package com.sequelglass.app.ui.screens.collections

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.FolderSpecial
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sequelglass.app.core.designsystem.GlassIconButton
import com.sequelglass.app.core.designsystem.GlassPillButton
import com.sequelglass.app.core.designsystem.MediaArtworkImage
import com.sequelglass.app.core.designsystem.SequelTheme
import com.sequelglass.app.domain.model.MediaType
import com.sequelglass.app.ui.components.CategoryIconBadge
import dev.chrisbanes.haze.HazeState

@Composable
fun CollectionsScreen(
    viewModel: CollectionsViewModel,
    listState: LazyListState,
    hazeState: HazeState,
    onMediaClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val colors = SequelTheme.colors
    var showCreateDialog by remember { mutableStateOf(false) }

    LazyColumn(
        state = listState,
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 128.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(top = 8.dp, bottom = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Collections",
                        style = MaterialTheme.typography.displayLarge,
                        color = colors.textPrimary
                    )
                    Text(
                        text = "Curated lists across every category",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary
                    )
                }
                GlassIconButton(
                    icon = Icons.Rounded.Add,
                    contentDescription = "Create new collection",
                    onClick = { showCreateDialog = true },
                    hazeState = hazeState
                )
            }
        }

        MediaType.entries.forEach { category ->
            val rows = state.grouped[category].orEmpty()
            if (rows.isNotEmpty()) {
                item(key = "header_${category.name}") {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(top = 6.dp)
                    ) {
                        CategoryIconBadge(type = category, size = 30.dp)
                        Text(
                            text = category.displayName,
                            style = MaterialTheme.typography.headlineMedium,
                            color = colors.textPrimary
                        )
                    }
                }
                items(rows, key = { it.collection.id }) { rowModel ->
                    CollectionPreviewRow(
                        model = rowModel,
                        onOpenItem = onMediaClick
                    )
                }
            }
        }
    }

    if (showCreateDialog) {
        CreateCollectionDialog(
            onDismiss = { showCreateDialog = false },
            onCreate = { title, type ->
                viewModel.createCollection(title, type)
                showCreateDialog = false
            }
        )
    }
}

@Composable
private fun CollectionPreviewRow(
    model: CollectionRowModel,
    onOpenItem: (String) -> Unit
) {
    val colors = SequelTheme.colors
    val accent = model.collection.category.accentColor(colors)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(26.dp))
            .background(colors.surfaceCard)
            .border(
                BorderStroke(
                    1.dp,
                    Color.White.copy(alpha = if (colors.isDark) 0.14f else 0.85f)
                ),
                RoundedCornerShape(26.dp)
            )
            .clickable(role = Role.Button) {
                model.previewPosters.firstOrNull()?.let { onOpenItem(it.id) }
            }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = model.collection.title,
                style = MaterialTheme.typography.titleLarge,
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "${model.collection.mediaIds.size} items",
                style = MaterialTheme.typography.bodySmall,
                color = accent
            )
        }

        // 3-poster preview strip
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            if (model.previewPosters.isEmpty()) {
                Box(
                    modifier = Modifier
                        .size(width = 44.dp, height = 64.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(accent.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.FolderSpecial,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(20.dp)
                    )
                }
            } else {
                model.previewPosters.forEach { item ->
                    Box(
                        modifier = Modifier
                            .size(width = 44.dp, height = 64.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .border(0.75.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(10.dp))
                            .clickable(role = Role.Button) { onOpenItem(item.id) }
                    ) {
                        MediaArtworkImage(
                            drawableRes = item.posterRes,
                            remoteUrl = item.remotePosterUrl,
                            contentDescription = item.title,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CreateCollectionDialog(
    onDismiss: () -> Unit,
    onCreate: (String, MediaType) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf(MediaType.MOVIE) }
    val colors = SequelTheme.colors

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New Collection") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Collection name") },
                    placeholder = { Text("e.g., Christopher Nolan") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(MediaType.entries) { type ->
                        GlassPillButton(
                            text = type.displayName,
                            selected = selectedType == type,
                            selectedColor = type.accentColor(colors),
                            onClick = { selectedType = type }
                        )
                    }
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
        confirmButton = {
            TextButton(
                onClick = { onCreate(title, selectedType) },
                enabled = title.trim().isNotEmpty()
            ) {
                Text("Create")
            }
        }
    )
}
