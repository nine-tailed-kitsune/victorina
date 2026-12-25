package com.example.victorina

import android.R.attr.enabled
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.runtime.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.victorina.ui.theme.VictorinaTheme
import java.nio.file.WatchEvent
import kotlin.coroutines.coroutineContext
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            VictorinaTheme {
                GlavniyEkran()
            }
        }
    }
}

@Composable
fun GlavniyEkran() {
    val kontekst = LocalContext.current
    var imya by remember { mutableStateOf("") }
    var vybrannayaTema by remember { mutableStateOf(0) }
    val soobshenie = remember { SnackbarHostState() }
    val korutina = rememberCoroutineScope()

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
            Text("Тесты", fontSize = 28.sp)
            Text("Выбери тему и проверь свои знания")
            OutlinedTextField(
                value = imya,
                onValueChange = { imya = it.filter { !it.isDigit() } },
                label = { Text("Ваше имя") },
                modifier = Modifier.fillMaxWidth()
            )

            for (i in temy.indices) {
                PunktTemy(
                    tema = temy[i],
                    vybran = vybrannayaTema == i,
                    nazhatie = { vybrannayaTema = i }
                )
            }

            Button(
                onClick = {
                    if (imya.isBlank()) {
                        korutina.launch {
                            soobshenie.showSnackbar("Введите имя")
                        }
                    } else {
                        val perehod = Intent(kontekst, VoprosyActivity::class.java)
                        perehod.putExtra("imya", imya)
                        perehod.putExtra("tema", vybrannayaTema)
                        kontekst.startActivity(perehod)
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Начать тест")
            }
        }
    }
}

@Composable
fun PunktTemy(tema: Tema, vybran: Boolean, nazhatie: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(vertical = 8.dp)
    ) {
        RadioButton(selected = vybran, onClick = nazhatie)
        Column {
            Text(tema.nazvanie, fontSize = 20.sp)
            Text(tema.opisanie)
        }
    }
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    VictorinaTheme {
        GlavniyEkran()
    }
}