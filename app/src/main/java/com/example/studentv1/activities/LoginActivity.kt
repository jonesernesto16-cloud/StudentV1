package com.example.studentv1.activities

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.studentv1.R
import android.content.Intent
import android.util.Patterns
import android.view.View
import android.view.inputmethod.EditorInfo
import com.example.studentv1.databinding.ActivityLoginBinding
import com.example.studentv1.repository.UserRepository
import com.example.studentv1.utils.SessionManager
import com.google.android.material.snackbar.Snackbar

/**
 * LoginActivity — Gère la connexion d'un utilisateur existant.
 * Valide les champs, authentifie l'utilisateur
 * et crée une session persistante.
 */
class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var userRepository: UserRepository
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        userRepository = UserRepository(this)
        sessionManager = SessionManager(this)

        // Si déjà connecté → Dashboard directement
        if (sessionManager.isLoggedIn()) {
            navigateToDashboard()
            return
        }

        setupListeners()
    }

    // ============================================================
    // Configuration des listeners
    // ============================================================

    private fun setupListeners() {

        // Action clavier sur le champ mot de passe → connexion
        binding.etPassword.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                attemptLogin()
                true
            } else false
        }

        // Bouton Connexion
        binding.btnConnexion.setOnClickListener {
            attemptLogin()
        }

        // Lien vers l'inscription
        binding.btnGoToRegister.setOnClickListener {
            navigateToRegister()
        }

        // Effacer les erreurs à la saisie
        binding.etEmail.setOnFocusChangeListener { _, _ -> binding.tilEmail.error = null }
        binding.etPassword.setOnFocusChangeListener { _, _ -> binding.tilPassword.error = null }
    }

    // ============================================================
    // Tentative de connexion
    // ============================================================

    private fun attemptLogin() {
        val email = binding.etEmail.text.toString().trim()
        val password = binding.etPassword.text.toString()

        if (!validateFields(email, password)) return

        showLoading(true)

        userRepository.login(
            email = email,
            password = password,
            onResult = { user ->
                showLoading(false)
                if (user != null) {
                    // Créer la session
                    sessionManager.createSession(
                        userId = user.id,
                        nom = user.nom,
                        prenom = user.prenom,
                        email = user.email
                    )
                    navigateToDashboard()
                } else {
                    // Identifiants incorrects
                    binding.tilEmail.error = " "
                    binding.tilPassword.error = getString(R.string.error_login_failed)
                    showError(getString(R.string.error_login_failed))
                }
            },
            onError = { e ->
                showLoading(false)
                showError("Erreur : ${e.message}")
            }
        )
    }

    // ============================================================
    // Validation des champs
    // ============================================================

    private fun validateFields(email: String, password: String): Boolean {
        var isValid = true

        binding.tilEmail.error = null
        binding.tilPassword.error = null

        if (email.isEmpty()) {
            binding.tilEmail.error = getString(R.string.error_field_required)
            isValid = false
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.tilEmail.error = getString(R.string.error_email_invalid)
            isValid = false
        }

        if (password.isEmpty()) {
            binding.tilPassword.error = getString(R.string.error_field_required)
            isValid = false
        }

        return isValid
    }

    // ============================================================
    // Méthodes utilitaires UI
    // ============================================================

    private fun showLoading(show: Boolean) {
        binding.progressBar.visibility = if (show) View.VISIBLE else View.GONE
        binding.btnConnexion.isEnabled = !show
        binding.btnGoToRegister.isEnabled = !show
    }

    private fun showError(message: String) {
        Snackbar.make(binding.root, message, Snackbar.LENGTH_LONG)
            .setBackgroundTint(getColor(R.color.md_error))
            .setTextColor(getColor(R.color.md_on_error))
            .show()
    }

    // ============================================================
    // Navigation
    // ============================================================

    private fun navigateToDashboard() {
        val intent = Intent(this, DashboardActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }

    private fun navigateToRegister() {
        val intent = Intent(this, RegisterActivity::class.java)
        startActivity(intent)
        finish()
    }
}