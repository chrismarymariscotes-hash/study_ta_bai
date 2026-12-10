package com.example.iptfinal.ui

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.iptfinal.R
import com.example.iptfinal.adapter.FlashcardAdapter
import com.example.iptfinal.databinding.FragmentFlashcardsBinding
import com.example.iptfinal.model.Flashcard
import com.example.iptfinal.repository.FlashcardRepository
import kotlinx.coroutines.launch

class FlashcardsFragment : Fragment() {

    private var _binding: FragmentFlashcardsBinding? = null
    private val binding get() = _binding!!
    private lateinit var adapter: FlashcardAdapter
    private val repository = FlashcardRepository()
    private val flashcards = mutableListOf<Flashcard>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentFlashcardsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = FlashcardAdapter(flashcards,
            onEdit = { card -> showAddEditDialog(card) },
            onDelete = { card -> deleteFlashcard(card) }
        )

        binding.recyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerView.adapter = adapter

        binding.fabAdd.setOnClickListener { showAddEditDialog(null) }
        binding.btnStudy.setOnClickListener { startStudyMode() }

        loadFlashcards()
    }

    private fun loadFlashcards() {
        lifecycleScope.launch {
            repository.getFlashcards()
                .onSuccess { list ->
                    flashcards.clear()
                    flashcards.addAll(list)
                    adapter.updateList(flashcards)
                    binding.btnStudy.visibility = if (list.isNotEmpty()) View.VISIBLE else View.GONE
                }
                .onFailure {
                    Toast.makeText(requireContext(), "Failed to load flashcards", Toast.LENGTH_SHORT).show()
                }
        }
    }

    private fun showAddEditDialog(flashcard: Flashcard?) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_flashcard, null)
        val etTerm = dialogView.findViewById<EditText>(R.id.etTerm)
        val etDefinition = dialogView.findViewById<EditText>(R.id.etDefinition)
        val etSubject = dialogView.findViewById<EditText>(R.id.etSubject)

        flashcard?.let {
            etTerm.setText(it.term)
            etDefinition.setText(it.definition)
            etSubject.setText(it.subject)
        }

        AlertDialog.Builder(requireContext())
            .setTitle(if (flashcard == null) "Add Flashcard" else "Edit Flashcard")
            .setView(dialogView)
            .setPositiveButton("Save") { _, _ ->
                val newCard = Flashcard(
                    id = flashcard?.id ?: "",
                    term = etTerm.text.toString(),
                    definition = etDefinition.text.toString(),
                    subject = etSubject.text.toString()
                )
                saveFlashcard(newCard)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun saveFlashcard(flashcard: Flashcard) {
        lifecycleScope.launch {
            val result = if (flashcard.id.isEmpty()) {
                repository.addFlashcard(flashcard)
            } else {
                repository.updateFlashcard(flashcard)
            }

            result.onSuccess {
                Toast.makeText(requireContext(), "Saved successfully!", Toast.LENGTH_SHORT).show()
                loadFlashcards()
            }.onFailure {
                Toast.makeText(requireContext(), "Error: ${it.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun deleteFlashcard(flashcard: Flashcard) {
        AlertDialog.Builder(requireContext())
            .setTitle("Delete Flashcard")
            .setMessage("Are you sure you want to delete this flashcard?")
            .setPositiveButton("Delete") { _, _ ->
                lifecycleScope.launch {
                    repository.deleteFlashcard(flashcard.id)
                        .onSuccess {
                            Toast.makeText(requireContext(), "Deleted", Toast.LENGTH_SHORT).show()
                            loadFlashcards()
                        }
                        .onFailure {
                            Toast.makeText(requireContext(), "Failed to delete", Toast.LENGTH_SHORT).show()
                        }
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun startStudyMode() {
        if (flashcards.isEmpty()) {
            Toast.makeText(requireContext(), "No flashcards to study", Toast.LENGTH_SHORT).show()
            return
        }
        val intent = Intent(requireContext(), StudyActivity::class.java)
        startActivity(intent)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}