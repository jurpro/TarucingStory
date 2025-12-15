package com.ujanglukmanbdg.tarucingstory.ui.liststories

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.paging.AsyncPagingDataDiffer
import androidx.paging.ExperimentalPagingApi
import androidx.paging.PagingData
import androidx.paging.PagingSource
import androidx.paging.PagingState
import androidx.recyclerview.widget.ListUpdateCallback
import com.ujanglukmanbdg.tarucingstory.utils.MainDispatcherRule
import com.ujanglukmanbdg.tarucingstory.data.local.database.credentials.ListStoryItem
import com.ujanglukmanbdg.tarucingstory.data.local.database.paging.StoryRepository
import com.ujanglukmanbdg.tarucingstory.data.local.model.UserModelStory
import com.ujanglukmanbdg.tarucingstory.utils.DataDummy
import com.ujanglukmanbdg.tarucingstory.utils.adapter.ListStoryAdapter
import com.ujanglukmanbdg.tarucingstory.utils.getOrAwaitValue
import com.ujanglukmanbdg.tarucingstory.utils.helpers.UserPreference
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito
import org.mockito.junit.MockitoJUnitRunner

@ExperimentalCoroutinesApi
@RunWith(MockitoJUnitRunner::class)
class ListStoriesViewModelTest {

    @get:Rule
    val instantExecutorRule = InstantTaskExecutorRule()

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Mock
    private lateinit var storyRepository: StoryRepository

    @Mock
    private lateinit var userPreference: UserPreference

    @Mock
    private lateinit var listStoriesViewModel: ListStoriesViewModel

    @Before
    fun setUp() {
        listStoriesViewModel = ListStoriesViewModel(userPreference, storyRepository)
    }

    @OptIn(ExperimentalPagingApi::class)
    @Test
    fun `when Get List Story Should Not Null and Return Data`() = runTest {
        val loginResponse = DataDummy.generateDummyLoginResponse()
        val fakeUser = UserModelStory(
            userId = loginResponse.loginResult.userId,
            name = loginResponse.loginResult.name,
            token = loginResponse.loginResult.token,
            isLogin = true
        )

        val dummyDataStory = DataDummy.generateDummyStoriesResponse()
        val data: PagingData<ListStoryItem> = StoriesPagingSource.snapshot(dummyDataStory)
        val expectedStory = MutableLiveData<PagingData<ListStoryItem>>()
        expectedStory.value = data

        Mockito.`when`(storyRepository.find(fakeUser.token)).thenReturn(expectedStory)

        val listStoriesViewModel = ListStoriesViewModel(userPreference, storyRepository)
        val actualStory: PagingData<ListStoryItem> = listStoriesViewModel.pagingStory(fakeUser.token).getOrAwaitValue()

        val differ = AsyncPagingDataDiffer(
            diffCallback = ListStoryAdapter.DIFF_CALLBACK,
            updateCallback = noopListUpdateCallback,
            workerDispatcher = Dispatchers.Main,
        )
        differ.submitData(actualStory)

        Assert.assertNotNull(differ.snapshot())
        Assert.assertEquals(dummyDataStory.size, differ.snapshot().size)
        Assert.assertEquals(dummyDataStory[0], differ.snapshot()[0])

    }

    @OptIn(ExperimentalPagingApi::class)
    @Test
    fun `when Get List Story Empty Should Return No Data`() = runTest {
        val loginResponse = DataDummy.generateDummyLoginResponse()
        val fakeUser = UserModelStory(
            userId = loginResponse.loginResult.userId,
            name = loginResponse.loginResult.name,
            token = loginResponse.loginResult.token,
            isLogin = true
        )

        val emptyDataDummy: PagingData<ListStoryItem> = PagingData.from(emptyList())
        val expectedStory = MutableLiveData<PagingData<ListStoryItem>>()
        expectedStory.value = emptyDataDummy

        Mockito.`when`(storyRepository.find(fakeUser.token)).thenReturn(expectedStory)

        val listStoriesViewModel = ListStoriesViewModel(userPreference,storyRepository)//, settingsPreferences)
        val actualStory: PagingData<ListStoryItem> = listStoriesViewModel.pagingStory(fakeUser.token).getOrAwaitValue()
        val differ = AsyncPagingDataDiffer(
            diffCallback = ListStoryAdapter.DIFF_CALLBACK,
            updateCallback = noopListUpdateCallback,
            workerDispatcher = Dispatchers.Main
        )
        differ.submitData(actualStory)

        Assert.assertEquals(0, differ.snapshot().size)
    }
}

class StoriesPagingSource : PagingSource<Int, LiveData<List<ListStoryItem>>>() {
    override fun getRefreshKey(state: PagingState<Int, LiveData<List<ListStoryItem>>>): Int? {
        return 0
    }

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, LiveData<List<ListStoryItem>>> {
        return LoadResult.Page(emptyList(), 0, 1)
    }

    companion object {
        fun snapshot(items: List<ListStoryItem>): PagingData<ListStoryItem> {
            return PagingData.from(items)
        }
    }
}

val noopListUpdateCallback = object : ListUpdateCallback {
    override fun onInserted(position: Int, count: Int) {}
    override fun onRemoved(position: Int, count: Int) {}
    override fun onMoved(fromPosition: Int, toPosition: Int) {}
    override fun onChanged(position: Int, count: Int, payload: Any?) {}
}