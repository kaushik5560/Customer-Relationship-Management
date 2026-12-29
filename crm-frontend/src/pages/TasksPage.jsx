import { useCallback, useEffect, useState } from 'react';
import { Plus, Search, Pencil, Trash2, CheckCircle2, Download, CheckSquare } from 'lucide-react';
import { taskService } from '../services/taskService';
import { userService } from '../services/userService';
import { useAuth } from '../context/AuthContext';
import { useToast } from '../context/ToastContext';
import Modal from '../components/Modal';
import ConfirmDialog from '../components/ConfirmDialog';
import Pagination from '../components/Pagination';
import StatusBadge from '../components/StatusBadge';
import { TASK_PRIORITIES, TASK_STATUSES } from '../utils/constants';
import { exportToCsv } from '../utils/csvExport';
import { extractErrorMessage, formatDate, formatLabel, isOverdue } from '../utils/formatters';

const EMPTY_FORM = {
  title: '',
  description: '',
  dueDate: '',
  priority: 'MEDIUM',
  assignedToId: '',
  status: 'OPEN',
};

export default function TasksPage() {
  const { isAdmin } = useAuth();
  const { showToast } = useToast();

  const [data, setData] = useState({ content: [], page: 0, size: 8, totalElements: 0, totalPages: 0 });
  const [search, setSearch] = useState('');
  const [statusFilter, setStatusFilter] = useState('');
  const [priorityFilter, setPriorityFilter] = useState('');
  const [mineOnly, setMineOnly] = useState(!isAdmin);
  const [page, setPage] = useState(0);
  const [users, setUsers] = useState([]);
  const [loading, setLoading] = useState(true);

  const [modalOpen, setModalOpen] = useState(false);
  const [editing, setEditing] = useState(null);
  const [form, setForm] = useState(EMPTY_FORM);
  const [saving, setSaving] = useState(false);
  const [deleteTarget, setDeleteTarget] = useState(null);

  const loadTasks = useCallback(async () => {
    setLoading(true);
    try {
      const params = { page, size: 8, mineOnly };
      if (search.trim()) params.search = search.trim();
      if (statusFilter) params.status = statusFilter;
      if (priorityFilter) params.priority = priorityFilter;
      const res = await taskService.list(params);
      setData(res);
    } catch (err) {
      showToast(extractErrorMessage(err), 'error');
    } finally {
      setLoading(false);
    }
  }, [page, search, statusFilter, priorityFilter, mineOnly, showToast]);

  useEffect(() => {
    loadTasks();
  }, [loadTasks]);

  useEffect(() => {
    if (isAdmin) {
      userService.getAll().then(setUsers).catch(() => {});
    }
  }, [isAdmin]);

  const openAdd = () => {
    setEditing(null);
    setForm(EMPTY_FORM);
    setModalOpen(true);
  };

  const openEdit = (task) => {
    setEditing(task);
    setForm({
      title: task.title || '',
      description: task.description || '',
      dueDate: task.dueDate || '',
      priority: task.priority || 'MEDIUM',
      assignedToId: task.assignedToId || '',
      status: task.status || 'OPEN',
    });
    setModalOpen(true);
  };

  const handleSave = async (e) => {
    e.preventDefault();
    setSaving(true);
    try {
      const payload = {
        ...form,
        dueDate: form.dueDate || null,
        assignedToId: form.assignedToId ? Number(form.assignedToId) : null,
      };
      if (editing) {
        await taskService.update(editing.id, payload);
        showToast('Task updated successfully');
      } else {
        await taskService.create(payload);
        showToast('Task created successfully');
      }
      setModalOpen(false);
      loadTasks();
    } catch (err) {
      showToast(extractErrorMessage(err), 'error');
    } finally {
      setSaving(false);
    }
  };

  const handleMarkDone = async (task) => {
    try {
      await taskService.update(task.id, {
        title: task.title,
        description: task.description,
        dueDate: task.dueDate,
        priority: task.priority,
        assignedToId: task.assignedToId,
        status: 'COMPLETED',
      });
      showToast('Task marked as completed!');
      loadTasks();
    } catch (err) {
      showToast(extractErrorMessage(err), 'error');
    }
  };

  const handleDelete = async () => {
    if (!deleteTarget) return;
    try {
      await taskService.remove(deleteTarget.id);
      showToast('Task deleted');
      setDeleteTarget(null);
      loadTasks();
    } catch (err) {
      showToast(extractErrorMessage(err), 'error');
    }
  };

  const handleExport = () => {
    exportToCsv('tasks_report', [
      { label: 'ID', accessor: 'id' },
      { label: 'Title', accessor: 'title' },
      { label: 'Description', accessor: 'description' },
      { label: 'Due Date', accessor: 'dueDate' },
      { label: 'Priority', accessor: (r) => formatLabel(r.priority) },
      { label: 'Status', accessor: (r) => formatLabel(r.status) },
      { label: 'Assigned To', accessor: 'assignedToName' },
    ], data.content);
    showToast('Exported tasks CSV', 'info');
  };

  return (
    <div className="page-stack">
      <div className="page-header">
        <div>
          <h1>Tasks</h1>
          <p className="page-subtitle">Stay on top of follow-ups, assign team tasks, and mark work done.</p>
        </div>
        <div className="header-actions">
          <button className="btn btn-secondary" onClick={handleExport} disabled={!data.content.length}>
            <Download size={16} /> Export CSV
          </button>
          <button className="btn btn-primary" onClick={openAdd}>
            <Plus size={16} /> Add Task
          </button>
        </div>
      </div>

      {isAdmin && (
        <div className="chip-row">
          <button
            className={`chip ${!mineOnly ? 'active' : ''}`}
            onClick={() => { setMineOnly(false); setPage(0); }}
          >
            All Team Tasks
          </button>
          <button
            className={`chip ${mineOnly ? 'active' : ''}`}
            onClick={() => { setMineOnly(true); setPage(0); }}
          >
            My Tasks
          </button>
        </div>
      )}

      <div className="card">
        <div className="toolbar">
          <div className="input-icon-wrap search-box">
            <Search size={16} />
            <input
              type="text"
              placeholder="Search tasks..."
              value={search}
              onChange={(e) => { setSearch(e.target.value); setPage(0); }}
            />
          </div>
          <div className="toolbar-filters">
            <select
              className="filter-select"
              value={statusFilter}
              onChange={(e) => { setStatusFilter(e.target.value); setPage(0); }}
            >
              <option value="">All Statuses</option>
              {TASK_STATUSES.map((s) => (
                <option key={s.value} value={s.value}>{s.label}</option>
              ))}
            </select>
            <select
              className="filter-select"
              value={priorityFilter}
              onChange={(e) => { setPriorityFilter(e.target.value); setPage(0); }}
            >
              <option value="">All Priorities</option>
              {TASK_PRIORITIES.map((p) => (
                <option key={p.value} value={p.value}>{p.label}</option>
              ))}
            </select>
          </div>
        </div>

        {loading ? (
          <div className="table-loader"><div className="spinner" /></div>
        ) : data.content.length === 0 ? (
          <div className="empty-state">
            <CheckSquare size={36} />
            <h4>No tasks found</h4>
            <p>Create a task to keep your follow-ups on schedule.</p>
          </div>
        ) : (
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>Task</th>
                  <th>Due Date</th>
                  <th>Priority</th>
                  <th>Status</th>
                  <th>Assigned To</th>
                  <th className="text-right">Actions</th>
                </tr>
              </thead>
              <tbody>
                {data.content.map((task) => {
                  const overdue = isOverdue(task.dueDate, task.status);
                  return (
                    <tr key={task.id}>
                      <td>
                        <div className={`cell-primary ${task.status === 'COMPLETED' ? 'text-strike' : ''}`}>
                          {task.title}
                        </div>
                        <div className="cell-sub">{task.description || '—'}</div>
                      </td>
                      <td>
                        <span className={overdue ? 'text-danger strong' : ''}>
                          {formatDate(task.dueDate)}
                        </span>
                        {overdue && <div className="cell-sub text-danger">Overdue</div>}
                      </td>
                      <td><StatusBadge value={task.priority} /></td>
                      <td><StatusBadge value={task.status} /></td>
                      <td>{task.assignedToName || 'Unassigned'}</td>
                      <td className="text-right">
                        <div className="row-actions">
                          {task.status !== 'COMPLETED' && (
                            <button
                              className="icon-btn success"
                              onClick={() => handleMarkDone(task)}
                              title="Mark as Done"
                            >
                              <CheckCircle2 size={16} />
                            </button>
                          )}
                          <button className="icon-btn" onClick={() => openEdit(task)} title="Edit">
                            <Pencil size={15} />
                          </button>
                          <button
                            className="icon-btn danger"
                            onClick={() => setDeleteTarget(task)}
                            title="Delete"
                          >
                            <Trash2 size={15} />
                          </button>
                        </div>
                      </td>
                    </tr>
                  );
                })}
              </tbody>
            </table>
          </div>
        )}

        <Pagination
          page={data.page}
          totalPages={data.totalPages}
          totalElements={data.totalElements}
          size={data.size}
          onPageChange={setPage}
        />
      </div>

      <Modal
        isOpen={modalOpen}
        title={editing ? 'Edit Task' : 'Create Task'}
        onClose={() => setModalOpen(false)}
      >
        <form onSubmit={handleSave} className="form-grid">
          <label className="field full">
            <span>Title *</span>
            <input
              required
              value={form.title}
              onChange={(e) => setForm({ ...form, title: e.target.value })}
              placeholder="Send revised proposal to TechVision"
            />
          </label>
          <label className="field full">
            <span>Description</span>
            <textarea
              rows={3}
              value={form.description}
              onChange={(e) => setForm({ ...form, description: e.target.value })}
              placeholder="Add details or checklist..."
            />
          </label>
          <label className="field">
            <span>Due Date</span>
            <input
              type="date"
              value={form.dueDate}
              onChange={(e) => setForm({ ...form, dueDate: e.target.value })}
            />
          </label>
          <label className="field">
            <span>Priority</span>
            <select
              value={form.priority}
              onChange={(e) => setForm({ ...form, priority: e.target.value })}
            >
              {TASK_PRIORITIES.map((p) => (
                <option key={p.value} value={p.value}>{p.label}</option>
              ))}
            </select>
          </label>
          <label className="field">
            <span>Status</span>
            <select
              value={form.status}
              onChange={(e) => setForm({ ...form, status: e.target.value })}
            >
              {TASK_STATUSES.map((s) => (
                <option key={s.value} value={s.value}>{s.label}</option>
              ))}
            </select>
          </label>
          {isAdmin && (
            <label className="field">
              <span>Assign To</span>
              <select
                value={form.assignedToId}
                onChange={(e) => setForm({ ...form, assignedToId: e.target.value })}
              >
                <option value="">Assign to me</option>
                {users.map((u) => (
                  <option key={u.id} value={u.id}>{u.fullName} ({u.role})</option>
                ))}
              </select>
            </label>
          )}
          <div className="modal-actions full">
            <button type="button" className="btn btn-secondary" onClick={() => setModalOpen(false)}>
              Cancel
            </button>
            <button type="submit" className="btn btn-primary" disabled={saving}>
              {saving ? 'Saving...' : editing ? 'Save Changes' : 'Create Task'}
            </button>
          </div>
        </form>
      </Modal>

      <ConfirmDialog
        isOpen={Boolean(deleteTarget)}
        title="Delete Task"
        message={`Are you sure you want to delete task "${deleteTarget?.title}"?`}
        onConfirm={handleDelete}
        onCancel={() => setDeleteTarget(null)}
      />
    </div>
  );
}
