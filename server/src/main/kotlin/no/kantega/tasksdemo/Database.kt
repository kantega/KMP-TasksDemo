package no.kantega.tasksdemo

import io.ktor.server.application.Application
import kotlinx.datetime.LocalDateTime
import no.kantega.tasksdemo.domain.project.Project
import no.kantega.tasksdemo.domain.project.ProjectTable
import no.kantega.tasksdemo.domain.task.Task
import no.kantega.tasksdemo.domain.task.TaskTable
import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.jdbc.SchemaUtils
import org.jetbrains.exposed.v1.jdbc.transactions.transaction

fun Application.configureDatabase() {
    Database.connect("jdbc:h2:mem:test;DB_CLOSE_DELAY=-1", driver = "org.h2.Driver")

    transaction {
        SchemaUtils.create(ProjectTable, TaskTable)
        seedData()
    }
}

private fun seedData() {
    // Only seed an empty database so restarts with a persisted store stay idempotent.
    if (!Project.all().empty()) return

    val project = Project.new {
        name = "Website Redesign"
        description = "Refresh the marketing site with a new look and improved performance."
    }

    Task.new {
        projectId = project.id
        title = "Draft new homepage layout"
        deadline = LocalDateTime(2026, 7, 15, 12, 0)
        isCompleted = false
    }

    Task.new {
        projectId = project.id
        title = "Audit page load performance"
        deadline = LocalDateTime(2026, 7, 20, 9, 30)
        isCompleted = true
    }

    Task.new {
        projectId = project.id
        title = "Migrate blog content"
        deadline = LocalDateTime(2026, 8, 1, 17, 0)
        isCompleted = false
    }
}