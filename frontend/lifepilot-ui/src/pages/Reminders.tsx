import { FormEvent, useState } from 'react';
import { api } from '../services/api';
import { formatWallClock } from '../services/format';
import { useAsync } from '../hooks/useAsync';

export default function Reminders() {
  const { data: reminders, error, reload } = useAsync(api.reminders);
  const [title, setTitle] = useState('');
  const [time, setTime] = useState('');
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
    if (!title.trim() || !time || saving) return;
    setSaving(true);
    void run(async () => {
      await api.createReminder(title, time);
      setTitle('');
      setTime('');
    }).finally(() => setSaving(false));
  };

  return (
    <div className="page">
      <header className="page-header">
        <h1>Reminders</h1>
      </header>

      <form className="card form-row" onSubmit={onSubmit}>
        <input placeholder="Remind me to…" value={title} onChange={(e) => setTitle(e.target.value)} />
        <input type="datetime-local" value={time} onChange={(e) => setTime(e.target.value)} />
        <button className="btn primary" type="submit" disabled={saving}>Add reminder</button>
      </form>

      {(error || actionError) && <p className="error">{error ?? actionError}</p>}

      <section className="card">
        {reminders?.length === 0 && <p className="muted">No reminders.</p>}
        <ul className="list">
          {reminders?.map((r) => (
            <li key={r.id} className={r.notified ? 'done' : ''}>
              <strong>{r.title}</strong>
              <div className="row-actions">
                <span className="muted">{formatWallClock(r.reminderTime)}</span>
                <span className={`badge ${r.notified ? 'completed' : 'pending'}`}>
                  {r.notified ? 'Delivered' : 'Scheduled'}
                </span>
                <button className="link danger" onClick={() => void run(() => api.deleteReminder(r.id))}>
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
