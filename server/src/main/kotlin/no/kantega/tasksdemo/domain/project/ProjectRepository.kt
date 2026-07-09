package no.kantega.tasksdemo.domain.project

import no.kantega.tasksdemo.dtos.ProjectDto
import no.kantega.tasksdemo.plugins.NotFoundException
import org.jetbrains.exposed.v1.jdbc.transactions.suspendTransaction
import kotlin.uuid.Uuid

interface ProjectRepository {

    suspend fun create(request: ProjectDto.CreateRequest): ProjectDto.Response
    suspend fun update(id: Uuid, request: ProjectDto.UpdateRequest): ProjectDto.Response
    suspend fun delete(id: Uuid)
    suspend fun getAll(): List<ProjectDto.Response>
    suspend fun getById(id: Uuid): ProjectDto.Response?

}

class ProjectRepositoryImpl : ProjectRepository {
    override suspend fun create(request: ProjectDto.CreateRequest): ProjectDto.Response = suspendTransaction {
        val project = Project.new {
            name = request.name
            description = request.description
        }
        project.toDto()
    }

    override suspend fun update(id: Uuid, request: ProjectDto.UpdateRequest): ProjectDto.Response = suspendTransaction {
        val project = Project.findById(id)
        if (project != null) {
            request.name?.let { project.name = it }
            request.description?.let { project.description = it }
            return@suspendTransaction project.toDto()
        }
        throw NotFoundException("Project with id $id does not exist")
    }

    override suspend fun delete(id: Uuid) = suspendTransaction {
        Project.findById(id)?.delete()
        Unit
    }

    override suspend fun getAll(): List<ProjectDto.Response> = suspendTransaction {
        Project.all().map { it.toDto() }
    }

    override suspend fun getById(id: Uuid): ProjectDto.Response? = suspendTransaction {
        Project.findById(id)?.toDto()
    }

}