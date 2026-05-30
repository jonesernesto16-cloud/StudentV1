package com.example.studentv1.activities

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.studentv1.R
import android.content.Intent
import androidx.appcompat.app.AlertDialog
import com.example.studentv1.databinding.ActivityDashboardBinding
import com.example.studentv1.repository.StudentRepository
import com.example.studentv1.utils.SessionManager

/**
 * DashboardActivity — Tableau de bord principal.
 * Affiche les statistiques, le nom de l'utilisateur connecté
 * et les boutons d'actions principales.
 */
class DashboardActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDashboardBinding
    private lateinit var sessionManager: SessionManager
    private lateinit var studentRepository: StudentRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sessionManager = SessionManager(this)
        studentRepository = StudentRepository(this)

        // Vérification de session
        if (!sessionManager.isLoggedIn()) {
            navigateToLogin()
            return
        }

        setupUI()
        setupListeners()
    }

    override fun onResume() {
        super.onResume()
        // Rafraîchir le compteur à chaque retour sur le Dashboard
        loadStudentCount()
    }

    // ============================================================
    // Configuration de l'interface
    // ============================================================

    private fun setupUI() {
        // Affichage du nom de l'utilisateur connecté
        val fullName = sessionManager.getFullName()
        binding.tvWelcome.text = "Bienvenue,"
        binding.tvUserName.text = fullName.ifEmpty { "Utilisateur" }
    }

    // ============================================================
    // Chargement du nombre d'étudiants
    // ============================================================

    private fun loadStudentCount() {
        studentRepository.getCount(
            onResult = { count ->
                binding.tvStudentCount.text = count.toString()
            },
            onError = {
                binding.tvStudentCount.text = "–"
            }
        )
    }

    // ============================================================
    // Configuration des listeners
    // ============================================================

    private fun setupListeners() {

        // Bouton Ajouter un étudiant
        binding.cardAddStudent.setOnClickListener {
            startActivity(Intent(this, AddStudentActivity::class.java))
        }

        // Bouton Voir les étudiants
        binding.cardViewStudents.setOnClickListener {
            startActivity(Intent(this, StudentListActivity::class.java))
        }

        // Bouton Déconnexion
        binding.btnLogout.setOnClickListener {
            showLogoutConfirmation()
        }
    }

    // ============================================================
    // Dialogue de confirmation de déconnexion
    // ============================================================

    private fun showLogoutConfirmation() {
        AlertDialog.Builder(this)
            .setTitle("Déconnexion")
            .setMessage(getString(R.string.msg_logout_confirm))
            .setPositiveButton(getString(R.string.btn_confirm)) { _, _ ->
                sessionManager.clearSession()
                navigateToLogin()
            }
            .setNegativeButton(getString(R.string.btn_cancel), null)
            .show()
    }

    // ============================================================
    // Navigation
    // ============================================================

    private fun navigateToLogin() {
        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }

    // Empêcher le retour arrière vers le Login après connexion
    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        moveTaskToBack(true)
    }
}