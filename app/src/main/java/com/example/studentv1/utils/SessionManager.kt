package com.example.studentv1.utils

import android.content.Context
import android.content.SharedPreferences

/**
 * SessionManager — Gestion de la session utilisateur via SharedPreferences.
 * Persiste les informations de l'utilisateur connecté entre les sessions.
 * Fournit les méthodes pour créer, lire et supprimer la session.
 */
class SessionManager(context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences(
        PREF_NAME,
        Context.MODE_PRIVATE
    )

    companion object {
        private const val PREF_NAME = "student_manager_session"

        // Clés de stockage
        private const val KEY_IS_LOGGED_IN = "is_logged_in"
        private const val KEY_USER_ID = "user_id"
        private const val KEY_USER_NOM = "user_nom"
        private const val KEY_USER_PRENOM = "user_prenom"
        private const val KEY_USER_EMAIL = "user_email"
    }

    // ============================================================
    // Créer une session
    // ============================================================

    /**
     * Sauvegarde les informations de l'utilisateur connecté.
     * Appelé après une connexion ou inscription réussie.
     *
     * @param userId  ID de l'utilisateur en base de données.
     * @param nom     Nom de famille de l'utilisateur.
     * @param prenom  Prénom de l'utilisateur.
     * @param email   Email de l'utilisateur.
     */
    fun createSession(userId: Int, nom: String, prenom: String, email: String) {
        prefs.edit().apply {
            putBoolean(KEY_IS_LOGGED_IN, true)
            putInt(KEY_USER_ID, userId)
            putString(KEY_USER_NOM, nom)
            putString(KEY_USER_PRENOM, prenom)
            putString(KEY_USER_EMAIL, email)
            apply()
        }
    }

    // ============================================================
    // Vérifier la session
    // ============================================================

    /**
     * Vérifie si un utilisateur est actuellement connecté.
     * @return true si une session active existe.
     */
    fun isLoggedIn(): Boolean {
        return prefs.getBoolean(KEY_IS_LOGGED_IN, false)
    }

    // ============================================================
    // Lire les données de session
    // ============================================================

    /**
     * Retourne l'ID de l'utilisateur connecté.
     * @return L'ID ou -1 si aucune session.
     */
    fun getUserId(): Int = prefs.getInt(KEY_USER_ID, -1)

    /**
     * Retourne le nom de l'utilisateur connecté.
     */
    fun getUserNom(): String = prefs.getString(KEY_USER_NOM, "") ?: ""

    /**
     * Retourne le prénom de l'utilisateur connecté.
     */
    fun getUserPrenom(): String = prefs.getString(KEY_USER_PRENOM, "") ?: ""

    /**
     * Retourne l'email de l'utilisateur connecté.
     */
    fun getUserEmail(): String = prefs.getString(KEY_USER_EMAIL, "") ?: ""

    /**
     * Retourne le nom complet formaté : "Prénom NOM".
     */
    fun getFullName(): String {
        val prenom = getUserPrenom()
        val nom = getUserNom()
        return "$prenom $nom".trim()
    }

    // ============================================================
    // Supprimer la session (Déconnexion)
    // ============================================================

    /**
     * Efface toutes les données de session.
     * Appelé lors de la déconnexion.
     */
    fun clearSession() {
        prefs.edit().clear().apply()
    }
}