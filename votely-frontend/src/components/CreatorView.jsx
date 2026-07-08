import { useEffect, useRef, useState } from "react";
import { useNavigate } from "react-router";
import {
    updatePoll, deletePoll, finishPoll, invitePoll,
    getIndividualResults, getAggregateResults
} from "../api/VotelyApi.js";
import { formatDateTime, isExpired } from "../util/DateUtil.js";
import Pagination, { PAGE_SIZE } from "./Pagination.jsx";

export default function CreatorView({ poll, reload }) {
    const navigate = useNavigate();
    const [title, setTitle] = useState(poll.title);
    const [description, setDescription] = useState(poll.description || "");
    const [dueDate, setDueDate] = useState(toLocalInput(poll.dueDate));
    const [questionPage, setQuestionPage] = useState(0);
    const [error, setError] = useState(null);
    const inviteRef = useRef(null);

    const [individualResults, setIndividualResults] = useState(null);
    const [aggregateResults, setAggregateResults] = useState(null);

    useEffect(() => {
        if (poll.finished) {
            getIndividualResults(poll.id).then(setIndividualResults);
            getAggregateResults(poll.id).then(setAggregateResults);
        }
    }, [poll.id, poll.finished]);

    async function handleSave() {
        setError(null);
        if (!title.trim()) {
            setError("Title is required");
            return;
        }
        if (!dueDate) {
            setError("Due date is required");
            return;
        }
        await updatePoll(poll.id, {
            title,
            description,
            dueDate: new Date(dueDate).toISOString(),
        });
        await reload();
    }

    async function handleInvite() {
        const username = inviteRef.current.value.trim();
        if (!username) return;
        await invitePoll(poll.id, username);
        inviteRef.current.value = "";
    }

    async function handleFinish() {
        if (!window.confirm("Finish this poll? Participants will no longer be able to vote.")) return;
        await finishPoll(poll.id);
        await reload();
    }

    async function handleDelete() {
        if (!window.confirm("Delete this poll? This cannot be undone.")) return;
        await deletePoll(poll.id);
        navigate("/polls");
    }

    if (poll.finished) {
        const aggregateTotalPages = Math.ceil((aggregateResults?.length ?? 0) / PAGE_SIZE);
        const pageAggregateResults = aggregateResults
            ? aggregateResults.slice(questionPage * PAGE_SIZE, (questionPage + 1) * PAGE_SIZE)
            : null;

        return <article>
            <h2>{poll.title}</h2>
            <p className="text-muted">Finished poll, created by {poll.creator}</p>

            <h4 className="mt-4">Aggregate Results</h4>
            {pageAggregateResults === null
                ? <p className="text-muted">Loading...</p>
                : pageAggregateResults.map(q => <AggregateRow key={q.questionId} q={q}/>)}
            <Pagination page={questionPage} totalPages={aggregateTotalPages} onPageChange={setQuestionPage}/>

            <h4 className="mt-4">Individual Answers</h4>
            {individualResults === null
                ? <p className="text-muted">Loading...</p>
                : individualResults.length === 0
                    ? <p className="text-muted">Nobody participated in this poll.</p>
                    : individualResults.map(p => <ParticipantRow key={p.participationId} p={p}/>)}
        </article>;
    }

    const questionTotalPages = Math.ceil(poll.questions.length / PAGE_SIZE);
    const pageQuestions = poll.questions.slice(questionPage * PAGE_SIZE, (questionPage + 1) * PAGE_SIZE);

    return <article>
        <h2>
            Edit Poll
            {isExpired(poll.dueDate) && <span className="badge bg-warning text-dark ms-2">Expired</span>}
        </h2>
        {error && <div className="alert alert-danger">{error}</div>}

        <div className="mb-3">
            <label htmlFor="title" className="form-label">Title</label>
            <input id="title" type="text" className="form-control"
                   value={title} onChange={e => setTitle(e.target.value)}/>
        </div>

        <div className="mb-3">
            <label htmlFor="description" className="form-label">Description</label>
            <textarea id="description" className="form-control" rows="3"
                      value={description} onChange={e => setDescription(e.target.value)}/>
        </div>

        <div className="mb-3">
            <label htmlFor="dueDate" className="form-label">Due date</label>
            <input id="dueDate" type="datetime-local" className="form-control"
                   value={dueDate} onChange={e => setDueDate(e.target.value)}/>
        </div>

        <div className="d-grid d-md-flex gap-2 mb-4">
            <button className="btn btn-primary" onClick={handleSave}>Save changes</button>
            <button className="btn btn-success" onClick={handleFinish}>Finish poll</button>
            <button className="btn btn-danger ms-md-auto" onClick={handleDelete}>Delete poll</button>
        </div>

        <h4>Questions</h4>
        <ul className="list-group mb-2">
            {pageQuestions.map(q =>
                <li key={q.id} className="list-group-item">
                    <strong>{q.questionString}</strong>
                    <span className="text-muted ms-2">({answerTypeLabel(q.answerType)})</span>
                </li>
            )}
        </ul>
        <Pagination page={questionPage} totalPages={questionTotalPages} onPageChange={setQuestionPage}/>

        <h4>Invite a user</h4>
        <div className="input-group">
            <input type="text" className="form-control" placeholder="username"
                   ref={inviteRef}/>
            <button className="btn btn-outline-primary" onClick={handleInvite}>Invite</button>
        </div>
    </article>;
}

function AggregateRow({ q }) {
    return <div className="card mb-2">
        <div className="card-body">
            <strong>{q.questionString}</strong>
            <div className="text-muted small">{answerTypeLabel(q.answerType)}</div>
            {q.answerType === "BOOLEAN" && <p className="mb-0 mt-2">
                Yes: {q.booleanYesCount} &nbsp;·&nbsp; No: {q.booleanNoCount}
            </p>}
            {q.answerType === "NUMERIC" && <p className="mb-0 mt-2">
                Average: {q.numericAverage?.toFixed(2) ?? "—"}
            </p>}
            {q.answerType === "PLAIN_TEXT" && <p className="mb-0 mt-2 text-muted">
                Text answers shown below per participant.
            </p>}
        </div>
    </div>;
}

function ParticipantRow({ p }) {
    return <div className="card mb-2">
        <div className="card-body">
            <strong>{p.username}</strong>
            <span className="text-muted ms-2 small">{formatDateTime(p.submittedAt)}</span>
            <ul className="mt-2 mb-0">
                {p.answers.map(a =>
                    <li key={a.questionId}>
                        {a.questionString}: <em>{formatAnswer(a)}</em>
                    </li>
                )}
            </ul>
        </div>
    </div>;
}

function formatAnswer(a) {
    if (a.answerType === "PLAIN_TEXT") return a.textValue ?? "—";
    if (a.answerType === "BOOLEAN") return a.booleanValue ? "Yes" : "No";
    if (a.answerType === "NUMERIC") return a.numericValue ?? "—";
    return "—";
}

function answerTypeLabel(type) {
    if (type === "PLAIN_TEXT") return "Plain text";
    if (type === "BOOLEAN") return "Yes / No";
    if (type === "NUMERIC") return "Numeric (1–5)";
    return type;
}

function toLocalInput(iso) {
    if (!iso) return "";
    const d = new Date(iso);
    const pad = n => String(n).padStart(2, "0");
    return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}T${pad(d.getHours())}:${pad(d.getMinutes())}`;
}