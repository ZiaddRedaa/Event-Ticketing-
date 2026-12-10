import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { registerClient } from '../services/authService.js';
import './Auth.css';

export default function Register() {
    const navigate = useNavigate();

    const [name, setName] = useState('');
    const [email, setEmail] = useState('');
    const [phone, setPhone] = useState('');
    const [password, setPassword] = useState('');
    const [confirmPassword, setConfirmPassword] = useState('');

    const [showPassword, setShowPassword] = useState(false);
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState('');

    async function handleSubmit(e) {
        e.preventDefault();
        setError('');

        if (name.trim().length < 3) {
            setError('Name must contain at least 3 characters.');
            return;
        }

        if (!/^01[0125][0-9]{8}$/.test(phone)) {
            setError('Enter a valid Egyptian mobile number.');
            return;
        }

        if (password.length < 8) {
            setError('Password must contain at least 8 characters.');
            return;
        }

        if (password !== confirmPassword) {
            setError('Passwords do not match.');
            return;
        }

        try {
            setLoading(true);

            await registerClient({
                name: name.trim(),
                email: email.trim(),
                phone: phone.trim(),
                password,
            });

            navigate('/login', {
                state: {
                    message: 'Your account was created successfully. Please log in.',
                },
            });
        } catch (err) {
            setError(
                err.message || 'Registration failed. Please try again.'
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
                        <p className="auth-eyebrow">JOIN THE EXPERIENCE</p>

                        <h1>
                            Make every
                            <br />
                            moment
                            <br />
                            unforgettable.
                        </h1>

                        <p>
                            Create your account and start exploring
                            events that match your interests.
                        </p>
                    </div>

                    <div className="auth-decoration-footer">
                        YOUR EXPERIENCE STARTS HERE
                    </div>

                </div>
            </div>

            <div className="auth-form-side">

                <Link to="/" className="auth-mobile-brand">
                    ✦ EventTicket
                </Link>

                <div className="auth-form-container register-container">

                    <div className="auth-heading">
                        <p className="auth-eyebrow">CREATE ACCOUNT</p>

                        <h2>Join EventTicket</h2>

                        <p>
                            Fill in your details to create your account.
                        </p>
                    </div>

                    <form onSubmit={handleSubmit} className="auth-form">

                        <div className="auth-field">
                            <label htmlFor="register-name">
                                Full Name
                            </label>

                            <input
                                id="register-name"
                                type="text"
                                placeholder="Enter your full name"
                                value={name}
                                onChange={(e) => setName(e.target.value)}
                                autoComplete="name"
                                minLength={3}
                                maxLength={100}
                                required
                            />
                        </div>

                        <div className="auth-field">
                            <label htmlFor="register-email">
                                Email Address
                            </label>

                            <input
                                id="register-email"
                                type="email"
                                placeholder="example@email.com"
                                value={email}
                                onChange={(e) => setEmail(e.target.value)}
                                autoComplete="email"
                                maxLength={254}
                                required
                            />
                        </div>

                        <div className="auth-field">
                            <label htmlFor="register-phone">
                                Phone Number
                            </label>

                            <input
                                id="register-phone"
                                type="tel"
                                placeholder="01012345678"
                                value={phone}
                                onChange={(e) => setPhone(e.target.value)}
                                autoComplete="tel"
                                maxLength={11}
                                required
                            />

                            <small>
                                Use an Egyptian number starting with 010, 011,
                                012, or 015.
                            </small>
                        </div>

                        <div className="auth-field">
                            <label htmlFor="register-password">
                                Password
                            </label>

                            <div className="password-wrapper">
                                <input
                                    id="register-password"
                                    type={showPassword ? 'text' : 'password'}
                                    placeholder="At least 8 characters"
                                    value={password}
                                    onChange={(e) => setPassword(e.target.value)}
                                    autoComplete="new-password"
                                    minLength={8}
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

                        <div className="auth-field">
                            <label htmlFor="confirm-password">
                                Confirm Password
                            </label>

                            <input
                                id="confirm-password"
                                type={showPassword ? 'text' : 'password'}
                                placeholder="Enter your password again"
                                value={confirmPassword}
                                onChange={(e) => setConfirmPassword(e.target.value)}
                                autoComplete="new-password"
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
                            {loading ? 'Creating account...' : 'Create Account'}
                            {!loading && <span>→</span>}
                        </button>

                    </form>

                    <p className="auth-switch">
                        Already have an account?
                        <Link to="/login"> Login</Link>
                    </p>

                    <Link to="/" className="back-home">
                        ← Back to events
                    </Link>

                </div>
            </div>

        </div>
    );
}
