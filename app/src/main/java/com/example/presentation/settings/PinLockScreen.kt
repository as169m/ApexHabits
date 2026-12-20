package com.example.presentation.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.ApexMonoStyle

@Composable
fun PinLockScreen(
    onVerifyPin: (String) -> Boolean
) {
    var entered by remember { mutableStateOf("") }
    var error by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Rounded.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(30.dp))
        }
        Spacer(Modifier.height(16.dp))
        Text(stringResource(R.string.pin_lock_title), style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(6.dp))
        Text(stringResource(R.string.pin_lock_subtitle), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(22.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            repeat(6) { idx ->
                val filled = idx < entered.length
                Box(
                    modifier = Modifier
                        .size(14.dp)
                        .clip(CircleShape)
                        .background(if (filled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline)
                )
            }
        }
        if (error) {
            Spacer(Modifier.height(10.dp))
            Text(stringResource(R.string.pin_incorrect), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }
        Spacer(Modifier.height(28.dp))
        val rows = listOf(listOf("1", "2", "3"), listOf("4", "5", "6"), listOf("7", "8", "9"), listOf("C", "0", "⌫"))
        rows.forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.padding(vertical = 6.dp)) {
                row.forEach { key ->
                    FilledTonalButton(
                        onClick = {
                            error = false
                            when (key) {
                                "C" -> entered = ""
                                "⌫" -> if (entered.isNotEmpty()) entered = entered.dropLast(1)
                                else -> if (entered.length < 6) entered += key
                            }
                        },
                        shape = CircleShape,
                        modifier = Modifier.size(68.dp)
                    ) {
                        if (key == "⌫") Icon(Icons.AutoMirrored.Rounded.Backspace, contentDescription = "Backspace")
                        else Text(key, style = ApexMonoStyle.copy(fontSize = 22.sp))
                    }
                }
            }
        }
        Spacer(Modifier.height(18.dp))
        Button(
            onClick = {
                if (onVerifyPin(entered)) {
                    error = false
                } else {
                    error = true
                    entered = ""
                }
            },
            enabled = entered.length >= 4,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.width(200.dp)
        ) {
            Text("Unlock")
        }
    }
}
