package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBars
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Mosque
import androidx.compose.material.icons.rounded.AccessTimeFilled
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Mosque
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.DaarutTazkiaViewModel
import com.example.ui.screens.CityPickerBottomSheet
import com.example.ui.screens.IbadahScreen
import com.example.ui.screens.InfoMasjidScreen
import com.example.ui.screens.JadwalSholatScreen
import com.example.ui.screens.PengumumanScreen
import com.example.ui.screens.PrayerSettingsBottomSheet
import com.example.ui.theme.DaarutTazkiaTheme

const val ROUTE_JADWAL = "jadwal_sholat"
const val ROUTE_PENGUMUMAN = "pengumuman"
const val ROUTE_IBADAH = "ibadah"
const val ROUTE_INFO = "info_masjid"

private data class NavTab(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val TopTabs = listOf(
    NavTab(
        route = ROUTE_JADWAL,
        labelRes = R.string.nav_jadwal,
        selectedIcon = Icons.Rounded.AccessTimeFilled,
        unselectedIcon = Icons.Outlined.AccessTime,
        testTag = "nav_tab_jadwal"
    ),
    NavTab(
        route = ROUTE_PENGUMUMAN,
        labelRes = R.string.nav_pengumuman,
        selectedIcon = Icons.Rounded.Campaign,
        unselectedIcon = Icons.Outlined.Campaign,
        testTag = "nav_tab_pengumuman"
    ),
    NavTab(
        route = ROUTE_IBADAH,
        labelRes = R.string.nav_ibadah,
        selectedIcon = Icons.Rounded.Explore,
        unselectedIcon = Icons.Outlined.Explore,
        testTag = "nav_tab_ibadah"
    ),
    NavTab(
        route = ROUTE_INFO,
        labelRes = R.string.nav_info,
        selectedIcon = Icons.Rounded.Mosque,
        unselectedIcon = Icons.Outlined.Mosque,
        testTag = "nav_tab_info"
    )
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DaarutTazkiaApp()
        }
    }
}

@Composable
fun DaarutTazkiaApp(viewModel: DaarutTazkiaViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    LaunchedEffect(uiState.snackbarMessage) {
        val msg = uiState.snackbarMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearMessage()
        }
    }

    fun navigateToTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    DaarutTazkiaTheme(themePreference = uiState.preferences.themePreference) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useNavigationRail = maxWidth >= 600.dp

            Scaffold(
                modifier = Modifier.fillMaxSize(),
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = if (useNavigationRail) WindowInsets.safeDrawing else WindowInsets.statusBars,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                bottomBar = {
                    if (!useNavigationRail) {
                        NavigationBar(
                            windowInsets = WindowInsets.navigationBars,
                            containerColor = MaterialTheme.colorScheme.surfaceContainer
                        ) {
                            TopTabs.forEach { tab ->
                                val selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true
                                val label = stringResource(id = tab.labelRes)
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateToTab(tab.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = label
                                        )
                                    },
                                    label = { Text(text = label, maxLines = 1) },
                                    modifier = Modifier.testTag(tab.testTag)
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useNavigationRail) {
                        NavigationRail(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                        ) {
                            TopTabs.forEach { tab ->
                                val selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true
                                val label = stringResource(id = tab.labelRes)
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { navigateToTab(tab.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = label
                                        )
                                    },
                                    label = { Text(text = label, maxLines = 1) },
                                    modifier = Modifier.testTag(tab.testTag)
                                )
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                        NavHost(
                            navController = navController,
                            startDestination = ROUTE_JADWAL
                        ) {
                            composable(ROUTE_JADWAL) {
                                JadwalSholatScreen(
                                    uiState = uiState,
                                    onOpenCityPicker = { viewModel.openCityPickerSheet(true) },
                                    onOpenSettings = { viewModel.openSettingsSheet(true) },
                                    onToggleReminder = viewModel::togglePrayerReminder,
                                    onOpenAnnouncement = { announcement ->
                                        viewModel.openAnnouncement(announcement)
                                        navigateToTab(ROUTE_PENGUMUMAN)
                                    },
                                    onNavigateToAnnouncements = {
                                        navigateToTab(ROUTE_PENGUMUMAN)
                                    }
                                )
                            }
                            composable(ROUTE_PENGUMUMAN) {
                                PengumumanScreen(
                                    uiState = uiState,
                                    onSelectCategory = viewModel::selectCategory,
                                    onSearchQueryChange = viewModel::updateSearchQuery,
                                    onToggleBookmarksOnly = viewModel::toggleBookmarksOnly,
                                    onOpenAnnouncement = viewModel::openAnnouncement,
                                    onDismissAnnouncement = viewModel::dismissAnnouncement,
                                    onToggleBookmark = viewModel::toggleBookmark
                                )
                            }
                            composable(ROUTE_IBADAH) {
                                IbadahScreen(
                                    uiState = uiState,
                                    onIncrementTasbih = viewModel::incrementTasbih,
                                    onResetTasbih = viewModel::resetTasbih,
                                    onSelectDzikir = viewModel::selectDzikir,
                                    onSelectTasbihTarget = viewModel::setTasbihTarget
                                )
                            }
                            composable(ROUTE_INFO) {
                                InfoMasjidScreen(
                                    uiState = uiState,
                                    onOpenSettings = { viewModel.openSettingsSheet(true) },
                                    onCopySuccess = viewModel::showMessage
                                )
                            }
                        }
                    }
                }
            }

            if (uiState.showCityPickerSheet) {
                CityPickerBottomSheet(
                    uiState = uiState,
                    onSelectCity = viewModel::selectCity,
                    onDetectingLocation = viewModel::setDetectingLocation,
                    onGpsResolved = viewModel::setGpsLocation,
                    onShowMessage = viewModel::showMessage,
                    onDismiss = { viewModel.openCityPickerSheet(false) }
                )
            }

            if (uiState.showSettingsSheet) {
                PrayerSettingsBottomSheet(
                    uiState = uiState,
                    onSelectMethod = viewModel::setCalculationMethod,
                    onToggleIhtiyat = viewModel::setIhtiyatEnabled,
                    onSelectTheme = viewModel::setThemePreference,
                    onDismiss = { viewModel.openSettingsSheet(false) }
                )
            }
        }
    }
}
