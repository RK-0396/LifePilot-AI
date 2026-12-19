import { FormEvent, useEffect, useRef, useState } from 'react';
import { api } from '../services/api';
import type { ChatMessage as Message } from '../types';
import ChatMessage from './ChatMessage';

const SUGGESTIONS = [
  'Create a task to prepare for my Java interview tomorrow.',
  'Show me all my pending tasks.',
  'Remind me to call Rahul at 8 PM tomorrow.',
  'I spent ₹450 on dinner today. Record it.',
  'How much have I spent this month?',
];

export default function ChatWindow({ onAction }: { onAction?: () => void }) {
  const [messages, setMessages] = useState<Message[]>([]);
  const [input, setInput] = useState('');
  const [sending, setSending] = useState(false);
  const bottomRef = useRef<HTMLDivElement>(null);

  useEffect(() => {
    api.chatHistory().then(setMessages).catch(() => setMessages([]));
  }, []);

  useEffect(() => {
    bottomRef.current?.scrollIntoView({ behavior: 'smooth' });
  }, [messages, sending]);

  const send = async (text: string) => {
    const message = text.trim();
    if (!message || sending) return;
    setInput('');
    setMessages((prev) => [...prev, { role: 'USER', message }]);
    setSending(true);
    try {
      const { response } = await api.chat(message);
      setMessages((prev) => [...prev, { role: 'ASSISTANT', message: response }]);
      onAction?.();
    } catch (e) {
      const error = e instanceof Error ? e.message : String(e);
      setMessages((prev) => [...prev, { role: 'ASSISTANT', message: `Error: ${error}` }]);
    } finally {
      setSending(false);
    }
  };

  const onSubmit = (e: FormEvent) => {
    e.preventDefault();
    void send(input);
  };

  return (
    <div className="chat-window">
      <div className="chat-messages">
        {messages.length === 0 && (
          <div className="chat-empty">
            <h3>How can I help you today?</h3>
            <div className="suggestions">
              {SUGGESTIONS.map((s) => (
                <button key={s} className="suggestion" onClick={() => void send(s)}>
                  {s}
                </button>
              ))}
            </div>
          </div>
        )}
        {messages.map((m, i) => (
          <ChatMessage key={m.id ?? i} message={m} />
        ))}
        {sending && (
          <div className="chat-message assistant">
            <div className="avatar">LP</div>
            <div className="bubble typing">Thinking…</div>
          </div>
        )}
        <div ref={bottomRef} />
      </div>
      <form className="chat-input" onSubmit={onSubmit}>
        <input
          value={input}
          onChange={(e) => setInput(e.target.value)}
          placeholder="Ask LifePilot to create a task, set a reminder, save a note…"
          disabled={sending}
        />
        <button type="submit" className="btn primary" disabled={sending || !input.trim()}>
          Send
        </button>
      </form>
    </div>
  );
}
