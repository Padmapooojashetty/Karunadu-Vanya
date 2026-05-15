@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.karunada.vanya

import android.content.Context
import android.media.AudioManager
import android.media.MediaPlayer
import android.os.Bundle
import android.text.format.DateUtils
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Report
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.google.firebase.FirebaseApp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID
import java.util.concurrent.TimeUnit
import kotlin.math.PI
import kotlin.math.sin

private val Night = Color(0xFF071A0D)
private val Forest = Color(0xFF102D17)
private val Leaf = Color(0xFF7DB56F)
private val Moss = Color(0xFF315B33)
private val CardGreen = Color(0xFF16351B)
private val SoftText = Color(0xFFB9CBB4)
private val AlertOrange = Color(0xFFC76D34)
private val AlertRed = Color(0xFFB84E36)
private val BlueCard = Color(0xFF1E405C)
private val SoundCardColor = Color(0xFF4D3510)
private const val AlertExpiryMillis = 6L * 60L * 60L * 1000L

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { KarunadaVanyaApp() }
    }
}

private enum class AppTab(val label: String, val icon: ImageVector) {
    Home("Home", Icons.Filled.Home),
    Wiki("Wiki", Icons.Filled.Book),
    Alerts("Alerts", Icons.Filled.Report),
    Sounds("Sounds", Icons.Filled.VolumeUp),
    Guide("Guide", Icons.Filled.Security)
}

private data class WildlifeCard(
    val name: String,
    val scientificName: String,
    val category: String,
    val status: String,
    val kannadaName: String,
    val localTitle: String,
    val weight: String,
    val lifespan: String,
    val karnatakaEstimate: String,
    val habitats: List<String>,
    val about: String,
    val ecologicalRole: String,
    val insight: String,
    val icon: String,
    val topColor: Color,
    val statusColor: Color,
    val fact: String
)

private data class MovementAlert(
    val id: String = UUID.randomUUID().toString(),
    val species: String,
    val village: String,
    val note: String,
    val reporters: Int = 1,
    val createdAtMillis: Long = System.currentTimeMillis()
) {
    fun isActive(now: Long): Boolean = now - createdAtMillis <= AlertExpiryMillis
}

@Composable
private fun KarunadaVanyaApp() {
    var entered by remember { mutableStateOf(false) }
    var selectedTab by remember { mutableStateOf(AppTab.Home) }

    MaterialTheme(
        colorScheme = androidx.compose.material3.darkColorScheme(
            primary = Leaf,
            background = Night,
            surface = CardGreen,
            onPrimary = Night,
            onBackground = Color.White,
            onSurface = Color.White
        )
    ) {
        AnimatedContent(
            targetState = entered,
            label = "entry",
            transitionSpec = { fadeIn(tween(450)) togetherWith fadeOut(tween(260)) }
        ) { isEntered ->
            if (!isEntered) {
                EntryScreen(onEnter = { entered = true })
            } else {
                MainShell(selectedTab, onTabChange = { selectedTab = it })
            }
        }
    }
}

@Composable
private fun EntryScreen(onEnter: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Night, Forest, Night)))
            .padding(28.dp)
    ) {
        DottedForestBackground()
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 120.dp, bottom = 42.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "Karunada-Vanya",
                style = MaterialTheme.typography.displaySmall,
                color = Leaf,
                fontWeight = FontWeight.Bold
            )
            Text(
                "ಕರುನಾಡ ವನ್ಯ",
                style = MaterialTheme.typography.headlineSmall,
                color = SoftText,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(14.dp))
            Text(
                "WILDLIFE PRIDE OF KARNATAKA",
                color = Leaf.copy(alpha = 0.78f),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(84.dp))
            Text("🐯", style = MaterialTheme.typography.displayLarge)
            Spacer(Modifier.weight(1f))
            Button(
                onClick = onEnter,
                colors = ButtonDefaults.buttonColors(containerColor = Moss),
                shape = RoundedCornerShape(30.dp),
                modifier = Modifier
                    .fillMaxWidth(0.82f)
                    .height(68.dp)
            ) {
                Text("Enter the Forest →", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

@Composable
private fun MainShell(selectedTab: AppTab, onTabChange: (AppTab) -> Unit) {
    Scaffold(
        containerColor = Night,
        bottomBar = {
            NavigationBar(containerColor = Color(0xFF081D0E), tonalElevation = 8.dp) {
                AppTab.entries.forEach { tab ->
                    NavigationBarItem(
                        selected = selectedTab == tab,
                        onClick = { onTabChange(tab) },
                        icon = { Icon(tab.icon, contentDescription = tab.label) },
                        label = { Text(tab.label) }
                    )
                }
            }
        }
    ) { padding ->
        AnimatedContent(
            targetState = selectedTab,
            label = "tabs",
            transitionSpec = {
                (slideInHorizontally(tween(250)) { it / 5 } + fadeIn()) togetherWith
                    (slideOutHorizontally(tween(180)) { -it / 5 } + fadeOut())
            },
            modifier = Modifier.padding(padding)
        ) { tab ->
            when (tab) {
                AppTab.Home -> HomeScreen(onTabChange)
                AppTab.Wiki -> WikiScreen()
                AppTab.Alerts -> AlertsScreen()
                AppTab.Sounds -> SoundsScreen()
                AppTab.Guide -> GuideScreen()
            }
        }
    }
}

@Composable
private fun HomeScreen(onTabChange: (AppTab) -> Unit) {
    val context = LocalContext.current
    val repository = remember { AlertRepository(context) }
    var alerts by remember { mutableStateOf(repository.loadLocal()) }
    val activeAlerts = alerts.filter { it.isActive(System.currentTimeMillis()) }

    DisposableEffect(repository) {
        val registration = repository.listen { alerts = it }
        onDispose { registration?.remove() }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Night),
        contentPadding = PaddingValues(22.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Text("Karunada-Vanya", color = Leaf, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.headlineSmall)
                Spacer(Modifier.weight(1f))
                IconButton(onClick = {}) { Icon(Icons.Filled.Notifications, contentDescription = null) }
            }
            Text("GOOD MORNING, FOREST GUARDIAN", color = Leaf, style = MaterialTheme.typography.labelLarge)
            Text("Protect & Explore  🌿", color = Color.White, fontWeight = FontWeight.Bold, fontStyle = FontStyle.Italic, style = MaterialTheme.typography.headlineMedium)
        }
        item {
            if (activeAlerts.isNotEmpty()) {
                FeaturedAlert(activeAlerts.first(), onClick = { onTabChange(AppTab.Alerts) })
            } else {
                FeaturedAlert(
                    MovementAlert(species = "Elephant Herd Near Nagarhole", village = "HD Kote Road", note = "No live reports yet. Add one from Alerts.", reporters = 0),
                    onClick = { onTabChange(AppTab.Alerts) }
                )
            }
        }
        item {
            SpotlightCard(onClick = { onTabChange(AppTab.Wiki) })
        }
        item {
            Text("EXPLORE", color = Leaf, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp), modifier = Modifier.fillMaxWidth()) {
                    ExploreTile("🦚", "Wildlife Wiki", "24 Species · Flora & Fauna", "OFFLINE", Moss, Modifier.weight(1f)) { onTabChange(AppTab.Wiki) }
                    ExploreTile("🚨", "Movement Alerts", "Community Pings", "LIVE", Color(0xFF632719), Modifier.weight(1f)) { onTabChange(AppTab.Alerts) }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp), modifier = Modifier.fillMaxWidth()) {
                    ExploreTile("🎵", "Forest Sounds", "Birds & Animals", "12 CLIPS", SoundCardColor, Modifier.weight(1f)) { onTabChange(AppTab.Sounds) }
                    ExploreTile("🛡", "Co-existence Guide", "What to do if...", "SAFETY", BlueCard, Modifier.weight(1f)) { onTabChange(AppTab.Guide) }
                }
            }
        }
    }
}

@Composable
private fun FeaturedAlert(alert: MovementAlert, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(containerColor = AlertOrange),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(18.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Text("🐘", style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.Start) {
                Text("⚠ ${alert.species}", color = Color.White, fontWeight = FontWeight.Bold)
                Text("Reported by ${alert.reporters} community member${if (alert.reporters == 1) "" else "s"} · ${alert.village}", color = Color.White)
                Text("Posted ${DateUtils.getRelativeTimeSpanString(alert.createdAtMillis)} · Expires in ${formatDuration(alert.createdAtMillis + AlertExpiryMillis - System.currentTimeMillis())}", color = Color.White.copy(alpha = 0.85f))
            }
            Text("›", color = Color.White, style = MaterialTheme.typography.headlineSmall)
        }
    }
}

@Composable
private fun SpotlightCard(onClick: () -> Unit) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF244C2A)),
        modifier = Modifier
            .fillMaxWidth()
            .height(190.dp)
    ) {
        Box(Modifier.fillMaxSize()) {
            Text("🐆", style = MaterialTheme.typography.displayLarge, modifier = Modifier.align(Alignment.CenterEnd).padding(end = 44.dp))
            Column(Modifier.align(Alignment.BottomStart).padding(24.dp)) {
                Text("SPECIES SPOTLIGHT", color = Leaf, style = MaterialTheme.typography.labelLarge)
                Text("Black Panther", color = Color.White, fontWeight = FontWeight.Bold, fontStyle = FontStyle.Italic, style = MaterialTheme.typography.headlineMedium)
                Text("Melanistic Leopard · Kabini Reserve", color = SoftText)
            }
            Surface(
                color = Leaf.copy(alpha = 0.22f),
                shape = CircleShape,
                modifier = Modifier.align(Alignment.CenterEnd).padding(end = 24.dp).size(48.dp)
            ) {
                Box(contentAlignment = Alignment.Center) { Text("›", color = Color.White, fontWeight = FontWeight.Bold) }
            }
        }
    }
}

@Composable
private fun ExploreTile(icon: String, title: String, subtitle: String, badge: String, color: Color, modifier: Modifier, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = color),
        modifier = modifier.height(174.dp)
    ) {
        Box(Modifier.fillMaxSize().padding(18.dp)) {
            AssistChip(onClick = {}, label = { Text(badge) }, modifier = Modifier.align(Alignment.TopEnd))
            Column(Modifier.align(Alignment.BottomStart)) {
                Text(icon, style = MaterialTheme.typography.headlineLarge)
                Spacer(Modifier.height(20.dp))
                Text(title, color = Color.White, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                Text(subtitle, color = SoftText, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
private fun WikiScreen() {
    var category by remember { mutableStateOf("All") }
    var selectedCard by remember { mutableStateOf<WildlifeCard?>(null) }
    val filtered = wildlifeCards.filter { category == "All" || it.category == category }

    selectedCard?.let { card ->
        WildlifeDetailScreen(card = card, onBack = { selectedCard = null })
        return
    }

    Column(Modifier.fillMaxSize().background(Night).padding(20.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = {}) { Icon(Icons.Filled.ArrowBack, contentDescription = null) }
            Text("Wildlife Wiki", color = Color.White, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.weight(1f))
            AssistChip(onClick = {}, label = { Text("📚 Offline") })
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.horizontalScroll(rememberScrollState()).padding(vertical = 12.dp)
        ) {
            listOf("All", "Mammals", "Birds", "Flora").forEach {
                FilterChip(selected = category == it, onClick = { category = it }, label = { Text(it) })
            }
        }
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items(filtered) { card -> WildlifeGridCard(card, onClick = { selectedCard = card }) }
        }
    }
}

@Composable
private fun WildlifeGridCard(card: WildlifeCard, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardGreen)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.22f)
                    .background(card.topColor),
                contentAlignment = Alignment.Center
            ) {
                Text(card.icon, style = MaterialTheme.typography.displayMedium)
            }
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(card.name, color = Color.White, fontWeight = FontWeight.Bold, maxLines = 1)
                Text(card.scientificName, color = SoftText, fontStyle = FontStyle.Italic, maxLines = 1)
                AssistChip(
                    onClick = {},
                    label = { Text(card.status) },
                    colors = AssistChipDefaults.assistChipColors(
                        containerColor = card.statusColor.copy(alpha = 0.18f),
                        labelColor = card.statusColor
                    )
                )
            }
        }
    }
}

@Composable
private fun WildlifeDetailScreen(card: WildlifeCard, onBack: () -> Unit) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Night),
        contentPadding = PaddingValues(24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        item {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .background(CardGreen)
            ) {
                Icon(Icons.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            Spacer(Modifier.height(14.dp))
            Text(
                card.name,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontStyle = FontStyle.Italic,
                style = MaterialTheme.typography.displaySmall
            )
            Text(
                "${card.kannadaName} · ${card.localTitle}",
                color = Leaf,
                fontWeight = FontWeight.SemiBold,
                style = MaterialTheme.typography.titleLarge
            )
            Text(
                card.scientificName,
                color = SoftText,
                fontStyle = FontStyle.Italic,
                style = MaterialTheme.typography.bodyLarge
            )
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                StatBox(card.weight, "WEIGHT", Modifier.weight(1f))
                StatBox(card.lifespan, "LIFESPAN", Modifier.weight(1f))
                StatBox(card.karnatakaEstimate, "KARNATAKA", Modifier.weight(1f))
            }
        }

        item { DetailSection("ABOUT", card.about) }

        item {
            Text("HABITAT", color = Leaf, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge)
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                card.habitats.forEach { habitat ->
                    AssistChip(
                        onClick = {},
                        label = { Text(habitat) },
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor = Moss,
                            labelColor = Color.White
                        )
                    )
                }
            }
        }

        item { DetailSection("ECOLOGICAL ROLE", card.ecologicalRole) }

        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1D2E12)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(Modifier.padding(20.dp), verticalAlignment = Alignment.Top) {
                    Text("💡", style = MaterialTheme.typography.headlineSmall)
                    Spacer(Modifier.width(14.dp))
                    Text(
                        "\"${card.insight}\"",
                        color = Color.White,
                        fontStyle = FontStyle.Italic,
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }
        }
    }
}

@Composable
private fun StatBox(value: String, label: String, modifier: Modifier = Modifier) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = CardGreen),
        modifier = modifier.height(80.dp)
    ) {
        Column(
            Modifier.fillMaxSize().padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(value, color = Leaf, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge)
            Text(label, color = SoftText, style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
private fun DetailSection(title: String, body: String) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(title, color = Leaf, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge)
        Text(body, color = Color.White, style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
private fun AlertsScreen() {
    val context = LocalContext.current
    val repository = remember { AlertRepository(context) }
    var alerts by remember { mutableStateOf(repository.loadLocal()) }
    var species by remember { mutableStateOf("Elephant Herd Near Nagarhole") }
    var village by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    val activeAlerts = alerts.filter { it.isActive(System.currentTimeMillis()) }

    DisposableEffect(repository) {
        val registration = repository.listen { alerts = it }
        onDispose { registration?.remove() }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(Night),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("Movement Alerts", color = Color.White, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.headlineMedium)
            Text(
                if (repository.usesFirebase) "Firebase connected · alerts stored in Firestore" else "Firebase not configured · using local demo storage",
                color = if (repository.usesFirebase) Leaf else AlertOrange
            )
        }
        item {
            Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = CardGreen)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Elephant Herd Near Nagarhole", "Leopard Sighting", "Snake Rescue").forEach { option ->
                            FilterChip(selected = species == option, onClick = { species = option }, label = { Text(option) })
                        }
                    }
                    OutlinedTextField(value = village, onValueChange = { village = it }, label = { Text("Village / road / landmark") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("Short safety note") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Button(
                        onClick = {
                            val alert = MovementAlert(
                                species = species,
                                village = village.ifBlank { "HD Kote Road" },
                                note = note.ifBlank { "Reported near forest border. Stay calm and inform forest staff." },
                                reporters = 1
                            )
                            repository.save(alert) { updated -> alerts = updated }
                            village = ""
                            note = ""
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Leaf),
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Store Alert")
                    }
                }
            }
        }
        if (activeAlerts.isEmpty()) {
            item { EmptyState("No active alerts. New reports stay visible for 6 hours.") }
        } else {
            items(activeAlerts, key = { it.id }) { alert ->
                AlertCard(alert)
            }
        }
    }
}

@Composable
private fun AlertCard(alert: MovementAlert) {
    Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = AlertRed)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("⚠ ${alert.species}", color = Color.White, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
            Text(alert.village, color = Color.White)
            Text(alert.note, color = Color.White.copy(alpha = 0.88f))
            Text("Posted ${DateUtils.getRelativeTimeSpanString(alert.createdAtMillis)} · Expires in ${formatDuration(alert.createdAtMillis + AlertExpiryMillis - System.currentTimeMillis())}", color = Color.White.copy(alpha = 0.78f))
        }
    }
}

@Composable
private fun SoundsScreen() {
    val context = LocalContext.current
    val player = remember { ForestSoundPlayer(context) }
    var playingIndex by remember { mutableIntStateOf(-1) }
    DisposableEffect(Unit) { onDispose { player.release() } }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(Night),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("Forest Sounds", color = Color.White, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.headlineMedium)
            Text("Tap play. Simulated bird and animal clips use Android MediaPlayer.", color = SoftText)
        }
        items(forestSounds.indices.toList()) { index ->
            val sound = forestSounds[index]
            SoundCard(sound.first, sound.second, playingIndex == index) {
                playingIndex = if (playingIndex == index) -1 else index
                if (playingIndex == index) player.play(sound.third) else player.stop()
            }
        }
    }
}

@Composable
private fun SoundCard(title: String, description: String, isPlaying: Boolean, onToggle: () -> Unit) {
    Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = SoundCardColor)) {
        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("🎵", style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(title, color = Color.White, fontWeight = FontWeight.Bold)
                Text(description, color = SoftText)
                AnimatedVisibility(isPlaying) { Text("Playing now", color = Leaf, fontWeight = FontWeight.Bold) }
            }
            IconButton(onClick = onToggle) {
                Icon(if (isPlaying) Icons.Filled.Stop else Icons.Filled.PlayArrow, contentDescription = null, tint = Color.White)
            }
        }
    }
}

@Composable
private fun GuideScreen() {
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(Night),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("Co-existence Guide", color = Color.White, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.headlineMedium)
            Text("Safety steps for forest-fringe villages.", color = SoftText)
        }
        items(safetyGuides) { guide ->
            Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = BlueCard)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(guide.first, color = Color.White, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                    guide.second.forEachIndexed { index, step ->
                        Text("${index + 1}. $step", color = SoftText)
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyState(text: String) {
    Surface(shape = RoundedCornerShape(16.dp), color = CardGreen, modifier = Modifier.fillMaxWidth()) {
        Text(text, color = SoftText, modifier = Modifier.padding(18.dp))
    }
}

@Composable
private fun DottedForestBackground() {
    Canvas(Modifier.fillMaxSize()) {
        val spacing = 44.dp.toPx()
        var y = 0f
        while (y < size.height) {
            var x = 0f
            while (x < size.width) {
                drawCircle(Leaf.copy(alpha = 0.08f), radius = 2f, center = Offset(x, y))
                x += spacing
            }
            y += spacing
        }
        val path = Path().apply {
            moveTo(0f, size.height * 0.75f)
            cubicTo(size.width * 0.3f, size.height * 0.62f, size.width * 0.65f, size.height * 0.88f, size.width, size.height * 0.7f)
            lineTo(size.width, size.height)
            lineTo(0f, size.height)
            close()
        }
        drawPath(path, Leaf.copy(alpha = 0.08f))
    }
}

private class ForestSoundPlayer(private val context: Context) {
    private var mediaPlayer: MediaPlayer? = null

    fun play(pattern: List<Int>) {
        stop()
        val clip = SimulatedClipWriter.writeWav(context, pattern)
        mediaPlayer = MediaPlayer().apply {
            setAudioStreamType(AudioManager.STREAM_MUSIC)
            setDataSource(clip.absolutePath)
            isLooping = true
            prepare()
            start()
        }
    }

    fun stop() {
        mediaPlayer?.runCatching {
            if (isPlaying) stop()
            reset()
            release()
        }
        mediaPlayer = null
    }

    fun release() {
        stop()
    }
}

private object SimulatedClipWriter {
    private const val SampleRate = 22050
    private const val ToneMillis = 360
    private const val GapMillis = 90

    fun writeWav(context: Context, frequencies: List<Int>): java.io.File {
        val name = "forest_${frequencies.joinToString("_")}.wav"
        val file = java.io.File(context.cacheDir, name)
        if (file.exists() && file.length() > 44) return file

        val samples = mutableListOf<Short>()
        frequencies.forEach { frequency ->
            val toneSamples = SampleRate * ToneMillis / 1000
            repeat(toneSamples) { index ->
                val fade = when {
                    index < 400 -> index / 400.0
                    index > toneSamples - 400 -> (toneSamples - index) / 400.0
                    else -> 1.0
                }.coerceIn(0.0, 1.0)
                val wave = sin(2.0 * PI * frequency * index / SampleRate)
                samples += (wave * fade * Short.MAX_VALUE * 0.28).toInt().toShort()
            }
            repeat(SampleRate * GapMillis / 1000) { samples += 0 }
        }

        val dataSize = samples.size * 2
        val out = java.io.ByteArrayOutputStream()
        fun writeText(value: String) = out.write(value.toByteArray(Charsets.US_ASCII))
        fun writeInt(value: Int) {
            out.write(value and 0xff)
            out.write((value shr 8) and 0xff)
            out.write((value shr 16) and 0xff)
            out.write((value shr 24) and 0xff)
        }
        fun writeShort(value: Int) {
            out.write(value and 0xff)
            out.write((value shr 8) and 0xff)
        }

        writeText("RIFF")
        writeInt(36 + dataSize)
        writeText("WAVEfmt ")
        writeInt(16)
        writeShort(1)
        writeShort(1)
        writeInt(SampleRate)
        writeInt(SampleRate * 2)
        writeShort(2)
        writeShort(16)
        writeText("data")
        writeInt(dataSize)
        samples.forEach { writeShort(it.toInt()) }
        file.writeBytes(out.toByteArray())
        return file
    }
}

private class AlertRepository(private val context: Context) {
    private val firestore = runCatching {
        if (FirebaseApp.getApps(context).isNotEmpty()) FirebaseFirestore.getInstance() else null
    }.getOrNull()

    val usesFirebase: Boolean = firestore != null

    fun listen(onAlerts: (List<MovementAlert>) -> Unit): ListenerRegistration? {
        val db = firestore ?: run {
            onAlerts(loadLocal())
            return null
        }
        return db.collection("movement_alerts")
            .orderBy("createdAtMillis", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, _ ->
                val now = System.currentTimeMillis()
                val alerts = snapshot?.documents.orEmpty().mapNotNull { document ->
                    val createdAt = document.getLong("createdAtMillis") ?: return@mapNotNull null
                    MovementAlert(
                        id = document.id,
                        species = document.getString("species").orEmpty(),
                        village = document.getString("village").orEmpty(),
                        note = document.getString("note").orEmpty(),
                        reporters = (document.getLong("reporters") ?: 1L).toInt(),
                        createdAtMillis = createdAt
                    )
                }.filter { it.isActive(now) }
                saveLocal(alerts)
                onAlerts(alerts)
            }
    }

    fun save(alert: MovementAlert, onDone: (List<MovementAlert>) -> Unit) {
        val current = (listOf(alert) + loadLocal()).filter { it.isActive(System.currentTimeMillis()) }.distinctBy { it.id }
        saveLocal(current)
        onDone(current)
        firestore?.collection("movement_alerts")?.document(alert.id)?.set(
            mapOf(
                "species" to alert.species,
                "village" to alert.village,
                "note" to alert.note,
                "reporters" to alert.reporters,
                "createdAtMillis" to alert.createdAtMillis,
                "expiresAtMillis" to alert.createdAtMillis + AlertExpiryMillis
            )
        )
    }

    fun loadLocal(): List<MovementAlert> {
        val raw = context.getSharedPreferences("karunada_vanya_alerts", Context.MODE_PRIVATE).getString("alerts", "[]") ?: "[]"
        return runCatching {
            val array = JSONArray(raw)
            List(array.length()) { index ->
                val item = array.getJSONObject(index)
                MovementAlert(
                    id = item.getString("id"),
                    species = item.getString("species"),
                    village = item.getString("village"),
                    note = item.getString("note"),
                    reporters = item.optInt("reporters", 1),
                    createdAtMillis = item.getLong("createdAtMillis")
                )
            }.filter { it.isActive(System.currentTimeMillis()) }
        }.getOrDefault(emptyList())
    }

    private fun saveLocal(alerts: List<MovementAlert>) {
        val array = JSONArray()
        alerts.forEach { alert ->
            array.put(
                JSONObject()
                    .put("id", alert.id)
                    .put("species", alert.species)
                    .put("village", alert.village)
                    .put("note", alert.note)
                    .put("reporters", alert.reporters)
                    .put("createdAtMillis", alert.createdAtMillis)
            )
        }
        context.getSharedPreferences("karunada_vanya_alerts", Context.MODE_PRIVATE)
            .edit()
            .putString("alerts", array.toString())
            .apply()
    }
}

private fun formatDuration(millis: Long): String {
    val safeMillis = millis.coerceAtLeast(0)
    val hours = TimeUnit.MILLISECONDS.toHours(safeMillis)
    val minutes = TimeUnit.MILLISECONDS.toMinutes(safeMillis) % 60
    return if (hours > 0) "${hours}h ${minutes}m" else "${minutes}m"
}

private val wildlifeCards = listOf(
    WildlifeCard(
        name = "Bengal Tiger",
        scientificName = "Panthera tigris tigris",
        category = "Mammals",
        status = "Endangered",
        kannadaName = "ಹುಲಿ",
        localTitle = "Forest King of Karnataka",
        weight = "100-260kg",
        lifespan = "10-15",
        karnatakaEstimate = "Protected",
        habitats = listOf("🌳 Dry Forest", "🌿 Grassland", "💧 Near Water", "🌾 Prey Zones"),
        about = "The Bengal Tiger is one of Karnataka's most powerful symbols of wild nature. It lives in protected forests such as Bandipur, Nagarhole, BRT, and Kali landscapes, where it needs large territories and healthy prey populations.",
        ecologicalRole = "As an apex predator, the tiger keeps deer and wild boar numbers balanced. This protects young trees from overgrazing and helps the forest remain strong, green, and water-rich.",
        insight = "A forest that can support tigers usually supports hundreds of smaller species too.",
        icon = "🐅",
        topColor = Color(0xFF693B08),
        statusColor = AlertRed,
        fact = "Apex predator that keeps forests balanced."
    ),
    WildlifeCard(
        name = "Black Panther",
        scientificName = "Panthera pardus fusca (Melanistic variant)",
        category = "Mammals",
        status = "Vulnerable",
        kannadaName = "ಕಪ್ಪು ಚಿರತೆ",
        localTitle = "Kabini's Ghost",
        weight = "~50kg",
        lifespan = "12-15",
        karnatakaEstimate = "Rare",
        habitats = listOf("🌲 Dense Forest", "⛰ Hilly Terrain", "🌊 Near Water", "🌿 Kabini"),
        about = "The Black Panther is not a separate species. It is a melanistic Indian Leopard, rare and revered across Karnataka's forests. Kabini and Nagarhole are among the few places where this magnificent cat is regularly spotted.",
        ecologicalRole = "As an apex predator, the Black Panther controls deer and wild boar populations, preventing overgrazing that would otherwise destroy the forest understory.",
        insight = "Melanism is caused by a recessive gene mutation. Its dark coat is nature's own rare artwork.",
        icon = "🐆",
        topColor = Color(0xFF111026),
        statusColor = AlertOrange,
        fact = "A melanistic leopard seen in Kabini forests."
    ),
    WildlifeCard(
        name = "Asian Elephant",
        scientificName = "Elephas maximus",
        category = "Mammals",
        status = "Endangered",
        kannadaName = "ಆನೆ",
        localTitle = "Gentle Giant of the Ghats",
        weight = "2-5t",
        lifespan = "60-70",
        karnatakaEstimate = "Large Herds",
        habitats = listOf("🌿 Corridors", "🌳 Moist Forest", "🌾 Grassland", "💧 River Edges"),
        about = "Asian Elephants move through forest corridors in family groups. In Karnataka, they are common around Nagarhole, Bandipur, BRT, and adjoining forest edges, where their routes sometimes cross farms and villages.",
        ecologicalRole = "Elephants are ecosystem engineers. They spread seeds, open forest paths, dig for water, and create space that helps many smaller animals survive.",
        insight = "Protecting elephant corridors is one of the best ways to reduce crop conflict and keep herds safe.",
        icon = "🐘",
        topColor = Color(0xFF2C2C2C),
        statusColor = AlertRed,
        fact = "A seed spreader and forest path maker."
    ),
    WildlifeCard(
        name = "Malabar Hornbill",
        scientificName = "Anthracoceros coronatus",
        category = "Birds",
        status = "Endemic",
        kannadaName = "ಮಲಬಾರ್ ಹಾರ್ನ್‌ಬಿಲ್",
        localTitle = "Seed Messenger",
        weight = "~900g",
        lifespan = "15-20",
        karnatakaEstimate = "Western Ghats",
        habitats = listOf("🌳 Tall Canopy", "🍈 Fruit Trees", "🌧 Ghats", "🪵 Old Trees"),
        about = "The Malabar Hornbill is a striking bird of the Western Ghats. It depends on old trees for nesting and fruiting trees for food, making it a strong indicator of healthy forest.",
        ecologicalRole = "Hornbills swallow fruits and carry seeds far from the parent tree. This helps new trees grow across the forest and keeps canopy diversity alive.",
        insight = "When hornbills disappear, many large-seeded forest trees also lose an important helper.",
        icon = "🦅",
        topColor = Color(0xFF244907),
        statusColor = Leaf,
        fact = "Carries seeds across canopy forests."
    ),
    WildlifeCard(
        name = "Sandalwood Tree",
        scientificName = "Santalum album",
        category = "Flora",
        status = "Protected",
        kannadaName = "ಶ್ರೀಗಂಧ",
        localTitle = "Karnataka's Fragrant Heritage",
        weight = "Tree",
        lifespan = "30-60",
        karnatakaEstimate = "State Tree",
        habitats = listOf("🌱 Dry Forest", "☀ Open Woodland", "🏞 Deccan", "🛡 Protected"),
        about = "Sandalwood is Karnataka's state tree and a deeply respected part of the region's natural and cultural identity. It grows slowly and is protected because of past overharvesting.",
        ecologicalRole = "Sandalwood supports insects, birds, soil organisms, and surrounding plant communities. Protecting it also protects dry deciduous forest habitats.",
        insight = "A sandalwood tree takes many years to mature, so conservation is a promise made for the next generation.",
        icon = "🌳",
        topColor = Color(0xFF5B3704),
        statusColor = Color(0xFF4096C9),
        fact = "Karnataka state tree and a protected species."
    ),
    WildlifeCard(
        name = "Indian Leopard",
        scientificName = "Panthera pardus",
        category = "Mammals",
        status = "Vulnerable",
        kannadaName = "ಚಿರತೆ",
        localTitle = "Silent Neighbor",
        weight = "30-75kg",
        lifespan = "12-17",
        karnatakaEstimate = "Widespread",
        habitats = listOf("🪨 Rocky Hills", "🌳 Scrub Forest", "🌾 Farm Edges", "🌙 Nocturnal"),
        about = "The Indian Leopard is highly adaptable and can live in forests, rocky hills, plantations, and village-edge landscapes. This flexibility is why people sometimes see it close to homes.",
        ecologicalRole = "Leopards control populations of monkeys, stray animals, and wild herbivores. They help keep the food chain balanced even outside deep forests.",
        insight = "Most leopards avoid people. Calm reporting is safer than chasing, crowding, or forwarding old sighting messages.",
        icon = "🦁",
        topColor = Color(0xFF66550D),
        statusColor = AlertOrange,
        fact = "Lives close to rocky forests and scrublands."
    )
)

private val forestSounds = listOf(
    Triple("Malabar Whistling Thrush", "Flute-like morning call.", listOf(880, 1175, 988, 1320)),
    Triple("Cicada Chorus", "Fast forest canopy buzz.", listOf(2800, 3100, 2900, 3300, 3000)),
    Triple("Elephant Rumble", "Low alert pattern for demo.", listOf(95, 120, 82, 105)),
    Triple("Nightjar Call", "Short dusk rhythm.", listOf(520, 520, 410, 520))
)

private val safetyGuides = listOf(
    "If an elephant enters a field" to listOf(
        "Do not shout, chase, throw stones, or crowd the animal.",
        "Move people indoors and leave a clear escape route.",
        "Call forest staff with a clear landmark."
    ),
    "If a leopard is seen near homes" to listOf(
        "Keep children and pets indoors.",
        "Do not chase it; most animals look for a quiet exit.",
        "Share one fresh alert, not old forwarded messages."
    ),
    "For children and students" to listOf(
        "Learn species names and their ecological roles.",
        "Keep plastic away from forest borders.",
        "Report injured wildlife through adults or forest staff."
    )
)
