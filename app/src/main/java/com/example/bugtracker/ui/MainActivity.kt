
package com.example.bugtracker.ui

import android.os.Bundle
import android.widget.*
import android.text.TextWatcher
import android.text.Editable
import android.view.View
import androidx.activity.ComponentActivity
import androidx.activity.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.repeatOnLifecycle
import com.example.bugtracker.AppContainer
import com.example.bugtracker.data.IssueEntity
import com.example.bugtracker.sync.SyncScheduler
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val viewModel: IssueViewModel by viewModels()

    private val repository
        get() = AppContainer.repository

    private lateinit var titleInput: EditText
    private lateinit var descriptionInput: EditText
    private lateinit var priorityInput: Spinner
    private lateinit var statusInput: Spinner
    private lateinit var issueList: LinearLayout
    private lateinit var saveButton: Button

    private val priorities =
        arrayOf("Low", "Medium", "High")

    private val statuses =
        arrayOf("Open", "In Progress", "Resolved")

    private var editingIssue: IssueEntity? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val scrollView = ScrollView(this)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 32, 32, 32)
        }

        val heading = TextView(this).apply {
            text = "Bug Tracker"
            textSize = 28f
        }

        titleInput = EditText(this).apply {
            hint = "Issue title"
            setText(viewModel.title)
        }

        descriptionInput = EditText(this).apply {
            hint = "Issue description"
            minLines = 3
            setText(viewModel.description)
        }

        priorityInput = createSpinner(priorities)
        statusInput = createSpinner(statuses)

        priorityInput.setSelection(
            priorities.indexOf(viewModel.priority)
                .coerceAtLeast(0)
        )

        statusInput.setSelection(
            statuses.indexOf(viewModel.status)
                .coerceAtLeast(0)
        )

        saveButton = Button(this).apply {
            text = "Save Issue"
            setOnClickListener {
                saveIssue()
            }
        }

        val syncButton = Button(this).apply {
            text = "Synchronize"
            setOnClickListener {
                SyncScheduler.scheduleSync(
                    this@MainActivity
                )

                Toast.makeText(
                    this@MainActivity,
                    "Synchronization scheduled",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        val listHeading = TextView(this).apply {
            text = "Saved Issues"
            textSize = 22f
        }

        issueList = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        layout.addView(heading)
        layout.addView(titleInput)
        layout.addView(descriptionInput)
        layout.addView(TextView(this).apply {
            text = "Priority"
        })
        layout.addView(priorityInput)
        layout.addView(TextView(this).apply {
            text = "Status"
        })
        layout.addView(statusInput)
        layout.addView(saveButton)
        layout.addView(syncButton)
        layout.addView(listHeading)
        layout.addView(issueList)

        scrollView.addView(layout)
        setContentView(scrollView)

        preserveDraft()
        observeIssues()
    }

    private fun createSpinner(
        values: Array<String>
    ): Spinner {

        return Spinner(this).apply {
            adapter = ArrayAdapter(
                this@MainActivity,
                android.R.layout.simple_spinner_dropdown_item,
                values
            )
        }
    }

    private fun preserveDraft() {

        titleInput.addTextChangedListener(
            object : TextWatcher {

                override fun beforeTextChanged(
                    s: CharSequence?,
                    start: Int,
                    count: Int,
                    after: Int
                ) {}

                override fun onTextChanged(
                    s: CharSequence?,
                    start: Int,
                    before: Int,
                    count: Int
                ) {
                    viewModel.title = s.toString()
                }

                override fun afterTextChanged(
                    s: Editable?
                ) {}
            }
        )

        descriptionInput.addTextChangedListener(
            object : TextWatcher {

                override fun beforeTextChanged(
                    s: CharSequence?,
                    start: Int,
                    count: Int,
                    after: Int
                ) {}

                override fun onTextChanged(
                    s: CharSequence?,
                    start: Int,
                    before: Int,
                    count: Int
                ) {
                    viewModel.description = s.toString()
                }

                override fun afterTextChanged(
                    s: Editable?
                ) {}
            }
        )

        priorityInput.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {

                override fun onItemSelected(
                    parent: AdapterView<*>?,
                    view: View?,
                    position: Int,
                    id: Long
                ) {
                    viewModel.priority =
                        priorities[position]
                }

                override fun onNothingSelected(
                    parent: AdapterView<*>?
                ) {}
            }

        statusInput.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {

                override fun onItemSelected(
                    parent: AdapterView<*>?,
                    view: View?,
                    position: Int,
                    id: Long
                ) {
                    viewModel.status =
                        statuses[position]
                }

                override fun onNothingSelected(
                    parent: AdapterView<*>?
                ) {}
            }
    }

    private fun saveIssue() {

        val title = titleInput.text.toString().trim()
        val description =
            descriptionInput.text.toString().trim()

        if (title.isBlank() || description.isBlank()) {

            Toast.makeText(
                this,
                "Please complete all fields",
                Toast.LENGTH_SHORT
            ).show()

            return
        }

        val priority =
            priorityInput.selectedItem.toString()

        val status =
            statusInput.selectedItem.toString()

        val existing = editingIssue

        lifecycleScope.launch {

            if (existing == null) {

                repository.createIssue(
                    IssueEntity(
                        title = title,
                        description = description,
                        priority = priority,
                        status = status
                    )
                )

            } else {

                repository.updateIssue(
                    existing.copy(
                        title = title,
                        description = description,
                        priority = priority,
                        status = status
                    )
                )
            }

            SyncScheduler.scheduleSync(
                this@MainActivity
            )

            clearForm()

            Toast.makeText(
                this@MainActivity,
                "Issue saved locally",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun observeIssues() {

        lifecycleScope.launch {

            repeatOnLifecycle(
                Lifecycle.State.STARTED
            ) {
                repository.issues.collect { issues ->
                    displayIssues(issues)
                }
            }
        }
    }

    private fun displayIssues(
        issues: List<IssueEntity>
    ) {

        issueList.removeAllViews()

        for (issue in issues) {

            val item = TextView(this).apply {

                text = """
                    ${issue.title}
                    ${issue.description}
                    Priority: ${issue.priority}
                    Status: ${issue.status}
                    Sync: ${issue.syncStatus}
                """.trimIndent()

                textSize = 16f
                setPadding(0, 20, 0, 10)
            }

            val editButton = Button(this).apply {
                text = "Edit"

                setOnClickListener {
                    editingIssue = issue

                    titleInput.setText(issue.title)

                    descriptionInput.setText(
                        issue.description
                    )

                    priorityInput.setSelection(
                        priorities.indexOf(issue.priority)
                            .coerceAtLeast(0)
                    )

                    statusInput.setSelection(
                        statuses.indexOf(issue.status)
                            .coerceAtLeast(0)
                    )

                    saveButton.text = "Update Issue"
                }
            }

            val deleteButton = Button(this).apply {
                text = "Delete"

                setOnClickListener {

                    lifecycleScope.launch {

                        repository.deleteIssue(issue.id)

                        SyncScheduler.scheduleSync(
                            this@MainActivity
                        )

                        if (editingIssue?.id == issue.id) {
                            clearForm()
                        }

                        Toast.makeText(
                            this@MainActivity,
                            "Issue deleted",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }

            issueList.addView(item)
            issueList.addView(editButton)
            issueList.addView(deleteButton)
        }
    }

    private fun clearForm() {

        editingIssue = null

        viewModel.clearDraft()

        titleInput.setText("")
        descriptionInput.setText("")

        priorityInput.setSelection(1)
        statusInput.setSelection(0)

        saveButton.text = "Save Issue"
    }
}
