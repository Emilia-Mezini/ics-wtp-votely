import {useState} from "react";
import {useNavigate} from "react-router";
import {createPoll} from "../api/VotelyApi.js";
import QuestionInput from "../components/QuestionInput.jsx";

const emptyQuestion = {questionString: "", answerType: "PLAIN_TEXT"};

export default function CreatePollPage() {
    const navigate = useNavigate();
    const [title, setTitle] = useState("");
    const [description, setDescription] = useState("");
    const [dueDate, setDueDate] = useState("");
    const [questions, setQuestions] = useState([{...emptyQuestion}]);

    function updateQuestion(index, updated) {
        const next = [...questions];
        next[index] = updated;
        setQuestions(next);
    }

    function removeQuestion(index) {
        setQuestions(questions.filter((_, i) => i !== index));
    }

    function addQuestion() {
        setQuestions([...questions, {...emptyQuestion}]);
    }

    async function submit() {
        if (!title || !dueDate || questions.length === 0) return;
        if (questions.some(q => !q.questionString)) return;
        const poll = {
            title,
            description,
            dueDate: new Date(dueDate).toISOString(),
            questions,
        };
        await createPoll(poll);
        navigate("/polls");
    }

    return <article>
        <h2 className="mb-3">Create Poll</h2>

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
        {questions.map((q, i) =>
            <QuestionInput key={i} question={q} index={i}
                           onChange={updateQuestion} onRemove={removeQuestion}/>
        )}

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