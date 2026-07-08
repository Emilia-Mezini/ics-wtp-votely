import {useState} from "react";
import {useNavigate} from "react-router";
import {createPoll} from "../api/VotelyApi.js";
import QuestionInput from "../components/QuestionInput.jsx";
import Pagination, {PAGE_SIZE} from "../components/Pagination.jsx";

const emptyQuestion = {questionString: "", answerType: "PLAIN_TEXT"};

export default function CreatePollPage() {
    const navigate = useNavigate();
    const [title, setTitle] = useState("");
    const [description, setDescription] = useState("");
    const [dueDate, setDueDate] = useState("");
    const [questions, setQuestions] = useState([{...emptyQuestion}]);
    const [questionPage, setQuestionPage] = useState(0);
    const [error, setError] = useState(null);

    function updateQuestion(index, updated) {
        const next = [...questions];
        next[index] = updated;
        setQuestions(next);
    }

    function removeQuestion(index) {
        const next = questions.filter((_, i) => i !== index);
        setQuestions(next);
        const lastPage = Math.max(0, Math.ceil(next.length / PAGE_SIZE) - 1);
        if (questionPage > lastPage) setQuestionPage(lastPage);
    }

    function addQuestion() {
        const next = [...questions, {...emptyQuestion}];
        setQuestions(next);
        setQuestionPage(Math.floor((next.length - 1) / PAGE_SIZE));
    }

    async function submit() {
        setError(null);
        if (!title.trim()) {
            setError("Title is required");
            return;
        }
        if (!dueDate) {
            setError("Due date is required");
            return;
        }
        if (questions.length === 0) {
            setError("At least one question is required");
            return;
        }
        if (questions.some(q => !q.questionString.trim())) {
            setError("All questions must have a question string");
            return;
        }
        const poll = {
            title,
            description,
            dueDate: new Date(dueDate).toISOString(),
            questions,
        };
        await createPoll(poll);
        navigate("/polls");
    }

    const questionTotalPages = Math.ceil(questions.length / PAGE_SIZE);
    const pageStart = questionPage * PAGE_SIZE;
    const pageQuestions = questions.slice(pageStart, pageStart + PAGE_SIZE);

    return <article>
        <h2 className="mb-3">Create Poll</h2>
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

        <h4 className="mt-4 mb-2">Questions</h4>
        {pageQuestions.map((q, i) => {
            const absoluteIndex = pageStart + i;
            return <QuestionInput key={absoluteIndex} question={q} index={absoluteIndex}
                                  onChange={updateQuestion} onRemove={removeQuestion}/>;
        })}
        <Pagination page={questionPage} totalPages={questionTotalPages} onPageChange={setQuestionPage}/>

        <div className="d-grid d-md-flex gap-2 mt-3">
            <button type="button" className="btn btn-outline-primary" onClick={addQuestion}>
                + Add Question
            </button>
            <button type="button" className="btn btn-primary ms-md-auto" onClick={submit}>
                Create Poll
            </button>
        </div>
    </article>;
}