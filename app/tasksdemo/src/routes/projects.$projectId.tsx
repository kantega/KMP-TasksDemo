import {
	Badge,
	Box,
	Button,
	Card,
	Checkbox,
	Flex,
	Heading,
	Input,
	Spinner,
	Stack,
	Text,
} from "@chakra-ui/react";
import { createFileRoute, Link } from "@tanstack/react-router";
import { useState } from "react";
import {
	defaultDeadlineInput,
	formatDeadline,
	isOverdue,
	toLocalDateTime,
} from "../api/dates";
import {
	useCreateTask,
	useProject,
	useTasks,
	useUpdateTask,
} from "../api/queries";
import {CreateTaskRequest, type TaskResponse, UpdateTaskRequest} from "sharedLogic";

export const Route = createFileRoute("/projects/$projectId")({
	component: ProjectDetailPage,
});

function ProjectDetailPage() {
	const {projectId} = Route.useParams();
	const {data: project, isLoading, isError} = useProject(projectId);
	const {data: tasks} = useTasks(projectId);

	if (isLoading) {
		return (
			<Flex justify="center" py={10}>
				<Spinner/>
			</Flex>
		);
	}

	if (isError || !project) {
		return (
			<Stack gap={4}>
				<Text color="red.500">Project not found.</Text>
				<Box>
					<Link to="/">← Back to projects</Link>
				</Box>
			</Stack>
		);
	}

	return (
		<Stack gap={8}>
			<Box>
				<Link to="/">← Back to projects</Link>
				<Heading size="2xl" mt={2}>
					{project.name}
				</Heading>
				{project.description && (
					<Text color="fg.muted">{project.description}</Text>
				)}
			</Box>

			<NewTaskForm projectId={projectId}/>

			<Stack gap={3}>
				<Heading size="md">Tasks</Heading>
				{tasks && tasks.length === 0 && (
					<Text color="fg.muted">No tasks yet. Add one above.</Text>
				)}
				{tasks?.map((task) => (
					<TaskRow key={task.id} projectId={projectId} task={task} />
				))}
			</Stack>
		</Stack>
	);
}

function NewTaskForm({projectId}: { projectId: string }) {
	const [title, setTitle] = useState("");
	const [deadline, setDeadline] = useState(defaultDeadlineInput);
	const createTask = useCreateTask(projectId);

	function handleSubmit(e: React.FormEvent) {
		e.preventDefault();
		const trimmed = title.trim();
		if (!trimmed || !deadline) return;
		createTask.mutate(new CreateTaskRequest(trimmed, toLocalDateTime(deadline)),
			{
				onSuccess: () => {
					setTitle("");
					setDeadline(defaultDeadlineInput());
				},
			},
		);
	}

	return (
		<Card.Root>
			<Card.Body>
				<form onSubmit={handleSubmit}>
					<Stack gap={3}>
						<Heading size="md">New task</Heading>
						<Input
							placeholder="Task title"
							value={title}
							onChange={(e) => setTitle(e.target.value)}
						/>
						<Input
							type="datetime-local"
							value={deadline}
							onChange={(e) => setDeadline(e.target.value)}
						/>
						<Box>
							<Button
								type="submit"
								colorPalette="teal"
								loading={createTask.isPending}
								disabled={!title.trim() || !deadline}
							>
								Add task
							</Button>
						</Box>
					</Stack>
				</form>
			</Card.Body>
		</Card.Root>
	);
}

function TaskRow({projectId, task}: { projectId: string; task: TaskResponse }) {
	const updateTask = useUpdateTask(projectId);
	const overdue = isOverdue(task);

	return (
		<Card.Root
			borderColor={overdue ? "red.400" : undefined}
			borderWidth={overdue ? "1px" : undefined}
		>
			<Card.Body>
				<Flex align="center" gap={3}>
					<Checkbox.Root
						checked={task.isCompleted}
						onCheckedChange={(e) =>
							updateTask.mutate({
								id: task.id,
								req: new UpdateTaskRequest(null, null, !!e.checked)
							})
						}
					>
						<Checkbox.HiddenInput />
						<Checkbox.Control />
					</Checkbox.Root>

					<Box flex="1">
						<Text
							fontWeight="medium"
							textDecoration={task.isCompleted ? "line-through" : undefined}
							color={task.isCompleted ? "fg.muted" : undefined}
						>
							{task.title}
						</Text>
						<Text fontSize="sm" color={overdue ? "red.500" : "fg.muted"}>
							Due {formatDeadline(task.deadline)}
						</Text>
					</Box>

					<Flex gap={2}>
						{task.isCompleted && <Badge colorPalette="green">Done</Badge>}
						{overdue && <Badge colorPalette="red">Overdue</Badge>}
					</Flex>
				</Flex>
			</Card.Body>
		</Card.Root>
	);
}
