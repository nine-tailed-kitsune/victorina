package com.example.victorina

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.victorina.ui.theme.VictorinaTheme

class ItogActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val imya = intent.getStringExtra("imya") ?: ""
        val nomerTemy = intent.getIntExtra("tema", 0)
        val pravilnie = intent.getIntExtra("pravilnie", 0)
        setContent {
            VictorinaTheme {
                EkranItoga(imya, nomerTemy, pravilnie)
            }
        }
    }
}

@Composable
fun EkranItoga(imya: String, nomerTemy: Int, pravilnie: Int) {
    val ekran = LocalContext.current as Activity
    val vsego = temy[nomerTemy].voprosy.size
    val nepravilnie = vsego - pravilnie
    val procent = pravilnie * 100 / vsego

    var ocenka = 2
    if (procent >= 50) ocenka = 3
    if (procent >= 70) ocenka = 4
    if (procent >= 90) ocenka = 5

    Scaffold { otstup ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(otstup)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Text("Результаты", fontSize = 28.sp)
            Text("$imya, тест завершен!", fontSize = 20.sp)
            Text("Тема: ${temy[nomerTemy].nazvanie}")
            Text("Правильных ответов: $pravilnie")
            Text("Неправильных ответов: $nepravilnie")
            Text("Процент правильных: $procent%")
            Text("Оценка: $ocenka", fontSize = 28.sp)

            Button(
                onClick = {
                    val perehod = Intent(ekran, VoprosyActivity::class.java)
                    perehod.putExtra("imya", imya)
                    perehod.putExtra("tema", nomerTemy)
                    ekran.startActivity(perehod)
                    ekran.finish()
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Пройти ещё раз")
            }

            OutlinedButton(
                onClick = { ekran.finish() },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("На главный экран")
            }
        }
    }
}