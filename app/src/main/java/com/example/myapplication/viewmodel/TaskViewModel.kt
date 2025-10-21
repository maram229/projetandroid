package com.example.myapplication.viewmodel


import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.viewModelScope
import com.example.myapplication.models.TaskDatabase
import com.example.myapplication.models.TaskEntity
import kotlinx.coroutines.launch

class TaskViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = TaskDatabase.getDatabase(application).taskDao()
    val allTasks: LiveData<List<TaskEntity>> = dao.getAllTasks()

    fun insert(task: TaskEntity) = viewModelScope.launch {
        dao.insert(task)
    }

    fun update(task: TaskEntity) = viewModelScope.launch {
        dao.update(task)
    }

    fun delete(task: TaskEntity) = viewModelScope.launch {
        dao.delete(task)
    }
}
