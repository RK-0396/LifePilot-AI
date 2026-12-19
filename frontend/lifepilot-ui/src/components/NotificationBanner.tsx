import { useEffect, useState } from 'react';
import { api } from '../services/api';
import type { Reminder } from '../types';

const POLL_MS = 30_000;
const DISMISSED_KEY = 'lifepilot.dismissedReminders';

export default function NotificationBanner() {
  const [items, setItems] = useState<Reminder[]>([]);
  const [dismissed, setDismissed] = useState<string[]>(() =>
    JSON.parse(localStorage.getItem(DISMISSED_KEY) ?? '[]'),
  );

  useEffect(() => {
    const poll = () => api.reminderNotifications(60).then(setItems).catch(() => undefined);
    void poll();
    const timer = setInterval(poll, POLL_MS);
    return () => clearInterval(timer);
  }, []);

  const dismiss = (id: string) => {
    const next = [...dismissed, id].slice(-100);
    setDismissed(next);
    localStorage.setItem(DISMISSED_KEY, JSON.stringify(next));
  };

  const visible = items.filter((r) => !dismissed.includes(r.id));
  if (visible.length === 0) return null;

  return (
    <div className="notifications">
      {visible.map((r) => (
        <div key={r.id} className="notification">
          <span>⏰ Reminder: <strong>{r.title}</strong></span>
          <button className="link" onClick={() => dismiss(r.id)}>Dismiss</button>
        </div>
      ))}
    </div>
  );
}
