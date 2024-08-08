package com.example.practicerajeev2

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface StudentDao {
    @Insert
    suspend fun insertStudent(student: Student)

    @Query("SELECT * FROM students WHERE age = :age")
    suspend fun getStudentsByAge(age: Int): List<Student>

    @Query("DELETE FROM students")
    suspend fun clearAllStudents()
}

