package app.lawnchair.folder

import android.content.Context
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.View
import android.widget.TextView
import app.lawnchair.data.AppDatabase
import app.lawnchair.data.nothing.FolderCustomizationEntity
import com.android.launcher3.Utilities
import kotlinx.coroutines.runBlocking

object NothingFolderBridge {

    @JvmStatic
    fun applyFolderCustomization(
        context: Context,
        folderView: View,
        folderNameView: TextView,
        folderId: Int,
    ) {
        val isDark = Utilities.isDarkTheme(context)
        val bgColor = if (isDark) 0xFF1F2022.toInt() else 0xFFF3F1EC.toInt()
        val textColor = if (isDark) 0xFFFFFFFF.toInt() else 0xFF18171A.toInt()
        (folderView.background as? GradientDrawable)?.setColor(bgColor)
        folderNameView.setTextColor(textColor)

        val customization = runCatching {
            runBlocking {
                AppDatabase.INSTANCE.get(context).nothingDao().getFolderCustomization(folderId.toLong())
            }
        }.getOrNull() ?: return

        val baseTitle = customization.displayName?.takeIf { it.isNotBlank() }
            ?: folderNameView.text?.toString().orEmpty()
        val emojiPrefix = customization.emoji?.takeIf { it.isNotBlank() }?.let { "$it " }.orEmpty()
        if (baseTitle.isNotEmpty() || emojiPrefix.isNotEmpty()) {
            folderNameView.text = "$emojiPrefix$baseTitle".trim()
        }

        when (customization.style) {
            FolderCustomizationEntity.STYLE_DOT_MATRIX -> {
                folderNameView.typeface = Typeface.MONOSPACE
                folderNameView.isAllCaps = true
            }
            FolderCustomizationEntity.STYLE_LARGE -> {
                folderNameView.typeface = Typeface.DEFAULT_BOLD
                folderNameView.isAllCaps = false
                folderNameView.textSize = 20f
            }
            FolderCustomizationEntity.STYLE_COMPACT -> {
                folderNameView.typeface = Typeface.DEFAULT
                folderNameView.isAllCaps = false
                folderNameView.textSize = 14f
            }
            else -> {
                folderNameView.typeface = Typeface.DEFAULT
                folderNameView.isAllCaps = false
            }
        }
    }
}
