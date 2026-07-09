package no.kantega.tasksdemo.network

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.resources.delete
import io.ktor.client.plugins.resources.get
import io.ktor.client.plugins.resources.post
import io.ktor.client.plugins.resources.put
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import no.kantega.tasksdemo.dtos.ProjectDto
import no.kantega.tasksdemo.resources.ProjectResource
import kotlin.uuid.Uuid

class ProjectApi(private val client: HttpClient = defaultApiClient())
{
    suspend fun create(dto: ProjectDto.CreateRequest) : ProjectDto.Response {
        return client.post(ProjectResource()) {
            contentType(ContentType.Application.Json)
            setBody(dto)
        }.body()
    }

    suspend fun update(id: Uuid, dto: ProjectDto.UpdateRequest) : ProjectDto.Response {
        return client.put(ProjectResource.ById(id = id)) {
            contentType(ContentType.Application.Json)
            setBody(dto)
        }.body()
    }

    suspend fun getAll(): List<ProjectDto.Response> {
        return client.get(ProjectResource()).body<ProjectDto.Responses>().projects
    }

    suspend fun get(id: Uuid): ProjectDto.Response? = nullOn404 {
        client.get(ProjectResource.ById(id = id)).body()
    }

    suspend fun delete(id: Uuid) {
        client.delete(ProjectResource.ById(id = id))
    }
}