package com.example.imc_2.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalDining
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.TipsAndUpdates
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LocalDining
import androidx.compose.material.icons.outlined.MonitorWeight
import androidx.compose.material.icons.outlined.RestaurantMenu
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.TipsAndUpdates
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.imc_2.ui.screens.*
import com.example.imc_2.ui.theme.Radius
import com.example.imc_2.ui.theme.Spacing
import com.example.imc_2.ui.theme.VitaColors
import kotlinx.coroutines.launch

enum class Dest(
    val route: String,
    val label: String,
    val iconFilled: ImageVector,
    val iconOutlined: ImageVector,
    val color: Color,
    val headerColor: Color,
    val headerTitle: String,
) {
    Home(
        "home", "Inicio",
        Icons.Filled.Home, Icons.Outlined.Home,
        VitaColors.Primary, VitaColors.PrimaryDark, "VitaHealth"
    ),
    Bmi(
        "bmi", "Calculadora IMC",
        Icons.Filled.MonitorWeight, Icons.Outlined.MonitorWeight,
        VitaColors.Success, VitaColors.Primary, "Calculadora IMC"
    ),
    Exercises(
        "exercises", "Ejercicio",
        Icons.Filled.FitnessCenter, Icons.Outlined.FitnessCenter,
        VitaColors.Info, VitaColors.Info, "Ejercicios"
    ),
    Meals(
        "meals", "Recetas Saludables",
        Icons.Filled.RestaurantMenu, Icons.Outlined.RestaurantMenu,
        VitaColors.Secondary, VitaColors.Secondary, "Recetas Saludables"
    ),
    FoodSearch(
        "foodsearch", "Buscar Alimentos",
        Icons.Filled.Search, Icons.Outlined.Search,
        VitaColors.Warning, VitaColors.Warning, "Buscar Alimentos"
    ),
    Tips(
        "tips", "Consejos de Salud",
        Icons.Filled.TipsAndUpdates, Icons.Outlined.TipsAndUpdates,
        VitaColors.PurpleAccent, VitaColors.Purple, "Consejos de Salud"
    ),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainNav() {
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route
    val currentDest = Dest.entries.firstOrNull { it.route == currentRoute } ?: Dest.Home

    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            DrawerContent(
                current = currentDest,
                onSelect = { dest ->
                    scope.launch { drawerState.close() }
                    navigateTo(navController, dest)
                }
            )
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        if (currentDest == Dest.Home) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Filled.Favorite,
                                    null,
                                    tint = VitaColors.PrimaryLight,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    currentDest.headerTitle,
                                    fontWeight = FontWeight.SemiBold,
                                    color = VitaColors.TextInverse,
                                )
                            }
                        } else {
                            Text(
                                currentDest.headerTitle,
                                fontWeight = FontWeight.SemiBold,
                                color = VitaColors.TextInverse,
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Filled.Menu, "Menú", tint = VitaColors.TextInverse)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = currentDest.headerColor,
                        titleContentColor = VitaColors.TextInverse,
                        navigationIconContentColor = VitaColors.TextInverse,
                    )
                )
            },
            containerColor = VitaColors.Background,
        ) { padding ->
            NavHost(
                navController = navController,
                startDestination = Dest.Home.route,
                modifier = Modifier.padding(padding)
            ) {
                composable(Dest.Home.route) {
                    HomeScreen { dest -> navigateTo(navController, dest) }
                }
                composable(Dest.Bmi.route) { BmiScreen() }
                composable(Dest.Exercises.route) { ExercisesScreen() }
                composable(Dest.Meals.route) { MealsScreen() }
                composable(Dest.FoodSearch.route) { FoodSearchScreen() }
                composable(Dest.Tips.route) { TipsScreen() }
            }
        }
    }
}

private fun navigateTo(navController: NavHostController, dest: Dest) {
    navController.navigate(dest.route) {
        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

@Composable
private fun DrawerContent(current: Dest, onSelect: (Dest) -> Unit) {
    ModalDrawerSheet(
        drawerContainerColor = VitaColors.Surface,
        drawerShape = RoundedCornerShape(topEnd = 0.dp, bottomEnd = 0.dp),
        modifier = Modifier.width(280.dp),
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            // Header
            Column(
                Modifier
                    .fillMaxWidth()
                    .background(VitaColors.PrimaryDark)
                    .padding(top = Spacing.xl + Spacing.md, bottom = Spacing.lg)
                    .padding(horizontal = Spacing.lg),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(VitaColors.PrimaryLight),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        Icons.Filled.Favorite,
                        null,
                        tint = VitaColors.TextInverse,
                        modifier = Modifier.size(32.dp),
                    )
                }
                Spacer(Modifier.height(Spacing.sm))
                Text(
                    "VitaHealth",
                    color = VitaColors.TextInverse,
                    style = MaterialTheme.typography.headlineMedium.copy(letterSpacing = 1.sp),
                )
                Text(
                    "Tu compañero de bienestar",
                    color = Color.White.copy(alpha = 0.7f),
                    style = MaterialTheme.typography.labelMedium,
                )
            }

            Spacer(Modifier.height(Spacing.sm))

            // Menu items
            Dest.entries.forEach { dest ->
                DrawerItem(dest, selected = dest == current) { onSelect(dest) }
            }

            Spacer(Modifier.height(Spacing.md))
        }
    }
}

@Composable
private fun DrawerItem(dest: Dest, selected: Boolean, onClick: () -> Unit) {
    Box(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = Spacing.sm, vertical = 2.dp)
            .clip(RoundedCornerShape(Radius.md))
            .background(
                if (selected) VitaColors.Primary.copy(alpha = 0.08f) else Color.Transparent
            )
            .clickable(onClick = onClick)
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = Spacing.md, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        if (selected) VitaColors.Primary else VitaColors.Background
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    if (selected) dest.iconFilled else dest.iconOutlined,
                    null,
                    tint = if (selected) VitaColors.TextInverse else VitaColors.TextSecondary,
                    modifier = Modifier.size(22.dp),
                )
            }
            Spacer(Modifier.width(Spacing.md))
            Text(
                dest.label,
                color = if (selected) VitaColors.Primary else VitaColors.TextPrimary,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.weight(1f),
            )
            if (selected) {
                Box(
                    Modifier
                        .width(4.dp)
                        .height(24.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(VitaColors.Primary),
                )
            }
        }
    }
}
