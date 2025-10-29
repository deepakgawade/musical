package com.example.automotive.music

import android.os.Bundle
import android.service.media.MediaBrowserService
import androidx.media.MediaBrowserServiceCompat
import android.support.v4.media.MediaBrowserCompat
import android.support.v4.media.session.MediaSessionCompat
import android.support.v4.media.session.PlaybackStateCompat

private const val LOG_TAG = "MusicService"
private const val MY_MEDIA_ROOT_ID = "media_root_id"
private const val MY_EMPTY_MEDIA_ROOT_ID = "empty_root_id"

class MusicService : MediaBrowserServiceCompat() {

    private var mediaSession: MediaSessionCompat? = null
    private lateinit var musicPlayer: MusicPlayer

    override fun onCreate() {
        super.onCreate()
        musicPlayer = MusicPlayer(this)

        // Create a MediaSessionCompat
        mediaSession = MediaSessionCompat(baseContext, LOG_TAG).apply {

            // Set an initial PlaybackState with ACTION_PLAY, so media buttons can start the player
            val stateBuilder = PlaybackStateCompat.Builder()
                .setActions(
                    PlaybackStateCompat.ACTION_PLAY or PlaybackStateCompat.ACTION_PLAY_PAUSE
                )
            setPlaybackState(stateBuilder.build())

            // MySessionCallback() has methods that handle callbacks from a media controller
            setCallback(MySessionCallback())

            // Set the session's token so that client apps can communicate with it.
            setSessionToken(sessionToken)
        }
    }

    override fun onGetRoot(
        clientPackageName: String,
        clientUid: Int,
        rootHints: Bundle?
    ): BrowserRoot? {
        // (Optional) Control the level of access for the specified package name.
        // You'll need to write your own logic to do this.
        return if (allowBrowsing(clientPackageName, clientUid)) {
            // Returns a root ID that clients can use with onLoadChildren() to retrieve
            // the content hierarchy.
            BrowserRoot(MY_MEDIA_ROOT_ID, null)
        } else {
            // Clients can connect, but this BrowserRoot is an empty hierachy
            // so onLoadChildren returns nothing. This disables browsing, but still
            // allows playback.
            BrowserRoot(MY_EMPTY_MEDIA_ROOT_ID, null)
        }
    }

    override fun onLoadChildren(
        parentMediaId: String,
        result: Result<List<MediaBrowserCompat.MediaItem>>
    ) {
        //  Browsing not supported yet, return an empty list
        if (MY_EMPTY_MEDIA_ROOT_ID == parentMediaId) {
            result.sendResult(null)
            return
        }

        // Assume for now that parentMediaId is the root ID that we sent in onGetRoot()
        // and retrieve the media items to display here.
        val mediaItems = mutableListOf<MediaBrowserCompat.MediaItem>()

        // Add a sample song
        val metadata = android.support.v4.media.MediaMetadataCompat.Builder()
            .putString(android.support.v4.media.MediaMetadataCompat.METADATA_KEY_MEDIA_ID, "sample")
            .putString(android.support.v4.media.MediaMetadataCompat.METADATA_KEY_TITLE, "Sample Song")
            .putString(android.support.v4.media.MediaMetadataCompat.METADATA_KEY_ARTIST, "Sample Artist")
            .putString(android.support.v4.media.MediaMetadataCompat.METADATA_KEY_ALBUM, "Sample Album")
            .putLong(android.support.v4.media.MediaMetadataCompat.METADATA_KEY_DURATION, 120000)
            .build()
        mediaItems.add(
            MediaBrowserCompat.MediaItem(
                metadata.description,
                MediaBrowserCompat.MediaItem.FLAG_PLAYABLE
            )
        )

        // Check if this is the root menu:
        if (MY_MEDIA_ROOT_ID == parentMediaId) {
            // Build the MediaItem objects for the top level,
            // and put them in the mediaItems list...
        } else {
            // Examine the passed parentMediaId to see which submenu we're at,
            // and put the children of that menu in the mediaItems list...
        }
        result.sendResult(mediaItems)
    }

    private fun allowBrowsing(clientPackageName: String, clientUid: Int): Boolean {
        return true
    }

    private inner class MySessionCallback : MediaSessionCompat.Callback() {
        override fun onPlay() {
            musicPlayer.play()
        }

        override fun onPause() {
            musicPlayer.pause()
        }
    }
}
