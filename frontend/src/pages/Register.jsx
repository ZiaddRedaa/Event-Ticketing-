


import { Link } from 'react-router-dom';
import './Auth.css';

function Register() {
    return (
        <div className="auth-page">

            {/* Left Side */}
            <div className="auth-decoration">
                <div className="auth-decoration-content">

                    <Link to="/" className="auth-brand">
                        <span>✦</span>
                        Evently
                    </Link>

                    <div className="auth-welcome">
                        <p className="auth-eyebrow">JOIN EVENTLY</p>

                        <h1>
                            Your next
                            <br />
                            experience
                            <br />
                            starts here.
                        </h1>

                        <p>
                            Discover amazing events, connect with people
                            and create unforgettable experiences.
                        </p>
                    </div>

                    <p className="auth-decoration-footer">
                        DISCOVER · BOOK · EXPERIENCE
                    </p>

                </div>
            </div>

            {/* Right Side */}
            <div className="auth-form-side">

                <div className="auth-form-container">

                    <div className="auth-heading">
                        <p className="auth-eyebrow">GET STARTED</p>

                        <h2>Create Your Account</h2>

                        <p>
                            Choose the type of account you want to create.
                        </p>
                    </div>

                    <div className="register-options">

                        {/* Customer */}
                        <div className="register-card">
                            <div className="register-icon">👤</div>

                            <h3>Customer</h3>

                            <p>
                                Discover events, book tickets and
                                enjoy your favorite experiences.
                            </p>

                            <Link
                                to="/register/customer"
                                className="register-button"
                            >
                                Sign Up as Customer →
                            </Link>

                            <small>Active account</small>
                        </div>

                        {/* Organizer */}
                        <div className="register-card">
                            <div className="register-icon">🎫</div>

                            <h3>Organizer</h3>

                            <p>
                                Create events, manage tickets and
                                track your bookings.
                            </p>

                            <Link
                                to="/register/organizer"
                                className="register-button"
                            >
                                Sign Up as Organizer →
                            </Link>

                            <small>Requires admin approval</small>
                        </div>

                    </div>

                    <p className="auth-switch">
                        Already have an account?{' '}
                        <Link to="/login">Login</Link>
                    </p>

                    <Link to="/" className="back-home">
                        ← Back to Home
                    </Link>

                </div>
            </div>

        </div>
    );
}

export default Register;

