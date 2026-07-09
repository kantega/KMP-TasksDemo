package no.kantega.tasksdemo.domain.task

import no.kantega.tasksdemo.domain.project.Project
import no.kantega.tasksdemo.dtos.TaskDto
import no.kantega.tasksdemo.plugins.NotFoundException
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.jdbc.transactions.suspendTransaction
import kotlin.uuid.Uuid

interface TaskRepository {
    suspend fun create(projectId: Uuid, request: TaskDto.CreateRequest): TaskDto.Response
    suspend fun update(id: Uuid, request: TaskDto.UpdateRequest): TaskDto.Response
    suspend fun getAllByProject(projectId: Uuid): List<TaskDto.Response>
    suspend fun findById(id: Uuid): TaskDto.Response?
    suspend fun delete(id: Uuid)
    
}

class TaskRepositoryImpl : TaskRepository {
    override suspend fun create(projectId: Uuid, request: TaskDto.CreateRequest): TaskDto.Response = suspendTransaction {
        val project = Project.findById(projectId)
        if (project != null) {
            val task = Task.new {
                this.projectId = project.id
                title = request.title
                deadline = request.deadline
                isCompleted = false
            }
            return@suspendTransaction task.toDto()
        }
        throw NotFoundException("Project with id $projectId not found")
    }

    override suspend fun getAllByProject(projectId: Uuid): List<TaskDto.Response> = suspendTransaction {
        Task.find { TaskTable.projectId eq projectId }.map { it.toDto() }
    }

    override suspend fun findById(id: Uuid): TaskDto.Response? = suspendTransaction {
        Task.findById(id)?.toDto()
    }

    override suspend fun delete(id: Uuid) = suspendTransaction {
        Task.findById(id)?.delete()
        Unit
    }

    override suspend fun update(
        id: Uuid,
        request: TaskDto.UpdateRequest
    ): TaskDto.Response = suspendTransaction {
        val task = Task.findById(id)
        if (task != null) {
            request.title?.let { task.title = it}
            request.deadline?.let { task.deadline = it}
            request.isCompleted?.let { task.isCompleted = it}
            return@suspendTransaction task.toDto()

        }
        throw NotFoundException("Task with id $id not found")
    }


}