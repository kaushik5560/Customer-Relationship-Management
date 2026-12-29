import { useCallback, useEffect, useState } from 'react';
import { Plus, Search, Pencil, Trash2, Download, Target } from 'lucide-react';
import { leadService } from '../services/leadService';
import { userService } from '../services/userService';
import { useAuth } from '../context/AuthContext';
import { useToast } from '../context/ToastContext';
import Modal from '../components/Modal';
import ConfirmDialog from '../components/ConfirmDialog';
import Pagination from '../components/Pagination';
import StatusBadge from '../components/StatusBadge';
import { LEAD_SOURCES, LEAD_STATUSES } from '../utils/constants';
import { exportToCsv } from '../utils/csvExport';
import { extractErrorMessage, formatLabel } from '../utils/formatters';

const EMPTY_FORM = {
  name: '',
  contactInfo: '',
  source: 'WEB',
  status: 'NEW',
  assignedSalesRepId: '',
};

export default function LeadsPage() {
  const { isAdmin } = useAuth();
  const { showToast } = useToast();

  const [data, setData] = useState({ content: [], page: 0, size: 8, totalElements: 0, totalPages: 0 });
  const [search, setSearch] = useState('');
  const [statusFilter, setStatusFilter] = useState('');
  const [sourceFilter, setSourceFilter] = useState('');
  const [page, setPage] = useState(0);
  const [users, setUsers] = useState([]);
  const [loading, setLoading] = useState(true);

  const [modalOpen, setModalOpen] = useState(false);
  const [editing, setEditing] = useState(null);
  const [form, setForm] = useState(EMPTY_FORM);
  const [saving, setSaving] = useState(false);
  const [deleteTarget, setDeleteTarget] = useState(null);

  const loadLeads = useCallback(async () => {
    setLoading(true);
    try {
      const params = { page, size: 8 };
      if (search.trim()) params.search = search.trim();
      if (statusFilter) params.status = statusFilter;
      if (sourceFilter) params.source = sourceFilter;
      const res = await leadService.list(params);
      setData(res);
    } catch (err) {
      showToast(extractErrorMessage(err), 'error');
    } finally {
      setLoading(false);
    }
  }, [page, search, statusFilter, sourceFilter, showToast]);

  useEffect(() => {
    loadLeads();
  }, [loadLeads]);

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

  const openEdit = (lead) => {
    setEditing(lead);
    setForm({
      name: lead.name || '',
      contactInfo: lead.contactInfo || '',
      source: lead.source || 'WEB',
      status: lead.status || 'NEW',
      assignedSalesRepId: lead.assignedSalesRepId || '',
    });
    setModalOpen(true);
  };

  const handleSave = async (e) => {
    e.preventDefault();
    setSaving(true);
    try {
      const payload = {
        ...form,
        assignedSalesRepId: form.assignedSalesRepId ? Number(form.assignedSalesRepId) : null,
      };
      if (editing) {
        await leadService.update(editing.id, payload);
        showToast('Lead updated successfully');
      } else {
        await leadService.create(payload);
        showToast('Lead created successfully');
      }
      setModalOpen(false);
      loadLeads();
    } catch (err) {
      showToast(extractErrorMessage(err), 'error');
    } finally {
      setSaving(false);
    }
  };

  const handleQuickStatus = async (lead, nextStatus) => {
    try {
      await leadService.update(lead.id, {
        name: lead.name,
        contactInfo: lead.contactInfo,
        source: lead.source,
        status: nextStatus,
        assignedSalesRepId: lead.assignedSalesRepId,
      });
      showToast(`Lead marked as ${formatLabel(nextStatus)}`);
      loadLeads();
    } catch (err) {
      showToast(extractErrorMessage(err), 'error');
    }
  };

  const handleDelete = async () => {
    if (!deleteTarget) return;
    try {
      await leadService.remove(deleteTarget.id);
      showToast('Lead deleted');
      setDeleteTarget(null);
      loadLeads();
    } catch (err) {
      showToast(extractErrorMessage(err), 'error');
    }
  };

  const handleExport = () => {
    exportToCsv('leads_report', [
      { label: 'ID', accessor: 'id' },
      { label: 'Name', accessor: 'name' },
      { label: 'Contact Info', accessor: 'contactInfo' },
      { label: 'Source', accessor: (r) => formatLabel(r.source) },
      { label: 'Status', accessor: (r) => formatLabel(r.status) },
      { label: 'Assigned Sales Rep', accessor: 'assignedSalesRepName' },
    ], data.content);
    showToast('Exported leads CSV', 'info');
  };

  return (
    <div className="page-stack">
      <div className="page-header">
        <div>
          <h1>Leads</h1>
          <p className="page-subtitle">Track incoming prospects, filter by status, and assign to sales reps.</p>
        </div>
        <div className="header-actions">
          <button className="btn btn-secondary" onClick={handleExport} disabled={!data.content.length}>
            <Download size={16} /> Export CSV
          </button>
          <button className="btn btn-primary" onClick={openAdd}>
            <Plus size={16} /> Add Lead
          </button>
        </div>
      </div>

      {/* Quick Status Chips */}
      <div className="chip-row">
        <button
          className={`chip ${statusFilter === '' ? 'active' : ''}`}
          onClick={() => { setStatusFilter(''); setPage(0); }}
        >
          All Statuses
        </button>
        {LEAD_STATUSES.map((s) => (
          <button
            key={s.value}
            className={`chip ${statusFilter === s.value ? 'active' : ''}`}
            onClick={() => { setStatusFilter(s.value); setPage(0); }}
          >
            {s.label}
          </button>
        ))}
      </div>

      <div className="card">
        <div className="toolbar">
          <div className="input-icon-wrap search-box">
            <Search size={16} />
            <input
              type="text"
              placeholder="Search leads by name or contact..."
              value={search}
              onChange={(e) => { setSearch(e.target.value); setPage(0); }}
            />
          </div>
          <select
            className="filter-select"
            value={sourceFilter}
            onChange={(e) => { setSourceFilter(e.target.value); setPage(0); }}
          >
            <option value="">All Sources</option>
            {LEAD_SOURCES.map((s) => (
              <option key={s.value} value={s.value}>{s.label}</option>
            ))}
          </select>
        </div>

        {loading ? (
          <div className="table-loader"><div className="spinner" /></div>
        ) : data.content.length === 0 ? (
          <div className="empty-state">
            <Target size={36} />
            <h4>No leads found</h4>
            <p>Add a new lead or try clearing your status filter.</p>
          </div>
        ) : (
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>Name</th>
                  <th>Contact Info</th>
                  <th>Source</th>
                  <th>Status</th>
                  <th>Assigned Rep</th>
                  <th className="text-right">Actions</th>
                </tr>
              </thead>
              <tbody>
                {data.content.map((lead) => (
                  <tr key={lead.id}>
                    <td className="cell-primary">{lead.name}</td>
                    <td>{lead.contactInfo}</td>
                    <td><StatusBadge value={lead.source} /></td>
                    <td>
                      <select
                        className="inline-select"
                        value={lead.status}
                        onChange={(e) => handleQuickStatus(lead, e.target.value)}
                      >
                        {LEAD_STATUSES.map((s) => (
                          <option key={s.value} value={s.value}>{s.label}</option>
                        ))}
                      </select>
                    </td>
                    <td>{lead.assignedSalesRepName || 'Unassigned'}</td>
                    <td className="text-right">
                      <div className="row-actions">
                        <button className="icon-btn" onClick={() => openEdit(lead)} title="Edit">
                          <Pencil size={15} />
                        </button>
                        {isAdmin && (
                          <button
                            className="icon-btn danger"
                            onClick={() => setDeleteTarget(lead)}
                            title="Delete"
                          >
                            <Trash2 size={15} />
                          </button>
                        )}
                      </div>
                    </td>
                  </tr>
                ))}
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
        title={editing ? 'Edit Lead' : 'Add New Lead'}
        onClose={() => setModalOpen(false)}
      >
        <form onSubmit={handleSave} className="form-grid">
          <label className="field full">
            <span>Lead Name *</span>
            <input
              required
              value={form.name}
              onChange={(e) => setForm({ ...form, name: e.target.value })}
              placeholder="Siddharth Rao"
            />
          </label>
          <label className="field full">
            <span>Contact Info (Email / Phone) *</span>
            <input
              required
              value={form.contactInfo}
              onChange={(e) => setForm({ ...form, contactInfo: e.target.value })}
              placeholder="siddharth@finedge.in | +91-9700112200"
            />
          </label>
          <label className="field">
            <span>Source *</span>
            <select
              value={form.source}
              onChange={(e) => setForm({ ...form, source: e.target.value })}
            >
              {LEAD_SOURCES.map((s) => (
                <option key={s.value} value={s.value}>{s.label}</option>
              ))}
            </select>
          </label>
          <label className="field">
            <span>Status</span>
            <select
              value={form.status}
              onChange={(e) => setForm({ ...form, status: e.target.value })}
            >
              {LEAD_STATUSES.map((s) => (
                <option key={s.value} value={s.value}>{s.label}</option>
              ))}
            </select>
          </label>
          {isAdmin && (
            <label className="field full">
              <span>Assign to Sales Rep</span>
              <select
                value={form.assignedSalesRepId}
                onChange={(e) => setForm({ ...form, assignedSalesRepId: e.target.value })}
              >
                <option value="">Unassigned</option>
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
              {saving ? 'Saving...' : editing ? 'Save Changes' : 'Create Lead'}
            </button>
          </div>
        </form>
      </Modal>

      <ConfirmDialog
        isOpen={Boolean(deleteTarget)}
        title="Delete Lead"
        message={`Are you sure you want to delete lead "${deleteTarget?.name}"?`}
        onConfirm={handleDelete}
        onCancel={() => setDeleteTarget(null)}
      />
    </div>
  );
}
