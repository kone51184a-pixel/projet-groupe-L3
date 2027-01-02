package com.alikone.myapplication.data.remote

import com.alikone.myapplication.data.model.ApiResponse
import com.alikone.myapplication.data.model.AuthData
import com.alikone.myapplication.data.model.Emprunt
import com.alikone.myapplication.data.model.Lecteur
import com.alikone.myapplication.data.model.Livre
import com.alikone.myapplication.data.model.LoginRequest
import com.alikone.myapplication.data.model.NouvelEmpruntRequest
import com.alikone.myapplication.data.model.RegisterRequest
import com.alikone.myapplication.data.model.User
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Toutes les routes de l'API Laravel utilisees par l'application.
 * Chaque membre ajoute ici les routes de sa partie.
 */
interface ApiService {

    // ----- Authentification (M1) : deja disponibles sur main -----
    @POST("register")
    suspend fun register(@Body body: RegisterRequest): Response<ApiResponse<AuthData>>

    @POST("login")
    suspend fun login(@Body body: LoginRequest): Response<ApiResponse<AuthData>>

    @GET("user")
    suspend fun moi(): Response<ApiResponse<User>>

    @POST("logout")
    suspend fun logout(): Response<ApiResponse<Unit>>

    // ----- Catalogue et lecteurs (GET /livres pour tout utilisateur connecte, GET /lecteurs reserve au bibliothecaire) -----
    @GET("livres")
    suspend fun livres(@Query("recherche") recherche: String? = null): Response<ApiResponse<List<Livre>>>

    @GET("livres/{id}")
    suspend fun livre(@Path("id") id: Int): Response<ApiResponse<Livre>>

    @GET("lecteurs")
    suspend fun lecteurs(): Response<ApiResponse<List<Lecteur>>>

    @GET("lecteurs/{id}")
    suspend fun lecteur(@Path("id") id: Int): Response<ApiResponse<Lecteur>>

    // ----- Emprunts (routes de M4, reservees au bibliothecaire) -----
    @GET("emprunts")
    suspend fun emprunts(): Response<ApiResponse<List<Emprunt>>>

    @GET("emprunts/retards")
    suspend fun retards(): Response<ApiResponse<List<Emprunt>>>

    @POST("emprunts")
    suspend fun creerEmprunt(@Body body: NouvelEmpruntRequest): Response<ApiResponse<Emprunt>>

    @POST("emprunts/{id}/retour")
    suspend fun retournerEmprunt(@Path("id") id: Int): Response<ApiResponse<Emprunt>>
}
