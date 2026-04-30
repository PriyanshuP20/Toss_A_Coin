package com.littlebridge.tossacoin

import com.littlebridge.tossacoin.viewmodel.MainViewModel
import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import com.littlebridge.tossacoin.ui.components.AppDrawerContent
import com.littlebridge.tossacoin.ui.components.DrawerItem
import com.littlebridge.tossacoin.ui.theme.TossACoinTheme
import com.littlebridge.tossacoin.ui.HistoryScreen
import com.littlebridge.tossacoin.ui.MainViewModelFactory
import com.littlebridge.tossacoin.ui.TossScreen
import com.littlebridge.tossacoin.ui.settings.SettingsScreen
import com.littlebridge.tossacoin.ui.settings.SettingsViewModel
import com.littlebridge.tossacoin.ui.settings.SettingsViewModelFactory
import com.littlebridge.tossacoin.viewmodel.MainViewModel
import com.littlebridge.tossacoin.viewmodel.MainViewModel.Screen
import kotlinx.coroutines.launch
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.littlebridge.tossacoin.data.ThemeMode
import com.littlebridge.tossacoin.data.ThemePreferences
import com.littlebridge.tossacoin.ui.SettingsScreen

enum class Screen { HOME, SETTINGS }

class MainActivity : ComponentActivity() {

    val viewmodel: MainViewModel by viewModels{
        MainViewModelFactory(this)
    };
    private val settingsViewModel: SettingsViewModel by viewModels {
        SettingsViewModelFactory(this)
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val drawerItems = viewmodel.drawerItems

        enableEdgeToEdge()
        setContent {
            val settings by settingsViewModel.state.collectAsState()
            TossACoinTheme {
                val drawerState = rememberDrawerState(DrawerValue.Closed)
                val scope = rememberCoroutineScope()
                val isLandscape =
                    LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE

                val currentScreen = viewmodel.activeScreen.collectAsState()
                val activeDrawerItem = viewmodel.activeDrawerSelection.collectAsState()

                BackHandler() {
                    if(currentScreen.value != Screen.HOME) {
                        viewmodel.setCurrentScreen(Screen.HOME)
                        viewmodel.updateActiveDrawerSelection(MainViewModel.DrawerItems.HOME)
                    }
                    else finishAffinity()
                }
                ModalNavigationDrawer(
                    drawerState = drawerState,
                    scrimColor = Color.Black.copy(alpha = 0.5f),
                    drawerContent = {
                        ModalDrawerSheet(
                            drawerState = drawerState,
                            modifier = Modifier.fillMaxWidth(0.65f),
                            drawerShape = RoundedCornerShape(
                                topEnd = 20.dp,
                                bottomEnd = 20.dp
                            ),
                            drawerContainerColor = MaterialTheme.colorScheme.surface
                        ) {

                            AppDrawerContent(
                                items = drawerItems,
                                isLandscape = isLandscape,
                                selectedItemId = activeDrawerItem.value,
                                onItemClick = { item ->
                                    when(item.id){
                                        MainViewModel.DrawerItems.HOME -> {
                                            viewmodel.setCurrentScreen(Screen.HOME)
                                        }
                                        MainViewModel.DrawerItems.SETTINGS -> {
                                            viewmodel.setCurrentScreen(Screen.SETTINGS)
                                        }
                                        MainViewModel.DrawerItems.HISTORY -> {
                                            viewmodel.setCurrentScreen(Screen.HISTORY)
                                        }
                                    }
                                    if(item.isLive) {
                                        viewmodel.updateActiveDrawerSelection(item.id)
                                        scope.launch { drawerState.close() }
                                    }
                                }
                            )
                        }

                    }
                ) {
                    // Main screen content
                    Scaffold(modifier =
                        Modifier.fillMaxSize()
                    ) { innerPadding ->
                        when(currentScreen.value){
                            Screen.HOME -> {
                                TossScreen(
                                    innerPadding = innerPadding,
                                    isLandscape = isLandscape,
                                    viewmodel = viewmodel,
                                    drawerState = drawerState,
                                    settingState = settings
                                )
                            }
                            Screen.HISTORY -> {
                                HistoryScreen(
                                    innerPadding = innerPadding,
                                    viewmodel,
                                    drawerState = drawerState)
                            }
                            Screen.SETTINGS->{
                                SettingsScreen(
                                    viewModel = settingsViewModel,
                                    innerPadding = innerPadding,
                                    drawerState = drawerState
                                )
                            }
                        }

                    }
                }
            }
        }
    }
}



