package com.example.iptfinal.repository

import com.example.iptfinal.model.Flashcard
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

class FlashcardRepository {
    private val db = FirebaseDatabase.getInstance().reference
    private val auth = FirebaseAuth.getInstance()

    private fun userId(): String = auth.currentUser?.uid ?: "anonymous"
    private fun flashcardsRef() = db.child("users").child(userId()).child("flashcards")

    suspend fun addFlashcard(flashcard: Flashcard): Result<String> = suspendCancellableCoroutine { continuation ->
        val key = flashcardsRef().push().key
        if (key == null) {
            continuation.resume(Result.failure(Exception("Failed to generate key")))
            return@suspendCancellableCoroutine
        }
        val newFlashcard = flashcard.copy(id = key, userId = userId())
        flashcardsRef().child(key).setValue(newFlashcard) { error, _ ->
            if (error == null) {
                continuation.resume(Result.success(key))
            } else {
                continuation.resume(Result.failure(Exception(error.message)))
            }
        }
    }

    suspend fun getFlashcards(): Result<List<Flashcard>> = suspendCancellableCoroutine { continuation ->
        flashcardsRef().get().addOnSuccessListener { snapshot ->
            val flashcards = snapshot.children.mapNotNull { it.getValue(Flashcard::class.java) }
            continuation.resume(Result.success(flashcards))
        }.addOnFailureListener {
            continuation.resume(Result.failure(it))
        }
    }

    suspend fun getFlashcardsBySubject(subject: String): Result<List<Flashcard>> = suspendCancellableCoroutine { continuation ->
        flashcardsRef().orderByChild("subject").equalTo(subject).get()
            .addOnSuccessListener { snapshot ->
                val flashcards = snapshot.children.mapNotNull { it.getValue(Flashcard::class.java) }
                continuation.resume(Result.success(flashcards))
            }
            .addOnFailureListener {
                continuation.resume(Result.failure(it))
            }
    }

    suspend fun updateFlashcard(flashcard: Flashcard): Result<Unit> = suspendCancellableCoroutine { continuation ->
        flashcardsRef().child(flashcard.id).setValue(flashcard) { error, _ ->
            if (error == null) {
                continuation.resume(Result.success(Unit))
            } else {
                continuation.resume(Result.failure(Exception(error.message)))
            }
        }
    }

    suspend fun deleteFlashcard(id: String): Result<Unit> = suspendCancellableCoroutine { continuation ->
        flashcardsRef().child(id).removeValue { error, _ ->
            if (error == null) {
                continuation.resume(Result.success(Unit))
            } else {
                continuation.resume(Result.failure(Exception(error.message)))
            }
        }
    }
}