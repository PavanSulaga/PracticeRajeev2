package com.example.practicerajeev2

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class StudentViewModel @Inject constructor(
    private val studentDao: StudentDao
) : ViewModel() {

    private val _state = MutableStateFlow<StudentState>(StudentState.Empty)
    val state: StateFlow<StudentState> = _state

    fun onAction(event: StudentAction) {
        when (event) {
            is StudentAction.InsertStudent -> {
                viewModelScope.launch {
                    _state.value = StudentState.Loading
                    try {
                        studentDao.insertStudent(Student(name = event.name, age = event.age))
                        _state.value = StudentState.Empty
                    } catch (e: Exception) {
                        _state.value = StudentState.Error(e.message ?: "Unknown error")
                    }
                }
            }
            is StudentAction.GetStudentsByAge -> {
                viewModelScope.launch {
                    _state.value = StudentState.Loading
                    try {
                        val students = studentDao.getStudentsByAge(event.age)
                        if (students.isNotEmpty()) {
                            _state.value = StudentState.Success(students)
                        } else {
                            _state.value = StudentState.Empty
                        }
                    } catch (e: Exception) {
                        _state.value = StudentState.Error(e.message ?: "Unknown error")
                    }
                }
            }
            is StudentAction.ClearAllStudents -> {
                viewModelScope.launch {
                    _state.value = StudentState.Loading
                    try {
                        studentDao.clearAllStudents()
                        _state.value = StudentState.Empty
                    } catch (e: Exception) {
                        _state.value = StudentState.Error(e.message ?: "Unknown error")
                    }
                }
            }
        }
    }
}


