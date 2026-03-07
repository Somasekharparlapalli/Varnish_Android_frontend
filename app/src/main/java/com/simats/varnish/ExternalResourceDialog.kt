package com.simats.varnish

import android.app.Dialog
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.Window
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView

class ExternalResourceDialog(context: Context, private val resourceTitle: String, private val resourceMeta: String, private val resourceUrl: String) : Dialog(context) {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestWindowFeature(Window.FEATURE_NO_TITLE)
        setContentView(R.layout.dialog_external_resource)
        
        window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        window?.setLayout(android.view.ViewGroup.LayoutParams.MATCH_PARENT, android.view.ViewGroup.LayoutParams.WRAP_CONTENT)

        val tvResourceTitle = findViewById<TextView>(R.id.tvResourceTitle)
        val tvResourceMeta = findViewById<TextView>(R.id.tvResourceMeta)
        val btnClose = findViewById<ImageView>(R.id.btnClose)
        val btnCancel = findViewById<Button>(R.id.btnCancel)
        val btnContinue = findViewById<Button>(R.id.btnContinue)

        tvResourceTitle.text = resourceTitle
        tvResourceMeta.text = resourceMeta

        btnClose.setOnClickListener { dismiss() }
        btnCancel.setOnClickListener { dismiss() }
        
        btnContinue.setOnClickListener {
            dismiss()
            try {
                val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse(resourceUrl))
                context.startActivity(browserIntent)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
