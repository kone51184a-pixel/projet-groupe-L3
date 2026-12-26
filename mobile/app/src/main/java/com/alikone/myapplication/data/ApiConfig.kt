package com.alikone.myapplication.data

object ApiConfig {
    /**
     * Adresse de l'API Laravel vue depuis l'emulateur Android.
     * Pour un appareil physique, remplacer 10.0.2.2 par l'adresse IP du PC
     * (et ajouter ce domaine dans res/xml/network_security_config.xml).
     */
    const val BASE_URL = "http://10.0.2.2:8000/api/"
}
