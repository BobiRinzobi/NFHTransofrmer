package com.phoenix.typ_rgr.main.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun HelpScreen(contentPadding: PaddingValues) {
    Column(
        modifier = Modifier.fillMaxSize().padding(contentPadding).verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Справка", style = MaterialTheme.typography.headlineSmall)
        Card {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Формат ввода", style = MaterialTheme.typography.titleMedium)
                Text("Нетерминалы и терминалы вводятся через запятую. В каждой строке задаётся одно правило. Альтернативы разделяются символом |")
                Text("Пример:\nS -> A B | a\nA -> a A | a\nB -> b B | b", style = MaterialTheme.typography.bodyMedium)
                Text("Для пустой цепочки используйте ε. Во входной грамматике допускаются только канонические КС-грамматики: без цепных правил, бесплодных и недостижимых нетерминалов; пустое правило допускается только для начального символа")
            }
        }

    }
}
