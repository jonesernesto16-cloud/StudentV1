package com.example.studentv1.activities

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.studentv1.databinding.ActivityMainBinding
import android.content.Intent
import com.example.studentv1.utils.SessionManager

/**
 * MainActivity — Point d'entrée et routeur de l'application.
 * Vérifie si une session existe :
 * - Session active → DashboardActivity
 * - Pas de session → LoginActivity
 * Cette Activity n'a pas de layout propre, elle redirige immédiatement.
 */
class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val sessionManager = SessionManager(this)

        val intent = if (sessionManager.isLoggedIn()) {
            Intent(this, DashboardActivity::class.java)
        } else {
            Intent(this, LoginActivity::class.java)
        }

        // Flags pour effacer la pile d'activités
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}