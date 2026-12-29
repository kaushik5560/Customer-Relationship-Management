import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { User, Mail, Lock, Shield, ArrowRight } from 'lucide-react';
import { useAuth } from '../context/AuthContext';
import { useToast } from '../context/ToastContext';
import { ROLES } from '../utils/constants';
import { extractErrorMessage } from '../utils/formatters';

export default function RegisterPage() {
  const { register } = useAuth();
  const { showToast } = useToast();
  const navigate = useNavigate();

  const [form, setForm] = useState({
    fullName: '',
    email: '',
    password: '',
    role: 'SALES',
  });
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState('');

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    if (form.password.length < 6) {
      setError('Password must be at least 6 characters.');
      return;
    }
    setSubmitting(true);
    try {
      await register(form);
      showToast('Account created successfully!');
      navigate('/dashboard', { replace: true });
    } catch (err) {
      setError(extractErrorMessage(err));
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="auth-layout">
      <div className="auth-hero">
        <div className="auth-hero-inner">
          <div className="brand-row">
            <div className="brand-mark large">P</div>
            <span className="brand-name-hero">PulseCRM</span>
          </div>
          <h1>Empower your sales team from day one.</h1>
          <p>
            Choose an <strong>Admin</strong> account to oversee the full organization and assign
            records, or a <strong>Sales Rep</strong> account to focus on your customers, leads,
            tasks, and deals.
          </p>
        </div>
      </div>

      <div className="auth-panel">
        <div className="auth-card">
          <h2>Create your account</h2>
          <p className="auth-subtitle">Start managing your CRM workspace in seconds</p>

          {error && <div className="alert alert-error">{error}</div>}

          <form onSubmit={handleSubmit} className="form-stack">
            <label className="field">
              <span>Full name</span>
              <div className="input-icon-wrap">
                <User size={16} />
                <input
                  type="text"
                  required
                  placeholder="Priya Verma"
                  value={form.fullName}
                  onChange={(e) => setForm({ ...form, fullName: e.target.value })}
                />
              </div>
            </label>

            <label className="field">
              <span>Email address</span>
              <div className="input-icon-wrap">
                <Mail size={16} />
                <input
                  type="email"
                  required
                  placeholder="priya@company.com"
                  value={form.email}
                  onChange={(e) => setForm({ ...form, email: e.target.value })}
                />
              </div>
            </label>

            <label className="field">
              <span>Password</span>
              <div className="input-icon-wrap">
                <Lock size={16} />
                <input
                  type="password"
                  required
                  minLength={6}
                  placeholder="Minimum 6 characters"
                  value={form.password}
                  onChange={(e) => setForm({ ...form, password: e.target.value })}
                />
              </div>
            </label>

            <label className="field">
              <span>Role</span>
              <div className="input-icon-wrap">
                <Shield size={16} />
                <select
                  value={form.role}
                  onChange={(e) => setForm({ ...form, role: e.target.value })}
                >
                  {ROLES.map((r) => (
                    <option key={r.value} value={r.value}>
                      {r.label}
                    </option>
                  ))}
                </select>
              </div>
            </label>

            <button type="submit" className="btn btn-primary btn-block" disabled={submitting}>
              {submitting ? 'Creating account...' : 'Create Account'}
              {!submitting && <ArrowRight size={16} />}
            </button>
          </form>

          <p className="auth-switch">
            Already have an account? <Link to="/login">Sign in</Link>
          </p>
        </div>
      </div>
    </div>
  );
}
