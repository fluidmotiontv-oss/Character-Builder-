package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.room.Room
import com.example.data.AppDatabase
import com.example.data.CharacterProfile
import com.example.data.CharacterRepository
import com.example.ui.theme.Dragon9Theme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import java.io.OutputStreamWriter

class CharacterViewModel(private val repository: CharacterRepository) : ViewModel() {
  val profiles: StateFlow<List<CharacterProfile>> = repository.allProfiles
    .stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = emptyList()
    )

  fun saveProfile(profile: CharacterProfile) {
    viewModelScope.launch {
      repository.insert(profile)
    }
  }

  fun deleteProfile(profile: CharacterProfile) {
    viewModelScope.launch {
      repository.delete(profile)
    }
  }
}

class CharacterViewModelFactory(private val repository: CharacterRepository) : ViewModelProvider.Factory {
  override fun <T : ViewModel> create(modelClass: Class<T>): T {
    if (modelClass.isAssignableFrom(CharacterViewModel::class.java)) {
      @Suppress("UNCHECKED_CAST")
      return CharacterViewModel(repository) as T
    }
    throw IllegalArgumentException("Unknown ViewModel class")
  }
}

class MainActivity : ComponentActivity() {
  private lateinit var database: AppDatabase
  private lateinit var repository: CharacterRepository

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    
    database = Room.databaseBuilder(
      applicationContext,
      AppDatabase::class.java,
      "dragon9_database"
    ).build()
    repository = CharacterRepository(database.characterDao())

    enableEdgeToEdge()
    setContent {
      Dragon9Theme {
        val characterViewModel: CharacterViewModel = viewModel(
          factory = CharacterViewModelFactory(repository)
        )
        MainNavigation(characterViewModel)
      }
    }
  }
}

@Serializable object Home
@Serializable object PromptTemplates
@Serializable object AudioSync
@Serializable object ExportWorkflow
@Serializable object AvatarBuilder
@Serializable object CharacterGenerator
@Serializable object CharacterBuilder
@Serializable object SavedProfiles

@Composable
fun MainNavigation(viewModel: CharacterViewModel) {
  val navController = rememberNavController()
  NavHost(navController = navController, startDestination = Home) {
    composable<Home> { AnimationGuideScreen(navController) }
    composable<PromptTemplates> { PromptTemplatesScreen(navController) }
    composable<AudioSync> { AudioSyncScreen(navController) }
    composable<ExportWorkflow> { ExportWorkflowScreen(navController) }
    composable<AvatarBuilder> { AvatarBuilderScreen(navController) }
    composable<CharacterGenerator> { CharacterGeneratorScreen(navController) }
    composable<CharacterBuilder> { CharacterBuilderScreen(navController, viewModel) }
    composable<SavedProfiles> { SavedProfilesScreen(navController, viewModel) }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnimationGuideScreen(navController: NavController) {
  Scaffold(
    topBar = {
      TopAppBar(
        title = {
          Text(
            "Dragon 9 Animation Guide",
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
          )
        },
        colors = TopAppBarDefaults.topAppBarColors(
          containerColor = MaterialTheme.colorScheme.background
        )
      )
    },
    modifier = Modifier.fillMaxSize()
  ) { innerPadding ->
    val steps = listOf(
      WorkflowStep(
        id = "1",
        title = "Step 1: Asset Preparation",
        description = "Generate consistent character design sheets and collect reference images to prevent style drift.",
        details = listOf(
          "Lock Character Design: Establish front, side, and 3/4 angles.",
          "Reference Tagging: Collect up to 30 images per character."
        ),
        imageRes = R.drawable.img_character_sheet_1790010145224,
        icon = Icons.Default.Palette
      ),
      WorkflowStep(
        id = "2",
        title = "Step 2: Storyboarding & Scripting",
        description = "Break down scripts and prepare audio-driven timing for precise synchronization.",
        details = listOf(
          "Scene Segmentation: Break script into 30s chunks for Seedance 2.5.",
          "Audio-Driven Timing: Prepare up to 10 independent audio tracks."
        ),
        icon = Icons.Default.Movie
      ),
      WorkflowStep(
        id = "3",
        title = "Step 3: Configuring Pipeline",
        description = "Load style guides and audio references into C Dance (Seedance 2.5).",
        details = listOf(
          "Multi-Reference Upload: Load up to 50 multimodal references.",
          "Motion & Camera Direction: Write precise prompts for subject motion and lighting."
        ),
        imageRes = R.drawable.img_pipeline_ui_1790010156020,
        icon = Icons.Default.Settings
      ),
      WorkflowStep(
        id = "4",
        title = "Step 4: Extensions & Export",
        description = "Finalize resolution and expand clips forward/backward for continuity.",
        details = listOf(
          "Scene Extensions: Use Seedance 2.5 to expand clips.",
          "Upscaling & Export: Finalize in editing suite for delivery."
        ),
        icon = Icons.Default.CloudUpload
      )
    )

    LazyColumn(
      modifier = Modifier
        .padding(innerPadding)
        .fillMaxSize(),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
      item {
        Text(
          text = "End-to-end walkthrough for building animated shorts with Seedance 2.5.",
          style = MaterialTheme.typography.bodyLarge,
          modifier = Modifier.padding(bottom = 16.dp)
        )
      }

      item {
        Text(
          text = "Production Pipeline",
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.secondary
        )
      }

      items(steps) { step ->
        StepCard(step)
      }

      item {
        Spacer(modifier = Modifier.height(24.dp))
        Text(
          text = "Creative Tools",
          style = MaterialTheme.typography.headlineSmall,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.primary
        )
        Spacer(Modifier.height(16.dp))

        AdvancedOptionCard(
          title = "Character Builder",
          subtitle = "Build Character Sheets for Dragon 9",
          icon = Icons.Default.AppRegistration,
          onClick = { navController.navigate(CharacterBuilder) }
        )
        Spacer(Modifier.height(12.dp))
        AdvancedOptionCard(
          title = "Saved Character Profiles",
          subtitle = "Manage your Dragon 9 library",
          icon = Icons.Default.LibraryBooks,
          onClick = { navController.navigate(SavedProfiles) }
        )
        Spacer(Modifier.height(12.dp))
        AdvancedOptionCard(
          title = "Avatar Builder",
          subtitle = "Configure Dragon 9 Character Models",
          icon = Icons.Default.PersonAdd,
          onClick = { navController.navigate(AvatarBuilder) }
        )
        Spacer(Modifier.height(12.dp))
        AdvancedOptionCard(
          title = "Character Generator",
          subtitle = "Generate Prompts for New Characters",
          icon = Icons.Default.AutoAwesome,
          onClick = { navController.navigate(CharacterGenerator) }
        )
        Spacer(Modifier.height(12.dp))
        AdvancedOptionCard(
          title = "Prompt Templates",
          subtitle = "Locked Identity Consistency",
          icon = Icons.Default.HistoryEdu,
          onClick = { navController.navigate(PromptTemplates) }
        )
        Spacer(Modifier.height(12.dp))
        AdvancedOptionCard(
          title = "Audio-Driven Sync",
          subtitle = "Managing C Dance Timing",
          icon = Icons.Default.GraphicEq,
          onClick = { navController.navigate(AudioSync) }
        )
        Spacer(Modifier.height(12.dp))
        AdvancedOptionCard(
          title = "Export Workflow",
          subtitle = "Optimizing for Pee Dub / Post",
          icon = Icons.Default.Output,
          onClick = { navController.navigate(ExportWorkflow) }
        )
        Spacer(modifier = Modifier.height(24.dp))
        Text(
          text = "Full Walkthrough",
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.primary
        )
        Spacer(Modifier.height(12.dp))
        Card(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(12.dp)
        ) {
          Column {
            Image(
              painter = painterResource(id = R.drawable.cartoon_walkthrough_thumbnail_1790011853955),
              contentDescription = "Video Walkthrough",
              modifier = Modifier.fillMaxWidth().height(160.dp),
              contentScale = ContentScale.Crop
            )
            Column(Modifier.padding(16.dp)) {
              Text("How I Make Cartoons Start to Finish", fontWeight = FontWeight.Bold)
              Text("Complete end-to-end walkthrough using character sheets and locked reference tags in Seedance 2.5.", style = MaterialTheme.typography.bodySmall)
              Spacer(Modifier.height(8.dp))
              TextButton(onClick = { /* Action */ }, contentPadding = PaddingValues(0.dp)) {
                Icon(Icons.Default.PlayCircle, contentDescription = null)
                Spacer(Modifier.width(4.dp))
                Text("Watch Walkthrough")
              }
            }
          }
        }
        Spacer(modifier = Modifier.height(48.dp))
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AvatarBuilderScreen(navController: NavController) {
  val clipboardManager = LocalClipboardManager.current
  val snackbarHostState = remember { SnackbarHostState() }
  val scope = rememberCoroutineScope()

  Scaffold(
    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    topBar = {
      TopAppBar(
        title = { Text("Avatar & Model Builder") },
        navigationIcon = {
          IconButton(onClick = { navController.popBackStack() }) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
          }
        }
      )
    }
  ) { innerPadding ->
    LazyColumn(
      modifier = Modifier.padding(innerPadding).fillMaxSize(),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
      item {
        Card(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(16.dp)
        ) {
          Image(
            painter = painterResource(id = R.drawable.dragon_avatar_builder_preview_1790012491482),
            contentDescription = "Avatar Builder Preview",
            modifier = Modifier.fillMaxWidth().height(220.dp),
            contentScale = ContentScale.Crop
          )
        }
      }

      item {
        Text("Configure Model Parameters", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text("Fine-tune the mesh and scale data for your Dragon 9 avatars before passing them to Seedance 2.5.", style = MaterialTheme.typography.bodyMedium)
      }

      val parameters = listOf(
        "Mesh Density" to "High-Poly (Optimized)",
        "Scale Reflectivity" to "Metallic / Golden",
        "Wing Span Ratio" to "1.8x Body Length",
        "Eye Luminance" to "0.85 Intensity",
        "Tail Length" to "Standard Balanced"
      )

      items(parameters) { (label, value) ->
        Row(
          modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(label, fontWeight = FontWeight.Medium)
          Text(value, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
      }

      item {
        Spacer(Modifier.height(16.dp))
        Button(
          onClick = {
            val meshData = parameters.joinToString("\n") { "${it.first}: ${it.second}" }
            clipboardManager.setText(AnnotatedString(meshData))
            scope.launch {
              snackbarHostState.showSnackbar("Model mesh data copied to clipboard")
            }
          },
          modifier = Modifier.fillMaxWidth()
        ) {
          Icon(Icons.Default.Code, contentDescription = null)
          Spacer(Modifier.width(8.dp))
          Text("Export Model Mesh Data")
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun CharacterBuilderScreen(navController: NavController, viewModel: CharacterViewModel) {
  var name by remember { mutableStateOf("") }
  var physicalTraits by remember { mutableStateOf("") }
  var clothingStyle by remember { mutableStateOf("") }
  var personality by remember { mutableStateOf("") }
  
  var scaleColor by remember { mutableStateOf("Gold") }
  var hornType by remember { mutableStateOf("Spiral") }

  val clipboardManager = LocalClipboardManager.current
  val snackbarHostState = remember { SnackbarHostState() }
  val scope = rememberCoroutineScope()

  Scaffold(
    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    topBar = {
      TopAppBar(
        title = { Text("Character Builder") },
        navigationIcon = {
          IconButton(onClick = { navController.popBackStack() }) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
          }
        }
      )
    }
  ) { innerPadding ->
    Column(
      modifier = Modifier
        .padding(innerPadding)
        .padding(16.dp)
        .fillMaxSize()
        .verticalScroll(rememberScrollState()),
      verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
      Text("General Identity", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
      OutlinedTextField(
        value = name,
        onValueChange = { name = it },
        label = { Text("Character Name") },
        placeholder = { Text("e.g., Aurelius the Gilded") },
        modifier = Modifier.fillMaxWidth()
      )

      Text("Physical Traits", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
      
      GeneratorSelector("Scale Color", listOf("Gold", "Deep Red", "Azure", "Obsidian"), scaleColor) { scaleColor = it }
      GeneratorSelector("Horn Type", listOf("Spiral", "Branching", "Jagged", "None"), hornType) { hornType = it }
      
      OutlinedTextField(
        value = physicalTraits,
        onValueChange = { physicalTraits = it },
        label = { Text("Other Physical Traits") },
        placeholder = { Text("e.g., Scar across left eye, glowing underbelly...") },
        modifier = Modifier.fillMaxWidth()
      )

      Text("Clothing & Equipment", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
      OutlinedTextField(
        value = clothingStyle,
        onValueChange = { clothingStyle = it },
        label = { Text("Clothing Style") },
        placeholder = { Text("e.g., Heavy iron plate armor, silk ceremonial robes...") },
        modifier = Modifier.fillMaxWidth()
      )

      Text("Personality & Soul", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
      OutlinedTextField(
        value = personality,
        onValueChange = { personality = it },
        label = { Text("Personality Descriptors") },
        placeholder = { Text("e.g., Stoic but protective, ambitious and cunning...") },
        modifier = Modifier.fillMaxWidth()
      )

      val characterSheet = remember(name, scaleColor, hornType, physicalTraits, clothingStyle, personality) {
        """
        CHARACTER SHEET: DRAGON 9
        ------------------------
        NAME: ${name.ifBlank { "Unnamed" }}
        IDENTITY: $scaleColor Dragon with $hornType horns.
        PHYSICAL: ${physicalTraits.ifBlank { "Standard build" }}
        CLOTHING: ${clothingStyle.ifBlank { "Natural scales" }}
        SOUL: ${personality.ifBlank { "Neutral" }}
        
        PRODUCTION READY: IDENTITY LOCKED.
        """.trimIndent()
      }

      Spacer(Modifier.height(16.dp))
      Text("Generated Character Sheet:", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
      
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(12.dp))
          .padding(16.dp)
      ) {
        Text(characterSheet, style = MaterialTheme.typography.bodySmall, fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace)
      }

      Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(
          onClick = {
            clipboardManager.setText(AnnotatedString(characterSheet))
            scope.launch {
              snackbarHostState.showSnackbar("Character sheet copied to clipboard")
            }
          },
          modifier = Modifier.weight(1f)
        ) {
          Icon(Icons.Default.ContentCopy, contentDescription = null)
          Spacer(Modifier.width(8.dp))
          Text("Copy")
        }

        Button(
          onClick = {
            if (name.isBlank()) {
              scope.launch { snackbarHostState.showSnackbar("Please enter a character name") }
              return@Button
            }
            viewModel.saveProfile(
              CharacterProfile(
                name = name,
                scaleColor = scaleColor,
                hornType = hornType,
                physicalTraits = physicalTraits,
                clothingStyle = clothingStyle,
                personality = personality
              )
            )
            scope.launch {
              snackbarHostState.showSnackbar("Character '$name' saved to library")
            }
          },
          modifier = Modifier.weight(1f)
        ) {
          Icon(Icons.Default.Save, contentDescription = null)
          Spacer(Modifier.width(8.dp))
          Text("Save")
        }
      }
      
      Spacer(Modifier.height(32.dp))
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SavedProfilesScreen(navController: NavController, viewModel: CharacterViewModel) {
  val profiles by viewModel.profiles.collectAsStateWithLifecycle()
  val clipboardManager = LocalClipboardManager.current
  val snackbarHostState = remember { SnackbarHostState() }
  val scope = rememberCoroutineScope()
  val context = LocalContext.current

  val exportLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.CreateDocument("text/csv")
  ) { uri: Uri? ->
    if (uri != null) {
      scope.launch(Dispatchers.IO) {
        try {
          val csvContent = StringBuilder().apply {
            append("ID,Name,Scale Color,Horn Type,Physical Traits,Clothing Style,Personality,Timestamp\n")
            profiles.forEach { profile ->
              append("${profile.id},")
              append("\"${profile.name}\",")
              append("\"${profile.scaleColor}\",")
              append("\"${profile.hornType}\",")
              append("\"${profile.physicalTraits.replace("\"", "\"\"")}\",")
              append("\"${profile.clothingStyle.replace("\"", "\"\"")}\",")
              append("\"${profile.personality.replace("\"", "\"\"")}\",")
              append("${profile.timestamp}\n")
            }
          }.toString()

          context.contentResolver.openOutputStream(uri)?.use { outputStream ->
            OutputStreamWriter(outputStream).use { writer ->
              writer.write(csvContent)
            }
          }
          withContext(Dispatchers.Main) {
            snackbarHostState.showSnackbar("Profiles exported successfully")
          }
        } catch (e: Exception) {
          withContext(Dispatchers.Main) {
            snackbarHostState.showSnackbar("Export failed: ${e.message}")
          }
        }
      }
    }
  }

  Scaffold(
    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    topBar = {
      TopAppBar(
        title = { Text("Saved Profiles") },
        navigationIcon = {
          IconButton(onClick = { navController.popBackStack() }) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
          }
        },
        actions = {
          if (profiles.isNotEmpty()) {
            IconButton(onClick = { exportLauncher.launch("dragon9_profiles.csv") }) {
              Icon(Icons.Default.Download, contentDescription = "Export to CSV")
            }
          }
        }
      )
    }
  ) { innerPadding ->
    if (profiles.isEmpty()) {
      Box(Modifier.padding(innerPadding).fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Icon(Icons.Default.Inbox, contentDescription = null, modifier = Modifier.size(64.dp), tint = MaterialTheme.colorScheme.surfaceVariant)
          Spacer(Modifier.height(16.dp))
          Text("No saved profiles yet", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
      }
    } else {
      LazyColumn(
        modifier = Modifier.padding(innerPadding).fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
      ) {
        items(profiles) { profile ->
          Card(modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
              Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(profile.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Row {
                  IconButton(onClick = {
                    val sheet = """
                      CHARACTER SHEET: DRAGON 9
                      ------------------------
                      NAME: ${profile.name}
                      IDENTITY: ${profile.scaleColor} Dragon with ${profile.hornType} horns.
                      PHYSICAL: ${profile.physicalTraits.ifBlank { "Standard build" }}
                      CLOTHING: ${profile.clothingStyle.ifBlank { "Natural scales" }}
                      SOUL: ${profile.personality.ifBlank { "Neutral" }}
                    """.trimIndent()
                    clipboardManager.setText(AnnotatedString(sheet))
                    scope.launch { snackbarHostState.showSnackbar("Profile copied to clipboard") }
                  }) {
                    Icon(Icons.Default.ContentCopy, contentDescription = "Copy")
                  }
                  IconButton(onClick = { viewModel.deleteProfile(profile) }) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                  }
                }
              }
              Spacer(Modifier.height(8.dp))
              Text("${profile.scaleColor} Dragon | ${profile.hornType} Horns", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
              if (profile.personality.isNotBlank()) {
                Text("Soul: ${profile.personality}", style = MaterialTheme.typography.bodySmall, fontStyle = androidx.compose.ui.text.font.FontStyle.Italic)
              }
            }
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun CharacterGeneratorScreen(navController: NavController) {
  var species by remember { mutableStateOf("Dragon") }
  var element by remember { mutableStateOf("Fire") }
  var personality by remember { mutableStateOf("Heroic") }
  var style by remember { mutableStateOf("Cinematic") }

  val clipboardManager = LocalClipboardManager.current
  val snackbarHostState = remember { SnackbarHostState() }
  val scope = rememberCoroutineScope()

  Scaffold(
    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    topBar = {
      TopAppBar(
        title = { Text("Character Prompt Generator") },
        navigationIcon = {
          IconButton(onClick = { navController.popBackStack() }) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
          }
        }
      )
    }
  ) { innerPadding ->
    Column(
      modifier = Modifier.padding(innerPadding).padding(16.dp).fillMaxSize().verticalScroll(rememberScrollState()),
      verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
      Text("Build New Characters", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
      
      GeneratorSelector("Species", listOf("Dragon", "Wyvern", "Drake", "Hydra"), species) { species = it }
      GeneratorSelector("Element", listOf("Fire", "Ice", "Storm", "Shadow", "Gold"), element) { element = it }
      GeneratorSelector("Personality", listOf("Heroic", "Menacing", "Wise", "Cunning"), personality) { personality = it }
      GeneratorSelector("Art Style", listOf("Cinematic", "Hand-Drawn", "3D Render", "Watercolor"), style) { style = it }

      val generatedPrompt = remember(species, element, personality, style) {
        "A $personality $species master of $element, $style animation style, Dragon 9 branding, ultra-detailed scales, dramatic lighting, high-stakes atmosphere, 8k resolution."
      }

      Spacer(Modifier.height(24.dp))
      Text("Generated Prompt:", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
      
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(12.dp))
          .padding(16.dp)
      ) {
        Text(generatedPrompt, style = MaterialTheme.typography.bodyMedium, fontStyle = androidx.compose.ui.text.font.FontStyle.Italic)
      }

      Button(
        onClick = {
          clipboardManager.setText(AnnotatedString(generatedPrompt))
          scope.launch {
            snackbarHostState.showSnackbar("Prompt copied to clipboard")
          }
        },
        modifier = Modifier.fillMaxWidth()
      ) {
        Icon(Icons.Default.ContentCopy, contentDescription = null)
        Spacer(Modifier.width(8.dp))
        Text("Copy Prompt to Clipboard")
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GeneratorSelector(label: String, options: List<String>, selected: String, onSelected: (String) -> Unit) {
  Column {
    Text(label, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
    FlowRow(
      modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
      horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      options.forEach { option ->
        val isSelected = option == selected
        FilterChip(
          selected = isSelected,
          onClick = { onSelected(option) },
          label = { Text(option) },
          colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = MaterialTheme.colorScheme.primary,
            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
          )
        )
      }
    }
  }
}

@Composable
fun AdvancedOptionCard(title: String, subtitle: String, icon: ImageVector, onClick: () -> Unit) {
  Card(
    modifier = Modifier
      .fillMaxWidth()
      .clickable(onClick = onClick),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
  ) {
    Row(
      modifier = Modifier.padding(16.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(32.dp))
      Spacer(Modifier.width(16.dp))
      Column {
        Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
      }
      Spacer(Modifier.weight(1f))
      Icon(Icons.Default.ChevronRight, contentDescription = null)
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PromptTemplatesScreen(navController: NavController) {
  val clipboardManager = LocalClipboardManager.current
  val snackbarHostState = remember { SnackbarHostState() }
  val scope = rememberCoroutineScope()

  Scaffold(
    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    topBar = {
      TopAppBar(
        title = { Text("Prompt Engineering") },
        navigationIcon = {
          IconButton(onClick = { navController.popBackStack() }) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
          }
        }
      )
    }
  ) { innerPadding ->
    val templates = listOf(
      "Dragon Profile" to "Cinematic profile shot of [Character Name], detailed golden scales, glowing amber eyes, soft studio lighting, 8k, animation style.",
      "Action Sequence" to "Dynamic mid-air flight, [Character Name] soaring through thunderclouds, electrical arcs, high motion blur, Seedance 2.5 optimized.",
      "Emotional Close-up" to "Macro shot of [Character Name]'s facial expression, subtle scale texture, tearful eye, warm sunset backlighting, high emotional impact.",
      "Background Activity" to "Lush floating islands, waterfalls flowing upwards, tiny dragons in distance, vibrant foliage, consistent with Dragon 9 universe."
    )

    LazyColumn(
      modifier = Modifier.padding(innerPadding).fillMaxSize(),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
      item {
        Text(
          "Use these templates to maintain consistency across cuts in Seedance 2.5. Replace [Character Name] with your locked character identity.",
          style = MaterialTheme.typography.bodyMedium
        )
      }
      items(templates) { (title, prompt) ->
        Card(modifier = Modifier.fillMaxWidth()) {
          Column(Modifier.padding(16.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
              IconButton(onClick = {
                clipboardManager.setText(AnnotatedString(prompt))
                scope.launch {
                  snackbarHostState.showSnackbar("Template copied to clipboard")
                }
              }) {
                Icon(Icons.Default.ContentCopy, contentDescription = "Copy Template", modifier = Modifier.size(20.dp))
              }
            }
            Spacer(Modifier.height(8.dp))
            Box(
              Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(8.dp))
                .padding(12.dp)
            ) {
              Text(prompt, style = MaterialTheme.typography.bodySmall, fontStyle = androidx.compose.ui.text.font.FontStyle.Italic)
            }
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AudioSyncScreen(navController: NavController) {
  Scaffold(
    topBar = {
      TopAppBar(
        title = { Text("Audio-Driven Sync") },
        navigationIcon = {
          IconButton(onClick = { navController.popBackStack() }) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
          }
        }
      )
    }
  ) { innerPadding ->
    Column(
      modifier = Modifier.padding(innerPadding).padding(16.dp).fillMaxSize(),
      verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
      Text(
        "Managing sync in C Dance requires precise alignment between your audio files and the Seedance 2.5 generation window.",
        style = MaterialTheme.typography.bodyLarge
      )
      
      Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
        Column(Modifier.padding(16.dp)) {
          Text("Sync Pro-Tip", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer)
          Spacer(Modifier.height(8.dp))
          Text(
            "Always match your clip duration to the audio's peak frequency. If your audio is 12 seconds, set Seedance to 12.5s to allow for natural motion decay.",
            style = MaterialTheme.typography.bodySmall
          )
        }
      }

      Text("Sync Pipeline Steps:", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
      
      listOf(
        "1. Extract dialogue stems as separate WAV files.",
        "2. Analyze BPM/Tempo for rhythmic motion prompts.",
        "3. Upload audio as 'Control Map' in C Dance.",
        "4. Adjust 'Motion Weight' to 0.85 for tight lip-sync."
      ).forEach {
        Text("• $it", style = MaterialTheme.typography.bodyMedium)
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExportWorkflowScreen(navController: NavController) {
  Scaffold(
    topBar = {
      TopAppBar(
        title = { Text("Export Workflow") },
        navigationIcon = {
          IconButton(onClick = { navController.popBackStack() }) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
          }
        }
      )
    }
  ) { innerPadding ->
    LazyColumn(
      modifier = Modifier.padding(innerPadding).fillMaxSize(),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
      item {
        Text("Optimizing for Pee Dub (Post-Production) delivery.", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
      }
      
      item {
        Card(Modifier.fillMaxWidth()) {
          Column(Modifier.padding(16.dp)) {
            Text("Resolution & Format", fontWeight = FontWeight.Bold)
            Text("• Export from Seedance at 4K (Upscaled).", style = MaterialTheme.typography.bodySmall)
            Text("• Use Pro-Res 422 for editing continuity.", style = MaterialTheme.typography.bodySmall)
            Text("• Frame Rate: Locked at 24fps for cinematic feel.", style = MaterialTheme.typography.bodySmall)
          }
        }
      }

      item {
        Card(Modifier.fillMaxWidth()) {
          Column(Modifier.padding(16.dp)) {
            Text("Post-Processing Checklist", fontWeight = FontWeight.Bold)
            Text("• Apply 'Dragon Glow' LUT in Lumetri.", style = MaterialTheme.typography.bodySmall)
            Text("• Add subtle film grain (3%) to mask AI flickering.", style = MaterialTheme.typography.bodySmall)
            Text("• Conform all clips to Dragon 9 timing grid.", style = MaterialTheme.typography.bodySmall)
          }
        }
      }
    }
  }
}

data class WorkflowStep(
  val id: String,
  val title: String,
  val description: String,
  val details: List<String>,
  val imageRes: Int? = null,
  val icon: ImageVector
)

@Composable
fun StepCard(step: WorkflowStep) {
  Card(
    modifier = Modifier
      .fillMaxWidth()
      .testTag("step_card_${step.id}"),
    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
    colors = CardDefaults.cardColors(
      containerColor = MaterialTheme.colorScheme.surface
    )
  ) {
    Column {
      step.imageRes?.let {
        Image(
          painter = painterResource(id = it),
          contentDescription = step.title,
          modifier = Modifier
            .fillMaxWidth()
            .height(180.dp),
          contentScale = ContentScale.Crop
        )
      }

      Column(modifier = Modifier.padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = step.icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(24.dp)
          )
          Spacer(Modifier.width(8.dp))
          Text(
            text = step.title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
          )
        }

        Spacer(Modifier.height(8.dp))
        Text(
          text = step.description,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(Modifier.height(12.dp))
        step.details.forEach { detail ->
          Row(
            modifier = Modifier.padding(vertical = 2.dp),
            verticalAlignment = Alignment.Top
          ) {
            Text("• ", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Text(
              text = detail,
              style = MaterialTheme.typography.bodySmall,
              lineHeight = 18.sp
            )
          }
        }
      }
    }
  }
}
