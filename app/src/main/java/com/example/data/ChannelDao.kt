package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface ChannelDao {
    @Query("SELECT * FROM sports_channels ORDER BY category ASC, name ASC")
    fun getAllChannels(): Flow<List<SportChannel>>

    @Query("SELECT * FROM sports_channels WHERE isFavorite = 1 ORDER BY name ASC")
    fun getFavoriteChannels(): Flow<List<SportChannel>>

    @Query("SELECT COUNT(*) FROM sports_channels")
    suspend fun getChannelCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChannel(channel: SportChannel): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChannels(channels: List<SportChannel>)

    @Update
    suspend fun updateChannel(channel: SportChannel)

    @Delete
    suspend fun deleteChannel(channel: SportChannel)

    @Query("UPDATE sports_channels SET isFavorite = :isFav WHERE id = :channelId")
    suspend fun updateFavoriteStatus(channelId: Int, isFav: Boolean)
}
