package app.lawnchair.folder

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.lawnchair.data.nothing.FolderCustomizationEntity
import app.lawnchair.theme.NothingThemeTokens

/**
 * Folder customization sheet for sizes, styles (default, compact, large, dot_matrix),
 * and emoji / dot-matrix labels persisted in [FolderCustomizationEntity].
 */
@Composable
fun NothingFolderCustomizationSheet(
    folderId: Long,
    initial: FolderCustomizationEntity?,
    onSave: (FolderCustomizationEntity) -> Unit,
    onDismiss: () -> Unit,
) {
    var displayName by remember { mutableStateOf(initial?.displayName.orEmpty()) }
    var emoji by remember { mutableStateOf(initial?.emoji.orEmpty()) }
    var selectedStyle by remember { mutableStateOf(initial?.style ?: FolderCustomizationEntity.STYLE_DEFAULT) }

    val styles = listOf(
        FolderCustomizationEntity.STYLE_DEFAULT to "Default",
        FolderCustomizationEntity.STYLE_COMPACT to "Compact",
        FolderCustomizationEntity.STYLE_LARGE to "Large (2×2)",
        FolderCustomizationEntity.STYLE_DOT_MATRIX to "Dot Matrix",
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
            .background(NothingThemeTokens.Canvas)
            .padding(20.dp),
    ) {
        Text(
            text = "Customize Folder",
            color = NothingThemeTokens.ForegroundGlyph,
            fontSize = 18.sp,
            fontWeight = FontWeight.Medium,
            fontFamily = if (selectedStyle == FolderCustomizationEntity.STYLE_DOT_MATRIX) {
                FontFamily.Monospace
            } else {
                FontFamily.SansSerif
            },
        )
        Spacer(modifier = Modifier.height(14.dp))

        OutlinedTextField(
            value = displayName,
            onValueChange = { displayName = it },
            label = { Text("Folder Label") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = emoji,
            onValueChange = { emoji = it.take(4) },
            label = { Text("Emoji Badge (optional)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = "Style & Size",
            color = NothingThemeTokens.TextSecondary,
            fontSize = 13.sp,
        )
        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            styles.forEach { (styleKey, label) ->
                val isSelected = selectedStyle == styleKey
                Text(
                    text = label,
                    color = if (isSelected) Color.Black else NothingThemeTokens.ForegroundGlyph,
                    fontSize = 12.sp,
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            if (isSelected) NothingThemeTokens.ForegroundGlyph else NothingThemeTokens.CardSurface,
                        )
                        .clickable { selectedStyle = styleKey }
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                )
            }
        }
        Spacer(modifier = Modifier.height(18.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
        ) {
            Text(
                text = "Cancel",
                color = NothingThemeTokens.TextSecondary,
                modifier = Modifier
                    .clickable(onClick = onDismiss)
                    .padding(horizontal = 16.dp, vertical = 10.dp),
            )
            Text(
                text = "Save",
                color = NothingThemeTokens.AccentRed,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .clickable {
                        onSave(
                            FolderCustomizationEntity(
                                folderId = folderId,
                                displayName = displayName.ifBlank { null },
                                style = selectedStyle,
                                emoji = emoji.ifBlank { null },
                                iconOverride = initial?.iconOverride,
                            ),
                        )
                    }
                    .padding(horizontal = 16.dp, vertical = 10.dp),
            )
        }
    }
}
