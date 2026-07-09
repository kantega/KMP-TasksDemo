import {
	Box,
	Button,
	Card,
	Flex,
	Heading,
	Input,
	Spinner,
	Stack,
	Text,
	Textarea,
} from "@chakra-ui/react";
import { createFileRoute, Link } from "@tanstack/react-router";
import { useState } from "react";
import {
	useCreateProject,
	useDeleteProject,
	useProjects,
} from "../api/queries";
import {CreateProjectRequest, type ProjectResponse} from "sharedLogic";

export const Route = createFileRoute("/")({ component: ProjectsPage });

function ProjectsPage() {
	const { data: projects, isLoading, isError } = useProjects();

	return (
		<Stack gap={8}>
			<Box>
				<Heading size="2xl">Projects</Heading>
				<Text color="fg.muted">Create projects and track their tasks.</Text>
			</Box>

			<NewProjectForm />

			{isLoading && (
				<Flex justify="center" py={10}>
					<Spinner />
				</Flex>
			)}

			{isError && <Text color="red.500">Failed to load projects.</Text>}

			{projects && projects.length === 0 && (
				<Text color="fg.muted">No projects yet. Create one above.</Text>
			)}

			<Stack gap={4}>
				{projects?.map((project) => (
					<ProjectCard key={project.id} project={project} />
				))}
			</Stack>
		</Stack>
	);
}

function NewProjectForm() {
	const [name, setName] = useState("");
	const [description, setDescription] = useState("");
	const createProject = useCreateProject();

	function handleSubmit(e: React.FormEvent) {
		e.preventDefault();
		const trimmed = name.trim();
		if (!trimmed) return;
		createProject.mutate(
			new CreateProjectRequest(trimmed, description.trim()),
			{
				onSuccess: () => {
					setName("");
					setDescription("");
				},
			},
		);
	}

	return (
		<Card.Root>
			<Card.Body>
				<form onSubmit={handleSubmit}>
					<Stack gap={3}>
						<Heading size="md">New project</Heading>
						<Input
							placeholder="Project name"
							value={name}
							onChange={(e) => setName(e.target.value)}
						/>
						<Textarea
							placeholder="Description (optional)"
							value={description}
							onChange={(e) => setDescription(e.target.value)}
						/>
						<Box>
							<Button
								type="submit"
								colorPalette="teal"
								loading={createProject.isPending}
								disabled={!name.trim()}
							>
								Create project
							</Button>
						</Box>
					</Stack>
				</form>
			</Card.Body>
		</Card.Root>
	);
}

function ProjectCard({ project }: { project: ProjectResponse }) {
	const deleteProject = useDeleteProject();

	return (
		<Card.Root>
			<Card.Body>
				<Flex justify="space-between" align="flex-start" gap={4}>
					<Box>
						<Heading size="lg">
							<Link
								to="/projects/$projectId"
								params={{ projectId: project.id }}
							>
								{project.name}
							</Link>
						</Heading>
						{project.description && (
							<Text color="fg.muted" mt={1}>
								{project.description}
							</Text>
						)}
					</Box>
					<Button
						variant="outline"
						colorPalette="red"
						size="sm"
						loading={deleteProject.isPending}
						onClick={() => deleteProject.mutate(project.id)}
					>
						Delete
					</Button>
				</Flex>
			</Card.Body>
		</Card.Root>
	);
}
