package com.example.automotive.music

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class MainViewModel : ViewModel() {

    private val _mediaItems = MutableStateFlow<List<android.support.v4.media.MediaBrowserCompat.MediaItem>>(emptyList())
    val mediaItems: StateFlow<List<android.support.v4.media.MediaBrowserCompat.MediaItem>> = _mediaItems

    fun updateMediaItems(mediaItems: List<android.support.v4.media.MediaBrowserCompat.MediaItem>) {
        viewModelScope.launch {
            _mediaItems.emit(mediaItems)
        }
    }
}
