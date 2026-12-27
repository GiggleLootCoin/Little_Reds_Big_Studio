package com.littleredbigstudio

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.littleredbigstudio.model.StudioTab
import com.littleredbigstudio.ui.StudioViewModel
import com.littleredbigstudio.ui.artists.ArtistsScreen
import com.littleredbigstudio.ui.artists.PublicStationScreen
import com.littleredbigstudio.ui.auth.AuthScreen
import com.littleredbigstudio.ui.components.AnimatedCrimsonBackground
import com.littleredbigstudio.ui.components.StudioLogoImage
import com.littleredbigstudio.ui.create.CreateScreen
import com.littleredbigstudio.ui.home.HomeScreen
import com.littleredbigstudio.ui.mix.MixScreen
import com.littleredbigstudio.ui.theme.CrimsonBackground
import com.littleredbigstudio.ui.theme.CrimsonBorder
import com.littleredbigstudio.ui.theme.CrimsonPrimary
import com.littleredbigstudio.ui.theme.CrimsonSecondary
import com.littleredbigstudio.ui.theme.LittleRedsBigStudioTheme
import com.littleredbigstudio.ui.video.VideoScreen
import kotlinx.coroutines.delay
import kotlinx.serialization.Serializable

@Serializable
object StudioHomeRoute

@Serializable
object AuthRoute

@Serializable
data class StationRoute(val handle: String)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LittleRedsBigStudioTheme {
                StudioApp()
            }
        }
    }
}

private data class TabMeta(
    val tab: StudioTab,
    val icon: ImageVector,
    val labelRes: Int,
)

private val STUDIO_TABS = listOf(
    TabMeta(StudioTab.HOME, Icons.Filled.Explore, R.string.tab_home),
    TabMeta(StudioTab.CREATE, Icons.Filled.Mic, R.string.tab_create),
    TabMeta(StudioTab.MIX, Icons.Filled.Tune, R.string.tab_mix),
    TabMeta(StudioTab.VIDEO, Icons.Filled.Movie, R.string.tab_video),
    TabMeta(StudioTab.ARTISTS, Icons.Filled.Group, R.string.tab_artists),
)

@Composable
private fun StudioApp(viewModel: StudioViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    var showSplash by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        delay(650)
        showSplash = false
    }

    Box(modifier = Modifier.fillMaxSize()) {
        AnimatedCrimsonBackground()

        NavHost(
            navController = navController,
            startDestination = StudioHomeRoute,
            modifier = Modifier.fillMaxSize(),
        ) {
            composable<StudioHomeRoute> {
                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val useRail = maxWidth >= 720.dp

                    Scaffold(
                        containerColor = Color.Transparent,
                        contentWindowInsets = WindowInsets.safeDrawing,
                        topBar = {
                            Surface(
                                color = CrimsonBackground.copy(alpha = 0.84f),
                                border = BorderStroke(0.5.dp, CrimsonBorder),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .windowInsetsPadding(WindowInsets(0, 0, 0, 0))
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    StudioLogoImage(
                                        compact = true,
                                        modifier = Modifier
                                            .clickable { viewModel.selectTab(StudioTab.HOME) }
                                            .testTag("header_logo_button"),
                                    )
                                    Surface(
                                        shape = CircleShape,
                                        color = CrimsonPrimary.copy(alpha = 0.14f),
                                        border = BorderStroke(1.dp, CrimsonPrimary.copy(alpha = 0.35f)),
                                    ) {
                                        Text(
                                            text = stringResource(R.string.buddy_online).uppercase(),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = CrimsonPrimary,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        )
                                    }
                                }
                            }
                        },
                        bottomBar = {
                            if (!useRail) {
                                NavigationBar(
                                    containerColor = CrimsonBackground.copy(alpha = 0.94f),
                                    contentColor = MaterialTheme.colorScheme.onSurface,
                                ) {
                                    STUDIO_TABS.forEach { meta ->
                                        val selected = uiState.activeTab == meta.tab
                                        NavigationBarItem(
                                            selected = selected,
                                            onClick = { viewModel.selectTab(meta.tab) },
                                            icon = {
                                                Icon(
                                                    imageVector = meta.icon,
                                                    contentDescription = stringResource(meta.labelRes),
                                                )
                                            },
                                            label = {
                                                Text(
                                                    text = stringResource(meta.labelRes),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    maxLines = 1,
                                                )
                                            },
                                            colors = NavigationBarItemDefaults.colors(
                                                selectedIconColor = CrimsonPrimary,
                                                selectedTextColor = CrimsonPrimary,
                                                indicatorColor = CrimsonPrimary.copy(alpha = 0.18f),
                                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                            ),
                                            modifier = Modifier.testTag("nav_tab_${meta.tab.name.lowercase()}"),
                                        )
                                    }
                                }
                            }
                        },
                    ) { innerPadding ->
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding),
                        ) {
                            if (useRail) {
                                NavigationRail(
                                    containerColor = CrimsonBackground.copy(alpha = 0.92f),
                                ) {
                                    Spacer(Modifier.height(12.dp))
                                    STUDIO_TABS.forEach { meta ->
                                        val selected = uiState.activeTab == meta.tab
                                        NavigationRailItem(
                                            selected = selected,
                                            onClick = { viewModel.selectTab(meta.tab) },
                                            icon = {
                                                Icon(
                                                    imageVector = meta.icon,
                                                    contentDescription = stringResource(meta.labelRes),
                                                )
                                            },
                                            label = { Text(stringResource(meta.labelRes), style = MaterialTheme.typography.labelSmall) },
                                            colors = NavigationRailItemDefaults.colors(
                                                selectedIconColor = CrimsonPrimary,
                                                selectedTextColor = CrimsonPrimary,
                                                indicatorColor = CrimsonPrimary.copy(alpha = 0.18f),
                                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                            ),
                                        )
                                    }
                                }
                            }

                            when (uiState.activeTab) {
                                StudioTab.HOME -> HomeScreen(
                                    uiState = uiState,
                                    viewModel = viewModel,
                                    onOpenAuth = { navController.navigate(AuthRoute) },
                                    modifier = Modifier.weight(1f),
                                )
                                StudioTab.CREATE -> CreateScreen(
                                    uiState = uiState,
                                    viewModel = viewModel,
                                    modifier = Modifier.weight(1f),
                                )
                                StudioTab.MIX -> MixScreen(
                                    uiState = uiState,
                                    viewModel = viewModel,
                                    modifier = Modifier.weight(1f),
                                )
                                StudioTab.VIDEO -> VideoScreen(
                                    uiState = uiState,
                                    viewModel = viewModel,
                                    modifier = Modifier.weight(1f),
                                )
                                StudioTab.ARTISTS -> ArtistsScreen(
                                    uiState = uiState,
                                    viewModel = viewModel,
                                    onOpenAuth = { navController.navigate(AuthRoute) },
                                    onOpenStation = { handle -> navController.navigate(StationRoute(handle)) },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }
                }
            }

            composable<AuthRoute> {
                AuthScreen(
                    uiState = uiState,
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() },
                    modifier = Modifier
                        .fillMaxSize()
                        .windowInsetsPadding(WindowInsets.safeDrawing),
                )
            }

            composable<StationRoute> { backStackEntry ->
                val route = backStackEntry.toRoute<StationRoute>()
                PublicStationScreen(
                    handle = route.handle,
                    uiState = uiState,
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() },
                    modifier = Modifier
                        .fillMaxSize()
                        .windowInsetsPadding(WindowInsets.safeDrawing),
                )
            }
        }

        // Brief branded splash matching src/routes/index.tsx loading screen
        AnimatedVisibility(
            visible = showSplash,
            exit = fadeOut(),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(CrimsonBackground),
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(18.dp),
                ) {
                    StudioLogoImage(compact = false)
                    LinearProgressIndicator(
                        color = CrimsonPrimary,
                        trackColor = CrimsonSecondary,
                        modifier = Modifier
                            .width(180.dp)
                            .height(4.dp),
                    )
                    Text(
                        text = stringResource(R.string.edition_label).uppercase(),
                        style = MaterialTheme.typography.labelMedium,
                        color = CrimsonPrimary,
                    )
                }
            }
        }
    }
}
