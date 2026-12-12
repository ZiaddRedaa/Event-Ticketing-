import { useEffect, useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import { getErrorMessage } from '../../api/axiosClient.js';
import EventImage from '../../components/EventImage.jsx';
import Loader from '../../components/Loader.jsx';
import { getCategories, getMyEvent, saveMyEvent } from '../../services/eventService.js';
import OrganizerWorkspace from './OrganizerWorkspace.jsx';

export default function OrganizerEventForm() {
    const { id } = useParams();
    return <EventForm key={id ?? 'new'} id={id} />;
}

function EventForm({ id }) {
    const navigate = useNavigate();
    const [data, setData] = useState(null);
    const [loadError, setLoadError] = useState('');
    const [submitError, setSubmitError] = useState('');
    const [saving, setSaving] = useState(false);
    const [preview, setPreview] = useState('');

    useEffect(() => {
        const controller = new AbortController();
        Promise.all([getCategories(), id ? getMyEvent(id, controller.signal) : null])
            .then(([categories, event]) => {
                if (!controller.signal.aborted) setData({ categories, event });
            })
            .catch((error) => {
                if (!controller.signal.aborted) setLoadError(getErrorMessage(error, 'Could not load the event form.'));
            });
        return () => controller.abort();
    }, [id]);

    useEffect(() => () => {
        if (preview) URL.revokeObjectURL(preview);
    }, [preview]);

    async function submit(e) {
        e.preventDefault();
        setSubmitError('');
        const fields = new FormData(e.currentTarget);
        const categoryName = fields.get('categoryName').trim();
        if (!categoryName) {
            setSubmitError('Enter a category name.');
            return;
        }

        const category = data.categories.find((item) => item.name === categoryName);
        const event = {
            title: fields.get('title').trim(),
            description: fields.get('description').trim(),
            venue: fields.get('venue').trim(),
            ...(category ? { categoryId: category.id } : { categoryName }),
            date: fields.get('date'),
            endDate: fields.get('endDate'),
        };
        const file = fields.get('image');
        const image = file?.name ? file : null;

        if (new Date(event.date).getTime() <= Date.now() || event.endDate <= event.date) {
            setSubmitError('Choose a future start time and an end time after it.');
            return;
        }
        setSaving(true);
        try {
            await saveMyEvent(id, event, image);
            navigate('/organizer/events', { replace: true });
        } catch (error) {
            setSubmitError(getErrorMessage(error, 'Could not save the event. Check the event details and try again.'));
        } finally {
            setSaving(false);
        }
    }

    const event = data?.event;
    const editable = !event || ['PENDING', 'REJECTED'].includes(event.status);

    return (
        <OrganizerWorkspace title={event ? event.title : id ? 'Event details' : 'Create event'}>
            {loadError && <p className="oe-work-error" role="alert">{loadError}</p>}
            {!data && !loadError && <Loader />}
            {data && !editable && (
                <section className="oe-work-panel oe-event-summary">
                    <EventImage event={event} organizer className="oe-work-preview" />
                    <p>{event.description}</p>
                    <p>{event.venue} · {event.category.name}</p>
                    <p>{new Date(event.date).toLocaleString()} – {new Date(event.endDate).toLocaleString()}</p>
                    <Link className="oe-action" to={`/organizer/events/${id}/bookings`}>View bookings</Link>
                </section>
            )}
            {data && editable && (
                <form className="oe-work-panel oe-work-form" onSubmit={submit}>
                    <fieldset disabled={saving}>
                        <label>Event title<input name="title" required maxLength={100} defaultValue={event?.title} /></label>
                        <label>Description<textarea name="description" required maxLength={255} rows={4} defaultValue={event?.description} /></label>
                        <div className="oe-field-row">
                            <label>Category
                                <input name="categoryName" list="event-categories" required maxLength={100}
                                    defaultValue={event?.category.name} />
                                <datalist id="event-categories">
                                    {data.categories.map((category) => <option key={category.id} value={category.name} />)}
                                </datalist>
                                <small>Choose an existing category or type a new name.</small>
                            </label>
                            <label>Venue<input name="venue" required maxLength={100} defaultValue={event?.venue} /></label>
                        </div>
                        <div className="oe-field-row">
                            <label>Starts at<input type="datetime-local" name="date" required defaultValue={event?.date.slice(0, 16)} /></label>
                            <label>Ends at<input type="datetime-local" name="endDate" required defaultValue={event?.endDate?.slice(0, 16)} /></label>
                        </div>
                        <label>{event?.imagePath ? 'Replace event image' : 'Event image (optional)'}
                            <input name="image" type="file"
                                onChange={(e) => setPreview(e.target.files[0] ? URL.createObjectURL(e.target.files[0]) : '')} />
                        </label>
                        {preview ? <img className="oe-work-preview" src={preview} alt="Selected event image" />
                            : event && <EventImage event={event} organizer className="oe-work-preview" />}
                        {submitError && <p className="oe-work-error" role="alert">{submitError}</p>}
                        <div className="oe-work-actions">
                            <button className="oe-primary-btn">{saving ? 'Submitting…' : 'Submit for review'}</button>
                            <Link className="oe-action" to="/organizer/events">Cancel</Link>
                        </div>
                    </fieldset>
                </form>
            )}
        </OrganizerWorkspace>
    );
}
