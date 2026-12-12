import { useEffect, useMemo, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';

import Navbar from '../../components/Navbar.jsx';
import Loader from '../../components/Loader.jsx';
import EmptyState from '../../components/EmptyState.jsx';
import EventImage from '../../components/EventImage.jsx';

import { getAllMyEvents } from '../../services/eventService.js';
import { logoutUser } from '../../services/authService.js';
import { getErrorMessage } from '../../api/axiosClient.js';

import './MyEvents.css';

const PAGE_SIZE = 9;

// Label and colour for every status the backend can return.
const STATUS = {
    PENDING: { label: 'Pending review', tone: 'pending' },
    ACTIVE: { label: 'Published', tone: 'active' },
    REJECTED: { label: 'Rejected', tone: 'rejected' },
    SUSPENDED: { label: 'Suspended', tone: 'suspended' },
    CANCELLED: { label: 'Cancelled', tone: 'cancelled' },
    COMPLETED: { label: 'Completed', tone: 'completed' },
};

const STATUS_ORDER = [
    'PENDING',
    'ACTIVE',
    'REJECTED',
    'SUSPENDED',
    'CANCELLED',
    'COMPLETED',
];

// The backend only lets the organizer edit these two.
const EDITABLE = ['PENDING', 'REJECTED'];

// Ticket types can be created while the event is waiting or live.
const CAN_SETUP_TICKETS = ['PENDING', 'ACTIVE'];

// Bookings only exist once the event has been published.
const CAN_SEE_BOOKINGS = ['ACTIVE', 'SUSPENDED', 'CANCELLED', 'COMPLETED'];

function formatDay(value) {
    const date = new Date(value);

    if (!value || Number.isNaN(date.getTime())) {
        return 'Date not available';
    }

    return date.toLocaleDateString('en-US', {
        month: 'short',
        day: 'numeric',
        year: 'numeric',
    });
}

function formatTime(value) {
    const date = new Date(value);

    if (!value || Number.isNaN(date.getTime())) {
        return '';
    }

    return date.toLocaleTimeString('en-US', {
        hour: 'numeric',
        minute: '2-digit',
    });
}

// "Jul 10, 2027 • 7:00 PM – 10:00 PM" (or two dates when the event spans days)
function formatRange(start, end) {
    const startTime = formatTime(start);
    const endTime = formatTime(end);

    if (!end) {
        return `${formatDay(start)}${startTime ? ` • ${startTime}` : ''}`;
    }

    if (formatDay(start) === formatDay(end)) {
        return `${formatDay(start)} • ${startTime} – ${endTime}`;
    }

    return `${formatDay(start)} ${startTime} → ${formatDay(end)} ${endTime}`;
}

export default function MyEvents() {
    const navigate = useNavigate();

    const [items, setItems] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState(null);
    const [reload, setReload] = useState(0);

    const [statusFilter, setStatusFilter] = useState('ALL');
    const [search, setSearch] = useState('');
    const [sort, setSort] = useState('soonest');
    const [page, setPage] = useState(0);

    useEffect(() => {
        let cancelled = false;

        async function loadEvents() {
            setLoading(true);
            setError(null);

            try {
                const data = await getAllMyEvents();

                if (!cancelled) {
                    setItems(data);
                }
            } catch (err) {
                if (cancelled) return;

                setItems([]);

                const status = err.response?.status;

                // The session ended: ask the user to sign in again.
                if (status === 401) {
                    logoutUser();
                    navigate('/login', {
                        replace: true,
                        state: { from: '/organizer/events' },
                    });
                    return;
                }

                if (!err.response) {
                    setError({
                        title: 'Cannot reach the server',
                        message: 'Please check your connection and try again.',
                    });
                } else if (status === 403) {
                    setError({
                        title: 'Access denied',
                        message:
                            'Your account is not allowed to manage events. ' +
                            'Organizer accounts must be approved by an administrator first.',
                        retry: false,
                    });
                } else {
                    setError({
                        title: 'Something went wrong',
                        message: getErrorMessage(
                            err,
                            'We could not load your events.'
                        ),
                    });
                }
            } finally {
                if (!cancelled) {
                    setLoading(false);
                }
            }
        }

        loadEvents();

        return () => {
            cancelled = true;
        };
    }, [reload, navigate]);

    // How many events there are in each status (for the filter tabs).
    const counts = useMemo(() => {
        const result = { ALL: items.length };

        items.forEach((item) => {
            result[item.status] = (result[item.status] || 0) + 1;
        });

        return result;
    }, [items]);

    const visible = useMemo(() => {
        const term = search.trim().toLowerCase();

        const list = items.filter((item) => {
            if (statusFilter !== 'ALL' && item.status !== statusFilter) {
                return false;
            }

            if (!term) return true;

            return (
                item.event.title?.toLowerCase().includes(term) ||
                item.event.venue?.toLowerCase().includes(term)
            );
        });

        list.sort((a, b) => {
            const first = new Date(a.event.date).getTime();
            const second = new Date(b.event.date).getTime();

            return sort === 'soonest' ? first - second : second - first;
        });

        return list;
    }, [items, statusFilter, search, sort]);

    const totalPages = Math.ceil(visible.length / PAGE_SIZE);
    const currentPage = Math.min(page, Math.max(totalPages - 1, 0));
    const pageItems = visible.slice(
        currentPage * PAGE_SIZE,
        (currentPage + 1) * PAGE_SIZE
    );

    const hasFilters = statusFilter !== 'ALL' || search.trim() !== '';

    function clearFilters() {
        setStatusFilter('ALL');
        setSearch('');
        setPage(0);
    }

    const tabs = ['ALL', ...STATUS_ORDER.filter((status) => counts[status])];

    return (
        <div className="oe-page">
            <Navbar />

            <main className="oe-container">
                <header className="oe-header">
                    <div className="oe-title">
                        <p>ORGANIZER WORKSPACE</p>

                        <h1>My Events</h1>

                        <span>
                            Create events, follow the admin review and manage
                            tickets and bookings.
                        </span>
                    </div>

                    <Link to="/organizer/events/new" className="oe-primary-btn">
                        + New Event
                    </Link>
                </header>

                {loading && <Loader label="Loading your events..." />}

                {!loading && error && (
                    <div className="oe-error">
                        <div className="oe-error__icon">!</div>

                        <h2>{error.title}</h2>

                        <p>{error.message}</p>

                        {error.retry !== false && (
                            <button
                                type="button"
                                onClick={() => setReload((value) => value + 1)}
                            >
                                Try Again
                            </button>
                        )}
                    </div>
                )}

                {!loading && !error && items.length === 0 && (
                    <EmptyState
                        title="You have no events yet"
                        message="Create your first event. It will be sent to an administrator for review before it is published."
                        action={
                            <Link
                                to="/organizer/events/new"
                                className="oe-primary-btn"
                            >
                                + Create your first event
                            </Link>
                        }
                    />
                )}

                {!loading && !error && items.length > 0 && (
                    <>
                        <div className="oe-toolbar">
                            <div
                                className="oe-tabs"
                                role="group"
                                aria-label="Filter by status"
                            >
                                {tabs.map((tab) => (
                                    <button
                                        key={tab}
                                        type="button"
                                        className={
                                            statusFilter === tab
                                                ? 'oe-tab oe-tab--active'
                                                : 'oe-tab'
                                        }
                                        aria-pressed={statusFilter === tab}
                                        onClick={() => {
                                            setStatusFilter(tab);
                                            setPage(0);
                                        }}
                                    >
                                        {tab === 'ALL'
                                            ? 'All'
                                            : STATUS[tab].label}
                                        <span>{counts[tab] || 0}</span>
                                    </button>
                                ))}
                            </div>

                            <div className="oe-controls">
                                <div className="oe-search">
                                    <span>⌕</span>

                                    <input
                                        type="search"
                                        placeholder="Search by title or venue..."
                                        aria-label="Search events"
                                        value={search}
                                        onChange={(e) => {
                                            setSearch(e.target.value);
                                            setPage(0);
                                        }}
                                    />
                                </div>

                                <div className="oe-select">
                                    <select
                                        aria-label="Sort events"
                                        value={sort}
                                        onChange={(e) => {
                                            setSort(e.target.value);
                                            setPage(0);
                                        }}
                                    >
                                        <option value="soonest">
                                            Soonest first
                                        </option>
                                        <option value="latest">
                                            Latest first
                                        </option>
                                    </select>
                                </div>
                            </div>
                        </div>

                        {visible.length === 0 && (
                            <EmptyState
                                title="No events match"
                                message="Try another status or search term."
                                action={
                                    hasFilters && (
                                        <button
                                            type="button"
                                            className="oe-secondary-btn"
                                            onClick={clearFilters}
                                        >
                                            Clear filters
                                        </button>
                                    )
                                }
                            />
                        )}

                        {visible.length > 0 && (
                            <div className="oe-grid">
                                {pageItems.map((item, index) => {
                                    const { event, status } = item;
                                    const meta = STATUS[status] || {
                                        label: status,
                                        tone: 'completed',
                                    };

                                    const canEdit = EDITABLE.includes(status);

                                    return (
                                        <article
                                            className="oe-card"
                                            key={event.id}
                                        >
                                            <div
                                                className={`oe-card__banner oe-card__banner--${index % 3}`}
                                            >
                                                <EventImage event={event} organizer className="event-cover-image" />
                                                <span className="oe-card__category">
                                                    {event.category?.name ||
                                                        'Event'}
                                                </span>

                                                <span
                                                    className={`oe-badge oe-badge--${meta.tone}`}
                                                >
                                                    {meta.label}
                                                </span>

                                                <span className="oe-card__symbol">
                                                    {['♫', '✦', '✧'][index % 3]}
                                                </span>
                                            </div>

                                            <div className="oe-card__body">
                                                <h3>{event.title}</h3>

                                                <p className="oe-card__info">
                                                    <span>◷</span>
                                                    {formatRange(
                                                        event.date,
                                                        event.endDate
                                                    )}
                                                </p>

                                                <p className="oe-card__info">
                                                    <span>⌖</span>
                                                    {event.venue ||
                                                        'Venue to be announced'}
                                                </p>

                                                {status === 'PENDING' && (
                                                    <p className="oe-note oe-note--pending">
                                                        Waiting for an
                                                        administrator to review
                                                        this event.
                                                    </p>
                                                )}

                                                {status === 'REJECTED' && (
                                                    <div className="oe-note oe-note--rejected">
                                                        <strong>
                                                            Rejection reason
                                                        </strong>

                                                        <p>
                                                            {item.rejectionReason ||
                                                                'No reason was provided.'}
                                                        </p>
                                                    </div>
                                                )}

                                                <div className="oe-card__actions">
                                                    <Link
                                                        to={`/organizer/events/${event.id}`}
                                                        className={
                                                            status === 'REJECTED'
                                                                ? 'oe-action oe-action--primary'
                                                                : 'oe-action'
                                                        }
                                                    >
                                                        {status === 'REJECTED'
                                                            ? 'Edit & resubmit'
                                                            : canEdit
                                                              ? 'Edit'
                                                              : 'View'}
                                                    </Link>

                                                    {CAN_SETUP_TICKETS.includes(
                                                        status
                                                    ) && (
                                                        <Link
                                                            to={`/organizer/events/${event.id}/tickets`}
                                                            className="oe-action"
                                                        >
                                                            Tickets
                                                        </Link>
                                                    )}

                                                    {CAN_SEE_BOOKINGS.includes(
                                                        status
                                                    ) && (
                                                        <Link
                                                            to={`/organizer/events/${event.id}/bookings`}
                                                            className="oe-action"
                                                        >
                                                            Bookings
                                                        </Link>
                                                    )}
                                                </div>
                                            </div>
                                        </article>
                                    );
                                })}
                            </div>
                        )}

                        {totalPages > 1 && (
                            <div className="oe-pagination">
                                <button
                                    type="button"
                                    aria-label="Previous page"
                                    disabled={currentPage === 0}
                                    onClick={() => setPage(currentPage - 1)}
                                >
                                    ‹
                                </button>

                                <span>
                                    Page {currentPage + 1} of {totalPages}
                                </span>

                                <button
                                    type="button"
                                    aria-label="Next page"
                                    disabled={currentPage + 1 >= totalPages}
                                    onClick={() => setPage(currentPage + 1)}
                                >
                                    ›
                                </button>
                            </div>
                        )}
                    </>
                )}
            </main>

            <footer className="oe-footer">
                © {new Date().getFullYear()} EventTicket. All rights reserved.
            </footer>
        </div>
    );
}
