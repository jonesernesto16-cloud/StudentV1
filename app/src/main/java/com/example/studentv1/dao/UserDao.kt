package com.example.studentv1.dao


import android.content.ContentValues
import android.content.Context
import com.example.studentv1.database.DatabaseHelper
import com.example.studentv1.entities.User

/**
 * UserDao — Toutes les opérations base de données pour la table "users".
 * Utilise SQLiteOpenHelper via DatabaseHelper.
 */
class UserDao(context: Context) {

    // Référence unique à la base de données
    private val dbHelper = DatabaseHelper.getInstance(context)

    // ============================================================
    // INSERT — Créer un utilisateur
    // ============================================================

    /**
     * Insère un nouvel utilisateur dans la table users.
     * @return L'ID généré par SQLite, ou -1 en cas d'erreur.
     */
    fun insert(user: User): Long {
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put(DatabaseHelper.COLUMN_USER_NOM, user.nom)
            put(DatabaseHelper.COLUMN_USER_PRENOM, user.prenom)
            put(DatabaseHelper.COLUMN_USER_EMAIL, user.email.trim().lowercase())
            put(DatabaseHelper.COLUMN_USER_PASSWORD, user.password)
        }
        return db.insert(DatabaseHelper.TABLE_USERS, null, values)
    }

    // ============================================================
    // SELECT — Lire les utilisateurs
    // ============================================================

    /**
     * Recherche un utilisateur par email et mot de passe.
     * Utilisé pour l'authentification.
     * @return L'objet User si trouvé, null sinon.
     */
    fun findByEmailAndPassword(email: String, password: String): User? {
        val db = dbHelper.readableDatabase
        val cursor = db.query(
            DatabaseHelper.TABLE_USERS,
            null,
            "${DatabaseHelper.COLUMN_USER_EMAIL} = ? AND ${DatabaseHelper.COLUMN_USER_PASSWORD} = ?",
            arrayOf(email.trim().lowercase(), password),
            null, null, null
        )

        var user: User? = null
        if (cursor.moveToFirst()) {
            user = User(
                id = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_USER_ID)),
                nom = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_USER_NOM)),
                prenom = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_USER_PRENOM)),
                email = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_USER_EMAIL)),
                password = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_USER_PASSWORD))
            )
        }
        cursor.close()
        return user
    }

    /**
     * Vérifie si un email est déjà enregistré dans la base.
     * Utilisé lors de l'inscription pour éviter les doublons.
     * @return true si l'email existe déjà, false sinon.
     */
    fun emailExists(email: String): Boolean {
        val db = dbHelper.readableDatabase
        val cursor = db.query(
            DatabaseHelper.TABLE_USERS,
            arrayOf(DatabaseHelper.COLUMN_USER_ID),
            "${DatabaseHelper.COLUMN_USER_EMAIL} = ?",
            arrayOf(email.trim().lowercase()),
            null, null, null
        )
        val exists = cursor.count > 0
        cursor.close()
        return exists
    }

    /**
     * Récupère un utilisateur par son ID.
     * Utilisé pour afficher les infos de session.
     * @return L'objet User si trouvé, null sinon.
     */
    fun findById(id: Int): User? {
        val db = dbHelper.readableDatabase
        val cursor = db.query(
            DatabaseHelper.TABLE_USERS,
            null,
            "${DatabaseHelper.COLUMN_USER_ID} = ?",
            arrayOf(id.toString()),
            null, null, null
        )

        var user: User? = null
        if (cursor.moveToFirst()) {
            user = User(
                id = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_USER_ID)),
                nom = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_USER_NOM)),
                prenom = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_USER_PRENOM)),
                email = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_USER_EMAIL)),
                password = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_USER_PASSWORD))
            )
        }
        cursor.close()
        return user
    }
}