package com.example.desafio02hr230488

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ServerValue
import java.text.SimpleDateFormat
import java.util.*

class TaskFormActivity : AppCompatActivity() {

    private val auth by lazy { FirebaseAuth.getInstance() }
    private var tasksRef: DatabaseReference? = null

    private lateinit var tvFormTitle: TextView
    private lateinit var etTitle: EditText
    private lateinit var etDescription: EditText
    private lateinit var swDone: Switch
    private lateinit var tvCreatedAt: TextView
    private lateinit var btnSave: Button
    private lateinit var progress: ProgressBar

    // Estado para modo edición
    private var mode: String = "create"
    private var taskId: String? = null
    private var createdAt: Long? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_task_form)

        // Referencias UI
        tvFormTitle = findViewById(R.id.tvFormTitle)
        etTitle = findViewById(R.id.etTitle)
        etDescription = findViewById(R.id.etDescription)
        swDone = findViewById(R.id.swDone)
        tvCreatedAt = findViewById(R.id.tvCreatedAt)
        btnSave = findViewById(R.id.btnSave)
        progress = findViewById(R.id.progress)

        // Verifica sesión
        val user = auth.currentUser
        if (user == null) {
            Toast.makeText(this, "Sesión expirada. Inicia sesión de nuevo.", Toast.LENGTH_LONG).show()
            finish()
            return
        }
        tasksRef = FirebaseDatabase.getInstance().getReference("tasks").child(user.uid)

        // Lee extras
        mode = intent.getStringExtra("mode") ?: "create"
        if (mode == "edit") {
            taskId = intent.getStringExtra("id")
            etTitle.setText(intent.getStringExtra("title") ?: "")
            etDescription.setText(intent.getStringExtra("description") ?: "")
            val status = intent.getStringExtra("status") ?: "pending"
            swDone.isChecked = status == "done"
            createdAt = intent.getLongExtra("createdAt", 0L).takeIf { it != 0L }

            tvFormTitle.text = "Editar tarea"
            // Mostrar fecha si existe
            createdAt?.let {
                tvCreatedAt.visibility = android.view.View.VISIBLE
                val df = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
                tvCreatedAt.text = "Creada: ${df.format(Date(it))}"
            }
        } else {
            tvFormTitle.text = "Nueva tarea"
        }

        btnSave.setOnClickListener { saveTask() }
    }

    private fun setLoading(v: Boolean) {
        progress.visibility = if (v) android.view.View.VISIBLE else android.view.View.GONE
        btnSave.isEnabled = !v
    }

    private fun saveTask() {
        val title = etTitle.text.toString().trim()
        val description = etDescription.text.toString().trim()
        val status = if (swDone.isChecked) "done" else "pending"

        // Validación título obligatorio
        if (title.isEmpty()) {
            etTitle.error = "El título es obligatorio"
            return
        } else etTitle.error = null

        setLoading(true)

        if (mode == "create") {
            // push() con createdAt = ServerValue.TIMESTAMP
            val key = tasksRef?.push()?.key
            if (key == null) {
                setLoading(false)
                Toast.makeText(this, "No se pudo generar id", Toast.LENGTH_LONG).show()
                return
            }
            val data = mapOf(
                "id" to key,
                "title" to title,
                "description" to if (description.isEmpty()) null else description,
                "status" to status,
                "createdAt" to ServerValue.TIMESTAMP
            )
            tasksRef?.child(key)?.setValue(data)
                ?.addOnSuccessListener {
                    setLoading(false)
                    Toast.makeText(this, "Tarea creada", Toast.LENGTH_SHORT).show()
                    finish()
                }?.addOnFailureListener {
                    setLoading(false)
                    Toast.makeText(this, it.localizedMessage ?: "Error al crear", Toast.LENGTH_LONG).show()
                }

        } else {

            val id = taskId
            if (id == null) {
                setLoading(false)
                Toast.makeText(this, "ID inválido", Toast.LENGTH_LONG).show()
                return
            }
            val updates = mutableMapOf<String, Any?>(
                "title" to title,
                "description" to if (description.isEmpty()) null else description,
                "status" to status
            )
            tasksRef?.child(id)?.updateChildren(updates)
                ?.addOnSuccessListener {
                    setLoading(false)
                    Toast.makeText(this, "Tarea actualizada", Toast.LENGTH_SHORT).show()
                    finish()
                }?.addOnFailureListener {
                    setLoading(false)
                    Toast.makeText(this, it.localizedMessage ?: "Error al actualizar", Toast.LENGTH_LONG).show()
                }
        }
    }
}
