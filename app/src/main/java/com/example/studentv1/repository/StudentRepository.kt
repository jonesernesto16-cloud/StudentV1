package com.example.studentv1.repository

import android.content.Context
import android.os.Handler
import android.os.Looper
import com.example.studentv1.dao.StudentDao
import com.example.studentv1.entities.Student

/**
 * StudentRepository — Couche d'abstraction entre StudentDao et les Activities.
 * Toutes les opérations BDD sont exécutées sur un Thread séparé.
 * Les résultats sont retournés sur le Main Thread via des callbacks.
 */
class StudentRepository(context: Context) {

    private val studentDao = StudentDao(context)
    private val mainHandler = Handler(Looper.getMainLooper())

    // ============================================================
    // Ajouter un étudiant
    // ============================================================

    /**
     * Ajoute un nouvel étudiant après vérification du matricule.
     *
     * @param student  L'étudiant à enregistrer.
     * @param onResult Callback : true si succès, false si matricule dupliqué.
     * @param onError  Callback en cas d'erreur.
     */
    fun addStudent(
        student: Student,
        onResult: (success: Boolean, matriculeExists: Boolean) -> Unit,
        onError: (Exception) -> Unit = {}
    ) {
        Thread {
            try {
                val matriculeExists = studentDao.matriculeExists(student.matricule)
                if (matriculeExists) {
                    mainHandler.post { onResult(false, true) }
                    return@Thread
                }
                val id = studentDao.insert(student)
                mainHandler.post { onResult(id > 0, false) }
            } catch (e: Exception) {
                mainHandler.post { onError(e) }
            }
        }.start()
    }

    // ============================================================
    // Modifier un étudiant
    // ============================================================

    /**
     * Met à jour un étudiant existant.
     * Vérifie que le matricule n'est pas utilisé par un autre étudiant.
     *
     * @param student  L'étudiant avec les nouvelles données.
     * @param onResult Callback : true si succès, false si matricule dupliqué.
     * @param onError  Callback en cas d'erreur.
     */
    fun updateStudent(
        student: Student,
        onResult: (success: Boolean, matriculeExists: Boolean) -> Unit,
        onError: (Exception) -> Unit = {}
    ) {
        Thread {
            try {
                val matriculeExists = studentDao.matriculeExists(student.matricule, student.id)
                if (matriculeExists) {
                    mainHandler.post { onResult(false, true) }
                    return@Thread
                }
                val rows = studentDao.update(student)
                mainHandler.post { onResult(rows > 0, false) }
            } catch (e: Exception) {
                mainHandler.post { onError(e) }
            }
        }.start()
    }

    // ============================================================
    // Supprimer un étudiant
    // ============================================================

    /**
     * Supprime un étudiant par son ID.
     *
     * @param studentId ID de l'étudiant à supprimer.
     * @param onResult  Callback : true si suppression réussie.
     * @param onError   Callback en cas d'erreur.
     */
    fun deleteStudent(
        studentId: Int,
        onResult: (success: Boolean) -> Unit,
        onError: (Exception) -> Unit = {}
    ) {
        Thread {
            try {
                val rows = studentDao.delete(studentId)
                mainHandler.post { onResult(rows > 0) }
            } catch (e: Exception) {
                mainHandler.post { onError(e) }
            }
        }.start()
    }

    // ============================================================
    // Récupérer tous les étudiants
    // ============================================================

    /**
     * Récupère la liste complète des étudiants.
     *
     * @param onResult Callback avec la liste des étudiants.
     * @param onError  Callback en cas d'erreur.
     */
    fun getAllStudents(
        onResult: (List<Student>) -> Unit,
        onError: (Exception) -> Unit = {}
    ) {
        Thread {
            try {
                val students = studentDao.getAll()
                mainHandler.post { onResult(students) }
            } catch (e: Exception) {
                mainHandler.post { onError(e) }
            }
        }.start()
    }

    // ============================================================
    // Récupérer un étudiant par ID
    // ============================================================

    /**
     * Récupère un étudiant par son ID.
     *
     * @param id       ID de l'étudiant.
     * @param onResult Callback : Student si trouvé, null sinon.
     * @param onError  Callback en cas d'erreur.
     */
    fun getStudentById(
        id: Int,
        onResult: (Student?) -> Unit,
        onError: (Exception) -> Unit = {}
    ) {
        Thread {
            try {
                val student = studentDao.findById(id)
                mainHandler.post { onResult(student) }
            } catch (e: Exception) {
                mainHandler.post { onError(e) }
            }
        }.start()
    }

    // ============================================================
    // Recherche
    // ============================================================

    /**
     * Recherche des étudiants par nom, prénom, matricule ou filière.
     *
     * @param query    Terme de recherche.
     * @param onResult Callback avec la liste des résultats.
     * @param onError  Callback en cas d'erreur.
     */
    fun searchStudents(
        query: String,
        onResult: (List<Student>) -> Unit,
        onError: (Exception) -> Unit = {}
    ) {
        Thread {
            try {
                val students = studentDao.search(query)
                mainHandler.post { onResult(students) }
            } catch (e: Exception) {
                mainHandler.post { onError(e) }
            }
        }.start()
    }

    // ============================================================
    // Compter les étudiants
    // ============================================================

    /**
     * Retourne le nombre total d'étudiants.
     *
     * @param onResult Callback avec le nombre.
     * @param onError  Callback en cas d'erreur.
     */
    fun getCount(
        onResult: (Int) -> Unit,
        onError: (Exception) -> Unit = {}
    ) {
        Thread {
            try {
                val count = studentDao.count()
                mainHandler.post { onResult(count) }
            } catch (e: Exception) {
                mainHandler.post { onError(e) }
            }
        }.start()
    }
}