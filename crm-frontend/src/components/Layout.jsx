import { useEffect, useState } from 'react';
import { NavLink, Outlet, useNavigate } from 'react-router-dom';
import {
  LayoutDashboard,
  Users,
  Target,
  CheckSquare,
  Briefcase,
  LogOut,
  Sun,
  Moon,
  Bell,
  Menu,
  X,
  ExternalLink,
} from 'lucide-react';
import { useAuth } from '../context/AuthContext';
import { useTheme } from '../context/ThemeContext';
import { dashboardService } from '../services/dashboardService';
import { formatDate, formatLabel, isOverdue } from '../utils/formatters';

const NAV_ITEMS = [
  { to: '/dashboard', label: 'Dashboard', icon: LayoutDashboard },
  { to: '/customers', label: 'Customers', icon: Users },
  { to: '/leads', label: 'Leads', icon: Target },
  { to: '/tasks', label: 'Tasks', icon: CheckSquare },
  { to: '/sales', label: 'Sales Pipeline', icon: Briefcase },
];

export default function Layout() {
  const { user, isAdmin, logout } = useAuth();
  const { darkMode, toggleTheme } = useTheme();
  const navigate = useNavigate();

  const [sidebarOpen, setSidebarOpen] = useState(false);
  const [notifOpen, setNotifOpen] = useState(false);
  const [notifications, setNotifications] = useState([]);

  useEffect(() => {
    dashboardService
      .getStats()
      .then((stats) => setNotifications(stats.upcomingTasks || []))
      .catch(() => {});
  }, []);

  const handleLogout = () => {
    logout();
    navigate('/login');
  };

  const initials = (user?.fullName || 'U')
    .split(' ')
    .map((p) => p[0])
    .join('')
    .slice(0, 2)
    .toUpperCase();

  return (
    <div className="app-shell">
      {/* Mobile overlay */}
      {sidebarOpen && <div className="sidebar-backdrop" onClick={() => setSidebarOpen(false)} />}

      <aside className={`sidebar ${sidebarOpen ? 'open' : ''}`}>
        <div className="sidebar-brand">
          <div className="brand-mark">P</div>
          <div>
            <div className="brand-name">PulseCRM</div>
            <div className="brand-sub">{isAdmin ? 'Admin Console' : 'Sales Workspace'}</div>
          </div>
          <button
            className="icon-btn mobile-only"
            onClick={() => setSidebarOpen(false)}
            aria-label="Close sidebar"
          >
            <X size={18} />
          </button>
        </div>

        <nav className="sidebar-nav">
          {NAV_ITEMS.map(({ to, label, icon: Icon }) => (
            <NavLink
              key={to}
              to={to}
              className={({ isActive }) => `nav-item ${isActive ? 'active' : ''}`}
              onClick={() => setSidebarOpen(false)}
            >
              <Icon size={18} />
              <span>{label}</span>
            </NavLink>
          ))}
        </nav>

        <div className="sidebar-footer">
          <a
            href="http://localhost:8080/swagger-ui.html"
            target="_blank"
            rel="noreferrer"
            className="nav-item swagger-link"
          >
            <ExternalLink size={16} />
            <span>Swagger API Docs</span>
          </a>

          <div className="user-card">
            <div className="avatar">{initials}</div>
            <div className="user-meta">
              <div className="user-name">{user?.fullName}</div>
              <div className="user-role">{formatLabel(user?.role)}</div>
            </div>
            <button className="icon-btn" onClick={handleLogout} title="Logout" aria-label="Logout">
              <LogOut size={17} />
            </button>
          </div>
        </div>
      </aside>

      <div className="main-area">
        <header className="topbar">
          <div className="topbar-left">
            <button
              className="icon-btn mobile-only"
              onClick={() => setSidebarOpen(true)}
              aria-label="Open menu"
            >
              <Menu size={20} />
            </button>
            <span className="topbar-greeting">
              Welcome back, <strong>{user?.fullName?.split(' ')[0] || 'User'}</strong>
            </span>
            <span className={`role-pill ${isAdmin ? 'role-admin' : 'role-sales'}`}>
              {isAdmin ? 'Admin Access' : 'Sales Rep View'}
            </span>
          </div>

          <div className="topbar-right">
            <div className="notif-wrapper">
              <button
                className="icon-btn notif-btn"
                onClick={() => setNotifOpen((o) => !o)}
                aria-label="Task notifications"
              >
                <Bell size={18} />
                {notifications.length > 0 && (
                  <span className="notif-dot">{notifications.length}</span>
                )}
              </button>

              {notifOpen && (
                <div className="notif-dropdown">
                  <div className="notif-header">
                    <span>Upcoming & Overdue Tasks</span>
                    <button className="link-btn" onClick={() => { setNotifOpen(false); navigate('/tasks'); }}>
                      View all
                    </button>
                  </div>
                  {notifications.length === 0 ? (
                    <p className="notif-empty">All caught up! No urgent tasks.</p>
                  ) : (
                    <ul className="notif-list">
                      {notifications.map((task) => {
                        const overdue = isOverdue(task.dueDate, task.status);
                        return (
                          <li
                            key={task.id}
                            className={`notif-item ${overdue ? 'overdue' : ''}`}
                            onClick={() => { setNotifOpen(false); navigate('/tasks'); }}
                          >
                            <div className="notif-title">{task.title}</div>
                            <div className="notif-meta">
                              <span>{overdue ? 'Overdue' : 'Due'} {formatDate(task.dueDate)}</span>
                              <span>• {formatLabel(task.priority)}</span>
                            </div>
                          </li>
                        );
                      })}
                    </ul>
                  )}
                </div>
              )}
            </div>

            <button
              className="icon-btn"
              onClick={toggleTheme}
              title={darkMode ? 'Switch to light mode' : 'Switch to dark mode'}
              aria-label="Toggle theme"
            >
              {darkMode ? <Sun size={18} /> : <Moon size={18} />}
            </button>
          </div>
        </header>

        <main className="page-content">
          <Outlet />
        </main>
      </div>
    </div>
  );
}
