package com.simats.varnish

object MockDataManager {
    // Dynamic lists to simulate database
    val caseStudies = mutableListOf(
        CaseStudy("Pediatric Caries Prevention Study", "Pediatric • Jan 28, 2026", "Histatin-5", "Completed", true),
        CaseStudy("LL-37 Efficacy in Middle-Aged Patients", "Research • Jan 25, 2026", "LL-37", "In Progress", false),
        CaseStudy("Nisin Application in Geriatric Care", "Geriatric • Jan 22, 2026", "Nisin", "Completed", true)
    )

    val aiAnalyses = mutableListOf<String>(
        "Analysis #1024 - High Risk",
        "Analysis #1023 - Low Risk",
        "Analysis #1022 - Moderate Risk"
    )

    val resources = mutableListOf<String>(
        "Understanding Antimicrobial Peptides",
        "AI in Dental Diagnostics",
        "Caries Prevention Mechanisms",
        "Histatin-5: Pediatric Applications"
    )
    
    // Add dummy data to reach the counts in the design roughly, or set base counts
    var baseResourceCount = 138

    fun getCaseStudyCount(): Int = caseStudies.size
    fun getAiAnalysisCount(): Int = aiAnalyses.size + 15 // +15 mock historical
    fun getResourceCount(): Int = baseResourceCount + resources.size

    fun addCaseStudy(study: CaseStudy) {
        caseStudies.add(0, study)
    }

    data class CaseStudy(
        val title: String,
        val subtitle: String,
        val peptide: String,
        val status: String,
        val isCompleted: Boolean
    )
}
