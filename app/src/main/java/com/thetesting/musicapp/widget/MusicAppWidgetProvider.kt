package com.thetesting.musicapp.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.widget.RemoteViews
import com.thetesting.musicapp.MainActivity
import com.thetesting.musicapp.R
import com.thetesting.musicapp.player.MusicPlaybackService
import com.thetesting.musicapp.player.PlaybackState

class MusicAppWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        val views = buildRemoteViews(
            context = context,
            title = lastTitle ?: "MySmile",
            artist = lastArtist ?: "Ketuk untuk memutar musik",
            isPlaying = lastIsPlaying,
            coverBitmap = lastCover
        )
        for (appWidgetId in appWidgetIds) {
            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }

    companion object {
        @Volatile
        private var lastTitle: String? = null
        @Volatile
        private var lastArtist: String? = null
        @Volatile
        private var lastIsPlaying: Boolean = false
        @Volatile
        private var lastCover: Bitmap? = null

        fun updateAllWidgets(
            context: Context,
            playbackState: PlaybackState,
            coverBitmap: Bitmap?
        ) {
            val song = playbackState.currentSong
            lastTitle = song?.title ?: "MySmile"
            lastArtist = song?.artist ?: "Ketuk untuk memutar musik"
            lastIsPlaying = playbackState.isPlaying
            lastCover = coverBitmap

            val manager = AppWidgetManager.getInstance(context)
            val component = ComponentName(context, MusicAppWidgetProvider::class.java)
            val ids = manager.getAppWidgetIds(component)
            if (ids.isEmpty()) return

            val views = buildRemoteViews(
                context = context,
                title = lastTitle ?: "MySmile",
                artist = lastArtist ?: "Ketuk untuk memutar musik",
                isPlaying = lastIsPlaying,
                coverBitmap = lastCover
            )
            manager.updateAppWidget(ids, views)
        }

        private fun buildRemoteViews(
            context: Context,
            title: String,
            artist: String,
            isPlaying: Boolean,
            coverBitmap: Bitmap?
        ): RemoteViews {
            val views = RemoteViews(context.packageName, R.layout.widget_music_player)
            views.setTextViewText(R.id.widget_title, title)
            views.setTextViewText(R.id.widget_artist, artist)

            if (coverBitmap != null) {
                views.setImageViewBitmap(R.id.widget_cover, coverBitmap)
            } else {
                views.setImageViewResource(R.id.widget_cover, R.drawable.default_music_cover)
            }

            views.setImageViewResource(
                R.id.widget_play_pause,
                if (isPlaying) R.drawable.ic_widget_pause else R.drawable.ic_widget_play
            )

            val openIntent = PendingIntent.getActivity(
                context,
                10,
                Intent(context, MainActivity::class.java),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_root, openIntent)

            views.setOnClickPendingIntent(
                R.id.widget_prev,
                servicePendingIntent(context, MusicPlaybackService.ACTION_PREV, 11)
            )
            views.setOnClickPendingIntent(
                R.id.widget_play_pause,
                servicePendingIntent(context, MusicPlaybackService.ACTION_PLAY_PAUSE, 12)
            )
            views.setOnClickPendingIntent(
                R.id.widget_next,
                servicePendingIntent(context, MusicPlaybackService.ACTION_NEXT, 13)
            )

            return views
        }

        private fun servicePendingIntent(context: Context, action: String, reqCode: Int): PendingIntent {
            val intent = Intent(context, MusicPlaybackService::class.java).apply { this.action = action }
            return PendingIntent.getService(
                context,
                reqCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        }
    }
}
