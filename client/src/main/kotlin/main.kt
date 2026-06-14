import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.runBlocking
import okhttp3.Dispatcher
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.scalars.ScalarsConverterFactory

/**
 * 실행 예시
 *   ./gradlew :client:run --args="5 20"   // maxRequestsPerHost=5,  요청 20개 (기본값, 실험 1)
 *   ./gradlew :client:run --args="20 20"  // maxRequestsPerHost=20, 요청 20개 (실험 2)
 *   ./gradlew :client:run --args="1 20"   // maxRequestsPerHost=1,  요청 20개 (실험 3)
 */
fun main() = runBlocking {
    val maxRequestsPerHost: Int? = null
    val requestCount= 20

    println("maxRequestsPerHost=$maxRequestsPerHost, requestCount=$requestCount")

    val dispatcher = Dispatcher().apply {
        maxRequestsPerHost?.let {
            this.maxRequestsPerHost = it
        }
    }

    val okHttpClient = OkHttpClient.Builder()
        .dispatcher(dispatcher)
        .build()

    val retrofit = Retrofit.Builder()
        .baseUrl("http://localhost:8080/")
        .client(okHttpClient)
        .addConverterFactory(ScalarsConverterFactory.create())
        .build()

    val service = retrofit.create(ApiService::class.java)

    val startTime = System.currentTimeMillis()
    fun elapsed() = System.currentTimeMillis() - startTime

    val deferreds = (1..requestCount).map { id ->
        async {
            val result = service.download(id)  // 실제 요청 완료 후
            println("[${elapsed()}ms] #$id 요청 완료")
            result
        }
    }

    deferreds.awaitAll()
    println("전체 완료: ${elapsed()}ms")
}