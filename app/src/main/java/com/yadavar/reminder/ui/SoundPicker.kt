package com.yadavar.reminder.ui

import android.media.Ringtone
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.yadavar.reminder.notifications.ReminderSound
import com.yadavar.reminder.notifications.SoundHelper

@Composable
fun SoundPickerButton(
    soundId: String?,
    onSoundSelected: (String?) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showDialog by remember { mutableStateOf(false) }
    val title = remember(soundId) { SoundHelper.resolveTitle(context, soundId) }

    OutlinedButton(onClick = { showDialog = true }, modifier = modifier.fillMaxWidth()) {
        Icon(Icons.Default.MusicNote, contentDescription = null)
        Text("  صدا: $title")
    }

    if (showDialog) {
        SoundPickerDialog(
            selectedId = soundId ?: SoundHelper.DEFAULT,
            onDismiss = { showDialog = false },
            onSelect = {
                onSoundSelected(if (it == SoundHelper.DEFAULT) null else it)
                showDialog = false
            }
        )
    }
}

@Composable
private fun SoundPickerDialog(
    selectedId: String,
    onDismiss: () -> Unit,
    onSelect: (String) -> Unit
) {
    val context = LocalContext.current
    val sounds = remember { SoundHelper.listNotificationSounds(context) }
    var playing by remember { mutableStateOf<Ringtone?>(null) }

    DisposableEffect(Unit) {
        onDispose { playing?.stop() }
    }

    AlertDialog(
        onDismissRequest = {
            playing?.stop()
            onDismiss()
        },
        title = { Text("انتخاب صدای یادآوری") },
        text = {
            LazyColumn(modifier = Modifier.heightIn(max = 360.dp)) {
                items(sounds, key = { it.id }) { sound ->
                    SoundRow(
                        sound = sound,
                        selected = sound.id == selectedId ||
                            (selectedId == SoundHelper.DEFAULT && sound.id == SoundHelper.DEFAULT) ||
                            (sound.id == selectedId),
                        onClick = {
                            playing?.stop()
                            playing = SoundHelper.playPreview(context, sound.id)
                            onSelect(sound.id)
                        }
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                playing?.stop()
                onDismiss()
            }) { Text("بستن") }
        }
    )
}

@Composable
private fun SoundRow(
    sound: ReminderSound,
    selected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(selected = selected, onClick = onClick)
        Column(Modifier.weight(1f)) {
            Text(sound.title, style = MaterialTheme.typography.bodyLarge)
        }
        if (selected) {
            Icon(
                Icons.Default.Check,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
        }
    }
}
