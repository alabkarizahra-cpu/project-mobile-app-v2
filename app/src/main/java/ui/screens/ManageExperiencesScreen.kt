package ui.screens


import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.io.Serializable
import java.util.UUID

private data class ManagedExperience(
    val id: String,
    val title: String,
    val category: String,
    val location: String,
    val description: String
) : Serializable

@Composable
fun ManageExperiencesScreen(
    onBackClick: () -> Unit = {}
) {
    val colors = MaterialTheme.colorScheme

    var experiences by rememberSaveable {
        mutableStateOf(arrayListOf<ManagedExperience>())
    }

    var showEditor by rememberSaveable { mutableStateOf(false) }
    var editingId by rememberSaveable { mutableStateOf<String?>(null) }
    var deleteId by rememberSaveable { mutableStateOf<String?>(null) }

    var title by rememberSaveable { mutableStateOf("") }
    var category by rememberSaveable { mutableStateOf("Heritage") }
    var locationExpanded by remember { mutableStateOf(false) }

    val locations = listOf(
        "Al Ahsa",
        "Riyadh",
        "Jeddah",
        "Makkah",
        "Madinah",
        "Dammam",
        "Al Khobar",
        "Taif",
        "Abha",
        "Tabuk",
        "Hail",
        "Jazan",
        "Najran",
        "Al Baha",
        "Buraydah",
        "Sakaka",
        "Arar",
        "AlUla"
    )
    var description by rememberSaveable { mutableStateOf("") }
    var location by rememberSaveable { mutableStateOf("") }

    fun openEditor(experience: ManagedExperience? = null) {
        editingId = experience?.id
        title = experience?.title.orEmpty()
        category = experience?.category ?: "Heritage"
        location = experience?.location.orEmpty()
        description = experience?.description.orEmpty()
        showEditor = true
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = colors.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBackClick) {
                    Icon(
                        imageVector =
                            Icons.AutoMirrored.Outlined.ArrowBack,
                        contentDescription = "Back",
                        tint = colors.primary
                    )
                }

                Text(
                    text = "Manage experiences",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }

            Text(
                text = "Share local places and experiences worth discovering.",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant
            )

            Spacer(Modifier.height(20.dp))

            Button(
                onClick = { openEditor() },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Outlined.Add, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Add an experience")
            }

            Spacer(Modifier.height(20.dp))

            Text(
                text = "Your experiences · ${experiences.size}",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(12.dp))

            if (experiences.isEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = colors.surface
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Your local knowledge matters",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Add your first experience to get started.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.onSurfaceVariant
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 20.dp)
                ) {
                    items(experiences, key = { it.id }) { experience ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = colors.surface
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = experience.category,
                                    color = colors.primary,
                                    style = MaterialTheme.typography.labelMedium
                                )

                                Text(
                                    text = experience.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )

                                Text(
                                    text = experience.location,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.onSurfaceVariant
                                )

                                Text(
                                    text = experience.description,
                                    style = MaterialTheme.typography.bodyMedium
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    IconButton(
                                        onClick = { openEditor(experience) }
                                    ) {
                                        Icon(
                                            Icons.Outlined.Edit,
                                            contentDescription =
                                                "Edit ${experience.title}",
                                            tint = colors.primary
                                        )
                                    }

                                    IconButton(
                                        onClick = { deleteId = experience.id }
                                    ) {
                                        Icon(
                                            Icons.Outlined.Delete,
                                            contentDescription =
                                                "Delete ${experience.title}",
                                            tint = colors.error
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showEditor) {
        AlertDialog(
            onDismissRequest = { showEditor = false },
            title = {
                Text(
                    if (editingId == null) {
                        "Add an experience"
                    } else {
                        "Edit experience"
                    }
                )
            },
            text = {
                Column(
                    modifier = Modifier
                        .heightIn(max = 420.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Experience name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text(
                        text = "Category",
                        style = MaterialTheme.typography.labelLarge
                    )

                    Column {
                        listOf(
                            "Heritage", "Food", "Crafts", "Nature"
                        ).chunked(2).forEach { categories ->
                            Row(
                                horizontalArrangement =
                                    Arrangement.spacedBy(8.dp)
                            ) {
                                categories.forEach { item ->
                                    FilterChip(
                                        selected = category == item,
                                        onClick = { category = item },
                                        label = { Text(item) }
                                    )
                                }
                            }
                        }
                    }
                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = { locationExpanded = true },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(16.dp)
                        ) {
                            Text(
                                text = location.ifBlank { "Select a city" },
                                modifier = Modifier.weight(1f),
                                color = if (location.isBlank()) {
                                    colors.onSurfaceVariant
                                } else {
                                    colors.onSurface
                                }
                            )

                            Text("▾", color = colors.primary)
                        }

                        DropdownMenu(
                            expanded = locationExpanded,
                            onDismissRequest = { locationExpanded = false },
                            modifier = Modifier.heightIn(max = 260.dp)
                        ) {
                            locations.forEach { city ->
                                DropdownMenuItem(
                                    text = { Text(city) },
                                    onClick = {
                                        location = city
                                        locationExpanded = false
                                    }
                                )
                            }
                        }
                    }
                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Description") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    enabled = title.isNotBlank() &&
                            location.isNotBlank() &&
                            description.isNotBlank(),
                    onClick = {
                        val experience = ManagedExperience(
                            id = editingId ?: UUID.randomUUID().toString(),
                            title = title.trim(),
                            category = category,
                            location = location.trim(),
                            description = description.trim()
                        )

                        experiences = if (editingId == null) {
                            ArrayList(experiences + experience)
                        } else {
                            ArrayList(
                                experiences.map {
                                    if (it.id == editingId) experience else it
                                }
                            )
                        }

                        showEditor = false
                    }
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditor = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    val pendingDelete = experiences.find { it.id == deleteId }

    if (pendingDelete != null) {
        AlertDialog(
            onDismissRequest = { deleteId = null },
            title = { Text("Delete experience?") },
            text = {
                Text(
                    "Remove \"${pendingDelete.title}\" from your experiences?"
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        experiences = ArrayList(
                            experiences.filterNot {
                                it.id == pendingDelete.id
                            }
                        )
                        deleteId = null
                    }
                ) {
                    Text("Delete", color = colors.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteId = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}