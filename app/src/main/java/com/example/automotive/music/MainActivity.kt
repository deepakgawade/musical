package com.example.automotive.music

import android.content.ComponentName
import android.os.Bundle
import android.support.v4.media.MediaBrowserCompat
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.Button
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.automotive.music.ui.theme.AutomotiveMusicTheme

class MainActivity : ComponentActivity() {
    private lateinit var mediaBrowser: MediaBrowserCompat
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mediaBrowser = MediaBrowserCompat(
            this,
            ComponentName(this, MusicService::class.java),
            connectionCallbacks,
            null // optional Bundle
        )
        setContent {
            AutomotiveMusicTheme {
                // A surface container using the 'background' color from the theme
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colors.background
                ) {
                    SongList(viewModel)
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        mediaBrowser.connect()
    }

    override fun onStop() {
        super.onStop()
        mediaBrowser.disconnect()
    }

    private val connectionCallbacks = object : MediaBrowserCompat.ConnectionCallback() {
        override fun onConnected() {
            // Get the token for the MediaSession
            mediaBrowser.sessionToken.also { token ->
                // Create a MediaControllerCompat
                val mediaController = android.support.v4.media.session.MediaControllerCompat(
                    this@MainActivity, // Context
                    token
                )

                // Save the controller
                android.support.v4.media.session.MediaControllerCompat.setMediaController(this@MainActivity, mediaController)
            }
            mediaBrowser.subscribe(mediaBrowser.root, subscriptionCallback)
        }

        override fun onConnectionSuspended() {
            // The Service has crashed. Disable transport controls until it automatically reconnects
        }

        override fun onConnectionFailed() {
            // The Service has refused our connection
        }
    }

    private val subscriptionCallback = object : MediaBrowserCompat.SubscriptionCallback() {
        override fun onChildrenLoaded(
            parentId: String,
            children: MutableList<android.support.v4.media.MediaBrowserCompat.MediaItem>
        ) {
            viewModel.updateMediaItems(children)
        }
    }
}

@Composable
fun SongList(viewModel: MainViewModel) {
    val mediaItems = viewModel.mediaItems.collectAsState().value
    val context = LocalContext.current
    LazyColumn {
        items(mediaItems) { item ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .clickable {
                        val mediaController = android.support.v4.media.session.MediaControllerCompat.getMediaController(findActivity(context))
                        mediaController.transportControls.playFromMediaId(item.mediaId, null)
                    }
            ) {
                Text(text = item.description.title.toString())
                Text(text = item.description.subtitle.toString())
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun DefaultPreview() {
    AutomotiveMusicTheme {
        //Greeting("Android")
    }
}
