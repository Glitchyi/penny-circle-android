package com.spendingbuddy.app.ui

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarData
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
internal fun PennyToastHost(state: SnackbarHostState) {
    val tokens = LocalPennyTokens.current
    SnackbarHost(state) { data ->
        val label = data.visuals.actionLabel
        Snackbar(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                .border(PennyBorders.Hairline, tokens.border, PennyShapes.Lg),
            shape = PennyShapes.Lg,
            containerColor = tokens.surface,
            contentColor = tokens.text,
            action = label?.let { { ToastAction(it, data) } }
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Info, null, Modifier.size(20.dp), tint = tokens.accent)
                Spacer(Modifier.width(8.dp))
                Text(data.visuals.message)
            }
        }
    }
}

@Composable
private fun ToastAction(label: String, data: SnackbarData) {
    TextButton(onClick = data::performAction) {
        Text(label, color = LocalPennyTokens.current.accent)
    }
}
