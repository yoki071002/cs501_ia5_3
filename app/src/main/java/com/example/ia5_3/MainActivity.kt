package com.example.ia5_3

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ia5_3.ui.theme.Ia5_3Theme

sealed class Routes(val route: String) {
    object Home : Routes("home")
    object Categories : Routes("categories")
    object List : Routes("list/{category}"){
        fun createRoute(category: String) = "list/$category"
    }
    object Detail : Routes("detail/{category}/{id}"){
        fun createRoute(category: String, id: Int) = "detail/$category/$id"
    }
}

data class Place(val id: Int, val name: String, val description: String)

class ExploreViewModel : ViewModel() {
    val data = mapOf(
        "Museums" to listOf(
            Place(1, "MFA", "Boston's world-class art museum"),
            Place(2, "MIT Museum", "Tech and science exhibits")
        ),
        "Theaters" to listOf(
            Place(1, "Emerson Colonial Theatre", "Oldest continually operating theater in Boston"),
            Place(2, "Citizens Opera House", "Originally a movie palace")
        ),
        "Restaurants" to listOf(
            Place(1, "Qiao Lin", "Traditional Chinese Hot Pot"),
            Place(2, "Futago", "Best udon around BU campus")
        ),
        "Landmarks" to listOf(
            Place(1, "Fenway Park", "Home of the Red Sox"),
            Place(2, "Freedom Trail", "Walk through historic Boston sites")
        )
    )
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Ia5_3Theme {
                ExploreBostonApp()
            }
        }
    }
}

@Composable
fun ExploreBostonApp() {
    val navController = rememberNavController()
    val vm: ExploreViewModel = viewModel()

    Scaffold(
        topBar = { TopBar(navController) }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Routes.Home.route,
            modifier = Modifier.padding(padding)
        ) {
            composable(Routes.Home.route) {
                HomeScreen(navController)
            }
            composable(Routes.Categories.route) {
                CategoryScreen(navController)
            }
            composable(
                Routes.List.route,
                arguments = listOf(navArgument("category") { type = NavType.StringType })
            ) { backStackEntry ->
                val category = backStackEntry.arguments?.getString("category") ?: ""
                ListScreen(navController, vm, category)
            }
            composable(
                Routes.Detail.route,
                arguments = listOf(
                    navArgument("category") { type = NavType.StringType },
                    navArgument("id") { type = NavType.IntType }
                )
            ) { backStackEntry ->
                val category = backStackEntry.arguments?.getString("category") ?: ""
                val id = backStackEntry.arguments?.getInt("id") ?: 0
                DetailScreen(navController, vm, category, id)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopBar(navController: NavController) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    TopAppBar(
        title = { Text("Explore Boston") },
        navigationIcon = {
            if (currentRoute != Routes.Home.route) {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
            }
        }
    )
}

@Composable
fun HomeScreen(navController: NavController) {
    BackHandler(enabled = false) {}
    Box(
        Modifier
            .fillMaxSize()
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Button(onClick = {
            navController.navigate(Routes.Categories.route)
        }) {
            Text("Let's Explore Boston!")
        }
    }
}

@Composable
fun CategoryScreen(navController: NavController) {
    val categories = listOf("Museums", "Theaters", "Restaurants", "Landmarks")
    LazyColumn(Modifier.padding(16.dp)) {
        items(categories) { cat ->
            Text(
                text = cat,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        navController.navigate(Routes.List.createRoute(cat))
                    }
                    .padding(12.dp),
                style = MaterialTheme.typography.titleMedium
            )
            HorizontalDivider(Modifier, DividerDefaults.Thickness, DividerDefaults.color)
        }
    }
}

@Composable
fun ListScreen(navController: NavController, vm: ExploreViewModel, category: String) {
    val list = vm.data[category] ?: emptyList()
    Column(Modifier.padding(16.dp)) {
        Text("All $category", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(8.dp))
        LazyColumn {
            items(list) { place ->
                Text(
                    place.name,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            navController.navigate(Routes.Detail.createRoute(category, place.id))
                        }
                        .padding(8.dp),
                    style = MaterialTheme.typography.bodyLarge
                )
                HorizontalDivider(Modifier, DividerDefaults.Thickness, DividerDefaults.color)
            }
        }
    }
}

@Composable
fun DetailScreen(navController: NavController, vm: ExploreViewModel, category: String, id: Int) {
    val place = vm.data[category]?.find { it.id == id }
    Column(
        Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (place != null) {
            Text(place.name, style = MaterialTheme.typography.headlineSmall)
            Spacer(Modifier.height(12.dp))
            Text(place.description, style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(24.dp))
            Button(onClick = {
                navController.navigate(Routes.Home.route) {
                    popUpTo(Routes.Home.route) { inclusive = true }
                }
            }) {
                Text("Back to Home")
            }
        }
    }
}