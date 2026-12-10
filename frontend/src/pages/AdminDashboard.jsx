import { useEffect, useState } from 'react';
import { useLocation, useNavigate } from 'react-router-dom';

import Navbar from '../components/Navbar.jsx';
import EmptyState from '../components/EmptyState.jsx';
import Loader from '../components/Loader.jsx';
import { getErrorMessage } from '../api/axiosClient.js';
import {
    approveEvent,
    approveOrganizer,
    createAdmin,
    getAdminUsers,
    getPendingEvents,
    rejectEvent,
    updateUserRole,
    updateUserStatus,
} from '../services/adminService.js';
import { getCurrentUser, logoutUser } from '../services/authService.js';

import './AdminDashboard.css';

const PAGE_SIZE = 20;
const TABS = [
    { id: 'events', label: 'Pending events' },
    { id: 'organizers', label: 'Organizers' },
    { id: 'users', label: 'Manage users' },
];
const ROLES = ['CLIENT', 'ORGANIZER', 'ADMIN'];
const STATUSES = ['PENDING', 'ACTIVE', 'REJECTED', 'SUSPENDED'];

function formatDate(value) {
    if (!value) return 'Date not provided';

    const date = new Date(value);
    return Number.isNaN(date.getTime())
        ? value
        : date.toLocaleString(undefined, {
              dateStyle: 'medium',
              timeStyle: 'short',
          });
}

function getEventDetails(item) {
    return item?.event || item || {};
}

export default function AdminDashboard() {
    const navigate = useNavigate();
    const location = useLocation();
    const user = getCurrentUser();
    const currentRole = user?.role;
    const authorized = Boolean(
        localStorage.getItem('accessToken') && currentRole === 'ADMIN'
    );
    const tab = location.pathname === '/admin/users'
        ? 'users'
        : location.pathname === '/admin/organizers'
          ? 'organizers'
          : 'events';
    const [page, setPage] = useState(0);
    const [roleFilter, setRoleFilter] = useState('');
    const [statusFilter, setStatusFilter] = useState('');
    const [events, setEvents] = useState([]);
    const [organizers, setOrganizers] = useState([]);
    const [users, setUsers] = useState([]);
    const [totalPages, setTotalPages] = useState(0);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState('');
    const [notice, setNotice] = useState('');
    const [reload, setReload] = useState(0);
    const [busyId, setBusyId] = useState(null);
    const [rejectingEvent, setRejectingEvent] = useState(null);
    const [rejectReason, setRejectReason] = useState('');
    const [editingUserId, setEditingUserId] = useState(null);
    const [editRole, setEditRole] = useState('');
    const [editStatus, setEditStatus] = useState('');
    const [showCreateAdmin, setShowCreateAdmin] = useState(false);
    const [adminForm, setAdminForm] = useState({
        name: '',
        email: '',
        phone: '',
        password: '',
    });

    useEffect(() => {
        if (!localStorage.getItem('accessToken')) {
            navigate('/login', {
                replace: true,
                state: { from: location.pathname },
            });
        } else if (currentRole !== 'ADMIN') {
            navigate('/', { replace: true });
        }
    }, [currentRole, location.pathname, navigate]);

    useEffect(() => {
        if (!authorized) return undefined;

        let cancelled = false;

        async function loadTab() {
            setLoading(true);
            setError('');
            setNotice('');

            try {
                if (tab === 'events') {
                    const result = await getPendingEvents(page, PAGE_SIZE);
                    if (!cancelled) {
                        setEvents(result.content || []);
                        setTotalPages(result.totalPages || 0);
                    }
                } else if (tab === 'organizers') {
                    const result = await getAdminUsers({
                        role: 'ORGANIZER',
                        status: 'PENDING',
                        page,
                        size: PAGE_SIZE,
                    });
                    if (!cancelled) {
                        setOrganizers(result.content || []);
                        setTotalPages(result.totalPages || 0);
                    }
                } else {
                    const result = await getAdminUsers({
                        role: roleFilter,
                        status: statusFilter,
                        page,
                        size: PAGE_SIZE,
                    });
                    if (!cancelled) {
                        setUsers(result.content || []);
                        setTotalPages(result.totalPages || 0);
                    }
                }
            } catch (requestError) {
                if (cancelled) return;

                if (requestError.response?.status === 401) {
                    logoutUser();
                    navigate('/login', {
                        replace: true,
                        state: { from: location.pathname },
                    });
                    return;
                }

                setError(
                    requestError.response?.status === 403
                        ? 'Your account is not allowed to access the admin dashboard.'
                        : getErrorMessage(requestError, 'Could not load this list.')
                );
            } finally {
                if (!cancelled) setLoading(false);
            }
        }

        loadTab();
        return () => {
            cancelled = true;
        };
    }, [
        authorized,
        location.pathname,
        navigate,
        page,
        reload,
        roleFilter,
        statusFilter,
        tab,
    ]);

    function changeTab(nextTab) {
        navigate(nextTab === 'events' ? '/admin/events' : `/admin/${nextTab}`);
        setPage(0);
        setError('');
        setNotice('');
    }

    function refresh(message) {
        setNotice(message);
        setReload((value) => value + 1);
    }

    async function handleEventApproval(id) {
        setBusyId(id);
        setError('');
        try {
            await approveEvent(id);
            refresh('Event approved and published.');
        } catch (requestError) {
            setError(getErrorMessage(requestError, 'Could not approve this event.'));
        } finally {
            setBusyId(null);
        }
    }

    async function handleEventRejection(event) {
        const reason = rejectReason.trim();
        if (!reason) {
            setError('Enter a reason before rejecting the event.');
            return;
        }

        setBusyId(event.id);
        setError('');
        try {
            await rejectEvent(event.id, reason);
            refresh('Event rejected.');
            setRejectingEvent(null);
            setRejectReason('');
        } catch (requestError) {
            setError(getErrorMessage(requestError, 'Could not reject this event.'));
        } finally {
            setBusyId(null);
        }
    }

    async function handleOrganizerAction(organizer, action) {
        setBusyId(organizer.id);
        setError('');
        try {
            if (action === 'approve') {
                await approveOrganizer(organizer.id);
                refresh('Organizer approved.');
            } else {
                await updateUserStatus(organizer.id, 'REJECTED');
                refresh('Organizer rejected.');
            }
        } catch (requestError) {
            setError(getErrorMessage(requestError, 'Could not update this organizer.'));
        } finally {
            setBusyId(null);
        }
    }

    function startEditingUser(user) {
        setEditingUserId(user.id);
        setEditRole(user.role);
        setEditStatus(user.status);
        setError('');
    }

    async function saveUser(user) {
        setBusyId(user.id);
        setError('');
        try {
            if (editRole !== user.role) {
                const updatedUser = await updateUserRole(user.id, editRole);
                setUsers((current) =>
                    current.map((item) =>
                        item.id === user.id ? { ...item, ...updatedUser } : item
                    )
                );
            }
            if (editStatus !== user.status) {
                const updatedUser = await updateUserStatus(user.id, editStatus);
                setUsers((current) =>
                    current.map((item) =>
                        item.id === user.id ? { ...item, ...updatedUser } : item
                    )
                );
            }
            setEditingUserId(null);
            setNotice('User updated.');
        } catch (requestError) {
            setError(getErrorMessage(requestError, 'Could not update this user.'));
        } finally {
            setBusyId(null);
        }
    }

    async function handleCreateAdmin(event) {
        event.preventDefault();
        setBusyId('new-admin');
        setError('');
        try {
            await createAdmin(adminForm);
            refresh('Administrator account created.');
            setAdminForm({ name: '', email: '', phone: '', password: '' });
            setShowCreateAdmin(false);
        } catch (requestError) {
            setError(getErrorMessage(requestError, 'Could not create the administrator.'));
        } finally {
            setBusyId(null);
        }
    }

    const listEmpty = tab === 'events'
        ? events.length === 0
        : tab === 'organizers'
          ? organizers.length === 0
          : users.length === 0;

    return (
        <div className="admin-page">
            <Navbar />
            <main className="admin-main">
                <header className="admin-heading">
                    <div>
                        <p className="admin-eyebrow">ADMINISTRATION</p>
                        <h1>Review and manage</h1>
                        <p className="admin-subtitle">
                            Approve events and organizers, and manage user accounts.
                        </p>
                    </div>
                    {tab === 'users' && (
                        <button
                            className="admin-button admin-button--primary"
                            onClick={() => setShowCreateAdmin((open) => !open)}
                        >
                            {showCreateAdmin ? 'Cancel' : '＋ Create admin'}
                        </button>
                    )}
                </header>

                <div className="admin-tabs" role="tablist" aria-label="Admin sections">
                    {TABS.map((item) => (
                        <button
                            key={item.id}
                            type="button"
                            role="tab"
                            aria-selected={tab === item.id}
                            className={tab === item.id ? 'is-active' : ''}
                            onClick={() => changeTab(item.id)}
                        >
                            {item.label}
                        </button>
                    ))}
                </div>

                {tab === 'users' && showCreateAdmin && (
                    <form className="admin-create-form" onSubmit={handleCreateAdmin}>
                        <div className="admin-section-heading">
                            <div>
                                <h2>Create administrator</h2>
                                <p>This account will be created with the ADMIN role.</p>
                            </div>
                        </div>
                        <div className="admin-form-grid">
                            <label>
                                Full name
                                <input
                                    required
                                    minLength="3"
                                    maxLength="100"
                                    value={adminForm.name}
                                    onChange={(event) =>
                                        setAdminForm({ ...adminForm, name: event.target.value })
                                    }
                                />
                            </label>
                            <label>
                                Email
                                <input
                                    type="email"
                                    required
                                    maxLength="254"
                                    value={adminForm.email}
                                    onChange={(event) =>
                                        setAdminForm({ ...adminForm, email: event.target.value })
                                    }
                                />
                            </label>
                            <label>
                                Phone
                                <input
                                    type="tel"
                                    required
                                    pattern="01[0125][0-9]{8}"
                                    title="Enter a valid Egyptian mobile number."
                                    value={adminForm.phone}
                                    onChange={(event) =>
                                        setAdminForm({ ...adminForm, phone: event.target.value })
                                    }
                                />
                            </label>
                            <label>
                                Temporary password
                                <input
                                    type="password"
                                    required
                                    minLength="8"
                                    maxLength="72"
                                    autoComplete="new-password"
                                    value={adminForm.password}
                                    onChange={(event) =>
                                        setAdminForm({
                                            ...adminForm,
                                            password: event.target.value,
                                        })
                                    }
                                />
                            </label>
                        </div>
                        <button
                            className="admin-button admin-button--primary"
                            type="submit"
                            disabled={busyId === 'new-admin'}
                        >
                            {busyId === 'new-admin' ? 'Creating…' : 'Create administrator'}
                        </button>
                    </form>
                )}

                {tab === 'users' && (
                    <div className="admin-filters">
                        <label>
                            Role
                            <select
                                value={roleFilter}
                                onChange={(event) => {
                                    setRoleFilter(event.target.value);
                                    setPage(0);
                                }}
                            >
                                <option value="">All roles</option>
                                {ROLES.map((role) => (
                                    <option key={role} value={role}>{role}</option>
                                ))}
                            </select>
                        </label>
                        <label>
                            Status
                            <select
                                value={statusFilter}
                                onChange={(event) => {
                                    setStatusFilter(event.target.value);
                                    setPage(0);
                                }}
                            >
                                <option value="">All statuses</option>
                                {STATUSES.map((status) => (
                                    <option key={status} value={status}>{status}</option>
                                ))}
                            </select>
                        </label>
                    </div>
                )}

                {error && <div className="admin-message admin-message--error" role="alert">{error}</div>}
                {notice && <div className="admin-message admin-message--success" role="status">{notice}</div>}

                {loading ? (
                    <Loader label="Loading admin data…" />
                ) : listEmpty ? (
                    <EmptyState
                        title={
                            tab === 'events'
                                ? 'No pending events'
                                : tab === 'organizers'
                                  ? 'No pending organizers'
                                  : 'No users found'
                        }
                        message={
                            tab === 'events'
                                ? 'New event submissions will appear here.'
                                : tab === 'organizers'
                                  ? 'There are no organizer accounts awaiting approval.'
                                  : 'Try changing the role or status filters.'
                        }
                    />
                ) : tab === 'events' ? (
                    <section className="admin-card-grid" aria-label="Pending events">
                        {events.map((item) => {
                            const event = getEventDetails(item);
                            return (
                                <article className="admin-card" key={event.id}>
                                    <div className="admin-card-topline">
                                        <span className="admin-status">Pending review</span>
                                        <span className="admin-record-id">Event #{event.id}</span>
                                    </div>
                                    <h2>{event.title || 'Untitled event'}</h2>
                                    <p className="admin-card-description">
                                        {event.description || 'No description provided.'}
                                    </p>
                                    <dl className="admin-event-details">
                                        <div><dt>Venue</dt><dd>{event.venue || 'Not provided'}</dd></div>
                                        <div><dt>Category</dt><dd>{event.category?.name || 'Uncategorized'}</dd></div>
                                        <div><dt>Starts</dt><dd>{formatDate(event.date)}</dd></div>
                                        <div><dt>Organizer ID</dt><dd>{event.organizerId ?? '—'}</dd></div>
                                    </dl>
                                    {rejectingEvent === event.id ? (
                                        <div className="admin-reject-form">
                                            <label htmlFor={`reject-reason-${event.id}`}>
                                                Rejection reason
                                            </label>
                                            <textarea
                                                id={`reject-reason-${event.id}`}
                                                value={rejectReason}
                                                maxLength="255"
                                                onChange={(inputEvent) =>
                                                    setRejectReason(inputEvent.target.value)
                                                }
                                                placeholder="Explain what needs to be changed"
                                                rows="3"
                                            />
                                            <div className="admin-card-actions">
                                                <button
                                                    className="admin-button admin-button--danger"
                                                    disabled={busyId === event.id}
                                                    onClick={() => handleEventRejection(event)}
                                                >
                                                    {busyId === event.id ? 'Saving…' : 'Confirm rejection'}
                                                </button>
                                                <button
                                                    className="admin-button admin-button--quiet"
                                                    onClick={() => {
                                                        setRejectingEvent(null);
                                                        setRejectReason('');
                                                    }}
                                                >
                                                    Cancel
                                                </button>
                                            </div>
                                        </div>
                                    ) : (
                                        <div className="admin-card-actions">
                                            <button
                                                className="admin-button admin-button--primary"
                                                disabled={busyId === event.id}
                                                onClick={() => handleEventApproval(event.id)}
                                            >
                                                {busyId === event.id ? 'Saving…' : 'Approve event'}
                                            </button>
                                            <button
                                                className="admin-button admin-button--danger-outline"
                                                disabled={busyId === event.id}
                                                onClick={() => {
                                                    setError('');
                                                    setRejectReason('');
                                                    setRejectingEvent(event.id);
                                                }}
                                            >
                                                Reject
                                            </button>
                                        </div>
                                    )}
                                </article>
                            );
                        })}
                    </section>
                ) : tab === 'organizers' ? (
                    <section className="admin-table-wrap" aria-label="Pending organizers">
                        <table className="admin-table">
                            <thead>
                                <tr><th>Organizer</th><th>Email</th><th>Phone</th><th>Status</th><th>Actions</th></tr>
                            </thead>
                            <tbody>
                                {organizers.map((organizer) => (
                                    <tr key={organizer.id}>
                                        <td><strong>{organizer.name}</strong><small>Account #{organizer.id}</small></td>
                                        <td>{organizer.email}</td>
                                        <td>{organizer.phone || '—'}</td>
                                        <td><span className="admin-user-status admin-user-status--pending">PENDING</span></td>
                                        <td>
                                            <div className="admin-table-actions">
                                                <button
                                                    className="admin-button admin-button--primary"
                                                    disabled={busyId === organizer.id}
                                                    onClick={() => handleOrganizerAction(organizer, 'approve')}
                                                >
                                                    Approve
                                                </button>
                                                <button
                                                    className="admin-button admin-button--danger-outline"
                                                    disabled={busyId === organizer.id}
                                                    onClick={() => handleOrganizerAction(organizer, 'reject')}
                                                >
                                                    Reject
                                                </button>
                                            </div>
                                        </td>
                                    </tr>
                                ))}
                            </tbody>
                        </table>
                    </section>
                ) : (
                    <section className="admin-table-wrap" aria-label="Users">
                        <table className="admin-table">
                            <thead>
                                <tr><th>User</th><th>Email</th><th>Phone</th><th>Role</th><th>Status</th><th>Actions</th></tr>
                            </thead>
                            <tbody>
                                {users.map((user) => {
                                    const editing = editingUserId === user.id;
                                    return (
                                        <tr key={user.id}>
                                            <td><strong>{user.name}</strong><small>Account #{user.id}</small></td>
                                            <td>{user.email}</td>
                                            <td>{user.phone || '—'}</td>
                                            <td>
                                                {editing ? (
                                                    <select
                                                        aria-label={`Role for ${user.name}`}
                                                        value={editRole}
                                                        onChange={(event) => setEditRole(event.target.value)}
                                                    >
                                                        {ROLES.map((role) => <option key={role} value={role}>{role}</option>)}
                                                    </select>
                                                ) : <span className="admin-role-pill">{user.role}</span>}
                                            </td>
                                            <td>
                                                {editing ? (
                                                    <select
                                                        aria-label={`Status for ${user.name}`}
                                                        value={editStatus}
                                                        onChange={(event) => setEditStatus(event.target.value)}
                                                    >
                                                        {STATUSES.map((status) => <option key={status} value={status}>{status}</option>)}
                                                    </select>
                                                ) : <span className={`admin-user-status admin-user-status--${user.status?.toLowerCase()}`}>{user.status}</span>}
                                            </td>
                                            <td>
                                                {editing ? (
                                                    <div className="admin-table-actions">
                                                        <button
                                                            className="admin-button admin-button--primary"
                                                            disabled={busyId === user.id}
                                                            onClick={() => saveUser(user)}
                                                        >
                                                            {busyId === user.id ? 'Saving…' : 'Save'}
                                                        </button>
                                                        <button
                                                            className="admin-button admin-button--quiet"
                                                            onClick={() => setEditingUserId(null)}
                                                        >
                                                            Cancel
                                                        </button>
                                                    </div>
                                                ) : (
                                                    <button
                                                        className="admin-button admin-button--quiet"
                                                        onClick={() => startEditingUser(user)}
                                                    >
                                                        Edit
                                                    </button>
                                                )}
                                            </td>
                                        </tr>
                                    );
                                })}
                            </tbody>
                        </table>
                    </section>
                )}

                {!loading && totalPages > 1 && (
                    <nav className="admin-pagination" aria-label="List pages">
                        <button
                            className="admin-button admin-button--quiet"
                            disabled={page === 0}
                            onClick={() => setPage((current) => current - 1)}
                        >
                            Previous
                        </button>
                        <span>Page {page + 1} of {totalPages}</span>
                        <button
                            className="admin-button admin-button--quiet"
                            disabled={page + 1 >= totalPages}
                            onClick={() => setPage((current) => current + 1)}
                        >
                            Next
                        </button>
                    </nav>
                )}
            </main>
        </div>
    );
}
