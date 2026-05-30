package com.example.studentv1.repository

import android.content.Context
import android.os.Handler
import android.os.Looper
import com.example.studentv1.dao.UserDao
import com.example.studentv1.entities.User

/**
 * UserRepository — Couche d'abstraction entre UserDao et les Activities.
 * Exécute les opérations BDD sur un Thread séparé pour ne pas
 * bloquer le Thread principal (UI Thread).
 * Retourne les résultats via des callbacks sur le Main Thread.
 */
class UserRepository(context: Context) {

    private val userDao = UserDao(context)

    // Handler pour poster les résultats sur le Thread UI
    private val mainHandler = Handler(Looper.getMainLooper())

    // ============================================================
    // Inscription
    // ============================================================

    /**
     * Inscrit un nouvel utilisateur.
     * Vérifie d'abord que l'email n'est pas déjà utilisé.
     *
     * @param user     L'utilisateur à enregistrer.
     * @param onResult Callback : true si succès, false si email déjà utilisé.
     * @param onError  Callback en cas d'erreur inattendue.
     */
    fun register(
        user: User,
        onResult: (success: Boolean, emailExists: Boolean) -> Unit,
        onError: (Exception) -> Unit = {}
    ) {
        Thread {
            try {
                val emailExists = userDao.emailExists(user.email)
                if (emailExists) {
                    mainHandler.post { onResult(false, true) }
                    return@Thread
                }
                val id = userDao.insert(user)
                mainHandler.post { onResult(id > 0, false) }
            } catch (e: Exception) {
                mainHandler.post { onError(e) }
            }
        }.start()
    }

    // ============================================================
    // Connexion
    // ============================================================

    /**
     * Authentifie un utilisateur par email et mot de passe.
     *
     * @param email    Email saisi.
     * @param password Mot de passe saisi.
     * @param onResult Callback : User si trouvé, null sinon.
     * @param onError  Callback en cas d'erreur inattendue.
     */
    fun login(
        email: String,
        password: String,
        onResult: (user: User?) -> Unit,
        onError: (Exception) -> Unit = {}
    ) {
        Thread {
            try {
                val user = userDao.findByEmailAndPassword(email, password)
                mainHandler.post { onResult(user) }
            } catch (e: Exception) {
                mainHandler.post { onError(e) }
            }
        }.start()
    }

    // ============================================================
    // Récupérer un utilisateur par ID
    // ============================================================

    /**
     * Récupère un utilisateur par son ID (pour la session).
     *
     * @param id       ID de l'utilisateur.
     * @param onResult Callback : User si trouvé, null sinon.
     */
    fun getUserById(
        id: Int,
        onResult: (user: User?) -> Unit,
        onError: (Exception) -> Unit = {}
    ) {
        Thread {
            try {
                val user = userDao.findById(id)
                mainHandler.post { onResult(user) }
            } catch (e: Exception) {
                mainHandler.post { onError(e) }
            }
        }.start()
    }
}