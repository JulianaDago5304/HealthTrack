package com.healthtrack.app

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class RecordAdapter(
    private val onToggle: (Record) -> Unit,
    private val onEdit: (Record) -> Unit,
    private val onDelete: (Record) -> Unit
) : RecyclerView.Adapter<RecordAdapter.VH>() {

    private var items: List<Record> = emptyList()

    fun submit(list: List<Record>) {
        items = list
        notifyDataSetChanged()
    }

    class VH(v: View) : RecyclerView.ViewHolder(v) {
        val check: CheckBox = v.findViewById(R.id.doneCheck)
        val title: TextView = v.findViewById(R.id.titleText)
        val detail: TextView = v.findViewById(R.id.detailText)
        val delete: ImageButton = v.findViewById(R.id.deleteButton)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_record, parent, false)
        return VH(v)
    }

    override fun getItemCount() = items.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        val r = items[position]
        holder.title.text = "${Type.label(r.type)}: ${Type.fmt(r.value)} ${Type.unit(r.type)}"
        holder.detail.text = if (r.note.isBlank()) "Tap to edit" else r.note
        holder.title.paintFlags = if (r.done) {
            holder.title.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
        } else {
            holder.title.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
        }
        holder.check.setOnCheckedChangeListener(null)
        holder.check.isChecked = r.done
        holder.check.setOnClickListener { onToggle(r) }
        holder.itemView.setOnClickListener { onEdit(r) }
        holder.delete.setOnClickListener { onDelete(r) }
    }
}
