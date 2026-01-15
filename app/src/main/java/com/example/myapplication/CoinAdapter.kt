package com.example.myapplication

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.DiffUtil
import com.example.myapplication.databinding.RowCoinBinding
import com.bumptech.glide.Glide

class CoinAdapter(
    private val onClick: (CoinUi) -> Unit
) : ListAdapter<CoinUi, CoinAdapter.VH>(DIFF) {

    inner class VH(val b: RowCoinBinding) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val b = RowCoinBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(b)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = getItem(position)   // ← CORECT

        holder.b.tvName.text = item.name
        holder.b.tvSymbol.text = item.symbol.uppercase()
        holder.b.tvPrice.text = "$${item.price}"

        Glide.with(holder.itemView)
            .load(item.imageUrl)
            .into(holder.b.ivLogo)

        holder.itemView.setOnClickListener { onClick(item) }
    }

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<CoinUi>() {
            override fun areItemsTheSame(old: CoinUi, new: CoinUi): Boolean =
                old.id == new.id

            override fun areContentsTheSame(old: CoinUi, new: CoinUi): Boolean =
                old == new
        }
    }
}
