import { Navigate, Route, Routes } from 'react-router-dom';
import Sidebar from './components/Sidebar';
import NotificationBanner from './components/NotificationBanner';
import Dashboard from './pages/Dashboard';
import Assistant from './pages/Assistant';
import Tasks from './pages/Tasks';
import Reminders from './pages/Reminders';
import Notes from './pages/Notes';
import Expenses from './pages/Expenses';

export default function App() {
  return (
    <div className="layout">
      <Sidebar />
      <main className="content">
        <NotificationBanner />
        <Routes>
          <Route path="/" element={<Dashboard />} />
          <Route path="/assistant" element={<Assistant />} />
          <Route path="/tasks" element={<Tasks />} />
          <Route path="/reminders" element={<Reminders />} />
          <Route path="/notes" element={<Notes />} />
          <Route path="/expenses" element={<Expenses />} />
          <Route path="*" element={<Navigate to="/" replace />} />
        </Routes>
      </main>
    </div>
  );
}
