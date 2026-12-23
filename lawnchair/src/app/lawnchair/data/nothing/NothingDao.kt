package app.lawnchair.data.nothing

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.RawQuery
import androidx.sqlite.db.SupportSQLiteQuery
import kotlinx.coroutines.flow.Flow

@Dao
interface NothingDao {

    // Hidden Apps
    @Query("SELECT * FROM HiddenApps ORDER BY hiddenAt DESC")
    fun observeHiddenApps(): Flow<List<HiddenAppEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertHiddenApp(entity: HiddenAppEntity)

    @Query("DELETE FROM HiddenApps WHERE packageName = :packageName")
    suspend fun deleteHiddenApp(packageName: String)

    // Folder Customizations
    @Query("SELECT * FROM FolderCustomizations")
    fun observeFolderCustomizations(): Flow<List<FolderCustomizationEntity>>

    @Query("SELECT * FROM FolderCustomizations WHERE folderId = :folderId")
    suspend fun getFolderCustomization(folderId: Long): FolderCustomizationEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFolderCustomization(entity: FolderCustomizationEntity)

    @Query("DELETE FROM FolderCustomizations WHERE folderId = :folderId")
    suspend fun deleteFolderCustomization(folderId: Long)

    // Smart Folder Rules
    @Query("SELECT * FROM SmartFolderRules")
    fun observeSmartFolderRules(): Flow<List<SmartFolderRuleEntity>>

    @Query("SELECT * FROM SmartFolderRules WHERE folderId = :folderId")
    suspend fun getSmartFolderRule(folderId: Long): SmartFolderRuleEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSmartFolderRule(entity: SmartFolderRuleEntity)

    @Query("DELETE FROM SmartFolderRules WHERE folderId = :folderId")
    suspend fun deleteSmartFolderRule(folderId: Long)

    // Widget Recommendation States
    @Query("SELECT * FROM WidgetRecommendationStates")
    fun observeWidgetRecommendationStates(): Flow<List<WidgetRecommendationStateEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWidgetRecommendationState(entity: WidgetRecommendationStateEntity)

    @RawQuery
    suspend fun checkpoint(supportSQLiteQuery: SupportSQLiteQuery): Int
}
