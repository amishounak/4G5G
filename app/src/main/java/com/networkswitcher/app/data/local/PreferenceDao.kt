package com.networkswitcher.app.data.local

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface PreferenceDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun put(entity: PreferenceEntity)

    @Query("SELECT value FROM preferences WHERE key = :key LIMIT 1")
    suspend fun get(key: String): String?

    @Query("SELECT value FROM preferences WHERE key = :key LIMIT 1")
    fun observe(key: String): LiveData<String?>
}
