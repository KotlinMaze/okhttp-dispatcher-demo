import retrofit2.http.GET
import retrofit2.http.Path

interface ApiService {
    @GET("download/{id}")
    suspend fun download(@Path("id") id: Int): String
}