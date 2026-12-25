package com.winlator.star.ui.deck

import android.app.Application
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

/** URS: installs the game's components and creates the container without asking anything. */
@Composable
internal fun UrsAutoSetup(installing: Boolean, installProgress: Int, onDone: () -> Unit, onManual: () -> Unit) {
    val app = LocalContext.current.applicationContext as Application
    val fc = remember { FirstContainerSetup(app).apply { microphone = false } }
    val scope = rememberCoroutineScope()
    LocalView.current.keepScreenOn = true

    LaunchedEffect(installing) { if (!installing) fc.load(scope) }
    var driverPicked by remember { mutableStateOf(false) }
    val choosing = fc.loaded && fc.askDriver && !driverPicked
    LaunchedEffect(fc.loaded, driverPicked) {
        if (fc.loaded && fc.missingDriver == null && (!fc.askDriver || driverPicked)) fc.create(scope)
    }
    LaunchedEffect(fc.done) { if (fc.done) onDone() }

    val error = fc.loadError ?: fc.error ?: fc.missingDriver?.let { "driver GPU \"$it\" tidak ditemukan" }
    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            Modifier.fillMaxSize().padding(48.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = when {
                    error != null -> "Penyiapan gagal: $error"
                    installing -> "Memasang file sistem… $installProgress%"
                    fc.busy -> fc.status
                    choosing -> "Pilih driver GPU (${fc.gpuLabel ?: "GPU tidak dikenal"})"
                    else -> "Menyiapkan game…"
                },
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(20.dp))
            if (error == null && choosing) {
                fc.driver.options.forEach { choice ->
                    Button(onClick = { fc.driver.chosen = choice; driverPicked = true }) { Text(choice.label) }
                    Spacer(Modifier.height(8.dp))
                }
            } else if (error == null) {
                LinearProgressIndicator(
                    progress = { if (installing) installProgress / 100f else fc.fraction.coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth(),
                )
            } else {
                Button(onClick = {
                    when {
                        fc.missingDriver != null -> fc.reload(scope)
                        fc.loaded -> fc.create(scope)
                        else -> fc.load(scope)
                    }
                }) { Text("Coba lagi") }
                TextButton(onClick = onManual) { Text("Atur manual") }
            }
        }
    }
}
