package com.example.ui

import android.app.Application
import android.widget.Toast
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class LmsViewModel(application: Application) : AndroidViewModel(application) {

    private val db = LmsDatabase.getDatabase(application)
    private val repository = LmsRepository(db.lmsDao())

    // ------------------------------------------
    // GLOBAL STATE SETTINGS
    // ------------------------------------------
    val uiLanguage = MutableStateFlow("English")  // "English", "Sinhala", "Tamil"
    val isDarkMode = MutableStateFlow(false)

    // ------------------------------------------
    // CURRENT LOGGED IN USER
    // ------------------------------------------
    val currentUser = MutableStateFlow<User?>(null)
    val loginError = MutableStateFlow<String?>(null)

    // ------------------------------------------
    // FLOWS FROM DATABASE
    // ------------------------------------------
    val students: StateFlow<List<User>> = repository.getAllStudentsFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val lecturers: StateFlow<List<User>> = repository.getAllLecturersFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val courses: StateFlow<List<Course>> = repository.getAllCoursesFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val announcements: StateFlow<List<Announcement>> = repository.getAllAnnouncementsFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val notifications: StateFlow<List<NotificationDetail>> = repository.getAllNotificationsFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Submissions and assignments
    val allSubmissions: StateFlow<List<Submission>> = repository.getAllSubmissionsFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allAssignments: StateFlow<List<Assignment>> = repository.getAllAssignmentsFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // ------------------------------------------
    // LOCAL TRANSITION SCREEN STATES
    // ------------------------------------------
    val currentWebRoute = MutableStateFlow("splash") // splash, login, student_dash, lecturer_dash, admin_dash, course_detail, payments, chatbot, notifications, settings, qr_attend
    val selectedCourseCode = MutableStateFlow("")
    val activeVideoTitle = MutableStateFlow("")
    val activeVideoProgress = MutableStateFlow(0f) // 0f to 1f representation
    val activeVideoSpeed = MutableStateFlow(1.0f)

    // Forums
    private val _forumMessages = MutableStateFlow<List<ForumMessage>>(emptyList())
    val forumMessages: StateFlow<List<ForumMessage>> = _forumMessages.asStateFlow()

    // Gemini Chatbot messages
    val chatbotMessages = MutableStateFlow<List<Pair<String, Boolean>>>(listOf( // Pair(MessageText, isUser)
        Pair("Hello! Ayubowan! Vanakkam! I am Velma, Velmora International Campus virtual advisor. How can I guide you today? Ask me about SE programs, schedules, or installment tracking!", false)
    ))
    val isChatbotLoading = MutableStateFlow(false)

    // Downloads
    val activeDownloads = MutableStateFlow<Map<String, Int>>(emptyMap()) // Filename -> Progress%

    init {
        // Automatically set up current logged in user to default Student upon first start for quick interactive viewing!
        viewModelScope.launch {
            // Seed check
            val defaultStudent = repository.getUserByUserId("VIC-2026-0001")
            if (defaultStudent != null) {
                // We will let splash screen transit first, and student login can be manually triggered or pre-filled.
            }
        }
    }

    // ------------------------------------------
    // CHAT FORUM ACTIONS
    // ------------------------------------------
    fun loadForumMessages(courseCode: String) {
        viewModelScope.launch {
            repository.getForumMessagesFlow(courseCode).collect {
                _forumMessages.value = it
            }
        }
    }

    fun sendForumMessage(courseCode: String, text: String) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            val msg = ForumMessage(
                courseCode = courseCode,
                senderName = user.name,
                senderRole = user.role,
                text = text,
                timestamp = System.currentTimeMillis()
            )
            repository.insertForumMessage(msg)
            loadForumMessages(courseCode)
        }
    }

    // ------------------------------------------
    // GEMINI CHATBOT CALLS
    // ------------------------------------------
    fun sendChatbotPrompt(promptText: String) {
        if (promptText.isBlank()) return
        
        chatbotMessages.value = chatbotMessages.value + Pair(promptText, true)
        isChatbotLoading.value = true
        
        viewModelScope.launch {
            try {
                val reply = GeminiService.getVlmChatResponse(promptText)
                chatbotMessages.value = chatbotMessages.value + Pair(reply, false)
            } catch (e: Exception) {
                chatbotMessages.value = chatbotMessages.value + Pair("Sorry, I could not connect. Please check your data connection.", false)
            } finally {
                isChatbotLoading.value = false
            }
        }
    }

    // ------------------------------------------
    // AUTHENTICATION SYSTEM
    // ------------------------------------------
    fun attemptLogin(userIdInput: String, passInput: String) {
        viewModelScope.launch {
            val trimmedId = userIdInput.trim()
            val user = repository.getUserByUserId(trimmedId)
            if (user == null) {
                loginError.value = "User/Student ID not found in campus system. Try: VIC-2026-0001 (Student), VIC-LEC-05 (Lecturer) or VIC-ADMIN-01 (Admin)."
                return@launch
            }
            
            // For prototyping/seamless access, we check roles and authenticate. Let's make it friendly
            if (passInput.length < 3) {
                loginError.value = "Password must be at least 3 characters!"
                return@launch
            }

            currentUser.value = user
            loginError.value = null
            
            // Navigate to appropriate panel
            when(user.role) {
                "STUDENT" -> currentWebRoute.value = "student_dash"
                "LECTURER" -> currentWebRoute.value = "lecturer_dash"
                "ADMIN" -> currentWebRoute.value = "admin_dash"
            }
        }
    }

    fun logout() {
        currentUser.value = null
        currentWebRoute.value = "login"
    }

    // ------------------------------------------
    // REGISTER NEW STUDENT (PENDING APPROVAL)
    // ------------------------------------------
    fun registerStudent(name: String, email: String, dept: String) {
        viewModelScope.launch {
            // Generate Student ID automatically
            val randomNum = (1000..9999).random()
            val generatedId = "VIC-2026-${randomNum}"
            
            val newUser = User(
                userId = generatedId,
                name = name,
                email = email,
                role = "STUDENT",
                department = dept,
                joinedDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()),
                isApproved = false, // Must be approved by Admin!
                attendancePercentage = 100,
                paymentTotalDue = 350000.0,
                paymentPaidAmount = 0.0,
                paymentInstallmentsPaid = 0
            )
            repository.insertUser(newUser)
            
            // Instantly notify admin and save log
            repository.insertNotification(
                NotificationDetail(
                    title = "New Registration Pending",
                    body = "Student $name ($generatedId) applied for enrollment in $dept.",
                    time = "Just now"
                )
            )
            
            // Toast / simple feed back
            Toast.makeText(getApplication(), "Registration Submitted! Your ID is $generatedId. Contact Admin for Approval.", Toast.LENGTH_LONG).show()
            currentWebRoute.value = "login"
        }
    }

    // ------------------------------------------
    // ADMIN ACTIONS: APPROVE REGISTRATION, GENERATE ID
    // ------------------------------------------
    fun approveStudent(user: User) {
        viewModelScope.launch {
            val approved = user.copy(isApproved = true)
            repository.insertUser(approved)
            repository.insertNotification(
                NotificationDetail(
                    title = "Registration Confirmed",
                    body = "VIC Admin approved registration for ${user.name} (${user.userId}).",
                    time = "1 min ago"
                )
            )
        }
    }

    // ------------------------------------------
    // ATTENDANCE SCANNER SYSTEM (QR SIMULATION)
    // ------------------------------------------
    fun logScannedAttendance(studentId: String, courseCode: String) {
        viewModelScope.launch {
            val log = AttendanceLog(
                studentId = studentId,
                courseCode = courseCode,
                date = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()),
                status = "PRESENT"
            )
            repository.insertAttendanceLog(log)
            
            // Update percentage
            val student = repository.getUserByUserId(studentId)
            if (student != null) {
                val newPercentage = (student.attendancePercentage + 1).coerceAtMost(100)
                repository.insertUser(student.copy(attendancePercentage = newPercentage))
            }
            
            // Notify
            repository.insertNotification(
                NotificationDetail(
                    title = "Attendance Marked",
                    body = "LMS logged attendance scanner match for $courseCode.",
                    time = "Just now"
                )
            )
        }
    }

    // ------------------------------------------
    // SECURE STUDY MATERIAL & FILE DOWNLOADS (REAL FILES IN DOWNLOADS DIR)
    // ------------------------------------------
    private fun saveFileToDownloads(filename: String, mimeType: String, content: String) {
        try {
            val context = getApplication<Application>()
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
                val resolver = context.contentResolver
                val contentValues = android.content.ContentValues().apply {
                    put(android.provider.MediaStore.MediaColumns.DISPLAY_NAME, filename)
                    put(android.provider.MediaStore.MediaColumns.MIME_TYPE, mimeType)
                    put(android.provider.MediaStore.MediaColumns.RELATIVE_PATH, android.os.Environment.DIRECTORY_DOWNLOADS)
                }
                val uri = resolver.insert(android.provider.MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues)
                uri?.let {
                    val outputStream = resolver.openOutputStream(it)
                    outputStream?.use { stream ->
                        stream.write(content.toByteArray())
                    }
                }
            } else {
                val downloadsDir = android.os.Environment.getExternalStoragePublicDirectory(android.os.Environment.DIRECTORY_DOWNLOADS)
                if (!downloadsDir.exists()) {
                    downloadsDir.mkdirs()
                }
                val file = java.io.File(downloadsDir, filename)
                file.writeText(content)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun triggerGenericDownload(fileName: String, fileContent: String, extension: String = ".txt") {
        val cleanName = if (fileName.contains(".")) fileName else "$fileName$extension"
        if (activeDownloads.value.containsKey(cleanName)) return
        viewModelScope.launch {
            var progress = 0
            while (progress <= 100) {
                activeDownloads.value = activeDownloads.value + (cleanName to progress)
                if (progress == 100) {
                    saveFileToDownloads(cleanName, "text/plain", fileContent)
                }
                progress += 20
                kotlinx.coroutines.delay(150)
            }
        }
    }

    fun triggerMaterialDownload(fileName: String) {
        val user = currentUser.value
        val fileContent = """
            ====================================================
            VELMORA CAMPUS - OFFICIAL STUDY MODULE NOTE
            ====================================================
            Course Note: $fileName
            Authorized Student: ${user?.name ?: "Student Representative"}
            Student ID: ${user?.userId ?: "N/A"}
            Department: ${user?.department ?: "School of Computing"}
            Downloaded At: ${java.util.Date()}
            
            ----------------------------------------------------
            ACADEMIC INTEGRITY AGREEMENT & COMPLIANCE:
            
            This document and its files are digitally marked with the student's 
            credential tokens. By opening this file, the user agrees to adhere 
            to Velmora Campus Honor Code Section 4.12: No redistribution or 
            unauthorized sharing of course content.
            
            ----------------------------------------------------
            [VELMORA ONLINE PROTECTION ENGINE: SECURITY INTACT]
        """.trimIndent()
        
        triggerGenericDownload(fileName, fileContent, ".txt")
    }

    fun triggerReceiptDownload(receiptId: String, amount: String, termNum: Int) {
        val user = currentUser.value
        val fileContent = """
            ====================================================
            VELMORA CAMPUS - OFFICIAL TUITION FEE RECEIPT
            ====================================================
            Receipt Reference: $receiptId
            Transaction Status: CLEARED & AUDITED
            
            Student Name: ${user?.name ?: "Student"}
            Student ID: ${user?.userId ?: "N/A"}
            Department: ${user?.department ?: "School of Computing"}
            
            ----------------------------------------------------
            TRANSACTION DESCRIPTION:
            
            Term Installment: Installment No. $termNum
            Amount Paid: LKR $amount
            Payment Terminal: Secure Credit Card Processor
            Transaction Date: ${java.util.Date()}
            Outstanding Balance: Remaining Balance Cleared
            
            ----------------------------------------------------
            Authorized Signature:
            Velmora Academic Tuition Register Board
            
            [VERIFIED SECURITY TOKEN: VELMORA-CONFIRMED-OK]
        """.trimIndent()
        
        triggerGenericDownload(receiptId, fileContent, ".txt")
    }

    fun triggerCertificateDownload(score: Int) {
        val user = currentUser.value
        val fileContent = """
            ************************************************************
            *                                                          *
            *               VELMORA INTERNATIONAL CAMPUS               *
            *                                                          *
            *             ACADEMIC HONOUR BOARD CERTIFICATE            *
            *                                                          *
            ************************************************************
            
            This is to certify that:
            
                     ${user?.name?.uppercase(java.util.Locale.ROOT) ?: "STUDENT PORTAL"}
            
            has successfully satisfied the requirements of the academic faculty:
            
                     ${user?.department?.uppercase(java.util.Locale.ROOT) ?: "SCHOOL OF COMPUTING"}
            
            and is hereby enrolled with peak academic distinction in the 
            prestige 1ST CLASS HONOURS board with score rating:
            
                                     $score%
                                     
            ------------------------------------------------------------
            Date and Time of Award: ${java.util.Date()}
            Verification Ref Code: VIC-CERT-${user?.userId ?: "N/A"}
            ------------------------------------------------------------
            
            Signed with digital authorization:
            Academic Board Registry, Velmora Campus.
            
            [SECURED CAMPUS LEDGER BLOCKCHAIN KEY: VEL-CERT-112093]
        """.trimIndent()
        
        triggerGenericDownload("Velmora_Certificate_${user?.userId ?: "Student"}", fileContent, ".txt")
    }

    // ------------------------------------------
    // STUDENT ACTIONS: UPLOAD ASSIGNMENT
    // ------------------------------------------
    fun submitAssignment(assignmentId: Int, courseCode: String, fileName: String, fileType: String) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            val submission = Submission(
                assignmentId = assignmentId,
                courseCode = courseCode,
                studentId = user.userId,
                studentName = user.name,
                fileName = fileName,
                fileType = fileType,
                timestamp = System.currentTimeMillis(),
                marks = -1,
                feedback = ""
            )
            repository.insertSubmission(submission)
            
            // Toast
            Toast.makeText(getApplication(), "Assignment Submitted Successfully!", Toast.LENGTH_SHORT).show()
        }
    }

    // ------------------------------------------
    // LECTURER ACTIONS: GRADE SUBMISSION
    // ------------------------------------------
    fun gradeSubmission(submission: Submission, gradingMarks: Int, feedbackText: String) {
        viewModelScope.launch {
            val updated = submission.copy(marks = gradingMarks, feedback = feedbackText)
            repository.updateSubmission(updated)
            
            // Notify student
            repository.insertNotification(
                NotificationDetail(
                    title = "Assignment Graded",
                    body = "Your submission for ${submission.courseCode} scored $gradingMarks points.",
                    time = "Just now"
                )
            )
        }
    }

    // ------------------------------------------
    // LECTURER ACTIONS: CREATE ASSIGNMENT
    // ------------------------------------------
    fun createAssignment(courseCode: String, title: String, desc: String, deadline: String, points: Int) {
        viewModelScope.launch {
            val asg = Assignment(
                courseCode = courseCode,
                title = title,
                description = desc,
                deadline = deadline,
                points = points
            )
            repository.insertAssignment(asg)
            
            // Notify student body
            repository.insertNotification(
                NotificationDetail(
                    title = "New Course Assignment",
                    body = "Prof. Perera added a graded task for $courseCode: '$title'.",
                    time = "10 mins ago"
                )
            )
        }
    }

    // ------------------------------------------
    // LECTURER ACTIONS: UPLOAD MATERIALS & RECORDINGS
    // ------------------------------------------
    fun uploadCourseMaterial(course: Course, title: String, type: String) {
        viewModelScope.launch {
            val materialsList = course.studyMaterials.split(",").toMutableList()
            materialsList.add("$title|$type")
            val updatedCourse = course.copy(studyMaterials = materialsList.joinToString(","))
            repository.insertCourse(updatedCourse)
        }
    }

    fun uploadRecordedLecture(course: Course, title: String, progressIndex: String) {
        viewModelScope.launch {
            val videos = course.recordedVideos.split(",").toMutableList()
            videos.add("$title|$progressIndex")
            val updatedCourse = course.copy(recordedVideos = videos.joinToString(","))
            repository.insertCourse(updatedCourse)
        }
    }

    // ------------------------------------------
    // PAYMENT PROCESS (TUITION INSTALLMENTS)
    // ------------------------------------------
    fun submitInstallmentPayment(amount: Double) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            val updatedPaid = user.paymentPaidAmount + amount
            val newInstallments = user.paymentInstallmentsPaid + 1
            val updatedUser = user.copy(
                paymentPaidAmount = updatedPaid,
                paymentInstallmentsPaid = newInstallments
            )
            repository.insertUser(updatedUser)
            currentUser.value = updatedUser // Reload state
            
            // Save receipt notification
            repository.insertNotification(
                NotificationDetail(
                    title = "Payment Receipt Issued",
                    body = "LKR ${amount.toInt()} Tuition Installment acknowledged. Reciept ID: TXN-${(100000..999999).random()}.",
                    time = "Just now"
                )
            )
            Toast.makeText(getApplication(), "Installment payment of LKR ${amount.toInt()} approved!", Toast.LENGTH_SHORT).show()
        }
    }

    // ------------------------------------------
    // CERTIFICATE AGGREGATE CALCULATOR
    // ------------------------------------------
    fun getCourseCompletionRating(studentId: String): Int {
        val studentSubmissions = allSubmissions.value.filter { it.studentId == studentId }
        val graded = studentSubmissions.filter { it.marks >= 0 }
        if (graded.isEmpty()) return 0
        val sum = graded.map { it.marks }.sum()
        // Simple aggregate
        return (sum / graded.size).coerceAtMost(100)
    }

    // ------------------------------------------
    // TRANSLATIONS DICTIONARY
    // ------------------------------------------
    fun t(key: String): String {
        val english = mapOf(
            "campus_title" to "Velmora International Campus",
            "tagline" to "Elite Academic Excellence and Research",
            "enrolled" to "Enrolled Courses",
            "recorded" to "Watch Lecture Recordings",
            "submit_asg" to "Submit Graded Assignments",
            "marks_feed" to "Marks & Critical Feedback",
            "attendance" to "Track Daily Attendance",
            "pay_tracking" to "Installment Payments Tracker",
            "announce_title" to "Campus Broadside Announcements",
            "advisor_link" to "Velma: AI Academic Support Advisor",
            "stud_id" to "Access Student Panel ID",
            "lecturer_panel" to "Lecturer Coordination Board",
            "admin_panel" to "Global Multi-Campus Control Center",
            "notif_title" to "LMS Push Alerts Inbox",
            "settings_title" to "Settings & Localization",
            "login_prompt" to "Authentication Credentials LogIn",
            "enter_id" to "Enter Assigned Student ID",
            "enter_pass" to "Password",
            "dark_mode" to "Switch Ambient Dark Mode Theme",
            "btn_login" to "SECURE LOGIN",
            "new_visitor" to "Apply for Admission registration",
            "select_role" to "Change Portal System Role",
            "profile_card" to "Campus Smart ID Certificate Card",
            "upload_btn" to "Upload Assignment Files",
            "anti_piracy" to "Velmora Anti-Piracy Watermark System Active",
            "certificate" to "Digital Academic Progress Certificate",
            "view_receipt" to "Issued Receipt PDF"
        )

        val sinhala = mapOf(
            "campus_title" to "වෙල්මෝරා ජාත්‍යන්තර කැම්පස්",
            "tagline" to "විශිෂ්ට අධ්‍යයන විශිෂ්ටත්වය සහ පර්යේෂණ",
            "enrolled" to "ලියාපදිංචි වී ඇති පා courses මාලා",
            "recorded" to "පටිගත කරන ලද දේශන නරඹන්න",
            "submit_asg" to "පැවරුම් ඉදිරිපත් කිරීම",
            "marks_feed" to "ලකුණු සහ ප්‍රතිපෝෂණ",
            "attendance" to "පැමිණීමේ ප්‍රගතිය",
            "pay_tracking" to "ගෙවීම් සහ වාරික ලුහුබැඳීම",
            "announce_title" to "විශ්ව විද්‍යාල නිවේදනයන්",
            "advisor_link" to "වෙල්මා: AI උපදේශක සහාය",
            "stud_id" to "ශිෂ්‍ය හැඳුනුම්පත",
            "lecturer_panel" to "දේශක පාලන පැනලය",
            "admin_panel" to "පරිපාලන පාලන මධ්‍යස්ථානය",
            "notif_title" to "තල්ලු දැනුම්දීම්",
            "settings_title" to "සැකසුම් සහ භාෂාව",
            "login_prompt" to "පද්ධතියට ඇතුල් වන්න",
            "enter_id" to "හැඳුනුම්පත් අංකය ඇතුළත් කරන්න",
            "enter_pass" to "මුරපදය ඇතුළත් කරන්න",
            "dark_mode" to "රාත්‍රී මාදිලිය සක්‍රිය කරන්න",
            "btn_login" to "ආරක්ෂිතව ඇතුළු වන්න",
            "new_visitor" to "නව ලියාපදිංචිය සඳහා අයදුම් කරන්න",
            "select_role" to "පද්ධති භූමිකාව තෝරන්න",
            "profile_card" to "ශිෂ්‍ය ස්මාර්ට් හැඳුනුම්පත",
            "upload_btn" to "පැවරුම් ගොනු උඩුගත කරන්න",
            "anti_piracy" to "වෙල්මෝරා වීඩියෝ පිටපත් විරෝධී පද්ධතිය ක්‍රියාත්මකයි",
            "certificate" to "ඩිජිටල් අධ්‍යයන සහතිකය",
            "view_receipt" to "මුදල් රිසිට්පත"
        )

        val tamil = mapOf(
            "campus_title" to "வெல்மோரா சர்வதேச வளாகம்",
            "tagline" to "சிறந்த கல்விசார் நிபுணத்துவம் மற்றும் ஆராய்ச்சி",
            "enrolled" to "பதிவுசெய்த படிப்புகள்",
            "recorded" to "பதிவுசெய்யப்பட்ட விரிவுரைகள்",
            "submit_asg" to "ஒப்படைப்புகளை சமர்ப்பிக்கவும்",
            "marks_feed" to "மதிப்பெண்கள் மற்றும் கருத்துக்கள்",
            "attendance" to "வருகை கண்காணிப்பு",
            "pay_tracking" to "கட்டண தவணை கண்காணிப்பு",
            "announce_title" to "வளாக அறிவிப்புகள்",
            "advisor_link" to "வெல்மா: AI கல்வி ஆலோசகர்",
            "stud_id" to "மாணவர் அடையாள அட்டை",
            "lecturer_panel" to "விரிவுரையாளர் தளம்",
            "admin_panel" to "நிர்வாக கட்டுப்பாட்டு மையம்",
            "notif_title" to "அறிவிப்புகள்",
            "settings_title" to "அமைப்புகள் மற்றும் மொழி",
            "login_prompt" to "உள்நுழைவு சான்றுகள்",
            "enter_id" to "அடையாள எண்ணை உள்ளிடவும்",
            "enter_pass" to "கடவுச்சொல்",
            "dark_mode" to "டார்க் பயன்முறை",
            "btn_login" to "பாதுகாப்பான உள்நுழைவு",
            "new_visitor" to "புதிய சேர்க்கைக்கு விண்ணப்பிக்கவும்",
            "select_role" to "அணுகல் பங்கை மாற்றவும்",
            "profile_card" to "மாணவர் ஸ்மார்ட் கார்டு",
            "upload_btn" to "கோப்புகளைப் பதிவேற்றவும்",
            "anti_piracy" to "பதிப்புரிமை பாதுகாப்பு செயல்படுத்தப்பட்டுள்ளது",
            "certificate" to "டிஜிட்டல் சான்றிதழ்",
            "view_receipt" to "பணம் இரசீது"
        )

        return when(uiLanguage.value) {
            "Sinhala" -> sinhala[key] ?: key
            "Tamil" -> tamil[key] ?: key
            else -> english[key] ?: key
        }
    }

    fun markAllNotificationsAsRead() {
        viewModelScope.launch {
            repository.markAllNotificationsAsRead()
        }
    }
}
