import type { ChatMessage as Message } from '../types';

export default function ChatMessage({ message }: { message: Message }) {
  const isUser = message.role === 'USER';
  return (
    <div className={`chat-message ${isUser ? 'user' : 'assistant'}`}>
      <div className="avatar">{isUser ? 'You' : 'LP'}</div>
      <div className="bubble">{message.message}</div>
    </div>
  );
}
