import { useCallback, useEffect, useState } from 'react';
import { Plus, Search, Pencil, Trash2, Download, Users } from 'lucide-react';
import { customerService } from '../services/customerService';
import { userService } from '../services/userService';
import { useAuth } from '../context/AuthContext';
import { useToast } from '../context/ToastContext';
import Modal from '../components/Modal';
import ConfirmDialog from '../components/ConfirmDialog';
import Pagination from '../components/Pagination';
import { exportToCsv } from '../utils/csvExport';
import { extractErrorMessage } from '../utils/formatters';

const EMPTY_FORM = {
  name: '',
  email: '',
  phone: '',
  company: '',
  address: '',
  assignedSalesRepId: '',
  notes: '',
};

export default function CustomersPage() {
  const { isAdmin } = useAuth();
  const { showToast } = useToast();

  const [data, setData] = useState({ content: [], page: 0, size: 8, totalElements: 0, totalPages: 0 });
  const [search, setSearch] = useState('');
  const [repFilter, setRepFilter] = useState('');
  const [page, setPage] = useState(0);
  const [users, setUsers] = useState([]);
  const [loading, setLoading] = useState(true);

  const [modalOpen, setModalOpen] = useState(false);
  const [editing, setEditing] = useState(null);
  const [form, setForm] = useState(EMPTY_FORM);
  const [saving, setSaving] = useState(false);
  const [deleteTarget, setDeleteTarget] = useState(null);

  const loadCustomers = useCallback(async () => {
    setLoading(true);
    try {
      const params = { page, size: 8 };
      if (search.trim()) params.search = search.trim();
      if (isAdmin && repFilter) params.salesRepId = repFilter;
      const res = await customerService.list(params);
      setData(res);
    } catch (err) {
      showToast(extractErrorMessage(err), 'error');
    } finally {
      setLoading(false);
    }
  }, [page, search, repFilter, isAdmin, showToast]);

  useEffect(() => {
    loadCustomers();
  }, [loadCustomers]);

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

  const openEdit = (customer) => {
    setEditing(customer);
    setForm({
      name: customer.name || '',
      email: customer.email || '',
      phone: customer.phone || '',
      company: customer.company || '',
      address: customer.address || '',
      assignedSalesRepId: customer.assignedSalesRepId || '',
      notes: customer.notes || '',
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
        await customerService.update(editing.id, payload);
        showToast('Customer updated successfully');
      } else {
        await customerService.create(payload);
        showToast('Customer created successfully');
      }
      setModalOpen(false);
      loadCustomers();
    } catch (err) {
      showToast(extractErrorMessage(err), 'error');
    } finally {
      setSaving(false);
    }
  };

  const handleDelete = async () => {
    if (!deleteTarget) return;
    try {
      await customerService.remove(deleteTarget.id);
      showToast('Customer deleted');
      setDeleteTarget(null);
      loadCustomers();
    } catch (err) {
      showToast(extractErrorMessage(err), 'error');
    }
  };

  const handleExport = () => {
    exportToCsv('customers_report', [
      { label: 'ID', accessor: 'id' },
      { label: 'Name', accessor: 'name' },
      { label: 'Email', accessor: 'email' },
      { label: 'Phone', accessor: 'phone' },
      { label: 'Company', accessor: 'company' },
      { label: 'Address', accessor: 'address' },
      { label: 'Assigned Sales Rep', accessor: 'assignedSalesRepName' },
      { label: 'Notes', accessor: 'notes' },
    ], data.content);
    showToast('Exported customers CSV', 'info');
  };

  return (
    <div className="page-stack">
      <div className="page-header">
        <div>
          <h1>Customers</h1>
          <p className="page-subtitle">Manage customer accounts, contact details, and sales rep ownership.</p>
        </div>
        <div className="header-actions">
          <button className="btn btn-secondary" onClick={handleExport} disabled={!data.content.length}>
            <Download size={16} /> Export CSV
          </button>
          <button className="btn btn-primary" onClick={openAdd}>
            <Plus size={16} /> Add Customer
          </button>
        </div>
      </div>

      <div className="card">
        <div className="toolbar">
          <div className="input-icon-wrap search-box">
            <Search size={16} />
            <input
              type="text"
              placeholder="Search by name, email, or company..."
              value={search}
              onChange={(e) => { setSearch(e.target.value); setPage(0); }}
            />
          </div>
          {isAdmin && (
            <select
              className="filter-select"
              value={repFilter}
              onChange={(e) => { setRepFilter(e.target.value); setPage(0); }}
            >
              <option value="">All Sales Reps</option>
              {users.map((u) => (
                <option key={u.id} value={u.id}>{u.fullName}</option>
              ))}
            </select>
          )}
        </div>

        {loading ? (
          <div className="table-loader"><div className="spinner" /></div>
        ) : data.content.length === 0 ? (
          <div className="empty-state">
            <Users size={36} />
            <h4>No customers found</h4>
            <p>Add your first customer or adjust your search filters.</p>
          </div>
        ) : (
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>Name</th>
                  <th>Contact</th>
                  <th>Company</th>
                  <th>Assigned Rep</th>
                  <th>Notes</th>
                  <th className="text-right">Actions</th>
                </tr>
              </thead>
              <tbody>
                {data.content.map((c) => (
                  <tr key={c.id}>
                    <td>
                      <div className="cell-primary">{c.name}</div>
                      <div className="cell-sub">{c.address || '—'}</div>
                    </td>
                    <td>
                      <div>{c.email}</div>
                      <div className="cell-sub">{c.phone || '—'}</div>
                    </td>
                    <td>{c.company || '—'}</td>
                    <td>{c.assignedSalesRepName || 'Unassigned'}</td>
                    <td className="notes-cell">{c.notes || '—'}</td>
                    <td className="text-right">
                      <div className="row-actions">
                        <button className="icon-btn" onClick={() => openEdit(c)} title="Edit">
                          <Pencil size={15} />
                        </button>
                        {isAdmin && (
                          <button
                            className="icon-btn danger"
                            onClick={() => setDeleteTarget(c)}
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
        title={editing ? 'Edit Customer' : 'Add New Customer'}
        onClose={() => setModalOpen(false)}
      >
        <form onSubmit={handleSave} className="form-grid">
          <label className="field">
            <span>Name *</span>
            <input
              required
              value={form.name}
              onChange={(e) => setForm({ ...form, name: e.target.value })}
              placeholder="Ananya Patel"
            />
          </label>
          <label className="field">
            <span>Email *</span>
            <input
              type="email"
              required
              value={form.email}
              onChange={(e) => setForm({ ...form, email: e.target.value })}
              placeholder="ananya@company.com"
            />
          </label>
          <label className="field">
            <span>Phone</span>
            <input
              value={form.phone}
              onChange={(e) => setForm({ ...form, phone: e.target.value })}
              placeholder="+91-9876543210"
            />
          </label>
          <label className="field">
            <span>Company</span>
            <input
              value={form.company}
              onChange={(e) => setForm({ ...form, company: e.target.value })}
              placeholder="TechVision Pvt Ltd"
            />
          </label>
          <label className="field full">
            <span>Address</span>
            <input
              value={form.address}
              onChange={(e) => setForm({ ...form, address: e.target.value })}
              placeholder="Bengaluru, Karnataka"
            />
          </label>
          {isAdmin && (
            <label className="field full">
              <span>Assigned Sales Rep</span>
              <select
                value={form.assignedSalesRepId}
                onChange={(e) => setForm({ ...form, assignedSalesRepId: e.target.value })}
              >
                <option value="">Unassigned</option>
                {users.map((u) => (
                  <option key={u.id} value={u.id}>
                    {u.fullName} ({u.role})
                  </option>
                ))}
              </select>
            </label>
          )}
          <label className="field full">
            <span>Notes</span>
            <textarea
              rows={3}
              value={form.notes}
              onChange={(e) => setForm({ ...form, notes: e.target.value })}
              placeholder="Key context or follow-up notes..."
            />
          </label>
          <div className="modal-actions full">
            <button type="button" className="btn btn-secondary" onClick={() => setModalOpen(false)}>
              Cancel
            </button>
            <button type="submit" className="btn btn-primary" disabled={saving}>
              {saving ? 'Saving...' : editing ? 'Save Changes' : 'Create Customer'}
            </button>
          </div>
        </form>
      </Modal>

      <ConfirmDialog
        isOpen={Boolean(deleteTarget)}
        title="Delete Customer"
        message={`Are you sure you want to delete "${deleteTarget?.name}"? Customers with linked sales records cannot be deleted.`}
        onConfirm={handleDelete}
        onCancel={() => setDeleteTarget(null)}
      />
    </div>
  );
}
