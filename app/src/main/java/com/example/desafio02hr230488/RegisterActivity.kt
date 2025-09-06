package com.example.desafio02hr230488

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.UserProfileChangeRequest

class RegisterActivity : AppCompatActivity() {

    private val auth by lazy { FirebaseAuth.getInstance() }

    private lateinit var txtName: EditText
    private lateinit var txtEmail: EditText
    private lateinit var txtPassword: EditText
    private lateinit var txtPassword2: EditText
    private lateinit var btnRegister: Button
    private lateinit var tvLogin: TextView
    private lateinit var progress: ProgressBar

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        // UI refs
        txtName = findViewById(R.id.txtName)
        txtEmail = findViewById(R.id.txtEmail)
        txtPassword = findViewById(R.id.txtPassword)
        txtPassword2 = findViewById(R.id.txtPassword2)
        btnRegister = findViewById(R.id.btnRegister)
        tvLogin = findViewById(R.id.textViewLogin)
        progress = findViewById(R.id.progress)

        tvLogin.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }

        btnRegister.setOnClickListener { tryRegister() }
    }

    private fun tryRegister() {
        val name = txtName.text.toString().trim()
        val email = txtEmail.text.toString().trim()
        val pass  = txtPassword.text.toString()
        val pass2 = txtPassword2.text.toString()

        // Validaciones
        var valid = true

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            txtEmail.error = "Correo inválido"
            valid = false
        } else txtEmail.error = null

        if (pass.length < 6) {
            txtPassword.error = "Mínimo 6 caracteres"
            valid = false
        } else txtPassword.error = null

        if (pass2 != pass) {
            txtPassword2.error = "No coincide"
            valid = false
        } else txtPassword2.error = null

        if (!valid) return

        setLoading(true)
        auth.createUserWithEmailAndPassword(email, pass)
            .addOnSuccessListener { result ->
                // guardar displayName para el saludo en Welcome
                val user = result.user
                val display = if (name.isNotBlank()) name else email.substringBefore("@")
                val updates = UserProfileChangeRequest.Builder()
                    .setDisplayName(display)
                    .build()
                user?.updateProfile(updates)?.addOnCompleteListener {
                    setLoading(false)
                    goToWelcome()
                }
            }
            .addOnFailureListener { e ->
                setLoading(false)
                toast(e.localizedMessage ?: "Error registrando")
            }
    }

    private fun goToWelcome() {
        startActivity(Intent(this, WelcomeActivity::class.java))
        finish()
    }

    private fun setLoading(value: Boolean) {
        progress.visibility = if (value) android.view.View.VISIBLE else android.view.View.GONE
        btnRegister.isEnabled = !value
    }

    private fun Context.toast(msg: String) =
        Toast.makeText(this, msg, Toast.LENGTH_LONG).show()
}
