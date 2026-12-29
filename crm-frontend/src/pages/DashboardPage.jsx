import { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import {
  Users,
  Target,
  CheckSquare,
  IndianRupee,
  TrendingUp,
  Clock,
  ArrowUpRight,
} from 'lucide-react';
import {
  ResponsiveContainer,
  BarChart,
  Bar,
  XAxis,
  YAxis,
  Tooltip,
  PieChart,
  Pie,
  Cell,
  CartesianGrid,
} from 'recharts';
import { dashboardService } from '../services/dashboardService';
import { useAuth } from '../context/AuthContext';
import { useToast } from '../context/ToastContext';
import StatusBadge from '../components/StatusBadge';
import { extractErrorMessage, formatCurrency, formatDate, formatLabel, isOverdue } from '../utils/formatters';

const PIE_COLORS = ['#3b82f6', '#f59e0b', '#10b981', '#ef4444'];

export default function DashboardPage() {
  const { isAdmin } = useAuth();
  const { showToast } = useToast();
  const navigate = useNavigate();

  const [stats, setStats] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    dashboardService
      .getStats()
      .then(setStats)
      .catch((err) => showToast(extractErrorMessage(err), 'error'))
      .finally(() => setLoading(false));
  }, [showToast]);

  if (loading) {
    return (
      <div className="page-loader">
        <div className="spinner" />
        <p>Loading dashboard analytics...</p>
      </div>
    );
  }

  if (!stats) {
    return <div className="card empty-state">Unable to load dashboard metrics.</div>;
  }

  const salesChartData = Object.entries(stats.salesAmountByStatus || {}).map(([key, value]) => ({
    name: formatLabel(key),
    amount: Number(value || 0),
    deals: stats.salesByStatus?.[key] || 0,
  }));

  const leadsChartData = Object.entries(stats.leadsByStatus || {}).map(([key, value]) => ({
    name: formatLabel(key),
    value: Number(value || 0),
  }));

  const tasksBreakdown = Object.entries(stats.tasksByStatus || {});

  return (
    <div className="page-stack">
      <div className="page-header">
        <div>
          <h1>Dashboard Overview</h1>
          <p className="page-subtitle">
            {isAdmin
              ? 'Organization-wide summary of customers, leads, tasks, and sales pipeline.'
              : 'Your personal CRM snapshot of assigned customers, leads, tasks, and deals.'}
          </p>
        </div>
        <button className="btn btn-primary" onClick={() => navigate('/sales')}>
          View Sales Pipeline <ArrowUpRight size={16} />
        </button>
      </div>

      {/* KPI Cards */}
      <div className="kpi-grid">
        <div className="kpi-card" onClick={() => navigate('/sales')}>
          <div className="kpi-icon green"><IndianRupee size={20} /></div>
          <div className="kpi-label">Closed-Won Revenue</div>
          <div className="kpi-value">{formatCurrency(stats.totalRevenueWon)}</div>
          <div className="kpi-foot">{stats.salesByStatus?.CLOSED_WON || 0} won deals</div>
        </div>

        <div className="kpi-card" onClick={() => navigate('/sales')}>
          <div className="kpi-icon purple"><TrendingUp size={20} /></div>
          <div className="kpi-label">Active Pipeline</div>
          <div className="kpi-value">{formatCurrency(stats.totalPipelineValue)}</div>
          <div className="kpi-foot">Proposal + Negotiation</div>
        </div>

        <div className="kpi-card" onClick={() => navigate('/customers')}>
          <div className="kpi-icon blue"><Users size={20} /></div>
          <div className="kpi-label">Customers</div>
          <div className="kpi-value">{stats.totalCustomers}</div>
          <div className="kpi-foot">Active accounts</div>
        </div>

        <div className="kpi-card" onClick={() => navigate('/leads')}>
          <div className="kpi-icon amber"><Target size={20} /></div>
          <div className="kpi-label">Leads</div>
          <div className="kpi-value">{stats.totalLeads}</div>
          <div className="kpi-foot">{stats.leadsByStatus?.CONVERTED || 0} converted</div>
        </div>

        <div className="kpi-card" onClick={() => navigate('/tasks')}>
          <div className="kpi-icon slate"><CheckSquare size={20} /></div>
          <div className="kpi-label">Tasks</div>
          <div className="kpi-value">{stats.totalTasks}</div>
          <div className="kpi-foot">{stats.tasksByStatus?.OPEN || 0} open right now</div>
        </div>
      </div>

      {/* Charts */}
      <div className="charts-grid">
        <div className="card">
          <div className="card-header">
            <h3>Sales Pipeline Value</h3>
            <span className="muted-sm">By deal stage</span>
          </div>
          <div className="chart-box">
            <ResponsiveContainer width="100%" height={270}>
              <BarChart data={salesChartData} margin={{ top: 10, right: 16, left: 0, bottom: 0 }}>
                <CartesianGrid strokeDasharray="3 3" stroke="var(--border)" />
                <XAxis dataKey="name" tick={{ fill: 'var(--text-muted)', fontSize: 12 }} />
                <YAxis
                  tick={{ fill: 'var(--text-muted)', fontSize: 12 }}
                  tickFormatter={(v) => `₹${v >= 1000 ? Math.round(v / 1000) + 'k' : v}`}
                />
                <Tooltip
                  formatter={(value) => formatCurrency(value)}
                  contentStyle={{
                    background: 'var(--surface)',
                    border: '1px solid var(--border)',
                    borderRadius: 10,
                    color: 'var(--text)',
                  }}
                />
                <Bar dataKey="amount" fill="#4f46e5" radius={[8, 8, 0, 0]} />
              </BarChart>
            </ResponsiveContainer>
          </div>
        </div>

        <div className="card">
          <div className="card-header">
            <h3>Leads Breakdown</h3>
            <span className="muted-sm">By status</span>
          </div>
          <div className="chart-box pie-wrap">
            {leadsChartData.every((d) => d.value === 0) ? (
              <div className="empty-state-sm">No leads recorded yet.</div>
            ) : (
              <>
                <ResponsiveContainer width="100%" height={220}>
                  <PieChart>
                    <Pie
                      data={leadsChartData}
                      dataKey="value"
                      nameKey="name"
                      innerRadius={56}
                      outerRadius={86}
                      paddingAngle={3}
                    >
                      {leadsChartData.map((entry, idx) => (
                        <Cell key={entry.name} fill={PIE_COLORS[idx % PIE_COLORS.length]} />
                      ))}
                    </Pie>
                    <Tooltip
                      contentStyle={{
                        background: 'var(--surface)',
                        border: '1px solid var(--border)',
                        borderRadius: 10,
                        color: 'var(--text)',
                      }}
                    />
                  </PieChart>
                </ResponsiveContainer>
                <div className="pie-legend">
                  {leadsChartData.map((entry, idx) => (
                    <div key={entry.name} className="legend-item">
                      <span
                        className="legend-dot"
                        style={{ backgroundColor: PIE_COLORS[idx % PIE_COLORS.length] }}
                      />
                      <span>{entry.name}</span>
                      <strong>{entry.value}</strong>
                    </div>
                  ))}
                </div>
              </>
            )}
          </div>
        </div>
      </div>

      {/* Bottom grid: Task status + Notifications */}
      <div className="charts-grid">
        <div className="card">
          <div className="card-header">
            <h3>Task Progress</h3>
            <button className="link-btn" onClick={() => navigate('/tasks')}>
              Manage tasks
            </button>
          </div>
          <div className="task-progress-list">
            {tasksBreakdown.map(([status, count]) => {
              const pct = stats.totalTasks > 0 ? Math.round((count / stats.totalTasks) * 100) : 0;
              return (
                <div key={status} className="progress-row">
                  <div className="progress-head">
                    <StatusBadge value={status} />
                    <span>
                      <strong>{count}</strong> ({pct}%)
                    </span>
                  </div>
                  <div className="progress-track">
                    <div
                      className={`progress-fill fill-${status.toLowerCase()}`}
                      style={{ width: `${pct}%` }}
                    />
                  </div>
                </div>
              );
            })}
          </div>
        </div>

        <div className="card">
          <div className="card-header">
            <h3><Clock size={16} /> Upcoming & Overdue Tasks</h3>
            <span className="muted-sm">Next 7 days</span>
          </div>
          {stats.upcomingTasks?.length === 0 ? (
            <div className="empty-state-sm">No urgent tasks right now. Great job!</div>
          ) : (
            <ul className="upcoming-list">
              {stats.upcomingTasks.map((task) => {
                const overdue = isOverdue(task.dueDate, task.status);
                return (
                  <li key={task.id} className="upcoming-item" onClick={() => navigate('/tasks')}>
                    <div>
                      <div className="upcoming-title">{task.title}</div>
                      <div className="muted-sm">
                        {task.assignedToName ? `${task.assignedToName} • ` : ''}
                        <span className={overdue ? 'text-danger' : ''}>
                          {overdue ? 'Overdue' : 'Due'} {formatDate(task.dueDate)}
                        </span>
                      </div>
                    </div>
                    <StatusBadge value={task.priority} />
                  </li>
                );
              })}
            </ul>
          )}
        </div>
      </div>
    </div>
  );
}
