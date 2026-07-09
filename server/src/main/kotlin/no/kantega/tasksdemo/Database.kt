package no.kantega.tasksdemo

import io.ktor.server.application.Application
import no.kantega.tasksdemo.domain.project.ProjectTable
import no.kantega.tasksdemo.domain.task.TaskTable
import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.jdbc.SchemaUtils
import org.jetbrains.exposed.v1.jdbc.transactions.transaction

fun Application.configureDatabase() {
    Database.connect("jdbc:h2:mem:test;DB_CLOSE_DELAY=-1", driver = "org.h2.Driver")

    transaction {
        SchemaUtils.create(ProjectTable, TaskTable)
    }
}