package com.simats.varnish

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.simats.varnish.utils.LocaleHelper

class LanguageSelectionActivity : BaseActivity() {

    private lateinit var rvLanguages: RecyclerView
    private lateinit var btnSave: MaterialButton
    private lateinit var adapter: LanguageAdapter
    private var selectedLanguageCode: String = "en"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_language_selection)

        // Initialize Locale
        selectedLanguageCode = LocaleHelper.getLanguage(this)

        setupUI()
        setupRecyclerView()
        
        findViewById<View>(R.id.btnBack).setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        btnSave.setOnClickListener {
            saveLanguage()
        }
        
        updateCurrentLanguageText()
        setupBottomNavigation(-1)
    }

    private fun setupUI() {
        rvLanguages = findViewById(R.id.rvLanguages)
        btnSave = findViewById(R.id.btnSaveLanguage)
    }
    
    private fun updateCurrentLanguageText() {
        val tvCurrent = findViewById<TextView>(R.id.tvCurrentLanguage)
        val currentLang = languages.find { it.code == selectedLanguageCode }
        tvCurrent.text = currentLang?.name ?: "English (US)"
    }

    private fun setupRecyclerView() {
        rvLanguages.layoutManager = LinearLayoutManager(this)
        adapter = LanguageAdapter(languages, selectedLanguageCode) { lang ->
            selectedLanguageCode = lang.code
            adapter.updateSelection(lang.code)
        }
        rvLanguages.adapter = adapter
    }

    private fun saveLanguage() {
        LocaleHelper.setLocale(this, selectedLanguageCode)
        
        // Restart App to apply changes
        val intent = Intent(this, SplashActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }



    // Data Class
    data class Language(val name: String, val nativeName: String, val code: String)

    // Language List
    private val languages = listOf(
        Language("English (US)", "English", "en"),
        Language("English (UK)", "English", "en_GB"), // Simplified handling, usually just 'en' with region
        Language("Spanish", "Español", "es"),
        Language("French", "Français", "fr"),
        Language("German", "Deutsch", "de"),
        Language("Italian", "Italiano", "it"),
        Language("Portuguese", "Português", "pt"),
        Language("Chinese", "中文", "zh"),
        Language("Japanese", "日本語", "ja"),
        Language("Korean", "한국어", "ko"),
        Language("Arabic", "العربية", "ar"),
        Language("Hindi", "हिन्दी", "hi"),
        Language("Telugu", "తెలుగు", "te")
    )

    // Adapter
    class LanguageAdapter(
        private val items: List<Language>,
        private var selectedCode: String,
        private val onItemClick: (Language) -> Unit
    ) : RecyclerView.Adapter<LanguageAdapter.ViewHolder>() {

        class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            val tvName: TextView = view.findViewById(R.id.tvLanguageName)
            val tvNative: TextView = view.findViewById(R.id.tvNativeName)
            val ivCheck: ImageView = view.findViewById(R.id.ivCheckmark)
            val card: com.google.android.material.card.MaterialCardView = view.findViewById(R.id.cardLanguage)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val view = LayoutInflater.from(parent.context).inflate(R.layout.item_language_option, parent, false)
            return ViewHolder(view)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val item = items[position]
            holder.tvName.text = item.name
            holder.tvNative.text = item.nativeName
            
            // Selection State
            // Note: Simple logic for en vs en_GB collision if relying strictly on language code unique. 
            // Ideally should check full tag. For this demo, assuming 'code' is sufficiently distinct or just checking equality.
            val isSelected = item.code == selectedCode
            
            if (isSelected) {
                holder.card.strokeColor = ContextCompat.getColor(holder.itemView.context, R.color.blue_primary)
                holder.card.setCardBackgroundColor(ContextCompat.getColor(holder.itemView.context, R.color.icon_bg_blue))
                holder.ivCheck.visibility = View.VISIBLE
            } else {
                holder.card.strokeColor = ContextCompat.getColor(holder.itemView.context, R.color.card_border)
                holder.card.setCardBackgroundColor(ContextCompat.getColor(holder.itemView.context, R.color.white))
                holder.ivCheck.visibility = View.GONE
            }

            holder.itemView.setOnClickListener {
                onItemClick(item)
            }
        }

        override fun getItemCount() = items.size
        
        fun updateSelection(code: String) {
            selectedCode = code
            notifyDataSetChanged()
        }
    }
}
