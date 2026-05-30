package com.example.studentv1.activities

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.studentv1.R
import android.content.Intent
import androidx.appcompat.app.AlertDialog
import com.example.studentv1.databinding.ActivityStudentDetailBinding
import com.example.studentv1.entities.Student
import com.example.studentv1.repository.StudentRepository
import com.google.android.material.snackbar.Snackbar

/**
 * StudentDetailActivity — Affiche toutes les informations
 * d'un étudiant avec les actions Modifier et Supprimer.
 */
class StudentDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityStudentDetailBinding
    private lateinit var studentRepository: StudentRepository
    private var currentStudent: Student? = null

    companion object {
        const val EXTRA_STUDENT_ID = "extra_student_id"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityStudentDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        studentRepository = StudentRepository(this)

        val studentId = intent.getIntExtra(EXTRA_STUDENT_ID, -1)
        if (studentId == -1) {
            finish()
            return
        }

        loadStudent(studentId)
        setupListeners()
    }

    // ============================================================
    // Chargement des données de l'étudiant
    // ============================================================

    private fun loadStudent(id: Int) {
        studentRepository.getStudentById(
            id = id,
            onResult = { student ->
                if (student != null) {
                    currentStudent = student
                    populateUI(student)
                } else {
                    finish()
                }
            },
            onError = { finish() }
        )
    }

    // ============================================================
    // Remplissage de l'interface
    // ============================================================

    private fun populateUI(student: Student) {

        // Header
        binding.tvInitials.text = student.initials()
        binding.tvFullName.text = student.fullName()
        binding.tvMatricule.text = student.matricule

        // Couleur avatar selon sexe
        if (student.sexe.equals("Masculin", ignoreCase = true)) {
            binding.cardAvatar.setCardBackgroundColor(
                getColor(R.color.md_primary).and(0x33FFFFFF.toInt())
            )
        }

        // Informations personnelles
        binding.rowSexe.tvLabel.text = getString(R.string.label_sexe)
        binding.rowSexe.tvValue.text = student.sexe

        binding.rowDateNaissance.tvLabel.text = getString(R.string.label_date_naissance)
        binding.rowDateNaissance.tvValue.text = student.dateNaissance

        // Informations académiques
        binding.rowFiliere.tvLabel.text = getString(R.string.label_filiere)
        binding.rowFiliere.tvValue.text = student.filiere

        binding.rowNiveau.tvLabel.text = getString(R.string.label_niveau)
        binding.rowNiveau.tvValue.text = student.niveau

        // Coordonnées
        binding.rowTelephone.tvLabel.text = getString(R.string.label_telephone)
        binding.rowTelephone.tvValue.text = student.telephone

        binding.rowEmail.tvLabel.text = getString(R.string.label_email)
        binding.rowEmail.tvValue.text = student.email
    }

    // ============================================================
    // Listeners
    // ============================================================

    private fun setupListeners() {

        // Retour
        binding.btnBack.setOnClickListener { finish() }

        // Modifier
        binding.btnEdit.setOnClickListener {
            currentStudent?.let { student ->
                val intent = Intent(this, EditStudentActivity::class.java)
                intent.putExtra(EditStudentActivity.EXTRA_STUDENT_ID, student.id)
                startActivity(intent)
            }
        }

        // Supprimer
        binding.btnDelete.setOnClickListener {
            showDeleteConfirmation()
        }
    }

    // ============================================================
    // Suppression — Étape 17
    // ============================================================

    private fun showDeleteConfirmation() {
        AlertDialog.Builder(this)
            .setTitle("Supprimer l'étudiant")
            .setMessage(getString(R.string.msg_delete_confirm))
            .setPositiveButton(getString(R.string.btn_delete)) { _, _ ->
                deleteStudent()
            }
            .setNegativeButton(getString(R.string.btn_cancel), null)
            .show()
    }

    private fun deleteStudent() {
        val student = currentStudent ?: return

        studentRepository.deleteStudent(
            studentId = student.id,
            onResult = { success ->
                if (success) {
                    Snackbar.make(
                        binding.root,
                        getString(R.string.msg_student_deleted),
                        Snackbar.LENGTH_SHORT
                    ).setBackgroundTint(getColor(R.color.color_success))
                        .setTextColor(getColor(R.color.md_on_primary))
                        .show()
                    // Retour à la liste après suppression
                    binding.root.postDelayed({ finish() }, 800)
                } else {
                    Snackbar.make(
                        binding.root,
                        "Erreur lors de la suppression.",
                        Snackbar.LENGTH_LONG
                    ).setBackgroundTint(getColor(R.color.md_error))
                        .setTextColor(getColor(R.color.md_on_error))
                        .show()
                }
            },
            onError = { e ->
                Snackbar.make(
                    binding.root,
                    "Erreur : ${e.message}",
                    Snackbar.LENGTH_LONG
                ).setBackgroundTint(getColor(R.color.md_error))
                    .setTextColor(getColor(R.color.md_on_error))
                    .show()
            }
        )
    }

    override fun onResume() {
        super.onResume()
        // Recharger les données après modification
        currentStudent?.let { loadStudent(it.id) }
    }
}