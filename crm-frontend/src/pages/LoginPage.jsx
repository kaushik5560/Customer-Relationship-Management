import { useState } from 'react';
import { Link, useLocation, useNavigate } from 'react-router-dom';
import { Lock, Mail, ArrowRight, ShieldCheck } from 'lucide-react';
import { useAuth } from '../context/AuthContext';
import { useToast } from '../context/ToastContext';
import { extractErrorMessage } from '../utils/formatters';

export default function LoginPage() {
  const { login } = useAuth();
  const { showToast } = useToast();
  const navigate = useNavigate();
  const location = useLocation();

  const [form, setForm] = useState({ email: '', password: '' });
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState('');

  const from = location.state?.from?.pathname || '/dashboard';

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setSubmitting(true);
    try {
      await login(form);
      showToast('Signed in successfully!');
      navigate(from, { replace: true });
    } catch (err) {
      setError(extractErrorMessage(err));
    } finally {
      setSubmitting(false);
    }
  };

  const fillDemo = (email, password) => {
    setForm({ email, password });
    setError('');
  };

  return (
    <div className="auth-layout">
      <div className="auth-hero">
        <div className="auth-hero-inner">
          <div className="brand-row">
            <div className="brand-mark large">P</div>
            <span className="brand-name-hero">PulseCRM</span>
          </div>
          <h1>Close deals faster with one centralized CRM.</h1>
          <p>
            Manage leads, customers, tasks, and sales pipelines with role-based JWT security,
            live analytics, and effortless team collaboration.
          </p>
          <div className="auth-feature-list">
            <div><ShieldCheck size={18} /> JWT + Spring Security RBAC (Admin & Sales)</div>
            <div><ShieldCheck size={18} /> Full CRUD Pipeline with Pagination & Export</div>
            <div><ShieldCheck size={18} /> Interactive Revenue & Lead Analytics</div>
          </div>
        </div>
      </div>

      <div className="auth-panel">
        <div className="auth-card">
          <h2>Sign in to PulseCRM</h2>
          <p className="auth-subtitle">Enter your credentials to access your workspace</p>

          {error && <div className="alert alert-error">{error}</div>}

          <form onSubmit={handleSubmit} className="form-stack">
            <label className="field">
              <span>Email address</span>
              <div className="input-icon-wrap">
                <Mail size={16} />
                <input
                  type="email"
                  required
                  placeholder="you@company.com"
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
                  placeholder="••••••••"
                  value={form.password}
                  onChange={(e) => setForm({ ...form, password: e.target.value })}
                />
              </div>
            </label>

            <button type="submit" className="btn btn-primary btn-block" disabled={submitting}>
              {submitting ? 'Signing in...' : 'Sign In'}
              {!submitting && <ArrowRight size={16} />}
            </button>
          </form>

          <div className="demo-accounts">
            <div className="demo-title">Quick Demo Credentials</div>
            <div className="demo-buttons">
              <button
                type="button"
                className="btn btn-secondary btn-sm"
                onClick={() => fillDemo('admin@crm.com', 'admin123')}
              >
                Admin Demo
              </button>
              <button
                type="button"
                className="btn btn-secondary btn-sm"
                onClick={() => fillDemo('sales@crm.com', 'sales123')}
              >
                Sales Rep Demo
              </button>
            </div>
          </div>

          <p className="auth-switch">
            Don&apos;t have an account? <Link to="/register">Create account</Link>
          </p>
        </div>
      </div>
    </div>
  );
}
