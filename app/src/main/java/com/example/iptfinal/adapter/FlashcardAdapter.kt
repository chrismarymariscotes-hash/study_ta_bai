package com.example.iptfinal.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.iptfinal.R
import com.example.iptfinal.model.Flashcard

class FlashcardAdapter(
    private var flashcards: List<Flashcard>,
    private val onEdit: (Flashcard) -> Unit,
    private val onDelete: (Flashcard) -> Unit
) : RecyclerView.Adapter<FlashcardAdapter.FlashcardViewHolder>() {

    inner class FlashcardViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvTerm: TextView = itemView.findViewById(R.id.tvTerm)
        val tvDefinition: TextView = itemView.findViewById(R.id.tvDefinition)
        val tvSubject: TextView = itemView.findViewById(R.id.tvSubject)
        val btnEdit: Button = itemView.findViewById(R.id.btnEdit)
        val btnDelete: Button = itemView.findViewById(R.id.btnDelete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FlashcardViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_flashcard, parent, false)
        return FlashcardViewHolder(view)
    }

    override fun onBindViewHolder(holder: FlashcardViewHolder, position: Int) {
        val card = flashcards[position]
        holder.tvTerm.text = card.term
        holder.tvDefinition.text = card.definition
        holder.tvSubject.text = "Subject: ${card.subject}"

        holder.btnEdit.setOnClickListener { onEdit(card) }
        holder.btnDelete.setOnClickListener { onDelete(card) }
    }

    override fun getItemCount(): Int = flashcards.size

    fun updateList(newList: List<Flashcard>) {
        flashcards = newList
        notifyDataSetChanged()
    }
}