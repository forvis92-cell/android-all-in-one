package com.sm7.launcher

import android.content.pm.PackageManager
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.sm7.launcher.databinding.ItemAppTileBinding

data class QuickAppItem(
    val label: String,
    val packageName: String,
    val isMapApp: Boolean = false
)

class QuickAppsAdapter(
    private val items: List<QuickAppItem>,
    private val onClick: (QuickAppItem) -> Unit,
    private val onLongClick: ((QuickAppItem) -> Boolean)? = null
) : RecyclerView.Adapter<QuickAppsAdapter.VH>() {

    inner class VH(val binding: ItemAppTileBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemAppTileBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = items[position]
        val ctx = holder.itemView.context
        val pm = ctx.packageManager

        holder.binding.tvLabel.text = item.label
        val icon = try {
            pm.getApplicationIcon(item.packageName)
        } catch (e: PackageManager.NameNotFoundException) {
            ContextCompat.getDrawable(ctx, R.drawable.ic_launcher)
        }
        holder.binding.ivIcon.setImageDrawable(icon)
        holder.binding.root.setOnClickListener { onClick(item) }
        holder.binding.root.setOnLongClickListener {
            onLongClick?.invoke(item) ?: false
        }
    }

    override fun getItemCount(): Int = items.size
}
