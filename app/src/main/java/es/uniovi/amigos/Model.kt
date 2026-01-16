package es.uniovi.amigos

// PEGA ESTO AQUÍ:
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PUT
import retrofit2.http.Path

data class Amigo(
    val id: Int,
    val name: String,
    val surname: String? = null, // Puede ser nulo
    val lat: Double,
    val lon: Double,
    val email: String? = null
)

interface AmigosApiService {
    @GET("/api/amigos") // La ruta de tu servidor Flask
    suspend fun listAmigos(): List<Amigo>

    @PUT("/api/amigo/{id}") // Para actualizar tu posición luego
    suspend fun updateAmigo(@Path("id") id: String, @Body amigo: Amigo)
}

object RetrofitClient {
    // ¡OJO! Aquí tienes que poner TU URL de ngrok (https://....ngrok-free.app)
    // No uses localhost ni 10.0.2.2 porque ngrok te da una URL pública.
    private const val BASE_URL = "https://unpoeticized-dilan-unspared.ngrok-free.dev/"

    val api: AmigosApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(AmigosApiService::class.java)
    }
}