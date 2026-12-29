import { formatLabel } from '../utils/formatters';

const STYLE_MAP = {
  ADMIN: 'badge-purple',
  SALES: 'badge-blue',
  NEW: 'badge-blue',
  CONTACTED: 'badge-amber',
  CONVERTED: 'badge-green',
  LOST: 'badge-red',
  OPEN: 'badge-blue',
  IN_PROGRESS: 'badge-amber',
  COMPLETED: 'badge-green',
  LOW: 'badge-slate',
  MEDIUM: 'badge-amber',
  HIGH: 'badge-red',
  PROPOSAL: 'badge-blue',
  NEGOTIATION: 'badge-amber',
  CLOSED_WON: 'badge-green',
  CLOSED_LOST: 'badge-red',
  REFERRAL: 'badge-purple',
  ADS: 'badge-amber',
  WEB: 'badge-blue',
};

export default function StatusBadge({ value }) {
  const cls = STYLE_MAP[value] || 'badge-slate';
  return <span className={`badge ${cls}`}>{formatLabel(value)}</span>;
}
