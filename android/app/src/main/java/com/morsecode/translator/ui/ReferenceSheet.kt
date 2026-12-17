package com.morsecode.translator.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.morsecode.translator.MorseCodeTranslator
import com.morsecode.translator.ReferenceCategory
import com.morsecode.translator.ReferenceEntry
import com.morsecode.translator.ui.theme.DeepEspresso
import com.morsecode.translator.ui.theme.InputCream
import com.morsecode.translator.ui.theme.MutedEspresso
import com.morsecode.translator.ui.theme.MutedTerracotta
import com.morsecode.translator.ui.theme.WarmBorder
import com.morsecode.translator.ui.theme.WarmIvory

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReferenceBottomSheet(
    onDismiss: () -> Unit,
    onInsertMorse: (String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val entries = MorseCodeTranslator.referenceEntries
    val letters = entries.filter { it.category == ReferenceCategory.LETTERS }
    val numbers = entries.filter { it.category == ReferenceCategory.NUMBERS }
    val punctuation = entries.filter { it.category == ReferenceCategory.PUNCTUATION }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = WarmIvory,
        contentColor = DeepEspresso
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 580.dp)
                .padding(horizontal = 20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "International Morse Chart",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = "ITU-R M.1677 · Tap any card to insert Morse code",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedEspresso
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close reference chart",
                        tint = DeepEspresso
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = WarmBorder)

            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 96.dp),
                contentPadding = PaddingValues(vertical = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    SectionHeading("Letters (A–Z)")
                }
                items(letters, key = { "L_${it.character}" }) { entry ->
                    ReferenceCell(entry) { onInsertMorse(entry.morseCode) }
                }

                item(span = { GridItemSpan(maxLineSpan) }) {
                    SectionHeading("Numbers (0–9)")
                }
                items(numbers, key = { "N_${it.character}" }) { entry ->
                    ReferenceCell(entry) { onInsertMorse(entry.morseCode) }
                }

                item(span = { GridItemSpan(maxLineSpan) }) {
                    SectionHeading("Punctuation")
                }
                items(punctuation, key = { "P_${it.character}" }) { entry ->
                    ReferenceCell(entry) { onInsertMorse(entry.morseCode) }
                }
            }
        }
    }
}

@Composable
private fun SectionHeading(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        color = DeepEspresso,
        modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
    )
}

@Composable
private fun ReferenceCell(
    entry: ReferenceEntry,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = InputCream,
        border = BorderStroke(1.dp, WarmBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = entry.label,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = DeepEspresso,
                maxLines = 1
            )
            Text(
                text = entry.morseCode,
                fontFamily = FontFamily.Monospace,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = MutedTerracotta
            )
        }
    }
}
