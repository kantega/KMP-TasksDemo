package no.kantega.tasksdemo.network

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.resources.get
import io.ktor.client.plugins.resources.post
import io.ktor.client.plugins.resources.put
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import no.kantega.tasksdemo.dtos.TaskDto
import no.kantega.tasksdemo.resources.ProjectResource
import no.kantega.tasksdemo.resources.TaskResource
import kotlin.uuid.Uuid

class TaskApi(private val client: HttpClient = defaultApiClient()) {

    suspend fun create(projectId: Uuid, dto: TaskDto.CreateRequest) : TaskDto.Response {
        return client.post(ProjectResource.ById.Tasks(ProjectResource.ById(id = projectId))) {
            contentType(ContentType.Application.Json)
            setBody(dto)
        }.body()
    }

    suspend fun update(id: Uuid, dto: TaskDto.UpdateRequest) : TaskDto.Response {
        return client.put(TaskResource.ById(id = id)) {
            contentType(ContentType.Application.Json)
            setBody(dto)
        }.body()
    }

    suspend fun getByProject(projectId: Uuid) : List<TaskDto.Response> {
        return client.get(ProjectResource.ById.Tasks(ProjectResource.ById(id = projectId))).body()
    }

    suspend fun get(id: Uuid) : TaskDto.Response? = nullOn404 {
        client.get(TaskResource.ById(id = id)).body()
    }

}