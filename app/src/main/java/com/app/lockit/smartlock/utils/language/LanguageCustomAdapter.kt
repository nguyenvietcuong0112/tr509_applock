package com.app.lockit.smartlock.utils.language

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.app.lockit.smartlock.databinding.ItemCustomLanguageBinding
import com.app.lockit.smartlock.model.LanguageModel
import java.util.ArrayList

class LanguageCustomAdapter(newData: ArrayList<LanguageModel>) :
    RecyclerView.Adapter<RecyclerView.ViewHolder>() {
    private val data: ArrayList<LanguageModel> = newData
    private var onItemClickListener: OnItemClickListener? = null
    private var checkedPosition = -1

    fun updateData(newData: ArrayList<LanguageModel>?) {
        data.clear()
        if (newData != null && newData.isNotEmpty()) {
            data.addAll(newData)
        }
        notifyDataSetChanged()
    }

    fun setOnItemClickListener(onItemClickListener: OnItemClickListener?) {
        this.onItemClickListener = onItemClickListener
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val binding =
            ItemCustomLanguageBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return TabItemViewHolder(binding)
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        (holder as TabItemViewHolder).bind(position)
    }

    override fun getItemCount(): Int = data.size

    inner class TabItemViewHolder(private val binding: ItemCustomLanguageBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(position: Int) {
        }
    }

    interface OnItemClickListener {
        fun onItemNewClick(pos: Int, itemTabModel: LanguageModel)
        fun onPreviousPosition(pos: Int)
    }

    fun unselectAll() {
        checkedPosition = -1
        notifyDataSetChanged()
    }

    fun selectPosition(position: Int) {
        if (position >= 0 && position < data.size) {
            checkedPosition = position
            notifyDataSetChanged()
        }
    }
}
