package com.example.practicerajeev2

import com.example.practicerajeev2.datalayer.Note
import com.example.practicerajeev2.datalayer.NoteDao
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class NoteRepository @Inject constructor(private val noteDao: NoteDao) {

    val allNotes: Flow<List<Note>> = noteDao.getAllNotes()
    suspend fun insert(note: Note) = noteDao.insert(note)

}
