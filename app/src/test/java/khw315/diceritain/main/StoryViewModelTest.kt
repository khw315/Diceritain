package khw315.diceritain.main

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.paging.AsyncPagingDataDiffer
import androidx.paging.PagingData
import androidx.paging.PagingSource
import androidx.paging.PagingState
import androidx.recyclerview.widget.ListUpdateCallback
import khw315.diceritain.DataDummy
import khw315.diceritain.MainDispatcherRule
import khw315.diceritain.data.Repository
import khw315.diceritain.data.remote.response.story.ListStoryItem
import khw315.diceritain.getOrAwaitValue
import khw315.diceritain.ui.adapter.StoryAdapter
import khw315.diceritain.ui.main.StoryViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito
import org.mockito.junit.MockitoJUnitRunner

/**
 * Unit tests for [StoryViewModel].
 *
 * The tests use a mocked [Repository] and replace the main dispatcher
 * with [MainDispatcherRule] to ensure synchronous execution.
 */
@ExperimentalCoroutinesApi
@RunWith(MockitoJUnitRunner::class)
class StoryViewModelTest {
    @get:Rule
    val instantExecutorRule = InstantTaskExecutorRule()

    @get:Rule
    val mainDispatcherRules = MainDispatcherRule()

    private lateinit var storyViewModel: StoryViewModel

    @Mock
    private lateinit var storyRepository: Repository

    @Before
    fun setUp() {
        // Default stubs for repository methods that are called on initialization.
        Mockito.`when`(storyRepository.isUserLoggedIn()).thenReturn(flowOf(false))
        Mockito.`when`(storyRepository.getDarkMode()).thenReturn(flowOf(false))
        Mockito.`when`(storyRepository.getLanguage()).thenReturn(flowOf("en"))
    }

    @Test
    fun `when Get Stories Should Not Null and Return Data`() = runTest {
        // Arrange dummy data and mock repository response.
        val dummyStoryItems = DataDummy.generateDummyStoryResponse()
        val data: PagingData<ListStoryItem> = StoryPagingSource.snapshot(dummyStoryItems)
        Mockito.`when`(storyRepository.getStories()).thenReturn(flowOf(data))

        // Act - collect stories from the view model.
        storyViewModel = StoryViewModel(storyRepository)
        val actualStories: PagingData<ListStoryItem> = storyViewModel.stories.first()
        val differ = createDiffer()
        differ.submitData(actualStories)

        // Assert - list should contain the dummy data.
        Assert.assertNotNull(differ.snapshot())
        Assert.assertEquals(dummyStoryItems.size, differ.snapshot().size)
        Assert.assertEquals(dummyStoryItems[0], differ.snapshot()[0])
    }

    @Test
    fun `when Get Stories Empty Should Return No Data`() = runTest {
        // Arrange repository to return an empty list.
        val data: PagingData<ListStoryItem> = PagingData.from(emptyList())
        Mockito.`when`(storyRepository.getStories()).thenReturn(flowOf(data))

        // Act
        storyViewModel = StoryViewModel(storyRepository)
        val actualStories: PagingData<ListStoryItem> = storyViewModel.stories.first()
        val differ = createDiffer()
        differ.submitData(actualStories)

        // Assert
        Assert.assertEquals(0, differ.snapshot().size)
    }

    @Test
    fun `when user is logged in should return true`() {
        val expectedLoginStatus = true
        Mockito.`when`(storyRepository.isUserLoggedIn()).thenReturn(flowOf(expectedLoginStatus))
        Mockito.`when`(storyRepository.getStories()).thenReturn(flowOf(PagingData.empty()))

        storyViewModel = StoryViewModel(storyRepository)
        val actualLoginStatus = storyViewModel.isLogin.getOrAwaitValue()

        Assert.assertNotNull(actualLoginStatus)
        Assert.assertEquals(expectedLoginStatus, actualLoginStatus)
    }

    @Test
    fun `when user is not logged in should return false`() {
        val expectedLoginStatus = false
        Mockito.`when`(storyRepository.isUserLoggedIn()).thenReturn(flowOf(expectedLoginStatus))
        Mockito.`when`(storyRepository.getStories()).thenReturn(flowOf(PagingData.empty()))

        storyViewModel = StoryViewModel(storyRepository)
        val actualLoginStatus = storyViewModel.isLogin.getOrAwaitValue()

        Assert.assertNotNull(actualLoginStatus)
        Assert.assertEquals(expectedLoginStatus, actualLoginStatus)
    }
}

/**
 * Helper [PagingSource] implementation used to create static [PagingData] for tests.
 */
class StoryPagingSource : PagingSource<Int, ListStoryItem>() {
    companion object {
        fun snapshot(items: List<ListStoryItem>): PagingData<ListStoryItem> {
            return PagingData.from(items)
        }
    }

    override fun getRefreshKey(state: PagingState<Int, ListStoryItem>): Int? = null

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, ListStoryItem> {
        return LoadResult.Page(emptyList(), prevKey = null, nextKey = null)
    }
}

/**
 * No-op [ListUpdateCallback] for use with [AsyncPagingDataDiffer] in tests.
 */
val noopListUpdateCallback = object : ListUpdateCallback {
    override fun onInserted(position: Int, count: Int) {}
    override fun onRemoved(position: Int, count: Int) {}
    override fun onMoved(fromPosition: Int, toPosition: Int) {}
    override fun onChanged(position: Int, count: Int, payload: Any?) {}
}

private fun createDiffer() = AsyncPagingDataDiffer(
    diffCallback = StoryAdapter.DIFF_CALLBACK,
    updateCallback = noopListUpdateCallback,
    workerDispatcher = Dispatchers.Main,
)

