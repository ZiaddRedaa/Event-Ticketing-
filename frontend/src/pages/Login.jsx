

import { useState } from 'react';
import { Link, useLocation, useNavigate } from 'react-router-dom';
import { loginUser } from '../services/authService.js';
import './Auth.css';

export default function Login() {
    const navigate = useNavigate();
    const location = useLocation();

    const [email, setEmail] = useState('');
    const [password, setPassword] = useState('');
    const [showPassword, setShowPassword] = useState(false);
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState('');

    async function handleSubmit(e) {
        e.preventDefault();
        setError('');

        if (!email.trim() || !password) {
            setError('Please enter your email and password.');
            return;
        }

        try {
            setLoading(true);

            const user = await loginUser(email.trim(), password);
            const from = location.state?.from;
            const role = user.role?.toUpperCase();

            if (role === 'ADMIN') {
                const adminRoutes = ['/admin', '/admin/events', '/admin/organizers', '/admin/users'];
                navigate(adminRoutes.includes(from) ? from : '/admin', { replace: true });
            } else if (role === 'ORGANIZER') {
                const organizerPath = typeof from === 'string' && /^\/organizer\/events(?:\/(?:new|\d+(?:\/(?:bookings|tickets))?))?$/.test(from);
                navigate(organizerPath ? from : '/organizer/events', { replace: true });
            } else if (role === 'CLIENT' || role === 'CUSTOMER') {
                const eventPath = typeof from === 'string' && /^\/events\/[^/]+$/.test(from);
                navigate(eventPath ? from : '/events', { replace: true });
            } else {
                setError('Unknown user role.');
            }
        } catch (err) {
            setError(
                err.message || 'Login failed. Please check your details.'
            );
        } finally {
            setLoading(false);
        }
    }

    return (
        <div className="auth-page">

            <div className="auth-decoration">
                <div className="auth-decoration-content">
                    <Link to="/" className="auth-brand">
                        <span>✦</span> EventTicket
                    </Link>

                    <div className="auth-welcome">
                        <p className="auth-eyebrow">WELCOME BACK</p>

                        <h1>
                            Your next
                            <br />
                            experience
                            <br />
                            starts here.
                        </h1>

                        <p>
                            Discover amazing events, meet new people,
                            and create unforgettable memories.
                        </p>
                    </div>

                    <div className="auth-decoration-footer">
                        FIND YOUR NEXT EXPERIENCE
                    </div>
                </div>
            </div>

            <div className="auth-form-side">

                <Link to="/" className="auth-mobile-brand">
                    ✦ EventTicket
                </Link>

                <div className="auth-form-container">

                    <div className="auth-heading">
                        <p className="auth-eyebrow">SIGN IN</p>
                        <h2>Welcome back!</h2>
                        <p>
                            Enter your details to access your account.
                        </p>
                    </div>

                    <form onSubmit={handleSubmit} className="auth-form">

                        <div className="auth-field">
                            <label htmlFor="login-email">
                                Email Address
                            </label>

                            <input
                                id="login-email"
                                type="email"
                                placeholder="example@email.com"
                                value={email}
                                onChange={(e) => setEmail(e.target.value)}
                                autoComplete="email"
                                required
                            />
                        </div>

                        <div className="auth-field">
                            <label htmlFor="login-password">
                                Password
                            </label>

                            <div className="password-wrapper">
                                <input
                                    id="login-password"
                                    type={showPassword ? 'text' : 'password'}
                                    placeholder="Enter your password"
                                    value={password}
                                    onChange={(e) => setPassword(e.target.value)}
                                    autoComplete="current-password"
                                    required
                                />

                                <button
                                    type="button"
                                    className="show-password"
                                    onClick={() => setShowPassword(!showPassword)}
                                >
                                    {showPassword ? 'Hide' : 'Show'}
                                </button>
                            </div>
                        </div>

                        {error && (
                            <div className="auth-error">
                                {error}
                            </div>
                        )}

                        <button
                            type="submit"
                            className="auth-submit"
                            disabled={loading}
                        >
                            {loading ? 'Signing in...' : 'Login'}
                            {!loading && <span>→</span>}
                        </button>

                    </form>

                    <p className="auth-switch">
                        Don't have an account?
                        <Link to="/register"> Sign up</Link>
                    </p>

                    <Link to="/" className="back-home">
                        ← Back to events
                    </Link>

                </div>
            </div>

        </div>
    );
}

