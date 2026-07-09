package no.kantega.tasksdemo

import io.ktor.server.application.*
import io.ktor.server.routing.*
import no.kantega.tasksdemo.domain.project.ProjectRepository
import no.kantega.tasksdemo.domain.project.projectRoutes
import no.kantega.tasksdemo.domain.task.TaskRepository
import no.kantega.tasksdemo.domain.task.taskRoutes
import org.koin.ktor.ext.inject

fun Application.configureRouting() {
    val projectRepository: ProjectRepository by inject()
    val taskRepository: TaskRepository by inject()

    routing {
        projectRoutes(projectRepository)
        taskRoutes(taskRepository)
    }

}
