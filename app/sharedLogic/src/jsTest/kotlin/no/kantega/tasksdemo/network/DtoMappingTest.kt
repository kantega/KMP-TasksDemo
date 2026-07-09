package no.kantega.tasksdemo.network

import kotlinx.datetime.LocalDateTime
import no.kantega.tasksdemo.dtos.ProjectDto
import no.kantega.tasksdemo.dtos.TaskDto
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.uuid.Uuid

class DtoMappingTest {

    @Test
    fun projectResponseToJsStringifiesUuid() {
        val id = Uuid.parse("11111111-1111-1111-1111-111111111111")
        val js = ProjectDto.Response(id = id, name = "Demo", description = "d").toJs()

        assertEquals(id.toString(), js.id)
        assertEquals("Demo", js.name)
        assertEquals("d", js.description)
    }

    @Test
    fun createProjectRequestMapsToInternal() {
        val internal = CreateProjectRequest(name = "N", description = "D").toInternal()

        assertEquals(ProjectDto.CreateRequest("N", "D"), internal)
    }

    @Test
    fun updateProjectRequestPassesNullsThroughForPartialUpdate() {
        val internal = UpdateProjectRequest(name = "Renamed").toInternal()

        assertEquals("Renamed", internal.name)
        assertNull(internal.description)
    }

    @Test
    fun createTaskRequestParsesDeadline() {
        val internal = CreateTaskRequest(title = "T", deadline = "2026-01-02T03:04:05").toInternal()

        assertEquals("T", internal.title)
        assertEquals(LocalDateTime.parse("2026-01-02T03:04:05"), internal.deadline)
    }

    @Test
    fun updateTaskRequestParsesDeadlineOnlyWhenPresent() {
        assertNull(UpdateTaskRequest().toInternal().deadline)

        val withDeadline = UpdateTaskRequest(deadline = "2026-01-02T03:04:05").toInternal()
        assertEquals(LocalDateTime.parse("2026-01-02T03:04:05"), withDeadline.deadline)
    }

    @Test
    fun taskResponseToJsStringifiesUuidAndDeadline() {
        val id = Uuid.parse("22222222-2222-2222-2222-222222222222")
        val deadline = LocalDateTime.parse("2026-01-02T03:04:05")
        val js = TaskDto.Response(
            id = id,
            projectId = id,
            title = "Write tests",
            deadline = deadline,
            isCompleted = true,
        ).toJs()

        assertEquals(id.toString(), js.id)
        assertEquals("Write tests", js.title)
        assertEquals(deadline.toString(), js.deadline)
        assertEquals(true, js.isCompleted)
    }
}
