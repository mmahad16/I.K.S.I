package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
@Entity(tableName = "students")
data class StudentEntity(
    @PrimaryKey val id: String,
    val admissionNo: String,
    val rollNo: String,
    val name: String,
    val gender: String, // "Male", "Female", "Other"
    val bloodGroup: String, // "A+", "B+", "O+", "AB+", "A-", "B-", "O-", "AB-"
    val classGrade: String, // e.g. "Grade 10", "Grade 9"
    val section: String, // "A", "B", "C"
    val fatherName: String,
    val motherName: String,
    val guardianPhone: String,
    val emergencyContact: String,
    val address: String,
    val admissionDate: String,
    val photoUrl: String = "",
    val status: String = "ACTIVE" // "ACTIVE", "INACTIVE", "ALUMNI"
)

@JsonClass(generateAdapter = true)
@Entity(tableName = "teachers")
data class TeacherEntity(
    @PrimaryKey val id: String,
    val empId: String,
    val name: String,
    val designation: String, // e.g. "Senior Science Teacher", "Head of Dept"
    val qualification: String, // e.g. "M.Sc Mathematics, B.Ed"
    val phone: String,
    val email: String,
    val joiningDate: String,
    val salaryTier: Double,
    val assignedClass: String = "", // e.g. "Grade 10-A"
    val subjectsHandled: String = "", // e.g. "Physics, Math"
    val status: String = "ACTIVE" // "ACTIVE", "ON_LEAVE", "INACTIVE"
)

@JsonClass(generateAdapter = true)
@Entity(tableName = "classes")
data class SchoolClassEntity(
    @PrimaryKey val id: String,
    val gradeName: String, // e.g. "Grade 10"
    val section: String, // "A"
    val roomNo: String,
    val capacity: Int,
    val classTeacherName: String = ""
)

@JsonClass(generateAdapter = true)
@Entity(tableName = "subjects")
data class SubjectEntity(
    @PrimaryKey val id: String,
    val title: String, // "Physics"
    val code: String, // "PHY-101"
    val classGrade: String, // "Grade 10"
    val creditHours: Int,
    val weeklyPeriods: Int,
    val passingMarks: Int,
    val totalMarks: Int,
    val teacherName: String = ""
)

@JsonClass(generateAdapter = true)
@Entity(tableName = "attendance")
data class AttendanceEntity(
    @PrimaryKey val id: String, // e.g. "STUDENT_s1_2026-08-18"
    val date: String, // "YYYY-MM-DD"
    val entityType: String, // "STUDENT", "TEACHER"
    val entityId: String,
    val entityName: String,
    val classGrade: String = "",
    val section: String = "",
    val status: String, // "PRESENT", "ABSENT", "LEAVE", "LATE"
    val remarks: String = ""
)

@JsonClass(generateAdapter = true)
@Entity(tableName = "fee_invoices")
data class FeeInvoiceEntity(
    @PrimaryKey val id: String,
    val invoiceNo: String,
    val studentId: String,
    val studentName: String,
    val rollNo: String,
    val classGrade: String,
    val section: String,
    val monthYear: String, // "August 2026"
    val dueDate: String,
    val tuitionFee: Double,
    val transportFee: Double = 0.0,
    val examFee: Double = 0.0,
    val labFee: Double = 0.0,
    val admissionFee: Double = 0.0,
    val discount: Double = 0.0,
    val fine: Double = 0.0,
    val paidAmount: Double = 0.0,
    val status: String = "PENDING", // "PAID", "PARTIAL", "PENDING"
    val paymentDate: String = "",
    val paymentMethod: String = "" // "Cash", "Online Transfer", "Bank Draft"
) {
    val totalAmount: Double
        get() = (tuitionFee + transportFee + examFee + labFee + admissionFee + fine) - discount

    val remainingAmount: Double
        get() = (totalAmount - paidAmount).coerceAtLeast(0.0)
}

@JsonClass(generateAdapter = true)
@Entity(tableName = "exam_terms")
data class ExamTermEntity(
    @PrimaryKey val id: String,
    val title: String, // "First Term 2026", "Mid Term 2026", "Final Exam 2026"
    val startDate: String,
    val endDate: String,
    val academicYear: String = "2026-2027",
    val status: String = "ACTIVE" // "UPCOMING", "ACTIVE", "COMPLETED"
)

@JsonClass(generateAdapter = true)
@Entity(tableName = "exam_marks")
data class ExamMarkEntity(
    @PrimaryKey val id: String, // "term1_s1_sub1"
    val examTermId: String,
    val studentId: String,
    val studentName: String,
    val rollNo: String,
    val classGrade: String,
    val section: String,
    val subjectTitle: String,
    val subjectCode: String,
    val theoryMarks: Double,
    val practicalMarks: Double,
    val totalMarks: Double, // theory + practical
    val maxMarks: Double = 100.0,
    val grade: String = "A+",
    val remarks: String = "Excellent"
)

@JsonClass(generateAdapter = true)
@Entity(tableName = "timetable_slots")
data class TimetableSlotEntity(
    @PrimaryKey val id: String,
    val classGrade: String,
    val section: String,
    val dayOfWeek: String, // "Monday", "Tuesday", etc.
    val periodNo: Int, // 1 to 8
    val timeSlot: String, // "08:30 - 09:15"
    val subjectTitle: String,
    val teacherName: String,
    val roomNo: String
)

@JsonClass(generateAdapter = true)
@Entity(tableName = "books")
data class BookEntity(
    @PrimaryKey val id: String,
    val title: String,
    val author: String,
    val isbn: String,
    val category: String, // "Science", "Literature", "History", "Reference"
    val totalCopies: Int,
    val availableCopies: Int,
    val rackLocation: String
)

@JsonClass(generateAdapter = true)
@Entity(tableName = "borrow_records")
data class BorrowRecordEntity(
    @PrimaryKey val id: String,
    val bookId: String,
    val bookTitle: String,
    val borrowerType: String, // "STUDENT", "TEACHER"
    val borrowerId: String,
    val borrowerName: String,
    val issueDate: String,
    val dueDate: String,
    val returnDate: String = "",
    val fineAmount: Double = 0.0,
    val status: String = "ISSUED" // "ISSUED", "RETURNED", "OVERDUE"
)

@JsonClass(generateAdapter = true)
@Entity(tableName = "transport_routes")
data class TransportRouteEntity(
    @PrimaryKey val id: String,
    val routeName: String, // "Route 1 - Downtown Express"
    val vehicleNo: String, // "BUS-408"
    val driverName: String,
    val driverPhone: String,
    val monthlyFee: Double,
    val stopList: String, // "Stop A, Stop B, Stop C"
    val totalAssignedStudents: Int = 0
)

@JsonClass(generateAdapter = true)
@Entity(tableName = "notices")
data class NoticeEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val date: String,
    val priority: String, // "NORMAL", "IMPORTANT", "URGENT"
    val audience: String, // "ALL", "STUDENTS", "TEACHERS", "PARENTS"
    val author: String
)

@JsonClass(generateAdapter = true)
@Entity(tableName = "school_events")
data class SchoolEventEntity(
    @PrimaryKey val id: String,
    val title: String,
    val category: String, // "HOLIDAY", "EXAM", "SPORTS", "PTM", "EXHIBITION"
    val startDate: String,
    val endDate: String,
    val description: String
)

@JsonClass(generateAdapter = true)
@Entity(tableName = "expenses")
data class ExpenseEntity(
    @PrimaryKey val id: String,
    val voucherNo: String,
    val category: String, // "UTILITY", "STATIONERY", "MAINTENANCE", "LAB", "EVENT", "OTHER"
    val title: String,
    val amount: Double,
    val date: String,
    val paymentMethod: String, // "Cash", "Bank", "Online"
    val receiptRef: String,
    val notes: String
)

@JsonClass(generateAdapter = true)
@Entity(tableName = "salary_records")
data class SalaryRecordEntity(
    @PrimaryKey val id: String,
    val payslipNo: String,
    val teacherId: String,
    val teacherName: String,
    val designation: String,
    val monthYear: String,
    val basicPay: Double,
    val medicalAllowance: Double,
    val transportAllowance: Double,
    val houseRentAllowance: Double,
    val taxDeduction: Double,
    val leaveDeduction: Double,
    val netSalary: Double,
    val status: String = "PAID", // "PAID", "UNPAID"
    val paymentDate: String = ""
)

@JsonClass(generateAdapter = true)
@Entity(tableName = "school_settings")
data class SchoolSettingsEntity(
    @PrimaryKey val id: String = "SETTINGS_PRIMARY",
    val schoolName: String = "IB NE Khaldoon S/I Chander K Rajputan",
    val tagline: String = "Excellence in Education • Knowledge, Discipline, Integrity",
    val registrationNo: String = "REG-INK-2026-8812",
    val address: String = "Main Campus, Chander K Rajputan",
    val phone: String = "+92 300 1234567",
    val email: String = "info@ibnekhaldoon.edu.pk",
    val currencySymbol: String = "Rs.",
    val academicYear: String = "2026-2027",
    val gradeAPlusThreshold: Int = 90,
    val gradeAThreshold: Int = 80,
    val gradeBThreshold: Int = 70,
    val gradeCThreshold: Int = 60,
    val gradeDThreshold: Int = 50,
    val selectedTheme: String = "ROYAL_NAVY",
    val apkDownloadUrl: String = ""
)

@JsonClass(generateAdapter = true)
@Entity(tableName = "portal_user_accounts")
data class PortalUserAccountEntity(
    @PrimaryKey val id: String,
    val username: String, // e.g. "admin", "EMP-101", "101", or custom username
    val password: String, // Plaintext or hashed password set by Principal
    val role: String, // "PRINCIPAL", "TEACHER", "STUDENT"
    val displayName: String,
    val relatedEntityId: String = "", // Links to Teacher ID or Student ID
    val rollOrEmpId: String = "",
    val gradeSection: String = "",
    val phone: String = "",
    val email: String = "",
    val status: String = "ACTIVE", // "ACTIVE", "SUSPENDED"
    val createdDate: String = "",
    val lastLoginDate: String = "",
    val notes: String = ""
)

@JsonClass(generateAdapter = true)
@Entity(tableName = "app_updates")
data class AppUpdateEntity(
    @PrimaryKey val id: String,
    val versionTag: String, // e.g. "v2.5.0"
    val title: String, // e.g. "Exam DMC & Portal User Accounts Update"
    val releaseNotes: String, // Changelog highlights
    val broadcastDate: String, // "2026-08-18"
    val importance: String = "HIGH", // "NORMAL", "HIGH", "CRITICAL"
    val isMandatory: Boolean = false,
    val isBroadcastActive: Boolean = true,
    val isAcknowledged: Boolean = false,
    val publishedBy: String = "Principal Office",
    val apkDownloadUrl: String = "https://ais-pre-qm2yac2md2k4lvdoqazcpn-570579686430.asia-southeast1.run.app"
)

@JsonClass(generateAdapter = true)
@Entity(tableName = "homework_entries")
data class HomeworkEntity(
    @PrimaryKey val id: String,
    val classGrade: String, // e.g. "Grade 10"
    val section: String, // "A"
    val subjectTitle: String, // "Mathematics"
    val assignedDate: String, // "2026-08-19"
    val dueDate: String, // "2026-08-20"
    val title: String, // "Exercise 4.2 Questions 1 to 5"
    val description: String, // "Solve all quadratic equation word problems on notebook"
    val teacherName: String // "Prof. Muhammad Tariq"
)

@JsonClass(generateAdapter = true)
data class SchoolBackupData(
    val exportDate: String,
    val version: Int = 1,
    val settings: SchoolSettingsEntity,
    val students: List<StudentEntity>,
    val teachers: List<TeacherEntity>,
    val classes: List<SchoolClassEntity>,
    val subjects: List<SubjectEntity>,
    val attendance: List<AttendanceEntity>,
    val fees: List<FeeInvoiceEntity>,
    val examTerms: List<ExamTermEntity>,
    val examMarks: List<ExamMarkEntity>,
    val timetable: List<TimetableSlotEntity>,
    val books: List<BookEntity>,
    val borrowRecords: List<BorrowRecordEntity>,
    val transportRoutes: List<TransportRouteEntity>,
    val notices: List<NoticeEntity>,
    val events: List<SchoolEventEntity>,
    val expenses: List<ExpenseEntity>,
    val salaries: List<SalaryRecordEntity>,
    val userAccounts: List<PortalUserAccountEntity> = emptyList(),
    val appUpdates: List<AppUpdateEntity> = emptyList(),
    val homework: List<HomeworkEntity> = emptyList()
)

enum class UserRole(val title: String, val subtitle: String) {
    PRINCIPAL("Principal Portal", "Full administrative access & management"),
    TEACHER("Teacher Portal", "Class attendance, marks entry & timetable"),
    STUDENT("Student Portal", "Fee challans, DMC results & student ID card")
}

data class AuthUser(
    val id: String,
    val username: String,
    val displayName: String,
    val role: UserRole,
    val subTitle: String = "",
    val gradeOrClass: String = "",
    val section: String = "",
    val rollNo: String = "",
    val empId: String = "",
    val phone: String = "",
    val email: String = "",
    val relatedEntityId: String = ""
)

