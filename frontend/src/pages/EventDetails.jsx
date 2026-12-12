

import { useEffect, useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import EventImage from '../components/EventImage.jsx';

import {
    getEventById,
    getEventBookingStatus,
    getEventTicketTypes,
    getAccessToken,
    createBooking,
} from '../services/eventDetailsService';

import './EventDetails.css';

function formatDate(dateValue) {
    if (!dateValue) return 'Date not available';

    const date = new Date(dateValue);

    if (Number.isNaN(date.getTime())) {
        return dateValue;
    }

    return date.toLocaleDateString('en-GB', {
        weekday: 'long',
        day: 'numeric',
        month: 'long',
        year: 'numeric',
    });
}

function formatTime(dateValue) {
    if (!dateValue) return '';

    const date = new Date(dateValue);

    if (Number.isNaN(date.getTime())) {
        return '';
    }

    return date.toLocaleTimeString('en-US', {
        hour: '2-digit',
        minute: '2-digit',
    });
}

function getErrorMessage(error) {
    if (error.status === 404) {
        return 'This event is not available. It may have been removed or is not published yet.';
    }

    if (error.status === 401) {
        return 'Please log in again before booking.';
    }

    if (error.status === 409) {
        return 'Sorry, this ticket is no longer available or booking is closed.';
    }

    return error.message || 'Something went wrong. Please try again.';
}

function EventDetails() {
    const { id } = useParams();
    const navigate = useNavigate();

    const [event, setEvent] = useState(null);
    const [ticketTypes, setTicketTypes] = useState([]);
    const [selectedTicket, setSelectedTicket] = useState('');
    const [loading, setLoading] = useState(true);
    const [booking, setBooking] = useState(false);
    const [alreadyBooked, setAlreadyBooked] = useState(false);
    const [error, setError] = useState('');
    const [bookingError, setBookingError] = useState('');

    useEffect(() => {
        let ignore = false;

        async function loadEventDetails() {
            setLoading(true);
            setError('');
            setBookingError('');

            try {
                const [eventData, ticketData, hasBooking] = await Promise.all([
                    getEventById(id),
                    getEventTicketTypes(id),
                    getAccessToken() ? getEventBookingStatus(id).catch(() => false) : false,
                ]);

                if (ignore) return;
                setEvent(eventData);
                const tickets = Array.isArray(ticketData) ? ticketData : [];
                setTicketTypes(tickets);
                const availableTicket = tickets.find((ticket) => ticket.availableQuantity > 0);
                setSelectedTicket(availableTicket ? String(availableTicket.id) : '');
                setAlreadyBooked(hasBooking === true);
            } catch (err) {
                if (!ignore) setError(getErrorMessage(err));
            } finally {
                if (!ignore) setLoading(false);
            }
        }

        if (id) {
            loadEventDetails();
        }

        return () => { ignore = true; };
    }, [id]);

    const selectedTicketDetails = ticketTypes.find(
        (ticket) => String(ticket.id) === selectedTicket
    );

    const eventHasStarted = event?.date
        ? new Date(event.date).getTime() <= Date.now()
        : false;

    async function handleBooking() {
        if (booking || alreadyBooked) return;

        if (!selectedTicket) {
            setBookingError('Please select a ticket first.');
            return;
        }

        if (!getAccessToken()) {
            navigate('/login', {
                state: { from: `/events/${id}` },
            });
            return;
        }

        setBooking(true);
        setBookingError('');

        try {
            await createBooking(id, selectedTicket);
            navigate('/bookings');
        } catch (err) {
            if (err.status === 401) {
                localStorage.removeItem('accessToken');
                localStorage.removeItem('token');
                sessionStorage.removeItem('accessToken');
                sessionStorage.removeItem('token');

                navigate('/login', {
                    state: { from: `/events/${id}` },
                });
                return;
            }

            if (err.type === 'urn:event-ticketing:booking:already-booked') {
                setAlreadyBooked(true);
                return;
            }

            setBookingError(getErrorMessage(err));

            if (err.status === 409) {
                try {
                    const updatedTickets = await getEventTicketTypes(id);
                    setTicketTypes(updatedTickets);
                } catch {


                }
            }
        } finally {
            setBooking(false);
        }
    }

    if (loading) {
        return (
            <div className="event-details-message">
                <div className="details-spinner"></div>
                <p>Loading event details...</p>
            </div>
        );
    }

    if (error || !event) {
        return (
            <div className="event-details-message">
                <h2>Event not available</h2>
                <p>{error || 'We could not find this event.'}</p>
                <Link to="/events" className="back-link">
                    Back to Events
                </Link>
            </div>
        );
    }

    return (
        <main className="event-details-page">
            <div className="details-container">
                <Link to="/events" className="back-link">
                    ← Back to Events
                </Link>

                <section className="event-details-hero">
                    <EventImage event={event} className="event-cover-image" />
                    <div className="event-hero-content">
                        <span className="event-category">
                            {event.category?.name || 'Event'}
                        </span>

                        <h1>{event.title}</h1>

                        <p className="event-hero-description">
                            {event.description || 'Join us and enjoy this event.'}
                        </p>
                    </div>
                </section>

                <div className="event-details-layout">
                    <section className="event-information">
                        <div className="details-section">
                            <h2>About this event</h2>
                            <p>
                                {event.description || 'No description available.'}
                            </p>
                        </div>

                        <div className="details-section">
                            <h2>Event Information</h2>

                            <div className="information-item">
                                <span className="information-icon">📅</span>
                                <div>
                                    <h3>Date</h3>
                                    <p>{formatDate(event.date)}</p>
                                </div>
                            </div>

                            <div className="information-item">
                                <span className="information-icon">🕒</span>
                                <div>
                                    <h3>Time</h3>
                                    <p>
                                        {formatTime(event.date)}
                                        {event.endDate
                                            ? ` - ${formatTime(event.endDate)}`
                                            : ''}
                                    </p>
                                </div>
                            </div>

                            <div className="information-item">
                                <span className="information-icon">📍</span>
                                <div>
                                    <h3>Location</h3>
                                    <p>{event.venue || 'Location not available'}</p>
                                </div>
                            </div>

                            <div className="information-item">
                                <span className="information-icon">🎟️</span>
                                <div>
                                    <h3>Category</h3>
                                    <p>{event.category?.name || 'General'}</p>
                                </div>
                            </div>
                        </div>
                    </section>

                    <aside className="ticket-card">
                        <h2>Get Your Ticket</h2>

                        {alreadyBooked ? (
                            <>
                                <p className="ticket-card-subtitle">
                                    You already have a booking for this event.
                                </p>
                                <Link to="/bookings" className="back-link">Go to My Bookings</Link>
                            </>
                        ) : ticketTypes.length === 0 ? (
                            <div className="no-tickets">
                                No tickets are available for this event yet.
                            </div>
                        ) : (
                            <>
                                <p className="ticket-card-subtitle">
                                    Choose your ticket type to continue.
                                </p>
                                <label htmlFor="ticketType">Ticket Type</label>

                                <select
                                    id="ticketType"
                                    value={selectedTicket}
                                    onChange={(e) => {
                                        setSelectedTicket(e.target.value);
                                        setBookingError('');
                                    }}
                                >
                                    <option value="">Choose a ticket</option>

                                    {ticketTypes.map((ticket) => (
                                        <option
                                            key={ticket.id}
                                            value={ticket.id}
                                            disabled={ticket.availableQuantity <= 0}
                                        >
                                            {ticket.name} - {ticket.price} EGP
                                            {ticket.availableQuantity <= 0
                                                ? ' (Sold out)'
                                                : ''}
                                        </option>
                                    ))}
                                </select>

                                {selectedTicketDetails && (
                                    <div className="ticket-summary">
                                        <div>
                                            <span>Ticket price</span>
                                            <strong>
                                                {selectedTicketDetails.price} EGP
                                            </strong>
                                        </div>

                                        <div>
                                            <span>Available tickets</span>
                                            <strong>
                                                {selectedTicketDetails.availableQuantity}
                                            </strong>
                                        </div>

                                        <div>
                                            <span>Quantity</span>
                                            <strong>1</strong>
                                        </div>

                                        <div className="ticket-total">
                                            <span>Total</span>
                                            <strong>
                                                {selectedTicketDetails.price} EGP
                                            </strong>
                                        </div>
                                    </div>
                                )}

                                {bookingError && (
                                    <p className="booking-error">
                                        {bookingError}
                                    </p>
                                )}

                                <button
                                    className="book-now-button"
                                    onClick={handleBooking}
                                    disabled={
                                        booking ||
                                        !selectedTicket ||
                                        !selectedTicketDetails ||
                                        selectedTicketDetails.availableQuantity <= 0 ||
                                        eventHasStarted
                                    }
                                >
                                    {booking ? 'Booking...' : 'Book Now'}
                                </button>

                                {eventHasStarted && (
                                    <p className="ticket-note">
                                        Booking is closed because this event has started.
                                    </p>
                                )}

                                <p className="ticket-note">
                                    You can review your booking after confirmation.
                                </p>
                            </>
                        )}
                    </aside>
                </div>
            </div>
        </main>
    );
}

export default EventDetails;
