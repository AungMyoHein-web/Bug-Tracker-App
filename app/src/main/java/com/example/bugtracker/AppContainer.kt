
package com.example.bugtracker

import android.content.Context
import androidx.room.Room
import com.example.bugtracker.data.IssueDatabase
import com.example.bugtracker.data.IssueRepository
import com.example.bugtracker.network.IssueApi
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object AppContainer {

    lateinit var repository: IssueRepository
        private set

    fun initialize(context: Context) {

        val database = Room.databaseBuilder(
            context.applicationContext,
            IssueDatabase::class.java,
            "bug_tracker_database"
        ).build()

        val retrofit = Retrofit.Builder()
            .baseUrl("https://example.com/")
            .addConverterFactory(
                GsonConverterFactory.create()
            )
            .build()

        val api = retrofit.create(
            IssueApi::class.java
        )

        repository = IssueRepository(
            database.issueDao(),
            api
        )
    }
}
