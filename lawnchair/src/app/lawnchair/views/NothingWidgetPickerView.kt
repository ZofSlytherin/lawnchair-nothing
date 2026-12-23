package app.lawnchair.views

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.lawnchair.theme.NothingThemeTokens

data class NothingWidgetItem(
    val providerComponent: String,
    val title: String,
    val spanLabel: String, // e.g. "2×2", "2×1"
    val appName: String,
)

/**
 * Nothing OS-styled Widget Picker with a Recommended Widgets carousel
 * and 2×2 / 2×1 widget cards.
 */
@Composable
fun NothingWidgetPickerView(
    recommendedWidgets: List<NothingWidgetItem>,
    allWidgets: List<NothingWidgetItem>,
    onWidgetSelect: (NothingWidgetItem) -> Unit,
    onDismissRecommendation: (String) -> Unit,
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(NothingThemeTokens.Canvas),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        if (recommendedWidgets.isNotEmpty()) {
            item(key = "recommended_header") {
                Text(
                    text = "RECOMMENDED WIDGETS",
                    color = NothingThemeTokens.TextSecondary,
                    fontSize = 12.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Medium,
                )
            }
            item(key = "recommended_row") {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(recommendedWidgets, key = { it.providerComponent }) { widget ->
                        RecommendedWidgetCard(
                            widget = widget,
                            onSelect = { onWidgetSelect(widget) },
                            onDismiss = { onDismissRecommendation(widget.providerComponent) },
                        )
                    }
                }
            }
        }

        item(key = "all_header") {
            Text(
                text = "ALL WIDGETS",
                color = NothingThemeTokens.TextSecondary,
                fontSize = 12.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Medium,
            )
        }

        items(allWidgets, key = { it.providerComponent }) { widget ->
            WidgetListCard(
                widget = widget,
                onSelect = { onWidgetSelect(widget) },
            )
        }
    }
}

@Composable
private fun RecommendedWidgetCard(
    widget: NothingWidgetItem,
    onSelect: () -> Unit,
    onDismiss: () -> Unit,
) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(24.dp))
            .background(NothingThemeTokens.CardSurface)
            .clickable(onClick = onSelect)
            .padding(14.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = widget.spanLabel,
                color = NothingThemeTokens.AccentRed,
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
            )
            IconButton(onClick = onDismiss) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Dismiss recommendation",
                    tint = NothingThemeTokens.TextSecondary,
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = widget.title,
            color = NothingThemeTokens.ForegroundGlyph,
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = widget.appName,
            color = NothingThemeTokens.TextSecondary,
            fontSize = 12.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun WidgetListCard(
    widget: NothingWidgetItem,
    onSelect: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(NothingThemeTokens.CardSurface)
            .clickable(onClick = onSelect)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = widget.title,
                color = NothingThemeTokens.ForegroundGlyph,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = widget.appName,
                color = NothingThemeTokens.TextSecondary,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Text(
            text = widget.spanLabel,
            color = NothingThemeTokens.TextSecondary,
            fontSize = 12.sp,
            fontFamily = FontFamily.Monospace,
        )
    }
}
