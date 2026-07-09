package no.kantega.tasksdemo.domain.task

import no.kantega.tasksdemo.domain.project.ProjectTable
import no.kantega.tasksdemo.dtos.TaskDto
import org.jetbrains.exposed.v1.core.ReferenceOption
import org.jetbrains.exposed.v1.core.dao.id.EntityID
import org.jetbrains.exposed.v1.core.dao.id.IdTable
import org.jetbrains.exposed.v1.core.dao.id.UuidTable
import org.jetbrains.exposed.v1.dao.IntEntity
import org.jetbrains.exposed.v1.dao.UuidEntity
import org.jetbrains.exposed.v1.dao.UuidEntityClass
import org.jetbrains.exposed.v1.datetime.datetime
import kotlin.uuid.Uuid

object TaskTable : UuidTable() {
    val projectId = reference("project_id", ProjectTable)
    val title = varchar("title", 100)
    val deadline = datetime("deadline")
    val isCompleted = bool("isCompleted")
}

class Task(id: EntityID<Uuid>) : UuidEntity(id) {
    var projectId by TaskTable.projectId
    var title by TaskTable.title
    var deadline by TaskTable.deadline
    var isCompleted by TaskTable.isCompleted

    companion object : UuidEntityClass<Task>(TaskTable)
}

fun Task.toDto() =
    TaskDto.Response(id = id.value, projectId = projectId.value, title = title, deadline = deadline, isCompleted = isCompleted)