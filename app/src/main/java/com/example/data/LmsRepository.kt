package com.example.data

import kotlinx.coroutines.flow.Flow

class LmsRepository(private val dao: LmsDao) {

    // --- Users ---
    suspend fun getUserByUserId(userId: String): User? {
        return dao.getUserByUserId(userId)
    }

    fun getAllStudentsFlow(): Flow<List<User>> = dao.getAllStudentsFlow()
    fun getAllLecturersFlow(): Flow<List<User>> = dao.getAllLecturersFlow()

    suspend fun insertUser(user: User) {
        dao.insertUser(user)
    }

    suspend fun updateUser(user: User) {
        dao.updateUser(user)
    }

    suspend fun deleteUser(id: Int) {
        dao.deleteUser(id)
    }

    // --- Courses ---
    fun getAllCoursesFlow(): Flow<List<Course>> = dao.getAllCoursesFlow()

    suspend fun getCourseByCode(code: String): Course? {
        return dao.getCourseByCode(code)
    }

    suspend fun insertCourse(course: Course) {
        dao.insertCourse(course)
    }

    suspend fun deleteCourse(id: Int) {
        dao.deleteCourse(id)
    }

    // --- Assignments ---
    fun getAllAssignmentsFlow(): Flow<List<Assignment>> = dao.getAllAssignmentsFlow()
    fun getAssignmentsForCourseFlow(courseCode: String): Flow<List<Assignment>> =
        dao.getAssignmentsForCourseFlow(courseCode)

    suspend fun insertAssignment(assignment: Assignment) {
        dao.insertAssignment(assignment)
    }

    // --- Submissions ---
    fun getAllSubmissionsFlow(): Flow<List<Submission>> = dao.getAllSubmissionsFlow()
    fun getSubmissionsByStudentFlow(studentId: String): Flow<List<Submission>> =
        dao.getSubmissionsByStudentFlow(studentId)
    fun getSubmissionsForAssignmentFlow(assignmentId: Int): Flow<List<Submission>> =
        dao.getSubmissionsForAssignmentFlow(assignmentId)

    suspend fun insertSubmission(submission: Submission) {
        dao.insertSubmission(submission)
    }

    suspend fun updateSubmission(submission: Submission) {
        dao.updateSubmission(submission)
    }

    // --- Announcements ---
    fun getAllAnnouncementsFlow(): Flow<List<Announcement>> = dao.getAllAnnouncementsFlow()

    suspend fun insertAnnouncement(announcement: Announcement) {
        dao.insertAnnouncement(announcement)
    }

    // --- Forum Messages ---
    fun getForumMessagesFlow(courseCode: String): Flow<List<ForumMessage>> =
        dao.getForumMessagesFlow(courseCode)

    suspend fun insertForumMessage(msg: ForumMessage) {
        dao.insertForumMessage(msg)
    }

    // --- Attendance ---
    fun getAttendanceLogsForStudentFlow(studentId: String): Flow<List<AttendanceLog>> =
        dao.getAttendanceLogsForStudentFlow(studentId)

    suspend fun insertAttendanceLog(log: AttendanceLog) {
        dao.insertAttendanceLog(log)
    }

    // --- Notifications ---
    fun getAllNotificationsFlow(): Flow<List<NotificationDetail>> = dao.getAllNotificationsFlow()

    suspend fun insertNotification(notif: NotificationDetail) {
        dao.insertNotification(notif)
    }

    suspend fun markAllNotificationsAsRead() {
        dao.markAllNotificationsAsRead()
    }
}
