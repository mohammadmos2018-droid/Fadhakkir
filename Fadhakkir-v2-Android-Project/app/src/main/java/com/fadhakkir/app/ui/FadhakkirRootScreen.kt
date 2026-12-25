package com.fadhakkir.app.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.fadhakkir.app.data.UserSettings
import com.fadhakkir.app.domain.PrayerOffsets
import com.fadhakkir.app.ui.screens.*

private enum class AppTab(val label: String, val icon: ImageVector) {
    HOME("الرئيسية", Icons.Rounded.Home),
    ADHKAR("الأذكار", Icons.Rounded.MenuBook),
    PRAYERS("المواقيت", Icons.Rounded.Schedule),
    CUSTOM("مخصص", Icons.Rounded.NotificationsActive),
    SETTINGS("الإعدادات", Icons.Rounded.Tune)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FadhakkirRootScreen(
    settings: UserSettings,
    onDarkModeChange: (Int) -> Unit,
    onHijriOffsetChange: (Int) -> Unit,
    onGeneralReminderChange: (Boolean, Int) -> Unit,
    onSaveCustomReminder: (Boolean, String, Int, String) -> Unit,
    onCitySelected: (String, Double, Double, String) -> Unit,
    onOffsetsChanged: (PrayerOffsets) -> Unit
) {
    var currentTab by remember { mutableStateOf(AppTab.HOME) }
    var adhkarInitialTab by remember { mutableIntStateOf(0) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = if (currentTab == AppTab.HOME) "فَذَكِّر" else currentTab.label,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 4.dp
            ) {
                AppTab.entries.forEach { tab ->
                    NavigationBarItem(
                        selected = currentTab == tab,
                        onClick = { currentTab = tab },
                        icon = { Icon(tab.icon, contentDescription = tab.label) },
                        label = { Text(tab.label, style = MaterialTheme.typography.labelSmall) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            when (currentTab) {
                AppTab.HOME -> HomeScreen(
                    settings = settings,
                    onOpenMorningAdhkar = { adhkarInitialTab = 0; currentTab = AppTab.ADHKAR },
                    onOpenEveningAdhkar = { adhkarInitialTab = 1; currentTab = AppTab.ADHKAR },
                    onOpenPrayers = { currentTab = AppTab.PRAYERS },
                    onOpenCustom = { currentTab = AppTab.CUSTOM },
                    onOpenSettings = { currentTab = AppTab.SETTINGS }
                )
                AppTab.ADHKAR -> AdhkarScreen(initialTab = adhkarInitialTab)
                AppTab.PRAYERS -> PrayerTimesScreen(
                    settings = settings,
                    onCitySelected = onCitySelected,
                    onOffsetsChanged = onOffsetsChanged
                )
                AppTab.CUSTOM -> CustomDhikrScreen(
                    settings = settings,
                    onSaveCustom = onSaveCustomReminder
                )
                AppTab.SETTINGS -> SettingsScreen(
                    settings = settings,
                    onDarkModeChange = onDarkModeChange,
                    onHijriOffsetChange = onHijriOffsetChange,
                    onGeneralReminderChange = onGeneralReminderChange
                )
            }
        }
    }
}
