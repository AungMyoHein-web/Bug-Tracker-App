
package com.example.bugtracker.data

import com.example.bugtracker.network.IssueApi

class IssueRepository(
    private val dao: IssueDao,
    private val api: IssueApi
) {
    val issues = dao.getAllIssues()

    suspend fun createIssue(issue: IssueEntity) {
        dao.insertIssue(
            issue.copy(syncStatus = "PENDING")
        )
    }

    suspend fun updateIssue(issue: IssueEntity) {
        dao.updateIssue(
            issue.copy(syncStatus = "PENDING")
        )
    }

    suspend fun deleteIssue(id: String) {
        dao.deleteIssue(id)
    }

    suspend fun syncIssues() {
        for (issue in dao.getPendingIssues()) {
            if (issue.isDeleted) {
                val response = api.deleteIssue(issue.id)

                if (response.isSuccessful ||
                    response.code() == 404) {
                    dao.permanentlyDelete(issue.id)
                } else {
                    error("Deletion failed")
                }
            } else {
                val response = api.saveIssue(issue.id, issue)

                if (response.isSuccessful) {
                    dao.markSynced(issue.id)
                } else {
                    error("Synchronization failed")
                }
            }
        }
    }
}
