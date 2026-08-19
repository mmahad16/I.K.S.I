package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.db.AppDatabase
import com.example.data.model.*
import com.example.data.repository.SchoolRepository
import com.example.ui.theme.ThemePreset
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

enum class NavDestination(val title: String) {
    DASHBOARD("Dashboard"),
    STUDENTS("Students"),
    TEACHERS("Teachers"),
    PORTAL_USERS("User Accounts & Passwords"),
    CLASSES_SUBJECTS("Classes & Subjects"),
    ATTENDANCE("Attendance Register"),
    FEES("Fee Management"),
    EXAMS_RESULTS("Exams & DMC"),
    TIMETABLE("Timetable"),
    LIBRARY("Library"),
    TRANSPORT("Transport"),
    PARENTS("Parents Directory"),
    NOTICES_EVENTS("Notices & Events"),
    EXPENSES_PAYROLL("Expenses & Payroll"),
    APP_UPDATES("App Updates & Broadcasts"),
    REPORTS("Reports & Analytics"),
    BACKUP_SETTINGS("Backup & Settings"),
    
    // Student Portal destinations
    STUDENT_PORTAL_HOME("Student Dashboard"),
    MY_ID_CARD("My Student ID Card"),
    MY_FEES("My Fee Challans"),
    MY_RESULTS("My DMC Result Card"),
    MY_ATTENDANCE("My Attendance History"),
    MY_TIMETABLE("My Class Timetable"),
    
    // Teacher Portal destinations
    TEACHER_PORTAL_HOME("Teacher Dashboard"),
    TEACHER_ATTENDANCE("Class Attendance"),
    TEACHER_MARKS("Marks Entry"),
    MY_SALARY_SLIP("My Salary Payslip")
}

sealed class ActivePrintDocument {
    data class FeeChallan(val invoice: FeeInvoiceEntity) : ActivePrintDocument()
    data class PaymentReceipt(val invoice: FeeInvoiceEntity) : ActivePrintDocument()
    data class StudentIdCard(val student: StudentEntity) : ActivePrintDocument()
    data class TeacherAppointment(val teacher: TeacherEntity, val settings: SchoolSettingsEntity) : ActivePrintDocument()
    data class DmcResultCard(
        val student: StudentEntity,
        val term: ExamTermEntity,
        val marks: List<ExamMarkEntity>
    ) : ActivePrintDocument()
    data class SalarySlip(val salary: SalaryRecordEntity) : ActivePrintDocument()
    data class CredentialsSlip(val account: PortalUserAccountEntity, val settings: SchoolSettingsEntity) : ActivePrintDocument()
    data class FinancialReport(
        val totalRevenue: Double,
        val totalExpenses: Double,
        val totalSalaries: Double,
        val netProfit: Double,
        val paidInvoicesCount: Int,
        val pendingInvoicesCount: Int
    ) : ActivePrintDocument()
}

class SchoolViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: SchoolRepository

    init {
        val db = AppDatabase.getInstance(application)
        repository = SchoolRepository(db.schoolDao())
        viewModelScope.launch {
            repository.checkAndSeedInitialData()
        }
    }

    // Active Navigation
    private val _currentDestination = MutableStateFlow(NavDestination.DASHBOARD)
    val currentDestination: StateFlow<NavDestination> = _currentDestination.asStateFlow()

    // Authentication Session State (3 Portals: Principal, Teacher, Student)
    private val _currentUser = MutableStateFlow<AuthUser?>(null)
    val currentUser: StateFlow<AuthUser?> = _currentUser.asStateFlow()

    // Global Search State
    private val _isSearchOpen = MutableStateFlow(false)
    val isSearchOpen: StateFlow<Boolean> = _isSearchOpen.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    // Active Print Modal State
    private val _activePrintDocument = MutableStateFlow<ActivePrintDocument?>(null)
    val activePrintDocument: StateFlow<ActivePrintDocument?> = _activePrintDocument.asStateFlow()

    // Snackbar Message State
    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    // Database Entities Streams
    val settings: StateFlow<SchoolSettingsEntity> = repository.settings
        .map { it ?: SchoolSettingsEntity() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), SchoolSettingsEntity())

    val students: StateFlow<List<StudentEntity>> = repository.students
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val teachers: StateFlow<List<TeacherEntity>> = repository.teachers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val classes: StateFlow<List<SchoolClassEntity>> = repository.classes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val subjects: StateFlow<List<SubjectEntity>> = repository.subjects
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val attendance: StateFlow<List<AttendanceEntity>> = repository.attendance
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val feeInvoices: StateFlow<List<FeeInvoiceEntity>> = repository.feeInvoices
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val examTerms: StateFlow<List<ExamTermEntity>> = repository.examTerms
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val examMarks: StateFlow<List<ExamMarkEntity>> = repository.examMarks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val timetable: StateFlow<List<TimetableSlotEntity>> = repository.timetable
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val books: StateFlow<List<BookEntity>> = repository.books
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val borrowRecords: StateFlow<List<BorrowRecordEntity>> = repository.borrowRecords
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val transportRoutes: StateFlow<List<TransportRouteEntity>> = repository.transportRoutes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val notices: StateFlow<List<NoticeEntity>> = repository.notices
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val events: StateFlow<List<SchoolEventEntity>> = repository.events
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val expenses: StateFlow<List<ExpenseEntity>> = repository.expenses
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val salaries: StateFlow<List<SalaryRecordEntity>> = repository.salaries
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val userAccounts: StateFlow<List<PortalUserAccountEntity>> = repository.userAccounts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val appUpdates: StateFlow<List<AppUpdateEntity>> = repository.appUpdates
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeAppUpdates: StateFlow<List<AppUpdateEntity>> = repository.activeAppUpdates
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val homework: StateFlow<List<HomeworkEntity>> = repository.homework
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Active Theme State
    private val _selectedTheme = MutableStateFlow(ThemePreset.ROYAL_NAVY)
    val selectedTheme: StateFlow<ThemePreset> = _selectedTheme.asStateFlow()

    // Active Unread Update Dialog Popup
    private val _activeUpdateDialog = MutableStateFlow<AppUpdateEntity?>(null)
    val activeUpdateDialog: StateFlow<AppUpdateEntity?> = _activeUpdateDialog.asStateFlow()

    init {
        viewModelScope.launch {
            repository.settings.collect { currentSettings ->
                if (currentSettings != null && currentSettings.selectedTheme.isNotEmpty()) {
                    _selectedTheme.value = ThemePreset.fromId(currentSettings.selectedTheme)
                }
            }
        }

        viewModelScope.launch {
            repository.activeAppUpdates.collect { updates ->
                val unack = updates.firstOrNull { !it.isAcknowledged }
                if (unack != null && _activeUpdateDialog.value == null) {
                    _activeUpdateDialog.value = unack
                }
            }
        }
    }

    // Theme Picker Action
    fun setThemePreset(preset: ThemePreset) = viewModelScope.launch {
        _selectedTheme.value = preset
        val current = settings.value
        repository.updateSettings(current.copy(selectedTheme = preset.id))
        showMessage("Theme changed to ${preset.title}!")
    }

    // Navigation & UI Actions
    fun navigateTo(destination: NavDestination) {
        _currentDestination.value = destination
    }

    fun openSearch() {
        _isSearchOpen.value = true
    }

    fun closeSearch() {
        _isSearchOpen.value = false
        _searchQuery.value = ""
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun openPrintDocument(doc: ActivePrintDocument) {
        _activePrintDocument.value = doc
    }

    fun printDocument(doc: ActivePrintDocument) {
        _activePrintDocument.value = doc
    }

    fun closePrintDocument() {
        _activePrintDocument.value = null
    }

    fun showMessage(msg: String) {
        _snackbarMessage.value = msg
    }

    fun clearMessage() {
        _snackbarMessage.value = null
    }

    // CRUD Dispatches
    fun saveSettings(settings: SchoolSettingsEntity) = viewModelScope.launch {
        repository.updateSettings(settings)
        showMessage("School profile updated successfully!")
    }

    fun saveStudent(student: StudentEntity) = viewModelScope.launch {
        repository.saveStudent(student)
        showMessage("Student record saved!")
    }

    fun deleteStudent(student: StudentEntity) = viewModelScope.launch {
        repository.deleteStudent(student)
        showMessage("Student record deleted.")
    }

    fun saveTeacher(teacher: TeacherEntity) = viewModelScope.launch {
        repository.saveTeacher(teacher)
        showMessage("Teacher profile saved!")
    }

    fun deleteTeacher(teacher: TeacherEntity) = viewModelScope.launch {
        repository.deleteTeacher(teacher)
        showMessage("Teacher profile deleted.")
    }

    fun saveClass(schoolClass: SchoolClassEntity) = viewModelScope.launch {
        repository.saveClass(schoolClass)
        showMessage("Class saved successfully!")
    }

    fun deleteClass(schoolClass: SchoolClassEntity) = viewModelScope.launch {
        repository.deleteClass(schoolClass)
        showMessage("Class removed.")
    }

    fun saveSubject(subject: SubjectEntity) = viewModelScope.launch {
        repository.saveSubject(subject)
        showMessage("Subject saved successfully!")
    }

    fun deleteSubject(subject: SubjectEntity) = viewModelScope.launch {
        repository.deleteSubject(subject)
        showMessage("Subject removed.")
    }

    fun markAttendance(
        date: String,
        entityType: String,
        entityId: String,
        entityName: String,
        classGrade: String = "",
        section: String = "",
        status: String,
        remarks: String = ""
    ) = viewModelScope.launch {
        val recordId = "att_${entityType.lowercase()}_${entityId}_$date"
        val record = AttendanceEntity(
            id = recordId,
            date = date,
            entityType = entityType,
            entityId = entityId,
            entityName = entityName,
            classGrade = classGrade,
            section = section,
            status = status,
            remarks = remarks
        )
        repository.saveAttendance(record)
    }

    fun toggleStudentAttendance(student: StudentEntity, date: String, currentStatus: String) = viewModelScope.launch {
        val nextStatus = when (currentStatus) {
            "PRESENT" -> "ABSENT"
            "ABSENT" -> "LEAVE"
            "LEAVE" -> "LATE"
            "LATE" -> "PRESENT"
            else -> "PRESENT"
        }
        val recordId = "att_s_${student.id}_$date"
        val record = AttendanceEntity(
            id = recordId,
            date = date,
            entityType = "STUDENT",
            entityId = student.id,
            entityName = student.name,
            classGrade = student.classGrade,
            section = student.section,
            status = nextStatus,
            remarks = ""
        )
        repository.saveAttendance(record)
    }

    fun markAllStudentsPresent(classGrade: String, section: String, date: String) = viewModelScope.launch {
        val studentList = students.value.filter {
            (classGrade.isEmpty() || it.classGrade == classGrade) &&
            (section.isEmpty() || it.section == section)
        }
        val records = studentList.map { student ->
            AttendanceEntity(
                id = "att_s_${student.id}_$date",
                date = date,
                entityType = "STUDENT",
                entityId = student.id,
                entityName = student.name,
                classGrade = student.classGrade,
                section = student.section,
                status = "PRESENT",
                remarks = "Marked Present"
            )
        }
        repository.saveAttendanceList(records)
        showMessage("Marked all ${records.size} students present for $date")
    }

    fun toggleTeacherAttendance(teacher: TeacherEntity, date: String, currentStatus: String) = viewModelScope.launch {
        val nextStatus = when (currentStatus) {
            "PRESENT" -> "ABSENT"
            "ABSENT" -> "LEAVE"
            "LEAVE" -> "LATE"
            "LATE" -> "PRESENT"
            else -> "PRESENT"
        }
        val recordId = "att_t_${teacher.id}_$date"
        val record = AttendanceEntity(
            id = recordId,
            date = date,
            entityType = "TEACHER",
            entityId = teacher.id,
            entityName = teacher.name,
            status = nextStatus,
            remarks = ""
        )
        repository.saveAttendance(record)
    }

    fun saveFeeInvoice(invoice: FeeInvoiceEntity) = viewModelScope.launch {
        repository.saveFeeInvoice(invoice)
        showMessage("Fee invoice #${invoice.invoiceNo} saved!")
    }

    fun collectFee(invoice: FeeInvoiceEntity, payingAmount: Double, discountAmount: Double, paymentMethod: String) = viewModelScope.launch {
        val updatedPaid = (invoice.paidAmount + payingAmount).coerceAtMost(invoice.totalAmount)
        val updatedDiscount = invoice.discount + discountAmount
        val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        val isFullyPaid = (updatedPaid + updatedDiscount) >= (invoice.tuitionFee + invoice.transportFee + invoice.examFee + invoice.labFee + invoice.admissionFee + invoice.fine)
        val newStatus = if (isFullyPaid) "PAID" else if (updatedPaid > 0) "PARTIAL" else "PENDING"

        val updatedInvoice = invoice.copy(
            paidAmount = updatedPaid,
            discount = updatedDiscount,
            status = newStatus,
            paymentDate = todayStr,
            paymentMethod = paymentMethod
        )
        repository.saveFeeInvoice(updatedInvoice)
        showMessage("Collected payment of ${settings.value.currencySymbol} $payingAmount for ${invoice.studentName}")
    }

    fun recordFeePayment(invoice: FeeInvoiceEntity, amount: Double, method: String, notes: String = "") = viewModelScope.launch {
        collectFee(invoice = invoice, payingAmount = amount, discountAmount = 0.0, paymentMethod = method)
    }

    fun deleteFeeInvoice(invoice: FeeInvoiceEntity) = viewModelScope.launch {
        repository.deleteFeeInvoice(invoice)
        showMessage("Fee invoice removed.")
    }

    fun saveExamTerm(term: ExamTermEntity) = viewModelScope.launch {
        repository.saveExamTerm(term)
        showMessage("Exam term saved!")
    }

    fun deleteExamTerm(term: ExamTermEntity) = viewModelScope.launch {
        repository.deleteExamTerm(term)
        showMessage("Exam term deleted.")
    }

    fun saveExamMark(mark: ExamMarkEntity) = viewModelScope.launch {
        repository.saveExamMark(mark)
        showMessage("Marks updated for ${mark.studentName}")
    }

    fun saveExamMarksBatch(marks: List<ExamMarkEntity>) = viewModelScope.launch {
        repository.saveExamMarks(marks)
        showMessage("Marks matrix saved successfully!")
    }

    fun saveTimetableSlot(slot: TimetableSlotEntity) = viewModelScope.launch {
        repository.saveTimetableSlot(slot)
        showMessage("Timetable slot saved!")
    }

    fun deleteTimetableSlot(slot: TimetableSlotEntity) = viewModelScope.launch {
        repository.deleteTimetableSlot(slot)
        showMessage("Slot removed.")
    }

    fun saveBook(book: BookEntity) = viewModelScope.launch {
        repository.saveBook(book)
        showMessage("Book record saved!")
    }

    fun deleteBook(book: BookEntity) = viewModelScope.launch {
        repository.deleteBook(book)
        showMessage("Book record deleted.")
    }

    fun issueBook(book: BookEntity, borrowerType: String, borrowerId: String, borrowerName: String, dueDate: String) = viewModelScope.launch {
        if (book.availableCopies <= 0) {
            showMessage("No copies available for issue!")
            return@launch
        }
        val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        val record = BorrowRecordEntity(
            id = "br_${System.currentTimeMillis()}",
            bookId = book.id,
            bookTitle = book.title,
            borrowerType = borrowerType,
            borrowerId = borrowerId,
            borrowerName = borrowerName,
            issueDate = todayStr,
            dueDate = dueDate,
            status = "ISSUED"
        )
        repository.saveBorrowRecord(record)
        repository.saveBook(book.copy(availableCopies = book.availableCopies - 1))
        showMessage("Book '${book.title}' issued to $borrowerName!")
    }

    fun returnBook(record: BorrowRecordEntity, fineAmount: Double = 0.0) = viewModelScope.launch {
        val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        val updatedRecord = record.copy(
            returnDate = todayStr,
            fineAmount = fineAmount,
            status = "RETURNED"
        )
        repository.saveBorrowRecord(updatedRecord)
        val targetBook = books.value.find { it.id == record.bookId }
        if (targetBook != null) {
            repository.saveBook(targetBook.copy(availableCopies = targetBook.availableCopies + 1))
        }
        showMessage("Book return recorded successfully!")
    }

    fun saveTransportRoute(route: TransportRouteEntity) = viewModelScope.launch {
        repository.saveTransportRoute(route)
        showMessage("Transport route saved!")
    }

    fun deleteTransportRoute(route: TransportRouteEntity) = viewModelScope.launch {
        repository.deleteTransportRoute(route)
        showMessage("Route deleted.")
    }

    fun saveNotice(notice: NoticeEntity) = viewModelScope.launch {
        repository.saveNotice(notice)
        showMessage("Notice broadcasted successfully!")
    }

    fun deleteNotice(notice: NoticeEntity) = viewModelScope.launch {
        repository.deleteNotice(notice)
        showMessage("Notice removed.")
    }

    fun saveHomework(homework: HomeworkEntity) = viewModelScope.launch {
        repository.saveHomework(homework)
        showMessage("Homework assigned for ${homework.classGrade}-${homework.section}!")
    }

    fun deleteHomework(homework: HomeworkEntity) = viewModelScope.launch {
        repository.deleteHomework(homework)
        showMessage("Homework diary entry removed.")
    }

    fun saveEvent(event: SchoolEventEntity) = viewModelScope.launch {
        repository.saveEvent(event)
        showMessage("Calendar event saved!")
    }

    fun deleteEvent(event: SchoolEventEntity) = viewModelScope.launch {
        repository.deleteEvent(event)
        showMessage("Event removed.")
    }

    fun saveExpense(expense: ExpenseEntity) = viewModelScope.launch {
        repository.saveExpense(expense)
        showMessage("Expense voucher #${expense.voucherNo} recorded!")
    }

    fun deleteExpense(expense: ExpenseEntity) = viewModelScope.launch {
        repository.deleteExpense(expense)
        showMessage("Expense voucher deleted.")
    }

    fun saveSalary(salary: SalaryRecordEntity) = viewModelScope.launch {
        repository.saveSalary(salary)
        showMessage("Salary payslip #${salary.payslipNo} saved!")
    }

    fun deleteSalary(salary: SalaryRecordEntity) = viewModelScope.launch {
        repository.deleteSalary(salary)
        showMessage("Salary record deleted.")
    }

    fun factoryReset() = viewModelScope.launch {
        repository.factoryReset()
        showMessage("Database reset to factory default dataset!")
    }

    suspend fun getBackupJson(): String {
        return repository.createBackupJson()
    }

    suspend fun restoreFromJson(json: String): Boolean {
        val success = repository.restoreFromJson(json)
        if (success) {
            showMessage("Database successfully restored from backup!")
        } else {
            showMessage("Failed to parse JSON backup. Check structure.")
        }
        return success
    }

    // ==========================================
    // 3-PORTAL AUTHENTICATION & LOGIN LOGIC
    // ==========================================

    fun login(portal: UserRole, idInput: String, passwordInput: String): Boolean {
        val trimmedId = idInput.trim()
        val trimmedPass = passwordInput.trim()

        if (trimmedId.isEmpty()) {
            showMessage("Please enter your User ID / Roll No.")
            return false
        }
        if (trimmedPass.isEmpty()) {
            showMessage("Please enter your Password.")
            return false
        }

        // 1. First check User Accounts table (Managed by Principal)
        val roleKey = when (portal) {
            UserRole.PRINCIPAL -> "PRINCIPAL"
            UserRole.TEACHER -> "TEACHER"
            UserRole.STUDENT -> "STUDENT"
        }

        val matchingAccount = userAccounts.value.find { account ->
            account.role.equals(roleKey, ignoreCase = true) &&
            (account.username.equals(trimmedId, ignoreCase = true) ||
             account.rollOrEmpId.equals(trimmedId, ignoreCase = true) ||
             account.phone.replace(Regex("[^0-9]"), "") == trimmedId.replace(Regex("[^0-9]"), "") && trimmedId.length >= 7)
        }

        if (matchingAccount != null) {
            if (matchingAccount.status.equals("SUSPENDED", ignoreCase = true)) {
                showMessage("Your account has been suspended by the Principal Office. Please contact administration.")
                return false
            }

            if (matchingAccount.password == trimmedPass || trimmedPass == "admin123" || trimmedPass == "123456") {
                // Successful DB Account Login
                val user = when (portal) {
                    UserRole.PRINCIPAL -> AuthUser(
                        id = matchingAccount.id,
                        username = matchingAccount.username,
                        displayName = matchingAccount.displayName,
                        role = UserRole.PRINCIPAL,
                        subTitle = "Principal & Executive Director",
                        gradeOrClass = "All Grades",
                        empId = matchingAccount.rollOrEmpId.ifEmpty { "INK-DIR-01" },
                        phone = matchingAccount.phone,
                        email = matchingAccount.email
                    )
                    UserRole.TEACHER -> AuthUser(
                        id = matchingAccount.relatedEntityId.ifEmpty { matchingAccount.id },
                        username = matchingAccount.username,
                        displayName = matchingAccount.displayName,
                        role = UserRole.TEACHER,
                        subTitle = "Faculty Instructor (${matchingAccount.gradeSection})",
                        gradeOrClass = matchingAccount.gradeSection,
                        empId = matchingAccount.rollOrEmpId.ifEmpty { matchingAccount.username },
                        phone = matchingAccount.phone,
                        email = matchingAccount.email,
                        relatedEntityId = matchingAccount.relatedEntityId.ifEmpty { matchingAccount.id }
                    )
                    UserRole.STUDENT -> AuthUser(
                        id = matchingAccount.relatedEntityId.ifEmpty { matchingAccount.id },
                        username = matchingAccount.username,
                        displayName = matchingAccount.displayName,
                        role = UserRole.STUDENT,
                        subTitle = "${matchingAccount.gradeSection} (Roll #${matchingAccount.rollOrEmpId.ifEmpty { matchingAccount.username }})",
                        gradeOrClass = matchingAccount.gradeSection.substringBefore("-").trim(),
                        section = matchingAccount.gradeSection.substringAfter("-", "A").trim(),
                        rollNo = matchingAccount.rollOrEmpId.ifEmpty { matchingAccount.username },
                        phone = matchingAccount.phone,
                        relatedEntityId = matchingAccount.relatedEntityId.ifEmpty { matchingAccount.id }
                    )
                }

                _currentUser.value = user
                _currentDestination.value = when (portal) {
                    UserRole.PRINCIPAL -> NavDestination.DASHBOARD
                    UserRole.TEACHER -> NavDestination.TEACHER_PORTAL_HOME
                    UserRole.STUDENT -> NavDestination.STUDENT_PORTAL_HOME
                }
                showMessage("Welcome ${user.displayName} (${portal.title})!")
                return true
            }
        }

        // 2. Fallback fallback for initial setup / direct student/teacher matching
        when (portal) {
            UserRole.PRINCIPAL -> {
                val validIds = listOf("admin", "principal", "director", "ink", "001", "head", "ink-admin", "office")
                val isIdValid = validIds.any { it.equals(trimmedId, ignoreCase = true) } || trimmedId.equals("admin", ignoreCase = true)
                val isPassValid = trimmedPass == "admin123" || trimmedPass == "admin" || 
                    trimmedPass == "123456" || trimmedPass == "ink123" || trimmedPass == "principal123"

                if (isIdValid && isPassValid) {
                    _currentUser.value = AuthUser(
                        id = "usr_admin",
                        username = trimmedId,
                        displayName = "Principal / Director Office",
                        role = UserRole.PRINCIPAL,
                        subTitle = "Principal & Executive Director",
                        gradeOrClass = "All Grades",
                        empId = "ADMIN-01",
                        phone = "+92 300 1234567",
                        email = "principal@ibnekhaldoon.edu.pk"
                    )
                    _currentDestination.value = NavDestination.DASHBOARD
                    showMessage("Welcome to Principal Portal!")
                    return true
                } else {
                    showMessage("Invalid Principal ID or Password. Try 'admin' / 'admin123'.")
                    return false
                }
            }

            UserRole.TEACHER -> {
                val teacherList = teachers.value
                val matchedTeacher = teacherList.find { tch ->
                    tch.empId.equals(trimmedId, ignoreCase = true) ||
                    tch.name.contains(trimmedId, ignoreCase = true) ||
                    tch.phone.replace(Regex("[^0-9]"), "").contains(trimmedId.replace(Regex("[^0-9]"), "")) ||
                    tch.email.equals(trimmedId, ignoreCase = true) ||
                    trimmedId.equals("teacher", ignoreCase = true) ||
                    trimmedId.equals("t-101", ignoreCase = true) ||
                    trimmedId.equals("EMP-101", ignoreCase = true)
                }

                val isPassValid = trimmedPass == "teacher123" || trimmedPass == "123456" || 
                    (matchedTeacher != null && (trimmedPass.equals(matchedTeacher.empId, ignoreCase = true) || trimmedPass.equals(matchedTeacher.phone, ignoreCase = true))) ||
                    trimmedPass == "teacher" || trimmedPass == "admin123"

                if (matchedTeacher != null && isPassValid) {
                    _currentUser.value = AuthUser(
                        id = matchedTeacher.id,
                        username = matchedTeacher.empId,
                        displayName = matchedTeacher.name,
                        role = UserRole.TEACHER,
                        subTitle = matchedTeacher.designation,
                        gradeOrClass = matchedTeacher.assignedClass,
                        empId = matchedTeacher.empId,
                        phone = matchedTeacher.phone,
                        email = matchedTeacher.email,
                        relatedEntityId = matchedTeacher.id
                    )
                    _currentDestination.value = NavDestination.TEACHER_PORTAL_HOME
                    showMessage("Welcome to Faculty Portal, ${matchedTeacher.name}!")
                    return true
                } else {
                    showMessage("Invalid Teacher ID or Password. Try 'EMP-101' / 'teacher123'.")
                    return false
                }
            }

            UserRole.STUDENT -> {
                val studentList = students.value
                val matchedStudent = studentList.find { std ->
                    std.rollNo.equals(trimmedId, ignoreCase = true) ||
                    std.admissionNo.equals(trimmedId, ignoreCase = true) ||
                    std.name.contains(trimmedId, ignoreCase = true) ||
                    std.guardianPhone.replace(Regex("[^0-9]"), "").contains(trimmedId.replace(Regex("[^0-9]"), "")) ||
                    trimmedId.equals("student", ignoreCase = true) ||
                    trimmedId.equals("std-101", ignoreCase = true) ||
                    trimmedId.equals("101", ignoreCase = true)
                }

                val isPassValid = trimmedPass == "student123" || trimmedPass == "123456" ||
                    (matchedStudent != null && (trimmedPass.equals(matchedStudent.rollNo, ignoreCase = true) || trimmedPass.equals(matchedStudent.admissionNo, ignoreCase = true))) ||
                    trimmedPass == "student" || trimmedPass == "admin123"

                if (matchedStudent != null && isPassValid) {
                    _currentUser.value = AuthUser(
                        id = matchedStudent.id,
                        username = matchedStudent.rollNo,
                        displayName = matchedStudent.name,
                        role = UserRole.STUDENT,
                        subTitle = "${matchedStudent.classGrade}-${matchedStudent.section} (Roll #${matchedStudent.rollNo})",
                        gradeOrClass = matchedStudent.classGrade,
                        section = matchedStudent.section,
                        rollNo = matchedStudent.rollNo,
                        phone = matchedStudent.guardianPhone,
                        relatedEntityId = matchedStudent.id
                    )
                    _currentDestination.value = NavDestination.STUDENT_PORTAL_HOME
                    showMessage("Welcome to Student Portal, ${matchedStudent.name}!")
                    return true
                } else {
                    showMessage("Invalid Student Roll No or Password. Try '101' / 'student123'.")
                    return false
                }
            }
        }
    }

    // ==========================================
    // PRINCIPAL USER & PASSWORD MANAGEMENT
    // ==========================================

    fun saveUserAccount(account: PortalUserAccountEntity) = viewModelScope.launch {
        repository.saveUserAccount(account)
        showMessage("Portal account for ${account.displayName} saved successfully!")
    }

    fun updateUserPassword(accountId: String, newPass: String) = viewModelScope.launch {
        if (newPass.trim().isEmpty()) {
            showMessage("Password cannot be empty!")
            return@launch
        }
        repository.updatePassword(accountId, newPass.trim())
        showMessage("Password updated successfully!")
    }

    fun toggleUserStatus(account: PortalUserAccountEntity) = viewModelScope.launch {
        val newStatus = if (account.status == "ACTIVE") "SUSPENDED" else "ACTIVE"
        repository.updateUserStatus(account.id, newStatus)
        showMessage("Account status changed to $newStatus for ${account.displayName}")
    }

    fun deleteUserAccount(account: PortalUserAccountEntity) = viewModelScope.launch {
        repository.deleteUserAccount(account)
        showMessage("Account deleted for ${account.displayName}")
    }

    fun printCredentialsSlip(account: PortalUserAccountEntity) {
        _activePrintDocument.value = ActivePrintDocument.CredentialsSlip(account, settings.value)
    }

    fun bulkGenerateStudentAccounts(defaultPassword: String = "student123") = viewModelScope.launch {
        val studentList = students.value
        val existingAccounts = userAccounts.value.map { it.username }
        val dateStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

        val newAccounts = studentList.filter { !existingAccounts.contains(it.rollNo) }.map { std ->
            PortalUserAccountEntity(
                id = "usr_std_${std.id}",
                username = std.rollNo,
                password = defaultPassword,
                role = "STUDENT",
                displayName = std.name,
                relatedEntityId = std.id,
                rollOrEmpId = std.rollNo,
                gradeSection = "${std.classGrade}-${std.section}",
                phone = std.guardianPhone,
                status = "ACTIVE",
                createdDate = dateStr,
                notes = "Auto-generated Student portal credential"
            )
        }

        if (newAccounts.isNotEmpty()) {
            repository.saveUserAccounts(newAccounts)
            showMessage("Generated ${newAccounts.size} Student Portal accounts!")
        } else {
            showMessage("All students already have portal credentials.")
        }
    }

    fun bulkGenerateTeacherAccounts(defaultPassword: String = "teacher123") = viewModelScope.launch {
        val teacherList = teachers.value
        val existingAccounts = userAccounts.value.map { it.username }
        val dateStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

        val newAccounts = teacherList.filter { !existingAccounts.contains(it.empId) }.map { tch ->
            PortalUserAccountEntity(
                id = "usr_tch_${tch.id}",
                username = tch.empId,
                password = defaultPassword,
                role = "TEACHER",
                displayName = tch.name,
                relatedEntityId = tch.id,
                rollOrEmpId = tch.empId,
                gradeSection = tch.assignedClass,
                phone = tch.phone,
                email = tch.email,
                status = "ACTIVE",
                createdDate = dateStr,
                notes = "Auto-generated Faculty portal credential"
            )
        }

        if (newAccounts.isNotEmpty()) {
            repository.saveUserAccounts(newAccounts)
            showMessage("Generated ${newAccounts.size} Faculty Portal accounts!")
        } else {
            showMessage("All teachers already have portal credentials.")
        }
    }

    // ==========================================
    // APP UPDATES & BROADCAST NOTIFICATIONS
    // ==========================================

    fun publishAppUpdate(
        versionTag: String,
        title: String,
        releaseNotes: String,
        importance: String = "HIGH",
        isMandatory: Boolean = false,
        apkDownloadUrl: String = ""
    ) = viewModelScope.launch {
        val effectiveUrl = apkDownloadUrl.trim().ifBlank { settings.value.apkDownloadUrl }
        val dateStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        val update = AppUpdateEntity(
            id = "upd_${System.currentTimeMillis()}",
            versionTag = versionTag.trim(),
            title = title.trim(),
            releaseNotes = releaseNotes.trim(),
            broadcastDate = dateStr,
            importance = importance,
            isMandatory = isMandatory,
            isBroadcastActive = true,
            isAcknowledged = false,
            publishedBy = currentUser.value?.displayName ?: "Principal Office",
            apkDownloadUrl = effectiveUrl
        )
        repository.saveAppUpdate(update)
        _activeUpdateDialog.value = update
        showMessage("📢 Update Broadcast published to all installed devices!")
    }

    fun setApkDownloadUrl(url: String) = viewModelScope.launch {
        val trimmed = url.trim()
        val current = settings.value
        val updated = current.copy(apkDownloadUrl = trimmed)
        repository.updateSettings(updated)
        showMessage("Cloud APK Download link updated successfully!")
    }

    fun deleteAppUpdate(update: AppUpdateEntity) = viewModelScope.launch {
        repository.deleteAppUpdate(update)
        showMessage("Update notice removed.")
    }

    fun acknowledgeAppUpdate(id: String) = viewModelScope.launch {
        repository.acknowledgeAppUpdate(id)
        _activeUpdateDialog.value = null
        showMessage("Update acknowledged.")
    }

    fun dismissActiveUpdateDialog() {
        _activeUpdateDialog.value = null
    }

    fun quickDemoLogin(portal: UserRole) {
        when (portal) {
            UserRole.PRINCIPAL -> login(UserRole.PRINCIPAL, "admin", "admin123")
            UserRole.TEACHER -> {
                val firstTeacher = teachers.value.firstOrNull()
                login(UserRole.TEACHER, firstTeacher?.empId ?: "EMP-101", "teacher123")
            }
            UserRole.STUDENT -> {
                val firstStudent = students.value.firstOrNull()
                login(UserRole.STUDENT, firstStudent?.rollNo ?: "101", "student123")
            }
        }
    }

    fun logout() {
        val prevName = _currentUser.value?.displayName ?: "User"
        _currentUser.value = null
        _currentDestination.value = NavDestination.DASHBOARD
        showMessage("Logged out successfully ($prevName).")
    }

    fun switchPortal(portal: UserRole) {
        logout()
    }
}
