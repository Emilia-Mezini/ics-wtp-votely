import { NavLink } from "react-router";
import { useAuthContext } from "../context/AuthContextProvider.jsx";
import { loggedOut } from "../context/AuthContextProvider.jsx";

export default function VotelyNav() {
    const { auth, setAuth } = useAuthContext();

    function logOut() {
        setAuth(loggedOut);
    }

    return (
        <nav className="navbar navbar-dark navbar-expand-sm pt-2 pb-2">
            <NavLink to="/polls" className="navbar-brand d-inline-flex align-items-center">
                <img src="/logo.png" alt="Votely" height="36"/>
            </NavLink>
            {auth.loggedIn && (
                <>
                    <button className="navbar-toggler"
                            data-bs-toggle="collapse" data-bs-target="#mainnav">
                        <span className="navbar-toggler-icon"></span>
                    </button>
                    <div id="mainnav" className="navbar-collapse collapse">
                        <div className="navbar-nav ms-auto text-end">
                            <NavLink className="nav-link" to="/polls">My Polls</NavLink>
                            <NavLink className="nav-link" to="/polls/new">Create Poll</NavLink>
                            <NavLink className="nav-link" to="/statistics">Statistics</NavLink>
                            <button className="nav-link btn btn-link" onClick={logOut}>
                                Log out ({auth.username})
                            </button>
                        </div>
                    </div>
                </>
            )}
        </nav>
    );
}