import {useMutation, useQuery, useQueryClient} from "@tanstack/react-query";
import {createProject, createTask, deleteProject, getProject, listProjects, listTasks, updateTask,} from "./client";
import type {CreateProjectRequest, CreateTaskRequest, UpdateTaskRequest} from "sharedLogic";


export const queryKeys = {
	projects: ["projects"] as const,
	project: (id: string) => ["projects", id] as const,
	tasks: (projectId: string) => ["projects", projectId, "tasks"] as const,
};

// --- Projects --------------------------------------------------------------

export function useProjects() {
	return useQuery({
		queryKey: queryKeys.projects,
		queryFn: listProjects,
	});
}

export function useProject(id: string) {
	return useQuery({
		queryKey: queryKeys.project(id),
		queryFn: () => getProject(id),
	});
}

export function useCreateProject() {
	const queryClient = useQueryClient();
	return useMutation({
		mutationFn: (req: CreateProjectRequest) => createProject(req),
		onSuccess: () => {
			queryClient.invalidateQueries({ queryKey: queryKeys.projects });
		},
	});
}

export function useDeleteProject() {
	const queryClient = useQueryClient();
	return useMutation({
		mutationFn: (id: string) => deleteProject(id),
		onSuccess: () => {
			queryClient.invalidateQueries({ queryKey: queryKeys.projects });
		},
	});
}

// --- Tasks -----------------------------------------------------------------

export function useTasks(projectId: string) {
	return useQuery({
		queryKey: queryKeys.tasks(projectId),
		queryFn: () => listTasks(projectId),
	});
}

export function useCreateTask(projectId: string) {
	const queryClient = useQueryClient();
	return useMutation({
		mutationFn: (req: CreateTaskRequest) => createTask(projectId, req),
		onSuccess: () => {
			queryClient.invalidateQueries({ queryKey: queryKeys.tasks(projectId) });
		},
	});
}

export function useUpdateTask(taskId: string) {
	const queryClient = useQueryClient();
	return useMutation({
		mutationFn: ({ id, req }: { id: string; req: UpdateTaskRequest }) =>
			updateTask(id, req),
		onSuccess: () => {
			queryClient.invalidateQueries({ queryKey: queryKeys.tasks(taskId) });
		},
	});
}
