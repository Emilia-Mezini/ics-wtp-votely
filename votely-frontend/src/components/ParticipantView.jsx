import { useState } from "react";
import { useNavigate } from "react-router";
import { submitPoll } from "../api/VotelyApi.js";
import { formatDateTime, isExpired } from "../util/DateUtil.js";
import Pagination, { PAGE_SIZE } from "./Pagination.jsx";

export default function ParticipantView({ poll }) {
    const navigate = useNavigate();
    const [answers, setAnswers] = useState(() =>
        poll.questions.map(q => ({
            questionId: q.id,
            textValue: null,
            booleanValue: null,
            numericValue: null,
        }))
    );
    const [questionPage, setQuestionPage] = useState(0);
    const [error, setError] = useState(null);

    if (poll.finished) {
        return <article>
            <h2>{poll.title}</h2>
            <p className="text-muted">Created by {poll.creator}, due {formatDateTime(poll.dueDate)}</p>
            <p>This poll has been finished. No more responses can be submitted.</p>
        </article>;
    }

    function updateAnswer(index, field, value) {
        const next = [...answers];
        next[index] = { ...next[index], [field]: value };
        setAnswers(next);
    }

    async function handleSubmit() {
        setError(null);
        for (let i = 0; i < poll.questions.length; i++) {
            const q = poll.questions[i];
            const a = answers[i];
            if (q.answerType === "PLAIN_TEXT" && !a.textValue?.trim()) {
                setError("All questions must be answered");
                return;
            }
            if (q.answerType === "BOOLEAN" && a.booleanValue === null) {
                setError("All questions must be answered");
                return;
            }
            if (q.answerType === "NUMERIC" && a.numericValue === null) {
                setError("All questions must be answered");
                return;
            }
        }
        await submitPoll(poll.id, { answers });
        navigate("/polls");
    }

    const questionTotalPages = Math.ceil(poll.questions.length / PAGE_SIZE);
    const pageStart = questionPage * PAGE_SIZE;
    const pageQuestions = poll.questions.slice(pageStart, pageStart + PAGE_SIZE);

    return <article>
        <h2>
            {poll.title}
            {isExpired(poll.dueDate) && <span className="badge bg-warning text-dark ms-2">Expired</span>}
        </h2>
        {poll.description && <p>{poll.description}</p>}
        <p className="text-muted">Created by {poll.creator}, due {formatDateTime(poll.dueDate)}</p>
        {error && <div className="alert alert-danger">{error}</div>}

        {pageQuestions.map((q, i) => {
            const absoluteIndex = pageStart + i;
            return <div key={q.id} className="card mb-3">
                <div className="card-body">
                    <p className="mb-2"><strong>{q.questionString}</strong></p>
                    {q.answerType === "PLAIN_TEXT" &&
                        <input type="text" className="form-control"
                               value={answers[absoluteIndex].textValue ?? ""}
                               onChange={e => updateAnswer(absoluteIndex, "textValue", e.target.value)}/>}
                    {q.answerType === "BOOLEAN" &&
                        <div>
                            <div className="form-check form-check-inline">
                                <input className="form-check-input" type="radio"
                                       name={"q" + q.id} id={"q" + q.id + "-yes"}
                                       checked={answers[absoluteIndex].booleanValue === true}
                                       onChange={() => updateAnswer(absoluteIndex, "booleanValue", true)}/>
                                <label className="form-check-label" htmlFor={"q" + q.id + "-yes"}>Yes</label>
                            </div>
                            <div className="form-check form-check-inline">
                                <input className="form-check-input" type="radio"
                                       name={"q" + q.id} id={"q" + q.id + "-no"}
                                       checked={answers[absoluteIndex].booleanValue === false}
                                       onChange={() => updateAnswer(absoluteIndex, "booleanValue", false)}/>
                                <label className="form-check-label" htmlFor={"q" + q.id + "-no"}>No</label>
                            </div>
                        </div>}
                    {q.answerType === "NUMERIC" &&
                        <input type="number" className="form-control" min="1" max="5"
                               value={answers[absoluteIndex].numericValue ?? ""}
                               onChange={e => updateAnswer(absoluteIndex, "numericValue", parseInt(e.target.value))}/>}
                </div>
            </div>;
        })}

        <Pagination page={questionPage} totalPages={questionTotalPages} onPageChange={setQuestionPage}/>

        <button className="btn btn-primary" onClick={handleSubmit}>Submit answers</button>
    </article>;
}