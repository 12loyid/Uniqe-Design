package com.ge.graphicportfolio

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class Project(
    val title: String,
    val category: String,
    val description: String,
    val views: Int
)

data class PortfolioState(
    val darkMode: Boolean = true,
    val imageQuality: String = "High Resolution",
    val colorProfile: String = "sRGB",
    val layout: String = "Clean Grid",
    val category: String = "All",
    val sort: String = "Most Recent",
    val bio: String = "Graphic designer focused on memorable brands, digital experiences and visual systems.",
    val skills: List<String> = listOf("Photoshop", "Illustrator", "Figma"),
    val availability: String = "Freelance/Contract",
    val watermark: Boolean = true,
    val protectDownloads: Boolean = true,
    val behance: String = "",
    val dribbble: String = "",
    val adobePortfolio: String = "",
    val linkedin: String = "",
    val instagram: String = "@geadvertt",
    val x: String = "",
    val website: String = "",
    val projects: List<Project> = listOf(
        Project("Brand Identity System", "Branding", "Logo, stationery and complete identity system.", 1280),
        Project("Mobile App Experience", "UI/UX", "Modern mobile interface and interaction system.", 940),
        Project("Editorial Illustration", "Illustration", "Illustrated campaign artwork and social assets.", 720),
        Project("Packaging Collection", "Packaging", "Premium packaging concepts for retail products.", 610),
        Project("Motion Campaign", "Motion Graphics", "Short-form motion graphics for digital campaigns.", 530)
    )
)

class PortfolioViewModel : ViewModel() {
    private val _state = MutableStateFlow(PortfolioState())
    val state = _state.asStateFlow()

    fun setDark(value: Boolean) = _state.update { it.copy(darkMode = value) }
    fun setQuality(value: String) = _state.update { it.copy(imageQuality = value) }
    fun setColorProfile(value: String) = _state.update { it.copy(colorProfile = value) }
    fun setLayout(value: String) = _state.update { it.copy(layout = value) }
    fun setCategory(value: String) = _state.update { it.copy(category = value) }
    fun setSort(value: String) = _state.update { it.copy(sort = value) }
    fun setBio(value: String) = _state.update { it.copy(bio = value) }
    fun setAvailability(value: String) = _state.update { it.copy(availability = value) }
    fun setWatermark(value: Boolean) = _state.update { it.copy(watermark = value) }
    fun setProtect(value: Boolean) = _state.update { it.copy(protectDownloads = value) }
    fun addProject() = _state.update {
        it.copy(projects = it.projects + Project("New Portfolio Project", "Branding", "New project ready for editing.", 0))
    }
    fun removeProject(project: Project) = _state.update {
        it.copy(projects = it.projects.filterNot { p -> p == project })
    }
}

private val BrandBlue = Color(0xFF1677FF)
private val BrandRed = Color(0xFFE53935)
private val BrandGreen = Color(0xFF12A150)

@Composable
fun AppTheme(dark: Boolean, content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (dark) darkColorScheme(
            primary = BrandBlue,
            secondary = BrandGreen,
            tertiary = BrandRed,
            background = Color(0xFF0C111B),
            surface = Color(0xFF151C28)
        ) else lightColorScheme(
            primary = BrandBlue,
            secondary = BrandGreen,
            tertiary = BrandRed
        ),
        content = content
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PortfolioApp(vm: PortfolioViewModel = viewModel()) {
    val state by vm.state.collectAsState()
    var tab by remember { mutableIntStateOf(0) }
    var selected by remember { mutableStateOf<Project?>(null) }

    AppTheme(state.darkMode) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text("Uniqe Design", fontWeight = FontWeight.Bold)
                            Text("Graphic Design Portfolio • Showcase • Connect", style = MaterialTheme.typography.labelSmall)
                        }
                    },
                    actions = {
                        IconButton(onClick = { vm.setDark(!state.darkMode) }) {
                            Icon(if (state.darkMode) Icons.Default.LightMode else Icons.Default.DarkMode, "Theme")
                        }
                    }
                )
            },
            bottomBar = {
                NavigationBar {
                    listOf(Icons.Default.Home to "Portfolio", Icons.Default.Person to "Profile", Icons.Default.Settings to "Settings")
                        .forEachIndexed { i, item ->
                            NavigationBarItem(
                                selected = tab == i,
                                onClick = { tab = i },
                                icon = { Icon(item.first, item.second) },
                                label = { Text(item.second) }
                            )
                        }
                }
            }
        ) { padding ->
            when (tab) {
                0 -> PortfolioScreen(state, vm, { selected = it }, Modifier.padding(padding))
                1 -> ProfileScreen(state, Modifier.padding(padding))
                2 -> SettingsScreen(state, vm, Modifier.padding(padding))
            }
        }

        selected?.let { project ->
            AlertDialog(
                onDismissRequest = { selected = null },
                title = { Text(project.title) },
                text = { Text("${project.category}\n\n${project.description}\n\n${project.views} views") },
                confirmButton = { TextButton(onClick = { selected = null }) { Text("Close") } }
            )
        }
    }
}

@Composable
fun PortfolioScreen(state: PortfolioState, vm: PortfolioViewModel, onProject: (Project) -> Unit, modifier: Modifier) {
    var search by remember { mutableStateOf("") }
    val categories = listOf("All", "Branding", "UI/UX", "Illustration", "Motion Graphics", "Packaging")
    var expandedCategory by remember { mutableStateOf(false) }
    val filtered = state.projects
        .filter { state.category == "All" || it.category == state.category }
        .filter { it.title.contains(search, true) || it.category.contains(search, true) }
        .let { list ->
            when (state.sort) {
                "Alphabetical" -> list.sortedBy { it.title }
                "Most Viewed" -> list.sortedByDescending { it.views }
                else -> list
            }
        }

    Column(modifier.fillMaxSize().padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Creative Work", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                Text("A focused portfolio for clients and recruiters.")
            }
            Button(onClick = { vm.addProject() }) { Icon(Icons.Default.Add, null); Spacer(Modifier.width(4.dp)); Text("Add") }
        }
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(search, { search = it }, Modifier.fillMaxWidth(), placeholder = { Text("Search projects...") }, leadingIcon = { Icon(Icons.Default.Search, null) })
        Spacer(Modifier.height(8.dp))
        Row {
            Box {
                OutlinedButton(onClick = { expandedCategory = true }) { Text(state.category); Icon(Icons.Default.ArrowDropDown, null) }
                DropdownMenu(expandedCategory, { expandedCategory = false }) {
                    categories.forEach { c -> DropdownMenuItem(text = { Text(c) }, onClick = { vm.setCategory(c); expandedCategory = false }) }
                }
            }
            Spacer(Modifier.width(8.dp))
            Text("${filtered.size} projects", Modifier.align(Alignment.CenterVertically))
        }
        Spacer(Modifier.height(12.dp))

        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 170.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(filtered) { project ->
                ProjectCard(project, state, onProject)
            }
        }
    }
}

@Composable
fun ProjectCard(project: Project, state: PortfolioState, onClick: (Project) -> Unit) {
    Card(Modifier.fillMaxWidth().clickable { onClick(project) }) {
        Column(Modifier.padding(12.dp)) {
            Box(
                Modifier.fillMaxWidth().height(130.dp).clip(RoundedCornerShape(12.dp))
                    .background(
                        if (project.category == "Branding") BrandRed
                        else if (project.category == "UI/UX") BrandBlue
                        else BrandGreen
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text("GE", style = MaterialTheme.typography.displayMedium, color = Color.White, fontWeight = FontWeight.Black)
            }
            Spacer(Modifier.height(10.dp))
            Text(project.title, fontWeight = FontWeight.Bold)
            Text(project.category, style = MaterialTheme.typography.labelMedium)
            Text("${project.views} views", style = MaterialTheme.typography.labelSmall)
            if (state.watermark) Text("Watermarked", style = MaterialTheme.typography.labelSmall, color = BrandRed)
        }
    }
}

@Composable
fun ProfileScreen(state: PortfolioState, modifier: Modifier) {
    LazyColumn(modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Text("Designer Profile", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text("Professional identity and availability")
        }
        item { InfoCard("Bio", state.bio) }
        item { InfoCard("Skills & Software", state.skills.joinToString(" • ")) }
        item { InfoCard("Availability", state.availability) }
        item { InfoCard("Instagram", state.instagram.ifBlank { "Not connected" }) }
        item { InfoCard("Portfolio", state.website.ifBlank { "Not connected" }) }
        item { InfoCard("Resume / CV", "PDF resume management is ready for file-picker integration.") }
    }
}

@Composable
fun InfoCard(title: String, body: String) {
    Card {
        Column(Modifier.padding(16.dp)) {
            Text(title, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(5.dp))
            Text(body)
        }
    }
}

@Composable
fun SettingsScreen(state: PortfolioState, vm: PortfolioViewModel, modifier: Modifier) {
    LazyColumn(modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            Text("Portfolio Settings", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text("Control presentation, profile, protection and integrations.")
        }
        item { SettingSwitch("Dark Mode", state.darkMode, vm::setDark) }
        item { SettingSwitch("Automatic Watermark", state.watermark, vm::setWatermark) }
        item { SettingSwitch("Protect Downloads / Right Click", state.protectDownloads, vm::setProtect) }
        item { ChoiceSetting("Image Quality", state.imageQuality, listOf("High Resolution", "Compressed"), vm::setQuality) }
        item { ChoiceSetting("Color Profile", state.colorProfile, listOf("sRGB", "Adobe RGB"), vm::setColorProfile) }
        item { ChoiceSetting("Layout Style", state.layout, listOf("Masonry", "Clean Grid", "Large Cards", "List View"), vm::setLayout) }
        item { ChoiceSetting("Sort Projects", state.sort, listOf("Most Recent", "Most Viewed", "Alphabetical"), vm::setSort) }
        item { ChoiceSetting("Availability", state.availability, listOf("Open to Work", "Freelance/Contract", "Not Available"), vm::setAvailability) }
        item {
            Card {
                Column(Modifier.padding(16.dp)) {
                    Text("Integrations", fontWeight = FontWeight.Bold)
                    Text("Behance • Dribbble • Adobe Portfolio • LinkedIn • Instagram • X • Website")
                    Spacer(Modifier.height(6.dp))
                    Text("Connect your professional profiles from the production data layer.")
                }
            }
        }
    }
}

@Composable
fun SettingSwitch(label: String, value: Boolean, onChange: (Boolean) -> Unit) {
    Card {
        Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(label, Modifier.weight(1f))
            Switch(checked = value, onCheckedChange = onChange)
        }
    }
}

@Composable
fun ChoiceSetting(label: String, selected: String, options: List<String>, onSelect: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Card {
        Box(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(14.dp)) {
                Text(label, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(4.dp))
                OutlinedButton(onClick = { expanded = true }) {
                    Text(selected)
                    Icon(Icons.Default.ArrowDropDown, null)
                }
            }
            DropdownMenu(expanded, { expanded = false }) {
                options.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option) },
                        onClick = { onSelect(option); expanded = false }
                    )
                }
            }
        }
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { PortfolioApp() }
    }
}
