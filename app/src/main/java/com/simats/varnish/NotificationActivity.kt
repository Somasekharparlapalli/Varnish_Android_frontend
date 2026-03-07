package com.simats.varnish

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class NotificationActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_notifications)

        findViewById<ImageView>(R.id.btnBack).setOnClickListener {
            finish()
        }

        val rvNotifications = findViewById<RecyclerView>(R.id.rvNotifications)
        rvNotifications.layoutManager = LinearLayoutManager(this)
        rvNotifications.adapter = NotificationAdapter(getMockNotifications())
    }

    private fun getMockNotifications(): List<NotificationItem> {
        return listOf(
            NotificationItem("New Analysis Completed", "Your analysis for Patient #1024 is ready for review.", "2 hours ago", true),
            NotificationItem("System Maintenance", "Scheduled maintenance on Feb 12, 2026.", "1 day ago", false),
            NotificationItem("Welcome", "Welcome to Varnish.", "3 days ago", false)
        )
    }

    data class NotificationItem(
        val title: String,
        val message: String,
        val time: String,
        val isUnread: Boolean
    )

    inner class NotificationAdapter(private val notifications: List<NotificationItem>) :
        RecyclerView.Adapter<NotificationAdapter.ViewHolder>() {

        inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            val tvTitle: TextView = view.findViewById(R.id.tvTitle)
            val tvMessage: TextView = view.findViewById(R.id.tvMessage)
            val tvTime: TextView = view.findViewById(R.id.tvTime)
            val viewUnread: View = view.findViewById(R.id.viewUnreadDot)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_notification, parent, false)
            return ViewHolder(view)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val item = notifications[position]
            holder.tvTitle.text = item.title
            holder.tvMessage.text = item.message
            holder.tvTime.text = item.time
            
            if (item.isUnread) {
                holder.viewUnread.visibility = View.VISIBLE
            } else {
                holder.viewUnread.visibility = View.GONE
            }
        }

        override fun getItemCount(): Int = notifications.size
    }
}
