package khw315.diceritain.ui.adapter

import android.app.Activity
import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.app.ActivityOptionsCompat
import androidx.core.util.Pair
import androidx.core.view.isVisible
import androidx.paging.PagingDataAdapter
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import khw315.diceritain.data.remote.response.story.ListStoryItem
import khw315.diceritain.databinding.ItemRowStoryBinding
import khw315.diceritain.ui.detail.DetailActivity
import khw315.diceritain.utils.GeocoderHelper

/**
 * RecyclerView adapter backed by [PagingDataAdapter] to display stories.
 *
 * It resolves latitude/longitude into a human readable location using
 * [GeocoderHelper], which caches results so scrolling the list does not spam
 * the `Geocoder` service.
 *
 * Tapping an item navigates to [DetailActivity].
 */
class StoryAdapter : PagingDataAdapter<ListStoryItem, StoryAdapter.ViewHolder>(DIFF_CALLBACK) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemRowStoryBinding
            .inflate(LayoutInflater.from(parent.context), parent, /* attachToParent= */ false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        getItem(position)?.let { holder.bind(it) }
    }

    inner class ViewHolder(private val binding: ItemRowStoryBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: ListStoryItem) = with(binding) {
            // Load the story image
            Glide.with(ivItemPhoto)
                .load(item.photoUrl)
                .centerCrop()
                .into(ivItemPhoto)

            // Fill text views, using empty strings when data is missing
            tvItemName.text = item.name.orEmpty()
            tvDescStory.text  = item.description.orEmpty()

            // Render location above the title when coordinates are available
            val lat = item.lat
            val lon = item.lon
            if (lat != null && lon != null) {
                tvItemLocation.isVisible = true
                // Launch a coroutine so geocoding work runs off the main thread.
                // Results are cached by [GeocoderHelper] to keep this fast even
                // when many items request the same coordinates.
                CoroutineScope(Dispatchers.Main).launch {
                    val address = GeocoderHelper.getAddress(root.context, lat, lon)
                    val country = address?.countryName
                    val location = listOfNotNull(country).joinToString(", ")
                    if (location.isNotEmpty()) {
                        tvItemLocation.text = location
                    } else {
                        tvItemLocation.isVisible = false
                    }
                }
            } else {
                tvItemLocation.isVisible = false
            }

            // Open the detail screen when an item is tapped
            root.setOnClickListener {
                val id = item.id ?: return@setOnClickListener
                val ctx = root.context
                val intent = Intent(ctx, DetailActivity::class.java)
                    .putExtra(DetailActivity.EXTRA_ID, id)

                val activity = ctx as? Activity
                if (activity != null) {
                    val options = ActivityOptionsCompat.makeSceneTransitionAnimation(
                        activity,
                        Pair(ivItemPhoto, "storyPhoto"),
                        Pair(tvItemName, "TitleStory"),
                        Pair(tvDescStory, "DescStory"),
                    )
                    activity.startActivity(intent, options.toBundle())
                } else {
                    ctx.startActivity(intent)
                }
            }
        }

    }

    companion object {
        val DIFF_CALLBACK = object : DiffUtil.ItemCallback<ListStoryItem>() {
            override fun areItemsTheSame(oldItem: ListStoryItem, newItem: ListStoryItem): Boolean =
                oldItem.id == newItem.id

            override fun areContentsTheSame(oldItem: ListStoryItem, newItem: ListStoryItem): Boolean =
                oldItem == newItem
        }
    }
}
