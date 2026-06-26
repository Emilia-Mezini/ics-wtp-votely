import { Routes, Route, Navigate } from "react-router";
import { useAuthContext } from "../context/AuthContextProvider.jsx";
import LoginPage from "../pages/LoginPage.jsx";

export default function VotelyRoutes() {
    const { auth } = useAuthContext();

    if (!auth.loggedIn) {
        return <LoginPage />;
    }

    return (
        <Routes>
            <Route path="/" element={<Navigate to="/polls" replace/>}/>
            <Route path="/polls" element={<PollsPagePlaceholder/>}/>
            <Route path="*" element={<Navigate to="/polls" replace/>}/>
        </Routes>
    );
}

function PollsPagePlaceholder() {
    const { auth } = useAuthContext();
    return (
        <div>
            <h2>Welcome, {auth.username}!</h2>
            <p>Your polls will appear here.</p>
        </div>
    );
}