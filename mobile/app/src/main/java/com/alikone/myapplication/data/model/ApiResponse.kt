package com.alikone.myapplication.data.model

/**
 * Format commun de toutes les reponses de l'API Laravel :
 * { "success": true, "message": "...", "data": ... }
 */
data class ApiResponse<T>(
    val success: Boolean,
    val message: String? = null,
    val data: T? = null
)
