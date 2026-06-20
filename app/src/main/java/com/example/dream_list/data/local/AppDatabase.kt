package com.example.dream_list.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters  // Thêm import này
import com.example.dream_list.data.model.Task

@Database(
    entities = [Task::class],
    version = 2 // Đã tăng lên version 2 do thay đổi cấu trúc dữ liệu
)
@TypeConverters(Converters::class) // Đăng ký bộ chuyển đổi Enum tại đây
abstract class AppDatabase : RoomDatabase() {

    abstract fun taskDao(): TaskDao

    companion object {

        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {

            return INSTANCE ?: synchronized(this) {

                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "dream_list_db"
                )
                    // Dòng dưới giúp tránh crash khi nâng version trong lúc dev (xóa data cũ tạo DB mới)
                    .fallbackToDestructiveMigration()
                    .build()

                INSTANCE = instance
                instance
            }
        }
    }
}