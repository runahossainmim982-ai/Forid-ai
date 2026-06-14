package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ChannelRepository
import com.example.data.SportChannel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class ChannelViewModel(private val repository: ChannelRepository) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow("All")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    private val _selectedChannel = MutableStateFlow<SportChannel?>(null)
    val selectedChannel: StateFlow<SportChannel?> = _selectedChannel.asStateFlow()

    // Recent played streams tracker
    private val _recentlyPlayed = MutableStateFlow<List<SportChannel>>(emptyList())
    val recentlyPlayed: StateFlow<List<SportChannel>> = _recentlyPlayed.asStateFlow()

    init {
        viewModelScope.launch {
            repository.seedDatabaseIfEmpty()
            
            // Wait for a short moment or listen to channels flow to load
            repository.allChannels.collectLatest { channels ->
                if (channels.isNotEmpty() && _selectedChannel.value == null) {
                    _selectedChannel.value = channels.firstOrNull()
                }
            }
        }
    }

    val favorites: StateFlow<List<SportChannel>> = repository.favoriteChannels
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allChannels: StateFlow<List<SportChannel>> = repository.allChannels
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val filteredChannels: StateFlow<List<SportChannel>> = combine(
        repository.allChannels,
        _searchQuery,
        _selectedCategory,
        favorites
    ) { channels, query, category, favs ->
        var result = if (category == "Favorites") {
            favs
        } else if (category != "All") {
            channels.filter { it.category == category }
        } else {
            channels
        }

        if (query.isNotEmpty()) {
            result = result.filter { 
                it.name.contains(query, ignoreCase = true) || 
                it.category.contains(query, ignoreCase = true)
            }
        }

        result
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun setSelectedCategory(category: String) {
        _selectedCategory.value = category
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun playChannel(channel: SportChannel) {
        _selectedChannel.value = channel
        // Update recently played
        val currentRecents = _recentlyPlayed.value.toMutableList()
        currentRecents.remove(channel)
        currentRecents.add(0, channel)
        if (currentRecents.size > 10) {
            currentRecents.removeAt(currentRecents.size - 1)
        }
        _recentlyPlayed.value = currentRecents
    }

    fun toggleFavorite(channel: SportChannel) {
        viewModelScope.launch {
            val isCurrentlyFavorite = channel.isFavorite
            repository.toggleFavorite(channel.id, !isCurrentlyFavorite)
            
            // Synchronize selected channel details
            if (_selectedChannel.value?.id == channel.id) {
                _selectedChannel.value = _selectedChannel.value?.copy(isFavorite = !isCurrentlyFavorite)
            }
        }
    }

    fun addCustomChannel(name: String, url: String, category: String) {
        viewModelScope.launch {
            val finalCategory = if (category.isBlank()) "Custom Added" else category
            val newChannel = SportChannel(
                name = name,
                url = url,
                category = finalCategory,
                isUserAdded = true
            )
            repository.addChannel(newChannel)
        }
    }

    fun deleteCustomChannel(channel: SportChannel) {
        viewModelScope.launch {
            repository.deleteChannel(channel)
            if (_selectedChannel.value?.id == channel.id) {
                _selectedChannel.value = null
            }
        }
    }
}
