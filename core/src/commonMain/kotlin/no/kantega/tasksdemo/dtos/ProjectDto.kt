package no.kantega.tasksdemo.dtos

import kotlinx.serialization.Serializable
import kotlin.uuid.Uuid


object ProjectDto {

    @Serializable
    data class CreateRequest(val name: String, val description: String)

    @Serializable
    data class UpdateRequest(val name: String? = null, val description: String? = null)

    @Serializable
    data class Response(val id: Uuid, val name: String, val description: String)

    @Serializable
    data class Responses(val projects: List<Response>)

}