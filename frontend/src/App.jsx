
import { Routes, Route, Navigate } from 'react-router-dom';

import Login from './pages/Login.jsx';
//import Register from './pages/Register.jsx';
import Register from './pages/Register.jsx';
import CustomerRegister from './pages/CustomerRegister.jsx';
import OrganizerRegister from './pages/OrganizerRegister.jsx';
//import Login from './pages/Login.jsx';

import EventCatalog from './pages/EventCatalog.jsx';

function EventDetails() {
  return (
      <div>
        <h1>Event Details</h1>
        <p>We will add the event details page here.</p>
      </div>
  );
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
        <Route path="*" element={<NotFound />} />

          <Route path="/Login" element={<Login />} />
          <Route path="/register" element={<Register />} />

          <Route path="/register" element={<Register />} />

          <Route
              path="/register/customer"
              element={<CustomerRegister />}
          />

          <Route
              path="/register/organizer"
              element={<OrganizerRegister />}
          />

          <Route path="/login" element={<Login />} />
      </Routes>
  );
}
