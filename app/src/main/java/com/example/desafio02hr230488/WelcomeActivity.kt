package com.example.desafio02hr230488

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.desafio02hr230488.ui.tasks.TasksActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

class WelcomeActivity : AppCompatActivity() {

    private val auth by lazy { FirebaseAuth.getInstance() }
    private var tasksRef: DatabaseReference? = null
    private var tasksListener: ValueEventListener? = null

    private lateinit var txtWelcome: TextView
    private lateinit var tvPendingCount: TextView
    private lateinit var btnVerTareas: Button
    private lateinit var btnLogout: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_welcome)

        txtWelcome = findViewById(R.id.txtWelcome)
        tvPendingCount = findViewById(R.id.tvPendingCount)
        btnVerTareas = findViewById(R.id.btnVerTareas)
        btnLogout = findViewById(R.id.btnLogout)

        // Si no hay sesión, redirige a Login
        val user = auth.currentUser
        if (user == null) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        // Saludo
        val displayName = user.displayName?.takeIf { it.isNotBlank() }
            ?: user.email?.substringBefore("@")
            ?: "usuario"
        txtWelcome.text = "Bienvenido, $displayName"

        // Botones
        btnVerTareas.setOnClickListener {
            startActivity(Intent(this, TasksActivity::class.java))
        }
        btnLogout.setOnClickListener {
            auth.signOut()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }

        //  Conteo de pendientes, se actualiza en tiempo real

        tasksRef = FirebaseDatabase.getInstance()
            .getReference("tasks")
            .child(user.uid)

        tasksListener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                var pending = 0
                for (taskSnap in snapshot.children) {
                    val status = taskSnap.child("status").getValue(String::class.java)
                    if (status == "pending") pending++
                }
                tvPendingCount.text = pending.toString()
            }
            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@WelcomeActivity,
                    "Error leyendo tareas: ${error.message}", Toast.LENGTH_LONG).show()
            }
        }
        tasksRef?.addValueEventListener(tasksListener as ValueEventListener)
    }

    override fun onDestroy() {
        super.onDestroy()
        // Limpia el listener para evitar fugas
        tasksListener?.let { tasksRef?.removeEventListener(it) }
    }
}
