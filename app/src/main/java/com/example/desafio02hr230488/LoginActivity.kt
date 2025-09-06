package com.example.desafio02hr230488

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.view.inputmethod.EditorInfo
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth

class LoginActivity : AppCompatActivity() {

    private val auth by lazy { FirebaseAuth.getInstance() }

    private lateinit var txtEmail: EditText
    private lateinit var txtPassword: EditText
    private lateinit var btnLogin: Button
    private lateinit var tvRegister: TextView
    private lateinit var progress: ProgressBar

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        // Referencias UI
        txtEmail = findViewById(R.id.txtEmail)
        txtPassword = findViewById(R.id.txtPassword)
        btnLogin = findViewById(R.id.btnLogin)
        tvRegister = findViewById(R.id.textViewRegister)
        progress = findViewById(R.id.progress)

        // Ir a registro
        tvRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }

        // Login al presionar botón
        btnLogin.setOnClickListener { tryLogin() }

        // Login al presionar "done" en el teclado de contraseña
        txtPassword.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                tryLogin(); true
            } else false
        }
    }

    // Si ya hay sesión y el usuario vino aquí manualmente, lo enviamos a Welcome
    override fun onStart() {
        super.onStart()
        if (auth.currentUser != null) {
            goToWelcome()
        }
    }

    private fun tryLogin() {
        val email = txtEmail.text.toString().trim()
        val pass = txtPassword.text.toString()

        // Validaciones
        var valid = true
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            txtEmail.error = "Correo inválido"
            valid = false
        } else txtEmail.error = null

        if (pass.isEmpty()) {
            txtPassword.error = "Ingresa tu contraseña"
            valid = false
        } else txtPassword.error = null

        if (!valid) return

        setLoading(true)
        auth.signInWithEmailAndPassword(email, pass)
            .addOnSuccessListener {
                setLoading(false)
                goToWelcome()
            }
            .addOnFailureListener { e ->
                setLoading(false)
                toast("Credenciales incorrectas o cuenta inexistente")
                toast(e.localizedMessage ?: "Error de autenticación")
            }
    }

    private fun goToWelcome() {
        startActivity(Intent(this, WelcomeActivity::class.java))
        finish()
    }

    private fun setLoading(value: Boolean) {
        progress.visibility = if (value) android.view.View.VISIBLE else android.view.View.GONE
        btnLogin.isEnabled = !value
    }

    private fun Context.toast(msg: String) =
        Toast.makeText(this, msg, Toast.LENGTH_LONG).show()
}
