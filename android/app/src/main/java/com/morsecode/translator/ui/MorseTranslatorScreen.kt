package com.morsecode.translator.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.morsecode.translator.ui.theme.CardCream
import com.morsecode.translator.ui.theme.DeepEspresso
import com.morsecode.translator.ui.theme.ErrorSurface
import com.morsecode.translator.ui.theme.InputCream
import com.morsecode.translator.ui.theme.MutedEspresso
import com.morsecode.translator.ui.theme.MutedTerracotta
import com.morsecode.translator.ui.theme.OutputCream
import com.morsecode.translator.ui.theme.TerracottaDark
import com.morsecode.translator.ui.theme.WarmBorder
import com.morsecode.translator.ui.theme.WarmIvory
import com.morsecode.translator.ui.theme.WarmSand

@Composable
fun MorseTranslatorScreen(
    viewModel: MorseTranslatorViewModel = viewModel()
) {
    val context = LocalContext.current
    var showReferenceSheet by remember { mutableStateOf(false) }

    val triggerHaptic: (Long) -> Unit = { durationMs ->
        runCatching {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                manager?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
            vibrator?.vibrate(
                VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE)
            )
        }
    }

    Scaffold(
        containerColor = WarmIvory,
        bottomBar = {
            NavigationBar(
                containerColor = WarmSand,
                contentColor = DeepEspresso
            ) {
                NavigationBarItem(
                    selected = viewModel.direction == TranslationDirection.ENGLISH_TO_MORSE,
                    onClick = { viewModel.switchDirection(TranslationDirection.ENGLISH_TO_MORSE) },
                    icon = { Text("A·", fontWeight = FontWeight.Bold, fontSize = 15.sp) },
                    label = { Text("English → Morse", maxLines = 1) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = InputCream,
                        selectedTextColor = DeepEspresso,
                        indicatorColor = MutedTerracotta,
                        unselectedIconColor = MutedEspresso,
                        unselectedTextColor = MutedEspresso
                    )
                )
                NavigationBarItem(
                    selected = viewModel.direction == TranslationDirection.MORSE_TO_ENGLISH,
                    onClick = { viewModel.switchDirection(TranslationDirection.MORSE_TO_ENGLISH) },
                    icon = { Text("·−", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 15.sp) },
                    label = { Text("Morse → English", maxLines = 1) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = InputCream,
                        selectedTextColor = DeepEspresso,
                        indicatorColor = MutedTerracotta,
                        unselectedIconColor = MutedEspresso,
                        unselectedTextColor = MutedEspresso
                    )
                )
                NavigationBarItem(
                    selected = showReferenceSheet,
                    onClick = { showReferenceSheet = true },
                    icon = { Icon(Icons.Rounded.Book, contentDescription = "Reference Chart") },
                    label = { Text("Chart", maxLines = 1) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = InputCream,
                        selectedTextColor = DeepEspresso,
                        indicatorColor = MutedTerracotta,
                        unselectedIconColor = MutedEspresso,
                        unselectedTextColor = MutedEspresso
                    )
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "MORSE TRANSLATOR",
                        style = MaterialTheme.typography.headlineMedium
                    )
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .clip(CircleShape)
                            .background(if (viewModel.isSignalLit) MutedTerracotta else WarmBorder)
                    )
                }
                Text(
                    text = "Bridging language through dots and dashes",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = FontFamily.Serif,
                        fontStyle = FontStyle.Italic
                    ),
                    color = MutedEspresso
                )
            }

            HorizontalDivider(color = WarmBorder)

            // Active Translation Panel
            if (viewModel.direction == TranslationDirection.ENGLISH_TO_MORSE) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = CardCream,
                    border = BorderStroke(1.5.dp, MutedTerracotta)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "English to Morse Code",
                                style = MaterialTheme.typography.titleLarge
                            )
                            TextButton(
                                onClick = { viewModel.updateEnglishInput("Hello World 2026!") }
                            ) {
                                Text("Sample", color = TerracottaDark)
                            }
                        }

                        OutlinedTextField(
                            value = viewModel.englishInput,
                            onValueChange = viewModel::updateEnglishInput,
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 3,
                            maxLines = 5,
                            placeholder = { Text("Type English text here...") },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = InputCream,
                                unfocusedContainerColor = InputCream,
                                focusedBorderColor = MutedTerracotta,
                                unfocusedBorderColor = WarmBorder,
                                focusedTextColor = DeepEspresso,
                                unfocusedTextColor = DeepEspresso
                            )
                        )

                        Button(
                            onClick = {
                                triggerHaptic(25L)
                                viewModel.translateEnglishToMorse()
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MutedTerracotta,
                                contentColor = InputCream
                            )
                        ) {
                            Text("Translate to Morse", fontWeight = FontWeight.SemiBold)
                        }

                        Text(
                            text = "Morse Code Output",
                            style = MaterialTheme.typography.labelLarge,
                            color = MutedEspresso
                        )

                        OutlinedTextField(
                            value = viewModel.morseOutput,
                            onValueChange = {},
                            readOnly = true,
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 3,
                            maxLines = 5,
                            textStyle = TextStyle(
                                fontFamily = FontFamily.Monospace,
                                fontSize = 15.sp,
                                color = DeepEspresso
                            ),
                            placeholder = { Text("Translated Morse code appears here...") },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = OutputCream,
                                unfocusedContainerColor = OutputCream,
                                focusedBorderColor = WarmBorder,
                                unfocusedBorderColor = WarmBorder
                            )
                        )
                    }
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = CardCream,
                    border = BorderStroke(1.5.dp, MutedTerracotta)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Morse Code to English",
                                style = MaterialTheme.typography.titleLarge
                            )
                            TextButton(
                                onClick = { viewModel.updateMorseInput("... --- ... / ..--- ----- ..--- -.... -.-.--") }
                            ) {
                                Text("Sample", color = TerracottaDark)
                            }
                        }

                        OutlinedTextField(
                            value = viewModel.morseInput,
                            onValueChange = viewModel::updateMorseInput,
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 3,
                            maxLines = 5,
                            textStyle = TextStyle(
                                fontFamily = FontFamily.Monospace,
                                fontSize = 15.sp,
                                color = DeepEspresso
                            ),
                            placeholder = { Text("Tap dots/dashes below or type (e.g. .... . .-.. .-.. ---)...") },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = InputCream,
                                unfocusedContainerColor = InputCream,
                                focusedBorderColor = MutedTerracotta,
                                unfocusedBorderColor = WarmBorder
                            )
                        )

                        // Tactile Telegraph Keypad for Mobile Touch Input
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            TelegraphKeyButton(
                                label = "· Dit",
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    triggerHaptic(35L)
                                    viewModel.appendMorseToken(".")
                                }
                            )
                            TelegraphKeyButton(
                                label = "− Dah",
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    triggerHaptic(95L)
                                    viewModel.appendMorseToken("-")
                                }
                            )
                            TelegraphKeyButton(
                                label = "Space",
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    triggerHaptic(20L)
                                    viewModel.appendMorseToken(" ")
                                }
                            )
                            TelegraphKeyButton(
                                label = "/ Word",
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    triggerHaptic(20L)
                                    viewModel.appendMorseToken("/")
                                }
                            )
                            Surface(
                                onClick = {
                                    triggerHaptic(20L)
                                    viewModel.appendMorseToken("BACKSPACE")
                                },
                                shape = RoundedCornerShape(10.dp),
                                color = InputCream,
                                border = BorderStroke(1.dp, WarmBorder),
                                modifier = Modifier.height(48.dp)
                            ) {
                                Box(
                                    modifier = Modifier.padding(horizontal = 12.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.Backspace,
                                        contentDescription = "Backspace",
                                        tint = DeepEspresso,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }

                        Button(
                            onClick = {
                                triggerHaptic(25L)
                                viewModel.decodeMorseToEnglish()
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MutedTerracotta,
                                contentColor = InputCream
                            )
                        ) {
                            Text("Decode to English", fontWeight = FontWeight.SemiBold)
                        }

                        Text(
                            text = "English Output",
                            style = MaterialTheme.typography.labelLarge,
                            color = MutedEspresso
                        )

                        OutlinedTextField(
                            value = viewModel.englishOutput,
                            onValueChange = {},
                            readOnly = true,
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 3,
                            maxLines = 5,
                            placeholder = { Text("Decoded English text appears here...") },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = OutputCream,
                                unfocusedContainerColor = OutputCream,
                                focusedBorderColor = WarmBorder,
                                unfocusedBorderColor = WarmBorder
                            )
                        )
                    }
                }
            }

            // Signal Playback Card (Audio + Torch)
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = CardCream,
                border = BorderStroke(1.dp, WarmBorder)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Signal Playback · ${viewModel.wpm} WPM",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Button(
                            onClick = { viewModel.togglePlayback() },
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (viewModel.isPlaying) TerracottaDark else MutedTerracotta,
                                contentColor = InputCream
                            )
                        ) {
                            Icon(
                                imageVector = if (viewModel.isPlaying) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (viewModel.isPlaying) "Stop" else "Play Tone")
                        }
                    }

                    Slider(
                        value = viewModel.wpm.toFloat(),
                        onValueChange = { viewModel.updateWpm(it.toInt()) },
                        valueRange = 5f..30f,
                        colors = SliderDefaults.colors(
                            thumbColor = MutedTerracotta,
                            activeTrackColor = MutedTerracotta,
                            inactiveTrackColor = WarmBorder
                        )
                    )

                    if (viewModel.isFlashlightAvailable) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.FlashlightOn,
                                    contentDescription = null,
                                    tint = TerracottaDark,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "Pulse Camera Flashlight",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = DeepEspresso
                                )
                            }
                            Switch(
                                checked = viewModel.useFlashlight,
                                onCheckedChange = viewModel::toggleFlashlight,
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = InputCream,
                                    checkedTrackColor = MutedTerracotta
                                )
                            )
                        }
                    }
                }
            }

            // Quick Actions Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = { viewModel.swapPanels() },
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, WarmBorder),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = InputCream,
                        contentColor = DeepEspresso
                    )
                ) {
                    Icon(Icons.Rounded.SwapHoriz, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Swap", maxLines = 1)
                }

                OutlinedButton(
                    onClick = {
                        val output = viewModel.activeCopyableOutput()
                        if (output.isNotBlank()) {
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            clipboard.setPrimaryClip(ClipData.newPlainText("Morse Translation", output))
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, WarmBorder),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = InputCream,
                        contentColor = DeepEspresso
                    )
                ) {
                    Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(17.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Copy", maxLines = 1)
                }

                OutlinedButton(
                    onClick = {
                        val output = viewModel.activeCopyableOutput()
                        if (output.isNotBlank()) {
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, output)
                            }
                            context.startActivity(Intent.createChooser(intent, "Share Translation"))
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, WarmBorder),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = InputCream,
                        contentColor = DeepEspresso
                    )
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(17.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Share", maxLines = 1)
                }

                IconButton(
                    onClick = { viewModel.clearAll() },
                    modifier = Modifier.size(46.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteSweep,
                        contentDescription = "Clear fields",
                        tint = MutedEspresso
                    )
                }
            }

            // Inline Feedback Banner
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (viewModel.feedback.isError) ErrorSurface else InputCream,
                border = BorderStroke(
                    width = 1.dp,
                    color = if (viewModel.feedback.isError) MutedTerracotta else WarmBorder
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = viewModel.feedback.title.uppercase(),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = TerracottaDark
                    )
                    Text(
                        text = viewModel.feedback.message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = DeepEspresso
                    )
                }
            }
        }
    }

    if (showReferenceSheet) {
        ReferenceBottomSheet(
            onDismiss = { showReferenceSheet = false },
            onInsertMorse = { code ->
                val separator = if (viewModel.morseInput.isNotBlank() && !viewModel.morseInput.endsWith(" ")) " " else ""
                viewModel.updateMorseInput("${viewModel.morseInput}$separator$code")
                showReferenceSheet = false
            }
        )
    }
}

@Composable
private fun TelegraphKeyButton(
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = modifier.height(48.dp),
        shape = RoundedCornerShape(10.dp),
        color = InputCream,
        border = BorderStroke(1.dp, WarmBorder)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = DeepEspresso,
                maxLines = 1
            )
        }
    }
}
