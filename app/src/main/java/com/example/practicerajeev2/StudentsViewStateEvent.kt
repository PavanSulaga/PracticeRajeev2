package com.example.practicerajeev2

sealed class StudentAction {
    data class InsertStudent(val name: String, val age: Int) : StudentAction()
    data class GetStudentsByAge(val age: Int) : StudentAction()
    object ClearAllStudents : StudentAction()
}

sealed class StudentState {
    object Loading : StudentState()
    data class Success(val students: List<Student>) : StudentState()
    data class Error(val message: String) : StudentState()
    object Empty : StudentState()
}