package com.example.desafio02hr230488.ui.tasks

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.desafio02hr230488.R
import com.example.desafio02hr230488.data.Task
import java.text.SimpleDateFormat
import java.util.*

class TaskAdapter(
    private var items: MutableList<Task>,
    private val onToggle: (Task, Boolean) -> Unit,
    private val onClick: (Task) -> Unit,
    private val onLongClick: (Task) -> Unit
) : RecyclerView.Adapter<TaskAdapter.TaskVH>() {

    class TaskVH(v: View) : RecyclerView.ViewHolder(v) {
        val cbDone: CheckBox = v.findViewById(R.id.cbDone)
        val tvTitle: TextView = v.findViewById(R.id.tvTitle)
        val tvDesc: TextView = v.findViewById(R.id.tvDesc)
        val tvDate: TextView = v.findViewById(R.id.tvDate)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskVH {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_task, parent, false)
        return TaskVH(view)
    }

    override fun onBindViewHolder(holder: TaskVH, position: Int) {
        val t = items[position]
        holder.tvTitle.text = t.title ?: "(sin título)"
        holder.tvDesc.text = t.description ?: ""
        val df = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        holder.tvDate.text = t.createdAt?.let { df.format(Date(it)) } ?: ""

        val done = t.status == "done"
        holder.cbDone.setOnCheckedChangeListener(null)
        holder.cbDone.isChecked = done

        holder.cbDone.setOnCheckedChangeListener { _, isChecked ->
            if ((t.status == "done") != isChecked) onToggle(t, isChecked)
        }

        holder.itemView.setOnClickListener { onClick(t) }
        holder.itemView.setOnLongClickListener { onLongClick(t); true }
    }

    override fun getItemCount(): Int = items.size

    fun submitList(newItems: List<Task>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }
}
