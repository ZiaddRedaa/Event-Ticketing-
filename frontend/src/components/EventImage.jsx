import { useEffect, useState } from 'react';
import { getMyEventImage } from '../services/eventService.js';
import './EventImage.css';

function EventCover({ src, className }) {
    const [failed, setFailed] = useState(false);

    return !failed && <img src={src} className={className} alt="" onError={() => setFailed(true)} />;
}

function OrganizerCover({ id, className }) {
    const [src, setSrc] = useState('');

    useEffect(() => {
        const controller = new AbortController();
        let objectUrl;

        getMyEventImage(id, controller.signal).then((blob) => {
            if (controller.signal.aborted) return;
            objectUrl = URL.createObjectURL(blob);
            setSrc(objectUrl);
        }).catch(() => {
            // The event card still shows its category and fallback artwork.
        });

        return () => {
            controller.abort();
            if (objectUrl) URL.revokeObjectURL(objectUrl);
        };
    }, [id]);

    return src && <EventCover src={src} className={className} />;
}

export default function EventImage({ event, organizer = false, className }) {
    if (!event.imagePath) return null;

    return organizer
        ? <OrganizerCover key={event.imagePath} id={event.id} className={className} />
        : <EventCover key={event.imagePath} src={`/api/events/${event.id}/image`} className={className} />;
}
