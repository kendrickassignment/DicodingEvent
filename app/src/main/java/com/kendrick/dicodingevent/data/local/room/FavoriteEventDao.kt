package com.kendrick.dicodingevent.data.local.room

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.kendrick.dicodingevent.data.local.entity.FavoriteEvent

@Dao
interface FavoriteEventDao {
    // Primary key + REPLACE guarantees there are never duplicate favorites.
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(event: FavoriteEvent)

    @Query("DELETE FROM favorite_event WHERE id = :id")
    suspend fun deleteById(id: Int)

    @Query("SELECT * FROM favorite_event ORDER BY name ASC")
    fun getAll(): LiveData<List<FavoriteEvent>>

    @Query("SELECT * FROM favorite_event WHERE id = :id")
    fun getById(id: Int): LiveData<FavoriteEvent?>
}
