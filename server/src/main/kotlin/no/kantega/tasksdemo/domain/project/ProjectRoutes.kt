package no.kantega.tasksdemo.domain.project

import io.ktor.http.HttpStatusCode
import io.ktor.server.request.receive
import io.ktor.server.resources.*
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import no.kantega.tasksdemo.dtos.ProjectDto
import no.kantega.tasksdemo.resources.ProjectResource

fun Route.projectRoutes(repository: ProjectRepository) {

    post<ProjectResource> {
        val dto = call.receive<ProjectDto.CreateRequest>()
        val response = repository.create(dto)
        call.respond(HttpStatusCode.Created, response)
    }

    get<ProjectResource> {
        val dtos = repository.getAll()
        call.respond(ProjectDto.Responses(projects = dtos))
    }

    get<ProjectResource.ById> { request ->
        val dto = repository.getById(request.id)
        if (dto != null) {
            call.respond(dto)
        } else {
            call.respond(HttpStatusCode.NotFound)
        }
    }

    put<ProjectResource.ById> { request ->
        val dto = call.receive<ProjectDto.UpdateRequest>()
        val updated = repository.update(request.id, dto)
        call.respond(updated)
    }

    delete<ProjectResource.ById> { request ->
        repository.delete(request.id)
        call.respond(HttpStatusCode.NoContent)
    }

}
