

import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import './Auth.css';

function OrganizerRegister() {
    const navigate = useNavigate();

    const [name, setName] = useState('');
    const [email, setEmail] = useState('');
    const [phone, setPhone] = useState('');
    const [password, setPassword] = useState('');
    const [confirmPassword, setConfirmPassword] = useState('');

    const [error, setError] = useState('');
    const [loading, setLoading] = useState(false);

    const handleRegister = async (e) => {
        e.preventDefault();
        setError('');

        if (password !== confirmPassword) {
            setError('Passwords do not match.');
            return;
        }

        setLoading(true);

        try {
            const response = await fetch('/api/auth/register/organizer', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                },
                body: JSON.stringify({
                    name,
                    email,
                    phone,
                    password,
                }),
            });

            if (!response.ok) {
                const message = await response.text();
                throw new Error(message || 'Registration failed.');
            }

            navigate('/login', {
                state: {
                    message:
                        'Your registration was submitted successfully. Waiting for admin approval.',
                },
            });

        } catch (err) {
            setError(err.message || 'Something went wrong.');
        } finally {
            setLoading(false);
        }
    };

    return (
        <div className="auth-page">

            {/* Left Decoration */}
            <div className="auth-decoration">
                <div className="auth-decoration-content">

                    <Link to="/" className="auth-brand">
                        <span>✦</span>
                        Evently
                    </Link>

                    <div className="auth-welcome">
                        <p className="auth-eyebrow">
                            BECOME AN ORGANIZER
                        </p>

                        <h1>
                            Create Events.
                            <br />
                            Make Memories.
                        </h1>

                        <p>
                            Join our community of organizers and
                            start creating amazing events.
                        </p>
                    </div>

                    <p className="auth-decoration-footer">
                        EVENTLY © 2026
                    </p>

                </div>
            </div>

            {/* Registration Form */}
            <div className="auth-form-side">

                <div className="auth-form-container register-container">

                    <Link to="/" className="auth-mobile-brand">
                        Evently
                    </Link>

                    <div className="auth-heading">
                        <p className="auth-eyebrow">
                            ORGANIZER ACCOUNT
                        </p>

                        <h2>Create Account</h2>

                        <p>
                            Enter your information to register as an organizer.
                        </p>
                    </div>

                    <form className="auth-form" onSubmit={handleRegister}>

                        <div className="auth-field">
                            <label>Full Name</label>

                            <input
                                type="text"
                                placeholder="Enter your full name"
                                value={name}
                                onChange={(e) => setName(e.target.value)}
                                required
                            />
                        </div>

                        <div className="auth-field">
                            <label>Email Address</label>

                            <input
                                type="email"
                                placeholder="Enter your email"
                                value={email}
                                onChange={(e) => setEmail(e.target.value)}
                                required
                            />
                        </div>

                        <div className="auth-field">
                            <label>Phone Number</label>

                            <input
                                type="tel"
                                placeholder="Enter your phone number"
                                value={phone}
                                onChange={(e) => setPhone(e.target.value)}
                                required
                            />
                        </div>

                        <div className="auth-field">
                            <label>Password</label>

                            <input
                                type="password"
                                placeholder="Create a password"
                                value={password}
                                onChange={(e) => setPassword(e.target.value)}
                                required
                            />
                        </div>

                        <div className="auth-field">
                            <label>Confirm Password</label>

                            <input
                                type="password"
                                placeholder="Confirm your password"
                                value={confirmPassword}
                                onChange={(e) => setConfirmPassword(e.target.value)}
                                required
                            />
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
                            {loading
                                ? 'Creating Account...'
                                : 'Create Organizer Account'}

                            <span>→</span>
                        </button>

                    </form>

                    <p className="auth-switch">
                        Already have an account?{' '}
                        <Link to="/login">Login</Link>
                    </p>

                    <p className="auth-switch">
                        Want a customer account?{' '}
                        <Link to="/register/customer">
                            Register as Customer
                        </Link>
                    </p>

                    <Link to="/register" className="back-home">
                        ← Back to account types
                    </Link>

                </div>
            </div>

        </div>
    );
}

export default OrganizerRegister;
