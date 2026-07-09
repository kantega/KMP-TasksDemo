package no.kantega.tasksdemo.resources

import io.ktor.resources.Resource
import kotlinx.serialization.Serializable
import kotlin.uuid.Uuid

@Serializable
@Resource("tasks")
data class TaskResource(val api: Api = Api()) {

    @Serializable
    @Resource("{id}")
    data class ById(val task: TaskResource = TaskResource(), val id: Uuid)

}