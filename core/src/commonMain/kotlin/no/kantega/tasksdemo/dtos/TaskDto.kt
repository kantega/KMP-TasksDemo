package no.kantega.tasksdemo.dtos

import kotlinx.datetime.LocalDateTime
import kotlinx.serialization.Serializable
import kotlin.uuid.Uuid

object TaskDto {

    @Serializable
    data class CreateRequest(val title: String, val deadline: LocalDateTime)

    @Serializable
    data class UpdateRequest(val title: String? = null, val deadline: LocalDateTime? = null, val isCompleted: Boolean? = null)

    @Serializable
    data class Response(val id: Uuid, val projectId: Uuid, val title: String, val deadline: LocalDateTime, val isCompleted: Boolean)
}