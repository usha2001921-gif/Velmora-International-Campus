package com.example.data

import android.content.Context
import androidx.room.*
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

// ==========================================
// ROOM ENTITIES
// ==========================================

@Entity(tableName = "users")
data class User(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: String,          // e.g. "VIC-2026-1024" or "LEC-501" or "ADMIN-1"
    val name: String,
    val email: String,
    val role: String,            // "STUDENT", "LECTURER", "ADMIN"
    val department: String,      // "School of Computing", "School of Business", "School of Engineering"
    val joinedDate: String,
    val isApproved: Boolean = true,
    val attendancePercentage: Int = 92,
    val paymentTotalDue: Double = 350000.0,
    val paymentPaidAmount: Double = 120000.0,
    val paymentInstallmentsPaid: Int = 1
)

@Entity(tableName = "courses")
data class Course(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val code: String,            // e.g. "CS-301"
    val title: String,
    val lecturerId: String,
    val lecturerName: String,
    val department: String,
    val description: String,
    val recordedVideos: String,  // Formatted as: "Title 1|URL 1,Title 2|URL 2"
    val studyMaterials: String,  // Formatted as: "Title 1|Type 1,Title 2|Type 2"
    val schedule: String,         // "Mondays 9 AM - 12 PM"
    val zoomLink: String          // Simulated Zoom link
)

@Entity(tableName = "assignments")
data class Assignment(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val courseCode: String,
    val title: String,
    val description: String,
    val deadline: String,
    val points: Int
)

@Entity(tableName = "submissions")
data class Submission(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val assignmentId: Int,
    val courseCode: String,
    val studentId: String,
    val studentName: String,
    val fileName: String,
    val fileType: String,        // "PDF", "DOCX", "ZIP"
    val timestamp: Long,
    val marks: Int = -1,         // -1 indicates Ungraded
    val feedback: String = ""
)

@Entity(tableName = "announcements")
data class Announcement(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val authorName: String,
    val role: String,
    val title: String,
    val body: String,
    val time: String
)

@Entity(tableName = "forum_messages")
data class ForumMessage(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val courseCode: String,      // "GENERAL" or courseCode e.g. "CS-301"
    val senderName: String,
    val senderRole: String,
    val text: String,
    val timestamp: Long
)

@Entity(tableName = "attendance_logs")
data class AttendanceLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val studentId: String,
    val courseCode: String,
    val date: String,
    val status: String           // "PRESENT", "ABSENT"
)

@Entity(tableName = "notifications")
data class NotificationDetail(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val body: String,
    val time: String,
    val isRead: Boolean = false
)

// ==========================================
// DATABASE DAOs
// ==========================================

@Dao
interface LmsDao {
    // --- Users ---
    @Query("SELECT * FROM users WHERE userId = :userId LIMIT 1")
    suspend fun getUserByUserId(userId: String): User?

    @Query("SELECT * FROM users WHERE role = 'STUDENT'")
    fun getAllStudentsFlow(): Flow<List<User>>

    @Query("SELECT * FROM users WHERE role = 'LECTURER'")
    fun getAllLecturersFlow(): Flow<List<User>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: User)

    @Update
    suspend fun updateUser(user: User)

    @Query("DELETE FROM users WHERE id = :id")
    suspend fun deleteUser(id: Int)

    // --- Courses ---
    @Query("SELECT * FROM courses")
    fun getAllCoursesFlow(): Flow<List<Course>>

    @Query("SELECT * FROM courses WHERE code = :code LIMIT 1")
    suspend fun getCourseByCode(code: String): Course?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCourse(course: Course)

    @Query("DELETE FROM courses WHERE id = :id")
    suspend fun deleteCourse(id: Int)

    // --- Assignments ---
    @Query("SELECT * FROM assignments")
    fun getAllAssignmentsFlow(): Flow<List<Assignment>>

    @Query("SELECT * FROM assignments WHERE courseCode = :courseCode")
    fun getAssignmentsForCourseFlow(courseCode: String): Flow<List<Assignment>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAssignment(assignment: Assignment)

    // --- Submissions ---
    @Query("SELECT * FROM submissions")
    fun getAllSubmissionsFlow(): Flow<List<Submission>>

    @Query("SELECT * FROM submissions WHERE studentId = :studentId")
    fun getSubmissionsByStudentFlow(studentId: String): Flow<List<Submission>>

    @Query("SELECT * FROM submissions WHERE assignmentId = :assignmentId")
    fun getSubmissionsForAssignmentFlow(assignmentId: Int): Flow<List<Submission>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubmission(submission: Submission)

    @Update
    suspend fun updateSubmission(submission: Submission)

    // --- Announcements ---
    @Query("SELECT * FROM announcements ORDER BY id DESC")
    fun getAllAnnouncementsFlow(): Flow<List<Announcement>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAnnouncement(announcement: Announcement)

    // --- Forum Messages ---
    @Query("SELECT * FROM forum_messages WHERE courseCode = :courseCode ORDER BY timestamp ASC")
    fun getForumMessagesFlow(courseCode: String): Flow<List<ForumMessage>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertForumMessage(msg: ForumMessage)

    // --- Attendance ---
    @Query("SELECT * FROM attendance_logs WHERE studentId = :studentId")
    fun getAttendanceLogsForStudentFlow(studentId: String): Flow<List<AttendanceLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttendanceLog(log: AttendanceLog)

    // --- Notifications ---
    @Query("SELECT * FROM notifications ORDER BY id DESC")
    fun getAllNotificationsFlow(): Flow<List<NotificationDetail>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notif: NotificationDetail)

    @Query("UPDATE notifications SET isRead = 1")
    suspend fun markAllNotificationsAsRead()
}

// ==========================================
// DATABASE HOLDER
// ==========================================

@Database(
    entities = [
        User::class,
        Course::class,
        Assignment::class,
        Submission::class,
        Announcement::class,
        ForumMessage::class,
        AttendanceLog::class,
        NotificationDetail::class
    ],
    version = 1,
    exportSchema = false
)
abstract class LmsDatabase : RoomDatabase() {
    abstract fun lmsDao(): LmsDao

    companion object {
        @Volatile
        private var INSTANCE: LmsDatabase? = null

        fun getDatabase(context: Context): LmsDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    LmsDatabase::class.java,
                    "velmora_lms_db"
                )
                .addCallback(DatabaseInitializerCallback())
                .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class DatabaseInitializerCallback : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            // Pre-seed some campus and educational data inside background coroutine
            CoroutineScope(Dispatchers.IO).launch {
                val dao = INSTANCE?.lmsDao() ?: return@launch

                // ---------------------------------------------
                // Preseed Users (Students, Lecturers, Admins)
                // ---------------------------------------------
                // Default Admin
                dao.insertUser(
                    User(
                        userId = "VIC-ADMIN-01",
                        name = "Dr. Shivantha Senanayake",
                        email = "shivantha.s@velmora.edu",
                        role = "ADMIN",
                        department = "Administration Division",
                        joinedDate = "2024-01-15"
                    )
                )

                // Default Lecturers
                dao.insertUser(
                    User(
                        userId = "VIC-LEC-05",
                        name = "Prof. Dilhani Perera",
                        email = "dilhani.p@velmora.edu",
                        role = "LECTURER",
                        department = "School of Computing",
                        joinedDate = "2024-06-20"
                    )
                )
                dao.insertUser(
                    User(
                        userId = "VIC-LEC-08",
                        name = "Dr. Romesh Jayasinghe",
                        email = "romesh.j@velmora.edu",
                        role = "LECTURER",
                        department = "School of Business",
                        joinedDate = "2025-02-10"
                    )
                )

                // Default Students
                dao.insertUser(
                    User(
                        userId = "VIC-2026-0001",
                        name = "Chaminda Rajapakse",
                        email = "chaminda@student.velmora.edu",
                        role = "STUDENT",
                        department = "School of Computing",
                        joinedDate = "2026-01-10",
                        attendancePercentage = 95,
                        paymentTotalDue = 350000.0,
                        paymentPaidAmount = 250000.0,
                        paymentInstallmentsPaid = 2
                    )
                )
                dao.insertUser(
                    User(
                        userId = "VIC-2026-0002",
                        name = "Ananya Fernando",
                        email = "ananya@student.velmora.edu",
                        role = "STUDENT",
                        department = "School of Business",
                        joinedDate = "2026-01-12",
                        attendancePercentage = 88,
                        paymentTotalDue = 300000.0,
                        paymentPaidAmount = 100000.0,
                        paymentInstallmentsPaid = 1
                    )
                )

                // ---------------------------------------------
                // Preseed Courses
                // ---------------------------------------------
                dao.insertCourse(
                    Course(
                        code = "SEC-301",
                        title = "Software Engineering Principles",
                        lecturerId = "VIC-LEC-05",
                        lecturerName = "Prof. Dilhani Perera",
                        department = "School of Computing",
                        description = "An in-depth study of robust software architectural patterns, development life cycles, specifications, and modern Kotlin styling techniques in industrial projects.",
                        recordedVideos = "Session 1: Introduction to Kotlin Standards|1.1,Session 2: Architecture of Jetpack Compose|1.2,Session 3: Room Database Persistence Flow|1.3,Session 4: Secure Data Streams & Flow State|1.4",
                        studyMaterials = "Course Syllabus.pdf|PDF,Kotlin Quick Guide.pdf|PDF,Material Design 3 Rules.pdf|PDF,Clean Architecture Slides.zip|ZIP",
                        schedule = "Monday: 9:00 AM - 12:00 PM (L6 Hall)",
                        zoomLink = "https://zoom.us/j/9052210velmora"
                    )
                )

                dao.insertCourse(
                    Course(
                        code = "MGT-201",
                        title = "Global Strategic Management",
                        lecturerId = "VIC-LEC-08",
                        lecturerName = "Dr. Romesh Jayasinghe",
                        department = "School of Business",
                        description = "Critically examines the fundamentals of managing international operations, strategic planning, resource allocation, and market positioning within emerging Asian economies.",
                        recordedVideos = "Week 1: Foundations of Corporate Strategy|2.1,Week 2: Macro-environmental Diagnosis tools|2.2,Week 3: Mergers & Global Alliances|2.3",
                        studyMaterials = "Strategy Frameworks Syllabus.pdf|PDF,Business Case Studies.docx|DOCX,Quarterly Analytical Model.xlsx|XLS",
                        schedule = "Wednesday: 1:30 PM - 4:30 PM (MBA Room)",
                        zoomLink = "https://zoom.us/j/9082210velmora"
                    )
                )

                // ---------------------------------------------
                // Preseed Assignments
                // ---------------------------------------------
                dao.insertAssignment(
                    Assignment(
                        courseCode = "SEC-301",
                        title = "Architecture Plan & UML",
                        description = "Submit a complete architecture blueprint. Define the schema of local databases and describe repository flows. Provide full UML diagrams.",
                        deadline = "2026-06-15 23:59",
                        points = 100
                    )
                )
                dao.insertAssignment(
                    Assignment(
                        courseCode = "SEC-301",
                        title = "Jetpack Compose Final Layout",
                        description = "Design a highly responsive, high-fidelity user component layout utilizing modern Material 3 cards, ripples, custom dynamic canvas, and list adapters.",
                        deadline = "2026-06-28 23:59",
                        points = 50
                    )
                )
                dao.insertAssignment(
                    Assignment(
                        courseCode = "MGT-201",
                        title = "SWOT Strategy Analysis",
                        description = "Choose an international tech enterprise, conduct a detailed multi-campus macro-analysis, and formulate a 5-year business development recommendation report.",
                        deadline = "2026-06-12 18:00",
                        points = 100
                    )
                )

                // ---------------------------------------------
                // Preseed Announcements
                // ---------------------------------------------
                dao.insertAnnouncement(
                    Announcement(
                        authorName = "Administrative Office",
                        role = "ADMIN",
                        title = "Mid-Year Graduation and Certificate Ceremony",
                        body = "We are pleased to announce the Velmora Mid-Year Convocation will take place on July 10, 2026, at the BMICH Hall, Colombo. Students with all completed modules and clear installment histories will automatically receive their digital tokens and access printable certificates this week.",
                        time = "2026-05-20"
                    )
                )
                dao.insertAnnouncement(
                    Announcement(
                        authorName = "Prof. Dilhani Perera",
                        role = "LECTURER",
                        title = "Special Live Guest Lecture: Google Technologies in Enterprise",
                        body = "Dear SE students, we have scheduled an interactive live session with a technical lead from Google on Android ecosystem architectures. Join via our course Zoom link on Monday at 10 AM.",
                        time = "2026-05-22"
                    )
                )

                // ---------------------------------------------
                // Preseed Notifications
                // ---------------------------------------------
                dao.insertNotification(
                    NotificationDetail(
                        title = "Assignment Deadline Alert",
                        body = "The deadline for SEC-301: Architecture Plan is in 3 days. Please double check that you have uploaded your proposal in PDF/ZIP formats.",
                        time = "3 hours ago"
                    )
                )
                dao.insertNotification(
                    NotificationDetail(
                        title = "Fees Due Notice",
                        body = "Your Term 2 Installment of 120,000 LKR is pending approval. Swipe to pay securely on the Payment Panel.",
                        time = "1 day ago"
                    )
                )

                // ---------------------------------------------
                // Preseed Forum chats
                // ---------------------------------------------
                dao.insertForumMessage(
                    ForumMessage(
                        courseCode = "GENERAL",
                        senderName = "Ananya Fernando",
                        senderRole = "STUDENT",
                        text = "Hello everyone! Welcome to the Velmora International Student Lounge.",
                        timestamp = System.currentTimeMillis() - 7200000
                    )
                )
                dao.insertForumMessage(
                    ForumMessage(
                        courseCode = "GENERAL",
                        senderName = "Dr. Romesh Jayasinghe",
                        senderRole = "LECTURER",
                        text = "Welcome students. Feel free to raise any global questions or campus scheduling inquiries right here.",
                        timestamp = System.currentTimeMillis() - 3600000
                    )
                )
            }
        }
    }
}
