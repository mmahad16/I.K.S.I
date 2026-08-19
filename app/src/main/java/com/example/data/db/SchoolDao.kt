package com.example.data.db

import androidx.room.*
import com.example.data.model.*
import kotlinx.coroutines.flow.Flow

@Dao
interface SchoolDao {

    // --- Settings ---
    @Query("SELECT * FROM school_settings WHERE id = 'SETTINGS_PRIMARY' LIMIT 1")
    fun getSettings(): Flow<SchoolSettingsEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun updateSettings(settings: SchoolSettingsEntity)

    // --- Students ---
    @Query("SELECT * FROM students ORDER BY classGrade ASC, rollNo ASC")
    fun getAllStudents(): Flow<List<StudentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStudent(student: StudentEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStudents(students: List<StudentEntity>)

    @Delete
    suspend fun deleteStudent(student: StudentEntity)

    @Query("DELETE FROM students WHERE id = :id")
    suspend fun deleteStudentById(id: String)

    // --- Teachers ---
    @Query("SELECT * FROM teachers ORDER BY name ASC")
    fun getAllTeachers(): Flow<List<TeacherEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTeacher(teacher: TeacherEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTeachers(teachers: List<TeacherEntity>)

    @Delete
    suspend fun deleteTeacher(teacher: TeacherEntity)

    // --- Classes ---
    @Query("SELECT * FROM classes ORDER BY gradeName ASC, section ASC")
    fun getAllClasses(): Flow<List<SchoolClassEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertClass(schoolClass: SchoolClassEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertClasses(classes: List<SchoolClassEntity>)

    @Delete
    suspend fun deleteClass(schoolClass: SchoolClassEntity)

    // --- Subjects ---
    @Query("SELECT * FROM subjects ORDER BY classGrade ASC, title ASC")
    fun getAllSubjects(): Flow<List<SubjectEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubject(subject: SubjectEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubjects(subjects: List<SubjectEntity>)

    @Delete
    suspend fun deleteSubject(subject: SubjectEntity)

    // --- Attendance ---
    @Query("SELECT * FROM attendance ORDER BY date DESC, entityName ASC")
    fun getAllAttendance(): Flow<List<AttendanceEntity>>

    @Query("SELECT * FROM attendance WHERE date = :date AND entityType = :entityType")
    fun getAttendanceByDateAndType(date: String, entityType: String): Flow<List<AttendanceEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttendance(attendance: AttendanceEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttendanceList(attendanceList: List<AttendanceEntity>)

    // --- Fee Invoices ---
    @Query("SELECT * FROM fee_invoices ORDER BY invoiceNo DESC")
    fun getAllFeeInvoices(): Flow<List<FeeInvoiceEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFeeInvoice(invoice: FeeInvoiceEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFeeInvoices(invoices: List<FeeInvoiceEntity>)

    @Delete
    suspend fun deleteFeeInvoice(invoice: FeeInvoiceEntity)

    // --- Exams & Marks ---
    @Query("SELECT * FROM exam_terms ORDER BY startDate DESC")
    fun getAllExamTerms(): Flow<List<ExamTermEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExamTerm(term: ExamTermEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExamTerms(terms: List<ExamTermEntity>)

    @Delete
    suspend fun deleteExamTerm(term: ExamTermEntity)

    @Query("SELECT * FROM exam_marks WHERE examTermId = :termId")
    fun getMarksByTerm(termId: String): Flow<List<ExamMarkEntity>>

    @Query("SELECT * FROM exam_marks")
    fun getAllExamMarks(): Flow<List<ExamMarkEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExamMark(mark: ExamMarkEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExamMarks(marks: List<ExamMarkEntity>)

    @Delete
    suspend fun deleteExamMark(mark: ExamMarkEntity)

    // --- Timetable ---
    @Query("SELECT * FROM timetable_slots ORDER BY periodNo ASC")
    fun getAllTimetableSlots(): Flow<List<TimetableSlotEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTimetableSlot(slot: TimetableSlotEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTimetableSlots(slots: List<TimetableSlotEntity>)

    @Delete
    suspend fun deleteTimetableSlot(slot: TimetableSlotEntity)

    // --- Books & Library ---
    @Query("SELECT * FROM books ORDER BY title ASC")
    fun getAllBooks(): Flow<List<BookEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBook(book: BookEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBooks(books: List<BookEntity>)

    @Delete
    suspend fun deleteBook(book: BookEntity)

    @Query("SELECT * FROM borrow_records ORDER BY issueDate DESC")
    fun getAllBorrowRecords(): Flow<List<BorrowRecordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBorrowRecord(record: BorrowRecordEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBorrowRecords(records: List<BorrowRecordEntity>)

    // --- Transport ---
    @Query("SELECT * FROM transport_routes ORDER BY routeName ASC")
    fun getAllTransportRoutes(): Flow<List<TransportRouteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransportRoute(route: TransportRouteEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransportRoutes(routes: List<TransportRouteEntity>)

    @Delete
    suspend fun deleteTransportRoute(route: TransportRouteEntity)

    // --- Notices ---
    @Query("SELECT * FROM notices ORDER BY date DESC")
    fun getAllNotices(): Flow<List<NoticeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotice(notice: NoticeEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotices(notices: List<NoticeEntity>)

    @Delete
    suspend fun deleteNotice(notice: NoticeEntity)

    // --- Events ---
    @Query("SELECT * FROM school_events ORDER BY startDate ASC")
    fun getAllEvents(): Flow<List<SchoolEventEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvent(event: SchoolEventEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvents(events: List<SchoolEventEntity>)

    @Delete
    suspend fun deleteEvent(event: SchoolEventEntity)

    // --- Expenses ---
    @Query("SELECT * FROM expenses ORDER BY date DESC")
    fun getAllExpenses(): Flow<List<ExpenseEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExpense(expense: ExpenseEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExpenses(expenses: List<ExpenseEntity>)

    @Delete
    suspend fun deleteExpense(expense: ExpenseEntity)

    // --- Salary Records ---
    @Query("SELECT * FROM salary_records ORDER BY monthYear DESC, teacherName ASC")
    fun getAllSalaries(): Flow<List<SalaryRecordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSalary(salary: SalaryRecordEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSalaries(salaries: List<SalaryRecordEntity>)

    @Delete
    suspend fun deleteSalary(salary: SalaryRecordEntity)

    // --- Portal User Accounts (Principal Control) ---
    @Query("SELECT * FROM portal_user_accounts ORDER BY role ASC, displayName ASC")
    fun getAllUserAccounts(): Flow<List<PortalUserAccountEntity>>

    @Query("SELECT * FROM portal_user_accounts WHERE username = :username LIMIT 1")
    suspend fun getUserAccountByUsername(username: String): PortalUserAccountEntity?

    @Query("SELECT * FROM portal_user_accounts WHERE role = :role ORDER BY displayName ASC")
    fun getUserAccountsByRole(role: String): Flow<List<PortalUserAccountEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUserAccount(account: PortalUserAccountEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUserAccounts(accounts: List<PortalUserAccountEntity>)

    @Delete
    suspend fun deleteUserAccount(account: PortalUserAccountEntity)

    @Query("DELETE FROM portal_user_accounts WHERE id = :id")
    suspend fun deleteUserAccountById(id: String)

    @Query("UPDATE portal_user_accounts SET password = :newPassword WHERE id = :id")
    suspend fun updatePassword(id: String, newPassword: String)

    @Query("UPDATE portal_user_accounts SET status = :status WHERE id = :id")
    suspend fun updateUserStatus(id: String, status: String)

    // --- App Updates & Broadcasts ---
    @Query("SELECT * FROM app_updates ORDER BY broadcastDate DESC")
    fun getAllAppUpdates(): Flow<List<AppUpdateEntity>>

    @Query("SELECT * FROM app_updates WHERE isBroadcastActive = 1 ORDER BY broadcastDate DESC")
    fun getActiveAppUpdates(): Flow<List<AppUpdateEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAppUpdate(update: AppUpdateEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAppUpdates(updates: List<AppUpdateEntity>)

    @Delete
    suspend fun deleteAppUpdate(update: AppUpdateEntity)

    @Query("UPDATE app_updates SET isAcknowledged = 1 WHERE id = :id")
    suspend fun acknowledgeAppUpdate(id: String)

    // --- Database Wipe For Factory Reset & Restore ---
    @Query("DELETE FROM students")
    suspend fun clearStudents()

    @Query("DELETE FROM teachers")
    suspend fun clearTeachers()

    @Query("DELETE FROM classes")
    suspend fun clearClasses()

    @Query("DELETE FROM subjects")
    suspend fun clearSubjects()

    @Query("DELETE FROM attendance")
    suspend fun clearAttendance()

    @Query("DELETE FROM fee_invoices")
    suspend fun clearFeeInvoices()

    @Query("DELETE FROM exam_terms")
    suspend fun clearExamTerms()

    @Query("DELETE FROM exam_marks")
    suspend fun clearExamMarks()

    @Query("DELETE FROM timetable_slots")
    suspend fun clearTimetable()

    @Query("DELETE FROM books")
    suspend fun clearBooks()

    @Query("DELETE FROM borrow_records")
    suspend fun clearBorrowRecords()

    @Query("DELETE FROM transport_routes")
    suspend fun clearTransportRoutes()

    @Query("DELETE FROM notices")
    suspend fun clearNotices()

    @Query("DELETE FROM school_events")
    suspend fun clearEvents()

    @Query("DELETE FROM expenses")
    suspend fun clearExpenses()

    @Query("DELETE FROM salary_records")
    suspend fun clearSalaries()

    @Query("DELETE FROM portal_user_accounts")
    suspend fun clearUserAccounts()

    @Query("DELETE FROM app_updates")
    suspend fun clearAppUpdates()

    // --- Homework Entries ---
    @Query("SELECT * FROM homework_entries ORDER BY assignedDate DESC, dueDate ASC")
    fun getAllHomework(): Flow<List<HomeworkEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHomework(homework: HomeworkEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHomeworkList(list: List<HomeworkEntity>)

    @Delete
    suspend fun deleteHomework(homework: HomeworkEntity)

    @Query("DELETE FROM homework_entries WHERE id = :id")
    suspend fun deleteHomeworkById(id: String)

    @Query("DELETE FROM homework_entries")
    suspend fun clearHomework()
}
