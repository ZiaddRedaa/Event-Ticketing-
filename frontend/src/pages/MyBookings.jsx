
import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';

import { getMyBookings, cancelBooking } from '../services/bookingService';
import './MyBookings.css';

const PAGE_SIZE = 9;

function formatDate(date) {
    if (!date) return 'Not available';

    return new Date(date).toLocaleString('en-GB', {
        day: '2-digit',
        month: 'short',
        year: 'numeric',
        hour: '2-digit',
        minute: '2-digit',
    });
}

function MyBookings() {
    const [bookings, setBookings] = useState([]);
    const [page, setPage] = useState(0);
    const [totalPages, setTotalPages] = useState(0);

    const [filter, setFilter] = useState('ALL');
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState('');
    const [cancellingId, setCancellingId] = useState(null);

    async function loadBookings(currentPage = page) {
        try {
            setLoading(true);
            setError('');

            const data = await getMyBookings(currentPage, PAGE_SIZE);

            setBookings(data?.content || []);
            setPage(data?.page ?? currentPage);
            setTotalPages(data?.totalPages || 0);
        } catch (err) {
            if (err.status === 401) {
                setError('Your session has expired. Please log in again.');
            } else if (err.status === 403) {
                setError('You do not have permission to view these bookings.');
            } else {
                setError('Could not load your bookings. Please try again.');
            }
        } finally {
            setLoading(false);
        }
    }

    useEffect(() => {
        loadBookings(0);
    }, []);

    async function handleCancel(bookingId) {
        const confirmed = window.confirm(
            'Are you sure you want to cancel this booking?'
        );


        if (!confirmed) return;

        try {
            setCancellingId(bookingId);

            const updatedBooking = await cancelBooking(bookingId);

            setBookings((currentBookings) =>
                currentBookings.map((booking) =>
                    booking.bookingId === bookingId
                        ? updatedBooking
                        : booking
                )
            );
        } catch (err) {
            if (err.status === 409) {
                alert('This booking cannot be cancelled because the event has started.');
            } else {
                alert('Could not cancel this booking. Please try again.');
            }

            loadBookings(page);
        } finally {
            setCancellingId(null);
        }
    }

    const filteredBookings = bookings.filter((booking) => {
        if (filter === 'ALL') return true;

        if (filter === 'CANCELLED') {
            return booking.cancelledAt !== null;
        }

        return !booking.cancelledAt;
    });

    return (
        <div className="my-bookings-page">

            <header className="bookings-header">
                <div className="bookings-header-content">
                    <span className="bookings-eyebrow">YOUR EVENT JOURNEY</span>

                    <h1>My Bookings</h1>

                    <p>
                        Keep track of your reservations and get ready
                        for your next experience.
                    </p>
                </div>
            </header>

            <main className="bookings-container">

                <div className="bookings-top">
                    <div>
                        <h2>Your Reservations</h2>
                        <p>All your event bookings in one place.</p>
                    </div>

                    <Link to="/events" className="browse-events-btn">
                        Explore Events
                    </Link>
                </div>

                <div className="booking-filters">
                    <button
                        className={filter === 'ALL' ? 'active' : ''}
                        onClick={() => setFilter('ALL')}
                    >
                        All Bookings
                    </button>

                    <button
                        className={filter === 'CONFIRMED' ? 'active' : ''}
                        onClick={() => setFilter('CONFIRMED')}
                    >
                        Confirmed
                    </button>

                    <button
                        className={filter === 'CANCELLED' ? 'active' : ''}
                        onClick={() => setFilter('CANCELLED')}
                    >
                        Cancelled
                    </button>
                </div>

                {loading ? (
                    <div className="bookings-message">
                        <div className="bookings-spinner"></div>
                        <p>Loading your bookings...</p>
                    </div>
                ) : error ? (
                    <div className="bookings-message error-message">
                        <h3>Something went wrong</h3>
                        <p>{error}</p>

                        <button onClick={() => loadBookings(page)}>
                            Try Again
                        </button>
                    </div>
                ) : filteredBookings.length === 0 ? (
                    <div className="bookings-empty">
                        <div className="empty-icon">🎟️</div>
                        <h3>
                            {filter === 'ALL'
                                ? 'No bookings yet'
                                : `No ${filter.toLowerCase()} bookings`}
                        </h3>

                        <p>
                            {filter === 'ALL'
                                ? 'You have not booked any events yet. Start exploring!'
                                : 'There are no bookings in this category.'}
                        </p>

                        {filter === 'ALL' && (
                            <Link to="/events" className="browse-events-btn">
                                Discover Events
                            </Link>
                        )}
                    </div>
                ) : (
                    <>
                        <div className="bookings-grid">
                            {filteredBookings.map((booking) => {
                                const isCancelled = Boolean(booking.cancelledAt);

                                return (
                                    <article
                                        className="booking-card"
                                        key={booking.bookingId}
                                    >
                                        <div className="booking-card-top">
                                            <div className="booking-icon">
                                                🎫
                                            </div>

                                            <span
                                                className={`booking-status ${
                                                    isCancelled
                                                        ? 'cancelled'
                                                        : 'confirmed'
                                                }`}
                                            >
                                                {isCancelled
                                                    ? 'Cancelled'
                                                    : 'Confirmed'}
                                            </span>
                                        </div>

                                        <div className="booking-card-info">
                                            <span className="booking-number">
                                                BOOKING #{booking.bookingId}
                                            </span>

                                            <h3>
                                                Event #{booking.eventId}
                                            </h3>

                                            <p className="ticket-type">
                                                {booking.ticketTypeName}
                                            </p>
                                        </div>

                                        <div className="booking-details">
                                            <div>
                                                <span>Quantity</span>
                                                <strong>
                                                    {booking.quantity}
                                                </strong>
                                            </div>

                                            <div>
                                                <span>Booked on</span>
                                                <strong>
                                                    {formatDate(booking.bookedAt)}
                                                </strong>
                                            </div>

                                            {isCancelled && (
                                                <div>
                                                    <span>Cancelled on</span>
                                                    <strong>
                                                        {formatDate(booking.cancelledAt)}
                                                    </strong>
                                                </div>
                                            )}
                                        </div>

                                        <div className="booking-card-actions">
                                            <Link
                                                to={`/bookings/${booking.bookingId}`}
                                                className="details-btn"
                                            >
                                                View Details
                                            </Link>

                                            {!isCancelled && (
                                                <button
                                                    className="cancel-btn"
                                                    onClick={() =>
                                                        handleCancel(booking.bookingId)
                                                    }
                                                    disabled={
                                                        cancellingId === booking.bookingId
                                                    }
                                                >
                                                    {cancellingId === booking.bookingId
                                                        ? 'Cancelling...'
                                                        : 'Cancel Booking'}
                                                </button>
                                            )}
                                        </div>
                                    </article>
                                );
                            })}
                        </div>

                        {totalPages > 1 && (
                            <div className="booking-pagination">
                                <button
                                    disabled={page === 0}
                                    onClick={() => loadBookings(page - 1)}
                                >
                                    Previous
                                </button>

                                <span>
                                    Page {page + 1} of {totalPages}
                                </span>

                                <button
                                    disabled={page >= totalPages - 1}
                                    onClick={() => loadBookings(page + 1)}
                                >
                                    Next
                                </button>
                            </div>
                        )}
                    </>
                )}
            </main>
        </div>
    );
}



export default MyBookings;
