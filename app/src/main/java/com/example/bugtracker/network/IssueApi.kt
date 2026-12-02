
package com.example.bugtracker.network

import com.example.bugtracker.data.IssueEntity
import retrofit2.Response
import retrofit2.http.*

interface IssueApi {

    @GET("issues")
    suspend fun getIssues(): List<IssueEntity>

    @PUT("issues/{id}")
    suspend fun saveIssue(
        @Path("id") id: String,
        @Body issue: IssueEntity
    ): Response<Unit>

    @DELETE("issues/{id}")
    suspend fun deleteIssue(
        @Path("id") id: String
    ): Response<Unit>
}
