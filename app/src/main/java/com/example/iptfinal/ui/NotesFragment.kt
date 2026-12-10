package com.example.iptfinal.ui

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
import com.example.iptfinal.adapter.NoteAdapter
import com.example.iptfinal.databinding.FragmentNotesBinding
import com.example.iptfinal.model.Note
import com.example.iptfinal.repository.NoteRepository
import kotlinx.coroutines.launch

class NotesFragment : Fragment() {

    private var _binding: FragmentNotesBinding? = null
    private val binding get() = _binding!!
    private lateinit var adapter: NoteAdapter
    private val repository = NoteRepository()
    private val notes = mutableListOf<Note>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentNotesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = NoteAdapter(notes,
            onEdit = { note -> showAddEditDialog(note) },
            onDelete = { note -> deleteNote(note) }
        )

        binding.recyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerView.adapter = adapter

        binding.fabAdd.setOnClickListener { showAddEditDialog(null) }

        loadNotes()
    }

    private fun loadNotes() {
        lifecycleScope.launch {
            repository.getNotes()
                .onSuccess { list ->
                    notes.clear()
                    notes.addAll(list)
                    adapter.updateList(notes)
                }
                .onFailure {
                    Toast.makeText(requireContext(), "Failed to load notes", Toast.LENGTH_SHORT).show()
                }
        }
    }

    private fun showAddEditDialog(note: Note?) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_note, null)
        val etTitle = dialogView.findViewById<EditText>(R.id.etTitle)
        val etContent = dialogView.findViewById<EditText>(R.id.etContent)
        val etSubject = dialogView.findViewById<EditText>(R.id.etSubject)

        note?.let {
            etTitle.setText(it.title)
            etContent.setText(it.content)
            etSubject.setText(it.subject)
        }

        AlertDialog.Builder(requireContext())
            .setTitle(if (note == null) "Add Note" else "Edit Note")
            .setView(dialogView)
            .setPositiveButton("Save") { _, _ ->
                val newNote = Note(
                    id = note?.id ?: "",
                    title = etTitle.text.toString(),
                    content = etContent.text.toString(),
                    subject = etSubject.text.toString()
                )
                saveNote(newNote)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun saveNote(note: Note) {
        lifecycleScope.launch {
            val result = if (note.id.isEmpty()) {
                repository.addNote(note)
            } else {
                repository.updateNote(note)
            }

            result.onSuccess {
                Toast.makeText(requireContext(), "Saved successfully!", Toast.LENGTH_SHORT).show()
                loadNotes()
            }.onFailure {
                Toast.makeText(requireContext(), "Error: ${it.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun deleteNote(note: Note) {
        AlertDialog.Builder(requireContext())
            .setTitle("Delete Note")
            .setMessage("Are you sure you want to delete this note?")
            .setPositiveButton("Delete") { _, _ ->
                lifecycleScope.launch {
                    repository.deleteNote(note.id)
                        .onSuccess {
                            Toast.makeText(requireContext(), "Deleted", Toast.LENGTH_SHORT).show()
                            loadNotes()
                        }
                        .onFailure {
                            Toast.makeText(requireContext(), "Failed to delete", Toast.LENGTH_SHORT).show()
                        }
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}