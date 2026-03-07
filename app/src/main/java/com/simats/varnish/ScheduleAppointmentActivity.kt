package com.simats.varnish

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import org.json.JSONObject

class ScheduleAppointmentActivity : BaseActivity() {

    private lateinit var rvDates: RecyclerView
    private lateinit var dateAdapter: DateAdapter
    private var selectedDatePosition = 3 // Default to Monday 10th

    // Time Slots
    private var selectedTimeSlot: TextView? = null
    private lateinit var time0900: TextView
    private lateinit var time1000: TextView
    private lateinit var time0200: TextView
    private lateinit var time0300: TextView

    // Reminder
    private lateinit var switchReminder: androidx.appcompat.widget.SwitchCompat
    private lateinit var tvReminder1Hour: TextView
    private lateinit var tvReminder1Day: TextView
    private lateinit var tvReminder2Days: TextView
    private var selectedReminder: String = "1 Day" // Default

    // Saved Appointments
    private lateinit var rvSavedAppointments: RecyclerView
    private lateinit var savedAdapter: SavedAppointmentAdapter
    private val savedAppointments = mutableListOf<SavedAppointment>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_schedule_appointment)

        setupBottomNavigation(-1)
        initViews()
        setupDates()
        setupTimeSlots()
        setupReminders()
        setupSavedAppointments()

        // Default Time Selection: 09:00 AM
        selectTimeSlot(time0900)
    }

    private fun initViews() {
        rvDates = findViewById(R.id.rvDates)
        time0900 = findViewById(R.id.time_0900)
        time1000 = findViewById(R.id.time_1000)
        time0200 = findViewById(R.id.time_0200)
        time0300 = findViewById(R.id.time_0300)

        // Reminder Views
        switchReminder = findViewById(R.id.switch_reminder)
        tvReminder1Hour = findViewById(R.id.reminder_1_hour)
        tvReminder1Day = findViewById(R.id.reminder_1_day)
        tvReminder2Days = findViewById(R.id.reminder_2_days)

        // Saved List
        rvSavedAppointments = findViewById(R.id.rvSavedAppointments)

        findViewById<ImageView>(R.id.btnBack).setOnClickListener { onBackPressedDispatcher.onBackPressed() }
        findViewById<MaterialButton>(R.id.btnConfirm).setOnClickListener {
            saveAppointment()
        }
    }

    private fun setupDates() {
        val dates = listOf(
            DateItem("Wed", "5", "February 5, 2026", "5 slots available"),
            DateItem("Thu", "6", "February 6, 2026", "3 slots available"),
            DateItem("Fri", "7", "February 7, 2026", "4 slots available"),
            DateItem("Mon", "10", "February 10, 2026", "6 slots available"),
            DateItem("Tue", "11", "February 11, 2026", "2 slots available")
        )

        dateAdapter = DateAdapter(dates) { position ->
            val oldPosition = selectedDatePosition
            selectedDatePosition = position
            dateAdapter.notifyItemChanged(oldPosition)
            dateAdapter.notifyItemChanged(selectedDatePosition)
        }

        rvDates.layoutManager = androidx.recyclerview.widget.LinearLayoutManager(this)
        rvDates.adapter = dateAdapter
    }

    private fun setupTimeSlots() {
        val slots = listOf(time0900, time1000, time0200, time0300)
        slots.forEach { slot ->
            slot.setOnClickListener { selectTimeSlot(it as TextView) }
        }
    }

    private fun selectTimeSlot(view: TextView) {
        // Deselect previous
        selectedTimeSlot?.let {
            it.setBackgroundResource(R.drawable.bg_time_available)
            it.setTextColor(android.graphics.Color.parseColor("#424242"))
        }

        // Select new
        selectedTimeSlot = view
        selectedTimeSlot?.setBackgroundResource(R.drawable.bg_time_selected)
        selectedTimeSlot?.setTextColor(androidx.core.content.ContextCompat.getColor(this, R.color.white))
    }

    private fun setupReminders() {
        switchReminder.setOnCheckedChangeListener { _, isChecked ->
            val alpha = if (isChecked) 1.0f else 0.5f
            tvReminder1Hour.alpha = alpha
            tvReminder1Day.alpha = alpha
            tvReminder2Days.alpha = alpha
            tvReminder1Hour.isEnabled = isChecked
            tvReminder1Day.isEnabled = isChecked
            tvReminder2Days.isEnabled = isChecked
        }

        val reminderChips = listOf(tvReminder1Hour, tvReminder1Day, tvReminder2Days)
        reminderChips.forEach { chip ->
            chip.setOnClickListener {
                if (switchReminder.isChecked) {
                    selectReminder(it as TextView, reminderChips)
                }
            }
        }
    }

    private fun selectReminder(selected: TextView, allChips: List<TextView>) {
        allChips.forEach { chip ->
            chip.setBackgroundResource(R.drawable.bg_reminder_unselected)
            chip.setTextColor(android.graphics.Color.parseColor("#424242"))
        }
        selected.setBackgroundResource(R.drawable.bg_reminder_selected)
        selected.setTextColor(android.graphics.Color.WHITE)
        selectedReminder = selected.text.toString()
    }

    private fun setupSavedAppointments() {
        savedAdapter = SavedAppointmentAdapter(savedAppointments)
        rvSavedAppointments.layoutManager = androidx.recyclerview.widget.LinearLayoutManager(this)
        rvSavedAppointments.adapter = savedAdapter
        loadAppointments()
    }

    private fun saveAppointment() {
        val dateItem = dateAdapter.getItem(selectedDatePosition)
        val time = selectedTimeSlot?.text.toString().replace("🕒 ", "")
        val reminder = if (switchReminder.isChecked) selectedReminder else "None"

        val appointment = SavedAppointment(dateItem.fullDate, time, reminder)
        savedAppointments.add(0, appointment)
        savedAdapter.notifyItemInserted(0)
        rvSavedAppointments.scrollToPosition(0)

        // Save to SharedPreferences
        val sharedPrefs = getSharedPreferences("VarnishPrefs", android.content.Context.MODE_PRIVATE)
        val editor = sharedPrefs.edit()
        val jsonSet = sharedPrefs.getStringSet("appointments", mutableSetOf()) ?: mutableSetOf()

        val json = JSONObject()
        json.put("date", appointment.date)
        json.put("time", appointment.time)
        json.put("reminder", appointment.reminder)

        jsonSet.add(json.toString())
        editor.putStringSet("appointments", jsonSet)
        editor.apply()

        Toast.makeText(this, "Appointment Confirmed!", Toast.LENGTH_SHORT).show()
    }

    private fun loadAppointments() {
        val sharedPrefs = getSharedPreferences("VarnishPrefs", android.content.Context.MODE_PRIVATE)
        val jsonSet = sharedPrefs.getStringSet("appointments", mutableSetOf()) ?: return

        savedAppointments.clear()
        jsonSet.forEach { jsonString ->
            try {
                val json = JSONObject(jsonString)
                savedAppointments.add(SavedAppointment(
                    json.getString("date"),
                    json.getString("time"),
                    json.getString("reminder")
                ))
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        savedAdapter.notifyDataSetChanged()
    }

    // Data Classes
    data class DateItem(val day: String, val date: String, val fullDate: String, val slots: String)
    data class SavedAppointment(val date: String, val time: String, val reminder: String)

    // Adapters
    inner class DateAdapter(private val items: List<DateItem>, private val onItemClick: (Int) -> Unit) : RecyclerView.Adapter<DateAdapter.DateViewHolder>() {

        fun getItem(position: Int) = items[position]

        inner class DateViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            val rootLinear: LinearLayout = (view as CardView).getChildAt(0) as LinearLayout
            val innerBox: LinearLayout = rootLinear.getChildAt(0) as LinearLayout
            val tvDay: TextView = view.findViewById(R.id.tv_day)
            val tvDate: TextView = view.findViewById(R.id.tv_date)
            val tvFullDate: TextView = view.findViewById(R.id.tv_full_date)
            val tvSlots: TextView = view.findViewById(R.id.tv_slots)
            val ivChevronActual: ImageView = rootLinear.getChildAt(2) as ImageView
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DateViewHolder {
            val view = LayoutInflater.from(parent.context).inflate(R.layout.item_date_card_selected, parent, false)
            return DateViewHolder(view)
        }

        override fun onBindViewHolder(holder: DateViewHolder, position: Int) {
            val item = items[position]
            holder.tvDay.text = item.day
            holder.tvDate.text = item.date
            holder.tvFullDate.text = item.fullDate
            holder.tvSlots.text = item.slots

            val isSelected = position == selectedDatePosition

            if (isSelected) {
                holder.rootLinear.setBackgroundResource(R.drawable.bg_card_solid_blue)
                holder.innerBox.setBackgroundResource(android.R.color.transparent)

                holder.tvDay.setTextColor(android.graphics.Color.WHITE)
                holder.tvDate.setTextColor(android.graphics.Color.WHITE)
                holder.tvFullDate.setTextColor(android.graphics.Color.WHITE)
                holder.tvSlots.setTextColor(android.graphics.Color.parseColor("#E3F2FD"))
                holder.ivChevronActual.setColorFilter(android.graphics.Color.WHITE)
            } else {
                holder.rootLinear.setBackgroundResource(R.drawable.bg_card_border_grey) // Assuming this exists
                holder.innerBox.setBackgroundResource(R.drawable.bg_grey_rounded_top) // Assuming this exists

                holder.tvDay.setTextColor(android.graphics.Color.parseColor("#757575"))
                holder.tvDate.setTextColor(android.graphics.Color.parseColor("#424242"))
                holder.tvFullDate.setTextColor(android.graphics.Color.parseColor("#424242"))
                holder.tvSlots.setTextColor(android.graphics.Color.parseColor("#757575"))
                holder.ivChevronActual.setColorFilter(android.graphics.Color.parseColor("#BDBDBD"))
            }

            holder.itemView.setOnClickListener { onItemClick(position) }
        }

        override fun getItemCount() = items.size
    }

    inner class SavedAppointmentAdapter(private val items: List<SavedAppointment>) : RecyclerView.Adapter<SavedAppointmentAdapter.ViewHolder>() {
        inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            val tvDate: TextView = view.findViewById(R.id.tv_saved_date)
            val tvTime: TextView = view.findViewById(R.id.tv_saved_time)
            val tvReminder: TextView = view.findViewById(R.id.tv_saved_reminder)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val view = LayoutInflater.from(parent.context).inflate(R.layout.item_saved_appointment, parent, false)
            return ViewHolder(view)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val item = items[position]
            // Format example: "Feb 10, 2026"
            holder.tvDate.text = item.date
            holder.tvTime.text = item.time
            holder.tvReminder.text = "Reminder set: ${item.reminder} before"
        }

        override fun getItemCount() = items.size
    }
}
