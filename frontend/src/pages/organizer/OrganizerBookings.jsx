import { useEffect, useState } from 'react';
import { useParams } from 'react-router-dom';
import { getErrorMessage } from '../../api/axiosClient.js';
import Loader from '../../components/Loader.jsx';
import { getEventBookings } from '../../services/bookingService.js';
import { getMyEvent } from '../../services/eventService.js';
import { formatDateTime } from '../../utils/format.js';
import OrganizerWorkspace from './OrganizerWorkspace.jsx';

export default function OrganizerBookings() {
    const { id } = useParams();
    return <EventBookings key={id} id={id} />;
}

function EventBookings({ id }) {
    const [result, setResult] = useState(null);
    const [error, setError] = useState('');
    const [page, setPage] = useState(0);

    useEffect(() => {
        const controller = new AbortController();
        Promise.all([getMyEvent(id, controller.signal), getEventBookings(id, page, controller.signal)])
            .then(([event, bookings]) => {
                if (!controller.signal.aborted) setResult({ event, bookings });
            })
            .catch((failure) => {
                if (!controller.signal.aborted) setError(getErrorMessage(failure, failure.message || 'Could not load bookings.'));
            });
        return () => controller.abort();
    }, [id, page]);

    function openPage(nextPage) {
        setResult(null);
        setError('');
        setPage(nextPage);
    }

    const bookings = result?.bookings;

    return (
        <OrganizerWorkspace title="Event bookings">
            {error && <p className="oe-work-error" role="alert">{error}</p>}
            {!result && !error && <Loader />}
            {result && (
                <section className="oe-work-panel">
                    <h2>{result.event.title}</h2>
                    <p>{bookings.totalElements} active {bookings.totalElements === 1 ? 'booking' : 'bookings'}</p>
                    {bookings.content.length === 0 ? <p>No active bookings for this event yet.</p> : (
                        <div className="oe-table-scroll">
                            <table className="oe-booking-table">
                                <thead><tr><th scope="col">Booking</th><th scope="col">Customer</th><th scope="col">Tickets</th><th scope="col">Booked at</th></tr></thead>
                                <tbody>
                                    {bookings.content.map((booking) => (
                                        <tr key={booking.bookingId}>
                                            <td>#{booking.bookingId}</td>
                                            <td>{booking.customerName || `Customer #${booking.customerId}`}</td>
                                            <td>{booking.tickets.map((ticket) => <div key={ticket.ticketTypeId}>{ticket.ticketTypeName} × {ticket.quantity}</div>)}</td>
                                            <td>{formatDateTime(booking.bookedAt)}</td>
                                        </tr>
                                    ))}
                                </tbody>
                            </table>
                        </div>
                    )}
                    {bookings.totalPages > 1 && (
                        <div className="oe-work-actions" aria-label="Booking pages">
                            <button className="oe-action" disabled={page === 0} onClick={() => openPage(page - 1)}>Previous</button>
                            <span>Page {page + 1} of {bookings.totalPages}</span>
                            <button className="oe-action" disabled={page + 1 >= bookings.totalPages} onClick={() => openPage(page + 1)}>Next</button>
                        </div>
                    )}
                </section>
            )}
        </OrganizerWorkspace>
    );
}
