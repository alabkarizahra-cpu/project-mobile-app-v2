package ui.screens


import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.horizontalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.project_mobile_app.R
import android.app.DatePickerDialog
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.platform.LocalContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import androidx.lifecycle.viewmodel.compose.viewModel
import data.JournalEntry
private data class JournalMemory(
    val id: String,
    val title: String,
    val date: String,
    val location: String,
    val description: String,
    val image: Int = 0,
    val isThisMonth: Boolean = false,
    val photoUri: String? = null
)
@Composable
fun TravelJournalRoute(
    onBackClick: () -> Unit = {},
    onFilterClick: () -> Unit = {},
    onAddEntryClick: () -> Unit = {},
    onMemoryClick: (Int) -> Unit = {},
    journalViewModel: TravelJournalViewModel = viewModel()
) {
    val state by journalViewModel.uiState.collectAsState()

    TravelJournalScreen(
        onBackClick = onBackClick,
        onFilterClick = onFilterClick,
        onAddEntryClick = onAddEntryClick,
        onMemoryClick = onMemoryClick,
        journalState = state,
        onSaveMemory = journalViewModel::addEntry
    )
}
@Composable
fun TravelJournalScreen(
    onBackClick: () -> Unit = {},
    onFilterClick: () -> Unit = {},
    onAddEntryClick: () -> Unit = {},
    onMemoryClick: (Int) -> Unit = {},
    journalState: TravelJournalUiState = TravelJournalUiState(),
    onSaveMemory: (JournalEntry, () -> Unit) -> Unit = { _, _ -> }
) {
    val colors = MaterialTheme.colorScheme

    var search by rememberSaveable { mutableStateOf("") }
    var selectedFilter by rememberSaveable {
        mutableStateOf("All entries")
    }

    val currentMonth = SimpleDateFormat("yyyy-MM", Locale.US)
        .format(java.util.Date())

    val memories = journalState.entries.map { entry ->
        JournalMemory(
            id = entry.id,
            title = entry.title,
            date = entry.date,
            location = entry.location,
            description = entry.description,
            isThisMonth = entry.date.startsWith("$currentMonth-")
        )
    }
    val context = LocalContext.current

    var showAddEntry by rememberSaveable { mutableStateOf(false) }
    var editingEntryId by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedMemoryId by rememberSaveable {
        mutableStateOf<String?>(null)
    }

    var entryTitle by rememberSaveable { mutableStateOf("") }
    var entryLocation by rememberSaveable { mutableStateOf("") }
    var entryNotes by rememberSaveable { mutableStateOf("") }
    var entryDate by rememberSaveable { mutableStateOf("") }
    var entryPhoto by rememberSaveable {
        mutableStateOf<String?>(null)
    }

    val photoPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) entryPhoto = uri.toString()
    }

    if (showAddEntry) {
        AlertDialog(
            onDismissRequest = { showAddEntry = false },
            title = {
                Text(if (editingEntryId == null) "Add a journal entry" else "Edit journal entry")
            },
            text = {
                Column(
                    modifier = Modifier
                        .heightIn(max = 420.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = entryTitle,
                        onValueChange = { entryTitle = it },
                        label = { Text("Place / memory title") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = entryLocation,
                        onValueChange = { entryLocation = it },
                        label = { Text("City / location") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedButton(
                        onClick = {
                            val calendar = Calendar.getInstance()

                            DatePickerDialog(
                                context,
                                { _, year, month, day ->
                                    entryDate = String.format(
                                        Locale.US,
                                        "%04d-%02d-%02d",
                                        year,
                                        month + 1,
                                        day
                                    )
                                },
                                calendar.get(Calendar.YEAR),
                                calendar.get(Calendar.MONTH),
                                calendar.get(Calendar.DAY_OF_MONTH)
                            ).apply {
                                datePicker.maxDate =
                                    System.currentTimeMillis()
                            }.show()
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(entryDate.ifBlank { "Select visit date" })
                    }

                    OutlinedTextField(
                        value = entryNotes,
                        onValueChange = { entryNotes = it },
                        label = { Text("Your memories and notes") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedButton(
                        onClick = {
                            photoPicker.launch(
                                PickVisualMediaRequest(
                                    ActivityResultContracts
                                        .PickVisualMedia.ImageOnly
                                )
                            )
                        }
                    ) {
                        Text(
                            if (entryPhoto == null) {
                                "Add a photo (optional)"
                            } else {
                                "Change photo"
                            }
                        )
                    }

                    entryPhoto?.let { uri ->
                        ReviewPhoto(
                            uri = uri,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(140.dp)
                        )

                        TextButton(onClick = { entryPhoto = null }) {
                            Text("Remove photo")
                        }
                    }
                }

            },

            confirmButton = {
                TextButton(
                    enabled = !journalState.isLoading &&
                            !journalState.isSaving &&
                            entryTitle.isNotBlank() &&
                            entryLocation.isNotBlank() &&
                            entryNotes.isNotBlank() &&
                            entryDate.isNotBlank(),
                    onClick = {
                        onSaveMemory(
                            JournalEntry(
                                id = editingEntryId.orEmpty(),
                                title = entryTitle.trim(),
                                date = entryDate,
                                location = entryLocation.trim(),
                                description = entryNotes.trim()
                            )
                        ) {
                            search = ""
                            selectedFilter = "All entries"
                            showAddEntry = false
                            search = ""
                            selectedFilter = "All entries"
                            selectedMemoryId = null
                            showAddEntry = false
                            editingEntryId = null
                        }
                    }
                ) {
                    Text(
                        when {
                            journalState.isSaving -> "Saving…"
                            editingEntryId != null -> "Save changes"
                            else -> "Save memory"
                        }
                    )
                }
            },
            dismissButton = {
                Column {
                    journalState.errorMessage?.let { message ->
                        Text(text = message, color = colors.error)
                    }

                    TextButton(onClick = { showAddEntry = false }) {
                        Text("Cancel")
                    }
                }
            }
        )
    }

    val selectedMemory = memories.find {
        it.id == selectedMemoryId
    }

    if (selectedMemory != null) {
        AlertDialog(
            onDismissRequest = { selectedMemoryId = null },
            title = { Text(selectedMemory.title) },
            text = {
                Column(
                    modifier = Modifier
                        .heightIn(max = 420.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    JournalMemoryImage(selectedMemory)

                    Text(
                        text = "${selectedMemory.date} · " +
                                selectedMemory.location,
                        color = colors.primary,
                        style = MaterialTheme.typography.labelMedium
                    )

                    Text(selectedMemory.description)
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        editingEntryId = selectedMemory.id
                        entryTitle = selectedMemory.title
                        entryLocation = selectedMemory.location
                        entryNotes = selectedMemory.description
                        entryDate = selectedMemory.date
                        entryPhoto = null
                        selectedMemoryId = null
                        showAddEntry = true
                    }
                ) {
                    Text("Edit")
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedMemoryId = null }) {
                    Text("Close")
                }
            }
        )
    }
    val visibleMemories = memories.filter { memory ->
        val matchesSearch = search.isBlank() ||
                memory.title.contains(search, ignoreCase = true) ||
                memory.location.contains(search, ignoreCase = true) ||
                memory.description.contains(search, ignoreCase = true)

        val matchesFilter = when (selectedFilter) {
            "Al Ahsa" -> memory.location.contains("Al Ahsa")
            "This month" -> {
                val currentMonth = SimpleDateFormat(
                    "yyyy-MM",
                    Locale.US
                ).format(java.util.Date())

                val memoryMonth = if (
                    memory.date.matches(Regex("\\d{4}-\\d{2}-\\d{2}"))
                ) {
                    memory.date.take(7)
                } else {
                    val parsed = runCatching {
                        SimpleDateFormat(
                            "d MMMM yyyy",
                            Locale.ENGLISH
                        ).parse(memory.date)
                    }.getOrNull()

                    parsed?.let {
                        SimpleDateFormat("yyyy-MM", Locale.US).format(it)
                    }
                }

                memoryMonth == currentMonth
            }
            else -> true
        }

        matchesSearch && matchesFilter
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background),
        contentPadding = PaddingValues(
            horizontal = 20.dp,
            vertical = 16.dp
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBackClick) {
                    Icon(
                        imageVector = Icons.Outlined.ArrowBack,
                        contentDescription = "Back",
                        tint = colors.primary
                    )
                }

                Text(
                    text = "Little moments, kept",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = colors.onBackground,
                    modifier = Modifier.weight(1f)
                )


            }
        }

        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    color = colors.secondaryContainer,
                    shape = RoundedCornerShape(50)
                ) {
                    Row(
                        modifier = Modifier.padding(
                            horizontal = 12.dp,
                            vertical = 8.dp
                        ),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Lock,
                            contentDescription = null,
                            tint = colors.onSecondaryContainer,
                            modifier = Modifier.size(15.dp)
                        )

                        Text(
                            text = "Private journal",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.onSecondaryContainer
                        )
                    }
                }

                Text(
                    text = "${memories.size} memories",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant
                )
            }
        }

        item {
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = {
                    Text(
                        text = "Search your memories",
                        style = MaterialTheme.typography.bodySmall
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = colors.surface,
                    unfocusedContainerColor = colors.surface,
                    unfocusedBorderColor = colors.outlineVariant
                )
            )
        }

        item {
            Row(
                modifier = Modifier.horizontalScroll(
                    rememberScrollState()
                ),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    "All entries",
                    "Al Ahsa",
                    "This month"
                ).forEach { filter ->
                    FilterChip(
                        selected = selectedFilter == filter,
                        onClick = { selectedFilter = filter },
                        label = {
                            Text(
                                text = filter,
                                style = MaterialTheme.typography.labelMedium
                            )
                        },
                        shape = RoundedCornerShape(50),
                        border = null,
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = colors.secondaryContainer,
                            labelColor = colors.onSecondaryContainer,
                            selectedContainerColor = colors.primary,
                            selectedLabelColor = colors.onPrimary
                        )
                    )
                }
            }
        }

        item {
            Button(
                onClick = {
                    editingEntryId = null
                    entryTitle = ""
                    entryLocation = ""
                    entryNotes = ""
                    entryDate = ""
                    entryPhoto = null
                    showAddEntry = true
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Add,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )

                Spacer(modifier = Modifier.width(8.dp))

                Text("Add a journal entry")
            }
        }

        item {
            Text(
                text = "Your latest discoveries",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = colors.onBackground
            )
        }

        items(
            items = visibleMemories,
            key = { it.id }
        ) { memory ->
            JournalMemoryCard(
                memory = memory,
                onClick = { selectedMemoryId = memory.id }            )
        }

        if (visibleMemories.isEmpty()) {
            item {
                Text(
                    text = "No memories found.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 24.dp)
                )
            }
        }
    }
}

@Composable
private fun JournalMemoryCard(
    memory: JournalMemory,
    onClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = colors.surface
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 1.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            JournalMemoryImage(memory)

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = memory.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.onSurface,
                    modifier = Modifier.weight(1f)
                )

                Icon(
                    imageVector = Icons.Outlined.ChevronRight,
                    contentDescription = null,
                    tint = colors.primary,
                    modifier = Modifier.size(20.dp)
                )
            }

            Text(
                text = "${memory.date} · ${memory.location}",
                style = MaterialTheme.typography.labelSmall,
                color = colors.primary
            )

            Text(
                text = memory.description,
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant
            )
        }
    }
}
@Composable
private fun JournalMemoryImage(memory: JournalMemory) {
    val imageModifier = Modifier
        .fillMaxWidth()
        .height(150.dp)
        .clip(RoundedCornerShape(12.dp))

    val uri = memory.photoUri

    if (uri != null) {
        ReviewPhoto(
            uri = uri,
            modifier = imageModifier
        )
    } else if (memory.image != 0) {
        Image(
            painter = painterResource(memory.image),
            contentDescription = memory.title,
            modifier = imageModifier,
            contentScale = ContentScale.Crop
        )
    }
}