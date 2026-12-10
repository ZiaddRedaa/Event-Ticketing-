
import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import Navbar from '../components/Navbar.jsx';
import { getCategories, getEvents } from '../services/eventService.js';
import { getErrorMessage } from '../api/axiosClient.js';

import Loader from '../components/Loader.jsx';
import EmptyState from '../components/EmptyState.jsx';

import heroImage from '../assets/event-hero.jpg';
import './EventCatalog.css';

export default function EventCatalog() {
    const [categories, setCategories] = useState([]);
    const [events, setEvents] = useState([]);

    const [search, setSearch] = useState('');
    const [title, setTitle] = useState('');
    const [categoryId, setCategoryId] = useState('');
    const [date, setDate] = useState('');

    const [page, setPage] = useState(0);
    const [totalPages, setTotalPages] = useState(0);

    const [loading, setLoading] = useState(true);
    const [error, setError] = useState('');
    const [reload, setReload] = useState(0);


    useEffect(() => {
        async function loadCategories() {
            try {
                const data = await getCategories();
                setCategories(Array.isArray(data) ? data : []);
            } catch (error) {
                console.log('Could not load categories:', error);
            }
        }

        loadCategories();
    }, []);

    // Load events
    useEffect(() => {
        async function loadEvents() {
            setLoading(true);
            setError('');

            try {
                const data = await getEvents(
                    title,
                    categoryId,
                    date,
                    page
                );

                setEvents(data.content || []);
                setTotalPages(data.totalPages || 0);
            } catch (error) {
                setEvents([]);
                setTotalPages(0);

                if (!error.response) {
                    setError(
                        'Cannot connect to the server. Please try again later.'
                    );
                } else {
                    setError(
                        getErrorMessage(
                            error,
                            'Something went wrong. Please try again.'
                        )
                    );
                }
            } finally {
                setLoading(false);
            }
        }

        loadEvents();
    }, [title, categoryId, date, page, reload]);


    function handleSearch(e) {
        e.preventDefault();
        setTitle(search.trim());
        setPage(0);
    }


    function clearFilters() {
        setSearch('');
        setTitle('');
        setCategoryId('');
        setDate('');
        setPage(0);
    }


    function tryAgain() {
        setReload((previous) => previous + 1);
    }

    function formatDate(value) {
        if (!value) return 'Date not available';

        const eventDate = new Date(value);

        if (isNaN(eventDate.getTime())) return value;

        return eventDate.toLocaleDateString('en-US', {
            month: 'short',
            day: 'numeric',
            year: 'numeric',
        });
    }


    function formatTime(value) {
        if (!value) return '';

        const eventDate = new Date(value);

        if (isNaN(eventDate.getTime())) return '';

        return eventDate.toLocaleTimeString('en-US', {
            hour: 'numeric',
            minute: '2-digit',
        });
    }

    const hasFilters = title || categoryId || date;

    return (
        <div className="catalog-page">

            <Navbar />


            <section className="hero-section">
                <div className="hero-banner">
                    <img
                        src={heroImage}
                        alt="Live music concert"
                        className="hero-image"
                    />
                </div>
            </section>



            <main className="events-container" id="events-section">

                <div className="events-heading">

                    <div className="section-title">
                        <p>FIND YOUR NEXT EXPERIENCE</p>

                        <h2>Upcoming Events</h2>

                        <span>
                            Explore events and find something you love.
                        </span>
                    </div>



                    <form
                        className="search-form"
                        onSubmit={handleSearch}
                    >

                        <div className="search-box">
                            <span>⌕</span>

                            <input
                                type="search"
                                placeholder="Search events..."
                                value={search}
                                onChange={(e) => setSearch(e.target.value)}
                            />
                        </div>

                        <div className="filter-box">
                            <select
                                value={categoryId}
                                onChange={(e) => {
                                    setCategoryId(e.target.value);
                                    setPage(0);
                                }}
                            >
                                <option value="">All Categories</option>

                                {categories.map((category) => (
                                    <option
                                        key={category.id}
                                        value={category.id}
                                    >
                                        {category.name}
                                    </option>
                                ))}
                            </select>
                        </div>

                        <div className="filter-box date-filter">
                            <input
                                type="date"
                                value={date}
                                onChange={(e) => {
                                    setDate(e.target.value);
                                    setPage(0);
                                }}
                            />
                        </div>

                        <button
                            type="submit"
                            className="search-button"
                        >
                            Search
                        </button>

                    </form>

                </div>


                {hasFilters && (
                    <button
                        className="clear-button"
                        onClick={clearFilters}
                    >
                        Clear filters ×
                    </button>
                )}


                {loading && (
                    <Loader label="Loading events..." />
                )}


                {!loading && error && (
                    <div className="error-box">

                        <div className="error-icon">!</div>

                        <h2>Oops! Something went wrong</h2>

                        <p>{error}</p>

                        <button onClick={tryAgain}>
                            Try Again
                        </button>

                    </div>
                )}


                {!loading && !error && events.length === 0 && (
                    <EmptyState
                        title="No events found"
                        message={
                            hasFilters
                                ? 'Try changing your search or filters.'
                                : 'There are no published events right now. Check back soon!'
                        }
                        action={
                            hasFilters && (
                                <button
                                    className="clear-button"
                                    onClick={clearFilters}
                                >
                                    Clear filters
                                </button>
                            )
                        }
                    />
                )}


                {!loading && !error && events.length > 0 && (
                    <>

                        <div className="events-grid">

                            {events.map((event, index) => (
                                <article
                                    className="event-card"
                                    key={event.id}
                                >

                                    <div className={`event-image image-${index % 3}`}>

                                        <span className="category-label">
                                            {event.category?.name || 'Event'}
                                        </span>

                                        <span className="image-symbol">
                                            {['♫', '✦', '✧'][index % 3]}
                                        </span>

                                    </div>

                                    <div className="event-content">

                                        <h3>{event.title}</h3>

                                        {event.description && (
                                            <p className="event-description">
                                                {event.description}
                                            </p>
                                        )}

                                        <p className="event-info">
                                            <span>◷</span>

                                            {formatDate(event.date)}

                                            {formatTime(event.date) &&
                                                ` • ${formatTime(event.date)}`}
                                        </p>

                                        <p className="event-info">
                                            <span>⌖</span>

                                            {event.venue || 'Venue to be announced'}
                                        </p>

                                        <div className="card-footer">

                                            <span>EVENT TICKET</span>

                                            <Link
                                                to={`/events/${event.id}`}
                                                className="details-button"
                                            >
                                                View Details →
                                            </Link>

                                        </div>

                                    </div>

                                </article>
                            ))}

                        </div>

                        {/* Pagination */}
                        {totalPages > 1 && (
                            <div className="pagination">

                                <button
                                    disabled={page === 0}
                                    onClick={() => setPage(page - 1)}
                                >
                                    ‹
                                </button>

                                <span>
                                    Page {page + 1} of {totalPages}
                                </span>

                                <button
                                    disabled={page + 1 >= totalPages}
                                    onClick={() => setPage(page + 1)}
                                >
                                    ›
                                </button>

                            </div>
                        )}

                    </>
                )}

            </main>



            <footer className="footer">
                © {new Date().getFullYear()} EventTicket.
                All rights reserved.
            </footer>

        </div>
    );
}
