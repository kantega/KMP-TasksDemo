import type {TaskResponse} from "sharedLogic";

/** A task is overdue when it is not completed and its deadline is in the past. */
export function isOverdue(task: TaskResponse): boolean {
	if (task.isCompleted) return false;
	return new Date(task.deadline).getTime() < Date.now();
}

/** Format an ISO local date-time for display. */
export function formatDeadline(deadline: string): string {
	const date = new Date(deadline);
	if (Number.isNaN(date.getTime())) return deadline;
	return date.toLocaleString(undefined, {
		year: "numeric",
		month: "short",
		day: "numeric",
		hour: "2-digit",
		minute: "2-digit",
	});
}

/** Value for a datetime-local input (`YYYY-MM-DDTHH:mm`), defaulting a week out. */
export function defaultDeadlineInput(): string {
	const d = new Date();
	d.setDate(d.getDate() + 7);
	const pad = (n: number) => String(n).padStart(2, "0");
	return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}T${pad(
		d.getHours(),
	)}:${pad(d.getMinutes())}`;
}

/** Convert a datetime-local input value to the LocalDateTime the API expects. */
export function toLocalDateTime(inputValue: string): string {
	// datetime-local gives "YYYY-MM-DDTHH:mm"; append seconds for LocalDateTime.
	return inputValue.length === 16 ? `${inputValue}:00` : inputValue;
}
