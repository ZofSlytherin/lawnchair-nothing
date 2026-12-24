package app.lawnchair.allapps.views

import android.app.usage.UsageStatsManager
import android.content.Context
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import android.widget.RelativeLayout
import app.lawnchair.flowerpot.Flowerpot
import app.lawnchair.launcherNullable
import app.lawnchair.preferences2.PreferenceManager2
import app.lawnchair.search.LawnchairSearchUiDelegate
import com.android.launcher3.allapps.AllAppsStore
import com.android.launcher3.allapps.LauncherAllAppsContainerView
import com.android.launcher3.model.data.AppInfo
import com.patrykmichalik.opto.core.firstBlocking
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class SearchContainerView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
) : LauncherAllAppsContainerView(context, attrs, defStyleAttr), AllAppsStore.OnUpdateListener {

    private var smartDrawerView: NothingSmartDrawerView? = null
    private val sessionLaunchTimes = mutableMapOf<String, Long>()

    override fun createSearchUiDelegate() = LawnchairSearchUiDelegate(this)

    override fun shouldContainerScroll(ev: MotionEvent): Boolean {
        val drawer = smartDrawerView
        if (drawer != null && drawer.visibility == View.VISIBLE) {
            return drawer.isAtTop
        }
        return super.shouldContainerScroll(ev)
    }

    override fun onFinishInflate() {
        super.onFinishInflate()
        val prefs = PreferenceManager2.getInstance(context)
        if (prefs.nothingSmartDrawer.firstBlocking() && !prefs.nothingDrawerAzMode.firstBlocking()) {
            val drawer = NothingSmartDrawerView(context).apply {
                layoutParams = RelativeLayout.LayoutParams(
                    LayoutParams.MATCH_PARENT,
                    LayoutParams.MATCH_PARENT,
                )
                elevation = 100f
                onAppClick = { app ->
                    recordAppLaunch(app)
                    app.intent?.let { context.startActivity(it) }
                }
                onCategoryExpand = { category ->
                    openCategoryFolder(category, includeAllApps = false)
                }
                onToggleAzMode = {
                    visibility = View.GONE
                }
                onSearchClick = {
                    visibility = View.GONE
                    searchUiManager.editText?.apply {
                        requestFocus()
                        post { showKeyboard() }
                    }
                }
                onVoiceClick = {
                    handleVoiceSearch()
                }
                onSaveFavourites = { appKeys, catIds ->
                    CoroutineScope(Dispatchers.IO).launch {
                        prefs.nothingSmartDrawerFavouriteApps.set(appKeys.toSet())
                        prefs.nothingSmartDrawerPinnedCategories.set(catIds.toSet())
                    }
                    updateSmartDrawer()
                }
            }
            smartDrawerView = drawer
            addView(drawer)
            drawer.bringToFront()
        }
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        appsStore.addUpdateListener(this)
        updateSmartDrawer()
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        appsStore.removeUpdateListener(this)
    }

    override fun onVisibilityChanged(changedView: View, visibility: Int) {
        super.onVisibilityChanged(changedView, visibility)
        if (visibility == View.VISIBLE) {
            smartDrawerView?.bringToFront()
            updateSmartDrawer()
        }
    }

    override fun reset(animate: Boolean, exitSearch: Boolean) {
        super.reset(animate, exitSearch)
        if (exitSearch) {
            val prefs = PreferenceManager2.getInstance(context)
            if (prefs.nothingSmartDrawer.firstBlocking() && !prefs.nothingDrawerAzMode.firstBlocking()) {
                smartDrawerView?.apply {
                    visibility = View.VISIBLE
                    bringToFront()
                }
            }
        }
    }

    override fun onAppsUpdated() {
        updateSmartDrawer()
    }

    private fun recordAppLaunch(app: AppInfo) {
        val pkg = app.targetPackage ?: return
        sessionLaunchTimes[pkg] = System.currentTimeMillis()
        updateSmartDrawer()
    }

    private fun handleVoiceSearch() {
        val launcher = context.launcherNullable
        if (launcher == null) {
            smartDrawerView?.visibility = View.GONE
            searchUiManager.editText?.apply {
                requestFocus()
                post { showKeyboard() }
            }
            return
        }
        launcher.startVoiceAppSearch { query ->
            val normalized = query.trim().lowercase()
            val apps = appsStore.apps.toList()
            val match = apps.firstOrNull { it.title?.toString()?.trim()?.lowercase() == normalized }
                ?: apps.firstOrNull { it.title?.toString()?.trim()?.lowercase()?.startsWith(normalized) == true }
                ?: apps.firstOrNull { it.title?.toString()?.trim()?.lowercase()?.contains(normalized) == true }

            if (match != null && match.intent != null) {
                recordAppLaunch(match)
                context.startActivity(match.intent)
            } else {
                smartDrawerView?.visibility = View.GONE
                searchUiManager.editText?.apply {
                    setText(query)
                    setSelection(query.length)
                    requestFocus()
                    post { showKeyboard() }
                }
            }
        }
    }

    private fun updateSmartDrawer() {
        val drawer = smartDrawerView ?: return
        val allApps = appsStore.apps.toList()
        if (allApps.isEmpty()) return

        val prefs = PreferenceManager2.getInstance(context)
        val usageScores = queryUsageScores()

        val sortedAllApps = allApps.sortedBy { it.title?.toString()?.lowercase().orEmpty() }
        drawer.allApps = sortedAllApps

        val rankedApps = allApps.sortedByDescending { app ->
            val pkg = app.targetPackage ?: ""
            val sessionBoost = sessionLaunchTimes[pkg] ?: 0L
            val usageScore = usageScores[pkg] ?: 0L
            sessionBoost * 2L + usageScore
        }
        drawer.suggestedApps = rankedApps

        val favKeys = prefs.nothingSmartDrawerFavouriteApps.firstBlocking()
        val appByKey = allApps.associateBy { it.componentName?.flattenToString() }
        drawer.favouriteApps = favKeys.mapNotNull { appByKey[it] }.take(4)

        val pinnedCats = prefs.nothingSmartDrawerPinnedCategories.firstBlocking().toList()
        drawer.pinnedCategoryIds = pinnedCats

        val primaryApps = allApps.filter { isPrimaryUtilityApp(it) }
        val primaryPackages = primaryApps.mapNotNull { it.targetPackage }.toSet()

        val categorizedMap = Flowerpot.Manager.getInstance(context).categorizeApps(
            allApps.filter { it.targetPackage !in primaryPackages },
        )

        val categoryCards = buildList {
            categorizedMap.entries
                .filter { it.value.isNotEmpty() }
                .forEach { (name, apps) ->
                    add(
                        SmartCategoryCardData(
                            id = name,
                            title = name,
                            apps = apps,
                        ),
                    )
                }
            if (primaryApps.isNotEmpty()) {
                add(
                    SmartCategoryCardData(
                        id = "primary",
                        title = "Primary",
                        apps = primaryApps,
                    ),
                )
            }
        }

        drawer.categories = categoryCards.sortedWith(
            compareByDescending<SmartCategoryCardData> { category ->
                category.apps.maxOfOrNull { app ->
                    val pkg = app.targetPackage ?: ""
                    (sessionLaunchTimes[pkg] ?: 0L) * 2L + (usageScores[pkg] ?: 0L)
                } ?: 0L
            }.thenBy { if (it.id == "primary") 1 else 0 },
        )
    }

    private fun queryUsageScores(): Map<String, Long> {
        return runCatching {
            val usm = context.getSystemService(Context.USAGE_STATS_SERVICE) as? UsageStatsManager
                ?: return emptyMap()
            val end = System.currentTimeMillis()
            val start = end - 7L * 24L * 60L * 60L * 1000L
            usm.queryUsageStats(UsageStatsManager.INTERVAL_DAILY, start, end)
                ?.groupBy { it.packageName }
                ?.mapValues { (_, stats) ->
                    val lastUsed = stats.maxOfOrNull { it.lastTimeUsed } ?: 0L
                    val totalFg = stats.sumOf { it.totalTimeInForeground }
                    lastUsed + totalFg
                }
                .orEmpty()
        }.getOrDefault(emptyMap())
    }

    private fun isPrimaryUtilityApp(app: AppInfo): Boolean {
        val pkg = app.targetPackage?.lowercase() ?: return false
        val title = app.title?.toString()?.lowercase() ?: ""
        return PRIMARY_PACKAGE_KEYWORDS.any { pkg.contains(it) } ||
            PRIMARY_TITLE_KEYWORDS.any { title == it }
    }

    companion object {
        private val PRIMARY_PACKAGE_KEYWORDS = listOf(
            "dialer",
            "contacts",
            "messaging",
            "mms",
            "calculator",
            "deskclock",
            "clock",
            "soundrecorder",
            "recorder",
            "documentsui",
            "files",
            "keep",
            "notes",
            "gallery",
            "photos",
            "camera",
        )
        private val PRIMARY_TITLE_KEYWORDS = setOf(
            "phone",
            "messages",
            "contacts",
            "notes",
            "recorder",
            "files",
            "calculator",
            "clock",
            "camera",
            "photos",
            "gallery",
            "settings",
        )
    }
}
