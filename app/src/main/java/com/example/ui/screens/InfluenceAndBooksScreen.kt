package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.data.CurriculumOverview
import com.example.data.Deck8AndExpeditionsCurriculum
import com.example.model.BookEntry
import com.example.model.InfluenceProfile
import com.example.ui.theme.SageBotanical
import com.example.viewmodel.AtelierUiState
import kotlin.math.roundToInt

private enum class EcosystemTab {
    INFLUENCES,
    LIBRARY
}

@Composable
fun InfluenceAndBooksScreen(
    state: AtelierUiState,
    onToggleSaveInfluence: (id: String, name: String, currentlySaved: Boolean, notes: String) -> Unit,
    onSaveBook: (BookEntry) -> Unit,
    modifier: Modifier = Modifier
) {
    var activeTab by remember { mutableStateOf(EcosystemTab.INFLUENCES) }
    var editingBook by remember { mutableStateOf<BookEntry?>(null) }
    var showingNewBookDialog by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Reference Archive",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text("Influences & Books", style = MaterialTheme.typography.headlineLarge)
                    Text(
                        text = "Architects, thinkers, and reading notes linked to your studio practice.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Clean equal-width segmented switcher
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        ArchiveSegmentButton(
                            label = "Influences (${CurriculumOverview.influenceProfiles.size})",
                            selected = activeTab == EcosystemTab.INFLUENCES,
                            onClick = { activeTab = EcosystemTab.INFLUENCES },
                            modifier = Modifier.weight(1f)
                        )
                        ArchiveSegmentButton(
                            label = "Library (${state.books.size})",
                            selected = activeTab == EcosystemTab.LIBRARY,
                            onClick = { activeTab = EcosystemTab.LIBRARY },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("tab_reading_library")
                        )
                    }
                }
            }

            if (activeTab == EcosystemTab.LIBRARY) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Reading Shelf",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        OutlinedButton(
                            onClick = { showingNewBookDialog = true },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("add_book_button")
                        ) {
                            Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Add Book")
                        }
                    }
                }
            }

            when (activeTab) {
                EcosystemTab.INFLUENCES -> {
                    items(CurriculumOverview.influenceProfiles, key = { it.id }) { profile ->
                        val saved = state.savedInfluences[profile.id]
                        InfluenceCard(
                            profile = profile,
                            isSaved = saved != null,
                            savedNote = saved?.notes ?: "",
                            onToggleSave = { note ->
                                onToggleSaveInfluence(profile.id, profile.name, saved != null, note)
                            }
                        )
                    }
                }

                EcosystemTab.LIBRARY -> {
                    if (state.books.isEmpty()) {
                        item {
                            OutlinedCard(
                                shape = RoundedCornerShape(18.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surface)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.MenuBook,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(32.dp)
                                    )
                                    Text("Reading Shelf Is Empty", style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        text = "Log architectural books, capture key ideas, and link insights to your Deck or Studio work.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center
                                    )
                                    Button(
                                        onClick = { showingNewBookDialog = true },
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.heightIn(min = 48.dp)
                                    ) {
                                        Text("Add First Book")
                                    }
                                }
                            }
                        }
                    } else {
                        items(state.books, key = { it.bookId }) { book ->
                            BookLibraryCard(
                                book = book,
                                onEdit = { editingBook = book }
                            )
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(24.dp)) }
        }
    }

    if (showingNewBookDialog) {
        BookEditorDialog(
            initial = BookEntry(),
            onDismiss = { showingNewBookDialog = false },
            onSave = { entry ->
                onSaveBook(entry)
                showingNewBookDialog = false
            }
        )
    }

    editingBook?.let { current ->
        BookEditorDialog(
            initial = current,
            onDismiss = { editingBook = null },
            onSave = { updated ->
                onSaveBook(updated)
                editingBook = null
            }
        )
    }
}

@Composable
private fun ArchiveSegmentButton(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(11.dp),
        color = if (selected) MaterialTheme.colorScheme.surface else Color.Transparent,
        shadowElevation = if (selected) 1.dp else 0.dp,
        modifier = modifier
            .heightIn(min = 44.dp)
            .clip(RoundedCornerShape(11.dp))
            .clickable(onClick = onClick)
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun InfluenceCard(
    profile: InfluenceProfile,
    isSaved: Boolean,
    savedNote: String,
    onToggleSave: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    var noteDraft by remember(profile.id, savedNote) { mutableStateOf(savedNote) }

    OutlinedCard(
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { expanded = !expanded }
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = profile.discipline,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(profile.name, style = MaterialTheme.typography.titleLarge)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { onToggleSave(noteDraft) },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = if (isSaved) Icons.Outlined.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = if (isSaved) "Saved influence" else "Save influence",
                            tint = if (isSaved) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Icon(
                        imageVector = if (expanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                        contentDescription = if (expanded) "Collapse" else "Expand",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Text(
                text = profile.keyWork,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Text(profile.coreIdea, style = MaterialTheme.typography.bodyMedium)

            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(
                    modifier = Modifier.padding(top = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.7f))
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("Practice Takeaway", style = MaterialTheme.typography.labelLarge)
                            Text(profile.practiceTakeaway, style = MaterialTheme.typography.bodySmall)
                            Text(
                                text = "Reading: ${profile.recommendedReading}",
                                style = MaterialTheme.typography.labelSmall,
                                color = SageBotanical
                            )
                        }
                    }
                    OutlinedTextField(
                        value = noteDraft,
                        onValueChange = { noteDraft = it },
                        label = { Text("Studio reflection") },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedButton(
                        onClick = { onToggleSave(noteDraft) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text("Save Note & Bookmark")
                    }
                }
            }
        }
    }
}

@Composable
private fun BookLibraryCard(
    book: BookEntry,
    onEdit: () -> Unit
) {
    OutlinedCard(
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onEdit)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(book.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text(book.author, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Text(
                    text = if (book.completed) "Completed" else "${book.progressPercent}%",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (book.completed) SageBotanical else MaterialTheme.colorScheme.primary
                )
            }
            LinearProgressIndicator(
                progress = { book.progressPercent / 100f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(6.dp)),
                color = if (book.completed) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                strokeCap = androidx.compose.ui.graphics.StrokeCap.Round
            )
            if (book.notes.isNotBlank()) {
                Text(book.notes, style = MaterialTheme.typography.bodySmall, maxLines = 3)
            }
            if (book.linkedTargetLabel.isNotBlank()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Link,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp),
                        tint = SageBotanical
                    )
                    Text(
                        text = book.linkedTargetLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = SageBotanical
                    )
                }
            }
        }
    }
}

@Composable
private fun BookEditorDialog(
    initial: BookEntry,
    onDismiss: () -> Unit,
    onSave: (BookEntry) -> Unit
) {
    var title by remember { mutableStateOf(initial.title) }
    var author by remember { mutableStateOf(initial.author) }
    var progress by remember { mutableFloatStateOf(initial.progressPercent.toFloat()) }
    var completed by remember { mutableStateOf(initial.completed) }
    var notes by remember { mutableStateOf(initial.notes) }
    var linkedTargetId by remember { mutableStateOf(initial.linkedTargetId) }
    var linkedTargetLabel by remember { mutableStateOf(initial.linkedTargetLabel) }

    val linkOptions = remember {
        CurriculumOverview.coreDecks.map { "deck_${it.id}" to "Deck ${it.id}: ${it.title}" } +
            Deck8AndExpeditionsCurriculum.masterStudios.take(4).map { "studio_${it.id}" to "Master Studio ${it.id}: ${it.title}" }
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = if (initial.bookId.isBlank()) "Add Book" else "Edit Book Notes",
                    style = MaterialTheme.typography.headlineLarge
                )
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Book Title") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = author,
                    onValueChange = { author = it },
                    label = { Text("Author") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Column {
                    Text(
                        text = "Reading Progress · ${progress.roundToInt()}%",
                        style = MaterialTheme.typography.labelMedium
                    )
                    Slider(
                        value = progress,
                        onValueChange = {
                            progress = it
                            if (it >= 100f) completed = true
                        },
                        valueRange = 0f..100f
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable {
                            completed = !completed
                            if (completed) progress = 100f
                        }
                ) {
                    Checkbox(
                        checked = completed,
                        onCheckedChange = {
                            completed = it
                            if (it) progress = 100f
                        }
                    )
                    Text("Mark Completed", style = MaterialTheme.typography.bodyMedium)
                }
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Key Spatial Ideas & Quotes") },
                    minLines = 3,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Link to Studio or Deck", style = MaterialTheme.typography.labelLarge)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    linkOptions.take(5).forEach { (id, label) ->
                        val selected = linkedTargetId == id
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (selected) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 42.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    if (selected) {
                                        linkedTargetId = ""
                                        linkedTargetLabel = ""
                                    } else {
                                        linkedTargetId = id
                                        linkedTargetLabel = label
                                    }
                                }
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                            )
                        }
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                    ) {
                        Text("Cancel")
                    }
                    Button(
                        enabled = title.isNotBlank() && author.isNotBlank(),
                        onClick = {
                            onSave(
                                initial.copy(
                                    title = title.trim(),
                                    author = author.trim(),
                                    progressPercent = progress.roundToInt(),
                                    completed = completed,
                                    notes = notes,
                                    linkedTargetId = linkedTargetId,
                                    linkedTargetLabel = linkedTargetLabel
                                )
                            )
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                    ) {
                        Text("Save Book")
                    }
                }
            }
        }
    }
}
