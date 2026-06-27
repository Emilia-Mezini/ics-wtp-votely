import { useEffect, useState } from "react";
import { useParams, useNavigate } from "react-router";
import { getPoll } from "../api/VotelyApi.js";
import { useAuthContext } from "../context/AuthContextProvider.jsx";
import CreatorView from "../components/CreatorView.jsx";
import ParticipantView from "../components/ParticipantView.jsx";

export default function PollDetailPage() {
    const { id } = useParams();
    const { auth } = useAuthContext();
    const navigate = useNavigate();
    const [poll, setPoll] = useState(null);

    async function load() {
        try {
            const p = await getPoll(id);
            setPoll(p);
        } catch {
            navigate("/polls");
        }
    }

    useEffect(() => {
        load();
    }, [id]);

    if (poll === null) {
        return <p className="text-muted">Loading...</p>;
    }

    const isCreator = poll.creator === auth.username;

    return isCreator
        ? <CreatorView poll={poll} reload={load}/>
        : <ParticipantView poll={poll} reload={load}/>;
}