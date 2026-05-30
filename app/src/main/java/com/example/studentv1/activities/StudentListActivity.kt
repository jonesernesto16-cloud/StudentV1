package com.example.studentv1.activities

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.studentv1.R
import android.content.Intent
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.studentv1.adapters.StudentAdapter
import com.example.studentv1.databinding.ActivityStudentListBinding
import com.example.studentv1.entities.Student
import com.example.studentv1.repository.StudentRepository

/**
 * StudentListActivity — Affiche la liste complète des étudiants
 * avec une recherche instantanée et un FAB pour en ajouter.
 */
class StudentListActivity : AppCompatActivity() {

    private lateinit var binding: ActivityStudentListBinding
    private lateinit var studentRepository: StudentRepository
    private lateinit var adapter: StudentAdapter

    // Liste complète (pour la recherche)
    private var allStudents: List<Student> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityStudentListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        studentRepository = StudentRepository(this)

        setupRecyclerView()
        setupListeners()
    }

    override fun onResume() {
        super.onResume()
        // Recharger la liste à chaque retour (après ajout/modif/suppression)
        loadStudents()
    }

    // ============================================================
    // Configuration RecyclerView
    // ============================================================

    private fun setupRecyclerView() {
        adapter = StudentAdapter(mutableListOf()) { student ->
            // Clic sur un étudiant → Détails
            navigateToDetail(student)
        }
        binding.recyclerView.layoutManager = LinearLayoutManager(this)
        binding.recyclerView.adapter = adapter
    }

    // ============================================================
    // Chargement des étudiants
    // ============================================================

    private fun loadStudents() {
        showLoading(true)
        studentRepository.getAllStudents(
            onResult = { students ->
                showLoading(false)
                allStudents = students
                adapter.updateList(students)
                updateUI(students)
            },
            onError = {
                showLoading(false)
                showEmpty(getString(R.string.msg_no_students))
            }
        )
    }

    // ============================================================
    // Mise à jour de l'interface
    // ============================================================

    private fun updateUI(students: List<Student>) {
        val count = students.size
        binding.tvCount.text = "$count étudiant(s)"

        if (students.isEmpty()) {
            val query = binding.etSearch.text.toString().trim()
            if (query.isNotEmpty()) {
                showEmpty(getString(R.string.msg_search_no_result))
            } else {
                showEmpty(getString(R.string.msg_no_students))
            }
        } else {
            binding.layoutEmpty.visibility = View.GONE
            binding.recyclerView.visibility = View.VISIBLE
        }
    }

    private fun showEmpty(message: String) {
        binding.tvEmptyMessage.text = message
        binding.layoutEmpty.visibility = View.VISIBLE
        binding.recyclerView.visibility = View.GONE
    }

    private fun showLoading(show: Boolean) {
        binding.progressBar.visibility = if (show) View.VISIBLE else View.GONE
        if (show) {
            binding.recyclerView.visibility = View.GONE
            binding.layoutEmpty.visibility = View.GONE
        }
    }

    // ============================================================
    // Listeners
    // ============================================================

    private fun setupListeners() {

        // Bouton retour
        binding.btnBack.setOnClickListener { finish() }

        // FAB Ajouter
        binding.fabAdd.setOnClickListener {
            startActivity(Intent(this, AddStudentActivity::class.java))
        }

        // Recherche instantanée
        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                val query = s.toString().trim()
                filterStudents(query)
            }
        })
    }

    // ============================================================
    // Recherche / Filtrage
    // ============================================================

    private fun filterStudents(query: String) {
        if (query.isEmpty()) {
            // Afficher tous les étudiants
            adapter.updateList(allStudents)
            updateUI(allStudents)
        } else {
            // Filtrage en temps réel sur la liste en mémoire
            val filtered = allStudents.filter { student ->
                student.nom.contains(query, ignoreCase = true) ||
                        student.prenom.contains(query, ignoreCase = true) ||
                        student.matricule.contains(query, ignoreCase = true) ||
                        student.filiere.contains(query, ignoreCase = true)
            }
            adapter.updateList(filtered)
            updateUI(filtered)
        }
    }

    // ============================================================
    // Navigation
    // ============================================================

    private fun navigateToDetail(student: Student) {
        val intent = Intent(this, StudentDetailActivity::class.java)
        intent.putExtra(StudentDetailActivity.EXTRA_STUDENT_ID, student.id)
        startActivity(intent)
    }
}