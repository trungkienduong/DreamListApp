package com.example.dream_list.repository

import com.example.dream_list.data.local.TaskDao
import com.example.dream_list.data.model.Task

class TaskRepository(
    private val taskDao: TaskDao
) {

    val allTasks = taskDao.getAllTasks()

    suspend fun insert(task: Task) {
        taskDao.insertTask(task)
    }

    suspend fun update(task: Task) {
        taskDao.updateTask(task)
    }

    suspend fun delete(task: Task) {
        taskDao.deleteTask(task)
    }

    suspend fun getTaskById(id: Int): Task? {
        return taskDao.getTaskById(id)
    }
}