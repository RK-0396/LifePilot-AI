import { FormEvent, useState } from 'react';
import { api } from '../services/api';
import { formatDateTime } from '../services/format';
import { useAsync } from '../hooks/useAsync';

export default function Notes() {
  const [query, setQuery] = useState('');
  const { data: notes, error, reload } = useAsync(() => api.notes(query), [query]);
  const [title, setTitle] = useState('');
  const [content, setContent] = useState('');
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
    if (!content.trim() || saving) return;
    setSaving(true);
    void run(async () => {
      await api.createNote(title, content);
      setTitle('');
      setContent('');
    }).finally(() => setSaving(false));
  };

  return (
    <div className="page">
      <header className="page-header">
        <h1>Notes</h1>
        <input
          className="search"
          placeholder="Search notes…"
          value={query}
          onChange={(e) => setQuery(e.target.value)}
        />
      </header>

      <form className="card form-column" onSubmit={onSubmit}>
        <input placeholder="Title (optional)" value={title} onChange={(e) => setTitle(e.target.value)} />
        <textarea
          placeholder="Write something to remember…"
          rows={3}
          value={content}
          onChange={(e) => setContent(e.target.value)}
        />
        <button className="btn primary" type="submit" disabled={saving}>Save note</button>
      </form>

      {(error || actionError) && <p className="error">{error ?? actionError}</p>}

      <div className="notes-grid">
        {notes?.length === 0 && <p className="muted">No notes found.</p>}
        {notes?.map((n) => (
          <article key={n.id} className="card note">
            {n.title && <h3>{n.title}</h3>}
            <p>{n.content}</p>
            <footer>
              <span className="muted small">{formatDateTime(n.createdAt)}</span>
              <button className="link danger" onClick={() => void run(() => api.deleteNote(n.id))}>
                Delete
              </button>
            </footer>
          </article>
        ))}
      </div>
    </div>
  );
}
