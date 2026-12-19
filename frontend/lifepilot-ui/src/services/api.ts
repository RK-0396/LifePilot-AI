import type {
  ActivityItem,
  ChatMessage,
  Expense,
  ExpenseSummary,
  Note,
  Reminder,
  Task,
  TaskInput,
} from '../types';

const BASE_URL = import.meta.env.VITE_API_BASE_URL ?? '/api/v1';

async function request<T>(path: string, init?: RequestInit): Promise<T> {
  const response = await fetch(`${BASE_URL}${path}`, {
    headers: { 'Content-Type': 'application/json' },
    ...init,
  });
  if (!response.ok) {
    let detail = response.statusText;
    try {
      const body = await response.json();
      detail = body.detail ?? JSON.stringify(body);
    } catch {
      // keep status text
    }
    throw new Error(detail);
  }
  if (response.status === 204) {
    return undefined as T;
  }
  return response.json() as Promise<T>;
}

const json = (body: unknown) => JSON.stringify(body);

export const api = {
  chat: (message: string) =>
    request<{ response: string }>('/assistant/chat', { method: 'POST', body: json({ message }) }),
  chatHistory: () => request<ChatMessage[]>('/assistant/history'),

  tasks: () => request<Task[]>('/tasks'),
  pendingTasks: () => request<Task[]>('/tasks/pending'),
  createTask: (task: TaskInput) => request<Task>('/tasks', { method: 'POST', body: json(task) }),
  updateTask: (id: string, task: TaskInput) =>
    request<Task>(`/tasks/${id}`, { method: 'PUT', body: json(task) }),
  completeTask: (id: string) => request<Task>(`/tasks/${id}/complete`, { method: 'PATCH' }),
  deleteTask: (id: string) => request<void>(`/tasks/${id}`, { method: 'DELETE' }),

  reminders: () => request<Reminder[]>('/reminders'),
  upcomingReminders: () => request<Reminder[]>('/reminders/upcoming'),
  reminderNotifications: (minutes = 60) =>
    request<Reminder[]>(`/reminders/notifications?minutes=${minutes}`),
  createReminder: (title: string, reminderTime: string) =>
    request<Reminder>('/reminders', { method: 'POST', body: json({ title, reminderTime }) }),
  deleteReminder: (id: string) => request<void>(`/reminders/${id}`, { method: 'DELETE' }),

  notes: (q?: string) => request<Note[]>(`/notes${q ? `?q=${encodeURIComponent(q)}` : ''}`),
  createNote: (title: string, content: string) =>
    request<Note>('/notes', { method: 'POST', body: json({ title, content }) }),
  deleteNote: (id: string) => request<void>(`/notes/${id}`, { method: 'DELETE' }),

  expenses: (month?: string) => request<Expense[]>(`/expenses${month ? `?month=${month}` : ''}`),
  expenseSummary: (month?: string) =>
    request<ExpenseSummary>(`/expenses/summary${month ? `?month=${month}` : ''}`),
  createExpense: (expense: {
    amount: number;
    category?: string;
    description?: string;
    expenseDate?: string;
  }) => request<Expense>('/expenses', { method: 'POST', body: json(expense) }),

  activity: () => request<ActivityItem[]>('/activity'),
};
