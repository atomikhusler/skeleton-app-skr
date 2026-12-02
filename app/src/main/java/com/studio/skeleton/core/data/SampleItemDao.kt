package com.studio.skeleton.core.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SampleItemDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: SampleItem): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<SampleItem>)

    @Query("SELECT * FROM sample_items ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<SampleItem>>

    @Query("SELECT * FROM sample_items ORDER BY createdAt DESC")
    suspend fun getAll(): List<SampleItem>

    @Query("DELETE FROM sample_items WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM sample_items")
    suspend fun deleteAll()
}
