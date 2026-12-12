
import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';

import { getCurrentUser, logoutUser } from '../services/authService.js';

import './Navbar.css';

export default function Navbar() {
    const navigate = useNavigate();

    const [user, setUser] = useState(() => getCurrentUser());

    function handleLogout() {
        logoutUser();
        setUser(null);
        navigate('/');
    }

    const userName = user
        ? user.name || user.fullName || user.firstName || user.email
        : '';

    return (
        <header className="et-navbar">

            <Link to="/" className="et-logo">
                <span className="et-logo-icon">✦</span>
                <span>
                    Event<span>Ticket</span>
                </span>
            </Link>

            <nav className="et-nav-links">
                <Link to="/">Home</Link>

                <a href="/#events-section">Events</a>

                {user?.role === 'ADMIN' && (
                    <Link to="/admin">Admin</Link>
                )}

                {user?.role === 'ORGANIZER' && (
                    <Link to="/organizer/events">My Events</Link>
                )}

                {user && (
                    <Link to="/bookings">My Bookings</Link>

                )}
            </nav>

            <div className="et-nav-actions">

                {!user ? (
                    <>
                        <Link to="/login" className="et-login-btn">
                            Login
                        </Link>

                        <Link to="/register" className="et-signup-btn">
                            Sign Up
                        </Link>
                    </>
                ) : (
                    <>
                        <span className="et-greeting">
                            <span className="et-user-icon">👤</span>
                            Hello, {userName}!
                        </span>

                        <button
                            className="et-logout-btn"
                            onClick={handleLogout}
                        >
                            Logout
                        </button>
                    </>
                )}

            </div>

        </header>
    );
}
