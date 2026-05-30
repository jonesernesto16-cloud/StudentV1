package com.example.studentv1.entities

/**
 * Student — Entité représentant un étudiant.
 * Correspond à une ligne de la table "students" dans SQLite.
 *
 * @param id             Identifiant unique (auto-incrémenté par SQLite)
 * @param matricule      Numéro matricule unique de l'étudiant
 * @param nom            Nom de famille
 * @param prenom         Prénom
 * @param sexe           Sexe : "Masculin" ou "Féminin"
 * @param dateNaissance  Date de naissance au format "dd/MM/yyyy"
 * @param filiere        Filière d'études (ex: Informatique, Gestion…)
 * @param niveau         Niveau académique (ex: Licence 1, Master 2…)
 * @param telephone      Numéro de téléphone
 * @param email          Adresse email de l'étudiant
 */
data class Student(
    val id: Int = 0,
    val matricule: String,
    val nom: String,
    val prenom: String,
    val sexe: String,
    val dateNaissance: String,
    val filiere: String,
    val niveau: String,
    val telephone: String,
    val email: String
) {
    /**
     * Retourne le nom complet formaté : "Prénom NOM"
     */
    fun fullName(): String = "$prenom $nom"

    /**
     * Retourne les initiales pour l'avatar : "PF" pour "Pierre FONTAINE"
     */
    fun initials(): String {
        val p = prenom.firstOrNull()?.uppercaseChar() ?: ' '
        val n = nom.firstOrNull()?.uppercaseChar() ?: ' '
        return "$p$n"
    }
}