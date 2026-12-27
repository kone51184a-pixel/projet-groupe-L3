package com.alikone.myapplication.data.remote

import com.alikone.myapplication.data.local.SessionManager
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Point d'entree unique vers l'API Laravel.
 *
 * 10.0.2.2 = l'ordinateur (localhost du PC) vu depuis l'emulateur Android.
 * Sur un vrai telephone : remplacer par l'adresse IP du PC sur le Wi-Fi (ex. 192.168.1.20)
 * et lancer Laravel avec : php artisan serve --host=0.0.0.0
 */
object RetrofitClient {

    const val BASE_URL = "http://10.0.2.2:8000/api/"

    @Volatile
    private var api: ApiService? = null

    fun api(session: SessionManager): ApiService =
        api ?: synchronized(this) {
            api ?: creer(session).also { api = it }
        }

    private fun creer(session: SessionManager): ApiService {
        val client = OkHttpClient.Builder()
            // Ajoute les en-tetes a CHAQUE requete : JSON + jeton s'il existe
            .addInterceptor { chain ->
                val requete = chain.request().newBuilder()
                    .header("Accept", "application/json")
                    .apply { session.token?.let { header("Authorization", "Bearer $it") } }
                    .build()
                chain.proceed(requete)
            }
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .build()

        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}
