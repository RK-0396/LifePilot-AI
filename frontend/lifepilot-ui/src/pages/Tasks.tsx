import { FormEvent, useState } from 'react';
import { api } from '../services/api';
import { formatDate } from '../services/format';
import { useAsync } from '../hooks/useAsync';
import type { TaskStatus } from '../types';

export default function Tasks() {
  const { data: tasks, error, reload } = useAsync(api.tasks);
  const [title, setTitle] = useState('');
  const [dueDate, setDueDate] = useState('');
  const [description, setDescription] = useState('');
  const [filter, setFilter] = useState<'ALL' | TaskStatus>('ALL');
  const [actionError, setActionError] = useState<string | null>(null);
  const [saving, setSaving] = useState(false);

  const run = async (action: () => Promise<unknown>) => {
    try {
      await action();
      setActionError(null);
      await reload();
    } catch (e) {
      setActionError(e instanceof Error ? e.message : String(e));
    }
  };

  const onSubmit = (e: FormEvent) => {
    e.preventDefault();
    if (!title.trim() || saving) return;
    setSaving(true);
    void run(async () => {
      await api.createTask({ title, description: description || null, dueDate: dueDate || null });
      setTitle('');
      setDescription('');
      setDueDate('');
    }).finally(() => setSaving(false));
  };

  const visible = tasks?.filter((t) => filter === 'ALL' || t.status === filter) ?? [];

  return (
    <div className="page">
      <header className="page-header">
        <h1>Tasks</h1>
        <select value={filter} onChange={(e) => setFilter(e.target.value as typeof filter)}>
          <option value="ALL">All</option>
          <option value="PENDING">Pending</option>
          <option value="IN_PROGRESS">In progress</option>
          <option value="COMPLETED">Completed</option>
        </select>
      </header>

      <form className="card form-row" onSubmit={onSubmit}>
        <input placeholder="Task title" value={title} onChange={(e) => setTitle(e.target.value)} />
        <input
          placeholder="Description (optional)"
          value={description}
          onChange={(e) => setDescription(e.target.value)}
        />
        <input type="date" value={dueDate} onChange={(e) => setDueDate(e.target.value)} />
        <button className="btn primary" type="submit" disabled={saving}>Add task</button>
      </form>

      {(error || actionError) && <p className="error">{error ?? actionError}</p>}

      <section className="card">
        {visible.length === 0 && <p className="muted">No tasks.</p>}
        <ul className="list">
          {visible.map((t) => (
            <li key={t.id} className={t.status === 'COMPLETED' ? 'done' : ''}>
              <div>
                <strong>{t.title}</strong>
                {t.description && <div className="muted small">{t.description}</div>}
              </div>
              <div className="row-actions">
                <span className="muted">{formatDate(t.dueDate)}</span>
                <span className={`badge ${t.status.toLowerCase()}`}>{t.status.replace('_', ' ')}</span>
                {t.status !== 'COMPLETED' && (
                  <button className="btn small" onClick={() => void run(() => api.completeTask(t.id))}>
                    Complete
                  </button>
                )}
                <button className="link danger" onClick={() => void run(() => api.deleteTask(t.id))}>
                  Delete
                </button>
              </div>
            </li>
          ))}
        </ul>
      </section>
    </div>
  );
}
