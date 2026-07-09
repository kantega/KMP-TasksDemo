package no.kantega.tasksdemo.network

import no.kantega.tasksdemo.dtos.ProjectDto

@JsExport
data class CreateProjectRequest(val name: String, val description: String)
internal fun CreateProjectRequest.toInternal() = ProjectDto.CreateRequest(name, description)

@JsExport
data class UpdateProjectRequest(val name: String? = null, val description: String? = null)
internal fun UpdateProjectRequest.toInternal() = ProjectDto.UpdateRequest(name, description)

@JsExport
data class ProjectResponse(val id: String, val name: String, val description: String)
internal fun ProjectDto.Response.toJs() = ProjectResponse(id.toString(), name, description)
