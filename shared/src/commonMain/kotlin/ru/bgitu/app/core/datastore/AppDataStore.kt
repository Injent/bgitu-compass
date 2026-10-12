package ru.bgitu.app.core.datastore

import kotlinx.coroutines.flow.Flow

expect interface AppDataStore<T> {
    val data: Flow<T>
    suspend fun updateData(transform: suspend (T) -> T): T
}
