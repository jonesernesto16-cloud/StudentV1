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
import com.example.studentv1.databinding.ActivityRegisterBinding
import com.example.studentv1.entities.User
import com.example.studentv1.repository.UserRepository
import com.example.studentv1.utils.SessionManager
import com.google.android.material.snackbar.Snackbar

/**
 * RegisterActivity — Gère l'inscription d'un nouvel utilisateur.
 * Valide les champs, vérifie l'unicité de l'email,
 * enregistre l'utilisateur et crée une session.
 */
class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding
    private lateinit var userRepository: UserRepository
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Initialisation ViewBinding
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Initialisation des dépendances
        userRepository = UserRepository(this)
        sessionManager = SessionManager(this)

        // Si déjà connecté → aller directement au Dashboard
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

        // Action clavier sur le champ confirmation → déclenche l'inscription
        binding.etConfirmPassword.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                attemptRegister()
                true
            } else false
        }

        // Bouton Inscription
        binding.btnInscription.setOnClickListener {
            attemptRegister()
        }

        // Lien vers la page de connexion
        binding.btnGoToLogin.setOnClickListener {
            navigateToLogin()
        }

        // Effacer les erreurs dès que l'utilisateur tape
        binding.etNom.setOnFocusChangeListener { _, _ -> binding.tilNom.error = null }
        binding.etPrenom.setOnFocusChangeListener { _, _ -> binding.tilPrenom.error = null }
        binding.etEmail.setOnFocusChangeListener { _, _ -> binding.tilEmail.error = null }
        binding.etPassword.setOnFocusChangeListener { _, _ -> binding.tilPassword.error = null }
        binding.etConfirmPassword.setOnFocusChangeListener { _, _ ->
            binding.tilConfirmPassword.error = null
        }
    }

    // ============================================================
    // Tentative d'inscription
    // ============================================================

    private fun attemptRegister() {

        // Récupération des valeurs saisies
        val nom = binding.etNom.text.toString().trim()
        val prenom = binding.etPrenom.text.toString().trim()
        val email = binding.etEmail.text.toString().trim()
        val password = binding.etPassword.text.toString()
        val confirmPassword = binding.etConfirmPassword.text.toString()

        // Validation des champs
        if (!validateFields(nom, prenom, email, password, confirmPassword)) return

        // Affichage du loader
        showLoading(true)

        // Création de l'objet User
        val user = User(
            nom = nom,
            prenom = prenom,
            email = email,
            password = password
        )

        // Appel au Repository (Thread séparé)
        userRepository.register(
            user = user,
            onResult = { success, emailExists ->
                showLoading(false)
                when {
                    emailExists -> {
                        binding.tilEmail.error = getString(
                            com.example.studentv1.R.string.error_email_exists
                        )
                    }
                    success -> {
                        // Récupérer l'utilisateur pour créer la session
                        userRepository.login(
                            email = email,
                            password = password,
                            onResult = { registeredUser ->
                                if (registeredUser != null) {
                                    sessionManager.createSession(
                                        userId = registeredUser.id,
                                        nom = registeredUser.nom,
                                        prenom = registeredUser.prenom,
                                        email = registeredUser.email
                                    )
                                }
                                showSuccess("Compte créé avec succès ! Bienvenue $prenom.")
                                navigateToDashboard()
                            }
                        )
                    }
                    else -> {
                        showError("Une erreur est survenue. Veuillez réessayer.")
                    }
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

    private fun validateFields(
        nom: String,
        prenom: String,
        email: String,
        password: String,
        confirmPassword: String
    ): Boolean {
        var isValid = true

        // Effacer toutes les erreurs précédentes
        clearErrors()

        // Validation Nom
        if (nom.isEmpty()) {
            binding.tilNom.error = getString(
                com.example.studentv1.R.string.error_field_required
            )
            isValid = false
        } else if (nom.length < 2) {
            binding.tilNom.error = "Le nom doit contenir au moins 2 caractères."
            isValid = false
        }

        // Validation Prénom
        if (prenom.isEmpty()) {
            binding.tilPrenom.error = getString(
                com.example.studentv1.R.string.error_field_required
            )
            isValid = false
        } else if (prenom.length < 2) {
            binding.tilPrenom.error = "Le prénom doit contenir au moins 2 caractères."
            isValid = false
        }

        // Validation Email
        if (email.isEmpty()) {
            binding.tilEmail.error = getString(
                com.example.studentv1.R.string.error_field_required
            )
            isValid = false
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.tilEmail.error = getString(
                com.example.studentv1.R.string.error_email_invalid
            )
            isValid = false
        }

        // Validation Mot de passe
        if (password.isEmpty()) {
            binding.tilPassword.error = getString(
                com.example.studentv1.R.string.error_field_required
            )
            isValid = false
        } else if (password.length < 6) {
            binding.tilPassword.error = getString(
                com.example.studentv1.R.string.error_password_short
            )
            isValid = false
        }

        // Validation Confirmation mot de passe
        if (confirmPassword.isEmpty()) {
            binding.tilConfirmPassword.error = getString(
                com.example.studentv1.R.string.error_field_required
            )
            isValid = false
        } else if (password != confirmPassword) {
            binding.tilConfirmPassword.error = getString(
                com.example.studentv1.R.string.error_password_mismatch
            )
            isValid = false
        }

        return isValid
    }

    // ============================================================
    // Méthodes utilitaires UI
    // ============================================================

    private fun clearErrors() {
        binding.tilNom.error = null
        binding.tilPrenom.error = null
        binding.tilEmail.error = null
        binding.tilPassword.error = null
        binding.tilConfirmPassword.error = null
    }

    private fun showLoading(show: Boolean) {
        binding.progressBar.visibility = if (show) View.VISIBLE else View.GONE
        binding.btnInscription.isEnabled = !show
        binding.btnGoToLogin.isEnabled = !show
    }

    private fun showError(message: String) {
        Snackbar.make(binding.root, message, Snackbar.LENGTH_LONG)
            .setBackgroundTint(getColor(com.example.studentv1.R.color.md_error))
            .setTextColor(getColor(com.example.studentv1.R.color.md_on_error))
            .show()
    }

    private fun showSuccess(message: String) {
        Snackbar.make(binding.root, message, Snackbar.LENGTH_SHORT)
            .setBackgroundTint(getColor(com.example.studentv1.R.color.color_success))
            .setTextColor(getColor(com.example.studentv1.R.color.md_on_primary))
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

    private fun navigateToLogin() {
        val intent = Intent(this, LoginActivity::class.java)
        startActivity(intent)
        finish()
    }
}