package com.catchup.app

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView

class PlayerActivity : AppCompatActivity() {

    private var player: ExoPlayer? = null
    private lateinit var playerView: PlayerView
    private lateinit var layoutExtracting: LinearLayout
    private lateinit var tvPlayerStatus: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_player)

        playerView = findViewById(R.id.playerView)
        layoutExtracting = findViewById(R.id.layoutExtracting)
        tvPlayerStatus = findViewById(R.id.tvPlayerStatus)
        val btnClose: Button = findViewById(R.id.btnClosePlayer)
        val btnLogin: Button = findViewById(R.id.btnPlayerLogin)
        val title = intent.getStringExtra("TITLE") ?: "حلقة مختارة"
        val streamUrl = intent.getStringExtra("STREAM_URL") ?: intent.getStringExtra("PAGE_URL") ?: ""

        btnClose.setOnClickListener { finish() }
        btnLogin.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
        }

        if (streamUrl.isBlank()) {
            tvPlayerStatus.text = "$title — لا يوجد رابط فيديو مباشر متاح حالياً"
            return
        }

        startVideoPlayer(title, streamUrl)
    }

    private fun startVideoPlayer(title: String, streamUrl: String) {
        try {
            tvPlayerStatus.text = "جاري تشغيل: $title"
            player?.release()
            player = ExoPlayer.Builder(this).build().also { exo ->
                playerView.player = exo
                exo.addListener(object : Player.Listener {
                    override fun onPlaybackStateChanged(playbackState: Int) {
                        if (playbackState == Player.STATE_READY || playbackState == Player.STATE_BUFFERING) {
                            layoutExtracting.visibility = View.GONE
                            playerView.visibility = View.VISIBLE
                        }
                    }

                    override fun onPlayerError(error: PlaybackException) {
                        layoutExtracting.visibility = View.VISIBLE
                        playerView.visibility = View.GONE
                        tvPlayerStatus.text = "تعذر تشغيل البث المباشر (${error.errorCodeName})"
                    }
                })
                exo.setMediaItem(MediaItem.fromUri(Uri.parse(streamUrl)))
                exo.prepare()
                exo.playWhenReady = true
            }
        } catch (_: Exception) {
            tvPlayerStatus.text = "حدث خطأ أثناء تهيئة مشغل الفيديو"
        }
    }

    override fun onStop() {
        super.onStop()
        player?.release()
        player = null
    }

    override fun onDestroy() {
        player?.release()
        player = null
        super.onDestroy()
    }
}
