package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.screens.CombatScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.DeckbuilderScreen
import com.example.ui.screens.DungeonMapScreen
import com.example.ui.screens.EquipmentScreen
import com.example.ui.screens.HeroSelectScreen
import com.example.ui.screens.LeaderboardScreen
import com.example.ui.screens.MerchantShopScreen
import com.example.ui.screens.MysteryEventScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SanctuaryScreen
import com.example.ui.theme.ElegantDarkBackground
import com.example.ui.theme.InfiniteHeroesTheme
import com.example.ui.viewmodel.GameUiScreen
import com.example.ui.viewmodel.GameViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            InfiniteHeroesTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = ElegantDarkBackground,
                    contentWindowInsets = WindowInsets.safeDrawing
                ) { innerPadding ->
                    Box(modifier = Modifier.padding(innerPadding)) {
                        InfiniteHeroesApp()
                    }
                }
            }
        }
    }
}

@Composable
fun InfiniteHeroesApp(viewModel: GameViewModel = viewModel()) {
    val currentScreen by viewModel.currentScreen.collectAsState()
    val toastMessage by viewModel.toastMessage.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(toastMessage) {
        toastMessage?.let { msg ->
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            viewModel.clearToast()
        }
    }

    when (currentScreen) {
        GameUiScreen.HeroSelect -> HeroSelectScreen(viewModel = viewModel)
        GameUiScreen.Dashboard -> DashboardScreen(viewModel = viewModel)
        GameUiScreen.Profile -> ProfileScreen(viewModel = viewModel)
        GameUiScreen.DungeonMap -> DungeonMapScreen(viewModel = viewModel)
        GameUiScreen.Combat -> CombatScreen(viewModel = viewModel)
        GameUiScreen.MerchantShop -> MerchantShopScreen(viewModel = viewModel)
        GameUiScreen.Sanctuary -> SanctuaryScreen(viewModel = viewModel)
        GameUiScreen.MysteryEvent -> MysteryEventScreen(viewModel = viewModel)
        GameUiScreen.Deckbuilder -> DeckbuilderScreen(viewModel = viewModel)
        GameUiScreen.Equipment -> EquipmentScreen(viewModel = viewModel)
        GameUiScreen.Leaderboard -> LeaderboardScreen(viewModel = viewModel)
    }
}
