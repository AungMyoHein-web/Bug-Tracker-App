
package com.example.bugtracker.data

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [IssueEntity::class],
    version = 1,
    exportSchema = true
)
abstract class IssueDatabase : RoomDatabase() {
    abstract fun issueDao(): IssueDao
}
