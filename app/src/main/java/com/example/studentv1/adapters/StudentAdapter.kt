package com.example.studentv1.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.studentv1.R
import com.example.studentv1.databinding.ItemStudentBinding
import com.example.studentv1.entities.Student

/**
 * StudentAdapter — Adaptateur RecyclerView pour afficher
 * la liste des étudiants sous forme de cartes modernes.
 *
 * @param students Liste initiale des étudiants à afficher.
 * @param onItemClick Callback déclenché au clic sur une carte étudiant.
 */
class StudentAdapter(
    private val students: MutableList<Student>,
    private val onItemClick: (Student) -> Unit
) : RecyclerView.Adapter<StudentAdapter.StudentViewHolder>() {

    // ============================================================
    // ViewHolder
    // ============================================================

    inner class StudentViewHolder(
        private val binding: ItemStudentBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        /**
         * Lie les données d'un étudiant aux vues de la carte.
         */
        fun bind(student: Student) {

            // Initiales pour l'avatar
            binding.tvInitials.text = student.initials()

            // Nom complet
            binding.tvFullName.text = student.fullName()

            // Matricule
            binding.tvMatricule.text = student.matricule

            // Filière et niveau
            binding.tvFiliereNiveau.text = "${student.filiere} • ${student.niveau}"

            // Badge sexe avec couleur dynamique
            if (student.sexe.equals("Masculin", ignoreCase = true)) {
                binding.tvSexeBadge.text = "M"
                binding.tvSexeBadge.setBackgroundResource(R.drawable.bg_badge)
                binding.cardAvatar.setCardBackgroundColor(
                    itemView.context.getColor(R.color.md_primary_container)
                )
                binding.tvInitials.setTextColor(
                    itemView.context.getColor(R.color.md_primary)
                )
            } else {
                binding.tvSexeBadge.text = "F"
                binding.tvSexeBadge.setBackgroundResource(R.drawable.bg_badge_female)
                binding.cardAvatar.setCardBackgroundColor(
                    itemView.context.getColor(R.color.md_secondary_container)
                )
                binding.tvInitials.setTextColor(
                    itemView.context.getColor(R.color.color_female)
                )
            }

            // Clic sur la carte
            binding.root.setOnClickListener {
                onItemClick(student)
            }
        }
    }

    // ============================================================
    // Cycle de vie de l'adaptateur
    // ============================================================

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): StudentViewHolder {
        val binding = ItemStudentBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return StudentViewHolder(binding)
    }

    override fun onBindViewHolder(holder: StudentViewHolder, position: Int) {
        holder.bind(students[position])
    }

    override fun getItemCount(): Int = students.size

    // ============================================================
    // Méthodes de mise à jour de la liste
    // ============================================================

    /**
     * Remplace toute la liste par une nouvelle liste.
     * Utilisé lors de la recherche et du rechargement.
     */
    fun updateList(newList: List<Student>) {
        students.clear()
        students.addAll(newList)
        notifyDataSetChanged()
    }
}