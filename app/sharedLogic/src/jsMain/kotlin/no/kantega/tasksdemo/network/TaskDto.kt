package no.kantega.tasksdemo.network

import kotlinx.datetime.LocalDateTime
import no.kantega.tasksdemo.dtos.TaskDto

@JsExport
data class CreateTaskRequest(val title: String, val deadline: String)
internal fun CreateTaskRequest.toInternal(): TaskDto.CreateRequest {
    val time = LocalDateTime.parse(deadline)
    return TaskDto.CreateRequest(title, time)
}
@JsExport
data class UpdateTaskRequest(val title: String? = null, val deadline: String? = null, val isCompleted: Boolean? = null)
internal fun UpdateTaskRequest.toInternal(): TaskDto.UpdateRequest {
    val time = deadline?.let { LocalDateTime.parse(deadline) }
    return TaskDto.UpdateRequest(title, time, isCompleted)
}


@JsExport
data class TaskResponse(val id: String, val title: String, val deadline: String, val isCompleted: Boolean)
internal fun TaskDto.Response.toJs() = TaskResponse(id.toString(), title, deadline.toString(), isCompleted)