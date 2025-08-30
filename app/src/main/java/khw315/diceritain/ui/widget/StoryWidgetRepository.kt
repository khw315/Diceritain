package khw315.diceritain.ui.widget

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import khw315.diceritain.R
import khw315.diceritain.data.local.pref.UserPreference
import khw315.diceritain.data.local.pref.dataStore
import khw315.diceritain.data.remote.response.story.ListStoryItem
import khw315.diceritain.data.remote.retrofit.ApiConfig
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

/**
 * Repository used by the widget to fetch and cache story data.
 */
object StoryWidgetRepository {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    @Volatile
    private var stories: List<ListStoryItem> = emptyList()
    @Volatile
    private var started = false

    /** Begin observing login state so the widget refreshes when the user logs in/out. */
    fun start(context: Context) {
        if (started) return
        started = true

        val pref = UserPreference.getInstance(context.dataStore)
        scope.launch {
            pref.isUserLoggedIn().collect { loggedIn ->
                if (loggedIn) {
                    refreshInternal(context, pref)
                } else {
                    stories = emptyList()
                    notifyWidgets(context)
                }
            }
        }
    }

    /** Returns the last cached stories. */
    fun getStories(): List<ListStoryItem> = stories

    /** Force a refresh, e.g. when the widget updates. */
    fun refresh(context: Context) {
        val pref = UserPreference.getInstance(context.dataStore)
        refreshInternal(context, pref)
    }

    private fun refreshInternal(context: Context, pref: UserPreference) {
        scope.launch {
            // Fetch stories; swallow any errors by returning an empty list.
            stories = try {
                ApiConfig.getApiService(pref).getStories(page = 1, size = 20).listStory
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                android.util.Log.e("StoryWidgetRepository", "Failed to refresh stories", e)
                emptyList()
            }

            notifyWidgets(context)
        }
    }

    private fun notifyWidgets(context: Context) {
        // Inform all instances of the widget that their data has changed.
        val mgr = AppWidgetManager.getInstance(context)
        val ids = mgr.getAppWidgetIds(ComponentName(context, StoryStackWidget::class.java))
        mgr.notifyAppWidgetViewDataChanged(ids, R.id.stack_view)
    }
}
