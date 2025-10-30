package com.example.pdfspeaker

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.pdfspeaker.navigation.PdfNav
import com.example.pdfspeaker.navigation.Detail
import com.example.pdfspeaker.navigation.Home
import com.example.pdfspeaker.navigation.Library
import com.example.pdfspeaker.navigation.Setting
import com.example.pdfspeaker.presentation.MainViewModel
import com.example.pdfspeaker.presentation.TTSViewModel
import com.example.pdfspeaker.presentation.detail.DetailScreen
import com.example.pdfspeaker.presentation.detail.DetailViewModel
import com.example.pdfspeaker.presentation.home.BottomSheetType
import com.example.pdfspeaker.presentation.home.HomeScreen
import com.example.pdfspeaker.presentation.home.bottomsheets.UploadImportSheet
import com.example.pdfspeaker.presentation.myLibrary.bottomSheet.OptionsBottomSheet
import com.example.pdfspeaker.ui.extension.toBitmap
import com.example.pdfspeaker.ui.theme.DarkYellow
import com.example.pdfspeaker.ui.theme.PdfSpeakerTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch


sealed class NavRoutes(val route: PdfNav, val icon: Int, val description: String) {
    object Home : NavRoutes(com.example.pdfspeaker.navigation.Home, R.drawable.home, "Home")
    object MyLibrary : NavRoutes(
        Library,
        R.drawable.ic_library,
        "My Library"
    )

    object Setting : NavRoutes(
        com.example.pdfspeaker.navigation.Setting,
        R.drawable.ic_setting,
        "Settings"
    )
}


@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {

            val navRoutes =
                remember { listOf(NavRoutes.Home, NavRoutes.MyLibrary, NavRoutes.Setting) }
            val navController = rememberNavController()

            val currentRoute = navController.currentBackStackEntryAsState().value?.destination
            var shouldShowBottomBar by remember() {
                mutableStateOf(false)
            }

            val interactionSource = remember { MutableInteractionSource() }

            val mainViewModel: MainViewModel = hiltViewModel()

            val currentBottomSheetType = mainViewModel.bottomSheetType.collectAsStateWithLifecycle()
            val sheetState = rememberModalBottomSheetState(
                skipPartiallyExpanded = true,
                confirmValueChange = {
                    it != SheetValue.PartiallyExpanded
                },
            )

            val scope = rememberCoroutineScope()
            BackHandler(sheetState.isVisible, onBack = {
                scope.launch {
                    sheetState.hide()
                }
            })

            PdfSpeakerTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    bottomBar = {
                        AnimatedVisibility(
                            visible = shouldShowBottomBar,
                            modifier = Modifier,
                            enter = slideInVertically(
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioNoBouncy,
                                    stiffness = Spring.StiffnessHigh,
                                ),
                                initialOffsetY = { 100 }
                            ),
                            exit = slideOutVertically(
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioLowBouncy,
                                    stiffness = Spring.StiffnessHigh,

                                    ),
                                targetOffsetY = { 100 }
                            ) + fadeOut(),
                            label = "BottomBar",
                        ) {
                            BottomAppBar(
                                modifier = Modifier.fillMaxWidth(),
                                containerColor = Color.White,
                                contentPadding = PaddingValues(0.dp),

                                ) {
                                navRoutes.forEachIndexed { index, route ->
                                    val selectedRoute =
                                        currentRoute?.hierarchy?.any { it.route == route.route::class.qualifiedName } == true

                                    NavigationBarItem(

                                        selected = selectedRoute,
                                        onClick = {
                                            if (!selectedRoute) {
                                                navController.navigate(route.route) {
                                                    launchSingleTop = true
                                                    restoreState = true
                                                }
                                            }
                                        },
                                        icon = {
                                            Icon(
                                                painter = painterResource(route.icon),
                                                contentDescription = route.description
                                            )
                                        },
                                        enabled = true,
                                        label = {
                                            Text(route.description)
                                        },

                                        alwaysShowLabel = true,
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedTextColor = Color.Black,
                                            unselectedTextColor = Color.LightGray,
                                            selectedIconColor = DarkYellow,
                                            unselectedIconColor = Color.LightGray
                                        ),
                                    )
                                }

                            }
                        }
                    },

                    floatingActionButton = {

                        if (currentRoute?.route == Library::class.qualifiedName) {
                            FloatingActionButton(
                                onClick = {
                                    mainViewModel.onChangeBottomSheetType(BottomSheetType.All)
                                },
                                containerColor = DarkYellow,
                                shape = CircleShape,
                                elevation = FloatingActionButtonDefaults.elevation(2.dp),
                                modifier = Modifier.size(60.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Add,
                                    contentDescription = "",
                                    tint = MaterialTheme.colorScheme.background,
                                    modifier = Modifier.size(30.dp)
                                )
                            }

                        }
                    },


                    ) { innerPadding ->

                    NavHost(
                        navController,
                        startDestination = Home,
                        modifier = Modifier.padding(innerPadding)
                    ) {

                        composable<Home> {
                            shouldShowBottomBar = true
                            val ttsViewModel: TTSViewModel = hiltViewModel()
                            HomeScreen(ttsViewModel, onChangeBottomSheetType = { bottomSheetType ->
                                mainViewModel.onChangeBottomSheetType(bottomSheetType)
                            })


                        }

                        composable<Library> {

                            shouldShowBottomBar = true

                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {

                                Text("Libraay")
                            }

                        }

                        composable<Detail> {
                            shouldShowBottomBar = false

                            val uri = it.toRoute<Detail>().uri.toUri()

                            val detailViewModel: DetailViewModel = hiltViewModel<DetailViewModel>()

                            val ttsViewModel: TTSViewModel = hiltViewModel<TTSViewModel>()

                            LaunchedEffect(uri) {
                                try {
                                    val bitmap =
                                        uri.toBitmap(navController.context.contentResolver, uri)

                                    bitmap?.let { bit -> detailViewModel.setImageBitmap(bit) }

                                } catch (e: Exception) {
                                    e.printStackTrace()
                                }
                            }

                            DetailScreen(
                                navController = navController,
                                detailViewModel = detailViewModel,
                                ttsViewModel = ttsViewModel
                            )
                        }
                        composable<Setting> {

                            shouldShowBottomBar = true

                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {

                                Text("Setting")
                            }
                        }
                    }

                    when (currentBottomSheetType.value) {
                        BottomSheetType.All -> {
                            OptionsBottomSheet(
                                sheetState = sheetState,
                                onDismiss = {
                                    scope.launch {
                                        mainViewModel.onChangeBottomSheetType(BottomSheetType.None)
                                        sheetState.hide()
                                    }
                                },
                                onChangeBottomSheetType = { bottomSheetType ->

                                    scope.launch {

                                        mainViewModel.onChangeBottomSheetType(bottomSheetType)
                                    }
                                }
                            )
                        }

                        BottomSheetType.InputPaste -> {

                        }

                        BottomSheetType.ScanDocument -> {

                        }

                        BottomSheetType.UploadImport -> {

                            UploadImportSheet(
                                sheetState = sheetState,
                                onDismiss = {
                                    scope.launch {
                                        mainViewModel.onChangeBottomSheetType(BottomSheetType.None)
                                        sheetState.hide()
                                    }
                                },
                                onUriSelected = { uri ->
                                    navController.navigate(Detail(uri = uri.toString()))

                                }
                            )
                        }

                        BottomSheetType.WebLink -> {

                        }

                        else -> {

                        }
                    }


                }
            }
        }
    }
}

