import { useEffect, useState } from 'react';
import { useParams } from 'react-router-dom';
import { getErrorMessage } from '../../api/axiosClient.js';
import Loader from '../../components/Loader.jsx';
import { getEventTicketTypes } from '../../services/eventDetailsService.js';
import { createEventTicketType, getMyEvent } from '../../services/eventService.js';
import OrganizerWorkspace from './OrganizerWorkspace.jsx';

export default function OrganizerTickets() {
    const { id } = useParams();
    return <TicketSetup key={id} id={id} />;
}

function TicketSetup({ id }) {
    const [event, setEvent] = useState(null);
    const [tickets, setTickets] = useState([]);
    const [loadError, setLoadError] = useState('');
    const [submitError, setSubmitError] = useState('');
    const [saving, setSaving] = useState(false);

    useEffect(() => {
        const controller = new AbortController();

        async function load() {
            try {
                const ownedEvent = await getMyEvent(id, controller.signal);
                const publishedTickets = ownedEvent.status === 'ACTIVE' ? await getEventTicketTypes(id) : [];
                if (controller.signal.aborted) return;
                setEvent(ownedEvent);
                setTickets(publishedTickets);
            } catch (error) {
                if (!controller.signal.aborted) setLoadError(getErrorMessage(error, 'Could not load ticket types.'));
            }
        }

        load();
        return () => controller.abort();
    }, [id]);

    async function submit(e) {
        e.preventDefault();
        const form = e.currentTarget;
        const data = new FormData(form);
        setSubmitError('');
        setSaving(true);

        try {
            const ticket = await createEventTicketType(id, {
                name: data.get('name').trim(),
                price: data.get('price'),
                totalQuantity: Number(data.get('totalQuantity')),
                saleStart: data.get('saleStart') || null,
            });
            setTickets((current) => [...current, ticket]);
            form.reset();
        } catch (error) {
            setSubmitError(getErrorMessage(error, 'Could not add the ticket type. Check the details and try again.'));
        } finally {
            setSaving(false);
        }
    }

    return (
        <OrganizerWorkspace title="Ticket types">
            {loadError && <p className="oe-work-error" role="alert">{loadError}</p>}
            {!event && !loadError && <Loader />}
            {event && (
                <section className="oe-work-panel">
                    <h2>{event.title}</h2>
                    {event.status === 'PENDING' && <p>The full ticket list is available after the event is published.</p>}
                    {event.status === 'ACTIVE' && !tickets.length && <p>No ticket types yet.</p>}
                    {tickets.length > 0 && <ul className="oe-ticket-list">{tickets.map((ticket) => (
                        <li key={ticket.id}><strong>{ticket.name}</strong><span>{ticket.price} · {ticket.totalQuantity} tickets</span></li>
                    ))}</ul>}
                    {['PENDING', 'ACTIVE'].includes(event.status) && (
                        <form className="oe-work-form" onSubmit={submit}>
                            <fieldset disabled={saving}>
                                <label>Ticket name<input name="name" required maxLength={100} /></label>
                                <div className="oe-field-row">
                                    <label>Price<input name="price" type="number" required min="0" step="0.01" /></label>
                                    <label>Quantity<input name="totalQuantity" type="number" required min="1" max="2147483647" /></label>
                                </div>
                                <label>Sale starts at (optional)<input name="saleStart" type="datetime-local" /></label>
                                {submitError && <p className="oe-work-error" role="alert">{submitError}</p>}
                                <div className="oe-work-actions"><button className="oe-primary-btn">{saving ? 'Adding…' : 'Add ticket type'}</button></div>
                            </fieldset>
                        </form>
                    )}
                </section>
            )}
        </OrganizerWorkspace>
    );
}
