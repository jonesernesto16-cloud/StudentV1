package com.example.studentv1.database

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

/**
 * DatabaseHelper — Gestionnaire central de la base de données SQLite.
 * Utilise le pattern Singleton pour garantir une seule instance.
 * Crée et gère les tables : users et students.
 */
class DatabaseHelper private constructor(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {

        // Nom et version de la base de données
        private const val DATABASE_NAME = "student_manager.db"
        private const val DATABASE_VERSION = 1

        // ============================================================
        // TABLE USERS
        // ============================================================
        const val TABLE_USERS = "users"
        const val COLUMN_USER_ID = "id"
        const val COLUMN_USER_NOM = "nom"
        const val COLUMN_USER_PRENOM = "prenom"
        const val COLUMN_USER_EMAIL = "email"
        const val COLUMN_USER_PASSWORD = "password"

        // ============================================================
        // TABLE STUDENTS
        // ============================================================
        const val TABLE_STUDENTS = "students"
        const val COLUMN_STUDENT_ID = "id"
        const val COLUMN_STUDENT_MATRICULE = "matricule"
        const val COLUMN_STUDENT_NOM = "nom"
        const val COLUMN_STUDENT_PRENOM = "prenom"
        const val COLUMN_STUDENT_SEXE = "sexe"
        const val COLUMN_STUDENT_DATE_NAISSANCE = "date_naissance"
        const val COLUMN_STUDENT_FILIERE = "filiere"
        const val COLUMN_STUDENT_NIVEAU = "niveau"
        const val COLUMN_STUDENT_TELEPHONE = "telephone"
        const val COLUMN_STUDENT_EMAIL = "email"

        // ============================================================
        // Singleton — Instance unique de DatabaseHelper
        // ============================================================
        @Volatile
        private var instance: DatabaseHelper? = null

        fun getInstance(context: Context): DatabaseHelper {
            return instance ?: synchronized(this) {
                instance ?: DatabaseHelper(context.applicationContext).also {
                    instance = it
                }
            }
        }
    }

    // ============================================================
    // Requêtes SQL de création des tables
    // ============================================================

    /**
     * Création de la table users.
     * - id : clé primaire auto-incrémentée
     * - email : unique pour éviter les doublons
     */
    private val CREATE_TABLE_USERS = """
        CREATE TABLE IF NOT EXISTS $TABLE_USERS (
            $COLUMN_USER_ID       INTEGER PRIMARY KEY AUTOINCREMENT,
            $COLUMN_USER_NOM      TEXT    NOT NULL,
            $COLUMN_USER_PRENOM   TEXT    NOT NULL,
            $COLUMN_USER_EMAIL    TEXT    NOT NULL UNIQUE,
            $COLUMN_USER_PASSWORD TEXT    NOT NULL
        )
    """.trimIndent()

    /**
     * Création de la table students.
     * - id : clé primaire auto-incrémentée
     * - matricule : unique pour chaque étudiant
     * - email : unique
     */
    private val CREATE_TABLE_STUDENTS = """
        CREATE TABLE IF NOT EXISTS $TABLE_STUDENTS (
            $COLUMN_STUDENT_ID             INTEGER PRIMARY KEY AUTOINCREMENT,
            $COLUMN_STUDENT_MATRICULE      TEXT    NOT NULL UNIQUE,
            $COLUMN_STUDENT_NOM           TEXT    NOT NULL,
            $COLUMN_STUDENT_PRENOM        TEXT    NOT NULL,
            $COLUMN_STUDENT_SEXE          TEXT    NOT NULL,
            $COLUMN_STUDENT_DATE_NAISSANCE TEXT   NOT NULL,
            $COLUMN_STUDENT_FILIERE       TEXT    NOT NULL,
            $COLUMN_STUDENT_NIVEAU        TEXT    NOT NULL,
            $COLUMN_STUDENT_TELEPHONE     TEXT    NOT NULL,
            $COLUMN_STUDENT_EMAIL         TEXT    NOT NULL
        )
    """.trimIndent()

    // ============================================================
    // Cycle de vie de la base de données
    // ============================================================

    override fun onCreate(db: SQLiteDatabase) {
        // Création des deux tables au premier lancement
        db.execSQL(CREATE_TABLE_USERS)
        db.execSQL(CREATE_TABLE_STUDENTS)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        // En cas de migration : suppression et recréation des tables
        db.execSQL("DROP TABLE IF EXISTS $TABLE_USERS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_STUDENTS")
        onCreate(db)
    }

    override fun onConfigure(db: SQLiteDatabase) {
        super.onConfigure(db)
        // Active les clés étrangères SQLite
        db.setForeignKeyConstraintsEnabled(true)
    }
}