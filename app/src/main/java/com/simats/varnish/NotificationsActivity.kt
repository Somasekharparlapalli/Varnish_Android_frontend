package com.simats.varnish

import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.appcompat.app.AlertDialog
import android.widget.Button

class NotificationsActivity : BaseActivity() {

    private lateinit var adapter: NotificationAdapter
    private val notificationList = mutableListOf<NotificationItem>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_notifications)

        // Load initial data
        notificationList.addAll(getDummyNotifications())

        findViewById<View>(R.id.btnBack).setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }
        
        findViewById<View>(R.id.tvMarkAllRead).setOnClickListener {
            markAllAsRead()
        }

        setupRecyclerView()
        setupBottomNavigation(-1)
    }

    private fun setupRecyclerView() {
        val recyclerView = findViewById<RecyclerView>(R.id.rvNotifications)
        recyclerView.layoutManager = LinearLayoutManager(this)
        adapter = NotificationAdapter(notificationList) { item, position ->
            handleNotificationClick(item, position)
        }
        recyclerView.adapter = adapter
    }

    private fun markAllAsRead() {
        notificationList.forEach { it.isUnread = false }
        adapter.notifyDataSetChanged()
        Toast.makeText(this, "Marked all as read", Toast.LENGTH_SHORT).show()
    }

    private fun handleNotificationClick(item: NotificationItem, position: Int) {
        // Mark as read and hide red dot
        if (item.isUnread) {
            item.isUnread = false
            adapter.notifyItemChanged(position)
            Toast.makeText(this, "Marked as read", Toast.LENGTH_SHORT).show()
        }

        // Show Details Dialog
        showNotificationDetails(item)
    }

    private fun showNotificationDetails(item: NotificationItem) {
        val builder = AlertDialog.Builder(this)
        
        // Custom View for Dialog
        val dialogView = layoutInflater.inflate(R.layout.dialog_notification_detail, null)
        val tvTitle = dialogView.findViewById<TextView>(R.id.tvDialogTitle)
        val tvMessage = dialogView.findViewById<TextView>(R.id.tvDialogMessage)
        val tvTime = dialogView.findViewById<TextView>(R.id.tvDialogTime)
        val btnClose = dialogView.findViewById<View>(R.id.btnDialogClose)
        val btnAction = dialogView.findViewById<Button>(R.id.btnDialogAction)

        tvTitle.text = item.title
        tvMessage.text = item.message
        tvTime.text = item.time

        // Determine action based on type
        val actionText = when {
            item.title.contains("Welcome") -> "Explore Peptides"
            item.title.contains("Scan Analysis") -> "View History"
            item.title.contains("New Feature") -> "Learn More"
            item.title.contains("Weekly Report") -> "View Patients"
            else -> "Dismiss"
        }
        btnAction.text = actionText

        val dialog = builder.setView(dialogView).create()
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        btnClose.setOnClickListener { dialog.dismiss() }
        btnAction.setOnClickListener {
            dialog.dismiss()
            executeNotificationAction(item)
        }

        dialog.show()
    }

    private fun executeNotificationAction(item: NotificationItem) {
        when {
            item.title.contains("Welcome") -> {
                startActivity(android.content.Intent(this, PeptideTypesActivity::class.java))
            }
            item.title.contains("Scan Analysis") -> {
                startActivity(android.content.Intent(this, ScanHistoryActivity::class.java))
            }
            item.title.contains("New Feature") -> {
                startActivity(android.content.Intent(this, VarnishInfoActivity::class.java))
            }
            item.title.contains("Weekly Report") -> {
                startActivity(android.content.Intent(this, MyPatientsActivity::class.java))
            }
        }
    }

    private fun getDummyNotifications() = listOf(
        NotificationItem("Welcome to Varnish!", "Thanks for joining. Start by exploring our peptide types and how they protect oral health.", "Just now", true),
        NotificationItem("Scan Analysis Complete", "Your scan for Patient John Smith is ready for review. The results show moderate enamel erosion.", "2h ago", true),
        NotificationItem("New Feature Alert", "We've added a comprehensive Bio and Clinical Specialty section to your profile. Update it now!", "1d ago", false),
        NotificationItem("Weekly Report", "Your weekly patient summary is available. 12 patients were scanned this week with 3 high-risk detections.", "2d ago", false)
    )

    data class NotificationItem(
        val title: String, 
        val message: String, 
        val time: String, 
        var isUnread: Boolean
    )

    class NotificationAdapter(
        private val items: List<NotificationItem>,
        private val onItemClick: (NotificationItem, Int) -> Unit
    ) : RecyclerView.Adapter<NotificationAdapter.ViewHolder>() {
        
        class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            val tvTitle: TextView = view.findViewById(R.id.tvTitle)
            val tvMessage: TextView = view.findViewById(R.id.tvMessage)
            val tvTime: TextView = view.findViewById(R.id.tvTime)
            val unreadDot: View = view.findViewById(R.id.viewUnreadDot)
        }

        override fun onCreateViewHolder(parent: android.view.ViewGroup, viewType: Int): ViewHolder {
            val view = android.view.LayoutInflater.from(parent.context).inflate(R.layout.item_notification, parent, false)
            return ViewHolder(view)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val item = items[position]
            holder.tvTitle.text = item.title
            holder.tvMessage.text = item.message
            holder.tvTime.text = item.time
            holder.unreadDot.visibility = if (item.isUnread) View.VISIBLE else View.GONE
            
            holder.itemView.setOnClickListener {
                onItemClick(item, position)
            }
        }

        override fun getItemCount() = items.size
    }
}
