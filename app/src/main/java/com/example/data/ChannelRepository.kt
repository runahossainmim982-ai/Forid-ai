package com.example.data

import kotlinx.coroutines.flow.Flow

class ChannelRepository(private val channelDao: ChannelDao) {
    val allChannels: Flow<List<SportChannel>> = channelDao.getAllChannels()
    val favoriteChannels: Flow<List<SportChannel>> = channelDao.getFavoriteChannels()

    suspend fun seedDatabaseIfEmpty() {
        if (channelDao.getChannelCount() == 0) {
            channelDao.insertChannels(PredefinedChannels.list)
        }
    }

    suspend fun toggleFavorite(channelId: Int, isFav: Boolean) {
        channelDao.updateFavoriteStatus(channelId, isFav)
    }

    suspend fun addChannel(channel: SportChannel) {
        channelDao.insertChannel(channel)
    }

    suspend fun deleteChannel(channel: SportChannel) {
        channelDao.deleteChannel(channel)
    }
}
