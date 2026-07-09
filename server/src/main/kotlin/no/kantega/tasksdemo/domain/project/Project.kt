package no.kantega.tasksdemo.domain.project

import no.kantega.tasksdemo.domain.task.Task
import no.kantega.tasksdemo.domain.task.TaskTable
import no.kantega.tasksdemo.domain.task.toDto
import no.kantega.tasksdemo.dtos.ProjectDto
import org.jetbrains.exposed.v1.core.dao.id.EntityID
import org.jetbrains.exposed.v1.core.dao.id.UuidTable
import org.jetbrains.exposed.v1.dao.UuidEntity
import org.jetbrains.exposed.v1.dao.UuidEntityClass
import kotlin.uuid.Uuid

object ProjectTable : UuidTable() {
    val name = varchar("name", 255)
    val description = text("description")
}

class Project(id: EntityID<Uuid>) : UuidEntity(id) {
    var name by ProjectTable.name
    var description by ProjectTable.description

    companion object : UuidEntityClass<Project>(ProjectTable)
}

fun Project.toDto(): ProjectDto.Response =
    ProjectDto.Response(id = id.value, name = name, description = description)