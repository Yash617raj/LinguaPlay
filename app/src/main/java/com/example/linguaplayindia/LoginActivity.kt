package com.example.linguaplayindia.auth

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import com.example.linguaplayindia.HomeActivity
import com.example.linguaplayindia.databinding.ActivityLoginBinding
import com.google.firebase.auth.FirebaseAuth
import java.util.concurrent.Executor

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var auth: FirebaseAuth
    private lateinit var executor: Executor
    private lateinit var prompt: BiometricPrompt

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()

        // If user already logged in → go to home
        auth.currentUser?.let {
            startActivity(Intent(this, HomeActivity::class.java))
            finish()
            return
        }

        binding.btnSignup.setOnClickListener {
            startActivity(Intent(this, SignupActivity::class.java))
        }

        binding.btnLogin.setOnClickListener {
            val email = binding.etEmail.text?.toString()?.trim() ?: ""
            val password = binding.etPassword.text?.toString()?.trim() ?: ""

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please enter email and password", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            loginWithFirebase(email, password)
        }

        binding.btnBiometric.setOnClickListener {
            setupBiometric()
        }
    }

    private fun loginWithFirebase(email: String, password: String) {

        auth.signInWithEmailAndPassword(email, password)
            .addOnSuccessListener {

                val prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE).edit()

                prefs.putString("saved_email", email)
                prefs.putString("saved_password", password)
                prefs.apply()

                startActivity(Intent(this@LoginActivity, HomeActivity::class.java))
                finish()
            }
            .addOnFailureListener { ex ->
                Toast.makeText(this, ex.message ?: "Login failed", Toast.LENGTH_SHORT).show()
            }
    }



    private fun setupBiometric() {
        val bm = BiometricManager.from(this)

        if (bm.canAuthenticate(
                BiometricManager.Authenticators.BIOMETRIC_STRONG or
                        BiometricManager.Authenticators.DEVICE_CREDENTIAL
            ) != BiometricManager.BIOMETRIC_SUCCESS
        ) {
            Toast.makeText(this, "Biometrics not available", Toast.LENGTH_SHORT).show()
            return
        }

        executor = ContextCompat.getMainExecutor(this)
        prompt = BiometricPrompt(this, executor, object : BiometricPrompt.AuthenticationCallback() {

            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                super.onAuthenticationSucceeded(result)

                val prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE)
                val savedEmail = prefs.getString("saved_email", null)
                val savedPassword = prefs.getString("saved_password", null)

                if (savedEmail == null || savedPassword == null) {
                    Toast.makeText(
                        this@LoginActivity,
                        "No Firebase session. Please login normally first.",
                        Toast.LENGTH_SHORT
                    ).show()
                    return
                }

                // Silent Firebase Login
                auth.signInWithEmailAndPassword(savedEmail, savedPassword)
                    .addOnSuccessListener {
                        startActivity(Intent(this@LoginActivity, HomeActivity::class.java))
                        finish()
                    }
                    .addOnFailureListener {
                        Toast.makeText(
                            this@LoginActivity,
                            "Biometric login failed. Please login normally again.",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
            }


            override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                super.onAuthenticationError(errorCode, errString)
                Toast.makeText(this@LoginActivity, errString, Toast.LENGTH_SHORT).show()
            }
        })

        val info = BiometricPrompt.PromptInfo.Builder()
            .setTitle("Biometric Authentication")
            .setSubtitle("Unlock using fingerprint or device PIN")
            .setAllowedAuthenticators(
                BiometricManager.Authenticators.BIOMETRIC_STRONG or
                        BiometricManager.Authenticators.DEVICE_CREDENTIAL
            )
            .build()

        prompt.authenticate(info)
    }
}
