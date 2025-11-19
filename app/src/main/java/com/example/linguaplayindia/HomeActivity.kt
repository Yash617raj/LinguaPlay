package com.example.linguaplayindia

import android.content.Intent
import android.os.Bundle
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.drawerlayout.widget.DrawerLayout
import com.example.linguaplayindia.auth.LoginActivity
import com.google.android.material.navigation.NavigationView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import java.util.*

class HomeActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        auth = FirebaseAuth.getInstance()

        // Check login
        val currentUser = auth.currentUser
        if (currentUser == null) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        val uid = currentUser.uid

        // 🔥 Fetch username from Realtime Database
        FirebaseDatabase.getInstance().reference
            .child("users")
            .child(uid)
            .get()
            .addOnSuccessListener { snapshot ->

                val name = snapshot.child("name").value?.toString() ?: "User"
                val email = snapshot.child("email").value?.toString() ?: currentUser.email

                // Update greeting
                findViewById<TextView>(R.id.tvGreetingBig).text = "Hello, $name!"
                findViewById<TextView>(R.id.tvGreetingSmall).text = getTimeGreeting()

                // Update navigation header
                val drawer = findViewById<DrawerLayout>(R.id.drawerLayout)
                val navView = findViewById<NavigationView>(R.id.navigationView)
                val header = navView.getHeaderView(0)

                header.findViewById<TextView>(R.id.headerName).text = name
                header.findViewById<TextView>(R.id.headerEmail).text = email

            }
            .addOnFailureListener {
                Toast.makeText(this, "Failed to load user profile", Toast.LENGTH_SHORT).show()
            }

        val drawer = findViewById<DrawerLayout>(R.id.drawerLayout)
        val navView = findViewById<NavigationView>(R.id.navigationView)

        findViewById<ImageButton>(R.id.btnMenu).setOnClickListener {
            drawer.open()
        }

        navView.setNavigationItemSelectedListener { item ->
            when (item.itemId) {

                R.id.navAccount -> {
                    Toast.makeText(this, "Account clicked", Toast.LENGTH_SHORT).show()
                }

                R.id.navSettings -> {
                    startActivity(Intent(this, SettingsActivity::class.java))
                }

                R.id.navLogout -> {
                    showLogoutConfirm()
                }
            }
            drawer.close()
            true
        }

        findViewById<CardView>(R.id.cardGames).setOnClickListener {
            startActivity(Intent(this, GamesActivity::class.java))
        }

        findViewById<CardView>(R.id.cardLearning).setOnClickListener {
            startActivity(Intent(this, LearningActivity::class.java))
        }

        findViewById<CardView>(R.id.cardProgress).setOnClickListener {
            startActivity(Intent(this, ProgressActivity::class.java))
        }

        findViewById<CardView>(R.id.cardUtility).setOnClickListener {
            startActivity(Intent(this, UtilityActivity::class.java))
        }
    }

    private fun showLogoutConfirm() {
        AlertDialog.Builder(this)
            .setTitle("Logout")
            .setMessage("Do you really want to logout?")
            .setPositiveButton("Yes") { _, _ ->
                auth.signOut()
                startActivity(Intent(this, LoginActivity::class.java))
                finish()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun getTimeGreeting(): String {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        return when (hour) {
            in 0..11 -> "Good Morning"
            in 12..17 -> "Good Afternoon"
            else -> "Good Evening"
        }
    }
}
