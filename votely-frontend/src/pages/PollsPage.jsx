import {useEffect, useState} from "react";
import {NavLink} from "react-router";
import {getMyPolls, getPendingPolls, deletePoll} from "../api/VotelyApi.js";
import PollItem from "../components/PollItem.jsx";
import Pagination, {PAGE_SIZE} from "../components/Pagination.jsx";

export default function PollsPage() {
    const [myPolls, setMyPolls] = useState([]);
    const [pendingPolls, setPendingPolls] = useState([]);
    const [myPage, setMyPage] = useState(0);
    const [pendingPage, setPendingPage] = useState(0);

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
        const next = myPolls.filter(p => p.id !== pollId);
        setMyPolls(next);
        const lastPage = Math.max(0, Math.ceil(next.length / PAGE_SIZE) - 1);
        if (myPage > lastPage) setMyPage(lastPage);
    }

    const myTotalPages = Math.ceil(myPolls.length / PAGE_SIZE);
    const myPagePolls = myPolls.slice(myPage * PAGE_SIZE, (myPage + 1) * PAGE_SIZE);

    const pendingTotalPages = Math.ceil(pendingPolls.length / PAGE_SIZE);
    const pendingPagePolls = pendingPolls.slice(pendingPage * PAGE_SIZE, (pendingPage + 1) * PAGE_SIZE);

    return <>
        <section className="mb-4">
            <div className="d-flex justify-content-between align-items-center mb-3">
                <h2 className="mb-0">My Polls</h2>
                <NavLink to="/polls/new" className="btn btn-primary">+ Create Poll</NavLink>
            </div>
            {myPolls.length === 0
                ? <p className="text-muted">You haven't created any polls yet.</p>
                : <>
                    <table className="table table-striped table-borderless">
                        <thead>
                        <tr>
                            <th>Title</th>
                            <th className="d-none d-sm-table-cell">Due date</th>
                            <th className="d-none d-md-table-cell">Questions</th>
                            <th>Status</th>
                            <th>Actions</th>
                        </tr>
                        </thead>
                        <tbody>{myPagePolls.map(p =>
                            <PollItem key={p.id} poll={p} showCreatorActions={true} onDelete={handleDelete}/>
                        )}</tbody>
                    </table>
                    <Pagination page={myPage} totalPages={myTotalPages} onPageChange={setMyPage}/>
                </>}
        </section>

        <section>
            <h2 className="mb-3">Pending Invitations</h2>
            {pendingPolls.length === 0
                ? <p className="text-muted">No pending polls to participate in.</p>
                : <>
                    <table className="table table-striped table-borderless">
                        <thead>
                        <tr>
                            <th>Title</th>
                            <th className="d-none d-sm-table-cell">Due date</th>
                            <th className="d-none d-md-table-cell">Questions</th>
                            <th>Status</th>
                        </tr>
                        </thead>
                        <tbody>{pendingPagePolls.map(p =>
                            <PollItem key={p.id} poll={p} showCreatorActions={false}/>
                        )}</tbody>
                    </table>
                    <Pagination page={pendingPage} totalPages={pendingTotalPages} onPageChange={setPendingPage}/>
                </>}
        </section>
    </>;
}