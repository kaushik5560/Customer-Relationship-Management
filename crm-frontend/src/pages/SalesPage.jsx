import { useCallback, useEffect, useState } from 'react';
import { Plus, Search, Pencil, Download, Briefcase } from 'lucide-react';
import { saleService } from '../services/saleService';
import { customerService } from '../services/customerService';
import { userService } from '../services/userService';
import { useAuth } from '../context/AuthContext';
import { useToast } from '../context/ToastContext';
import Modal from '../components/Modal';
import Pagination from '../components/Pagination';
import { SALE_STATUSES } from '../utils/constants';
import { exportToCsv } from '../utils/csvExport';
import { extractErrorMessage, formatCurrency, formatDate, formatLabel } from '../utils/formatters';

const EMPTY_FORM = {
  customerId: '',
  amount: '',
  status: 'PROPOSAL',
  date: new Date().toISOString().slice(0, 10),
  assignedSalesRepId: '',
};

export default function SalesPage() {
  const { isAdmin } = useAuth();
  const { showToast } = useToast();

  const [data, setData] = useState({ content: [], page: 0, size: 8, totalElements: 0, totalPages: 0 });
  const [search, setSearch] = useState('');
  const [statusFilter, setStatusFilter] = useState('');
  const [page, setPage] = useState(0);
  const [customers, setCustomers] = useState([]);
  const [users, setUsers] = useState([]);
  const [loading, setLoading] = useState(true);

  const [modalOpen, setModalOpen] = useState(false);
  const [editing, setEditing] = useState(null);
  const [form, setForm] = useState(EMPTY_FORM);
  const [saving, setSaving] = useState(false);

  const loadSales = useCallback(async () => {
    setLoading(true);
    try {
      const params = { page, size: 8 };
      if (search.trim()) params.search = search.trim();
      if (statusFilter) params.status = statusFilter;
      const res = await saleService.list(params);
      setData(res);
    } catch (err) {
      showToast(extractErrorMessage(err), 'error');
    } finally {
      setLoading(false);
    }
  }, [page, search, statusFilter, showToast]);

  useEffect(() => {
    loadSales();
  }, [loadSales]);

  useEffect(() => {
    customerService
      .list({ page: 0, size: 100 })
      .then((res) => setCustomers(res.content || []))
      .catch(() => {});
    if (isAdmin) {
      userService.getAll().then(setUsers).catch(() => {});
    }
  }, [isAdmin]);

  const openAdd = () => {
    setEditing(null);
    setForm({
      ...EMPTY_FORM,
      customerId: customers[0]?.id ? String(customers[0].id) : '',
    });
    setModalOpen(true);
  };

  const openEdit = (sale) => {
    setEditing(sale);
    setForm({
      customerId: sale.customerId ? String(sale.customerId) : '',
      amount: sale.amount ?? '',
      status: sale.status || 'PROPOSAL',
      date: sale.date || new Date().toISOString().slice(0, 10),
      assignedSalesRepId: sale.assignedSalesRepId ? String(sale.assignedSalesRepId) : '',
    });
    setModalOpen(true);
  };

  const handleSave = async (e) => {
    e.preventDefault();
    setSaving(true);
    try {
      const payload = {
        customerId: Number(form.customerId),
        amount: Number(form.amount),
        status: form.status,
        date: form.date,
        assignedSalesRepId: form.assignedSalesRepId ? Number(form.assignedSalesRepId) : null,
      };
      if (editing) {
        await saleService.update(editing.id, payload);
        showToast('Deal updated successfully');
      } else {
        await saleService.create(payload);
        showToast('Deal created successfully');
      }
      setModalOpen(false);
      loadSales();
    } catch (err) {
      showToast(extractErrorMessage(err), 'error');
    } finally {
      setSaving(false);
    }
  };

  const handleQuickStatus = async (sale, nextStatus) => {
    try {
      await saleService.update(sale.id, {
        customerId: sale.customerId,
        amount: sale.amount,
        status: nextStatus,
        date: sale.date,
        assignedSalesRepId: sale.assignedSalesRepId,
      });
      showToast(`Deal moved to ${formatLabel(nextStatus)}`);
      loadSales();
    } catch (err) {
      showToast(extractErrorMessage(err), 'error');
    }
  };

  const handleExport = () => {
    exportToCsv('sales_pipeline_report', [
      { label: 'ID', accessor: 'id' },
      { label: 'Customer', accessor: 'customerName' },
      { label: 'Company', accessor: 'customerCompany' },
      { label: 'Amount (INR)', accessor: 'amount' },
      { label: 'Status', accessor: (r) => formatLabel(r.status) },
      { label: 'Date', accessor: 'date' },
      { label: 'Assigned Sales Rep', accessor: 'assignedSalesRepName' },
    ], data.content);
    showToast('Exported sales CSV', 'info');
  };

  const pageTotal = data.content.reduce((sum, s) => sum + Number(s.amount || 0), 0);

  return (
    <div className="page-stack">
      <div className="page-header">
        <div>
          <h1>Sales Pipeline</h1>
          <p className="page-subtitle">Track active deals linked to customers and update deal stages.</p>
        </div>
        <div className="header-actions">
          <button className="btn btn-secondary" onClick={handleExport} disabled={!data.content.length}>
            <Download size={16} /> Export CSV
          </button>
          <button className="btn btn-primary" onClick={openAdd} disabled={customers.length === 0}>
            <Plus size={16} /> Add Deal
          </button>
        </div>
      </div>

      {/* Stage Filter Chips + Page Total */}
      <div className="pipeline-bar">
        <div className="chip-row">
          <button
            className={`chip ${statusFilter === '' ? 'active' : ''}`}
            onClick={() => { setStatusFilter(''); setPage(0); }}
          >
            All Stages
          </button>
          {SALE_STATUSES.map((s) => (
            <button
              key={s.value}
              className={`chip ${statusFilter === s.value ? 'active' : ''}`}
              onClick={() => { setStatusFilter(s.value); setPage(0); }}
            >
              {s.label}
            </button>
          ))}
        </div>
        <div className="pipeline-total">
          Visible Total: <strong>{formatCurrency(pageTotal)}</strong>
        </div>
      </div>

      {customers.length === 0 && (
        <div className="alert alert-info">
          Add at least one customer first before creating a sales deal (sales must be linked to a customer).
        </div>
      )}

      <div className="card">
        <div className="toolbar">
          <div className="input-icon-wrap search-box">
            <Search size={16} />
            <input
              type="text"
              placeholder="Search by customer or company..."
              value={search}
              onChange={(e) => { setSearch(e.target.value); setPage(0); }}
            />
          </div>
        </div>

        {loading ? (
          <div className="table-loader"><div className="spinner" /></div>
        ) : data.content.length === 0 ? (
          <div className="empty-state">
            <Briefcase size={36} />
            <h4>No sales deals found</h4>
            <p>Create a deal to start tracking your revenue pipeline.</p>
          </div>
        ) : (
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>Deal #</th>
                  <th>Customer</th>
                  <th>Amount</th>
                  <th>Stage</th>
                  <th>Date</th>
                  <th>Assigned Rep</th>
                  <th className="text-right">Actions</th>
                </tr>
              </thead>
              <tbody>
                {data.content.map((sale) => (
                  <tr key={sale.id}>
                    <td className="muted-sm">#{sale.id}</td>
                    <td>
                      <div className="cell-primary">{sale.customerName}</div>
                      <div className="cell-sub">{sale.customerCompany || '—'}</div>
                    </td>
                    <td className="amount-cell">{formatCurrency(sale.amount)}</td>
                    <td>
                      <select
                        className="inline-select"
                        value={sale.status}
                        onChange={(e) => handleQuickStatus(sale, e.target.value)}
                      >
                        {SALE_STATUSES.map((s) => (
                          <option key={s.value} value={s.value}>{s.label}</option>
                        ))}
                      </select>
                    </td>
                    <td>{formatDate(sale.date)}</td>
                    <td>{sale.assignedSalesRepName || 'Unassigned'}</td>
                    <td className="text-right">
                      <button className="icon-btn" onClick={() => openEdit(sale)} title="Edit Deal">
                        <Pencil size={15} />
                      </button>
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
        title={editing ? `Edit Deal #${editing.id}` : 'Add Sales Deal'}
        onClose={() => setModalOpen(false)}
      >
        <form onSubmit={handleSave} className="form-grid">
          <label className="field full">
            <span>Customer *</span>
            <select
              required
              value={form.customerId}
              onChange={(e) => setForm({ ...form, customerId: e.target.value })}
            >
              <option value="" disabled>Select customer</option>
              {customers.map((c) => (
                <option key={c.id} value={c.id}>
                  {c.name}{c.company ? ` — ${c.company}` : ''}
                </option>
              ))}
            </select>
          </label>
          <label className="field">
            <span>Amount (INR) *</span>
            <input
              type="number"
              min="1"
              step="0.01"
              required
              value={form.amount}
              onChange={(e) => setForm({ ...form, amount: e.target.value })}
              placeholder="150000"
            />
          </label>
          <label className="field">
            <span>Deal Date *</span>
            <input
              type="date"
              required
              value={form.date}
              onChange={(e) => setForm({ ...form, date: e.target.value })}
            />
          </label>
          <label className="field">
            <span>Status</span>
            <select
              value={form.status}
              onChange={(e) => setForm({ ...form, status: e.target.value })}
            >
              {SALE_STATUSES.map((s) => (
                <option key={s.value} value={s.value}>{s.label}</option>
              ))}
            </select>
          </label>
          {isAdmin && (
            <label className="field">
              <span>Assigned Sales Rep</span>
              <select
                value={form.assignedSalesRepId}
                onChange={(e) => setForm({ ...form, assignedSalesRepId: e.target.value })}
              >
                <option value="">Same as Customer Rep</option>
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
              {saving ? 'Saving...' : editing ? 'Save Changes' : 'Create Deal'}
            </button>
          </div>
        </form>
      </Modal>
    </div>
  );
}
