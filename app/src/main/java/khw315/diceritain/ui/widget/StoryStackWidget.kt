package khw315.diceritain.ui.widget

import android.app.PendingIntent
import android.app.TaskStackBuilder
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.os.Build
import android.widget.RemoteViews
import androidx.core.net.toUri
import khw315.diceritain.R
import khw315.diceritain.ui.detail.DetailActivity
import khw315.diceritain.ui.main.StoryActivity

/**
 * [AppWidgetProvider] that shows a stack of recent stories on the home screen.
 *
 * The widget refreshes its data via [StoryWidgetRepository] and wires up a
 * [RemoteViews] adapter so each item can launch [DetailActivity] when tapped.
 */
class StoryStackWidget : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        // Start observing login state so widget updates when the user signs in/out.
        StoryWidgetRepository.start(context)

        // Trigger a repository refresh so the latest stories are cached in the background.
        StoryWidgetRepository.refresh(context)

        appWidgetIds.forEach { appWidgetId ->
            // Set up the remote adapter that provides the stack items.
            val intent = Intent(context, StoryRemoteViewsService::class.java).apply {
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
                data = toUri(Intent.URI_INTENT_SCHEME).toUri()
            }
            val views = RemoteViews(context.packageName, R.layout.widget_story).apply {
                setRemoteAdapter(R.id.stack_view, intent)
                setEmptyView(R.id.stack_view, R.id.empty_view)
            }

            val flags = PendingIntent.FLAG_UPDATE_CURRENT or
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) PendingIntent.FLAG_MUTABLE else 0

            // Prepare a back-stack-aware pending intent so tapping an item opens its detail screen.
            val clickIntent = Intent(context, DetailActivity::class.java)
            val pending: PendingIntent = TaskStackBuilder.create(context).run {
                addNextIntentWithParentStack(clickIntent)
                getPendingIntent(appWidgetId, flags)
            }
            views.setPendingIntentTemplate(R.id.stack_view, pending)

            // Open the main story list when the widget is empty and tapped.
            val openAppPending: PendingIntent = TaskStackBuilder.create(context).run {
                addNextIntentWithParentStack(Intent(context, StoryActivity::class.java))
                getPendingIntent(-appWidgetId, flags)
            }
            views.setOnClickPendingIntent(R.id.empty_view, openAppPending)

            // Update the widget with the populated remote views.
            appWidgetManager.updateAppWidget(appWidgetId, views)
        }

        super.onUpdate(context, appWidgetManager, appWidgetIds)
    }
}
