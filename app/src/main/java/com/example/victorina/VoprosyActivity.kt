package com.example.victorina

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.victorina.ui.theme.VictorinaTheme
import kotlinx.coroutines.launch

class VoprosyActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val imya = intent.getStringExtra("imya") ?: ""
        val nomerTemy = intent.getIntExtra("tema", 0)
        setContent {
            VictorinaTheme {
                EkranVoprosov(imya, nomerTemy)
            }
        }
    }
}

@Composable
fun EkranVoprosov(imya: String, nomerTemy: Int) {
    val ekran = LocalContext.current as Activity
    val tema = temy[nomerTemy]
    var nomerVoprosa by remember { mutableStateOf(0) }
    var vybranniyOtvet by remember { mutableStateOf(-1) }
    var pravilnie by remember { mutableStateOf(0) }
    var pokazatOkno by remember { mutableStateOf(false) }
    val soobshenie = remember { SnackbarHostState() }
    val korutina = rememberCoroutineScope()
    val vopros = tema.voprosy[nomerVoprosa]

    BackHandler {
        pokazatOkno = true
    }

    Scaffold(
        snackbarHost = { SnackbarHost(soobshenie) }
    ) { otstup ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(otstup)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Text(tema.nazvanie, fontSize = 28.sp)
            Text("Вопрос ${nomerVoprosa + 1} из ${tema.voprosy.size}")
            Text(vopros.tekst, fontSize = 20.sp)

            for (i in vopros.otvety.indices) {
                PunktOtveta(
                    tekst = vopros.otvety[i],
                    vybran = vybranniyOtvet == i,
                    nazhatie = { vybranniyOtvet = i }
                )
            }

            Button(
                onClick = {
                    if (vybranniyOtvet == -1) {
                        korutina.launch {
                            soobshenie.showSnackbar("Выберите ответ")
                        }
                    } else {
                        if (vybranniyOtvet == vopros.pravilniyOtvet) {
                            pravilnie = pravilnie + 1
                        }
                        if (nomerVoprosa < tema.voprosy.size - 1) {
                            nomerVoprosa = nomerVoprosa + 1
                            vybranniyOtvet = -1
                        } else {
                            val perehod = Intent(ekran, ItogActivity::class.java)
                            perehod.putExtra("imya", imya)
                            perehod.putExtra("tema", nomerTemy)
                            perehod.putExtra("pravilnie", pravilnie)
                            ekran.startActivity(perehod)
                            ekran.finish()
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                if (nomerVoprosa < tema.voprosy.size - 1) {
                    Text("Следующий вопрос")
                } else {
                    Text("Завершить тест")
                }
            }

            OutlinedButton(
                onClick = { pokazatOkno = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Выйти")
            }
        }
    }

    if (pokazatOkno) {
        AlertDialog(
            onDismissRequest = { pokazatOkno = false },
            title = { Text("Выход") },
            text = { Text("Вы точно хотите выйти? Результат не сохранится.") },
            confirmButton = {
                TextButton(onClick = { ekran.finish() }) {
                    Text("Да")
                }
            },
            dismissButton = {
                TextButton(onClick = { pokazatOkno = false }) {
                    Text("Нет")
                }
            }
        )
    }
}

@Composable
fun PunktOtveta(tekst: String, vybran: Boolean, nazhatie: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        RadioButton(selected = vybran, onClick = nazhatie)
        Text(tekst)
    }
}