package com.example.chordgenerator

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.chordgenerator.chord.ChordGenerator
import com.example.chordgenerator.chord.ChordViewModel
import com.example.chordgenerator.logger.AndroidLogger

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val logger = AndroidLogger()
        val generator = ChordGenerator()
        val viewModel = ChordViewModel(generator = generator, logger = logger)

        setContent {
            ChordScreen(viewModel = viewModel)
        }
    }
}

@Composable
private fun ChordScreen(
    viewModel: ChordViewModel,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsState()

    Column(
        modifier = modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        OptionCheckbox(
            label = "Allow suspensions",
            checked = uiState.allowSuspensions,
            onCheckedChange = viewModel::setAllowSuspensions,
        )
        OptionCheckbox(
            label = "Allow extensions",
            checked = uiState.allowExtensions,
            onCheckedChange = viewModel::setAllowExtensions,
        )
        OptionCheckbox(
            label = "Allow add tones",
            checked = uiState.allowAddTones,
            onCheckedChange = viewModel::setAllowAddTones,
        )

        Button(onClick = viewModel::generateChord) {
            Text("Generate Chord")
        }

        val error = uiState.errorMessage
        if (error != null) {
            Text("Error: $error")
        } else {
            Text("Chord: ${uiState.chord ?: "None"}")
        }
    }
}

@Composable
private fun OptionCheckbox(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Checkbox(
            checked = checked,
            onCheckedChange = onCheckedChange,
        )
        Text(label)
    }
}
