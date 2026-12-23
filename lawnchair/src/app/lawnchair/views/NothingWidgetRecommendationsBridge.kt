package app.lawnchair.views

import android.content.Context
import android.graphics.drawable.GradientDrawable
import android.view.View
import app.lawnchair.data.AppDatabase
import com.android.launcher3.Utilities
import com.android.launcher3.model.WidgetItem
import com.android.launcher3.widget.model.WidgetsListBaseEntry
import com.android.launcher3.widget.model.WidgetsListContentEntry
import com.android.launcher3.widget.picker.WidgetRecommendationCategory
import com.android.launcher3.widget.picker.WidgetRecommendationCategory.DEFAULT_WIDGET_RECOMMENDATION_CATEGORY
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking

object NothingWidgetRecommendationsBridge {

    @JvmStatic
    fun applyNothingSheetTheme(context: Context, contentView: View) {
        val isDark = Utilities.isDarkTheme(context)
        val bgColor = if (isDark) 0xFF121213.toInt() else 0xFFF3F1EC.toInt()
        val drawable = contentView.background
        if (drawable is GradientDrawable) {
            drawable.setColor(bgColor)
        } else {
            contentView.setBackgroundColor(bgColor)
        }
    }

    @JvmStatic
    fun buildRecommendations(
        context: Context,
        allEntries: List<WidgetsListBaseEntry>,
    ): Map<WidgetRecommendationCategory, List<WidgetItem>> {
        val dismissed = runCatching {
            runBlocking {
                AppDatabase.INSTANCE.get(context).nothingDao()
                    .observeWidgetRecommendationStates()
                    .first()
                    .filter { it.dismissed }
                    .mapTo(mutableSetOf()) { it.providerComponent }
            }
        }.getOrDefault(emptySet())

        val candidates = allEntries
            .filterIsInstance<WidgetsListContentEntry>()
            .flatMap { it.mWidgets }
            .filter { item ->
                item.componentName.flattenToString() !in dismissed
            }
            .sortedWith(
                compareBy<WidgetItem>(
                    { if (it.spanX in 1..4 && it.spanY in 1..2) 0 else 1 },
                    { it.spanX * it.spanY },
                ),
            )
            .distinctBy { it.componentName.packageName }
            .take(6)

        return if (candidates.isEmpty()) {
            emptyMap()
        } else {
            mapOf(DEFAULT_WIDGET_RECOMMENDATION_CATEGORY to candidates)
        }
    }
}
