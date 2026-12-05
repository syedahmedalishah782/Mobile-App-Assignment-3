package com.example.myapp

import android.R
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentResultListener
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

/** One tab page. filter: -1 = all, 0 = pending, 1 = completed.  */
class TasksFragment : Fragment(), TaskAdapter.Listener {
    private var filter = 0
    private val data: MutableList<Task?> = ArrayList<Task?>()
    private var adapter: TaskAdapter? = null
    private var tvEmpty: TextView? = null

    override fun onCreateView(inf: LayoutInflater, c: ViewGroup?, s: Bundle?): View? {
        return inf.inflate(R.layout.fragment_tasks, c, false)
    }

    override fun onViewCreated(view: View, s: Bundle?) {
        filter = requireArguments().getInt(ARG_FILTER, -1)
        val rv = view.findViewById<RecyclerView?>(R.id.rvTasks)
        tvEmpty = view.findViewById<TextView?>(R.id.tvEmpty)
        rv.setLayoutManager(LinearLayoutManager(requireContext()))
        adapter = TaskAdapter(data, this)
        rv.setAdapter(adapter)
        load()
        // Reload whenever any tab changes the data
        getParentFragmentManager().setFragmentResultListener(
            "refresh", getViewLifecycleOwner(),
            FragmentResultListener { key: String?, bundle: Bundle? -> load() })
    }

    private fun host(): DashboardActivity {
        return requireActivity() as DashboardActivity
    }

    private fun load() {
        data.clear()
        data.addAll(host().getDb().getTasks(filter)) // data source -> adapter
        adapter!!.notifyDataSetChanged()
        tvEmpty!!.setVisibility(if (data.isEmpty()) View.VISIBLE else View.GONE)
    }

    override fun onClick(t: Task) {
        Toast.makeText(requireContext(), t.title + ": " + t.description, Toast.LENGTH_SHORT).show()
    }

    override fun onEdit(t: Task?) {
        host().showTaskDialog(t)
    }

    override fun onDelete(t: Task) {
        host().getDb().delete(t.id)
        Toast.makeText(requireContext(), "Task deleted", Toast.LENGTH_SHORT).show()
        host().notifyDataChanged()
    }

    override fun onToggle(t: Task) {
        t.isDone = !t.isDone
        host().getDb().update(t)
        host().notifyDataChanged()
    }

    override fun onShare(t: Task) {
        val i = Intent(Intent.ACTION_SEND)
        i.setType("text/plain")
        i.putExtra(Intent.EXTRA_TEXT, t.title + " - " + t.description)
        startActivity(Intent.createChooser(i, "Share task"))
    }

    companion object {
        private const val ARG_FILTER = "filter"
        fun newInstance(filter: Int): TasksFragment {
            val f = TasksFragment()
            val b = Bundle()
            b.putInt(ARG_FILTER, filter)
            f.setArguments(b)
            return f
        }
    }
}