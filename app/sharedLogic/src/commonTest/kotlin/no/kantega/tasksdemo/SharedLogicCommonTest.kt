package no.kantega.tasksdemo

import no.kantega.tasksdemo.dtos.ProjectDto
import no.kantega.tasksdemo.dtos.TaskDto
import no.kantega.tasksdemo.network.apiJson
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.uuid.Uuid

class SharedLogicCommonTest {

    @Test
    fun roundTripsProjectResponseWithUuid() {
        val id = Uuid.parse("11111111-1111-1111-1111-111111111111")
        val original = ProjectDto.Response(id = id, name = "Demo", description = "A project")

        val decoded = apiJson.decodeFromString<ProjectDto.Response>(apiJson.encodeToString(original))

        assertEquals(original, decoded)
    }

    @Test
    fun ignoresUnknownKeys() {
        // The server may add fields the client doesn't know about; decoding must not fail.
        val json = """{"id":"$SAMPLE_UUID","name":"Demo","description":"d","extra":true}"""

        val decoded = apiJson.decodeFromString<ProjectDto.Response>(json)

        assertEquals("Demo", decoded.name)
    }

    @Test
    fun omittedUpdateFieldsDecodeAsNull() {
        // Partial updates send only the changed fields; the rest must default to null.
        val decoded = apiJson.decodeFromString<ProjectDto.UpdateRequest>("""{"name":"Renamed"}""")

        assertEquals("Renamed", decoded.name)
        assertNull(decoded.description)
    }

    @Test
    fun roundTripsTaskDeadlineAsLocalDateTime() {
        val id = Uuid.parse(SAMPLE_UUID)
        val original = TaskDto.Response(
            id = id,
            projectId = id,
            title = "Write tests",
            deadline = kotlinx.datetime.LocalDateTime.parse("2026-01-02T03:04:05"),
            isCompleted = false,
        )

        val decoded = apiJson.decodeFromString<TaskDto.Response>(apiJson.encodeToString(original))

        assertEquals(original, decoded)
    }

    private companion object {
        const val SAMPLE_UUID = "22222222-2222-2222-2222-222222222222"
    }
}
