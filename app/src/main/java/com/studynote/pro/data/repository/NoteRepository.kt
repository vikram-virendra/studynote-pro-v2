package com.studynote.pro.data.repository

import com.studynote.pro.data.local.NoteDao
import com.studynote.pro.data.local.NoteEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NoteRepository @Inject constructor(
    private val noteDao: NoteDao
) {
    fun observeAllNotes(): Flow<List<NoteEntity>> = noteDao.observeAllNotes()

    suspend fun getNoteById(id: Long): NoteEntity? = noteDao.getNoteById(id)

    suspend fun upsertNote(note: NoteEntity): Long =
        noteDao.upsertNote(note.copy(updatedAt = System.currentTimeMillis()))

    suspend fun updateNote(note: NoteEntity) =
        noteDao.updateNote(note.copy(updatedAt = System.currentTimeMillis()))

    suspend fun deleteNote(note: NoteEntity) = noteDao.deleteNote(note)
}
