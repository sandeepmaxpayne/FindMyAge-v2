package com.sandeepmaxpayne.sandeep.findmyage

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmarks
import androidx.compose.material.icons.rounded.CompareArrows
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sandeepmaxpayne.sandeep.findmyage.ui.FindMyAgeViewModel
import com.sandeepmaxpayne.sandeep.findmyage.ui.screens.AgeScreen
import com.sandeepmaxpayne.sandeep.findmyage.ui.screens.CompareScreen
import com.sandeepmaxpayne.sandeep.findmyage.ui.screens.IdentityScreen
import com.sandeepmaxpayne.sandeep.findmyage.ui.screens.ProfilesScreen
import com.sandeepmaxpayne.sandeep.findmyage.ui.theme.FindMyAgeTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FindMyAgeTheme {
                FindMyAgeApp()
            }
        }
    }
}

private data class NavTab(val label: String, val icon: ImageVector)

@Composable
private fun FindMyAgeApp(viewModel: FindMyAgeViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }

    val tabs = remember {
        listOf(
            NavTab("Age", Icons.Rounded.Schedule),
            NavTab("Identity", Icons.Rounded.AutoAwesome),
            NavTab("Compare", Icons.Rounded.CompareArrows),
            NavTab("Profiles", Icons.Rounded.Bookmarks)
        )
    }

    LaunchedEffect(state.statusBanner) {
        state.statusBanner?.let { message ->
            snackbarHostState.showSnackbar(message)
            viewModel.dismissBanner()
        }
    }

    val shareAction = {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "My Birth Identity Summary")
            putExtra(Intent.EXTRA_TEXT, viewModel.buildShareSummary())
        }
        context.startActivity(Intent.createChooser(intent, "Share Birth Identity"))
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            NavigationBar {
                tabs.forEachIndexed { index, tab ->
                    NavigationBarItem(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        icon = { Icon(tab.icon, contentDescription = tab.label) },
                        label = { Text(tab.label) }
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Crossfade(targetState = selectedTab, label = "tab_crossfade") { tab ->
                when (tab) {
                    0 -> AgeScreen(
                        state = state,
                        onDateSelected = viewModel::updateBirthDate,
                        onTimeSelected = viewModel::updateBirthTime,
                        onNameChanged = viewModel::updateProfileName,
                        onPlaceSelected = viewModel::updateBirthPlace,
                        onClearPlace = viewModel::clearBirthPlace,
                        onSaveProfile = viewModel::saveCurrentProfile,
                        onShare = shareAction,
                        onOpenIdentity = { selectedTab = 1 }
                    )
                    1 -> IdentityScreen(
                        state = state,
                        onPlaceSelected = viewModel::updateBirthPlace,
                        onShare = shareAction
                    )
                    2 -> CompareScreen(
                        state = state,
                        onUpdateCompare = viewModel::updateCompareProfile
                    )
                    else -> ProfilesScreen(
                        state = state,
                        onSaveCurrent = viewModel::saveCurrentProfile,
                        onLoadProfile = { profile ->
                            viewModel.loadProfile(profile)
                            selectedTab = 0
                        },
                        onDeleteProfile = viewModel::deleteProfile
                    )
                }
            }
        }
    }
}
