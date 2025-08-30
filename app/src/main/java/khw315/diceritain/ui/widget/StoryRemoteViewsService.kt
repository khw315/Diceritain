package khw315.diceritain.ui.widget

import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import android.widget.RemoteViewsService
import khw315.diceritain.R
import khw315.diceritain.data.remote.response.story.ListStoryItem
import khw315.diceritain.ui.detail.DetailActivity

/**
 * Supplies [RemoteViews] for the [StoryStackWidget]'s [android.widget.StackView].
 */
class StoryRemoteViewsService : RemoteViewsService() {
    override fun onGetViewFactory(intent: Intent): RemoteViewsFactory =
        StackRemoteViewsFactory(this)
}

/**
 * Factory that converts a cached list of stories into widget item views.
 */
private class StackRemoteViewsFactory(private val context: Context) : RemoteViewsService.RemoteViewsFactory {
    private val widgetStories = ArrayList<Pair<ListStoryItem, android.graphics.Bitmap?>>()

    override fun onCreate() { /* no-op */ }

    override fun onDataSetChanged() {
        widgetStories.clear()
        val storyItems = StoryWidgetRepository.getStories()
        storyItems.forEach { storyItem ->
            val bitmap = try {
                com.bumptech.glide.Glide.with(context)
                    .asBitmap()
                    .load(storyItem.photoUrl)
                    .submit(512, 512)
                    .get()
            } catch (_: Exception) {
                null
            }
            widgetStories.add(storyItem to bitmap)
        }
    }

    override fun onDestroy() {
        widgetStories.clear()
    }

    override fun getCount(): Int = widgetStories.size

    override fun getViewAt(position: Int): RemoteViews {
        val (story, bitmap) = widgetStories[position]
        val rv = RemoteViews(context.packageName, R.layout.widget_story_item)

        if (bitmap != null) {
            rv.setImageViewBitmap(R.id.image_view, bitmap)
        } else {
            rv.setImageViewResource(R.id.image_view, R.drawable.ic_logo)
        }

        // Bind the text fields to the story content.
        rv.setTextViewText(R.id.tv_name, story.name)
        rv.setTextViewText(R.id.tv_desc, story.description)

        // Fill in the story ID so the pending intent launched by the widget item knows what to show.
        val fillInIntent = Intent().apply {
            putExtra(DetailActivity.EXTRA_ID, story.id)
        }
        rv.setOnClickFillInIntent(R.id.widget_item, fillInIntent)

        return rv
    }

    override fun getLoadingView(): RemoteViews? = null

    override fun getViewTypeCount(): Int = 1

    override fun getItemId(position: Int): Long = widgetStories[position].first.id?.hashCode()?.toLong() ?: position.toLong()

    override fun hasStableIds(): Boolean = true
}
