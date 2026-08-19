package com.example

import com.example.data.model.*
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SchoolSystemUnitTest {

    @Test
    fun testFeeInvoiceCalculation() {
        val invoice = FeeInvoiceEntity(
            id = "inv_test_1",
            invoiceNo = "CHL-2026-001",
            studentId = "s1",
            studentName = "Zubair Khan",
            rollNo = "10-01",
            classGrade = "Grade 10",
            section = "A",
            monthYear = "August 2026",
            dueDate = "2026-08-15",
            tuitionFee = 4500.0,
            transportFee = 3000.0,
            examFee = 1000.0,
            labFee = 500.0,
            admissionFee = 0.0,
            discount = 500.0,
            fine = 0.0,
            paidAmount = 5000.0,
            status = "PARTIAL"
        )

        // Total Net = 4500 + 3000 + 1000 + 500 - 500 = 8500
        assertEquals(8500.0, invoice.totalAmount, 0.001)
        // Remaining = 8500 - 5000 = 3500
        assertEquals(3500.0, invoice.remainingAmount, 0.001)
    }

    @Test
    fun testSalaryCalculation() {
        val salary = SalaryRecordEntity(
            id = "sal_test_1",
            payslipNo = "PS-1001",
            teacherId = "t1",
            teacherName = "Prof. Tariq Mehmood",
            designation = "Senior Lecturer",
            monthYear = "August 2026",
            basicPay = 65000.0,
            medicalAllowance = 5000.0,
            transportAllowance = 4000.0,
            houseRentAllowance = 10000.0,
            taxDeduction = 3500.0,
            leaveDeduction = 1500.0,
            netSalary = 79000.0,
            status = "PAID"
        )

        val computedNet = (salary.basicPay + salary.medicalAllowance + salary.transportAllowance + salary.houseRentAllowance) - (salary.taxDeduction + salary.leaveDeduction)
        assertEquals(79000.0, computedNet, 0.001)
        assertEquals(salary.netSalary, computedNet, 0.001)
    }

    @Test
    fun testGradingCriteria() {
        val settings = SchoolSettingsEntity(
            gradeAPlusThreshold = 90,
            gradeAThreshold = 80,
            gradeBThreshold = 70,
            gradeCThreshold = 60,
            gradeDThreshold = 50
        )

        fun calculateGrade(percentage: Double): String {
            return when {
                percentage >= settings.gradeAPlusThreshold -> "A+"
                percentage >= settings.gradeAThreshold -> "A"
                percentage >= settings.gradeBThreshold -> "B"
                percentage >= settings.gradeCThreshold -> "C"
                percentage >= settings.gradeDThreshold -> "D"
                else -> "FAIL"
            }
        }

        assertEquals("A+", calculateGrade(94.5))
        assertEquals("A", calculateGrade(82.0))
        assertEquals("B", calculateGrade(74.0))
        assertEquals("C", calculateGrade(63.5))
        assertEquals("D", calculateGrade(52.0))
        assertEquals("FAIL", calculateGrade(44.0))
    }

    @Test
    fun testBackupJsonSerialization() {
        val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
        val adapter = moshi.adapter(SchoolBackupData::class.java)

        val backupData = SchoolBackupData(
            exportDate = "2026-08-18",
            version = 1,
            settings = SchoolSettingsEntity(),
            students = listOf(
                StudentEntity(
                    id = "s1",
                    admissionNo = "ADM-2026-01",
                    rollNo = "10-01",
                    name = "Zubair Khan",
                    gender = "Male",
                    bloodGroup = "A+",
                    classGrade = "Grade 10",
                    section = "A",
                    fatherName = "Akram Khan",
                    motherName = "Shagufta",
                    guardianPhone = "+92 300 1112233",
                    emergencyContact = "+92 300 9998877",
                    address = "Street 4, Sector G-9",
                    admissionDate = "2024-03-15"
                )
            ),
            teachers = emptyList(),
            classes = emptyList(),
            subjects = emptyList(),
            attendance = emptyList(),
            fees = emptyList(),
            examTerms = emptyList(),
            examMarks = emptyList(),
            timetable = emptyList(),
            books = emptyList(),
            borrowRecords = emptyList(),
            transportRoutes = emptyList(),
            notices = emptyList(),
            events = emptyList(),
            expenses = emptyList(),
            salaries = emptyList()
        )

        val json = adapter.toJson(backupData)
        assertTrue(json.contains("Zubair Khan"))
        assertTrue(json.contains("IB NE Khaldoon S/I Chander K Rajputan"))

        val restored = adapter.fromJson(json)
        assertEquals("Zubair Khan", restored?.students?.firstOrNull()?.name)
    }
}
