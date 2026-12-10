package com.segue.app.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.view.View
import android.widget.RemoteViews
import com.segue.app.R
import com.segue.app.service.SegueService
import com.segue.app.ui.Describe
import com.segue.app.ui.MainActivity
import com.segue.engine.EngineState

/**
 * Home-screen widget: where the music is right now, with play/pause and "Move here".
 * RemoteViews only; buttons go to the running foreground service, or open the app when Segue is off.
 */
class NowPlayingWidget : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        manager.updateAppWidget(ids, render(context, SegueService.current?.lastState))
    }

    companion object {
        fun refresh(context: Context, state: EngineState?) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(ComponentName(context, NowPlayingWidget::class.java))
            if (ids.isNotEmpty()) manager.updateAppWidget(ids, render(context, state))
        }

        private fun render(context: Context, s: EngineState?): RemoteViews {
            val v = RemoteViews(context.packageName, R.layout.widget_now_playing)
            val open = PendingIntent.getActivity(
                context, 0, Intent(context, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE,
            )
            v.setOnClickPendingIntent(R.id.widget_root, open)
            if (s == null) {
                v.setTextViewText(R.id.widget_headline, context.getString(R.string.widget_off))
                v.setTextViewText(R.id.widget_detail, context.getString(R.string.widget_off_detail))
                v.setViewVisibility(R.id.widget_play, View.GONE)
                v.setViewVisibility(R.id.widget_pull, View.GONE)
                return v
            }
            val where = Describe.where(s)
            v.setTextViewText(R.id.widget_headline, Describe.headline(s))
            val connected = s.peers.count { it.connected }
            v.setTextViewText(R.id.widget_detail, context.getString(R.string.widget_connected, connected, s.peers.size))
            v.setViewVisibility(R.id.widget_play, View.VISIBLE)
            v.setImageViewResource(R.id.widget_play, if (s.playing) R.drawable.widget_pause else R.drawable.widget_play)
            v.setContentDescription(R.id.widget_play, context.getString(if (s.playing) R.string.widget_pause else R.string.widget_play))
            v.setOnClickPendingIntent(R.id.widget_play, service(context, 1, SegueService.ACTION_PLAY_PAUSE))
            val elsewhere = where == Describe.Where.ELSEWHERE || where == Describe.Where.PAUSED_ELSEWHERE
            v.setViewVisibility(R.id.widget_pull, if (elsewhere) View.VISIBLE else View.GONE)
            v.setOnClickPendingIntent(R.id.widget_pull, service(context, 2, SegueService.ACTION_PULL))
            return v
        }

        private fun service(context: Context, code: Int, action: String) = PendingIntent.getService(
            context, code, Intent(context, SegueService::class.java).setAction(action), PendingIntent.FLAG_IMMUTABLE,
        )
    }
}
