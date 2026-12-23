package app.lawnchair

import android.content.Context
import androidx.annotation.Keep
import app.lawnchair.bugreport.LawnchairBugReporter
import app.lawnchair.preferences2.PreferenceManager2
import app.lawnchair.theme.color.tokens.ColorTokens
import com.android.launcher3.Utilities
import com.android.launcher3.icons.mono.ThemedIconDrawable
import com.android.quickstep.QuickstepProcessInitializer
import com.patrykmichalik.opto.core.firstBlocking

@Keep
class LawnchairProcessInitializer(context: Context) : QuickstepProcessInitializer(context) {

    override fun init(context: Context) {
        LawnchairBugReporter.INSTANCE.get(context)
        ThemedIconDrawable.COLORS_LOADER = {
            val useNothingMono = PreferenceManager2.getInstance(it).nothingMonochromeIcons.firstBlocking()
            if (useNothingMono) {
                if (Utilities.isDarkTheme(it)) {
                    intArrayOf(0xFF1B1C1E.toInt(), 0xFFFFFFFF.toInt())
                } else {
                    intArrayOf(0xFFF2F2F2.toInt(), 0xFF1B1C1E.toInt())
                }
            } else if (Utilities.isDarkTheme(it)) {
                intArrayOf(
                    ColorTokens.Accent2_800.resolveColor(it),
                    ColorTokens.Accent1_200.resolveColor(it),
                )
            } else {
                intArrayOf(
                    ColorTokens.Accent1_100.resolveColor(it),
                    ColorTokens.Accent1_700.resolveColor(it),
                )
            }
        }
        super.init(context)
    }
}
