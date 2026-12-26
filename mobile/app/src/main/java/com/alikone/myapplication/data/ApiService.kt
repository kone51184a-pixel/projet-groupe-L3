package com.alikone.myapplication.data

import com.google.gson.JsonElement
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

/**
 * Interface Retrofit de l'application.
 *
 * Les reponses sont lues en JsonElement pour rester tolerantes aux formats
 * reellement renvoyes par les differentes branches backend (enveloppe
 * { success, message, data } ou reponse directe). Le mapping vers les
 * modeles metier est centralise dans ApiParser.
 */
interface ApiService {

    // ----- Authentification (M1) -----
    @POST("register")
    suspend fun register(@Body request: RegisterRequest): Response<JsonElement>

    @POST("login")
    suspend fun login(@Body request: LoginRequest): Response<JsonElement>

    @GET("user")
    suspend fun me(): Response<JsonElement>

    @POST("logout")
    suspend fun logout(): Response<JsonElement>

    // ----- Catalogue (M3 - a valider) -----
    @GET("livres")
    suspend fun getLivres(): Response<JsonElement>

    @GET("livres/{id}")
    suspend fun getLivre(@Path("id") id: Long): Response<JsonElement>

    // ----- Lecteurs (M3 - a valider) -----
    @GET("lecteurs")
    suspend fun getLecteurs(): Response<JsonElement>

    @GET("lecteurs/{id}")
    suspend fun getLecteur(@Path("id") id: Long): Response<JsonElement>
}
