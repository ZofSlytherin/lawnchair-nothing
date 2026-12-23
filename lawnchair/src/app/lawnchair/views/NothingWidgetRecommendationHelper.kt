package app.lawnchair.views

import android.content.Context
import app.lawnchair.data.AppDatabase
import app.lawnchair.data.nothing.WidgetRecommendationStateEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class NothingWidgetRecommendationHelper(context: Context) {

    private val nothingDao = AppDatabase.INSTANCE.get(context).nothingDao()

    fun observeDismissedComponents(): Flow<Set<String>> =
        nothingDao.observeWidgetRecommendationStates().map { states ->
            states.filter { it.dismissed }.mapTo(mutableSetOf()) { it.providerComponent }
        }

    suspend fun dismissRecommendation(providerComponent: String) {
        nothingDao.upsertWidgetRecommendationState(
            WidgetRecommendationStateEntity(
                providerComponent = providerComponent,
                dismissed = true,
                lastUsedAt = System.currentTimeMillis(),
            ),
        )
    }

    suspend fun recordWidgetUsed(providerComponent: String) {
        nothingDao.upsertWidgetRecommendationState(
            WidgetRecommendationStateEntity(
                providerComponent = providerComponent,
                dismissed = false,
                lastUsedAt = System.currentTimeMillis(),
            ),
        )
    }
}
