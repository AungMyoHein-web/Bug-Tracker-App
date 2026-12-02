
package com.example.bugtracker.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface IssueDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertIssue(issue: IssueEntity)

    @Query("SELECT * FROM issues WHERE isDeleted = 0")
    fun getAllIssues(): Flow<List<IssueEntity>>

    @Update
    suspend fun updateIssue(issue: IssueEntity)

    @Query("""
        UPDATE issues
        SET isDeleted = 1, syncStatus = 'PENDING'
        WHERE id = :id
    """)
    suspend fun deleteIssue(id: String)

    @Query("SELECT * FROM issues WHERE syncStatus = 'PENDING'")
    suspend fun getPendingIssues(): List<IssueEntity>

    @Query("UPDATE issues SET syncStatus = 'SYNCED' WHERE id = :id")
    suspend fun markSynced(id: String)

    @Query("DELETE FROM issues WHERE id = :id")
    suspend fun permanentlyDelete(id: String)
}
