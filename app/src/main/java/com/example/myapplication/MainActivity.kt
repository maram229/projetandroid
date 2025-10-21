package com.example.myapplication

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.app.adapters.TaskAdapter
import com.example.app.models.Task
import com.example.myapplication.databinding.ActivityMainBinding
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.util.UUID

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var adapter: TaskAdapter
    private val tasks: MutableList<Task> = mutableListOf()

    private val prefsName = "tasks_prefs"
    private val tasksKey = "tasks_key"
    private val gson = Gson()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        loadTasks()

        adapter = TaskAdapter(
            tasks,
            onCheckedChange = { _, _ -> saveTasks() },
            onDeleteClick = { pos -> deleteTask(pos) }
        )

        binding.rvTasks.layoutManager = LinearLayoutManager(this)
        binding.rvTasks.adapter = adapter

        binding.btnAdd.setOnClickListener {
            addTaskFromInput()
        }
    }

    private fun addTaskFromInput() {
        val title = binding.etTask.text.toString().trim()

        if (title.isEmpty()) {
            Toast.makeText(this, "Please enter a task", Toast.LENGTH_SHORT).show()
            return
        }

        val task = Task(
            id = UUID.randomUUID().toString(),
            title = title,
            isDone = false
        )

        tasks.add(0, task)
        adapter.notifyItemInserted(0)
        binding.rvTasks.scrollToPosition(0)
        binding.etTask.setText("")
        saveTasks()
    }

    private fun deleteTask(pos: Int) {
        if (pos in tasks.indices) {
            tasks.removeAt(pos)
            adapter.notifyItemRemoved(pos)
            saveTasks()
        }
    }

    private fun saveTasks() {
        val json = gson.toJson(tasks)
        getSharedPreferences(prefsName, MODE_PRIVATE)
            .edit()
            .putString(tasksKey, json)
            .apply()
    }

    private fun loadTasks() {
        val json = getSharedPreferences(prefsName, MODE_PRIVATE)
            .getString(tasksKey, null)

        if (json != null) {
            val type = object : TypeToken<MutableList<Task>>() {}.type
            val loaded: MutableList<Task> = gson.fromJson(json, type)
            tasks.clear()
            tasks.addAll(loaded)
        }
    }
}
