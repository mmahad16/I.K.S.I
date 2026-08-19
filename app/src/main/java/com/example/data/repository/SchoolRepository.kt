package com.example.data.repository

import com.example.data.db.InitialData
import com.example.data.db.SchoolDao
import com.example.data.model.*
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.*

class SchoolRepository(private val dao: SchoolDao) {

    private val moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    private val backupAdapter = moshi.adapter(SchoolBackupData::class.java).indent("  ")

    val settings: Flow<SchoolSettingsEntity?> = dao.getSettings()
    val students: Flow<List<StudentEntity>> = dao.getAllStudents()
    val teachers: Flow<List<TeacherEntity>> = dao.getAllTeachers()
    val classes: Flow<List<SchoolClassEntity>> = dao.getAllClasses()
    val subjects: Flow<List<SubjectEntity>> = dao.getAllSubjects()
    val attendance: Flow<List<AttendanceEntity>> = dao.getAllAttendance()
    val feeInvoices: Flow<List<FeeInvoiceEntity>> = dao.getAllFeeInvoices()
    val examTerms: Flow<List<ExamTermEntity>> = dao.getAllExamTerms()
    val examMarks: Flow<List<ExamMarkEntity>> = dao.getAllExamMarks()
    val timetable: Flow<List<TimetableSlotEntity>> = dao.getAllTimetableSlots()
    val books: Flow<List<BookEntity>> = dao.getAllBooks()
    val borrowRecords: Flow<List<BorrowRecordEntity>> = dao.getAllBorrowRecords()
    val transportRoutes: Flow<List<TransportRouteEntity>> = dao.getAllTransportRoutes()
    val notices: Flow<List<NoticeEntity>> = dao.getAllNotices()
    val events: Flow<List<SchoolEventEntity>> = dao.getAllEvents()
    val expenses: Flow<List<ExpenseEntity>> = dao.getAllExpenses()
    val salaries: Flow<List<SalaryRecordEntity>> = dao.getAllSalaries()
    val userAccounts: Flow<List<PortalUserAccountEntity>> = dao.getAllUserAccounts()
    val appUpdates: Flow<List<AppUpdateEntity>> = dao.getAllAppUpdates()
    val activeAppUpdates: Flow<List<AppUpdateEntity>> = dao.getActiveAppUpdates()
    val homework: Flow<List<HomeworkEntity>> = dao.getAllHomework()

    suspend fun checkAndSeedInitialData() = withContext(Dispatchers.IO) {
        val currentSettings = dao.getSettings().firstOrNull()
        if (currentSettings == null) {
            populateDefaultData()
        }
    }

    suspend fun populateDefaultData() = withContext(Dispatchers.IO) {
        dao.updateSettings(InitialData.defaultSettings)
        dao.insertClasses(InitialData.classes)
        dao.insertTeachers(InitialData.teachers)
        dao.insertSubjects(InitialData.subjects)
        dao.insertStudents(InitialData.students)
        dao.insertFeeInvoices(InitialData.feeInvoices)
        dao.insertExamTerms(InitialData.examTerms)
        dao.insertExamMarks(InitialData.examMarks)
        dao.insertTimetableSlots(InitialData.timetable)
        dao.insertBooks(InitialData.books)
        dao.insertBorrowRecords(InitialData.borrowRecords)
        dao.insertTransportRoutes(InitialData.transportRoutes)
        dao.insertNotices(InitialData.notices)
        dao.insertEvents(InitialData.events)
        dao.insertExpenses(InitialData.expenses)
        dao.insertSalaries(InitialData.salaries)
        dao.insertAttendanceList(InitialData.todayAttendance)
        dao.insertUserAccounts(InitialData.userAccounts)
        dao.insertAppUpdates(InitialData.appUpdates)
        dao.insertHomeworkList(InitialData.homeworkEntries)
    }

    suspend fun factoryReset() = withContext(Dispatchers.IO) {
        dao.clearStudents()
        dao.clearTeachers()
        dao.clearClasses()
        dao.clearSubjects()
        dao.clearAttendance()
        dao.clearFeeInvoices()
        dao.clearExamTerms()
        dao.clearExamMarks()
        dao.clearTimetable()
        dao.clearBooks()
        dao.clearBorrowRecords()
        dao.clearTransportRoutes()
        dao.clearNotices()
        dao.clearEvents()
        dao.clearExpenses()
        dao.clearSalaries()
        dao.clearUserAccounts()
        dao.clearAppUpdates()
        dao.clearHomework()
        populateDefaultData()
    }

    // --- JSON Backup and Restore ---
    suspend fun createBackupJson(): String = withContext(Dispatchers.IO) {
        val currentSettings = dao.getSettings().firstOrNull() ?: InitialData.defaultSettings
        val currentStudents = dao.getAllStudents().firstOrNull() ?: emptyList()
        val currentTeachers = dao.getAllTeachers().firstOrNull() ?: emptyList()
        val currentClasses = dao.getAllClasses().firstOrNull() ?: emptyList()
        val currentSubjects = dao.getAllSubjects().firstOrNull() ?: emptyList()
        val currentAttendance = dao.getAllAttendance().firstOrNull() ?: emptyList()
        val currentFees = dao.getAllFeeInvoices().firstOrNull() ?: emptyList()
        val currentTerms = dao.getAllExamTerms().firstOrNull() ?: emptyList()
        val currentMarks = dao.getAllExamMarks().firstOrNull() ?: emptyList()
        val currentTimetable = dao.getAllTimetableSlots().firstOrNull() ?: emptyList()
        val currentBooks = dao.getAllBooks().firstOrNull() ?: emptyList()
        val currentBorrow = dao.getAllBorrowRecords().firstOrNull() ?: emptyList()
        val currentTransport = dao.getAllTransportRoutes().firstOrNull() ?: emptyList()
        val currentNotices = dao.getAllNotices().firstOrNull() ?: emptyList()
        val currentEvents = dao.getAllEvents().firstOrNull() ?: emptyList()
        val currentExpenses = dao.getAllExpenses().firstOrNull() ?: emptyList()
        val currentSalaries = dao.getAllSalaries().firstOrNull() ?: emptyList()

        val dateStr = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())

        val backupData = SchoolBackupData(
            exportDate = dateStr,
            version = 1,
            settings = currentSettings,
            students = currentStudents,
            teachers = currentTeachers,
            classes = currentClasses,
            subjects = currentSubjects,
            attendance = currentAttendance,
            fees = currentFees,
            examTerms = currentTerms,
            examMarks = currentMarks,
            timetable = currentTimetable,
            books = currentBooks,
            borrowRecords = currentBorrow,
            transportRoutes = currentTransport,
            notices = currentNotices,
            events = currentEvents,
            expenses = currentExpenses,
            salaries = currentSalaries
        )

        backupAdapter.toJson(backupData)
    }

    suspend fun restoreFromJson(json: String): Boolean = withContext(Dispatchers.IO) {
        try {
            val backupData = backupAdapter.fromJson(json) ?: return@withContext false

            dao.clearStudents()
            dao.clearTeachers()
            dao.clearClasses()
            dao.clearSubjects()
            dao.clearAttendance()
            dao.clearFeeInvoices()
            dao.clearExamTerms()
            dao.clearExamMarks()
            dao.clearTimetable()
            dao.clearBooks()
            dao.clearBorrowRecords()
            dao.clearTransportRoutes()
            dao.clearNotices()
            dao.clearEvents()
            dao.clearExpenses()
            dao.clearSalaries()

            dao.updateSettings(backupData.settings)
            dao.insertClasses(backupData.classes)
            dao.insertTeachers(backupData.teachers)
            dao.insertSubjects(backupData.subjects)
            dao.insertStudents(backupData.students)
            dao.insertFeeInvoices(backupData.fees)
            dao.insertExamTerms(backupData.examTerms)
            dao.insertExamMarks(backupData.examMarks)
            dao.insertTimetableSlots(backupData.timetable)
            dao.insertBooks(backupData.books)
            dao.insertBorrowRecords(backupData.borrowRecords)
            dao.insertTransportRoutes(backupData.transportRoutes)
            dao.insertNotices(backupData.notices)
            dao.insertEvents(backupData.events)
            dao.insertExpenses(backupData.expenses)
            dao.insertSalaries(backupData.salaries)
            dao.insertAttendanceList(backupData.attendance)

            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    // --- Entity CRUD Operations ---
    suspend fun updateSettings(settings: SchoolSettingsEntity) = dao.updateSettings(settings)

    suspend fun saveStudent(student: StudentEntity) = dao.insertStudent(student)
    suspend fun deleteStudent(student: StudentEntity) = dao.deleteStudent(student)

    suspend fun saveTeacher(teacher: TeacherEntity) = dao.insertTeacher(teacher)
    suspend fun deleteTeacher(teacher: TeacherEntity) = dao.deleteTeacher(teacher)

    suspend fun saveClass(schoolClass: SchoolClassEntity) = dao.insertClass(schoolClass)
    suspend fun deleteClass(schoolClass: SchoolClassEntity) = dao.deleteClass(schoolClass)

    suspend fun saveSubject(subject: SubjectEntity) = dao.insertSubject(subject)
    suspend fun deleteSubject(subject: SubjectEntity) = dao.deleteSubject(subject)

    suspend fun saveAttendance(record: AttendanceEntity) = dao.insertAttendance(record)
    suspend fun saveAttendanceList(records: List<AttendanceEntity>) = dao.insertAttendanceList(records)

    suspend fun saveFeeInvoice(invoice: FeeInvoiceEntity) = dao.insertFeeInvoice(invoice)
    suspend fun deleteFeeInvoice(invoice: FeeInvoiceEntity) = dao.deleteFeeInvoice(invoice)

    suspend fun saveExamTerm(term: ExamTermEntity) = dao.insertExamTerm(term)
    suspend fun deleteExamTerm(term: ExamTermEntity) = dao.deleteExamTerm(term)

    suspend fun saveExamMark(mark: ExamMarkEntity) = dao.insertExamMark(mark)
    suspend fun saveExamMarks(marks: List<ExamMarkEntity>) = dao.insertExamMarks(marks)
    suspend fun deleteExamMark(mark: ExamMarkEntity) = dao.deleteExamMark(mark)

    suspend fun saveTimetableSlot(slot: TimetableSlotEntity) = dao.insertTimetableSlot(slot)
    suspend fun deleteTimetableSlot(slot: TimetableSlotEntity) = dao.deleteTimetableSlot(slot)

    suspend fun saveBook(book: BookEntity) = dao.insertBook(book)
    suspend fun deleteBook(book: BookEntity) = dao.deleteBook(book)

    suspend fun saveBorrowRecord(record: BorrowRecordEntity) = dao.insertBorrowRecord(record)

    suspend fun saveTransportRoute(route: TransportRouteEntity) = dao.insertTransportRoute(route)
    suspend fun deleteTransportRoute(route: TransportRouteEntity) = dao.deleteTransportRoute(route)

    suspend fun saveNotice(notice: NoticeEntity) = dao.insertNotice(notice)
    suspend fun deleteNotice(notice: NoticeEntity) = dao.deleteNotice(notice)

    suspend fun saveEvent(event: SchoolEventEntity) = dao.insertEvent(event)
    suspend fun deleteEvent(event: SchoolEventEntity) = dao.deleteEvent(event)

    suspend fun saveExpense(expense: ExpenseEntity) = dao.insertExpense(expense)
    suspend fun deleteExpense(expense: ExpenseEntity) = dao.deleteExpense(expense)

    suspend fun saveSalary(salary: SalaryRecordEntity) = dao.insertSalary(salary)
    suspend fun deleteSalary(salary: SalaryRecordEntity) = dao.deleteSalary(salary)

    // --- Portal User Accounts Operations ---
    suspend fun getUserAccountByUsername(username: String) = dao.getUserAccountByUsername(username)
    suspend fun saveUserAccount(account: PortalUserAccountEntity) = dao.insertUserAccount(account)
    suspend fun saveUserAccounts(accounts: List<PortalUserAccountEntity>) = dao.insertUserAccounts(accounts)
    suspend fun deleteUserAccount(account: PortalUserAccountEntity) = dao.deleteUserAccount(account)
    suspend fun deleteUserAccountById(id: String) = dao.deleteUserAccountById(id)
    suspend fun updatePassword(id: String, newPass: String) = dao.updatePassword(id, newPass)
    suspend fun updateUserStatus(id: String, status: String) = dao.updateUserStatus(id, status)

    // --- App Updates Operations ---
    suspend fun saveAppUpdate(update: AppUpdateEntity) = dao.insertAppUpdate(update)
    suspend fun deleteAppUpdate(update: AppUpdateEntity) = dao.deleteAppUpdate(update)
    suspend fun acknowledgeAppUpdate(id: String) = dao.acknowledgeAppUpdate(id)

    // --- Homework Operations ---
    suspend fun saveHomework(homework: HomeworkEntity) = dao.insertHomework(homework)
    suspend fun deleteHomework(homework: HomeworkEntity) = dao.deleteHomework(homework)
    suspend fun deleteHomeworkById(id: String) = dao.deleteHomeworkById(id)
}
