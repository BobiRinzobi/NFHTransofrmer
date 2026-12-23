package com.phoenix.typ_rgr.main.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun TopicScreen(contentPadding: PaddingValues) {
    Column(
        modifier = Modifier.fillMaxSize().padding(contentPadding).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Тема 14", style = MaterialTheme.typography.headlineSmall)
        Card {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Написать программу, которая будет принимать на вход контекстно-свободную\n" +
                        "грамматику в каноническом виде (проверить корректность задания и при\n" +
                        "отрицательном результате выдать соответствующее сообщение) и приведёт её к\n" +
                        "нормальной форме Хомского. Программа должна проверить построенную\n" +
                        "грамматику (БНФ) на эквивалентность исходной: по обеим грамматикам\n" +
                        "сгенерировать множества всех цепочек в заданном пользователем диапазоне длин\n" +
                        "и проверить их на идентичность. Для подтверждения корректности выполняемых\n" +
                        "действий предусмотреть возможность корректировки любого из построенных\n" +
                        "множеств пользователем (изменение цепочки, добавление, удаление…). При\n" +
                        "обнаружении несовпадения должна выдаваться диагностика различий – где\n" +
                        "именно несовпадения и в чём они состоят.")
            }
        }
    }
}
