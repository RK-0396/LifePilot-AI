import ChatWindow from '../components/ChatWindow';

export default function Assistant() {
  return (
    <div className="page assistant-page">
      <header className="page-header">
        <div>
          <h1>Assistant</h1>
          <p className="muted">Manage tasks, reminders, notes and expenses in plain language.</p>
        </div>
      </header>
      <ChatWindow />
    </div>
  );
}
