package com.phoenix.typ_rgr.main

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.phoenix.typ_rgr.main.screen.AuthorScreen
import com.phoenix.typ_rgr.main.screen.HelpScreen
import com.phoenix.typ_rgr.main.screen.TopicScreen
import com.phoenix.typ_rgr.presentation.ui.CalculationScreen

private enum class MainTab(val title: String) {
    CALCULATIONS("Расчёты"),
    AUTHOR("Автор"),
    TOPIC("Тема"),
    HELP("Справка"),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen() {
    var selectedTab by rememberSaveable { mutableStateOf(MainTab.CALCULATIONS) }

    Scaffold(
        bottomBar = {
            NavigationBar {
                MainTab.entries.forEach { tab ->
                    NavigationBarItem(
                        selected = selectedTab == tab,
                        onClick = { selectedTab = tab },
                        icon = {
                            Icon(
                                imageVector = when (tab) {
                                    MainTab.CALCULATIONS -> Icons.Default.Calculate
                                    MainTab.AUTHOR -> Icons.Default.Person
                                    MainTab.TOPIC -> Icons.Default.Info
                                    MainTab.HELP -> Icons.Default.HelpOutline
                                },
                                contentDescription = tab.title,
                            )
                        },
                        label = { Text(tab.title) },
                    )
                }
            }
        },
    ) { padding ->
        when (selectedTab) {
            MainTab.CALCULATIONS -> CalculationScreen(contentPadding = padding)
            MainTab.AUTHOR -> AuthorScreen(contentPadding = padding)
            MainTab.TOPIC -> TopicScreen(contentPadding = padding)
            MainTab.HELP -> HelpScreen(contentPadding = padding)
        }
    }
}
