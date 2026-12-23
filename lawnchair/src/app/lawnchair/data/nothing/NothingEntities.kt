package app.lawnchair.data.nothing

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "HiddenApps")
data class HiddenAppEntity(
    @PrimaryKey val packageName: String,
    val userSerial: Long? = null,
    val hiddenAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "FolderCustomizations")
data class FolderCustomizationEntity(
    @PrimaryKey val folderId: Long,
    val displayName: String? = null,
    val style: String = STYLE_DEFAULT,
    val emoji: String? = null,
    val iconOverride: String? = null,
) {
    companion object {
        const val STYLE_DEFAULT = "default"
        const val STYLE_COMPACT = "compact"
        const val STYLE_LARGE = "large"
        const val STYLE_DOT_MATRIX = "dot_matrix"
    }
}

@Entity(tableName = "SmartFolderRules")
data class SmartFolderRuleEntity(
    @PrimaryKey val folderId: Long,
    val ruleType: String,
    val ruleValue: String? = null,
    val excludedPackages: Set<String> = emptySet(),
    val includedPackages: Set<String> = emptySet(),
) {
    companion object {
        const val RULE_CATEGORY = "category"
        const val RULE_RECENT = "recent"
        const val RULE_CUSTOM = "custom"
    }
}

@Entity(tableName = "WidgetRecommendationStates")
data class WidgetRecommendationStateEntity(
    @PrimaryKey val providerComponent: String,
    val dismissed: Boolean = false,
    val lastUsedAt: Long? = null,
)
