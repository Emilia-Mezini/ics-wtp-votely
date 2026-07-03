import { Routes, Route, Navigate } from "react-router";
import { useAuthContext } from "../context/AuthContextProvider.jsx";
import LoginPage from "../pages/LoginPage.jsx";
import PollsPage from "../pages/PollsPage.jsx";
import CreatePollPage from "../pages/CreatePollPage.jsx";
import PollDetailPage from "../pages/PollDetailPage.jsx";
import StatisticsPage from "../pages/StatisticsPage.jsx";

export default function VotelyRoutes() {
    const { auth } = useAuthContext();

    if (!auth.loggedIn) {
        return <LoginPage/>;
    }

    return <Routes>
        <Route path="/" element={<Navigate to="/polls" replace/>}/>
        <Route path="/polls" element={<PollsPage/>}/>
        <Route path="/polls/new" element={<CreatePollPage/>}/>
        <Route path="/polls/:id" element={<PollDetailPage/>}/>
        <Route path="/statistics" element={<StatisticsPage/>}/>
        <Route path="*" element={<Navigate to="/polls" replace/>}/>
    </Routes>;
}