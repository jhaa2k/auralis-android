package com.auralis.app.player

import android.app.PendingIntent
import android.content.Intent
import com.auralis.app.MainActivity
import androidx.annotation.OptIn
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class PlaybackService : MediaSessionService() {

    private var session: MediaSession? = null

    @OptIn(UnstableApi::class)
    override fun onCreate() {
        super.onCreate()
        val player = ExoPlayer.Builder(this)
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(C.USAGE_MEDIA)
                    .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
                    .build(),
                true
            )
            .setHandleAudioBecomingNoisy(true)
            .build()

        player.addListener(object : Player.Listener {
            override fun onAudioSessionIdChanged(audioSessionId: Int) {
                mutableAudioSessionId.value = audioSessionId
            }
        })
        mutableAudioSessionId.value = player.audioSessionId
        val reopen = PendingIntent.getActivity(this, 11, Intent(this, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP)
        }, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        // Studio's MediaSession is already alive when entering Classic. Media3
        // rejects a second session with the same default ID in this process.
        session = MediaSession.Builder(this, player)
            .setId("auralis-classic-playback")
            .setSessionActivity(reopen)
            .build()
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? = session

    override fun onTaskRemoved(rootIntent: Intent?) {
        val player = session?.player
        if (player == null || !player.playWhenReady || player.mediaItemCount == 0) stopSelf()
    }

    override fun onDestroy() {
        session?.run {
            player.release()
            release()
        }
        session = null
        mutableAudioSessionId.value = 0
        super.onDestroy()
    }

    companion object {
        private val mutableAudioSessionId = MutableStateFlow(0)

        /** Audio session of the running player; the visualizer attaches to this. */
        val audioSessionId: StateFlow<Int> = mutableAudioSessionId
    }
}
