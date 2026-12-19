import { NavLink } from 'react-router-dom';

const links = [
  { to: '/', label: 'Dashboard', icon: '◎' },
  { to: '/assistant', label: 'Assistant', icon: '✦' },
  { to: '/tasks', label: 'Tasks', icon: '☑' },
  { to: '/reminders', label: 'Reminders', icon: '⏰' },
  { to: '/notes', label: 'Notes', icon: '✎' },
  { to: '/expenses', label: 'Expenses', icon: '₹' },
];

export default function Sidebar() {
  return (
    <aside className="sidebar">
      <div className="brand">
        <span className="brand-mark">LP</span>
        <div>
          <strong>LifePilot AI</strong>
          <small>Your personal assistant</small>
        </div>
      </div>
      <nav>
        {links.map((link) => (
          <NavLink key={link.to} to={link.to} end={link.to === '/'} className="nav-link">
            <span className="nav-icon">{link.icon}</span>
            {link.label}
          </NavLink>
        ))}
      </nav>
    </aside>
  );
}
