import React, { useCallback, useEffect, useMemo, useState } from 'react';
import { createRoot } from 'react-dom/client';
import { BrowserRouter, Link, NavLink, Navigate, Route, Routes, useNavigate } from 'react-router-dom';
import './styles.css';

const API = 'http://localhost:8080';
const getUser = () => {
  try {
    return JSON.parse(localStorage.getItem('resolvenow_user')) || null;
  } catch {
    return null;
  }
};
const clearAuth = () => {
  localStorage.removeItem('resolvenow_token');
  localStorage.removeItem('resolvenow_user');
};

async function request(path, options = {}) {
  const token = localStorage.getItem('resolvenow_token');
  let response;
  try {
    response = await fetch(`${API}${path}`, {
      ...options,
      headers: {
        'Content-Type': 'application/json',
        ...(token ? { Authorization: `Bearer ${token}` } : {}),
        ...(options.headers || {}),
      },
    });
  } catch {
    throw new Error('Unable to reach ResolveNow. Check that the backend is running.');
  }

  let body = null;
  try {
    body = await response.json();
  } catch {
    // Empty response body is acceptable.
  }

  if (response.status === 401) {
    clearAuth();
    window.dispatchEvent(new Event('auth:cleared'));
    throw new Error('Your session has expired. Please sign in again.');
  }
  if (response.status === 403) throw new Error('You do not have permission to perform this action.');
  if (response.status === 404) throw new Error(body?.message || 'The requested resource was not found.');
  if (response.status >= 500) throw new Error('The service is temporarily unavailable. Please try again.');
  if (!response.ok || body?.success === false) throw new Error(body?.message || 'Request failed.');

  return body?.data ?? body;
}

const values = (field) => ({
  category: ['IT', 'BILLING', 'NETWORK', 'TECHNICAL', 'CUSTOMER_SUPPORT', 'OTHER'],
  priority: ['LOW', 'MEDIUM', 'HIGH', 'CRITICAL'],
  department: ['IT', 'BILLING', 'NETWORK', 'TECHNICAL', 'CUSTOMER_SUPPORT'],
  status: ['ASSIGNED', 'IN_PROGRESS', 'COMPLETED'],
})[field];

const roleLinks = {
  CUSTOMER: [
    { to: '/dashboard', label: 'Dashboard' },
    { to: '/complaints', label: 'My Complaints' },
    { to: '/notifications', label: 'Notifications' },
  ],
  STAFF: [
    { to: '/dashboard', label: 'Dashboard' },
    { to: '/assignments', label: 'Assignments' },
    { to: '/notifications', label: 'Notifications' },
  ],
  ADMIN: [
    { to: '/dashboard', label: 'Dashboard' },
    { to: '/complaints', label: 'All Complaints' },
    { to: '/assignments', label: 'Assignments' },
    { to: '/notifications', label: 'Notifications' },
  ],
};

function Shell({ children }) {
  const user = getUser();
  const navigate = useNavigate();
  const links = useMemo(() => roleLinks[user?.role] || roleLinks.CUSTOMER, [user?.role]);

  const logout = () => {
    clearAuth();
    navigate('/login');
  };

  return (
    <div className="app">
      <header className="topbar">
        <Link className="brand" to="/dashboard">
          Resolve<span>Now</span>
        </Link>

        <nav className="main-nav" aria-label="Main navigation">
          {links.map((link) => (
            <NavLink key={link.to} to={link.to} className={({ isActive }) => (isActive ? 'nav-link active' : 'nav-link')}>
              {link.label}
            </NavLink>
          ))}
        </nav>

        <div className="profile">
          <div className="profile-details">
            <strong>{user?.name || user?.email || 'User'}</strong>
            <small>{user?.role || 'CUSTOMER'}</small>
          </div>
          <button className="link-button" onClick={logout}>
            Logout
          </button>
        </div>
      </header>
      <main>{children}</main>
    </div>
  );
}

function Protected({ children, allowedRoles = [] }) {
  const user = getUser();
  const hasToken = Boolean(localStorage.getItem('resolvenow_token'));

  if (!hasToken) {
    return <Navigate to="/login" replace />;
  }

  if (allowedRoles.length > 0 && !allowedRoles.includes(user?.role)) {
    return <Navigate to="/dashboard" replace />;
  }

  return <Shell>{children}</Shell>;
}

function Page({ title, children, action }) {
  return (
    <section className="page">
      <div className="page-heading">
        <div>
          <p className="eyebrow">RESOLVENOW</p>
          <h1>{title}</h1>
        </div>
        {action}
      </div>
      {children}
    </section>
  );
}

function ErrorMessage({ message }) {
  return message ? <div className="alert">{message}</div> : null;
}

function SuccessMessage({ message }) {
  return message ? <div className="alert success">{message}</div> : null;
}

function Login() {
  const [form, setForm] = useState({ email: '', password: '' });
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);
  const navigate = useNavigate();

  if (localStorage.getItem('resolvenow_token')) {
    return <Navigate to="/dashboard" replace />;
  }

  const submit = async (event) => {
    event.preventDefault();
    setBusy(true);
    setError('');

    try {
      const auth = await request('/api/auth/login', {
        method: 'POST',
        body: JSON.stringify(form),
      });

      localStorage.setItem('resolvenow_token', auth.token);
      localStorage.setItem('resolvenow_user', JSON.stringify(auth));
      navigate('/dashboard');
    } catch (err) {
      setError(err.message);
    } finally {
      setBusy(false);
    }
  };

  return (
    <div className="login">
      <div className="login-card">
        <div className="logo-mark">RN</div>
        <p className="eyebrow">SERVICE OPERATIONS</p>
        <h1>Welcome back</h1>
        <p className="muted">Sign in to manage customer requests and service work.</p>
        <ErrorMessage message={error} />

        <form onSubmit={submit}>
          <label>
            Email
            <input
              type="email"
              required
              value={form.email}
              onChange={(event) => setForm({ ...form, email: event.target.value })}
              placeholder="you@example.com"
            />
          </label>

          <label>
            Password
            <input
              type="password"
              required
              value={form.password}
              onChange={(event) => setForm({ ...form, password: event.target.value })}
              placeholder="••••••••"
            />
          </label>

          <button className="primary full" disabled={busy}>
            {busy ? 'Signing in…' : 'Sign in'}
          </button>
        </form>
      </div>
    </div>
  );
}

function Dashboard() {
  const user = getUser();
  const [complaints, setComplaints] = useState([]);
  const [assignments, setAssignments] = useState([]);
  const [notifications, setNotifications] = useState([]);
  const [error, setError] = useState('');

  useEffect(() => {
    let ignore = false;

    const load = async () => {
      setError('');
      try {
        const complaintPromise = user?.role === 'CUSTOMER'
          ? request(`/api/complaints/user/${user.id}`)
          : user?.role === 'ADMIN'
            ? request('/api/complaints')
            : Promise.resolve([]);

        const assignmentPromise = user?.role !== 'CUSTOMER'
          ? request('/api/assignments')
          : Promise.resolve([]);

        const notificationPromise = request(`/api/notifications/user/${user.id}`);

        const [complaintData, assignmentData, notificationData] = await Promise.all([
          complaintPromise,
          assignmentPromise,
          notificationPromise,
        ]);

        if (!ignore) {
          setComplaints(Array.isArray(complaintData) ? complaintData : []);
          setAssignments(Array.isArray(assignmentData) ? assignmentData : []);
          setNotifications(Array.isArray(notificationData) ? notificationData : []);
        }
      } catch (err) {
        if (!ignore) {
          setError(err.message);
        }
      }
    };

    load();
    return () => {
      ignore = true;
    };
  }, [user?.id, user?.role]);

  const name = user?.name?.split(' ')[0] || 'there';
  const dashboardGreeting = {
    CUSTOMER: 'Keep your requests moving.',
    STAFF: 'Stay on top of your assigned work.',
    ADMIN: 'Monitor operations across the service desk.',
  }[user?.role] || 'Keep every request moving.';

  const complaintCount = complaints.length;
  const openCount = complaints.filter((item) => !['COMPLETED', 'RESOLVED', 'CLOSED'].includes(String(item.status || '').toUpperCase())).length;
  const assignmentCount = assignments.length;
  const inProgressCount = assignments.filter((item) => String(item.status || '').toUpperCase() === 'IN_PROGRESS').length;
  const unreadCount = notifications.filter((item) => !item.read).length;

  return (
    <Page title={`Good to see you, ${name}`}>
      <div className="hero">
        <div>
          <h2>{dashboardGreeting}</h2>
          <p>Track complaints, coordinate assignments, and keep service updates visible in one place.</p>
        </div>

        {user?.role === 'CUSTOMER' ? (
          <Link className="primary" to="/complaints">
            + Create Complaint
          </Link>
        ) : user?.role === 'STAFF' ? (
          <Link className="primary" to="/assignments">
            View Assignments
          </Link>
        ) : (
          <>
            <Link className="primary" to="/complaints">
              View Complaints
            </Link>
            <Link className="secondary" to="/assignments">
              Manage Assignments
            </Link>
          </>
        )}
      </div>

      <ErrorMessage message={error} />

      <div className="cards">
        {user?.role === 'CUSTOMER' ? (
          <>
            <Link to="/complaints" className="stat">
              <span>◉</span>
              <strong>My Complaints</strong>
              <small>{complaintCount} total requests</small>
            </Link>
            <Link to="/complaints" className="stat">
              <span>↗</span>
              <strong>Open / Active</strong>
              <small>{openCount} active requests</small>
            </Link>
            <Link to="/notifications" className="stat">
              <span>◌</span>
              <strong>Notifications</strong>
              <small>{unreadCount} unread</small>
            </Link>
          </>
        ) : user?.role === 'STAFF' ? (
          <>
            <Link to="/assignments" className="stat">
              <span>◉</span>
              <strong>Assigned Complaints</strong>
              <small>{assignmentCount} assignments</small>
            </Link>
            <Link to="/assignments" className="stat">
              <span>↗</span>
              <strong>In Progress</strong>
              <small>{inProgressCount} active items</small>
            </Link>
            <Link to="/notifications" className="stat">
              <span>◌</span>
              <strong>Notifications</strong>
              <small>{unreadCount} unread</small>
            </Link>
          </>
        ) : (
          <>
            <Link to="/complaints" className="stat">
              <span>◉</span>
              <strong>Total Complaints</strong>
              <small>{complaintCount} across the system</small>
            </Link>
            <Link to="/assignments" className="stat">
              <span>↗</span>
              <strong>Assignments</strong>
              <small>{assignmentCount} active assignments</small>
            </Link>
            <Link to="/notifications" className="stat">
              <span>◌</span>
              <strong>Notifications</strong>
              <small>{unreadCount} unread</small>
            </Link>
          </>
        )}
      </div>
    </Page>
  );
}

function Complaints() {
  const user = getUser();
  const [items, setItems] = useState([]);
  const [error, setError] = useState('');
  const [open, setOpen] = useState(false);
  const [success, setSuccess] = useState('');

  const load = useCallback(async () => {
    if (!user) return;

    try {
      setError('');
      let data = [];

      if (user.role === 'CUSTOMER') {
        data = await request(`/api/complaints/user/${user.id}`);
      } else if (user.role === 'ADMIN') {
        data = await request('/api/complaints');
      }

      setItems(Array.isArray(data) ? data : []);
    } catch (err) {
      setError(err.message);
    }
  }, [user]);

  useEffect(() => {
    load();
  }, [load]);

  if (!user) {
    return <Navigate to="/login" replace />;
  }

  const title = user.role === 'ADMIN' ? 'All Complaints' : 'Complaints';

  return (
    <Page
      title={title}
      action={
        user.role === 'CUSTOMER' ? (
          <button className="primary" onClick={() => setOpen((value) => !value)}>
            + Create Complaint
          </button>
        ) : null
      }
    >
      <ErrorMessage message={error} />
      <SuccessMessage message={success} />

      {user.role === 'CUSTOMER' && open && (
        <ComplaintForm
          onDone={() => {
            setOpen(false);
            setSuccess('Complaint created successfully.');
            load();
          }}
        />
      )}

      {user.role === 'STAFF' ? (
        <div className="panel empty-state">
          <h3>Staff complaint review</h3>
          <p>Use the assignments area to view and update the work assigned to you. This view is intentionally limited to the current backend support.</p>
        </div>
      ) : (
        <div className="table-wrap">
          <table>
            <thead>
              <tr>
                <th>Request</th>
                <th>Category</th>
                <th>Priority</th>
                <th>Status</th>
                <th>Created</th>
              </tr>
            </thead>
            <tbody>
              {items.map((complaint) => (
                <tr key={complaint.id}>
                  <td>
                    <strong>{complaint.title}</strong>
                    <small>{complaint.description}</small>
                  </td>
                  <td>{complaint.category}</td>
                  <td><Badge value={complaint.priority} /></td>
                  <td><Badge value={complaint.status} /></td>
                  <td>{complaint.createdAt ? new Date(complaint.createdAt).toLocaleDateString() : '—'}</td>
                </tr>
              ))}
              {!items.length && (
                <tr>
                  <td colSpan="5" className="empty">
                    No complaints found.
                  </td>
                </tr>
              )}
            </tbody>
          </table>
        </div>
      )}
    </Page>
  );
}

function ComplaintForm({ onDone }) {
  const user = getUser();
  const [form, setForm] = useState({ title: '', description: '', category: 'IT', priority: 'MEDIUM' });
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);

  const submit = async (event) => {
    event.preventDefault();
    setBusy(true);
    setError('');

    try {
      await request('/api/complaints', {
        method: 'POST',
        body: JSON.stringify({ ...form, userId: user.id }),
      });

      onDone();
    } catch (err) {
      setError(err.message);
    } finally {
      setBusy(false);
    }
  };

  return (
    <form className="panel form-grid" onSubmit={submit}>
      <h3>New complaint</h3>
      <ErrorMessage message={error} />

      <label>
        Title
        <input
          required
          minLength="5"
          value={form.title}
          onChange={(event) => setForm({ ...form, title: event.target.value })}
        />
      </label>

      <label>
        Description
        <textarea
          required
          minLength="10"
          rows="3"
          value={form.description}
          onChange={(event) => setForm({ ...form, description: event.target.value })}
        />
      </label>

      <label>
        Category
        <select value={form.category} onChange={(event) => setForm({ ...form, category: event.target.value })}>
          {values('category').map((value) => (
            <option key={value} value={value}>
              {value}
            </option>
          ))}
        </select>
      </label>

      <label>
        Priority
        <select value={form.priority} onChange={(event) => setForm({ ...form, priority: event.target.value })}>
          {values('priority').map((value) => (
            <option key={value} value={value}>
              {value}
            </option>
          ))}
        </select>
      </label>

      <div>
        <button className="primary" disabled={busy}>
          {busy ? 'Sending…' : 'Submit complaint'}
        </button>
        <button type="button" className="secondary" onClick={onDone}>
          Cancel
        </button>
      </div>
    </form>
  );
}

function Assignments() {
  const user = getUser();
  const [items, setItems] = useState([]);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');

  const load = useCallback(async () => {
    try {
      setError('');
      const data = await request('/api/assignments');
      const list = Array.isArray(data) ? data : [];
      const filtered = user?.role === 'STAFF'
        ? list.filter((assignment) => {
            const assigned = String(assignment.assignedTo || '').toLowerCase();
            const currentUser = [user?.email, user?.name, String(user?.id || '')].filter(Boolean).map((value) => value.toLowerCase());
            return !assigned || currentUser.some((value) => assigned.includes(value));
          })
        : list;

      setItems(filtered);
    } catch (err) {
      setError(err.message);
    }
  }, [user?.email, user?.id, user?.name, user?.role]);

  useEffect(() => {
    load();
  }, [load]);

  const update = async (assignment, nextStatus) => {
    try {
      setError('');
      await request(`/api/assignments/${assignment.id}`, {
        method: 'PUT',
        body: JSON.stringify({
          status: nextStatus,
          assignedTo: assignment.assignedTo,
          notes: assignment.notes || '',
        }),
      });

      setSuccess('Assignment status updated successfully.');
      load();
    } catch (err) {
      setError(err.message);
    }
  };

  if (!user) {
    return <Navigate to="/login" replace />;
  }

  return (
    <Page title={user.role === 'ADMIN' ? 'Assignments' : 'My Assignments'}>
      <ErrorMessage message={error} />
      <SuccessMessage message={success} />

      <div className="table-wrap">
        <table>
          <thead>
            <tr>
              <th>Complaint</th>
              <th>Department</th>
              <th>Assigned to</th>
              <th>Status</th>
              <th>Update</th>
            </tr>
          </thead>
          <tbody>
            {items.map((assignment) => (
              <tr key={assignment.id}>
                <td>#{assignment.complaintId}</td>
                <td>{assignment.department}</td>
                <td>{assignment.assignedTo || 'Unassigned'}</td>
                <td><Badge value={assignment.status} /></td>
                <td>
                  <select value={assignment.status || ''} onChange={(event) => update(assignment, event.target.value)}>
                    {values('status').map((value) => (
                      <option key={value} value={value}>
                        {value}
                      </option>
                    ))}
                  </select>
                </td>
              </tr>
            ))}
            {!items.length && (
              <tr>
                <td colSpan="5" className="empty">
                  No assignments found.
                </td>
              </tr>
            )}
          </tbody>
        </table>
      </div>
    </Page>
  );
}

function Notifications() {
  const user = getUser();
  const [items, setItems] = useState([]);
  const [error, setError] = useState('');

  const load = useCallback(async () => {
    if (!user) return;

    try {
      const path = user.role === 'ADMIN' ? '/api/notifications' : `/api/notifications/user/${user.id}`;
      const data = await request(path);
      setItems(Array.isArray(data) ? data : []);
    } catch (err) {
      setError(err.message);
    }
  }, [user]);

  useEffect(() => {
    load();
  }, [load]);

  const read = async (id) => {
    try {
      await request(`/api/notifications/${id}/read`, { method: 'PUT' });
      load();
    } catch (err) {
      setError(err.message);
    }
  };

  if (!user) {
    return <Navigate to="/login" replace />;
  }

  return (
    <Page title="Notifications">
      <ErrorMessage message={error} />
      <div className="notifications">
        {items.map((notification) => (
          <div className={`notification ${notification.read ? 'read' : ''}`} key={notification.id}>
            <div className="dot" />
            <div>
              <strong>{String(notification.type || 'UPDATE').replaceAll('_', ' ')}</strong>
              <p>{notification.message}</p>
              <small>{notification.createdAt ? new Date(notification.createdAt).toLocaleString() : ''}</small>
            </div>
            {!notification.read && (
              <button className="link-button" onClick={() => read(notification.id)}>
                Mark read
              </button>
            )}
          </div>
        ))}

        {!items.length && <div className="empty panel">You're all caught up.</div>}
      </div>
    </Page>
  );
}

function Badge({ value }) {
  const label = String(value || '—').replaceAll('_', ' ');
  const style = String(value || '').toLowerCase();
  return <span className={`badge ${style}`}>{label}</span>;
}

function App() {
  const token = localStorage.getItem('resolvenow_token');

  return (
    <Routes>
      <Route path="/login" element={token ? <Navigate to="/dashboard" replace /> : <Login />} />
      <Route path="/dashboard" element={<Protected><Dashboard /></Protected>} />
      <Route path="/complaints" element={<Protected allowedRoles={['CUSTOMER', 'STAFF', 'ADMIN']}><Complaints /></Protected>} />
      <Route path="/assignments" element={<Protected allowedRoles={['STAFF', 'ADMIN']}><Assignments /></Protected>} />
      <Route path="/notifications" element={<Protected allowedRoles={['CUSTOMER', 'STAFF', 'ADMIN']}><Notifications /></Protected>} />
      <Route path="*" element={<Navigate to={token ? '/dashboard' : '/login'} replace />} />
    </Routes>
  );
}

window.addEventListener('auth:cleared', () => {
  if (location.pathname !== '/login') {
    location.href = '/login';
  }
});

createRoot(document.getElementById('root')).render(
  <BrowserRouter>
    <App />
  </BrowserRouter>,
);
