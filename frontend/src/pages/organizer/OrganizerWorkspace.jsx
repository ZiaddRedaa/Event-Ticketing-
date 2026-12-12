import { Link } from 'react-router-dom';
import Navbar from '../../components/Navbar.jsx';
import './MyEvents.css';
import './OrganizerWorkspace.css';

export default function OrganizerWorkspace({ title, children }) {
    return (
        <div className="oe-page">
            <Navbar />
            <main className="oe-container oe-workspace">
                <Link className="oe-back" to="/organizer/events">← My events</Link>
                <div className="oe-title"><h1>{title}</h1></div>
                {children}
            </main>
        </div>
    );
}
