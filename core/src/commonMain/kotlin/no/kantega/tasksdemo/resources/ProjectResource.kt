package no.kantega.tasksdemo.resources

import io.ktor.resources.Resource
import kotlinx.serialization.Serializable
import kotlin.uuid.Uuid

@Serializable
@Resource("project")
data class ProjectResource(val api: Api = Api()) {

    @Serializable
    @Resource("{id}")
    data class ById(val project: ProjectResource = ProjectResource(), val id: Uuid) {

        @Serializable
        @Resource("tasks")
        data class Tasks(val byId: ById )

    }


}
