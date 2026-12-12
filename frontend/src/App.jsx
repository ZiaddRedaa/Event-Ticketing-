
import { Navigate, Outlet, Routes, Route, useLocation } from 'react-router-dom';

import MyBookings from './pages/MyBookings';
import Login from './pages/Login.jsx';
import EventDetails from './pages/EventDetails';
import Register from './pages/Register.jsx';
import CustomerRegister from './pages/CustomerRegister.jsx';
import OrganizerRegister from './pages/OrganizerRegister.jsx';
import EventCatalog from './pages/EventCatalog.jsx';
import AdminDashboard from './pages/AdminDashboard.jsx';
import MyEvents from './pages/organizer/MyEvents.jsx';
import OrganizerEventForm from './pages/organizer/OrganizerEventForm.jsx';
import OrganizerBookings from './pages/organizer/OrganizerBookings.jsx';
import OrganizerTickets from './pages/organizer/OrganizerTickets.jsx';
import { getCurrentUser } from './services/authService.js';

function OrganizerRoutes() {
    const { pathname } = useLocation();
    const user = getCurrentUser();
    if (!user) return <Navigate to="/login" state={{ from: pathname }} replace />;
    return user.role === 'ORGANIZER' ? <Outlet /> : <Navigate to="/events" replace />;
}

function NotFound() {
    return (
        <div>
            <h1>404 - Page Not Found</h1>
            <p>The page you are looking for does not exist.</p>
        </div>
    );
}

export default function App() {
    return (
        <Routes>
            <Route path="/" element={<EventCatalog />} />
            <Route path="/events" element={<EventCatalog />} />
            <Route path="/events/:id" element={<EventDetails />} />

            <Route path="/admin" element={<AdminDashboard />} />
            <Route path="/admin/events" element={<AdminDashboard />} />
            <Route path="/admin/organizers" element={<AdminDashboard />} />
            <Route path="/admin/users" element={<AdminDashboard />} />
            <Route element={<OrganizerRoutes />}>
                <Route path="/organizer" element={<Navigate to="/organizer/events" replace />} />
                <Route path="/organizer/events" element={<MyEvents />} />
                <Route path="/organizer/events/new" element={<OrganizerEventForm />} />
                <Route path="/organizer/events/:id" element={<OrganizerEventForm />} />
                <Route path="/organizer/events/:id/bookings" element={<OrganizerBookings />} />
                <Route path="/organizer/events/:id/tickets" element={<OrganizerTickets />} />
            </Route>

            <Route path="/login" element={<Login />} />
            <Route path="/register" element={<Register />} />
            <Route path="/register/customer" element={<CustomerRegister />} />
            <Route path="/register/organizer" element={<OrganizerRegister />} />

            <Route path="/bookings" element={<MyBookings />} />

            <Route path="*" element={<NotFound />} />
        </Routes>
    );
}
