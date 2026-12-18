package com.example.seriestrack.data.remote

import com.example.seriestrack.BuildConfig
import com.example.seriestrack.data.model.ShowDetailsResponse
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Point unique de création du client HTTP.
 *
 * Aucun cache disque n'est configuré : conformément à la consigne, rien n'est
 * stocké sur l'appareil (l'API met déjà ses réponses en cache 60 minutes côté serveur).
 */
object RetrofitInstance {

    private const val BASE_URL = "https://www.episodate.com/api/"

    private val gson: Gson = GsonBuilder()
        .registerTypeAdapter(ShowDetailsResponse::class.java, ShowDetailsResponseDeserializer())
        .create()

    private val okHttpClient: OkHttpClient by lazy {
        val logging = HttpLoggingInterceptor().apply {
            // BASIC : méthode, URL, code et durée dans Logcat (le corps de show-details est très long)
            level = if (BuildConfig.DEBUG) {
                HttpLoggingInterceptor.Level.BASIC
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
        }
        OkHttpClient.Builder()
            .addInterceptor(logging)
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .build()
    }

    val api: EpisodateApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
            .create(EpisodateApi::class.java)
    }
}
