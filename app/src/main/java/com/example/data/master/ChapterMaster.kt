package com.example.data.master

import com.example.data.model.CataloguePaper
import com.example.data.model.CmaGroup
import java.text.Normalizer

object ChapterMaster {

    val groups: List<CmaGroup> = listOf(
        CmaGroup("foundation", "CMA Foundation", "Foundation"),
        CmaGroup("inter1", "CMA Intermediate Group 1", "Intermediate Group 1"),
        CmaGroup("inter2", "CMA Intermediate Group 2", "Intermediate Group 2"),
        CmaGroup("final3", "CMA Final Group 3", "Final Group 3"),
        CmaGroup("final4", "CMA Final Group 4", "Final Group 4")
    )

    val cataloguePapers: List<CataloguePaper> = listOf(
        CataloguePaper("foundation", "Foundation", "Paper 1", "Fundamentals of Business Laws and Business Communication"),
        CataloguePaper("foundation", "Foundation", "Paper 2", "Fundamentals of Financial and Cost Accounting"),
        CataloguePaper("foundation", "Foundation", "Paper 3", "Fundamentals of Business Mathematics and Statistics"),
        CataloguePaper("foundation", "Foundation", "Paper 4", "Fundamentals of Business Economics and Management"),
        CataloguePaper("inter1", "Intermediate Group 1", "Paper 5", "Business Laws and Ethics"),
        CataloguePaper("inter1", "Intermediate Group 1", "Paper 6", "Financial Accounting"),
        CataloguePaper("inter1", "Intermediate Group 1", "Paper 7", "Direct and Indirect Taxation"),
        CataloguePaper("inter1", "Intermediate Group 1", "Paper 8", "Cost Accounting"),
        CataloguePaper("inter2", "Intermediate Group 2", "Paper 9", "Operations Management and Strategic Management"),
        CataloguePaper("inter2", "Intermediate Group 2", "Paper 10", "Corporate Accounting and Auditing"),
        CataloguePaper("inter2", "Intermediate Group 2", "Paper 11", "Financial Management and Business Data Analytics"),
        CataloguePaper("inter2", "Intermediate Group 2", "Paper 12", "Management Accounting"),
        CataloguePaper("final3", "Final Group 3", "Paper 13", "Corporate and Economic Laws"),
        CataloguePaper("final3", "Final Group 3", "Paper 14", "Strategic Financial Management"),
        CataloguePaper("final3", "Final Group 3", "Paper 15", "Direct Tax Laws and International Taxation"),
        CataloguePaper("final3", "Final Group 3", "Paper 16", "Strategic Cost Management"),
        CataloguePaper("final4", "Final Group 4", "Paper 17", "Cost and Management Audit"),
        CataloguePaper("final4", "Final Group 4", "Paper 18", "Corporate Financial Reporting"),
        CataloguePaper("final4", "Final Group 4", "Paper 19", "Indirect Tax Laws and Practice"),
        CataloguePaper("final4", "Final Group 4", "Paper 20A", "Strategic Performance Management and Business Valuation"),
        CataloguePaper("final4", "Final Group 4", "Paper 20B", "Risk Management in Banking and Insurance"),
        CataloguePaper("final4", "Final Group 4", "Paper 20C", "Entrepreneurship and Start-up")
    )

    val attemptsOrder: List<String> = listOf(
        "December 2023",
        "June 2024",
        "December 2024",
        "June 2025",
        "December 2025",
        "June 2026",
        "December 2026"
    )

    val syllabusByGroup: Map<String, Map<String, List<String>>> = linkedMapOf(
        "Foundation" to linkedMapOf(
            "Fundamentals of Business Laws and Business Communication" to listOf(
                "Introduction",
                "Indian Contracts Act, 1872",
                "Sale of Goods Act, 1930",
                "Negotiable Instruments Act, 1881",
                "Business Communication"
            ),
            "Fundamentals of Financial Accounting" to listOf(
                "Accounting Fundamentals",
                "Accounting for Special Transactions",
                "Preparation of Final Accounts",
                "Fundamentals of Cost Accounting"
            ),
            "Fundamentals of Business Mathematics and Statistics" to listOf(
                "Arithmetic",
                "Algebra",
                "Calculus - Application in Business",
                "Statistical Representation of Data",
                "Measures of Central Tendency and Dispersion",
                "Correlation and Regression",
                "Probability",
                "Index Numbers and Time Series"
            ),
            "Fundamentals of Business Economics and Management" to listOf(
                "Basic Concepts",
                "Forms of Market",
                "Money and Banking",
                "Economic and Business Environment",
                "Fundamentals of Management"
            )
        ),
        "Intermediate Group 1" to linkedMapOf(
            "Business Laws and Ethics" to listOf(
                "Introduction to Law and Legal System in India",
                "Indian Contracts Act, 1872",
                "Sale of Goods Act, 1930",
                "Negotiable Instruments Act, 1881",
                "Indian Partnership Act, 1932",
                "Limited Liability Partnership Act, 2008",
                "Factories Act, 1948",
                "Payment of Gratuity Act, 1972",
                "Employees Provident Fund and Miscellaneous Provisions Act, 1952",
                "Employees State Insurance Act, 1948",
                "The Code on Wages, 2019",
                "Companies Act, 2013",
                "Business Ethics and Emotional Intelligence"
            ),
            "Financial Accounting" to listOf(
                "Accounting Fundamentals",
                "Bills of Exchange, Consignment, Joint Venture",
                "Preparation of Final Accounts of Commercial Organisations, Not-for-Profit Organisations and from Incomplete Records",
                "Partnership Accounting",
                "Lease Accounting",
                "Branch (including Foreign Branch) and Departmental Accounts",
                "Insurance Claim for Loss of Stock and Loss of Profit",
                "Hire Purchase and Installment Sale Transactions",
                "Accounting Standards"
            ),
            "Direct and Indirect Taxation" to listOf(
                "Basics of Income Tax Act",
                "Heads of Income",
                "Total Income and Tax Liability of Individuals & HUF",
                "Concept of Indirect Taxes",
                "Goods and Services Tax (GST) Laws",
                "Customs Act & Rules"
            ),
            "Cost Accounting" to listOf(
                "Introduction to Cost Accounting",
                "Cost Ascertainment — Elements of Cost",
                "Cost Accounting Standards (CAS 1 to CAS 24)",
                "Cost Book Keeping",
                "Methods of Costing",
                "Cost Accounting Techniques"
            )
        ),
        "Intermediate Group 2" to linkedMapOf(
            "Financial Management and Business Data Analytics" to listOf(
                "Fundamentals of Financial Management",
                "Institutions and Instruments in Financial Markets",
                "Tools for Financial Analyses",
                "Sources of Finance and Cost of Capital",
                "Capital Budgeting",
                "Working Capital Management",
                "Financing Decision of a Firm",
                "Introduction to Data Science for Business Decision-making",
                "Data Processing, Organisation, Cleaning and Validation",
                "Data Presentation: Visualisation and Graphical Presentation",
                "Data Analysis and Modelling"
            ),
            "Management Accounting" to listOf(
                "Introduction to Management Accounting",
                "Activity Based Costing",
                "Marginal Costing",
                "Applications of Marginal Costing in Short Term Decision Making",
                "Transfer Pricing",
                "Standard Costing and Variance Analysis",
                "Forecasting, Budgeting and Budgetary Control",
                "Divisional Performance Measurement",
                "Responsibility Accounting",
                "Decision Theory"
            ),
            "Operational Management and Strategic Management" to listOf(
                "Operation Management — Introduction",
                "Operations Planning",
                "Designing of Operational System and Control",
                "Production Planning and Control",
                "Productivity Management and Quality Management",
                "Project Management",
                "Economics of Maintenance and Spares Management",
                "Introduction",
                "Strategic Analysis and Strategic Planning",
                "Formulation and Implementation of Strategy",
                "Digital Strategy"
            ),
            "Corporate Accounts and Auditing" to listOf(
                "Accounting for Shares and Debentures",
                "Preparation of the Statement of Profit and Loss and Balance Sheet (As per Schedule III of Companies Act, 2013)",
                "Cash Flow Statement",
                "Accounts of Banking, Electricity and Insurance Companies",
                "Accounting Standards",
                "Basic Concepts of Auditing",
                "Provision Relating to Audit under Companies Act, 2013",
                "Auditing of Different Types of Undertakings"
            )
        ),
        "Final Group 3" to linkedMapOf(
            "Strategic Financial Management" to listOf(
                "Investment Decisions, Project Planning and Control",
                "Evaluation of Risky Proposal for Investment Decisions",
                "Leasing Decisions",
                "Securitization",
                "Introduction",
                "Equity and Bond Valuation and Evaluation of Performance",
                "Mutual Funds",
                "Portfolio Theory and Practice",
                "Asset Pricing Theories",
                "Portfolio Performance Evaluation and Portfolio Revision",
                "Efficient Market Hypothesis",
                "Risks in Financial Market",
                "Financial Derivatives - Instruments for Risk Management",
                "The International Financial Environment",
                "Foreign Exchange Market",
                "Foreign Exchange Risk Management",
                "Digital Finance"
            ),
            "Strategic Cost Management" to listOf(
                "Introduction to Strategic Cost Management",
                "Quality Cost Management",
                "Decision Making Techniques",
                "Activity Based Management and Just in Time (JIT)",
                "Evaluating Performance",
                "Linear Programming",
                "Transportation",
                "Assignment",
                "Game theory",
                "Simulation",
                "Network analysis - PERT, CPM",
                "Learning Curve",
                "Business Application of Maxima and Minima",
                "Business Forecasting Models — Time Series and Regression Analysis",
                "Introduction to Tools for Data Analytics"
            ),
            "Direct Tax Laws and International Transaction Taxation" to listOf(
                "Assessment of Income and Computation of Tax Liability of Various Entities",
                "Tax Management, Return and Assessment Procedure",
                "Grievance Redressal",
                "Penalties and Prosecutions",
                "Business Restructuring",
                "Different Aspects of Tax Planning",
                "CBDT and Other Authorities",
                "E-commerce Transaction and Liability in Special Cases",
                "Income Computation and Disclosure Standards (ICDS)",
                "Black Money Act, 2015",
                "Case Study",
                "Double Taxation and Avoidance Agreements (DTAA) [Sec.90, 90A and 91]",
                "Transfer Pricing",
                "GAAR"
            ),
            "Corporate and Economic Laws" to listOf(
                "The Companies Act, 2013",
                "Insolvency and Bankruptcy Code, 2016",
                "Corporate Governance and Social Responsibility and Sustainability",
                "SEBI Regulations",
                "The Competition Act, 2002",
                "Foreign Exchange Management Act, 1999",
                "Laws and Regulations related to Banking Sector",
                "Laws and Regulations related to Insurance Sector",
                "Specific Legal Provisions related to MSME Sector",
                "Laws and Regulations related to Cyber Security and Data Privacy",
                "Laws and Regulations related to Anti-Money Laundering"
            )
        ),
        "Final Group 4" to linkedMapOf(
            "Cost and Management Audit" to listOf(
                "Basics of Cost Audit",
                "Companies (Cost Records and Audit) Rules, 2014 (as amended)",
                "Cost Auditor",
                "Overview of Cost Accounting Standards and GACAP",
                "Cost Auditing and Assurance Standards",
                "Cost Audit Programme",
                "Cost Audit Documentation, Audit Process and Execution",
                "Preparation and Filing of Cost Audit Report",
                "Basics of Management Audit",
                "Management Reporting Issues and Analysis",
                "Management Audit in Different Functions",
                "Evaluation of Corporate Image",
                "Information Systems Security Audit",
                "Internal Control and Internal Audit",
                "Operational Audit and Internal Audit under Companies Act, 2013",
                "Audit of Different Service Organisations",
                "Forensic Audit",
                "Anti-Money Laundering"
            ),
            "Corporate Financial Reporting" to listOf(
                "Specific Accounting Standards",
                "Valuation of Shares (Including Determination of Goodwill, Post-Valuation of Tangible and Intangible Assets)",
                "Accounting of Financial Instruments",
                "NBFCs — Provisioning Norms, Accounting and Reporting",
                "Accounting for Business Combinations and Restructuring",
                "Consolidated Financial Statements and Separate Financial Statements",
                "Recent Developments in Financial Reporting",
                "Government Accounting in India"
            ),
            "Entrepreneurship and Startup" to listOf(
                "Entrepreneurial Skill Sets",
                "The Entrepreneurial Eco-system",
                "Idea to Action",
                "Value Addition"
            ),
            "Indirect Tax Laws and Practices" to listOf(
                "Supply under GST - A Refresh",
                "Time of Supply (Advanced)",
                "Place of Supply",
                "Valuation (Advanced)",
                "Input Tax Credit (Advanced)",
                "Zero Rated Supplies and Deemed Exports",
                "TDS & TCS under GST",
                "E-way Bill",
                "GST Refunds- Inverted Duty Structure and Zero-rated Supplies",
                "GST Returns",
                "Accounts and Records",
                "GST Annual Return and GST Audit Return",
                "Transition to GST (Transitional Provisions)",
                "Dispute Resolution Mechanism under GST",
                "Inspection, Search, Seizure, Arrest and Prosecution",
                "Anti-profiteering",
                "Walkthrough of GSTN Portal",
                "Valuation and Related Party Transactions",
                "Customs Procedures - Baggage & Courier / Post",
                "Manufacture in Bond",
                "Duty Drawback",
                "Customs (Import of Goods at Concessional Rate of Duty) Rules, 2017",
                "Remission of Duties",
                "Refund",
                "Trade Facilitation Measures",
                "Export Promotion Schemes under Foreign Trade Policy",
                "Special Economic Zone Scheme (With Amended SEZ Rules)"
            ),
            "Strategic Performance and Performance Management and Business Valuation" to listOf(
                "Introduction to Performance Management",
                "Performance Measurement, Evaluation and Improvement Tools",
                "Economic Efficiency of the Firm — Performance Analysis",
                "Enterprise Risk Management",
                "Fundamentals of Business Valuation",
                "Laws and Compliance in Business Valuation",
                "Business Valuation Methods and Approaches",
                "Valuation of Assets and Liabilities",
                "Valuation in Mergers and Acquisitions"
            ),
            "Risk Management in Banking Insurance" to listOf(
                "Introduction to Risk Management",
                "Interest Rate Risk and Market Risk",
                "Credit Risk and Liquidity Risk",
                "Sovereign Risk and Insolvency Risk",
                "Operational Risk and Off-Balance Sheet Risk",
                "Introduction to Insurance Business",
                "Insurance Intermediaries, General Insurance, Health Insurance and Life Insurance",
                "Managing Risk in Insurance Business"
            )
        )
    )

    val allSubjectToChapters: Map<String, List<String>> by lazy {
        val map = linkedMapOf<String, List<String>>()
        syllabusByGroup.values.forEach { subjects ->
            subjects.forEach { (subject, chapters) ->
                map[subject] = chapters
            }
        }
        map
    }

    fun subjectsForGroupKey(groupKey: String): List<String> {
        val masterName = groups.firstOrNull { it.key == groupKey }?.masterName ?: return emptyList()
        return syllabusByGroup[masterName]?.keys?.toList().orEmpty()
    }

    fun masterNameForGroupKey(groupKey: String): String =
        groups.firstOrNull { it.key == groupKey }?.masterName ?: "Final Group 3"

    fun groupAndCourseForSubject(subject: String): Pair<String, String> {
        syllabusByGroup.forEach { (masterGroup, subjects) ->
            if (subjects.containsKey(subject)) {
                val course = when {
                    masterGroup.startsWith("Foundation") -> "CMA Foundation"
                    masterGroup.startsWith("Intermediate") -> "CMA Intermediate"
                    else -> "CMA Final"
                }
                return course to masterGroup
            }
        }
        return "CMA Final" to "Final Group 3"
    }

    fun chaptersForSubject(subject: String): List<String> =
        allSubjectToChapters[subject].orEmpty()

    fun normalizeChapterName(raw: String?): String {
        val normalized = Normalizer.normalize(raw.orEmpty(), Normalizer.Form.NFKC)
        return normalized
            .replace(Regex("[\u200B-\u200D\uFEFF]"), "")
            .replace(Regex("[–—−‐‑‒―]"), "-")
            .replace(Regex("[\u00A0\u202F]"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()
            .lowercase()
    }

    fun findCanonicalChapter(subject: String, candidate: String): String? {
        val chapters = chaptersForSubject(subject)
        val norm = normalizeChapterName(candidate)
        return chapters.firstOrNull { normalizeChapterName(it) == norm }
    }

    private val subjectAliasesToPaperNumber = mapOf(
        "fundamentals of financial accounting" to "Paper 2",
        "operational management and strategic management" to "Paper 9",
        "corporate accounts and auditing" to "Paper 10",
        "direct tax laws and international transaction taxation" to "Paper 15",
        "indirect tax laws and practices" to "Paper 19",
        "strategic performance and performance management and business valuation" to "Paper 20A",
        "risk management in banking insurance" to "Paper 20B",
        "entrepreneurship and startup" to "Paper 20C"
    )

    fun paperForSubject(subject: String): CataloguePaper? {
        val norm = normalizeChapterName(subject)
        cataloguePapers.firstOrNull { normalizeChapterName(it.subjectName) == norm }?.let { return it }
        val aliasPaperNo = subjectAliasesToPaperNumber[norm]
        if (aliasPaperNo != null) {
            cataloguePapers.firstOrNull { it.paperNumber == aliasPaperNo }?.let { return it }
            val (_, groupName) = groupAndCourseForSubject(subject)
            val gKey = groups.firstOrNull { it.masterName == groupName }?.key ?: "final4"
            return CataloguePaper(gKey, groupName, aliasPaperNo, subject)
        }
        return cataloguePapers.firstOrNull {
            val catNorm = normalizeChapterName(it.subjectName)
            catNorm.contains(norm.take(18)) || norm.contains(catNorm.take(18))
        }
    }

    fun paperCodeForSubject(subject: String): String =
        paperForSubject(subject)?.paperNumber.orEmpty()

    fun officialSubjectName(subject: String): String =
        paperForSubject(subject)?.subjectName ?: subject

    fun formatPaperLabel(subject: String): String {
        val paper = paperForSubject(subject)
        return if (paper != null) "${paper.paperNumber} – ${paper.subjectName}" else subject
    }

    const val COURSE_FOUNDATION = "CMA Foundation"
    const val COURSE_INTERMEDIATE = "CMA Intermediate"
    const val COURSE_FINAL = "CMA Final"

    val allCourses: List<String> = listOf(
        COURSE_FOUNDATION,
        COURSE_INTERMEDIATE,
        COURSE_FINAL
    )

    fun canonicalPaperSlot(paperNumber: String): String {
        val clean = paperNumber.trim()
        return if (clean.startsWith("Paper 20", ignoreCase = true)) "Paper 20" else clean
    }

    fun availableGroupKeysForCourse(course: String): List<String> = when (course) {
        COURSE_FOUNDATION -> listOf("foundation")
        COURSE_INTERMEDIATE -> listOf("inter1", "inter2")
        else -> listOf("final3", "final4")
    }

    fun sanitizeGroupKeysForCourse(course: String, candidateKeys: List<String>): List<String> {
        return when (course) {
            COURSE_FOUNDATION -> listOf("foundation")
            COURSE_INTERMEDIATE -> {
                val allowed = listOf("inter1", "inter2")
                val cleaned = allowed.filter { it in candidateKeys }
                cleaned.ifEmpty { listOf("inter1") }
            }
            else -> {
                val allowed = listOf("final3", "final4")
                val cleaned = allowed.filter { it in candidateKeys }
                cleaned.ifEmpty { listOf("final3") }
            }
        }
    }

    fun courseForGroupKeys(groupKeys: List<String>): String = when {
        groupKeys.any { it == "foundation" } -> COURSE_FOUNDATION
        groupKeys.any { it == "inter1" || it == "inter2" } -> COURSE_INTERMEDIATE
        else -> COURSE_FINAL
    }

    fun selectedGroupsCountForCourse(course: String, groupKeys: List<String>): Int =
        if (course == COURSE_FOUNDATION) 0 else sanitizeGroupKeysForCourse(course, groupKeys).size

    fun formatSelectedGroupsLabel(course: String, groupKeys: List<String>): String {
        val clean = sanitizeGroupKeysForCourse(course, groupKeys)
        return when (course) {
            COURSE_FOUNDATION -> "Foundation Course"
            COURSE_INTERMEDIATE -> when {
                "inter1" in clean && "inter2" in clean -> "Group 1 + Group 2"
                "inter2" in clean -> "Group 2"
                else -> "Group 1"
            }
            else -> when {
                "final3" in clean && "final4" in clean -> "Group 3 + Group 4"
                "final4" in clean -> "Group 4"
                else -> "Group 3"
            }
        }
    }

    fun resolveCourseAndGroups(
        examLevel: String?,
        selectedGroup: String?,
        selectedGroupKey: String?,
        selectedGroupKeys: List<String>?,
        fallbackGroupKeys: List<String> = listOf("final3")
    ): Pair<String, List<String>> {
        val validExplicitKeys = selectedGroupKeys.orEmpty().filter { key ->
            groups.any { it.key == key }
        }
        val inferredCourse = when {
            examLevel in allCourses -> examLevel!!
            validExplicitKeys.isNotEmpty() -> courseForGroupKeys(validExplicitKeys)
            selectedGroupKey == "foundation" -> COURSE_FOUNDATION
            selectedGroupKey == "inter1" || selectedGroupKey == "inter2" -> COURSE_INTERMEDIATE
            selectedGroupKey == "final3" || selectedGroupKey == "final4" -> COURSE_FINAL
            else -> courseForGroupKeys(fallbackGroupKeys)
        }

        if (validExplicitKeys.isNotEmpty()) {
            return inferredCourse to sanitizeGroupKeysForCourse(inferredCourse, validExplicitKeys)
        }

        val groupText = selectedGroup.orEmpty()
        val derived = when (inferredCourse) {
            COURSE_FOUNDATION -> listOf("foundation")
            COURSE_INTERMEDIATE -> buildList {
                if (groupText.contains("1")) add("inter1")
                if (groupText.contains("2")) add("inter2")
                if (isEmpty()) {
                    if (selectedGroupKey == "inter2") add("inter2") else add("inter1")
                }
            }
            else -> buildList {
                if (groupText.contains("3")) add("final3")
                if (groupText.contains("4")) add("final4")
                if (isEmpty()) {
                    if (selectedGroupKey == "final4") add("final4") else add("final3")
                }
            }
        }
        return inferredCourse to sanitizeGroupKeysForCourse(inferredCourse, derived)
    }

    fun subjectsForGroupKeys(groupKeys: List<String>): List<String> =
        groupKeys.distinct().flatMap { subjectsForGroupKey(it) }.distinct()

    fun papersForGroupKeys(groupKeys: List<String>): List<CataloguePaper> {
        val keys = groupKeys.toSet()
        return cataloguePapers
            .filter { it.groupKey in keys }
            .distinctBy { canonicalPaperSlot(it.paperNumber) }
    }

    fun uniquePaperCountForGroupKeys(groupKeys: List<String>): Int =
        papersForGroupKeys(groupKeys).size

    fun groupKeyForQuestion(q: com.example.data.model.PracticeQuestion): String? {
        paperForSubject(q.subject)?.let { return it.groupKey }
        if (q.subject.isNotBlank() && allSubjectToChapters.containsKey(q.subject)) {
            val (_, masterGroup) = groupAndCourseForSubject(q.subject)
            groups.firstOrNull { it.masterName == masterGroup }?.let { return it.key }
        }
        val gNorm = normalizeChapterName(q.groupName)
        return when {
            gNorm.contains("foundation") -> "foundation"
            gNorm.contains("group 1") || gNorm.contains("inter 1") || gNorm == "inter1" -> "inter1"
            gNorm.contains("group 2") || gNorm.contains("inter 2") || gNorm == "inter2" -> "inter2"
            gNorm.contains("group 3") || gNorm.contains("final 3") || gNorm == "final3" -> "final3"
            gNorm.contains("group 4") || gNorm.contains("final 4") || gNorm == "final4" -> "final4"
            else -> null
        }
    }

    fun questionContentDedupeKey(q: com.example.data.model.PracticeQuestion): String {
        val subj = normalizeChapterName(officialSubjectName(q.subject))
        val att = normalizeChapterName(q.attempt)
        val qNo = normalizeChapterName(q.questionNo)
        val body = normalizeChapterName(q.questionText)
        return if (body.isBlank()) q.id else "$subj|$att|$qNo|${body.take(180)}"
    }

    fun deduplicatePublishedQuestions(
        questions: List<com.example.data.model.PracticeQuestion>
    ): List<com.example.data.model.PracticeQuestion> {
        return questions
            .filter { q ->
                q.status.equals("published", ignoreCase = true) && q.questionText.isNotBlank()
            }
            .distinctBy { questionContentDedupeKey(it) }
    }

    fun publishedQuestionsForGroupKeys(
        questions: List<com.example.data.model.PracticeQuestion>,
        groupKeys: List<String>
    ): List<com.example.data.model.PracticeQuestion> {
        val targetKeys = groupKeys.toSet()
        if (targetKeys.isEmpty()) return emptyList()
        return deduplicatePublishedQuestions(questions).filter { q ->
            groupKeyForQuestion(q) in targetKeys
        }
    }

    fun verifiedPyqSessions(
        questions: List<com.example.data.model.PracticeQuestion>,
        subject: String,
        questionTypeFilter: String? = null
    ): List<String> {
        val normSubj = normalizeChapterName(subject)
        val officialNorm = normalizeChapterName(officialSubjectName(subject))
        return questions
            .filter { q ->
                val qNorm = normalizeChapterName(q.subject)
                val matchesSubject = qNorm == normSubj || qNorm == officialNorm
                val matchesType = questionTypeFilter == null || q.questionType == questionTypeFilter
                val isPyq = q.source.equals("PYQ", ignoreCase = true) ||
                    q.surfaces.any { it.contains("pyq", ignoreCase = true) }
                matchesSubject && matchesType && isPyq && !q.attempt.isNullOrBlank()
            }
            .mapNotNull { it.attempt?.trim() }
            .distinct()
            .sortedWith(compareBy { att ->
                val idx = attemptsOrder.indexOf(att)
                if (idx < 0) 999 else idx
            })
    }

    fun formatSessionTitle(level: String, session: String, year: Int): String {
        val shortLevel = when (level) {
            "CMA Intermediate" -> "CMA Inter"
            else -> level
        }
        val shortSession = if (session.equals("June", ignoreCase = true)) "Jun" else "Dec"
        return "$shortLevel – $shortSession $year"
    }

    fun computeExamDateIso(session: String, year: Int, level: String): String {
        val safeYear = year.coerceIn(2024, 2035)
        return if (session.equals("June", ignoreCase = true)) {
            val day = if (level == "CMA Foundation") 14 else 11
            "%04d-06-%02d".format(safeYear, day)
        } else {
            val day = if (level == "CMA Foundation") 20 else 25
            "%04d-12-%02d".format(safeYear, day)
        }
    }

    fun groupOptionsForLevel(level: String): List<String> = when (level) {
        "CMA Foundation" -> listOf("Foundation Course")
        "CMA Intermediate" -> listOf("Group 1", "Group 2", "Group 1 + Group 2")
        else -> listOf("Group 3", "Group 4", "Group 3 + Group 4")
    }

    fun groupKeyForSelection(level: String, selectedGroup: String): String =
        groupKeysForSelection(level, selectedGroup).first()

    fun groupKeysForSelection(level: String, selectedGroup: String): List<String> = when (level) {
        COURSE_FOUNDATION -> listOf("foundation")
        COURSE_INTERMEDIATE -> buildList {
            if (selectedGroup.contains("1")) add("inter1")
            if (selectedGroup.contains("2")) add("inter2")
            if (isEmpty()) add("inter1")
        }
        else -> buildList {
            if (selectedGroup.contains("3")) add("final3")
            if (selectedGroup.contains("4")) add("final4")
            if (isEmpty()) add("final3")
        }
    }
}
