import {useEffect, useState} from "react";
import {NavLink} from "react-router";
import {getMyPolls, getPendingPolls, deletePoll} from "../api/VotelyApi.js";
import PollItem from "../components/PollItem.jsx";

export default function PollsPage() {
    const [myPolls, setMyPolls] = useState([]);
    const [pendingPolls, setPendingPolls] = useState([]);

    useEffect(() => {
        loadPolls();
    }, []);

    async function loadPolls() {
        const mine = await getMyPolls();
        const pending = await getPendingPolls();
        pending.sort((a, b) => new Date(b.dueDate) - new Date(a.dueDate));
        setMyPolls(mine);
        setPendingPolls(pending);
    }

    async function handleDelete(pollId) {
        if (!window.confirm("Delete this poll? This cannot be undone.")) return;
        await deletePoll(pollId);
        setMyPolls(myPolls.filter(p => p.id !== pollId));
    }

    return <>
        <section className="mb-4">
            <div className="d-flex justify-content-between align-items-center mb-3">
                <h2 className="mb-0">My Polls</h2>
                <NavLink to="/polls/new" className="btn btn-primary">+ Create Poll</NavLink>
            </div>
            {myPolls.length === 0
                ? <p className="text-muted">You haven't created any polls yet.</p>
                : <table className="table table-striped table-borderless">
                    <thead>
                    <tr>
                        <th>Title</th>
                        <th className="d-none d-sm-table-cell">Due date</th>
                        <th className="d-none d-md-table-cell">Questions</th>
                        <th>Status</th>
                        <th>Actions</th>
                    </tr>
                    </thead>
                    <tbody>{myPolls.map(p =>
                        <PollItem key={p.id} poll={p} showCreatorActions={true} onDelete={handleDelete}/>
                    )}</tbody>
                </table>}
        </section>

        <section>
            <h2 className="mb-3">Pending Invitations</h2>
            {pendingPolls.length === 0
                ? <p className="text-muted">No pending polls to participate in.</p>
                : <table className="table table-striped table-borderless">
                    <thead>
                    <tr>
                        <th>Title</th>
                        <th className="d-none d-sm-table-cell">Due date</th>
                        <th className="d-none d-md-table-cell">Questions</th>
                        <th>Status</th>
                    </tr>
                    </thead>
                    <tbody>{pendingPolls.map(p =>
                        <PollItem key={p.id} poll={p} showCreatorActions={false}/>
                    )}</tbody>
                </table>}
        </section>
    </>;
}