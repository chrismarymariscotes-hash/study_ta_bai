package com.example.iptfinal.repository

import com.example.iptfinal.model.Note
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

class NoteRepository {
    private val db = FirebaseDatabase.getInstance().reference
    private val auth = FirebaseAuth.getInstance()

    private fun userId(): String = auth.currentUser?.uid ?: "anonymous"
    private fun notesRef() = db.child("users").child(userId()).child("notes")

    suspend fun addNote(note: Note): Result<String> = suspendCancellableCoroutine { continuation ->
        val key = notesRef().push().key
        if (key == null) {
            continuation.resume(Result.failure(Exception("Failed to generate key")))
            return@suspendCancellableCoroutine
        }
        val newNote = note.copy(id = key, userId = userId())
        notesRef().child(key).setValue(newNote) { error, _ ->
            if (error == null) {
                continuation.resume(Result.success(key))
            } else {
                continuation.resume(Result.failure(Exception(error.message)))
            }
        }
    }

    suspend fun getNotes(): Result<List<Note>> = suspendCancellableCoroutine { continuation ->
        notesRef().get().addOnSuccessListener { snapshot ->
            val notes = snapshot.children.mapNotNull { it.getValue(Note::class.java) }
            continuation.resume(Result.success(notes))
        }.addOnFailureListener {
            continuation.resume(Result.failure(it))
        }
    }

    suspend fun updateNote(note: Note): Result<Unit> = suspendCancellableCoroutine { continuation ->
        notesRef().child(note.id).setValue(note) { error, _ ->
            if (error == null) {
                continuation.resume(Result.success(Unit))
            } else {
                continuation.resume(Result.failure(Exception(error.message)))
            }
        }
    }

    suspend fun deleteNote(id: String): Result<Unit> = suspendCancellableCoroutine { continuation ->
        notesRef().child(id).removeValue { error, _ ->
            if (error == null) {
                continuation.resume(Result.success(Unit))
            } else {
                continuation.resume(Result.failure(Exception(error.message)))
            }
        }
    }
}