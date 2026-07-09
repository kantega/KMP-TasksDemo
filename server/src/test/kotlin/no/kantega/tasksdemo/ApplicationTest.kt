package no.kantega.tasksdemo

import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.client.call.body
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.testing.ApplicationTestBuilder
import io.ktor.server.testing.testApplication
import kotlinx.datetime.LocalDateTime
import no.kantega.tasksdemo.dtos.ProjectDto
import no.kantega.tasksdemo.dtos.TaskDto
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.uuid.Uuid

class ApplicationTest {

    /** A JSON-aware client matching the server's ContentNegotiation setup. */
    private fun ApplicationTestBuilder.jsonClient() = createClient {
        install(ContentNegotiation) { json() }
    }

    private suspend fun ApplicationTestBuilder.createProject(
        name: String = "Test project",
        description: String = "desc",
    ): ProjectDto.Response =
        jsonClient().post("/api/project") {
            contentType(ContentType.Application.Json)
            setBody(ProjectDto.CreateRequest(name, description))
        }.body()

    @Test
    fun `create project returns 201 with the created project`() = testApplication {
        application { module() }
        val client = jsonClient()

        val response = client.post("/api/project") {
            contentType(ContentType.Application.Json)
            setBody(ProjectDto.CreateRequest("Alpha", "First project"))
        }

        assertEquals(HttpStatusCode.Created, response.status)
        val project: ProjectDto.Response = response.body()
        assertEquals("Alpha", project.name)
        assertEquals("First project", project.description)
    }

    @Test
    fun `list projects includes a created project`() = testApplication {
        application { module() }
        val created = createProject(name = "Listed project")

        val response = jsonClient().get("/api/project")
        assertEquals(HttpStatusCode.OK, response.status)

        val body: ProjectDto.Responses = response.body()
        assertTrue(body.projects.any { it.id == created.id && it.name == "Listed project" })
    }

    @Test
    fun `get project by id returns the project`() = testApplication {
        application { module() }
        val created = createProject(name = "Fetch me")

        val response = jsonClient().get("/api/project/${created.id}")
        assertEquals(HttpStatusCode.OK, response.status)
        assertEquals(created.id, response.body<ProjectDto.Response>().id)
    }

    @Test
    fun `get missing project returns 404`() = testApplication {
        application { module() }

        val response = jsonClient().get("/api/project/${Uuid.random()}")
        assertEquals(HttpStatusCode.NotFound, response.status)
    }

    @Test
    fun `update missing project returns 404 with error body`() = testApplication {
        application { module() }

        val response = jsonClient().put("/api/project/${Uuid.random()}") {
            contentType(ContentType.Application.Json)
            setBody(ProjectDto.UpdateRequest(name = "Nope"))
        }

        assertEquals(HttpStatusCode.NotFound, response.status)
        val bodyAsText = response.bodyAsText()
        assertTrue(bodyAsText.contains("does not exist"))
    }

    @Test
    fun `create task under a project, then list and complete it`() = testApplication {
        application { module() }
        val client = jsonClient()
        val project = createProject(name = "With tasks")

        // Create
        val deadline = LocalDateTime(2030, 1, 1, 12, 0)
        val createResponse = client.post("/api/project/${project.id}/tasks") {
            contentType(ContentType.Application.Json)
            setBody(TaskDto.CreateRequest(title = "Do the thing", deadline = deadline))
        }
        assertEquals(HttpStatusCode.Created, createResponse.status)
        val task: TaskDto.Response = createResponse.body()
        assertEquals("Do the thing", task.title)
        assertEquals(false, task.isCompleted)
        assertEquals(project.id, task.projectId)

        // List
        val listResponse = client.get("/api/project/${project.id}/tasks")
        assertEquals(HttpStatusCode.OK, listResponse.status)
        val tasks: List<TaskDto.Response> = listResponse.body()
        assertTrue(tasks.any { it.id == task.id })

        // Complete
        val updateResponse = client.put("/api/tasks/${task.id}") {
            contentType(ContentType.Application.Json)
            setBody(TaskDto.UpdateRequest(isCompleted = true))
        }
        assertEquals(HttpStatusCode.OK, updateResponse.status)
        assertEquals(true, updateResponse.body<TaskDto.Response>().isCompleted)
    }

    @Test
    fun `create task under a missing project returns 404`() = testApplication {
        application { module() }

        val response = jsonClient().post("/api/project/${Uuid.random()}/tasks") {
            contentType(ContentType.Application.Json)
            setBody(TaskDto.CreateRequest(title = "Orphan", deadline = LocalDateTime(2030, 1, 1, 0, 0)))
        }

        assertEquals(HttpStatusCode.NotFound, response.status)
    }

    @Test
    fun `update missing task returns 404`() = testApplication {
        application { module() }

        val response = jsonClient().put("/api/tasks/${Uuid.random()}") {
            contentType(ContentType.Application.Json)
            setBody(TaskDto.UpdateRequest(title = "Nope"))
        }

        assertEquals(HttpStatusCode.NotFound, response.status)
    }
}
