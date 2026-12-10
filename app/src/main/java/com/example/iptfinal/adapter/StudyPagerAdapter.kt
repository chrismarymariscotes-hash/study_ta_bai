package com.example.iptfinal.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.iptfinal.R
import com.example.iptfinal.model.Flashcard

class StudyPagerAdapter(
    private val flashcards: List<Flashcard>
) : RecyclerView.Adapter<StudyPagerAdapter.StudyViewHolder>() {

    inner class StudyViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val layoutFront: LinearLayout = itemView.findViewById(R.id.layoutFront)
        val layoutBack: LinearLayout = itemView.findViewById(R.id.layoutBack)
        val tvTerm: TextView = itemView.findViewById(R.id.tvStudyTerm)
        val tvSubject: TextView = itemView.findViewById(R.id.tvStudySubject)
        val tvDefinition: TextView = itemView.findViewById(R.id.tvStudyDefinition)
        var isFront = true
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): StudyViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_study_card, parent, false)
        return StudyViewHolder(view)
    }

    override fun onBindViewHolder(holder: StudyViewHolder, position: Int) {
        val card = flashcards[position]
        holder.tvTerm.text = card.term
        holder.tvSubject.text = "Subject: ${card.subject}"
        holder.tvDefinition.text = card.definition

        // Reset to front side when page loads or recycles
        holder.isFront = true
        holder.layoutFront.clearAnimation()
        holder.layoutBack.clearAnimation()
        holder.layoutFront.visibility = View.VISIBLE
        holder.layoutFront.scaleX = 1f
        holder.layoutBack.visibility = View.GONE
        holder.layoutBack.scaleX = 0f

        holder.itemView.setOnClickListener {
            if (holder.isFront) {
                // Flip front to back
                holder.layoutFront.animate()
                    .scaleX(0f)
                    .setDuration(150)
                    .withEndAction {
                        holder.layoutFront.visibility = View.GONE
                        holder.layoutBack.visibility = View.VISIBLE
                        holder.layoutBack.scaleX = 0f
                        holder.layoutBack.animate()
                            .scaleX(1f)
                            .setDuration(150)
                            .start()
                    }
                    .start()
            } else {
                // Flip back to front
                holder.layoutBack.animate()
                    .scaleX(0f)
                    .setDuration(150)
                    .withEndAction {
                        holder.layoutBack.visibility = View.GONE
                        holder.layoutFront.visibility = View.VISIBLE
                        holder.layoutFront.scaleX = 0f
                        holder.layoutFront.animate()
                            .scaleX(1f)
                            .setDuration(150)
                            .start()
                    }
                    .start()
            }
            holder.isFront = !holder.isFront
        }
    }

    override fun getItemCount(): Int = flashcards.size
}