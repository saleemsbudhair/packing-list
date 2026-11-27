package com.generator.packing

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.generator.packing.ui.theme.PackingTheme

class MainActivity : ComponentActivity() {
    private val model: PackingViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PackingTheme {
                val lists by model.lists.collectAsState()
                PackingScreen(
                    lists = lists,
                    onSave = model::save,
                    onDelete = model::delete,
                    onDuplicate = model::duplicate
                )
            }
        }
    }
}

private enum class Screen { Home, Editor, Privacy }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PackingScreen(
    lists: List<PackingList>,
    onSave: (PackingList) -> Unit,
    onDelete: (String) -> Unit,
    onDuplicate: (PackingList) -> Unit
) {
    var screen by remember { mutableStateOf(Screen.Home) }
    var editing by remember { mutableStateOf<PackingList?>(null) }
    var pendingDelete by remember { mutableStateOf<PackingList?>(null) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        when (screen) {
                            Screen.Home -> "Packing List"
                            Screen.Editor -> editing?.name?.ifBlank { "New list" } ?: "New list"
                            Screen.Privacy -> "Privacy policy"
                        }
                    )
                },
                navigationIcon = {
                    if (screen != Screen.Home) {
                        IconButton(onClick = { screen = Screen.Home }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    }
                },
                actions = {
                    if (screen == Screen.Home) {
                        TextButton(onClick = { screen = Screen.Privacy }) {
                            Icon(Icons.Default.Info, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Privacy")
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        },
        floatingActionButton = {
            if (screen == Screen.Home) {
                ExtendedFloatingActionButton(
                    onClick = {
                        editing = PackingList(name = "")
                        screen = Screen.Editor
                    },
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    icon = { Icon(Icons.Default.Add, contentDescription = null) },
                    text = { Text("New list") }
                )
            }
        }
    ) { padding ->
        when (screen) {
            Screen.Home -> HomeLists(
                lists = lists,
                onOpen = {
                    editing = it
                    screen = Screen.Editor
                },
                onAddTemplate = { onSave(it) },
                modifier = Modifier.padding(padding)
            )
            Screen.Editor -> editing?.let { current ->
                ListEditor(
                    list = current,
                    onChange = { editing = it },
                    onSave = {
                        onSave(it)
                        screen = Screen.Home
                    },
                    onDuplicate = {
                        onSave(it)
                        onDuplicate(it)
                        screen = Screen.Home
                    },
                    onAskDelete = { pendingDelete = it },
                    modifier = Modifier.padding(padding)
                )
            }
            Screen.Privacy -> PrivacyPolicy(Modifier.padding(padding))
        }
    }

    pendingDelete?.let { list ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("Delete this list?") },
            text = { Text(list.name.ifBlank { "This list" } + " will be removed from this phone.") },
            confirmButton = {
                TextButton(onClick = {
                    onDelete(list.id)
                    pendingDelete = null
                    screen = Screen.Home
                }) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) { Text("Cancel") }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HomeLists(
    lists: List<PackingList>,
    onOpen: (PackingList) -> Unit,
    onAddTemplate: (PackingList) -> Unit,
    modifier: Modifier = Modifier
) {
    val existingNames = lists.map { it.name }.toSet()
    val templates = starterLists().filter { it.name !in existingNames }
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (lists.isEmpty()) {
            item {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    IconTile(Icons.AutoMirrored.Filled.List)
                    Text(
                        "No lists yet",
                        style = MaterialTheme.typography.headlineSmall,
                        modifier = Modifier.padding(top = 12.dp)
                    )
                    Text(
                        "Start from a ready-made list, or tap New list to make your own.",
                        modifier = Modifier.padding(top = 8.dp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
        items(lists, key = { it.id }) { list ->
            ListCard(list = list, onClick = { onOpen(list) })
        }
        if (templates.isNotEmpty()) {
            item {
                Text(
                    "Ready-made lists",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
            items(templates, key = { it.name }) { template ->
                TemplateCard(template = template, onClick = { onAddTemplate(template) })
            }
        }
    }
}

@Composable
private fun IconTile(icon: ImageVector) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(12.dp)),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ListCard(list: PackingList, onClick: () -> Unit) {
    val progress = if (list.items.isEmpty()) 0f else list.packedCount.toFloat() / list.items.size
    ElevatedCard(onClick = onClick, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconTile(Icons.AutoMirrored.Filled.List)
                Column(Modifier.padding(start = 12.dp).weight(1f)) {
                    Text(list.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text(
                        if (list.items.isEmpty()) "No items yet" else "${list.packedCount} of ${list.items.size} packed",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
            if (list.items.isNotEmpty()) {
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(99.dp)),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TemplateCard(template: PackingList, onClick: () -> Unit) {
    val icon = when (template.name) {
        "Weekend trip" -> Icons.Default.DateRange
        "Hospital bag" -> Icons.Default.Favorite
        "Moving house" -> Icons.Default.Home
        else -> Icons.AutoMirrored.Filled.List
    }
    OutlinedCard(onClick = onClick, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            IconTile(icon)
            Column(Modifier.padding(start = 12.dp).weight(1f)) {
                Text(template.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(
                    "Add ${template.items.size} items",
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            Icon(Icons.Default.Add, contentDescription = "Add ${template.name}", tint = MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
private fun ListEditor(
    list: PackingList,
    onChange: (PackingList) -> Unit,
    onSave: (PackingList) -> Unit,
    onDuplicate: (PackingList) -> Unit,
    onAskDelete: (PackingList) -> Unit,
    modifier: Modifier = Modifier
) {
    var itemName by remember { mutableStateOf("") }
    fun addItem() {
        val name = itemName.trim()
        if (name.isEmpty()) return
        onChange(list.copy(items = list.items + PackingItem(name = name)))
        itemName = ""
    }
    Column(
        modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        OutlinedTextField(
            value = list.name,
            onValueChange = { onChange(list.copy(name = it)) },
            label = { Text("List name") },
            placeholder = { Text("Weekend trip") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = itemName,
                onValueChange = { itemName = it },
                label = { Text("Add item") },
                placeholder = { Text("Passport") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { addItem() }),
                modifier = Modifier.weight(1f)
            )
            FilledTonalIconButton(onClick = { addItem() }, modifier = Modifier.padding(start = 8.dp)) {
                Icon(Icons.Default.Add, contentDescription = "Add item")
            }
        }
        if (list.items.isNotEmpty()) {
            val progress = list.packedCount.toFloat() / list.items.size
            Text(
                "${list.packedCount} of ${list.items.size} packed",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(99.dp)),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )
            Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surface, tonalElevation = 1.dp) {
                Column {
                    list.items.forEachIndexed { index, item ->
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().padding(end = 4.dp)) {
                            Checkbox(
                                checked = item.packed,
                                onCheckedChange = { checked ->
                                    onChange(
                                        list.copy(
                                            items = list.items.map {
                                                if (it.id == item.id) it.copy(packed = checked) else it
                                            }
                                        )
                                    )
                                }
                            )
                            Text(
                                item.name,
                                modifier = Modifier.weight(1f),
                                color = if (item.packed) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                                textDecoration = if (item.packed) TextDecoration.LineThrough else null
                            )
                            IconButton(onClick = {
                                onChange(list.copy(items = list.items.filterNot { it.id == item.id }))
                            }) {
                                Icon(Icons.Default.Delete, contentDescription = "Remove ${item.name}", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        if (index < list.items.lastIndex) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        }
                    }
                }
            }
        }
        Button(
            onClick = { onSave(list) },
            enabled = list.name.isNotBlank(),
            modifier = Modifier.fillMaxWidth()
        ) { Text("Save") }
        if (list.items.isNotEmpty() && list.name.isNotBlank()) {
            OutlinedButton(onClick = { onDuplicate(list) }, modifier = Modifier.fillMaxWidth()) {
                Text("Duplicate list")
            }
        }
        TextButton(onClick = { onAskDelete(list) }, modifier = Modifier.fillMaxWidth()) {
            Text("Delete list", color = MaterialTheme.colorScheme.error)
        }
    }
}

@Composable
private fun PrivacyPolicy(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Packing List privacy policy", style = MaterialTheme.typography.titleLarge)
        Text("Packing List stores checklist names and items only on this phone.")
        Text("The app does not send them to a server, does not use an account, and does not show ads.")
        Text("You can delete a list in the app. Uninstalling Packing List removes every list from the phone.")
        Text("This policy applies to the Android app Packing List, package com.generator.packing.")
    }
}
