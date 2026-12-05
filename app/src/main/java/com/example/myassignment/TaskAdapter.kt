package com.example.myapp

import android.R
import android.graphics.Paint
import android.view.ContextMenu
import android.view.ContextMenu.ContextMenuInfo
import android.view.LayoutInflater
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import android.view.View.OnCreateContextMenuListener
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.PopupMenu
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.myapp.TaskAdapter.VH

/** Custom RecyclerView adapter with Context Menu (long press) and Popup Menu (more button).  */
class TaskAdapter(private val tasks: MutableList<Task>, private val listener: Listener) :
    RecyclerView.Adapter<VH?>() {
    interface Listener {
        fun onClick(t: Task?)
        fun onEdit(t: Task?)
        fun onDelete(t: Task?)
        fun onToggle(t: Task?)
        fun onShare(t: Task?)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v: View =
            LayoutInflater.from(parent.getContext()).inflate(R.layout.item_task, parent, false)
        return VH(v)
    }

    override fun onBindViewHolder(h: VH, position: Int) {
        val t = tasks.get(position)
        h.tvTitle.setText(t.title)
        h.tvDesc.setText(t.description)
        h.tvStatus.setText(if (t.isDone) "Completed" else "Pending")
        h.tvStatus.setTextColor(if (t.isDone) -0xd182ce else -0x4cd9e2)
        if (t.isDone) h.tvTitle.setPaintFlags(h.tvTitle.getPaintFlags() or Paint.STRIKE_THRU_TEXT_FLAG)
        else h.tvTitle.setPaintFlags(h.tvTitle.getPaintFlags() and Paint.STRIKE_THRU_TEXT_FLAG.inv())

        h.itemView.setOnClickListener(View.OnClickListener { v: View? -> listener.onClick(t) })


        // ---- Context Menu (long press on item): Edit / Delete ----
        h.itemView.setOnCreateContextMenuListener(OnCreateContextMenuListener { menu: ContextMenu?, v: View?, info: ContextMenuInfo? ->
            menu!!.setHeaderTitle(t.title)
            MenuInflater(v!!.getContext()).inflate(R.menu.menu_context, menu)
            for (i in 0..<menu.size()) {
                menu.getItem(i)
                    .setOnMenuItemClickListener(MenuItem.OnMenuItemClickListener { item: MenuItem? ->
                        if (item!!.getItemId() == R.id.ctx_edit) listener.onEdit(t)
                        else if (item.getItemId() == R.id.ctx_delete) listener.onDelete(t)
                        true
                    })
            }
        })


        // ---- Popup Menu (three-dot button): Toggle status / Share ----
        h.btnMore.setOnClickListener(View.OnClickListener { v: View? ->
            val popup = PopupMenu(v!!.getContext(), v)
            popup.getMenuInflater().inflate(R.menu.menu_popup, popup.getMenu())
            popup.setOnMenuItemClickListener(PopupMenu.OnMenuItemClickListener { item: MenuItem? ->
                if (item!!.getItemId() == R.id.pop_toggle) listener.onToggle(t)
                else if (item.getItemId() == R.id.pop_share) listener.onShare(t)
                true
            })
            popup.show()
        })
    }

    override fun getItemCount(): Int {
        return tasks.size
    }

    internal class VH(v: View) : RecyclerView.ViewHolder(v) {
        var tvTitle: TextView
        var tvDesc: TextView
        var tvStatus: TextView
        var btnMore: ImageButton

        init {
            tvTitle = v.findViewById<TextView?>(R.id.tvTitle)
            tvDesc = v.findViewById<TextView?>(R.id.tvDesc)
            tvStatus = v.findViewById<TextView?>(R.id.tvStatus)
            btnMore = v.findViewById<ImageButton?>(R.id.btnMore)
        }
    }
}