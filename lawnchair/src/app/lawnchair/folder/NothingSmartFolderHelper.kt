package app.lawnchair.folder

import android.content.Context
import app.lawnchair.data.AppDatabase
import app.lawnchair.data.nothing.FolderCustomizationEntity
import app.lawnchair.data.nothing.SmartFolderRuleEntity
import com.android.launcher3.model.data.AppInfo
import kotlinx.coroutines.flow.Flow

class NothingSmartFolderHelper(context: Context) {

    private val nothingDao = AppDatabase.INSTANCE.get(context).nothingDao()

    fun observeCustomizations(): Flow<List<FolderCustomizationEntity>> =
        nothingDao.observeFolderCustomizations()

    fun observeSmartRules(): Flow<List<SmartFolderRuleEntity>> =
        nothingDao.observeSmartFolderRules()

    suspend fun saveCustomization(customization: FolderCustomizationEntity) {
        nothingDao.upsertFolderCustomization(customization)
    }

    suspend fun saveSmartRule(rule: SmartFolderRuleEntity) {
        nothingDao.upsertSmartFolderRule(rule)
    }

    /**
     * Applies a [SmartFolderRuleEntity] to [allApps] to produce the ordered list of apps
     * for an asymmetric 3+4 smart folder (3 direct-launch + 4 mini-cluster).
     */
    fun resolveSmartFolderApps(
        rule: SmartFolderRuleEntity,
        allApps: List<AppInfo>,
        categoryPackages: Set<String> = emptySet(),
    ): List<AppInfo> {
        return allApps.filter { app ->
            val pkg = app.targetPackage ?: return@filter false
            if (pkg in rule.excludedPackages) return@filter false
            if (pkg in rule.includedPackages) return@filter true
            when (rule.ruleType) {
                SmartFolderRuleEntity.RULE_CATEGORY -> pkg in categoryPackages
                SmartFolderRuleEntity.RULE_CUSTOM -> false
                else -> true
            }
        }
    }
}
