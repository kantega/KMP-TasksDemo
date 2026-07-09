package no.kantega.tasksdemo.domain.task

import io.ktor.http.HttpStatusCode
import io.ktor.server.request.receive
import io.ktor.server.resources.*
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import no.kantega.tasksdemo.dtos.TaskDto
import no.kantega.tasksdemo.resources.ProjectResource
import no.kantega.tasksdemo.resources.TaskResource

fun Route.taskRoutes(taskRepository: TaskRepository) {

    post<ProjectResource.ById.Tasks> { request ->
        val projectId = request.byId.id
        val dto = call.receive<TaskDto.CreateRequest>()
        val task = taskRepository.create(projectId, dto)
        call.respond(HttpStatusCode.Created, task)
    }

    get<ProjectResource.ById.Tasks> { request ->
        val projectId = request.byId.id
        val tasks = taskRepository.getAllByProject(projectId)
        call.respond(tasks)
    }

    get<TaskResource.ById> { request ->
        val dto = taskRepository.findById(request.id)
        if (dto != null) {
            call.respond(dto)
        } else {
            call.respond(HttpStatusCode.NotFound)
        }
    }

    put<TaskResource.ById> { request ->
        val id = request.id
        val dto = call.receive<TaskDto.UpdateRequest>()
        val updated = taskRepository.update(id, dto)
        call.respond(updated)
    }

    delete<TaskResource.ById> { request ->
        val id = request.id
        taskRepository.delete(id)
        call.respond(HttpStatusCode.NoContent)
    }


}