import {useEffect, useState} from "react";
import {getMyStatistics} from "../api/VotelyApi.js";
import {useAuthContext} from "../context/AuthContextProvider.jsx";
import {BarChartFill, CheckCircleFill, FlagFill, EnvelopeFill} from "react-bootstrap-icons";

export default function StatisticsPage() {
    const {auth} = useAuthContext();
    const [stats, setStats] = useState(null);

    useEffect(() => {
        getMyStatistics().then(setStats);
    }, []);

    if (stats === null) return <p className="text-muted">Loading...</p>;

    const finishedPercent = stats.pollsCreated === 0
        ? 0
        : Math.round((stats.pollsFinished / stats.pollsCreated) * 100);

    return <article>
        <h2 className="mb-1">Statistics</h2>
        <p className="text-muted mb-4">Overview for {auth.username}</p>

        <div className="row g-3">
            <div className="col-sm-6">
                <StatCard icon={<BarChartFill/>} label="Polls Created" value={stats.pollsCreated} color="primary"/>
            </div>
            <div className="col-sm-6">
                <StatCard icon={<CheckCircleFill/>} label="Polls Participated" value={stats.pollsParticipated} color="success"/>
            </div>
            <div className="col-sm-6">
                <StatCard icon={<FlagFill/>} label="Polls Finished" value={stats.pollsFinished} color="secondary">
                    {stats.pollsCreated > 0 && <div className="mt-3">
                        <div className="progress" style={{height: "6px"}}>
                            <div className="progress-bar bg-secondary" style={{width: finishedPercent + "%"}}></div>
                        </div>
                        <small className="text-muted">{finishedPercent}% of your polls finished</small>
                    </div>}
                </StatCard>
            </div>
            <div className="col-sm-6">
                <StatCard icon={<EnvelopeFill/>} label="Pending Invitations" value={stats.pendingInvitations} color="warning"/>
            </div>
        </div>
    </article>;
}

function StatCard({icon, label, value, color, children}) {
    return <div className="card h-100">
        <div className="card-body">
            <div className={"text-" + color + " mb-2 fs-4"}>{icon}</div>
            <div className="text-muted small">{label}</div>
            <div className="display-4 fw-bold">{value}</div>
            {children}
        </div>
    </div>;
}