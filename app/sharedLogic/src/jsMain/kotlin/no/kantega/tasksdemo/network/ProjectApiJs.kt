package no.kantega.tasksdemo.network

import kotlinx.coroutines.promise
import kotlin.js.Promise
import kotlin.uuid.Uuid

@JsExport
class ProjectApiJs {

    private val api = ProjectApi(sharedApiClient)

    fun create(dto : CreateProjectRequest): Promise<ProjectResponse> = apiScope.promise {
        api.create(dto.toInternal()).toJs()
    }

    fun update(projectId: String, dto: UpdateProjectRequest): Promise<ProjectResponse> = apiScope.promise {
        api.update(Uuid.parse(projectId), dto.toInternal()).toJs()
    }

    fun getAll(): Promise<Array<ProjectResponse>> = apiScope.promise {
        api.getAll().map { it.toJs() }.toTypedArray()
    }

    fun get(projectId: String): Promise<ProjectResponse?> = apiScope.promise {
        api.get(Uuid.parse(projectId))?.toJs()
    }

    fun delete(projectId: String): Promise<Unit> = apiScope.promise {
        api.delete(Uuid.parse(projectId))
    }
}
