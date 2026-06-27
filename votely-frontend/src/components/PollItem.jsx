import {NavLink} from "react-router";
import {formatDate, isExpired} from "../util/DateUtil.js";

export default function PollItem({poll, showCreatorActions, onDelete}) {
    return <tr>
        <td>
            <NavLink to={"/polls/" + poll.id} className="text-decoration-none">
                {poll.title}
            </NavLink>
        </td>
        <td className="d-none d-sm-table-cell">{formatDate(poll.dueDate)}</td>
        <td className="d-none d-md-table-cell">{poll.questions?.length ?? 0}</td>
        <td>
            {poll.finished
                ? <span className="badge bg-secondary">Finished</span>
                : isExpired(poll.dueDate)
                    ? <span className="badge bg-warning text-dark">Expired</span>
                    : <span className="badge bg-success">Active</span>}
        </td>
        {showCreatorActions && <td>
            <div className="d-grid">
                <button className="btn btn-danger btn-sm"
                        onClick={() => onDelete(poll.id)}>Delete</button>
            </div>
        </td>}
    </tr>;
}