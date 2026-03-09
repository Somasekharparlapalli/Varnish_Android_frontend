package com.simats.varnish

import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import android.view.View

class TermsOfServiceActivity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_terms_of_service)

        findViewById<ImageView>(R.id.btnBack).setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        setupSections()
        setupBottomNavigation(-1)
    }

    private fun setupSections() {
        // Section 1: Use of Application
        setupSection(R.id.section1, "1", "Use of Application", 
            "This application is designed to assist healthcare professionals in detecting dental caries and recommending antimicrobial peptide varnish treatments. It is not intended to replace professional medical judgment.\n\nYou agree to use this application only for its intended medical and educational purposes. Any misuse or unauthorized access is strictly prohibited.")

        // Section 2: Medical Disclaimer
        setupSection(R.id.section2, "2", "Medical Disclaimer", 
            "The AI-based detection and recommendations provided by this application are for informational purposes only. All diagnoses and treatment decisions should be made by qualified healthcare professionals.\n\nThis application does not provide medical advice. Always consult with a licensed dentist or healthcare provider before making any medical decisions.")

        // Section 3: Data Privacy
        setupSection(R.id.section3, "3", "Data Privacy & Security", 
            "We are committed to protecting your privacy and the confidentiality of patient data. All information is stored securely and handled in accordance with healthcare data protection regulations.\n\nPatient data is encrypted and only accessible to authorized healthcare professionals. We do not share or sell any personal or medical information to third parties.")

        // Section 4: User Responsibilities (List items simulated with newlines and bullet-like chars if needed, or just plain text)
        setupSection(R.id.section4, "4", "User Responsibilities", 
            "As a user, you are responsible for:\n\n" +
            "• Maintaining the confidentiality of your login credentials\n" +
            "• Ensuring accurate input of patient information\n" +
            "• Using the application in compliance with local healthcare regulations\n" +
            "• Reporting any technical issues or security concerns immediately")

        // Section 5: Intellectual Property
        setupSection(R.id.section5, "5", "Intellectual Property", 
            "All content, features, and functionality of this application, including but not limited to AI algorithms, user interface design, and documentation, are owned by the application developers and protected by international copyright laws.")

        // Section 6: Limitation of Liability
        setupSection(R.id.section6, "6", "Limitation of Liability", 
            "The application is provided \"as is\" without any warranties. We shall not be liable for any damages arising from the use or inability to use this application, including but not limited to medical malpractice claims.\n\nHealthcare professionals using this application remain solely responsible for all patient care decisions.")

        // Section 7: Updates
        setupSection(R.id.section7, "7", "Updates & Modifications", 
            "We reserve the right to modify these terms at any time. Users will be notified of significant changes. Continued use of the application after changes constitutes acceptance of the modified terms.")

        // Section 8: Termination
        setupSection(R.id.section8, "8", "Termination", 
            "We reserve the right to terminate or suspend access to the application immediately, without prior notice, for any breach of these Terms of Service.")

        // Section 9: Contact Info
        setupSection(R.id.section9, "9", "Contact Information", 
            "For questions about these Terms of Service, please contact our support team through the Contact Support option in the Help section.")
    }

    private fun setupSection(viewId: Int, number: String, title: String, body: String) {
        val view = findViewById<View>(viewId)
        view.findViewById<TextView>(R.id.tvNumber).text = number
        view.findViewById<TextView>(R.id.tvTitle).text = title
        view.findViewById<TextView>(R.id.tvBody).text = body
    }
}
