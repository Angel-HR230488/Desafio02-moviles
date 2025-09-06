package com.example.desafio02hr230488.ui.tasks

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.desafio02hr230488.R
import com.example.desafio02hr230488.data.Task
import com.example.desafio02hr230488.LoginActivity
import com.example.desafio02hr230488.TaskFormActivity
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

class TasksActivity : AppCompatActivity() {

    private val auth by lazy { FirebaseAuth.getInstance() }
    private lateinit var rv: RecyclerView
    private lateinit var tvEmpty: TextView
    private lateinit var btnLogout: Button
    private lateinit var fabAdd: FloatingActionButton

    private var tasksRef: DatabaseReference? = null
    private var listener: ValueEventListener? = null
    private lateinit var adapter: TaskAdapter
    private val items = mutableListOf<Task>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_tasks)

        rv = findViewById(R.id.rvTasks)
        tvEmpty = findViewById(R.id.tvEmpty)
        btnLogout = findViewById(R.id.btnLogout)
        fabAdd = findViewById(R.id.fabAdd)

        // sesion
        val user = auth.currentUser
        if (user == null) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        // Firebase
        tasksRef = FirebaseDatabase.getInstance()
            .getReference("tasks")
            .child(user.uid)


        adapter = TaskAdapter(
            items,
            onToggle = { task, checked -> toggleTask(task, checked) },
            onClick = { task -> goEdit(task) },
            onLongClick = { task -> confirmDelete(task) }
        )
        rv.layoutManager = LinearLayoutManager(this)
        rv.adapter = adapter

        // Escuchar cambios en tiempo real
        listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val list = mutableListOf<Task>()
                for (child in snapshot.children) {
                    val t = child.getValue(Task::class.java)
                    t?.id = child.key
                    if (t != null) list.add(t)
                }
                list.sortByDescending { it.createdAt ?: 0 }
                adapter.submitList(list)
                tvEmpty.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@TasksActivity,
                    "Error: ${error.message}", Toast.LENGTH_LONG).show()
            }
        }
        tasksRef?.addValueEventListener(listener as ValueEventListener)

        // Botones
        fabAdd.setOnClickListener {
            // Crear nueva
            val i = Intent(this, TaskFormActivity::class.java)
            i.putExtra("mode", "create")
            startActivity(i)
        }

        btnLogout.setOnClickListener {
            auth.signOut()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }

    private fun toggleTask(task: Task, checked: Boolean) {
        val newStatus = if (checked) "done" else "pending"
        val id = task.id ?: return
        tasksRef?.child(id)?.child("status")?.setValue(newStatus)
    }

    private fun goEdit(task: Task) {
        val i = Intent(this, TaskFormActivity::class.java)
        i.putExtra("mode", "edit")
        i.putExtra("id", task.id)
        i.putExtra("title", task.title)
        i.putExtra("description", task.description)
        i.putExtra("status", task.status)
        i.putExtra("createdAt", task.createdAt ?: 0L)
        startActivity(i)
    }

    private fun confirmDelete(task: Task) {
        val id = task.id ?: return
        AlertDialog.Builder(this)
            .setTitle("Eliminar")
            .setMessage("¿Eliminar \"${task.title}\"?")
            .setPositiveButton("Eliminar") { _, _ ->
                tasksRef?.child(id)?.removeValue()
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    override fun onDestroy() {
        super.onDestroy()
        listener?.let { tasksRef?.removeEventListener(it) }
    }
}
