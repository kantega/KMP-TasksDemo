// API client.
//
// Delegates to the exported KMP client classes from `sharedLogic`
// (ProjectApiJs / TaskApiJs), which talk to the Ktor backend. The functions
// here map the generated Kotlin response classes into the plain TS types in
// `./types` so the rest of the app never touches the generated module.

import {
	CreateProjectRequest,
	CreateTaskRequest,
	ProjectApiJs,
	type ProjectResponse,
	TaskApiJs,
	type TaskResponse,
	UpdateTaskRequest,
} from "sharedLogic";

// Instantiate lazily so the generated module (which sets up a browser HTTP
// client) is only constructed on the client, never during SSR import.
let _projectApi: ProjectApiJs | null = null;
let _taskApi: TaskApiJs | null = null;

function projectApi(): ProjectApiJs {
	_projectApi ??= new ProjectApiJs();
	return _projectApi;
}

function taskApi(): TaskApiJs {
	_taskApi ??= new TaskApiJs();
	return _taskApi;
}

// --- Mapping from generated classes to plain objects -----------------------
// --- Project endpoints -----------------------------------------------------

export async function listProjects(): Promise<ProjectResponse[]> {
	const projects =  await projectApi().getAll();
	return projects;
}

export async function getProject(id: string): Promise<ProjectResponse> {
	const project = await projectApi().get(id);
	if (!project) {
		throw new Error(`Project ${id} not found`);
	}
	return project;
}

export async function createProject(
	req: CreateProjectRequest,
): Promise<ProjectResponse> {
	return await projectApi().create(req);
}

export function deleteProject(id: string): Promise<void> {
	return projectApi().delete(id);
}

// --- Task endpoints --------------------------------------------------------

export async function listTasks(projectId: string): Promise<TaskResponse[]> {
	const tasks = await taskApi().getAll(projectId);
	return tasks;
}

export async function createTask(
	projectId: string,
	req: CreateTaskRequest,
): Promise<TaskResponse> {
	return await taskApi().create(projectId, req);
}

export async function updateTask(
	id: string,
	req: UpdateTaskRequest,
): Promise<TaskResponse> {
	return await taskApi().update(id, req);
}
