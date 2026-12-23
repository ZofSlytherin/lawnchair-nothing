package app.lawnchair.allapps.views

import android.content.Context
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import android.widget.RelativeLayout
import app.lawnchair.flowerpot.Flowerpot
import app.lawnchair.preferences2.PreferenceManager2
import app.lawnchair.search.LawnchairSearchUiDelegate
import com.android.launcher3.allapps.AllAppsStore
import com.android.launcher3.allapps.LauncherAllAppsContainerView
import com.patrykmichalik.opto.core.firstBlocking

class SearchContainerView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
) : LauncherAllAppsContainerView(context, attrs, defStyleAttr), AllAppsStore.OnUpdateListener {

    private var smartDrawerView: NothingSmartDrawerView? = null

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
                    app.intent?.let { context.startActivity(it) }
                }
                onToggleAzMode = {
                    visibility = View.GONE
                }
                onSearchClick = {
                    visibility = View.GONE
                    searchUiManager.editText?.requestFocus()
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

    override fun onAppsUpdated() {
        updateSmartDrawer()
    }

    private fun updateSmartDrawer() {
        val drawer = smartDrawerView ?: return
        val allApps = appsStore.apps.toList()
        if (allApps.isEmpty()) return

        drawer.suggestedApps = allApps.take(4)

        val categorizedMap = Flowerpot.Manager.getInstance(context).categorizeApps(allApps)
        drawer.categories = categorizedMap.entries
            .filter { it.value.isNotEmpty() }
            .map { (name, apps) ->
                SmartCategoryCardData(
                    id = name,
                    title = name,
                    apps = apps,
                )
            }
    }
}
