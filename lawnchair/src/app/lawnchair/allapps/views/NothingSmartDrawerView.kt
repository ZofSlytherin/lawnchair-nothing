package app.lawnchair.allapps.views

import android.content.Context
import android.util.AttributeSet
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.AbstractComposeView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.android.launcher3.model.data.AppInfo

private data class NothingSmartDrawerPalette(
    val canvas: Color,
    val cardSurface: Color,
    val innerChipSurface: Color,
    val dotColor: Color,
    val nothingRed: Color,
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
                innerChipSurface = Color(0xFF252127),
                dotColor = Color(0xFF1B171D),
                nothingRed = Color(0xFFD71921),
                textPrimary = Color(0xFFFFFFFF),
                textSecondary = Color(0xFFB5B1B8),
            )
        } else {
            NothingSmartDrawerPalette(
                canvas = Color(0xFFF3F1EC),
                cardSurface = Color(0xFFE6E3DD),
                innerChipSurface = Color(0xFFD9D5CE),
                dotColor = Color(0xFF9E9991),
                nothingRed = Color(0xFFD71921),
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

private data class ExpandedFolderRequest(
    val categoryId: String,
    val includeAllApps: Boolean,
)

class NothingSmartDrawerView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
) : AbstractComposeView(context, attrs, defStyleAttr) {

    var allApps by mutableStateOf<List<AppInfo>>(emptyList())
    var suggestedApps by mutableStateOf<List<AppInfo>>(emptyList())
    var favouriteApps by mutableStateOf<List<AppInfo>>(emptyList())
    var pinnedCategoryIds by mutableStateOf<List<String>>(emptyList())
    var categories by mutableStateOf<List<SmartCategoryCardData>>(emptyList())

    var onAppClick: (AppInfo) -> Unit = {}
    var onCategoryExpand: (SmartCategoryCardData) -> Unit = {}
    var onSearchClick: () -> Unit = {}
    var onVoiceClick: () -> Unit = {}
    var onToggleAzMode: () -> Unit = {}
    var onOpenHiddenApps: () -> Unit = {}
    var onSaveFavourites: (List<String>, List<String>) -> Unit = { _, _ -> }

    var isAtTop: Boolean = true
        private set

    private var expandedFolderRequest by mutableStateOf<ExpandedFolderRequest?>(null)
    private var showEditFavouritesDialog by mutableStateOf(false)

    fun openCategoryFolder(category: SmartCategoryCardData, includeAllApps: Boolean = false) {
        if (includeAllApps && category.apps.isNotEmpty()) {
            expandedFolderRequest = ExpandedFolderRequest(category.id, includeAllApps = true)
        } else if (category.apps.size > 3) {
            expandedFolderRequest = ExpandedFolderRequest(category.id, includeAllApps = false)
        }
    }

    fun closeCategoryFolder() {
        expandedFolderRequest = null
    }

    @Composable
    override fun Content() {
        val gridState = rememberLazyGridState()
        isAtTop = gridState.firstVisibleItemIndex == 0 && gridState.firstVisibleItemScrollOffset == 0
        val expandedCategory = expandedFolderRequest?.let { req ->
            categories.find { it.id == req.categoryId }?.let { it to req.includeAllApps }
        }
        NothingSmartDrawerContent(
            gridState = gridState,
            allApps = allApps,
            suggestedApps = suggestedApps,
            favouriteApps = favouriteApps,
            pinnedCategoryIds = pinnedCategoryIds,
            categories = categories,
            expandedCategory = expandedCategory,
            showEditFavourites = showEditFavouritesDialog,
            onAppClick = onAppClick,
            onCategoryExpand = onCategoryExpand,
            onPinnedCategoryClick = { category ->
                openCategoryFolder(category, includeAllApps = true)
            },
            onDismissFolder = ::closeCategoryFolder,
            onSearchClick = onSearchClick,
            onVoiceClick = onVoiceClick,
            onToggleAzMode = onToggleAzMode,
            onOpenHiddenApps = onOpenHiddenApps,
            onOpenEditFavourites = { showEditFavouritesDialog = true },
            onDismissEditFavourites = { showEditFavouritesDialog = false },
            onSaveFavourites = { appKeys, catIds ->
                showEditFavouritesDialog = false
                onSaveFavourites(appKeys, catIds)
            },
        )
    }
}

@Composable
fun NothingSmartDrawerContent(
    gridState: LazyGridState = rememberLazyGridState(),
    allApps: List<AppInfo> = emptyList(),
    suggestedApps: List<AppInfo>,
    favouriteApps: List<AppInfo> = emptyList(),
    pinnedCategoryIds: List<String> = emptyList(),
    categories: List<SmartCategoryCardData>,
    expandedCategory: Pair<SmartCategoryCardData, Boolean>? = null,
    showEditFavourites: Boolean = false,
    onAppClick: (AppInfo) -> Unit,
    onCategoryExpand: (SmartCategoryCardData) -> Unit,
    onPinnedCategoryClick: (SmartCategoryCardData) -> Unit = onCategoryExpand,
    onDismissFolder: () -> Unit = {},
    onSearchClick: () -> Unit,
    onVoiceClick: () -> Unit = onSearchClick,
    onToggleAzMode: () -> Unit,
    onOpenHiddenApps: () -> Unit,
    onOpenEditFavourites: () -> Unit = {},
    onDismissEditFavourites: () -> Unit = {},
    onSaveFavourites: (List<String>, List<String>) -> Unit = { _, _ -> },
) {
    val palette = rememberSmartDrawerPalette()
    val effectiveFavourites = remember(favouriteApps, suggestedApps) {
        if (favouriteApps.isNotEmpty()) favouriteApps.take(4) else suggestedApps.take(4)
    }
    val pinnedCategories = remember(pinnedCategoryIds, categories) {
        val selected = pinnedCategoryIds.mapNotNull { id -> categories.find { it.id == id } }.take(2)
        selected.ifEmpty { categories.take(2) }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.canvas)
            .statusBarsPadding(),
    ) {
        LazyVerticalGrid(
            state = gridState,
            columns = GridCells.Fixed(2),
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding(),
            contentPadding = PaddingValues(
                start = 10.dp,
                end = 10.dp,
                top = 8.dp,
                bottom = 24.dp,
            ),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (effectiveFavourites.isNotEmpty() || pinnedCategories.isNotEmpty()) {
                item(span = { GridItemSpan(2) }, key = "favourites_section") {
                    FavouritesSection(
                        pinnedCategories = pinnedCategories,
                        favouriteApps = effectiveFavourites,
                        palette = palette,
                        onAppClick = onAppClick,
                        onPinnedCategoryClick = onPinnedCategoryClick,
                        onEditFavourites = onOpenEditFavourites,
                        onToggleAzMode = onToggleAzMode,
                        onOpenHiddenApps = onOpenHiddenApps,
                    )
                }
            }

            if (suggestedApps.isNotEmpty()) {
                item(span = { GridItemSpan(2) }, key = "suggestions_card") {
                    SuggestionsCard(
                        suggestedApps = suggestedApps,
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

            item(key = "voice_text_search_card") {
                SmartSearchActionCard(
                    palette = palette,
                    onVoiceClick = onVoiceClick,
                    onSearchClick = onSearchClick,
                )
            }
        }

        if (expandedCategory != null) {
            val (category, includeAllApps) = expandedCategory
            val folderApps = remember(category, includeAllApps) {
                if (includeAllApps) category.apps else category.apps.drop(3)
            }
            if (folderApps.isNotEmpty()) {
                ExpandedCategoryFolderDialog(
                    categoryTitle = toTitleCase(category.title),
                    apps = folderApps,
                    palette = palette,
                    onAppClick = { app ->
                        onDismissFolder()
                        onAppClick(app)
                    },
                    onDismiss = onDismissFolder,
                )
            }
        }

        if (showEditFavourites) {
            EditFavouritesDialog(
                allApps = allApps,
                categories = categories,
                initialSelectedAppKeys = effectiveFavourites.mapNotNull { it.componentName?.flattenToString() },
                initialSelectedCategoryIds = pinnedCategories.map { it.id },
                palette = palette,
                onSave = onSaveFavourites,
                onDismiss = onDismissEditFavourites,
            )
        }
    }
}

@Composable
private fun FavouritesSection(
    pinnedCategories: List<SmartCategoryCardData>,
    favouriteApps: List<AppInfo>,
    palette: NothingSmartDrawerPalette,
    onAppClick: (AppInfo) -> Unit,
    onPinnedCategoryClick: (SmartCategoryCardData) -> Unit,
    onEditFavourites: () -> Unit,
    onToggleAzMode: () -> Unit,
    onOpenHiddenApps: () -> Unit,
) {
    var menuExpanded by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Favourites",
                color = palette.textSecondary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.weight(1f),
            )
            Box {
                IconButton(
                    onClick = { menuExpanded = true },
                    modifier = Modifier.size(32.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MoreVert,
                        contentDescription = "Drawer options",
                        tint = palette.textPrimary,
                        modifier = Modifier.size(20.dp),
                    )
                }
                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false },
                ) {
                    DropdownMenuItem(
                        text = { Text("Edit Favourites") },
                        onClick = {
                            menuExpanded = false
                            onEditFavourites()
                        },
                    )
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

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                pinnedCategories.take(2).forEach { category ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(68.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .background(palette.cardSurface)
                            .clickable { onPinnedCategoryClick(category) }
                            .padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(palette.innerChipSurface),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Apps,
                                contentDescription = null,
                                tint = palette.textPrimary,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = toTitleCase(category.title),
                            color = palette.textPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .height(144.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .background(palette.cardSurface)
                    .padding(12.dp),
                verticalArrangement = Arrangement.SpaceEvenly,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                    favouriteApps.getOrNull(0)?.let { app ->
                        AppIconCircle(app = app, iconSize = 54.dp, onClick = { onAppClick(app) })
                    }
                    favouriteApps.getOrNull(1)?.let { app ->
                        AppIconCircle(app = app, iconSize = 54.dp, onClick = { onAppClick(app) })
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                    favouriteApps.getOrNull(2)?.let { app ->
                        AppIconCircle(app = app, iconSize = 54.dp, onClick = { onAppClick(app) })
                    }
                    favouriteApps.getOrNull(3)?.let { app ->
                        AppIconCircle(app = app, iconSize = 54.dp, onClick = { onAppClick(app) })
                    }
                }
            }
        }
    }
}

@Composable
private fun SuggestionsCard(
    suggestedApps: List<AppInfo>,
    palette: NothingSmartDrawerPalette,
    onAppClick: (AppInfo) -> Unit,
) {
    val pages = remember(suggestedApps) {
        suggestedApps.chunked(8).ifEmpty { listOf(emptyList()) }
    }
    var pageIndex by remember(suggestedApps) { mutableIntStateOf(0) }
    val currentApps = pages[pageIndex % pages.size]

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(palette.cardSurface)
            .padding(horizontal = 16.dp, vertical = 14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Suggestions",
                color = palette.textPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
            )
            Spacer(modifier = Modifier.width(6.dp))
            Icon(
                imageVector = Icons.Rounded.AutoAwesome,
                contentDescription = null,
                tint = palette.textPrimary,
                modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.weight(1f))
            IconButton(
                onClick = {
                    if (pages.size > 1) {
                        pageIndex = (pageIndex + 1) % pages.size
                    }
                },
                modifier = Modifier.size(32.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = "Refresh suggestions",
                    tint = palette.textPrimary,
                    modifier = Modifier.size(20.dp),
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        val row1 = currentApps.take(4)
        val row2 = currentApps.drop(4).take(4)

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            for (i in 0 until 4) {
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.Center,
                ) {
                    row1.getOrNull(i)?.let { app ->
                        AppIconCircle(app = app, iconSize = 58.dp, onClick = { onAppClick(app) })
                    }
                }
            }
        }

        if (row2.isNotEmpty()) {
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                for (i in 0 until 4) {
                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.Center,
                    ) {
                        row2.getOrNull(i)?.let { app ->
                            AppIconCircle(app = app, iconSize = 58.dp, onClick = { onAppClick(app) })
                        }
                    }
                }
            }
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
    val hasOverflow = category.apps.size > 3

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(palette.cardSurface)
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

            if (directApps.size > 2 || hasOverflow) {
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
                        if (hasOverflow) {
                            Column(
                                modifier = Modifier
                                    .size(68.dp)
                                    .clip(RoundedCornerShape(18.dp))
                                    .semantics {
                                        role = Role.Button
                                        contentDescription = "Open ${toTitleCase(category.title)} folder"
                                    }
                                    .clickable(onClick = onExpandClick),
                                verticalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterVertically),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    FolderDot(palette.dotColor)
                                    FolderDot(palette.dotColor)
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    FolderDot(palette.dotColor)
                                    FolderDot(palette.dotColor)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FolderDot(color: Color) {
    Box(
        modifier = Modifier
            .size(14.dp)
            .clip(CircleShape)
            .background(color),
    )
}

@Composable
private fun SmartSearchActionCard(
    palette: NothingSmartDrawerPalette,
    onVoiceClick: () -> Unit,
    onSearchClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(palette.cardSurface)
            .padding(horizontal = 14.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(
            imageVector = Icons.Rounded.Search,
            contentDescription = null,
            tint = palette.textSecondary,
            modifier = Modifier.size(20.dp),
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .clip(RoundedCornerShape(26.dp))
                .background(palette.nothingRed)
                .semantics {
                    role = Role.Button
                    contentDescription = "Voice search"
                }
                .clickable(onClick = onVoiceClick),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Rounded.Mic,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Voice",
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .clip(RoundedCornerShape(26.dp))
                .background(palette.nothingRed)
                .semantics {
                    role = Role.Button
                    contentDescription = "Search apps"
                }
                .clickable(onClick = onSearchClick),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Rounded.Keyboard,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Search",
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
            )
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
private fun ExpandedCategoryFolderDialog(
    categoryTitle: String,
    apps: List<AppInfo>,
    palette: NothingSmartDrawerPalette,
    onAppClick: (AppInfo) -> Unit,
    onDismiss: () -> Unit,
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = true,
            dismissOnClickOutside = true,
        ),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.45f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss,
                )
                .padding(horizontal = 24.dp, vertical = 48.dp),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 420.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(28.dp))
                    .background(palette.cardSurface)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {},
                    )
                    .padding(horizontal = 18.dp, vertical = 16.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = categoryTitle,
                        color = palette.textPrimary,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close folder",
                            tint = palette.textSecondary,
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                LazyVerticalGrid(
                    columns = GridCells.Fixed(4),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 420.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    contentPadding = PaddingValues(vertical = 4.dp),
                ) {
                    items(
                        items = apps,
                        key = { it.componentName?.flattenToString() ?: it.title?.toString() ?: it.hashCode() },
                    ) { app ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { onAppClick(app) }
                                .padding(vertical = 4.dp, horizontal = 2.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            AppIconCircle(
                                app = app,
                                iconSize = 56.dp,
                                onClick = null,
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = app.title?.toString().orEmpty(),
                                color = palette.textPrimary,
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EditFavouritesDialog(
    allApps: List<AppInfo>,
    categories: List<SmartCategoryCardData>,
    initialSelectedAppKeys: List<String>,
    initialSelectedCategoryIds: List<String>,
    palette: NothingSmartDrawerPalette,
    onSave: (List<String>, List<String>) -> Unit,
    onDismiss: () -> Unit,
) {
    var selectedApps by remember { mutableStateOf(initialSelectedAppKeys.take(4)) }
    var selectedCategories by remember { mutableStateOf(initialSelectedCategoryIds.take(2)) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.5f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss,
                )
                .padding(horizontal = 20.dp, vertical = 40.dp),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 420.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(28.dp))
                    .background(palette.cardSurface)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {},
                    )
                    .padding(18.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Edit Favourites",
                        color = palette.textPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = "Save",
                        color = palette.nothingRed,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onSave(selectedApps, selectedCategories) }
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Pinned Categories (${selectedCategories.size}/2)",
                    color = palette.textSecondary,
                    fontSize = 13.sp,
                )
                Spacer(modifier = Modifier.height(6.dp))
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 150.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    items(categories, key = { it.id }) { category ->
                        val isSelected = category.id in selectedCategories
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isSelected) palette.innerChipSurface else Color.Transparent)
                                .clickable {
                                    selectedCategories = if (isSelected) {
                                        selectedCategories - category.id
                                    } else if (selectedCategories.size < 2) {
                                        selectedCategories + category.id
                                    } else {
                                        selectedCategories.drop(1) + category.id
                                    }
                                }
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = toTitleCase(category.title),
                                color = palette.textPrimary,
                                fontSize = 14.sp,
                                modifier = Modifier.weight(1f),
                            )
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    tint = palette.nothingRed,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Favourite Apps (${selectedApps.size}/4)",
                    color = palette.textSecondary,
                    fontSize = 13.sp,
                )
                Spacer(modifier = Modifier.height(6.dp))
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 220.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    items(
                        items = allApps,
                        key = { it.componentName?.flattenToString() ?: it.hashCode() },
                    ) { app ->
                        val key = app.componentName?.flattenToString() ?: return@items
                        val isSelected = key in selectedApps
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isSelected) palette.innerChipSurface else Color.Transparent)
                                .clickable {
                                    selectedApps = if (isSelected) {
                                        selectedApps - key
                                    } else if (selectedApps.size < 4) {
                                        selectedApps + key
                                    } else {
                                        selectedApps.drop(1) + key
                                    }
                                }
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            AppIconCircle(app = app, iconSize = 32.dp, onClick = null)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = app.title?.toString().orEmpty(),
                                color = palette.textPrimary,
                                fontSize = 14.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    tint = palette.nothingRed,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AppIconCircle(
    app: AppInfo,
    iconSize: Dp,
    onClick: (() -> Unit)?,
) {
    val bitmap = remember(app) { app.bitmap.icon }
    val clickModifier = if (onClick != null) {
        Modifier.clickable(onClick = onClick)
    } else {
        Modifier
    }
    Image(
        bitmap = bitmap.asImageBitmap(),
        contentDescription = app.title?.toString(),
        modifier = Modifier
            .size(iconSize)
            .clip(CircleShape)
            .then(clickModifier),
    )
}
