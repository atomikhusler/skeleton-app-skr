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

    @Query("SELECT * FROM sample_items ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<SampleItem>>
}
