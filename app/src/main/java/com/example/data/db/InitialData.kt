package com.example.data.db

import com.example.data.model.*

object InitialData {

    val defaultSettings = SchoolSettingsEntity(
        id = "SETTINGS_PRIMARY",
        schoolName = "IB NE Khaldoon S/I Chander K Rajputan",
        tagline = "Excellence in Education • Knowledge, Discipline, Integrity",
        registrationNo = "REG-INK-2026-8812",
        address = "Main Campus, Chander K Rajputan",
        phone = "+92 300 1234567",
        email = "principal@ibnekhaldoon.edu.pk",
        currencySymbol = "Rs.",
        academicYear = "2026-2027",
        gradeAPlusThreshold = 90,
        gradeAThreshold = 80,
        gradeBThreshold = 70,
        gradeCThreshold = 60,
        gradeDThreshold = 50
    )

    val classes = listOf(
        SchoolClassEntity("cls_1", "Grade 10", "A", "Room 301", 35, "Prof. Ahmed Malik"),
        SchoolClassEntity("cls_2", "Grade 10", "B", "Room 302", 35, "Ms. Fatima Zahra"),
        SchoolClassEntity("cls_3", "Grade 9", "A", "Room 201", 40, "Sir Tariq Mahmood"),
        SchoolClassEntity("cls_4", "Grade 9", "B", "Room 202", 40, "Ms. Ayesha Khan"),
        SchoolClassEntity("cls_5", "Grade 8", "A", "Room 101", 38, "Sir Imran Qureshi"),
        SchoolClassEntity("cls_6", "Grade 7", "A", "Room 102", 36, "Ms. Zainab Bibi"),
        SchoolClassEntity("cls_7", "Grade 6", "A", "Room 103", 35, "Sir Bilal Ashraf")
    )

    val teachers = listOf(
        TeacherEntity("tch_1", "EMP-101", "Prof. Ahmed Malik", "Senior Science Master", "M.Sc Physics, B.Ed", "+92 300 8765431", "ahmed.malik@oxfordmodel.edu.pk", "2020-03-15", 75000.0, "Grade 10-A", "Physics, Mathematics", "ACTIVE"),
        TeacherEntity("tch_2", "EMP-102", "Ms. Fatima Zahra", "Senior Biology Faculty", "M.Phil Zoology", "+92 301 9876542", "fatima.z@oxfordmodel.edu.pk", "2021-08-10", 68000.0, "Grade 10-B", "Biology, General Science", "ACTIVE"),
        TeacherEntity("tch_3", "EMP-103", "Sir Tariq Mahmood", "Head of Chemistry", "M.Sc Chemistry", "+92 302 3456781", "tariq.m@oxfordmodel.edu.pk", "2019-01-20", 82000.0, "Grade 9-A", "Chemistry, Science Lab", "ACTIVE"),
        TeacherEntity("tch_4", "EMP-104", "Ms. Ayesha Khan", "English Language Head", "M.A English Literature", "+92 303 4567892", "ayesha.k@oxfordmodel.edu.pk", "2022-02-01", 62000.0, "Grade 9-B", "English Grammar & Comp", "ACTIVE"),
        TeacherEntity("tch_5", "EMP-105", "Sir Imran Qureshi", "Computer Science Specialist", "MS Computer Science", "+92 304 5678903", "imran.q@oxfordmodel.edu.pk", "2023-05-12", 70000.0, "Grade 8-A", "Computer Studies, ICT", "ACTIVE"),
        TeacherEntity("tch_6", "EMP-106", "Ms. Zainab Bibi", "Urdu & Islamic Studies", "M.A Urdu, M.A Islamiat", "+92 305 6789014", "zainab.b@oxfordmodel.edu.pk", "2021-11-18", 58000.0, "Grade 7-A", "Urdu Literature, Islamiat", "ACTIVE"),
        TeacherEntity("tch_7", "EMP-107", "Sir Bilal Ashraf", "Pakistan Studies & History", "M.A History, B.Ed", "+92 306 7890125", "bilal.a@oxfordmodel.edu.pk", "2024-01-05", 55000.0, "Grade 6-A", "Pakistan Studies, Geography", "ACTIVE")
    )

    val subjects = listOf(
        SubjectEntity("sub_1", "Physics", "PHY-101", "Grade 10", 4, 6, 33, 100, "Prof. Ahmed Malik"),
        SubjectEntity("sub_2", "Chemistry", "CHE-101", "Grade 10", 4, 6, 33, 100, "Sir Tariq Mahmood"),
        SubjectEntity("sub_3", "Biology", "BIO-101", "Grade 10", 4, 5, 33, 100, "Ms. Fatima Zahra"),
        SubjectEntity("sub_4", "Mathematics", "MTH-101", "Grade 10", 4, 6, 33, 100, "Prof. Ahmed Malik"),
        SubjectEntity("sub_5", "English Comp", "ENG-101", "Grade 10", 3, 5, 33, 100, "Ms. Ayesha Khan"),
        SubjectEntity("sub_6", "Computer Studies", "CS-101", "Grade 9", 4, 5, 33, 100, "Sir Imran Qureshi"),
        SubjectEntity("sub_7", "Urdu Compulsory", "URD-101", "Grade 9", 3, 5, 33, 100, "Ms. Zainab Bibi"),
        SubjectEntity("sub_8", "Pakistan Studies", "PST-101", "Grade 9", 2, 3, 17, 50, "Sir Bilal Ashraf"),
        SubjectEntity("sub_9", "General Science", "GSC-101", "Grade 8", 3, 5, 33, 100, "Ms. Fatima Zahra"),
        SubjectEntity("sub_10", "Islamiat Compulsory", "ISL-101", "Grade 8", 2, 3, 17, 50, "Ms. Zainab Bibi")
    )

    val students = listOf(
        StudentEntity("std_1", "ADM-2026-001", "101", "Muhammad Ali", "Male", "O+", "Grade 10", "A", "Rashid Ali", "Saima Rashid", "+92 300 1122334", "+92 300 9988776", "House #14, Street 3, Garden Town", "2024-03-01", "", "ACTIVE"),
        StudentEntity("std_2", "ADM-2026-002", "102", "Zainab Fatima", "Female", "B+", "Grade 10", "A", "Hassan Raza", "Noreen Hassan", "+92 301 2233445", "+92 301 8877665", "House #28, Block B, Johar Town", "2024-03-01", "", "ACTIVE"),
        StudentEntity("std_3", "ADM-2026-003", "103", "Hamza Javed", "Male", "A+", "Grade 10", "A", "Javed Iqbal", "Tahira Javed", "+92 302 3344556", "+92 302 7766554", "Plot #89, Phase 2, DHA", "2024-03-02", "", "ACTIVE"),
        StudentEntity("std_4", "ADM-2026-004", "104", "Maryam Siddiqui", "Female", "AB+", "Grade 10", "B", "Kamran Siddiqui", "Uzma Kamran", "+92 303 4455667", "+92 303 6655443", "Flat #402, Al-Rehman Heights", "2024-03-05", "", "ACTIVE"),
        StudentEntity("std_5", "ADM-2026-005", "105", "Bilal Khan", "Male", "O-", "Grade 10", "B", "Naveed Khan", "Samina Khan", "+92 304 5566778", "+92 304 5544332", "House #55, Sector F, Bahria Town", "2024-03-08", "", "ACTIVE"),
        StudentEntity("std_6", "ADM-2026-006", "106", "Areeba Noor", "Female", "A-", "Grade 9", "A", "Noor Alam", "Farzana Noor", "+92 305 6677889", "+92 305 4433221", "House #12, Pine Avenue", "2025-03-10", "", "ACTIVE"),
        StudentEntity("std_7", "ADM-2026-007", "107", "Usman Ghani", "Male", "B+", "Grade 9", "A", "Abdul Ghani", "Khadija Ghani", "+92 306 7788990", "+92 306 3322110", "House #7, Gulberg 3", "2025-03-12", "", "ACTIVE"),
        StudentEntity("std_8", "ADM-2026-008", "108", "Eman Tahir", "Female", "O+", "Grade 9", "B", "Tahir Mehmood", "Shazia Tahir", "+92 307 8899001", "+92 307 2211009", "Villa #45, Lake City", "2025-03-15", "", "ACTIVE"),
        StudentEntity("std_9", "ADM-2026-009", "109", "Abdullah Rehan", "Male", "AB-", "Grade 8", "A", "Rehan Baig", "Rabia Rehan", "+92 308 9900112", "+92 308 1100998", "House #99, Model Town C Block", "2026-03-01", "", "ACTIVE"),
        StudentEntity("std_10", "ADM-2026-010", "110", "Hafsa Tariq", "Female", "B+", "Grade 8", "A", "Tariq Aziz", "Bushra Tariq", "+92 309 1011121", "+92 309 0099887", "House #18, Cavalry Ground", "2026-03-02", "", "ACTIVE")
    )

    val feeInvoices = listOf(
        FeeInvoiceEntity("inv_1", "INV-2026-0801", "std_1", "Muhammad Ali", "101", "Grade 10", "A", "August 2026", "2026-08-10", 6500.0, 2000.0, 500.0, 500.0, 0.0, 500.0, 0.0, 9000.0, "PAID", "2026-08-08", "Online Transfer"),
        FeeInvoiceEntity("inv_2", "INV-2026-0802", "std_2", "Zainab Fatima", "102", "Grade 10", "A", "August 2026", "2026-08-10", 6500.0, 0.0, 500.0, 500.0, 0.0, 0.0, 0.0, 7500.0, "PAID", "2026-08-09", "Cash"),
        FeeInvoiceEntity("inv_3", "INV-2026-0803", "std_3", "Hamza Javed", "103", "Grade 10", "A", "August 2026", "2026-08-10", 6500.0, 2000.0, 500.0, 500.0, 0.0, 0.0, 200.0, 5000.0, "PARTIAL", "2026-08-12", "Cash"),
        FeeInvoiceEntity("inv_4", "INV-2026-0804", "std_4", "Maryam Siddiqui", "104", "Grade 10", "B", "August 2026", "2026-08-10", 6500.0, 2000.0, 500.0, 500.0, 0.0, 0.0, 300.0, 0.0, "PENDING", "", ""),
        FeeInvoiceEntity("inv_5", "INV-2026-0805", "std_5", "Bilal Khan", "105", "Grade 10", "B", "August 2026", "2026-08-10", 6500.0, 0.0, 500.0, 500.0, 0.0, 1000.0, 0.0, 6500.0, "PAID", "2026-08-05", "Bank Draft"),
        FeeInvoiceEntity("inv_6", "INV-2026-0806", "std_6", "Areeba Noor", "106", "Grade 9", "A", "August 2026", "2026-08-10", 6000.0, 1800.0, 500.0, 400.0, 0.0, 0.0, 0.0, 8700.0, "PAID", "2026-08-07", "Cash"),
        FeeInvoiceEntity("inv_7", "INV-2026-0807", "std_7", "Usman Ghani", "107", "Grade 9", "A", "August 2026", "2026-08-10", 6000.0, 0.0, 500.0, 400.0, 0.0, 0.0, 200.0, 0.0, "PENDING", "", ""),
        FeeInvoiceEntity("inv_8", "INV-2026-0808", "std_8", "Eman Tahir", "108", "Grade 9", "B", "August 2026", "2026-08-10", 6000.0, 1800.0, 500.0, 400.0, 0.0, 0.0, 0.0, 8700.0, "PAID", "2026-08-10", "Online Transfer")
    )

    val examTerms = listOf(
        ExamTermEntity("term_1", "Mid Term Examination 2026", "2026-09-15", "2026-09-28", "2026-2027", "UPCOMING"),
        ExamTermEntity("term_2", "First Term Assessment 2026", "2026-05-10", "2026-05-22", "2026-2027", "COMPLETED")
    )

    val examMarks = listOf(
        ExamMarkEntity("mk_1", "term_2", "std_1", "Muhammad Ali", "101", "Grade 10", "A", "Physics", "PHY-101", 68.0, 24.0, 92.0, 100.0, "A+", "Outstanding performance in numerical problems"),
        ExamMarkEntity("mk_2", "term_2", "std_1", "Muhammad Ali", "101", "Grade 10", "A", "Chemistry", "CHE-101", 62.0, 25.0, 87.0, 100.0, "A", "Very good lab skills"),
        ExamMarkEntity("mk_3", "term_2", "std_1", "Muhammad Ali", "101", "Grade 10", "A", "Mathematics", "MTH-101", 95.0, 0.0, 95.0, 100.0, "A+", "Top score in calculus"),
        ExamMarkEntity("mk_4", "term_2", "std_1", "Muhammad Ali", "101", "Grade 10", "A", "English Comp", "ENG-101", 82.0, 0.0, 82.0, 100.0, "A", "Strong creative writing"),
        ExamMarkEntity("mk_5", "term_2", "std_2", "Zainab Fatima", "102", "Grade 10", "A", "Physics", "PHY-101", 65.0, 23.0, 88.0, 100.0, "A", "Consistent theoretical clarity"),
        ExamMarkEntity("mk_6", "term_2", "std_2", "Zainab Fatima", "102", "Grade 10", "A", "Biology", "BIO-101", 70.0, 25.0, 95.0, 100.0, "A+", "Excellent anatomy diagrams"),
        ExamMarkEntity("mk_7", "term_2", "std_2", "Zainab Fatima", "102", "Grade 10", "A", "Mathematics", "MTH-101", 89.0, 0.0, 89.0, 100.0, "A", "Neat stepwise solutions"),
        ExamMarkEntity("mk_8", "term_2", "std_3", "Hamza Javed", "103", "Grade 10", "A", "Physics", "PHY-101", 52.0, 20.0, 72.0, 100.0, "B", "Needs more focus on derivations"),
        ExamMarkEntity("mk_9", "term_2", "std_3", "Hamza Javed", "103", "Grade 10", "A", "Chemistry", "CHE-101", 58.0, 21.0, 79.0, 100.0, "B", "Good conceptual grasp")
    )

    val timetable = listOf(
        TimetableSlotEntity("tt_1", "Grade 10", "A", "Monday", 1, "08:00 - 08:45", "Physics", "Prof. Ahmed Malik", "Room 301"),
        TimetableSlotEntity("tt_2", "Grade 10", "A", "Monday", 2, "08:45 - 09:30", "Chemistry", "Sir Tariq Mahmood", "Room 301"),
        TimetableSlotEntity("tt_3", "Grade 10", "A", "Monday", 3, "09:30 - 10:15", "Mathematics", "Prof. Ahmed Malik", "Room 301"),
        TimetableSlotEntity("tt_4", "Grade 10", "A", "Monday", 4, "10:30 - 11:15", "English Comp", "Ms. Ayesha Khan", "Room 301"),
        TimetableSlotEntity("tt_5", "Grade 10", "A", "Monday", 5, "11:15 - 12:00", "Biology", "Ms. Fatima Zahra", "Lab 2"),
        TimetableSlotEntity("tt_6", "Grade 10", "A", "Tuesday", 1, "08:00 - 08:45", "Mathematics", "Prof. Ahmed Malik", "Room 301"),
        TimetableSlotEntity("tt_7", "Grade 10", "A", "Tuesday", 2, "08:45 - 09:30", "Physics", "Prof. Ahmed Malik", "Room 301"),
        TimetableSlotEntity("tt_8", "Grade 10", "A", "Tuesday", 3, "09:30 - 10:15", "Chemistry Lab", "Sir Tariq Mahmood", "Lab 1"),
        TimetableSlotEntity("tt_9", "Grade 9", "A", "Monday", 1, "08:00 - 08:45", "Computer Studies", "Sir Imran Qureshi", "Comp Lab"),
        TimetableSlotEntity("tt_10", "Grade 9", "A", "Monday", 2, "08:45 - 09:30", "Urdu Compulsory", "Ms. Zainab Bibi", "Room 201")
    )

    val books = listOf(
        BookEntity("bk_1", "Halliday & Resnick Fundamentals of Physics", "David Halliday", "978-1118230718", "Science", 12, 9, "Rack S-04"),
        BookEntity("bk_2", "Organic Chemistry: Principles and Mechanisms", "Joel Karty", "978-0393630749", "Science", 10, 7, "Rack S-02"),
        BookEntity("bk_3", "Campbell Biology: 12th Edition", "Lisa A. Urry", "978-0135188743", "Science", 8, 5, "Rack S-01"),
        BookEntity("bk_4", "Oxford Advanced Learner's Dictionary", "A.S. Hornby", "978-0194798792", "Reference", 15, 12, "Rack R-01"),
        BookEntity("bk_5", "The History of Ancient Civilizations", "Will Durant", "978-1501173456", "History", 6, 4, "Rack H-03"),
        BookEntity("bk_6", "Clean Code: A Handbook of Agile Craftsmanship", "Robert C. Martin", "978-0132350884", "Computer Science", 5, 2, "Rack CS-01")
    )

    val borrowRecords = listOf(
        BorrowRecordEntity("br_1", "bk_1", "Fundamentals of Physics", "STUDENT", "std_1", "Muhammad Ali", "2026-08-05", "2026-08-19", "", 0.0, "ISSUED"),
        BorrowRecordEntity("br_2", "bk_3", "Campbell Biology", "STUDENT", "std_2", "Zainab Fatima", "2026-08-01", "2026-08-15", "", 50.0, "OVERDUE"),
        BorrowRecordEntity("br_3", "bk_6", "Clean Code", "TEACHER", "tch_5", "Sir Imran Qureshi", "2026-07-20", "2026-08-10", "2026-08-09", 0.0, "RETURNED")
    )

    val transportRoutes = listOf(
        TransportRouteEntity("rt_1", "Route 1 - Downtown Express", "BUS-408 (Coaster)", "Muhammad Rafiq", "+92 312 9988771", 2000.0, "Garden Town -> Kalma Chowk -> Liberty -> School Gate", 24),
        TransportRouteEntity("rt_2", "Route 2 - Southern Suburbs", "BUS-409 (High-Roof)", "Tariq Mehmood Driver", "+92 313 8877662", 2200.0, "Johar Town -> Expo Centre -> PIA Road -> School Gate", 18),
        TransportRouteEntity("rt_3", "Route 3 - Eastern Cantt", "BUS-410 (Coaster)", "Abdul Sattar", "+92 314 7766553", 2500.0, "DHA Phase 5 -> Cavarly Ground -> Cantt Station -> School Gate", 28)
    )

    val notices = listOf(
        NoticeEntity("nt_1", "Mid-Term Examination Date Sheet Announcement", "The Mid-Term Examination for Academic Session 2026-2027 will commence from September 15, 2026. Detailed schedule and syllabus breakdown is available at the admin office.", "2026-08-18", "URGENT", "ALL", "Examination Controller"),
        NoticeEntity("nt_2", "Independence Day Celebrations & Speeches", "Students participating in the National Anthem, Tableau, and English/Urdu debate competitions must register with Ms. Ayesha Khan by tomorrow.", "2026-08-12", "IMPORTANT", "STUDENTS", "Student Affairs"),
        NoticeEntity("nt_3", "Faculty Review Meeting - Saturday 2:00 PM", "All head of departments and subject coordinators are requested to attend the monthly academic progress evaluation meeting in the conference room.", "2026-08-16", "NORMAL", "TEACHERS", "Principal Office")
    )

    val events = listOf(
        SchoolEventEntity("ev_1", "Annual Science & Robotics Fair 2026", "EXHIBITION", "2026-09-05", "2026-09-06", "Inter-school exhibition for science projects, coding prototypes, and biology models."),
        SchoolEventEntity("ev_2", "Parent Teacher Meeting (PTM)", "PTM", "2026-09-30", "2026-09-30", "Individual feedback sessions for term 1 performance and attendance review."),
        SchoolEventEntity("ev_3", "Autumn Break & Public Holiday", "HOLIDAY", "2026-10-15", "2026-10-18", "School will remain closed for gazetted holidays and autumn recess."),
        SchoolEventEntity("ev_4", "Annual Sports Olympiad & Marathon", "SPORTS", "2026-11-10", "2026-11-12", "Track and field, cricket, badminton, and gymnastics championships.")
    )

    val expenses = listOf(
        ExpenseEntity("exp_1", "VOUCH-2026-001", "UTILITY", "Electricity Bill (IESCO)", 78500.0, "2026-08-05", "Online", "IESCO-987412", "Campus main meter August consumption"),
        ExpenseEntity("exp_2", "VOUCH-2026-002", "STATIONERY", "Exam Papers & Answer Sheets Bulk Order", 24000.0, "2026-08-10", "Cash", "STN-4412", "Paper reams, printing masters, envelopes"),
        ExpenseEntity("exp_3", "VOUCH-2026-003", "LAB", "Chemistry Laboratory Reagents & Glassware", 32500.0, "2026-08-12", "Bank", "LAB-8891", "Beakers, test tubes, acid solutions"),
        ExpenseEntity("exp_4", "VOUCH-2026-004", "MAINTENANCE", "Air Conditioning & Generator Servicing", 18500.0, "2026-08-14", "Cash", "MNT-1290", "Filters, diesel oil, AC gas recharge")
    )

    val salaries = listOf(
        SalaryRecordEntity("sal_1", "PAY-2026-0701", "tch_1", "Prof. Ahmed Malik", "Senior Science Master", "July 2026", 75000.0, 5000.0, 4000.0, 10000.0, 3500.0, 0.0, 90500.0, "PAID", "2026-08-01"),
        SalaryRecordEntity("sal_2", "PAY-2026-0702", "tch_2", "Ms. Fatima Zahra", "Senior Biology Faculty", "July 2026", 68000.0, 4500.0, 3500.0, 8500.0, 2800.0, 0.0, 81700.0, "PAID", "2026-08-01"),
        SalaryRecordEntity("sal_3", "PAY-2026-0703", "tch_3", "Sir Tariq Mahmood", "Head of Chemistry", "July 2026", 82000.0, 6000.0, 5000.0, 12000.0, 4500.0, 0.0, 100500.0, "PAID", "2026-08-01"),
        SalaryRecordEntity("sal_4", "PAY-2026-0704", "tch_4", "Ms. Ayesha Khan", "English Language Head", "July 2026", 62000.0, 4000.0, 3000.0, 8000.0, 2200.0, 0.0, 74800.0, "PAID", "2026-08-01")
    )

    val todayAttendance = listOf(
        AttendanceEntity("att_s1_2026-08-18", "2026-08-18", "STUDENT", "std_1", "Muhammad Ali", "Grade 10", "A", "PRESENT", "On time"),
        AttendanceEntity("att_s2_2026-08-18", "2026-08-18", "STUDENT", "std_2", "Zainab Fatima", "Grade 10", "A", "PRESENT", "On time"),
        AttendanceEntity("att_s3_2026-08-18", "2026-08-18", "STUDENT", "std_3", "Hamza Javed", "Grade 10", "A", "LATE", "Late by 15 mins"),
        AttendanceEntity("att_s4_2026-08-18", "2026-08-18", "STUDENT", "std_4", "Maryam Siddiqui", "Grade 10", "B", "ABSENT", "Informed via SMS"),
        AttendanceEntity("att_s5_2026-08-18", "2026-08-18", "STUDENT", "std_5", "Bilal Khan", "Grade 10", "B", "LEAVE", "Medical certificate"),
        AttendanceEntity("att_s6_2026-08-18", "2026-08-18", "STUDENT", "std_6", "Areeba Noor", "Grade 9", "A", "PRESENT", "On time"),
        AttendanceEntity("att_s7_2026-08-18", "2026-08-18", "STUDENT", "std_7", "Usman Ghani", "Grade 9", "A", "PRESENT", "On time"),
        AttendanceEntity("att_t1_2026-08-18", "2026-08-18", "TEACHER", "tch_1", "Prof. Ahmed Malik", "", "", "PRESENT", "Morning assembly duty"),
        AttendanceEntity("att_t2_2026-08-18", "2026-08-18", "TEACHER", "tch_2", "Ms. Fatima Zahra", "", "", "PRESENT", "Biometric check-in"),
        AttendanceEntity("att_t3_2026-08-18", "2026-08-18", "TEACHER", "tch_3", "Sir Tariq Mahmood", "", "", "PRESENT", "Lab duty"),
        AttendanceEntity("att_t4_2026-08-18", "2026-08-18", "TEACHER", "tch_4", "Ms. Ayesha Khan", "", "", "LEAVE", "Casual leave approved")
    )

    val userAccounts = listOf(
        // Principal Master Account
        PortalUserAccountEntity(
            id = "usr_admin",
            username = "admin",
            password = "admin123",
            role = "PRINCIPAL",
            displayName = "Principal / Director Office",
            rollOrEmpId = "ADMIN-01",
            phone = "+92 300 1234567",
            email = "principal@ibnekhaldoon.edu.pk",
            status = "ACTIVE",
            createdDate = "2026-08-01",
            notes = "Master administrator credentials with full control over all modules & portals"
        ),
        // Faculty Accounts
        PortalUserAccountEntity("usr_tch_1", "EMP-101", "teacher123", "TEACHER", "Prof. Ahmed Malik", "tch_1", "EMP-101", "Grade 10-A", "+92 300 8765431", "ahmed.malik@oxfordmodel.edu.pk", "ACTIVE", "2026-08-01"),
        PortalUserAccountEntity("usr_tch_2", "EMP-102", "teacher123", "TEACHER", "Ms. Fatima Zahra", "tch_2", "EMP-102", "Grade 10-B", "+92 301 9876542", "fatima.z@oxfordmodel.edu.pk", "ACTIVE", "2026-08-01"),
        PortalUserAccountEntity("usr_tch_3", "EMP-103", "teacher123", "TEACHER", "Sir Tariq Mahmood", "tch_3", "EMP-103", "Grade 9-A", "+92 302 3456781", "tariq.m@oxfordmodel.edu.pk", "ACTIVE", "2026-08-01"),
        PortalUserAccountEntity("usr_tch_4", "EMP-104", "teacher123", "TEACHER", "Ms. Ayesha Khan", "tch_4", "EMP-104", "Grade 9-B", "+92 303 4567892", "ayesha.k@oxfordmodel.edu.pk", "ACTIVE", "2026-08-01"),
        PortalUserAccountEntity("usr_tch_5", "EMP-105", "teacher123", "TEACHER", "Sir Imran Qureshi", "tch_5", "EMP-105", "Grade 8-A", "+92 304 5678903", "imran.q@oxfordmodel.edu.pk", "ACTIVE", "2026-08-01"),
        PortalUserAccountEntity("usr_tch_6", "EMP-106", "teacher123", "TEACHER", "Ms. Zainab Bibi", "tch_6", "EMP-106", "Grade 7-A", "+92 305 6789014", "zainab.b@oxfordmodel.edu.pk", "ACTIVE", "2026-08-01"),
        PortalUserAccountEntity("usr_tch_7", "EMP-107", "teacher123", "TEACHER", "Sir Bilal Ashraf", "tch_7", "EMP-107", "Grade 6-A", "+92 306 7890125", "bilal.a@oxfordmodel.edu.pk", "ACTIVE", "2026-08-01"),
        // Student Accounts
        PortalUserAccountEntity("usr_std_1", "101", "student123", "STUDENT", "Muhammad Ali", "std_1", "101", "Grade 10-A", "+92 300 1122334", "", "ACTIVE", "2026-08-01"),
        PortalUserAccountEntity("usr_std_2", "102", "student123", "STUDENT", "Zainab Fatima", "std_2", "102", "Grade 10-A", "+92 301 2233445", "", "ACTIVE", "2026-08-01"),
        PortalUserAccountEntity("usr_std_3", "103", "student123", "STUDENT", "Hamza Javed", "std_3", "103", "Grade 10-A", "+92 302 3344556", "", "ACTIVE", "2026-08-01"),
        PortalUserAccountEntity("usr_std_4", "104", "student123", "STUDENT", "Maryam Siddiqui", "std_4", "104", "Grade 10-B", "+92 303 4455667", "", "ACTIVE", "2026-08-01"),
        PortalUserAccountEntity("usr_std_5", "105", "student123", "STUDENT", "Bilal Khan", "std_5", "105", "Grade 10-B", "+92 304 5566778", "", "ACTIVE", "2026-08-01"),
        PortalUserAccountEntity("usr_std_6", "106", "student123", "STUDENT", "Areeba Noor", "std_6", "106", "Grade 9-A", "+92 305 6677889", "", "ACTIVE", "2026-08-01"),
        PortalUserAccountEntity("usr_std_7", "107", "student123", "STUDENT", "Usman Ghani", "std_7", "107", "Grade 9-A", "+92 306 7788990", "", "ACTIVE", "2026-08-01"),
        PortalUserAccountEntity("usr_std_8", "108", "student123", "STUDENT", "Eman Tahir", "std_8", "108", "Grade 9-B", "+92 307 8899001", "", "ACTIVE", "2026-08-01"),
        PortalUserAccountEntity("usr_std_9", "109", "student123", "STUDENT", "Abdullah Rehan", "std_9", "109", "Grade 8-A", "+92 308 9900112", "", "ACTIVE", "2026-08-01"),
        PortalUserAccountEntity("usr_std_10", "110", "student123", "STUDENT", "Hafsa Tariq", "std_10", "110", "Grade 8-A", "+92 309 1011121", "", "ACTIVE", "2026-08-01")
    )

    val appUpdates = listOf(
        AppUpdateEntity(
            id = "upd_v250",
            versionTag = "v2.5.0",
            title = "🎉 New System Release: 3-Portal Engine, Themes & Principal User Manager",
            releaseNotes = "• Complete Principal Control: Create & reset Teacher/Student IDs and passwords\n• Multi-Theme Support: Royal Navy, Emerald Academic, Deep Violet, Crimson & Dark\n• Live App Updates & Broadcasts for all connected devices\n• Enhanced 3-part bank fee challans and official Examination DMC Cards",
            broadcastDate = "2026-08-18",
            importance = "HIGH",
            isMandatory = false,
            isBroadcastActive = true,
            isAcknowledged = false,
            publishedBy = "Principal Office"
        )
    )

    val homeworkEntries = listOf(
        HomeworkEntity(
            id = "hw_1",
            classGrade = "Grade 10",
            section = "A",
            subjectTitle = "Mathematics",
            assignedDate = "2026-08-19",
            dueDate = "2026-08-20",
            title = "Exercise 4.2: Quadratic Equations (Q1 - Q8)",
            description = "Solve all factorization problems on the math homework register. Show step-by-step working.",
            teacherName = "Prof. Ahmed Malik"
        ),
        HomeworkEntity(
            id = "hw_2",
            classGrade = "Grade 10",
            section = "A",
            subjectTitle = "Physics",
            assignedDate = "2026-08-19",
            dueDate = "2026-08-21",
            title = "Chapter 3: Numerical Problems 3.1 to 3.5",
            description = "Calculate acceleration and force values. Draw labelled circuit diagram for Ohm's Law.",
            teacherName = "Ms. Fatima Zahra"
        ),
        HomeworkEntity(
            id = "hw_3",
            classGrade = "Grade 10",
            section = "A",
            subjectTitle = "English",
            assignedDate = "2026-08-19",
            dueDate = "2026-08-20",
            title = "Essay Writing: 'My Aim in Life'",
            description = "Write a comprehensive 250-word essay with proper outline, quotations, and conclusion.",
            teacherName = "Sir Tariq Mahmood"
        ),
        HomeworkEntity(
            id = "hw_4",
            classGrade = "Grade 10",
            section = "B",
            subjectTitle = "Chemistry",
            assignedDate = "2026-08-19",
            dueDate = "2026-08-21",
            title = "Balancing Chemical Equations Worksheet",
            description = "Complete worksheet questions 1 to 15 regarding Redox Reactions and Acids/Bases.",
            teacherName = "Ms. Ayesha Khan"
        ),
        HomeworkEntity(
            id = "hw_5",
            classGrade = "Grade 9",
            section = "A",
            subjectTitle = "Biology",
            assignedDate = "2026-08-19",
            dueDate = "2026-08-20",
            title = "Cell Structure & Organelles Diagram",
            description = "Draw and label Plant and Animal cell diagrams neatly in the practical notebook.",
            teacherName = "Ms. Zainab Bibi"
        )
    )
}
