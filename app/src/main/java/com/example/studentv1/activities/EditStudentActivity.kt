package com.example.studentv1.activities

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.studentv1.R
import android.app.DatePickerDialog
import android.util.Patterns
import android.view.View
import android.widget.ArrayAdapter
import com.example.studentv1.databinding.ActivityEditStudentBinding
import com.example.studentv1.entities.Student
import com.example.studentv1.repository.StudentRepository
import com.google.android.material.snackbar.Snackbar
import java.util.Calendar

/**
 * EditStudentActivity — Formulaire de modification d'un étudiant.
 * Pré-remplit tous les champs avec les données existantes.
 * Valide et enregistre les modifications en base de données.
 */
class EditStudentActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEditStudentBinding
    private lateinit var studentRepository: StudentRepository
    private var currentStudent: Student? = null

    companion object {
        const val EXTRA_STUDENT_ID = "extra_student_id"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityEditStudentBinding.inflate(layoutInflater)
        setContentView(binding.root)

        studentRepository = StudentRepository(this)

        val studentId = intent.getIntExtra(EXTRA_STUDENT_ID, -1)
        if (studentId == -1) {
            finish()
            return
        }

        setupToolbar()
        setupDropdowns()
        loadStudent(studentId)
        setupListeners()
    }

    // ============================================================
    // Toolbar
    // ============================================================

    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener { finish() }
    }

    // ============================================================
    // Dropdowns
    // ============================================================

    private fun setupDropdowns() {
        val sexeOptions = listOf(
            getString(R.string.sexe_masculin),
            getString(R.string.sexe_feminin)
        )
        binding.actvSexe.setAdapter(
            ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, sexeOptions)
        )

        val niveauOptions = listOf(
            getString(R.string.niveau_l1),
            getString(R.string.niveau_l2),
            getString(R.string.niveau_l3),
            getString(R.string.niveau_m1),
            getString(R.string.niveau_m2)
        )
        binding.actvNiveau.setAdapter(
            ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, niveauOptions)
        )

        binding.actvSexe.setOnItemClickListener { _, _, _, _ -> binding.tilSexe.error = null }
        binding.actvNiveau.setOnItemClickListener { _, _, _, _ -> binding.tilNiveau.error = null }
    }

    // ============================================================
    // Chargement et pré-remplissage
    // ============================================================

    private fun loadStudent(id: Int) {
        studentRepository.getStudentById(
            id = id,
            onResult = { student ->
                if (student != null) {
                    currentStudent = student
                    prefillFields(student)
                } else {
                    finish()
                }
            },
            onError = { finish() }
        )
    }

    /**
     * Pré-remplit tous les champs avec les données de l'étudiant existant.
     */
    private fun prefillFields(student: Student) {
        binding.etMatricule.setText(student.matricule)
        binding.etNom.setText(student.nom)
        binding.etPrenom.setText(student.prenom)
        binding.actvSexe.setText(student.sexe, false)
        binding.etDateNaissance.setText(student.dateNaissance)
        binding.etFiliere.setText(student.filiere)
        binding.actvNiveau.setText(student.niveau, false)
        binding.etTelephone.setText(student.telephone)
        binding.etEmail.setText(student.email)
    }

    // ============================================================
    // Listeners
    // ============================================================

    private fun setupListeners() {

        binding.tilDateNaissance.setEndIconOnClickListener { showDatePicker() }
        binding.etDateNaissance.setOnClickListener { showDatePicker() }

        binding.btnSave.setOnClickListener { attemptSave() }

        // Effacer erreurs
        binding.etMatricule.setOnFocusChangeListener { _, _ -> binding.tilMatricule.error = null }
        binding.etNom.setOnFocusChangeListener { _, _ -> binding.tilNom.error = null }
        binding.etPrenom.setOnFocusChangeListener { _, _ -> binding.tilPrenom.error = null }
        binding.etFiliere.setOnFocusChangeListener { _, _ -> binding.tilFiliere.error = null }
        binding.etTelephone.setOnFocusChangeListener { _, _ -> binding.tilTelephone.error = null }
        binding.etEmail.setOnFocusChangeListener { _, _ -> binding.tilEmail.error = null }
    }

    // ============================================================
    // DatePicker
    // ============================================================

    private fun showDatePicker() {
        val calendar = Calendar.getInstance()

        // Parser la date existante si disponible
        val existing = binding.etDateNaissance.text.toString()
        if (existing.isNotEmpty()) {
            try {
                val parts = existing.split("/")
                if (parts.size == 3) {
                    calendar.set(parts[2].toInt(), parts[1].toInt() - 1, parts[0].toInt())
                }
            } catch (e: Exception) {
                // Ignorer l'erreur de parsing → utiliser la date courante
            }
        }

        DatePickerDialog(
            this,
            { _, year, month, dayOfMonth ->
                val date = String.format("%02d/%02d/%04d", dayOfMonth, month + 1, year)
                binding.etDateNaissance.setText(date)
                binding.tilDateNaissance.error = null
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).also { picker ->
            picker.datePicker.maxDate = System.currentTimeMillis()
            picker.show()
        }
    }

    // ============================================================
    // Tentative de sauvegarde
    // ============================================================

    private fun attemptSave() {
        val student = currentStudent ?: return

        val matricule = binding.etMatricule.text.toString().trim()
        val nom = binding.etNom.text.toString().trim()
        val prenom = binding.etPrenom.text.toString().trim()
        val sexe = binding.actvSexe.text.toString().trim()
        val dateNaissance = binding.etDateNaissance.text.toString().trim()
        val filiere = binding.etFiliere.text.toString().trim()
        val niveau = binding.actvNiveau.text.toString().trim()
        val telephone = binding.etTelephone.text.toString().trim()
        val email = binding.etEmail.text.toString().trim()

        if (!validateFields(
                matricule, nom, prenom, sexe,
                dateNaissance, filiere, niveau, telephone, email
            )
        ) return

        showLoading(true)

        val updatedStudent = Student(
            id = student.id,
            matricule = matricule,
            nom = nom,
            prenom = prenom,
            sexe = sexe,
            dateNaissance = dateNaissance,
            filiere = filiere,
            niveau = niveau,
            telephone = telephone,
            email = email
        )

        studentRepository.updateStudent(
            student = updatedStudent,
            onResult = { success, matriculeExists ->
                showLoading(false)
                when {
                    matriculeExists -> {
                        binding.tilMatricule.error = getString(R.string.error_matricule_exists)
                    }
                    success -> {
                        Snackbar.make(
                            binding.root,
                            getString(R.string.msg_student_updated),
                            Snackbar.LENGTH_SHORT
                        ).setBackgroundTint(getColor(R.color.color_success))
                            .setTextColor(getColor(R.color.md_on_primary))
                            .show()
                        binding.root.postDelayed({ finish() }, 800)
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
    // Validation
    // ============================================================

    private fun validateFields(
        matricule: String, nom: String, prenom: String,
        sexe: String, dateNaissance: String, filiere: String,
        niveau: String, telephone: String, email: String
    ): Boolean {
        var isValid = true
        clearErrors()

        if (matricule.isEmpty()) { binding.tilMatricule.error = getString(R.string.error_field_required); isValid = false }
        if (nom.isEmpty()) { binding.tilNom.error = getString(R.string.error_field_required); isValid = false }
        if (prenom.isEmpty()) { binding.tilPrenom.error = getString(R.string.error_field_required); isValid = false }
        if (sexe.isEmpty()) { binding.tilSexe.error = getString(R.string.error_field_required); isValid = false }
        if (dateNaissance.isEmpty()) { binding.tilDateNaissance.error = getString(R.string.error_field_required); isValid = false }
        if (filiere.isEmpty()) { binding.tilFiliere.error = getString(R.string.error_field_required); isValid = false }
        if (niveau.isEmpty()) { binding.tilNiveau.error = getString(R.string.error_field_required); isValid = false }

        if (telephone.isEmpty()) {
            binding.tilTelephone.error = getString(R.string.error_field_required)
            isValid = false
        } else if (telephone.length < 8) {
            binding.tilTelephone.error = getString(R.string.error_phone_invalid)
            isValid = false
        }

        if (email.isEmpty()) {
            binding.tilEmail.error = getString(R.string.error_field_required)
            isValid = false
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.tilEmail.error = getString(R.string.error_email_invalid)
            isValid = false
        }

        return isValid
    }

    // ============================================================
    // UI helpers
    // ============================================================

    private fun clearErrors() {
        binding.tilMatricule.error = null
        binding.tilNom.error = null
        binding.tilPrenom.error = null
        binding.tilSexe.error = null
        binding.tilDateNaissance.error = null
        binding.tilFiliere.error = null
        binding.tilNiveau.error = null
        binding.tilTelephone.error = null
        binding.tilEmail.error = null
    }

    private fun showLoading(show: Boolean) {
        binding.progressBar.visibility = if (show) View.VISIBLE else View.GONE
        binding.btnSave.isEnabled = !show
    }

    private fun showError(message: String) {
        Snackbar.make(binding.root, message, Snackbar.LENGTH_LONG)
            .setBackgroundTint(getColor(R.color.md_error))
            .setTextColor(getColor(R.color.md_on_error))
            .show()
    }
}