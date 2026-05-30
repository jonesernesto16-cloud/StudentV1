package com.example.studentv1.dao


import android.content.ContentValues
import android.content.Context
import com.example.studentv1.database.DatabaseHelper
import com.example.studentv1.entities.Student

/**
 * StudentDao — Toutes les opérations base de données pour la table "students".
 * Fournit les méthodes CRUD complètes + recherche.
 */
class StudentDao(context: Context) {

    private val dbHelper = DatabaseHelper.getInstance(context)

    // ============================================================
    // INSERT — Ajouter un étudiant
    // ============================================================

    /**
     * Insère un nouvel étudiant dans la base de données.
     * @return L'ID généré, ou -1 en cas d'erreur (ex: matricule dupliqué).
     */
    fun insert(student: Student): Long {
        val db = dbHelper.writableDatabase
        val values = buildContentValues(student)
        return db.insert(DatabaseHelper.TABLE_STUDENTS, null, values)
    }

    // ============================================================
    // UPDATE — Modifier un étudiant
    // ============================================================

    /**
     * Met à jour les informations d'un étudiant existant.
     * @return Le nombre de lignes affectées (1 si succès, 0 sinon).
     */
    fun update(student: Student): Int {
        val db = dbHelper.writableDatabase
        val values = buildContentValues(student)
        return db.update(
            DatabaseHelper.TABLE_STUDENTS,
            values,
            "${DatabaseHelper.COLUMN_STUDENT_ID} = ?",
            arrayOf(student.id.toString())
        )
    }

    // ============================================================
    // DELETE — Supprimer un étudiant
    // ============================================================

    /**
     * Supprime un étudiant par son ID.
     * @return Le nombre de lignes supprimées (1 si succès, 0 sinon).
     */
    fun delete(studentId: Int): Int {
        val db = dbHelper.writableDatabase
        return db.delete(
            DatabaseHelper.TABLE_STUDENTS,
            "${DatabaseHelper.COLUMN_STUDENT_ID} = ?",
            arrayOf(studentId.toString())
        )
    }

    // ============================================================
    // SELECT — Lire les étudiants
    // ============================================================

    /**
     * Récupère tous les étudiants, triés par nom alphabétique.
     * @return Liste de tous les étudiants.
     */
    fun getAll(): List<Student> {
        val db = dbHelper.readableDatabase
        val cursor = db.query(
            DatabaseHelper.TABLE_STUDENTS,
            null, null, null, null, null,
            "${DatabaseHelper.COLUMN_STUDENT_NOM} ASC"
        )
        return cursorToList(cursor)
    }

    /**
     * Récupère un étudiant par son ID.
     * @return L'objet Student si trouvé, null sinon.
     */
    fun findById(id: Int): Student? {
        val db = dbHelper.readableDatabase
        val cursor = db.query(
            DatabaseHelper.TABLE_STUDENTS,
            null,
            "${DatabaseHelper.COLUMN_STUDENT_ID} = ?",
            arrayOf(id.toString()),
            null, null, null
        )
        var student: Student? = null
        if (cursor.moveToFirst()) {
            student = cursorToStudent(cursor)
        }
        cursor.close()
        return student
    }

    /**
     * Recherche des étudiants dont le nom, prénom, matricule
     * ou filière contiennent le terme recherché.
     * @param query Terme de recherche.
     * @return Liste filtrée des étudiants correspondants.
     */
    fun search(query: String): List<Student> {
        val db = dbHelper.readableDatabase
        val searchTerm = "%${query.trim()}%"
        val cursor = db.query(
            DatabaseHelper.TABLE_STUDENTS,
            null,
            """
                ${DatabaseHelper.COLUMN_STUDENT_NOM} LIKE ? OR
                ${DatabaseHelper.COLUMN_STUDENT_PRENOM} LIKE ? OR
                ${DatabaseHelper.COLUMN_STUDENT_MATRICULE} LIKE ? OR
                ${DatabaseHelper.COLUMN_STUDENT_FILIERE} LIKE ?
            """.trimIndent(),
            arrayOf(searchTerm, searchTerm, searchTerm, searchTerm),
            null, null,
            "${DatabaseHelper.COLUMN_STUDENT_NOM} ASC"
        )
        return cursorToList(cursor)
    }

    /**
     * Vérifie si un matricule est déjà utilisé.
     * @param matricule Matricule à vérifier.
     * @param excludeId ID à exclure (utile lors de la modification).
     * @return true si le matricule existe déjà.
     */
    fun matriculeExists(matricule: String, excludeId: Int = -1): Boolean {
        val db = dbHelper.readableDatabase
        val cursor = if (excludeId == -1) {
            db.query(
                DatabaseHelper.TABLE_STUDENTS,
                arrayOf(DatabaseHelper.COLUMN_STUDENT_ID),
                "${DatabaseHelper.COLUMN_STUDENT_MATRICULE} = ?",
                arrayOf(matricule.trim()),
                null, null, null
            )
        } else {
            db.query(
                DatabaseHelper.TABLE_STUDENTS,
                arrayOf(DatabaseHelper.COLUMN_STUDENT_ID),
                "${DatabaseHelper.COLUMN_STUDENT_MATRICULE} = ? AND ${DatabaseHelper.COLUMN_STUDENT_ID} != ?",
                arrayOf(matricule.trim(), excludeId.toString()),
                null, null, null
            )
        }
        val exists = cursor.count > 0
        cursor.close()
        return exists
    }

    /**
     * Retourne le nombre total d'étudiants enregistrés.
     */
    fun count(): Int {
        val db = dbHelper.readableDatabase
        val cursor = db.rawQuery(
            "SELECT COUNT(*) FROM ${DatabaseHelper.TABLE_STUDENTS}",
            null
        )
        var count = 0
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0)
        }
        cursor.close()
        return count
    }

    // ============================================================
    // Méthodes utilitaires privées
    // ============================================================

    /**
     * Construit un ContentValues à partir d'un objet Student.
     * Évite la duplication de code entre insert() et update().
     */
    private fun buildContentValues(student: Student): ContentValues {
        return ContentValues().apply {
            put(DatabaseHelper.COLUMN_STUDENT_MATRICULE, student.matricule.trim())
            put(DatabaseHelper.COLUMN_STUDENT_NOM, student.nom.trim())
            put(DatabaseHelper.COLUMN_STUDENT_PRENOM, student.prenom.trim())
            put(DatabaseHelper.COLUMN_STUDENT_SEXE, student.sexe)
            put(DatabaseHelper.COLUMN_STUDENT_DATE_NAISSANCE, student.dateNaissance)
            put(DatabaseHelper.COLUMN_STUDENT_FILIERE, student.filiere.trim())
            put(DatabaseHelper.COLUMN_STUDENT_NIVEAU, student.niveau)
            put(DatabaseHelper.COLUMN_STUDENT_TELEPHONE, student.telephone.trim())
            put(DatabaseHelper.COLUMN_STUDENT_EMAIL, student.email.trim().lowercase())
        }
    }

    /**
     * Convertit un Cursor en liste d'objets Student.
     * Ferme le cursor automatiquement.
     */
    private fun cursorToList(cursor: android.database.Cursor): List<Student> {
        val list = mutableListOf<Student>()
        while (cursor.moveToNext()) {
            list.add(cursorToStudent(cursor))
        }
        cursor.close()
        return list
    }

    /**
     * Convertit la ligne courante d'un Cursor en objet Student.
     */
    private fun cursorToStudent(cursor: android.database.Cursor): Student {
        return Student(
            id = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_STUDENT_ID)),
            matricule = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_STUDENT_MATRICULE)),
            nom = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_STUDENT_NOM)),
            prenom = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_STUDENT_PRENOM)),
            sexe = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_STUDENT_SEXE)),
            dateNaissance = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_STUDENT_DATE_NAISSANCE)),
            filiere = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_STUDENT_FILIERE)),
            niveau = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_STUDENT_NIVEAU)),
            telephone = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_STUDENT_TELEPHONE)),
            email = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_STUDENT_EMAIL))
        )
    }
}