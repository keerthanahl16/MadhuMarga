package com.madhumarga.app

// ─── Core Android ─────────────────────────────────────────────────────────────
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import android.content.pm.PackageManager
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import android.Manifest
import android.os.Bundle
import android.widget.Toast
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.compose.ui.platform.LocalContext
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale



// ─── Compose Foundation ───────────────────────────────────────────────────────
import androidx.compose.foundation.BorderStroke
import androidx.compose.runtime.saveable.rememberSaveable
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll

// ─── Material Icons (filled only — NO extended icons needed) ──────────────────
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Warning

// ─── Material 3 ───────────────────────────────────────────────────────────────
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults

// ─── Compose Runtime ──────────────────────────────────────────────────────────
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.livedata.observeAsState

// ─── Compose UI ───────────────────────────────────────────────────────────────
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// ─── Navigation ───────────────────────────────────────────────────────────────
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController

// ─── App classes ──────────────────────────────────────────────────────────────
import com.madhumarga.app.data.entity.HiveEntity
import com.madhumarga.app.data.entity.InspectionLogEntity
import com.madhumarga.app.ui.viewmodel.HiveViewModel

// ═══════════════════════════════════════════════════════════════════════════════
// COLOUR PALETTE
// ═══════════════════════════════════════════════════════════════════════════════
val HoneyAmber      = Color(0xFFE8960A)
val HoneyLight      = Color(0xFFFFF3CC)
val HoneyDark       = Color(0xFFA86B00)
val HoneyMid        = Color(0xFFF5C842)
val HoneyBackground = Color(0xFFFFFDF5)
val HoneyBorder     = Color(0xFFEDD97A)
val AlertRed        = Color(0xFFE85D00)
val AlertRedLight   = Color(0xFFFFF0E0)
val WarnYellow      = Color(0xFFFFF8E1)
val WarnYellowBorder= Color(0xFFFFE082)
val GreenGood       = Color(0xFF1B5E20)
val GreenGoodLight  = Color(0xFFE8F5E9)
val TextPrimary     = Color(0xFF2C1A00)
val TextMuted       = Color(0xFF7A6040)

// ═══════════════════════════════════════════════════════════════════════════════
// NAVIGATION ROUTES
// ═══════════════════════════════════════════════════════════════════════════════
object Routes {
    const val DASHBOARD  = "dashboard"
    const val INSPECTION = "inspection/{hiveCode}"
    const val HARVEST    = "harvest"
    const val FLORA      = "flora"
    const val ALERTS     = "alerts"

    fun inspection(hiveCode: String) = "inspection/$hiveCode"
}

// ═══════════════════════════════════════════════════════════════════════════════
// ACTIVITY
// ═══════════════════════════════════════════════════════════════════════════════
class MainActivity : ComponentActivity() {
    private val viewModel: HiveViewModel by viewModels()
    private fun createNotificationChannel() {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            val channel = NotificationChannel(
                "hive_alerts",
                "Hive Alerts",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notifications for hive intervention alerts"
            }

            val manager = getSystemService(NOTIFICATION_SERVICE)
                    as NotificationManager

            manager.createNotificationChannel(channel)
        }
    }
    fun showInterventionAlert(hiveCode: String) {

        val builder = NotificationCompat.Builder(this, "hive_alerts")
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("🚨 Intervention Alert")
            .setContentText("Low hive activity detected for $hiveCode")
            .setPriority(NotificationCompat.PRIORITY_HIGH)

        if (
            ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        ) {

            with(NotificationManagerCompat.from(this)) {
                notify(1, builder.build())
            }

        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        createNotificationChannel()
        setContent {
            MaterialTheme {
                MadhuMargaApp(viewModel)
            }
        }
    }
}

// ═══════════════════════════════════════════════════════════════════════════════
// ROOT APP SCAFFOLD
// ═══════════════════════════════════════════════════════════════════════════════
@Composable
fun MadhuMargaApp(viewModel: HiveViewModel) {
    val navController = rememberNavController()

    Scaffold(
        containerColor = HoneyBackground,
        topBar    = { MadhuMargaTopBar(navController) },
        bottomBar = { MadhuMargaBottomNav(navController) }
    ) { innerPadding ->
        NavHost(
            navController    = navController,
            startDestination = Routes.DASHBOARD,
            modifier         = Modifier.padding(innerPadding)
        ) {
            composable(Routes.DASHBOARD) {
                DashboardScreen(viewModel, navController)
            }
            composable(Routes.INSPECTION) { backStack ->
                val hiveCode = backStack.arguments?.getString("hiveCode") ?: "H-01"
                InspectionScreen(
                    hiveCode,
                    navController,
                    viewModel
                )
            }
            composable(Routes.HARVEST) { HarvestScreen() }
            composable(Routes.FLORA)   { FloraScreen() }
            composable(Routes.ALERTS)  { AlertsScreen(navController) }
        }
    }
}

// ═══════════════════════════════════════════════════════════════════════════════
// TOP BAR
// ═══════════════════════════════════════════════════════════════════════════════
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MadhuMargaTopBar(navController: NavController) {
    val backStack by navController.currentBackStackEntryAsState()
    val route = backStack?.destination?.route ?: Routes.DASHBOARD

    val title = when {
        route == Routes.DASHBOARD          -> "Madhu-Marga 🐝"
        route.startsWith("inspection")     -> "Inspection Log"
        route == Routes.HARVEST            -> "Harvest Tracker"
        route == Routes.FLORA              -> "Flora Calendar"
        route == Routes.ALERTS             -> "Alerts"
        else                               -> "Madhu-Marga"
    }

    TopAppBar(
        title = {
            Text(title, fontWeight = FontWeight.SemiBold,
                color = Color.White, fontSize = 18.sp)
        },
        actions = {
            IconButton(onClick = { navController.navigate(Routes.ALERTS) }) {
                Icon(Icons.Default.Notifications,
                    contentDescription = "Alerts", tint = Color.White)
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = HoneyAmber)
    )
}

// ═══════════════════════════════════════════════════════════════════════════════
// BOTTOM NAVIGATION
// ═══════════════════════════════════════════════════════════════════════════════
// FIX: No extended icons (Eco removed). Using only Icons.Default.*
data class BottomNavItem(
    val label: String,
    val icon: ImageVector,
    val route: String
)

@Composable
fun MadhuMargaBottomNav(navController: NavController) {
    val items = listOf(
        BottomNavItem("Home",    Icons.Default.Home,          Routes.DASHBOARD),
        BottomNavItem("Inspect", Icons.Default.Search,        Routes.inspection("H-01")),
        BottomNavItem("Harvest", Icons.Default.Star,          Routes.HARVEST),
        BottomNavItem("Flora",   Icons.Default.Star,          Routes.FLORA),   // reuse Star; no Eco needed
        BottomNavItem("Alerts",  Icons.Default.Warning,       Routes.ALERTS),
    )

    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route

    NavigationBar(containerColor = HoneyLight, tonalElevation = 0.dp) {
        items.forEach { item ->
            val selected = currentRoute == item.route ||
                    (item.route.startsWith("inspection") &&
                            currentRoute?.startsWith("inspection") == true)

            NavigationBarItem(
                selected = selected,
                onClick = {
                    navController.navigate(item.route) {
                        popUpTo(Routes.DASHBOARD) { saveState = true }
                        launchSingleTop = true
                        restoreState    = true
                    }
                },
                icon = {
                    Icon(item.icon, contentDescription = item.label,
                        tint = if (selected) HoneyDark else TextMuted)
                },
                label = {
                    Text(item.label, fontSize = 10.sp,
                        color = if (selected) HoneyDark else TextMuted)
                },
                colors = NavigationBarItemDefaults.colors(
                    indicatorColor = HoneyMid.copy(alpha = 0.4f)
                )
            )
        }
    }
}

// ═══════════════════════════════════════════════════════════════════════════════
// SCREEN 1 — DASHBOARD
// ═══════════════════════════════════════════════════════════════════════════════
@Composable
fun DashboardScreen(viewModel: HiveViewModel, navController: NavController) {
    val hiveList by viewModel.allHives.observeAsState(emptyList())
    val currentDate =
        SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
            .format(Date())

    val displayHives = if (hiveList.isEmpty()) listOf(
        HiveEntity(id = 1, hiveCode = "H-01", location = "North Field, Dharwad",  createdAt = "2024-01-10"),
        HiveEntity(id = 2, hiveCode = "H-02", location = "South Garden, Dharwad", createdAt = "2024-02-05"),
        HiveEntity(id = 3, hiveCode = "H-03", location = "East Orchard, Dharwad", createdAt = "2024-03-12"),
    ) else hiveList

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(HoneyBackground)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(vertical = 16.dp)
    ) {
        item { AlertBanner(onClick = { navController.navigate(Routes.ALERTS) }) }
        item { QuickStatsGrid(hiveCount = displayHives.size) }

        item {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment     = Alignment.CenterVertically
            ) {
                Text("My Hives", fontWeight = FontWeight.SemiBold,
                    color = TextMuted, fontSize = 12.sp, letterSpacing = 0.8.sp)
                Text(
                    text = "Last sync: $currentDate",
                    fontSize = 10.sp,
                    color = TextMuted
                )

                TextButton(onClick = {
                    viewModel.insertHive(
                        HiveEntity(
                            hiveCode  = "H-${(10..99).random()}",
                            location  = "New Location",
                            createdAt = "Today"
                        )
                    )
                }) {
                    Icon(Icons.Default.Add, contentDescription = null,
                        tint = HoneyAmber, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Add Hive", color = HoneyAmber, fontSize = 13.sp)
                }
            }
        }

        items(displayHives) { hive ->
            HiveCard(hive = hive, currentDate = currentDate, onClick = {
                navController.navigate(Routes.inspection(hive.hiveCode))
            })
        }
    }
}

// ─── Alert Banner ─────────────────────────────────────────────────────────────
// FIX: Replaced Icons.Default.ChevronRight (extended) with a Text "›" arrow
@Composable
fun AlertBanner(onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable { onClick() },
        shape    = RoundedCornerShape(12.dp),
        colors   = CardDefaults.cardColors(containerColor = AlertRedLight),
        border   = BorderStroke(1.dp, HoneyMid)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment    = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(AlertRed)
            )
            Text(
                "Hive H-03: Low activity for 3 days — inspect now",
                fontSize  = 12.sp,
                color     = Color(0xFF7A3A00),
                fontWeight = FontWeight.Medium,
                modifier  = Modifier.weight(1f)
            )
            // FIX: Text chevron instead of Icons.Default.ChevronRight (requires extended icons)
            Text("›", fontSize = 20.sp, color = Color(0xFFC06A00))
        }
    }
}

// ─── Quick Stats Grid ─────────────────────────────────────────────────────────
@Composable
fun QuickStatsGrid(hiveCount: Int) {
    val stats = listOf(
        Pair("$hiveCount", "Active hives"),
        Pair("2",          "Alerts today"),
        Pair("38 kg",      "Honey this season"),
        Pair("High",       "Honey flow now"),
    )
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        stats.chunked(2).forEach { rowItems ->
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                rowItems.forEach { (value, label) ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape    = RoundedCornerShape(12.dp),
                        colors   = CardDefaults.cardColors(containerColor = HoneyLight)
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(value, fontSize = 20.sp,
                                fontWeight = FontWeight.SemiBold, color = HoneyDark)
                            Text(label, fontSize = 11.sp, color = TextMuted)
                        }
                    }
                }
            }
        }
    }
}

// ─── Hive Card ────────────────────────────────────────────────────────────────
// FIX: Replaced List destructuring (broken for mixed types) with a proper data class
private data class HiveStatus(
    val label: String,
    val color: Color,
    val bg: Color,
    val honeyPct: Float,
    val activityPct: Float
)

private fun getHiveStatus(hiveCode: String): HiveStatus = when (hiveCode) {
    "H-03" -> HiveStatus("Alert!",  AlertRed,           Color(0xFFFFE5E5), 0.15f, 0.12f)
    "H-02" -> HiveStatus("Watch",   Color(0xFFE65100),  WarnYellow,        0.45f, 0.40f)
    else   -> HiveStatus("Healthy", GreenGood,          GreenGoodLight,    0.78f, 0.85f)
}

@Composable
fun HiveCard(
    hive: HiveEntity,
    currentDate: String,
    onClick: () -> Unit
) {
    val status = getHiveStatus(hive.hiveCode)

    Card(
        modifier = Modifier.fillMaxWidth().clickable { onClick() },
        shape    = RoundedCornerShape(14.dp),
        colors   = CardDefaults.cardColors(containerColor = Color.White),
        border   = BorderStroke(1.dp, HoneyBorder)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment     = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(HoneyLight),
                    contentAlignment = Alignment.Center
                ) {
                    Text("🍯", fontSize = 20.sp)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(hive.hiveCode, fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold, color = TextPrimary)
                    Text("📍 ${hive.location}", fontSize = 11.sp, color = TextMuted)
                    Text(
                        text = "Updated: $currentDate",
                        fontSize = 9.sp,
                        color = TextMuted
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(status.bg)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(status.label, fontSize = 11.sp,
                        fontWeight = FontWeight.Medium, color = status.color)
                }
            }

            Spacer(Modifier.height(10.dp))

            HiveProgressBar(
                label     = "Honey flow",
                value     = status.honeyPct,
                fillColor = if (status.honeyPct < 0.3f) AlertRed else HoneyAmber
            )
            Spacer(Modifier.height(6.dp))
            HiveProgressBar(
                label     = "Activity",
                value     = status.activityPct,
                fillColor = if (status.activityPct < 0.3f) AlertRed else HoneyAmber
            )
        }
    }
}

// ─── Progress Bar ─────────────────────────────────────────────────────────────
@Composable
fun HiveProgressBar(label: String, value: Float, fillColor: Color) {
    Row(
        verticalAlignment     = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(label, fontSize = 11.sp, color = TextMuted,
            modifier = Modifier.width(72.dp))
        LinearProgressIndicator(
            progress   = { value },
            modifier   = Modifier
                .weight(1f)
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp)),
            color      = fillColor,
            trackColor = Color(0xFFF0E8CC)
        )
        Text(
            "${(value * 100).toInt()}%",
            fontSize  = 11.sp,
            color     = TextMuted,
            modifier  = Modifier.width(30.dp),
            textAlign = TextAlign.End
        )
    }
}

// ═══════════════════════════════════════════════════════════════════════════════
// SCREEN 2 — INSPECTION LOG
// ═══════════════════════════════════════════════════════════════════════════════
// FIX: Triple destructuring replaced with explicit .first / .second / .third
private data class Recommendation(val title: String, val message: String, val color: Color)

private fun getRecommendation(
    queenSeen: Boolean,
    mitesPresent: Boolean,
    honeyFlow: String,
    activityLevel: String
): Recommendation = when {
    !queenSeen && activityLevel == "Low" ->
        Recommendation("🚨 ALERT", "Possible Queen Loss — inspect immediately.", AlertRed)
    mitesPresent ->
        Recommendation("🚨 ALERT", "Mites detected — apply treatment protocol now.", AlertRed)
    activityLevel == "Low" ->
        Recommendation("⚠️ INTERVENTION", "Low activity — supplemental feeding needed.", Color(0xFFE65100))
    honeyFlow == "High" && activityLevel == "High" ->
        Recommendation("✅ RECOMMENDATION", "Prepare for harvest in 7–10 days.", GreenGood)
    honeyFlow == "Medium" && activityLevel == "Medium" ->
        Recommendation("ℹ️ INFO", "Colony is stable. Continue regular monitoring.", Color(0xFF1565C0))
    else ->
        Recommendation("ℹ️ INFO", "Log more observations for a recommendation.", TextMuted)
}

@Composable
fun InspectionScreen(
    hiveCode: String,
    navController: NavController,
    viewModel: HiveViewModel
) {
    var queenSeen     by remember { mutableStateOf(true)   }
    var mitesPresent  by remember { mutableStateOf(false)  }
    var honeyFlow     by remember { mutableStateOf("High") }
    var activityLevel by remember { mutableStateOf("High") }
    var notes         by remember { mutableStateOf("")     }
    var saved         by rememberSaveable { mutableStateOf(false)  }
    val context = LocalContext.current
    val currentDate =
        SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
            .format(Date())
    val rec = remember(queenSeen, mitesPresent, honeyFlow, activityLevel) {
        getRecommendation(queenSeen, mitesPresent, honeyFlow, activityLevel)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(HoneyBackground)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 100.dp)
    ) {

        item {
            // Hive chip
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(HoneyMid.copy(alpha = 0.3f))
                    .padding(horizontal = 12.dp, vertical = 4.dp)
            ) {
                Text(
                    "Inspecting: $hiveCode", fontSize = 12.sp,
                    fontWeight = FontWeight.Medium, color = HoneyDark
                )
            }

            // Checklist card
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, HoneyBorder)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        "Today's Checklist", fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold, color = TextPrimary
                    )
                    Spacer(Modifier.height(10.dp))

                    ChecklistItem("Queen seen and active", queenSeen) { queenSeen = it }
                    HorizontalDivider(color = HoneyLight, thickness = 1.dp)
                    ChecklistItem("Pests or mites visible", mitesPresent) { mitesPresent = it }
                    HorizontalDivider(color = HoneyLight, thickness = 1.dp)

                    DropdownChecklistItem(
                        label = "Honey flow level",
                        options = listOf("High", "Medium", "Low"),
                        selected = honeyFlow,
                        onSelected = { honeyFlow = it }
                    )
                    HorizontalDivider(color = HoneyLight, thickness = 1.dp)

                    DropdownChecklistItem(
                        label = "Activity level",
                        options = listOf("High", "Medium", "Low"),
                        selected = activityLevel,
                        onSelected = { activityLevel = it }
                    )
                }
            }


            // Live AI Recommendation box
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = rec.color.copy(alpha = 0.08f)),
                border = BorderStroke(1.dp, rec.color.copy(alpha = 0.4f))
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        "AI Recommendation", fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold, color = rec.color
                    )
                    Text("${rec.title}: ${rec.message}", fontSize = 12.sp, color = rec.color)
                }
            }

            // Notes card
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, HoneyBorder)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        "Notes", fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold, color = TextPrimary
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        placeholder = {
                            Text(
                                "Add notes about this inspection...",
                                fontSize = 12.sp, color = TextMuted
                            )
                        },
                        modifier = Modifier.fillMaxWidth().height(90.dp),
                        shape = RoundedCornerShape(10.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            unfocusedBorderColor = HoneyBorder,
                            focusedBorderColor = HoneyAmber,
                            unfocusedContainerColor = HoneyLight,
                            focusedContainerColor = HoneyLight
                        )
                    )
                }
            }

            // Save button
            Button(
                onClick = {

                    saved = true

                    viewModel.insertInspection(
                        InspectionLogEntity(
                            hiveId = 1,
                            queenSeen = queenSeen,
                            honeyFlowLevel = honeyFlow,
                            mitesPresent = mitesPresent,
                            activityLevel = activityLevel,
                            notes = notes,
                            inspectedAt = "currentDate"
                        )
                    )

                    // ✅ ADD THIS PART
                    if (activityLevel == "Low") {

                        Toast.makeText(
                            context,
                            "⚠ Low activity detected!",
                            Toast.LENGTH_SHORT
                        ).show()

                    }

                    Toast.makeText(
                        context,
                        "Inspection Saved Successfully!",
                        Toast.LENGTH_SHORT
                    ).show()
                    CoroutineScope(Dispatchers.IO).launch {

                        val lastLogs = viewModel.getLastInspections(1)

                        if (
                            lastLogs.size >= 3 &&
                            lastLogs.take(3).all { it.activityLevel == "Low" }
                        ) {

                            withContext(Dispatchers.Main) {

                                (context as MainActivity)
                                    .showInterventionAlert("H-01")
                            }
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = HoneyAmber)
            ) {
                Text(
                    "Save Inspection Log", color = Color.White,
                    fontWeight = FontWeight.SemiBold, fontSize = 15.sp
                )
            }

            if (saved) {
                Card(
                    shape = RoundedCornerShape(10.dp),
                    colors = CardDefaults.cardColors(containerColor = GreenGoodLight),
                    border = BorderStroke(1.dp, Color(0xFFA5D6A7))
                ) {
                    Text(
                        "✅ Inspection saved successfully!",
                        fontSize = 13.sp, color = GreenGood,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun ChecklistItem(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 10.dp),
        verticalAlignment     = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Checkbox(
            checked         = checked,
            onCheckedChange = onCheckedChange,
            colors          = CheckboxDefaults.colors(
                checkedColor   = HoneyAmber,
                uncheckedColor = HoneyBorder
            )
        )
        Text(label, fontSize = 13.sp, color = TextPrimary)
    }
}

@Composable
fun DropdownChecklistItem(
    label: String,
    options: List<String>,
    selected: String,
    onSelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment     = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, fontSize = 13.sp, color = TextPrimary, modifier = Modifier.weight(1f))
        Box {
            OutlinedButton(
                onClick         = { expanded = true },
                shape           = RoundedCornerShape(8.dp),
                border          = BorderStroke(1.dp, HoneyBorder),
                contentPadding  = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
            ) {
                Text(selected, fontSize = 12.sp, color = HoneyDark)
                // FIX: ArrowDropDown is in Icons.Default — no extended import needed
                Icon(Icons.Default.ArrowDropDown, contentDescription = null,
                    tint = HoneyDark, modifier = Modifier.size(16.dp))
            }
            DropdownMenu(
                expanded        = expanded,
                onDismissRequest = { expanded = false }
            ) {
                options.forEach { option ->
                    DropdownMenuItem(
                        text    = { Text(option, fontSize = 13.sp) },
                        onClick = { onSelected(option); expanded = false }
                    )
                }
            }
        }
    }
}

// ═══════════════════════════════════════════════════════════════════════════════
// SCREEN 3 — HARVEST TRACKER
// ═══════════════════════════════════════════════════════════════════════════════
// FIX: data class with explicit Float fields — no more Triple/List destructuring
private data class HarvestData(
    val year: String,
    val kgH01: Float,
    val kgH02: Float,
    val kgH03: Float
)

@Composable
fun HarvestScreen() {
    val harvestHistory = listOf(
        HarvestData("2023", 24f, 18f, 10f),
        HarvestData("2024", 35f, 22f, 14f),
        HarvestData("2025", 38f, 25f,  5f),
    )
    val maxKg = 50f

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(HoneyBackground)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Year-over-year chart
        Card(
            shape  = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, HoneyBorder)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text("Year-over-Year Harvest", fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold, color = TextPrimary)
                Spacer(Modifier.height(14.dp))

                harvestHistory.forEach { data ->
                    val isCurrent = data.year == "2025"
                    Column(modifier = Modifier.padding(bottom = 14.dp)) {
                        Text(
                            data.year,
                            fontSize   = 12.sp,
                            fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal,
                            color      = if (isCurrent) HoneyDark else TextMuted
                        )
                        Spacer(Modifier.height(4.dp))

                        // Three hive bars per year
                        listOf(
                            Triple("H-01", data.kgH01, HoneyAmber),
                            Triple("H-02", data.kgH02, HoneyMid),
                            Triple("H-03", data.kgH03, HoneyLight),
                        ).forEach { (barLabel, kg, barColor) ->
                            Row(
                                verticalAlignment     = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier              = Modifier.padding(bottom = 4.dp)
                            ) {
                                Text(barLabel, fontSize = 10.sp, color = TextMuted,
                                    modifier = Modifier.width(28.dp))
                                LinearProgressIndicator(
                                    progress   = { kg / maxKg },
                                    modifier   = Modifier
                                        .weight(1f)
                                        .height(10.dp)
                                        .clip(RoundedCornerShape(5.dp)),
                                    color      = if (isCurrent) barColor else barColor.copy(alpha = 0.6f),
                                    trackColor = Color(0xFFF0E8CC)
                                )
                                Text("${kg.toInt()} kg", fontSize = 10.sp, color = TextMuted,
                                    modifier = Modifier.width(40.dp), textAlign = TextAlign.End)
                                Text(
                                    text = "${((kg / maxKg) * 100).toInt()}% Harvest",
                                    fontSize = 9.sp,
                                    color = TextMuted
                                )
                            }
                        }
                    }
                }
            }
        }

        // Season total
        Card(
            shape  = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = HoneyLight),
            border = BorderStroke(1.dp, HoneyBorder)
        ) {
            Row(
                modifier = Modifier.padding(14.dp).fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment     = Alignment.CenterVertically
            ) {
                Column {
                    Text("2025 Season Total", fontSize = 12.sp, color = TextMuted)
                    Text("68 kg harvested", fontSize = 22.sp,
                        fontWeight = FontWeight.SemiBold, color = HoneyDark)
                    Text("↑ 18% vs last year", fontSize = 12.sp, color = GreenGood)
                }
                Text("🏆", fontSize = 36.sp)
            }
        }

        // Best hive
        Card(
            shape  = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, HoneyBorder)
        ) {
            Row(
                modifier = Modifier.padding(14.dp).fillMaxWidth(),
                verticalAlignment     = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(HoneyLight),
                    contentAlignment = Alignment.Center
                ) { Text("🍯", fontSize = 22.sp) }
                Column {
                    Text("Best performing hive", fontSize = 12.sp, color = TextMuted)
                    Text("Hive H-01 — 38 kg", fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold, color = TextPrimary)
                    Text(
                        "Location: South Garden",
                        fontSize = 11.sp,
                        color = TextMuted
                    )
                    Text("This season", fontSize = 11.sp, color = TextMuted)
                }
            }
        }

        // Log new harvest button
        Button(
            onClick  = { /* TODO: open harvest dialog */ },
            modifier = Modifier.fillMaxWidth().height(48.dp),
            shape    = RoundedCornerShape(12.dp),
            colors   = ButtonDefaults.buttonColors(containerColor = HoneyAmber)
        ) {
            Icon(Icons.Default.Add, contentDescription = null,
                tint = Color.White, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text("Log New Harvest", color = Color.White,
                fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
        }
    }
}

// ═══════════════════════════════════════════════════════════════════════════════
// SCREEN 4 — FLORA CALENDAR
// ═══════════════════════════════════════════════════════════════════════════════
private data class FloraEntry(
    val emoji: String,
    val name: String,
    val status: String,
    val isBlooming: Boolean
)

@Composable
fun FloraScreen() {
    val floraList = listOf(
        FloraEntry("🌸", "Litchi Blossom",  "Blooming now", true),
        FloraEntry("🌼", "Mustard Flowers", "Blooming now", true),
        FloraEntry("🌿", "Eucalyptus",      "Jun onwards",  false),
        FloraEntry("🌺", "Sunflower",       "Jul – Aug",    false),
        FloraEntry("🍀", "Clover",          "Aug – Sep",    false),
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(HoneyBackground)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Month header card
        Card(
            shape  = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = HoneyAmber)
        ) {
            Row(
                modifier = Modifier.padding(14.dp).fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment     = Alignment.CenterVertically
            ) {
                Column {
                    Text("Flora Calendar", fontSize = 13.sp,
                        color = Color.White.copy(alpha = 0.85f))
                    Text("May 2025", fontSize = 20.sp,
                        fontWeight = FontWeight.Bold, color = Color.White)
                }
                Text("🌻", fontSize = 36.sp)
            }
        }

        // Season info banner
        Card(
            shape  = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = GreenGoodLight),
            border = BorderStroke(1.dp, Color(0xFFA5D6A7))
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment     = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("🌿", fontSize = 16.sp)
                Text("High foraging season — optimal for honey flow",
                    fontSize = 12.sp, color = GreenGood, fontWeight = FontWeight.Medium)
            }
        }

        // Flora list
        Card(
            shape  = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, HoneyBorder)
        ) {
            Column {
                floraList.forEachIndexed { index, flora ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment     = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(flora.emoji, fontSize = 22.sp)
                        Text(flora.name, fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = TextPrimary, modifier = Modifier.weight(1f))

                        // FIX: use Boolean field instead of string comparison
                        val badgeBg   = if (flora.isBlooming) GreenGoodLight else WarnYellow
                        val badgeText = if (flora.isBlooming) GreenGood      else Color(0xFFA85000)

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(badgeBg)
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(flora.status, fontSize = 11.sp,
                                fontWeight = FontWeight.Medium, color = badgeText)
                        }
                    }
                    if (index < floraList.lastIndex) {
                        HorizontalDivider(
                            color    = HoneyLight,
                            thickness = 1.dp,
                            modifier = Modifier.padding(horizontal = 14.dp)
                        )
                    }
                }
            }
        }

        // Tip card
        Card(
            shape  = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = HoneyLight),
            border = BorderStroke(1.dp, HoneyBorder)
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text("💡 Beekeeping Tip", fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold, color = HoneyDark)
                Text(
                    "Place hives within 2 km of currently blooming flora " +
                            "for maximum foraging efficiency.",
                    fontSize = 12.sp, color = TextMuted, lineHeight = 18.sp
                )
            }
        }
    }
}

// ═══════════════════════════════════════════════════════════════════════════════
// SCREEN 5 — INTERVENTION ALERTS
// ═══════════════════════════════════════════════════════════════════════════════
data class AlertItem(
    val hiveCode: String,
    val severity: String,   // "critical" | "watch"
    val message: String,
    val action: String
)

@Composable
fun AlertsScreen(navController: NavController) {
    val alerts = listOf(
        AlertItem(
            hiveCode = "H-03",
            severity = "critical",
            message  = "Low Activity logged 3 days in a row",
            action   = "Check for Queen loss. Inspect immediately. Consider supplemental feeding."
        ),
        AlertItem(
            hiveCode = "H-02",
            severity = "watch",
            message  = "Activity dropped 40% vs last week",
            action   = "Log an inspection. Check for mite infestation."
        ),
    )
    val currentDate =
        SimpleDateFormat("hh:mm a", Locale.getDefault())
            .format(Date())

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(HoneyBackground)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Summary badge
        Box(
            modifier = Modifier
                .clip(CircleShape)
                .background(AlertRed)
                .padding(horizontal = 10.dp, vertical = 4.dp)
        ) {
            Text("${alerts.size} Active Alerts", fontSize = 12.sp,
                color = Color.White, fontWeight = FontWeight.Medium)
        }

        alerts.forEach { alert ->
            AlertCard(alert = alert,currentDate = currentDate, onInspect = {
                navController.navigate(Routes.inspection(alert.hiveCode))
            })
        }

        // All-clear hive
        Card(
            shape  = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = GreenGoodLight),
            border = BorderStroke(1.dp, Color(0xFFA5D6A7))
        ) {
            Row(
                modifier = Modifier.padding(12.dp).fillMaxWidth(),
                verticalAlignment     = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("✅", fontSize = 16.sp)
                Text("Hive H-01 — No issues detected. Keep monitoring.",
                    fontSize = 12.sp, color = GreenGood)
            }
        }
    }
}

@Composable
fun AlertCard(
    alert: AlertItem,
    currentDate: String,
    onInspect: () -> Unit
) {
    val isCritical = alert.severity == "critical"

    val cardBg       = if (isCritical) Color(0xFFFFF3E0) else WarnYellow
    val cardBorder   = if (isCritical) Color(0xFFFFCC80) else WarnYellowBorder
    val titleColor   = if (isCritical) Color(0xFFBF360C) else Color(0xFFE65100)
    val msgColor     = if (isCritical) Color(0xFF7A3A00) else Color(0xFF7A5000)
    val actionBg     = if (isCritical) Color(0xFFFFE0B2) else Color(0xFFFFF3CD)
    val severityIcon = if (isCritical) "🚨" else "⚠️"
    val severityText = if (isCritical) "Critical" else "Watch"

    Card(
        shape  = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = cardBg),
        border = BorderStroke(1.dp, cardBorder)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment     = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(severityIcon, fontSize = 18.sp)
                Text("Hive ${alert.hiveCode} — $severityText",
                    fontSize = 14.sp, fontWeight = FontWeight.SemiBold,
                    color = titleColor, modifier = Modifier.weight(1f))
            }

            Text(alert.message, fontSize = 12.sp, color = msgColor)
            Text(
                text = "Triggered at $currentDate",
                fontSize = 10.sp,
                color = TextMuted
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(actionBg)
                    .padding(10.dp)
            ) {
                Text("Action: ${alert.action}",
                    fontSize = 12.sp, color = Color(0xFF5D4037), lineHeight = 18.sp)
            }

            // Open inspection log button
            OutlinedButton(
                onClick        = onInspect,
                modifier       = Modifier.fillMaxWidth(),
                shape          = RoundedCornerShape(10.dp),
                border         = BorderStroke(1.dp, titleColor.copy(alpha = 0.5f)),
                contentPadding = PaddingValues(vertical = 8.dp)
            ) {
                Icon(Icons.Default.Search, contentDescription = null,
                    tint = titleColor, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Open Inspection Log", fontSize = 13.sp,
                    color = titleColor, fontWeight = FontWeight.Medium)
            }
        }
    }
}