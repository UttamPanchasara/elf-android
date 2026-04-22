package `in`.yoursoft.square.data.paging

import androidx.paging.PagingSource
import com.squareup.moshi.Moshi
import `in`.yoursoft.square.data.remote.api.GithubApi
import kotlinx.coroutines.test.runTest
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.net.HttpURLConnection

/**
 * Unit tests for [SquareReposPagingSource] using a real Retrofit stack against
 * MockWebServer. Covers the three behaviours the UI depends on:
 *  - first page returns data + `nextKey = page+1`
 *  - a short response (= last page) returns `nextKey = null`
 *  - network/HTTP failures surface as `LoadResult.Error` (not thrown)
 */
class SquareReposPagingSourceTest {

    private lateinit var server: MockWebServer
    private lateinit var api: GithubApi

    @Before
    fun setUp() {
        server = MockWebServer()
        server.start()
        api = Retrofit.Builder()
            .baseUrl(server.url("/"))
            .addConverterFactory(MoshiConverterFactory.create(Moshi.Builder().build()))
            .build()
            .create(GithubApi::class.java)
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    @Test
    fun `first load returns Page with next key when response is full`() = runTest {
        server.enqueue(
            MockResponse()
                .setResponseCode(HttpURLConnection.HTTP_OK)
                .setBody(reposJson(count = PAGE_SIZE)),
        )
        val source = SquareReposPagingSource(api = api, org = "square")

        val result = source.load(refreshParams(loadSize = PAGE_SIZE))

        assertTrue(result is PagingSource.LoadResult.Page)
        val page = result as PagingSource.LoadResult.Page
        assertEquals(PAGE_SIZE, page.data.size)
        assertNull(page.prevKey)
        assertEquals(2, page.nextKey)

        // Sanity-check the request went to /orgs/square/repos with paging params.
        val request = server.takeRequest()
        assertTrue(request.path!!.startsWith("/orgs/square/repos"))
        assertTrue(request.path!!.contains("page=1"))
        assertTrue(request.path!!.contains("per_page=$PAGE_SIZE"))
    }

    @Test
    fun `short response sets next key to null`() = runTest {
        server.enqueue(
            MockResponse()
                .setResponseCode(HttpURLConnection.HTTP_OK)
                .setBody(reposJson(count = PAGE_SIZE - 5)),
        )
        val source = SquareReposPagingSource(api = api, org = "square")

        val result = source.load(appendParams(key = 4, loadSize = PAGE_SIZE))

        val page = result as PagingSource.LoadResult.Page
        assertEquals(PAGE_SIZE - 5, page.data.size)
        assertEquals(3, page.prevKey)
        assertNull(page.nextKey)
    }

    @Test
    fun `http 500 surfaces as Error`() = runTest {
        server.enqueue(MockResponse().setResponseCode(HttpURLConnection.HTTP_INTERNAL_ERROR))
        val source = SquareReposPagingSource(api = api, org = "square")

        val result = source.load(refreshParams(loadSize = PAGE_SIZE))

        assertTrue(result is PagingSource.LoadResult.Error)
    }

    @Test
    fun `network failure surfaces as Error`() = runTest {
        server.shutdown() // simulate no network
        val source = SquareReposPagingSource(api = api, org = "square")

        val result = source.load(refreshParams(loadSize = PAGE_SIZE))

        assertTrue(result is PagingSource.LoadResult.Error)
    }

    private fun refreshParams(loadSize: Int) =
        PagingSource.LoadParams.Refresh<Int>(key = null, loadSize = loadSize, placeholdersEnabled = false)

    private fun appendParams(key: Int, loadSize: Int) =
        PagingSource.LoadParams.Append(key = key, loadSize = loadSize, placeholdersEnabled = false)

    private fun reposJson(count: Int): String {
        val items = (1..count).joinToString(",") { i ->
            """{
              "id": $i,
              "name": "r$i",
              "full_name": "square/r$i",
              "description": "desc $i",
              "stargazers_count": ${i * 10},
              "forks_count": $i,
              "open_issues_count": 0,
              "language": "Kotlin",
              "html_url": "https://example.com/$i",
              "fork": false,
              "owner": { "login": "square", "avatar_url": "https://avatars.example/sq.png" }
            }""".trimIndent()
        }
        return "[$items]"
    }

    private companion object {
        private const val PAGE_SIZE = 20
    }
}
