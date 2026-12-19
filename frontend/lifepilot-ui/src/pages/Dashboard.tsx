import { Link } from 'react-router-dom';
import { api } from '../services/api';
import { formatDate, formatMoney, formatWallClock } from '../services/format';
import { useAsync } from '../hooks/useAsync';

export default function Dashboard() {
  const tasks = useAsync(api.pendingTasks);
  const reminders = useAsync(api.upcomingReminders);
  const summary = useAsync(() => api.expenseSummary());
  const activity = useAsync(api.activity);

  return (
    <div className="page">
      <header className="page-header">
        <div>
          <h1>Good to see you 👋</h1>
          <p className="muted">Here is what is on your plate.</p>
        </div>
        <Link to="/assistant" className="btn primary">Ask LifePilot</Link>
      </header>

      <div className="stats">
        <div className="stat card">
          <span className="muted">Open tasks</span>
          <strong>{tasks.data?.length ?? '–'}</strong>
        </div>
        <div className="stat card">
          <span className="muted">Upcoming reminders</span>
          <strong>{reminders.data?.length ?? '–'}</strong>
        </div>
        <div className="stat card">
          <span className="muted">Spent this month</span>
          <strong>{summary.data ? formatMoney(summary.data.total, summary.data.currency) : '–'}</strong>
        </div>
      </div>

      <div className="grid-2">
        <section className="card">
          <h2>Open tasks</h2>
          {tasks.error && <p className="error">{tasks.error}</p>}
          {tasks.data?.length === 0 && <p className="muted">No open tasks. 🎉</p>}
          <ul className="list">
            {tasks.data?.slice(0, 6).map((t) => (
              <li key={t.id}>
                <span>{t.title}</span>
                <span className="muted">{formatDate(t.dueDate)}</span>
              </li>
            ))}
          </ul>
        </section>

        <section className="card">
          <h2>Upcoming reminders</h2>
          {reminders.error && <p className="error">{reminders.error}</p>}
          {reminders.data?.length === 0 && <p className="muted">Nothing scheduled.</p>}
          <ul className="list">
            {reminders.data?.slice(0, 6).map((r) => (
              <li key={r.id}>
                <span>{r.title}</span>
                <span className="muted">{formatWallClock(r.reminderTime)}</span>
              </li>
            ))}
          </ul>
        </section>
      </div>

      <section className="card">
        <h2>Recent activity</h2>
        {activity.data?.length === 0 && <p className="muted">No activity yet. Try the assistant!</p>}
        <ul className="list">
          {activity.data?.map((a, i) => (
            <li key={i}>
              <span>
                <span className={`badge ${a.type.toLowerCase()}`}>{a.type}</span> {a.title}
              </span>
              <span className="muted">{a.detail}</span>
            </li>
          ))}
        </ul>
      </section>
    </div>
  );
}
