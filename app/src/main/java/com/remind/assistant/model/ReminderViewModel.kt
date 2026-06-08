package com.remind.assistant.model

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ReminderViewModel(application: Application) : AndroidViewModel(application) {
    
    private val database = AppDatabase.getDatabase(application)
    private val dao = database.reminderDao()
    
    val allReminders = dao.getActiveReminders()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(), emptyList())

    fun addReminder(title: String, description: String = "") {
        viewModelScope.launch {
            dao.insert(Reminder(title = title, description = description))
        }
    }

    fun toggleComplete(reminder: Reminder) {
        viewModelScope.launch {
            dao.update(reminder.copy(isCompleted = !reminder.isCompleted))
        }
    }

    fun delete(reminder: Reminder) {
        viewModelScope.launch {
            dao.delete(reminder)
        }
    }

    fun deleteCompleted() {
        viewModelScope.launch {
            dao.deleteCompleted()
        }
    }
}