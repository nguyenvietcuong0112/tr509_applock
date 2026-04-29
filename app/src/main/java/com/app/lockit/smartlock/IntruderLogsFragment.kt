package com.app.lockit.smartlock

import android.graphics.BitmapFactory
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.app.lockit.smartlock.utils.IntruderManager
import java.io.File
import java.util.ArrayList

class IntruderLogsFragment : Fragment() {
    private lateinit var recyclerView: RecyclerView
    private var adapter: LogAdapter? = null
    private val logFiles: MutableList<File> = ArrayList()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        val view = inflater.inflate(R.layout.fragment_intruder_logs, container, false)
        recyclerView = view.findViewById(R.id.recyclerViewLogs)
        recyclerView.layoutManager = LinearLayoutManager(context)
        view.findViewById<View>(R.id.btnDeleteAll).setOnClickListener { clearAllLogs() }
        loadLogs()
        return view
    }

    private fun loadLogs() {
        val files = IntruderManager.getIntruderLogs(requireContext())
        logFiles.clear()
        logFiles.addAll(files)
        logFiles.sortByDescending { it.lastModified() }
        if (adapter == null) {
            adapter = LogAdapter()
            recyclerView.adapter = adapter
        } else {
            adapter?.notifyDataSetChanged()
        }
    }

    private fun clearAllLogs() {
        for (file in logFiles) {
            IntruderManager.deleteLog(file)
        }
        loadLogs()
        Toast.makeText(context, "All logs cleared", Toast.LENGTH_SHORT).show()
    }

    inner class LogAdapter : RecyclerView.Adapter<LogViewHolder>() {
        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LogViewHolder {
            val v = LayoutInflater.from(parent.context).inflate(R.layout.item_intruder_log, parent, false)
            return LogViewHolder(v)
        }

        override fun onBindViewHolder(holder: LogViewHolder, position: Int) {
            val file = logFiles[position]
            val bitmap = BitmapFactory.decodeFile(file.absolutePath)
            holder.imageView.setImageBitmap(bitmap)
            val name = file.name
            if (name.length >= 24) {
                val date = name.substring(9, 17)
                val time = name.substring(18, 24)
                holder.txtTimestamp.text = "$date $time"
            } else {
                holder.txtTimestamp.text = "Unknown Time"
            }
            holder.btnDelete.setOnClickListener {
                IntruderManager.deleteLog(file)
                loadLogs()
            }
        }

        override fun getItemCount(): Int = logFiles.size
    }

    class LogViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val imageView: ImageView = itemView.findViewById(R.id.imgIntruder)
        val txtTimestamp: TextView = itemView.findViewById(R.id.txtTimestamp)
        val btnDelete: ImageView = itemView.findViewById(R.id.btnDelete)
    }
}
