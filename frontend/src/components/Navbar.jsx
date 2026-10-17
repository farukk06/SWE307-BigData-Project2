
import { NavLink } from "react-router-dom";

export default function Navbar() {
    return (
        <nav className="navbar">
            <div className="navbar-brand">SWE307 Big Data</div>

            <div className="navbar-links">
                <NavLink to="/" end>
                    Personnel
                </NavLink>

                <NavLink to="/chat">
                    Chat
                </NavLink>
            </div>
        </nav>
    );
}
