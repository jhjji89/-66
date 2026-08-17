package com.example.strategicanalyst

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.strategicanalyst.data.DayEntity
import com.example.strategicanalyst.databinding.ItemDayBinding

class DayAdapter(private val onClick: (DayEntity) -> Unit) : RecyclerView.Adapter<DayAdapter.VH>() {
    private val items = mutableListOf<DayEntity>()
    fun submit(list: List<DayEntity>) { items.clear(); items.addAll(list); notifyDataSetChanged() }
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = VH(ItemDayBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    override fun getItemCount() = items.size
    override fun onBindViewHolder(holder: VH, position: Int) = holder.bind(items[position])
    inner class VH(private val b: ItemDayBinding) : RecyclerView.ViewHolder(b.root) {
        fun bind(day: DayEntity) {
            b.tvDay.text = "اليوم ${day.dayNumber}"
            b.tvTitle.text = day.dayTitle
            b.tvStage.text = day.stageTitle
            b.tvStatus.text = if (day.isCompleted) "مكتمل ✓" else "غير مكتمل"
            b.root.setOnClickListener { onClick(day) }
        }
    }
}
