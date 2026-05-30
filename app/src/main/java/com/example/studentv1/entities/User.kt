package com.example.studentv1.entities

/**
 * User — Entité représentant un administrateur de l'application.
 * Correspond à une ligne de la table "users" dans SQLite.
 *
 * @param id       Identifiant unique (auto-incrémenté par SQLite)
 * @param nom      Nom de famille de l'utilisateur
 * @param prenom   Prénom de l'utilisateur
 * @param email    Adresse email (unique en base)
 * @param password Mot de passe (stocké en texte — MVP uniquement)
 */
data class User(
    val id: Int = 0,
    val nom: String,
    val prenom: String,
    val email: String,
    val password: String
) {
    /**
     * Retourne le nom complet formaté : "Prénom NOM"
     */
    fun fullName(): String = "$prenom $nom"
}