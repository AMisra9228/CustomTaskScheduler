package com.sample.todoapp.home

import android.graphics.Typeface
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class SectionHeaderAdapter(
    private val heading: String
) : RecyclerView.Adapter<SectionHeaderAdapter.HeaderViewHolder>() {

    class HeaderViewHolder(val textView: TextView) :
        RecyclerView.ViewHolder(textView)

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): HeaderViewHolder {

        val density = parent.context.resources.displayMetrics.density
        val padding = (16 * density).toInt()

        val textView = TextView(parent.context).apply {
            text = heading
            textSize = 18f
            setTypeface(null, Typeface.BOLD)
            setPadding(padding, padding, padding, padding / 2)
            layoutParams = RecyclerView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }

        return HeaderViewHolder(textView)
    }

    override fun onBindViewHolder(
        holder: HeaderViewHolder,
        position: Int
    ) {
        holder.textView.text = heading
    }

    override fun getItemCount(): Int = 1
}
