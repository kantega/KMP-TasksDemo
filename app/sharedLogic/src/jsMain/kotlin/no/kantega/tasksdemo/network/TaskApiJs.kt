package no.kantega.tasksdemo.network

import kotlinx.coroutines.promise
import kotlin.js.Promise
import kotlin.uuid.Uuid

@JsExport
class TaskApiJs {

    private val api = TaskApi(sharedApiClient)

    fun create(projectId: String, dto : CreateTaskRequest): Promise<TaskResponse> = apiScope.promise {
        api.create(Uuid.parse(projectId), dto.toInternal()).toJs()
    }

    fun update(taskId: String, dto: UpdateTaskRequest): Promise<TaskResponse> = apiScope.promise {
        api.update(Uuid.parse(taskId), dto.toInternal()).toJs()
    }

    fun getAll(projectId: String): Promise<Array<TaskResponse>> = apiScope.promise {
        api.getByProject(Uuid.parse(projectId)).map { it.toJs() }.toTypedArray()
    }

    fun get(taskId: String): Promise<TaskResponse?> = apiScope.promise {
        api.get(Uuid.parse(taskId))?.toJs()
    }
}
