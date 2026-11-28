package ru.bgitu.app.core.data.profkom

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import ru.bgitu.app.core.datastore.AppDataStore
import ru.bgitu.app.core.datastore.model.UserPrefs
import ru.bgitu.app.core.network.service.CompassApi

class ProfkomRepository(
    private val dataStore: AppDataStore<UserPrefs>,
    private val service: CompassApi,
) {
    val config = dataStore.data
        .map { it.profkomConfig?.also { config -> config.validate() } }
        .distinctUntilChanged()

    private val _refreshError = MutableStateFlow<Throwable?>(null)
    val refreshError = _refreshError.asStateFlow()

    suspend fun refresh(): Result<Unit> = try {
        val config = service.getProfkomConfig()
        config.validate()
        dataStore.updateData { it.copy(profkomConfig = config) }
        _refreshError.value = null
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        _refreshError.value = e
        Result.failure(e)
    }
}
