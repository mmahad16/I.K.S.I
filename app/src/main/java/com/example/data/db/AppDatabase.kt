package com.example.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.*

@Database(
    entities = [
        StudentEntity::class,
        TeacherEntity::class,
        SchoolClassEntity::class,
        SubjectEntity::class,
        AttendanceEntity::class,
        FeeInvoiceEntity::class,
        ExamTermEntity::class,
        ExamMarkEntity::class,
        TimetableSlotEntity::class,
        BookEntity::class,
        BorrowRecordEntity::class,
        TransportRouteEntity::class,
        NoticeEntity::class,
        SchoolEventEntity::class,
        ExpenseEntity::class,
        SalaryRecordEntity::class,
        SchoolSettingsEntity::class,
        PortalUserAccountEntity::class,
        AppUpdateEntity::class,
        HomeworkEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun schoolDao(): SchoolDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "edumanage_school_db"
                ).fallbackToDestructiveMigration().build()
                INSTANCE = instance
                instance
            }
        }
    }
}
