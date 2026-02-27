package com.example.kaffinnono.mainscreen

import android.annotation.SuppressLint
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.ComposeNavigator
import com.example.kaffinnono.datamodel.Definition
import com.example.kaffinnono.datamodel.DictionaryEntry
import com.example.kaffinnono.datamodel.Meaning
import com.example.kaffinnono.ui.theme.KaffinnonoTheme
import com.example.kaffinnono.viewmodel.DictionaryViewModel
import com.example.kaffinnono.viewmodel.DictionaryViewModelFactory
import kotlinx.coroutines.delay
import com.example.kaffinnono.R

@SuppressLint("ViewModelConstructorInComposable")
@Composable
fun DictionaryScreen(
    modifier: Modifier = Modifier,
    viewModel: DictionaryViewModel = viewModel(
        factory = DictionaryViewModelFactory(LocalContext.current)
    )
) {
    val searchQuery by viewModel.searchQuery
    val wordList by viewModel.wordList
    val isLoading by viewModel.isLoading
    val errorMessage by viewModel.errorMessage
    var selectedEntry by remember { mutableStateOf<DictionaryEntry?>(null) }

    Box(
        modifier = modifier.background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            SearchBarWithAutoSlidingImages(
                query = searchQuery,
                onQueryChange = viewModel::onSearchQueryChanged,
                onClear = {
                    viewModel.clearSearch()
                    selectedEntry = null
                }
            )

            Spacer(modifier = Modifier.height(16.dp))

            when {
                isLoading -> Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
                errorMessage != null -> ErrorMessage(message = errorMessage ?: "")
                selectedEntry != null -> {
                    DictionaryEntryCard(entry = selectedEntry!!)
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = { selectedEntry = null },
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Text("Go back")
                    }
                }
                wordList.isNotEmpty() -> {
                    LazyColumn {
                        items(wordList) { entry ->
                            WordItem(entry.word) {
                                selectedEntry = entry
                            }
                        }
                    }
                }
                else -> EmptyState()
            }
        }
    }
}

@Composable
fun WordItem(word: String, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable { onClick() },
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Text(
            text = word,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(16.dp)
        )
    }
}

@Composable
fun SearchBarWithAutoSlidingImages(
    query: String,
    onQueryChange: (String) -> Unit,
    onClear: () -> Unit
) {
    val images = listOf(
        R.drawable.cofeepic,
        R.drawable.coffe,
        R.drawable.coffe2
    )
    var currentImageIndex by remember { mutableStateOf(0) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(3000)
            currentImageIndex = (currentImageIndex + 1) % images.size
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp),
        contentAlignment = Alignment.Center
    ) {
        Crossfade(
            targetState = currentImageIndex,
            animationSpec = tween(durationMillis = 1000)
        ) { index ->
            Image(
                painter = painterResource(id = images[index]),
                contentDescription = "Carousel Image $index",
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(24.dp)), // Adjust the corner radius as needed
                contentScale = ContentScale.Crop
            )
        }

        // Semi-transparent overlay for better text visibility
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.3f))
        )

        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            placeholder = { Text("Search for words...", color = Color.White) },
            keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = {}),
            singleLine = true,
            shape = MaterialTheme.shapes.large,
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(onClick = onClear) {
                        Icon(
                            Icons.Filled.Close,
                            contentDescription = "Clear",
                            tint = Color.White
                        )
                    }
                }
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                cursorColor = Color.White,
                focusedBorderColor = Color.White,
                unfocusedBorderColor = Color.White.copy(alpha = 0.7f),
                focusedContainerColor = Color.Black.copy(alpha = 0.5f),
                unfocusedContainerColor = Color.Black.copy(alpha = 0.3f),
                focusedPlaceholderColor = Color.White.copy(alpha = 0.7f),
                unfocusedPlaceholderColor = Color.White.copy(alpha = 0.5f),
                focusedTrailingIconColor = Color.White,
                unfocusedTrailingIconColor = Color.White.copy(alpha = 0.7f)
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        )
    }
}

@Composable
fun DictionaryEntryCard(entry: DictionaryEntry) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = entry.word,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            entry.phonetic?.let {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            entry.meanings.forEach {
                MeaningSection(meaning = it)
                Spacer(modifier = Modifier.height(12.dp))
            }
            entry.origin?.let {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Origin: $it",
                    style = MaterialTheme.typography.bodySmall,
                    fontStyle = FontStyle.Italic,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun MeaningSection(meaning: Meaning) {
    Column {
        Text(
            text = meaning.partOfSpeech,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Definitions:",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(4.dp))
        meaning.definitions.forEachIndexed { index, definition ->
            DefinitionItem(index + 1, definition)
            Spacer(modifier = Modifier.height(8.dp))
        }
        if (meaning.synonyms.isNotEmpty()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                "Synonyms: ${meaning.synonyms.joinToString(", ")}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary
            )
        }
        if (meaning.antonyms.isNotEmpty()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                "Antonyms: ${meaning.antonyms.joinToString(", ")}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}

@Composable
fun DefinitionItem(number: Int, definition: Definition) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
        Text(
            "$number.",
            modifier = Modifier.padding(top = 2.dp),
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.width(8.dp))
        Column {
            Text(
                definition.definition,
                color = MaterialTheme.colorScheme.onSurface
            )
            definition.example?.let {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "Example: \"$it\"",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontStyle = FontStyle.Italic
                )
            }
        }
    }
}

@Composable
fun EmptyState() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                Icons.Filled.Search,
                contentDescription = "Search",
                modifier = Modifier.size(64.dp),
                tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                "Search for a word to see its definition",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
        }
    }
}

@Composable
fun ErrorMessage(message: String) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(16.dp)
        ) {
            Icon(
                Icons.Filled.Error,
                contentDescription = "Error",
                tint = MaterialTheme.colorScheme.error,
                modifier = Modifier.size(48.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                message,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.error,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun MainScreenWithBottomNav(navController: NavHostController) {
    var selectedIndex by remember { mutableStateOf(0) }

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                contentColor = MaterialTheme.colorScheme.onSurfaceVariant
            ) {
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                    label = { Text("Home") },
                    selected = selectedIndex == 0,
                    onClick = {
                        selectedIndex = 0
                        navController.navigate("main") {
                            popUpTo(navController.graph.startDestinationId)
                            launchSingleTop = true
                        }
                    }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.RoundaboutLeft, contentDescription = "About") },
                    label = { Text("About") },
                    selected = selectedIndex == 0,
                    onClick = {
                        selectedIndex = 0
                        navController.navigate("main") {
                            popUpTo(navController.graph.startDestinationId)
                            launchSingleTop = true
                        }
                    }
                )
                // Add other navigation items
            }
        }
    ) { paddingValues ->
        DictionaryScreen(modifier = Modifier.padding(paddingValues))
    }
}
@Preview(showBackground = true)
@Composable
fun PreviewMainScreen_Safe() {
    KaffinnonoTheme {
        // Create a preview-only NavController
        val navController = rememberPreviewNavController()
        MainScreenWithBottomNav(navController)
    }
}

@Composable
fun rememberPreviewNavController(): NavHostController {
    val context = LocalContext.current
    return remember {
        NavHostController(context).apply {
            navigatorProvider.addNavigator(ComposeNavigator())
        }
    }
}
@Preview(name = "Light Mode", uiMode = android.content.res.Configuration.UI_MODE_NIGHT_NO)
@Preview(name = "Dark Mode", uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES)
@Composable
fun WordListAndDetailPreview() {
    var query by remember { mutableStateOf("example") }
    val sampleEntry = DictionaryEntry(
        word = "Example",
        phonetic = "/ɪɡˈzɑːmpəl/",
        origin = "Latin",
        meanings = listOf(
            Meaning(
                partOfSpeech = "noun",
                definitions = listOf(
                    Definition("a thing characteristic of its kind", "This is an example.")
                ),
                synonyms = listOf("instance", "case"),
                antonyms = listOf("counterexample")
            )
        )
    )

    MaterialTheme {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp)
        ) {
            SearchBarWithAutoSlidingImages(
                query = query,
                onQueryChange = { query = it },
                onClear = { query = "" }
            )
            Spacer(modifier = Modifier.height(16.dp))
            WordItem(word = sampleEntry.word, onClick = {})
            Spacer(modifier = Modifier.height(16.dp))
            DictionaryEntryCard(entry = sampleEntry)
        }
    }
}