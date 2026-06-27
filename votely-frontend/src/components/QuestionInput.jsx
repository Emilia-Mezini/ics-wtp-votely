export default function QuestionInput({question, index, onChange, onRemove}) {
    function updateField(field, value) {
        onChange(index, {...question, [field]: value});
    }

    return <div className="card mb-2">
        <div className="card-body">
            <div className="d-flex justify-content-between align-items-center mb-2">
                <strong>Question {index + 1}</strong>
                <button type="button" className="btn btn-sm btn-outline-danger"
                        onClick={() => onRemove(index)}>Remove</button>
            </div>
            <div className="mb-2">
                <label className="form-label">Question text</label>
                <input type="text" className="form-control"
                       value={question.questionString}
                       onChange={e => updateField("questionString", e.target.value)}/>
            </div>
            <div>
                <label className="form-label">Answer type</label>
                <select className="form-select"
                        value={question.answerType}
                        onChange={e => updateField("answerType", e.target.value)}>
                    <option value="PLAIN_TEXT">Plain text</option>
                    <option value="BOOLEAN">Yes / No</option>
                    <option value="NUMERIC">Numeric (1–5)</option>
                </select>
            </div>
        </div>
    </div>;
}