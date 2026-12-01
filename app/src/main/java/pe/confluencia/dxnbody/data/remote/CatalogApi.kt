package pe.confluencia.dxnbody.data.remote

import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.http.GET
import retrofit2.http.Url
import java.util.concurrent.TimeUnit

/** API remota del catálogo. La URL es configurable desde el panel administrativo. */
interface CatalogApi {
    @GET
    suspend fun fetchCatalog(@Url url: String): CatalogDto

    companion object {
        val json = Json { ignoreUnknownKeys = true; prettyPrint = true; encodeDefaults = true; isLenient = true }

        fun create(): CatalogApi {
            val client = OkHttpClient.Builder()
                .connectTimeout(20, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .build()
            return Retrofit.Builder()
                // Base obligatoria para Retrofit; las peticiones usan la URL completa configurada.
                .baseUrl("https://localhost/")
                .client(client)
                .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
                .build()
                .create(CatalogApi::class.java)
        }
    }
}
