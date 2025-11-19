package com.example.linguaplayindia.auth

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.linguaplayindia.databinding.ActivitySignupBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

class SignupActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySignupBinding
    private lateinit var auth: FirebaseAuth
    private val database = FirebaseDatabase.getInstance().reference

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivitySignupBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()

        // Back button
        binding.btnBack.setOnClickListener {
            finish()
        }

        binding.btnCreate.setOnClickListener {
            val email = binding.etEmail.text?.toString()?.trim() ?: ""
            val username = binding.etName.text?.toString()?.trim() ?: ""
            val password = binding.etPassword.text?.toString()?.trim() ?: ""

            if (email.isEmpty() || username.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "All fields are required", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                Toast.makeText(this, "Enter a valid email", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (password.length < 6) {
                Toast.makeText(this, "Password must be at least 6 characters", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            createAccountWithFirebase(email, password, username)
        }
    }

    private fun createAccountWithFirebase(email: String, password: String, username: String) {

        auth.createUserWithEmailAndPassword(email, password)
            .addOnSuccessListener { result ->

                val uid = result.user?.uid ?: return@addOnSuccessListener

                val userData = mapOf(
                    "uid" to uid,
                    "email" to email,
                    "name" to username,
                    "createdAt" to System.currentTimeMillis()
                )

                // Save in Realtime Database
                database.child("users")
                    .child(uid)
                    .setValue(userData)
                    .addOnSuccessListener {
                        Toast.makeText(
                            this@SignupActivity,
                            "Account created successfully!",
                            Toast.LENGTH_SHORT
                        ).show()

                        startActivity(Intent(this@SignupActivity, LoginActivity::class.java))
                        finish()
                    }
                    .addOnFailureListener { ex ->
                        Toast.makeText(
                            this@SignupActivity,
                            "Account created but failed to save user data: ${ex.message}",
                            Toast.LENGTH_LONG
                        ).show()
                    }

            }
            .addOnFailureListener { ex ->
                Toast.makeText(
                    this@SignupActivity,
                    ex.message ?: "Signup failed",
                    Toast.LENGTH_SHORT
                ).show()
            }
    }
}
