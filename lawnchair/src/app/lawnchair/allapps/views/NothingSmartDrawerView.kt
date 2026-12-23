package app.lawnchair.allapps.views

import android.content.Context
import android.util.AttributeSet
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.AbstractComposeView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.android.launcher3.model.data.AppInfo

private data class NothingSmartDrawerPalette(
    val canvas: Color,
    val cardSurface: Color,
    val searchPillSurface: Color,
    val textPrimary: Color,
    val textSecondary: Color,
)

@Composable
private fun rememberSmartDrawerPalette(): NothingSmartDrawerPalette {
    val isDark = isSystemInDarkTheme()
    return remember(isDark) {
        if (isDark) {
            NothingSmartDrawerPalette(
                canvas = Color(0xFF1C191E),
                cardSurface = Color(0xFF332F35),
                searchPillSurface = Color(0xFF332F35).copy(alpha = 0.94f),
                textPrimary = Color(0xFFFFFFFF),
                textSecondary = Color(0xFFB5B1B8),
            )
        } else {
            NothingSmartDrawerPalette(
                canvas = Color(0xFFF3F1EC),
                cardSurface = Color(0xFFE6E3DD),
                searchPillSurface = Color(0xFFFFFFFF).copy(alpha = 0.88f),
                textPrimary = Color(0xFF18171A),
                textSecondary = Color(0xFF5A575E),
            )
        }
    }
}

data class SmartCategoryCardData(
    val id: String,
    val title: String,
    val apps: List<AppInfo>,
)

class NothingSmartDrawerView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
) : AbstractComposeView(context, attrs, defStyleAttr) {

    var suggestedApps by mutableStateOf<List<AppInfo>>(emptyList())
    var categories by mutableStateOf<List<SmartCategoryCardData>>(emptyList())
    var onAppClick: (AppInfo) -> Unit = {}
    var onCategoryExpand: (SmartCategoryCardData) -> Unit = {}
    var onSearchClick: () -> Unit = {}
    var onToggleAzMode: () -> Unit = {}
    var onOpenHiddenApps: () -> Unit = {}
    var isAtTop: Boolean = true
        private set

    @Composable
    override fun Content() {
        val gridState = rememberLazyGridState()
        isAtTop = gridState.firstVisibleItemIndex == 0 && gridState.firstVisibleItemScrollOffset == 0
        NothingSmartDrawerContent(
            gridState = gridState,
            suggestedApps = suggestedApps.take(4),
            categories = categories,
            onAppClick = onAppClick,
            onCategoryExpand = onCategoryExpand,
            onSearchClick = onSearchClick,
            onToggleAzMode = onToggleAzMode,
            onOpenHiddenApps = onOpenHiddenApps,
        )
    }
}

@Composable
fun NothingSmartDrawerContent(
    gridState: LazyGridState = rememberLazyGridState(),
    suggestedApps: List<AppInfo>,
    categories: List<SmartCategoryCardData>,
    onAppClick: (AppInfo) -> Unit,
    onCategoryExpand: (SmartCategoryCardData) -> Unit,
    onSearchClick: () -> Unit,
    onToggleAzMode: () -> Unit,
    onOpenHiddenApps: () -> Unit,
) {
    val palette = rememberSmartDrawerPalette()
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.canvas)
            .statusBarsPadding(),
    ) {
        LazyVerticalGrid(
            state = gridState,
            columns = GridCells.Fixed(2),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 10.dp,
                end = 10.dp,
                top = 8.dp,
                bottom = 92.dp,
            ),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (suggestedApps.isNotEmpty()) {
                item(span = { GridItemSpan(2) }, key = "featured_apps") {
                    FeaturedAppsCard(
                        apps = suggestedApps,
                        palette = palette,
                        onAppClick = onAppClick,
                    )
                }
            }

            items(categories, key = { it.id }) { category ->
                SmartCategoryCard(
                    category = category,
                    palette = palette,
                    onAppClick = onAppClick,
                    onExpandClick = { onCategoryExpand(category) },
                )
            }
        }

        FloatingBottomSearchPill(
            palette = palette,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            onSearchClick = onSearchClick,
            onToggleAzMode = onToggleAzMode,
            onOpenHiddenApps = onOpenHiddenApps,
        )
    }
}

@Composable
private fun FeaturedAppsCard(
    apps: List<AppInfo>,
    palette: NothingSmartDrawerPalette,
    onAppClick: (AppInfo) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(palette.cardSurface)
            .padding(horizontal = 14.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        apps.forEach { app ->
            AppIconCircle(
                app = app,
                iconSize = 60.dp,
                onClick = { onAppClick(app) },
            )
        }
    }
}

@Composable
private fun SmartCategoryCard(
    category: SmartCategoryCardData,
    palette: NothingSmartDrawerPalette,
    onAppClick: (AppInfo) -> Unit,
    onExpandClick: () -> Unit,
) {
    val directApps = category.apps.take(3)
    val overflowApps = category.apps.drop(3).take(4)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(palette.cardSurface)
            .clickable(onClick = onExpandClick)
            .padding(horizontal = 14.dp, vertical = 14.dp),
    ) {
        Text(
            text = toTitleCase(category.title),
            color = palette.textPrimary,
            fontSize = 18.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.height(12.dp))

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.Center,
                ) {
                    directApps.getOrNull(0)?.let { app ->
                        AppIconCircle(
                            app = app,
                            iconSize = 68.dp,
                            onClick = { onAppClick(app) },
                        )
                    }
                }
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.Center,
                ) {
                    directApps.getOrNull(1)?.let { app ->
                        AppIconCircle(
                            app = app,
                            iconSize = 68.dp,
                            onClick = { onAppClick(app) },
                        )
                    }
                }
            }

            if (directApps.size > 2 || overflowApps.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.Center,
                    ) {
                        directApps.getOrNull(2)?.let { app ->
                            AppIconCircle(
                                app = app,
                                iconSize = 68.dp,
                                onClick = { onAppClick(app) },
                            )
                        }
                    }
                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (overflowApps.isNotEmpty()) {
                            Column(
                                modifier = Modifier
                                    .size(68.dp)
                                    .clickable(onClick = onExpandClick),
                                verticalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterVertically),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    overflowApps.getOrNull(0)?.let {
                                        AppIconCircle(it, iconSize = 30.dp, onClick = onExpandClick)
                                    }
                                    overflowApps.getOrNull(1)?.let {
                                        AppIconCircle(it, iconSize = 30.dp, onClick = onExpandClick)
                                    }
                                }
                                if (overflowApps.size > 2) {
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        overflowApps.getOrNull(2)?.let {
                                            AppIconCircle(it, iconSize = 30.dp, onClick = onExpandClick)
                                        }
                                        overflowApps.getOrNull(3)?.let {
                                            AppIconCircle(it, iconSize = 30.dp, onClick = onExpandClick)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun toTitleCase(input: String): String {
    return input.trim()
        .split(Regex("\\s+"))
        .filter { it.isNotEmpty() }
        .joinToString(" ") { word ->
            word.lowercase().replaceFirstChar { ch ->
                if (ch.isLowerCase()) ch.titlecase() else ch.toString()
            }
        }
}

@Composable
private fun AppIconCircle(
    app: AppInfo,
    iconSize: Dp,
    onClick: () -> Unit,
) {
    val bitmap = remember(app) { app.bitmap.icon }
    Image(
        bitmap = bitmap.asImageBitmap(),
        contentDescription = app.title?.toString(),
        modifier = Modifier
            .size(iconSize)
            .clip(CircleShape)
            .clickable(onClick = onClick),
    )
}

@Composable
private fun FloatingBottomSearchPill(
    palette: NothingSmartDrawerPalette,
    modifier: Modifier = Modifier,
    onSearchClick: () -> Unit,
    onToggleAzMode: () -> Unit,
    onOpenHiddenApps: () -> Unit,
) {
    var menuExpanded by remember { mutableStateOf(false) }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
            .clip(RoundedCornerShape(28.dp))
            .background(palette.searchPillSurface)
            .clickable(onClick = onSearchClick)
            .padding(start = 18.dp, end = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.Rounded.Search,
            contentDescription = "Search apps",
            tint = palette.textPrimary,
            modifier = Modifier.size(24.dp),
        )
        Spacer(modifier = Modifier.weight(1f))
        Box {
            IconButton(onClick = { menuExpanded = true }) {
                Icon(
                    imageVector = Icons.Rounded.MoreVert,
                    contentDescription = "Drawer options",
                    tint = palette.textPrimary,
                )
            }
            DropdownMenu(
                expanded = menuExpanded,
                onDismissRequest = { menuExpanded = false },
            ) {
                DropdownMenuItem(
                    text = { Text("A–Z List") },
                    onClick = {
                        menuExpanded = false
                        onToggleAzMode()
                    },
                )
                DropdownMenuItem(
                    text = { Text("Hidden Apps") },
                    onClick = {
                        menuExpanded = false
                        onOpenHiddenApps()
                    },
                )
            }
        }
    }
}
