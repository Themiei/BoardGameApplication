package com.nyp.scaffoldingapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.annotation.DrawableRes
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.navigation.compose.rememberNavController
import com.nyp.scaffoldingapp.ui.pages.*
import com.nyp.scaffoldingapp.ui.theme.ScaffoldingTheme
import com.nyp.scaffoldingapp.data.model.accounts.ThemeSetting
import com.nyp.scaffoldingapp.ui.pages.accounts.AccountScreen
import com.nyp.scaffoldingapp.ui.pages.market.MarketNavHost
import com.nyp.scaffoldingapp.ui.pages.overview.OverviewGamesScreen

import com.nyp.scaffoldingapp.ui.pages.collections.CollectionsNavHost

/**
 * The four bottom tabs. An enum keeps the list in one place — add a tab here
 * and the navigation bar updates itself.
 */
enum class Tab(val label: String, @DrawableRes val icon: Int) {
    OVERVIEW("Overview", R.drawable.ic_home),
    MARKET("Market", R.drawable.ic_email),
    ACCOUNTS("Accounts", R.drawable.ic_list),
    COLLECTIONS("Collections", R.drawable.ic_star)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {

            val repo = (application as BoardGameApp).accountRepository
            val theme by repo.currentTheme.collectAsState(initial = ThemeSetting.SYSTEM)

            val darkTheme = when (theme) {
                ThemeSetting.LIGHT  -> false
                ThemeSetting.DARK   -> true
                ThemeSetting.SYSTEM -> isSystemInDarkTheme()
            }

            ScaffoldingTheme(darkTheme = darkTheme) {
                AppScaffold()
            }
        }
    }
}

@Composable
fun AppScaffold() {
    // rememberSaveable, not remember: the selected tab must survive a rotation.
    var selectedTab by rememberSaveable { mutableStateOf(Tab.OVERVIEW) }
    val collectionsNav = rememberNavController()
    val marketNav = rememberNavController()

    BackHandler(enabled = selectedTab != Tab.OVERVIEW)
    {
        selectedTab = Tab.OVERVIEW
    }

    Scaffold(
        bottomBar = {
            NavigationBar {
                Tab.entries.forEach { tab ->
                    NavigationBarItem(
                        selected = selectedTab == tab,
                        onClick = { selectedTab = tab },
                        icon = {
                            // Icon() tints the image with the theme colour,
                            // which is what gives you selected / unselected
                            // states for free. Use Image() instead if you
                            // want the picture's own colours.
                            Icon(
                                painter = painterResource(tab.icon),
                                contentDescription = tab.label
                            )
                        },
                        label = { Text(tab.label) }
                    )
                }
            }
        }
    ) { padding ->
        // Use the padding Scaffold gives you, or your content hides behind
        // the navigation bar.
        Box(Modifier.padding(padding).fillMaxSize()) {
            when (selectedTab) {
                Tab.OVERVIEW -> OverviewGamesScreen()
                Tab.MARKET -> MarketNavHost(marketNav)
                Tab.ACCOUNTS -> AccountScreen()
                Tab.COLLECTIONS -> CollectionsNavHost(collectionsNav)
            }
        }
    }
}
