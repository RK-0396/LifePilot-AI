export type TaskStatus = 'PENDING' | 'IN_PROGRESS' | 'COMPLETED';

export interface Task {
  id: string;
  title: string;
  description: string | null;
  dueDate: string | null;
  status: TaskStatus;
  createdAt: string;
  completedAt: string | null;
}

export interface TaskInput {
  title: string;
  description?: string | null;
  dueDate?: string | null;
  status?: TaskStatus | null;
}

export interface Reminder {
  id: string;
  title: string;
  reminderTime: string;
  notified: boolean;
  notifiedAt: string | null;
  createdAt: string;
}

export interface Note {
  id: string;
  title: string | null;
  content: string;
  createdAt: string;
}

export interface Expense {
  id: string;
  amount: number;
  category: string | null;
  description: string | null;
  expenseDate: string;
  createdAt: string;
}

export interface ExpenseSummary {
  month: string;
  currency: string;
  total: number;
  count: number;
  byCategory: { category: string; total: number }[];
}

export interface ChatMessage {
  id?: string;
  role: 'USER' | 'ASSISTANT';
  message: string;
  createdAt?: string;
}

export interface ActivityItem {
  type: 'TASK' | 'REMINDER' | 'NOTE' | 'EXPENSE';
  title: string;
  detail: string;
  createdAt: string;
}
