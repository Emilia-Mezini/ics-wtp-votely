import VotelyNav from "./components/VotelyNav.jsx";
import VotelyRoutes from "./routes/VotelyRoutes.jsx";
import ErrorToastContainer from "./components/ErrorToastContainer.jsx";

export default function VotelyFrontend() {
    return (
        <div className="bg-primary bg-opacity-10 min-vh-100">
            <div className="bg-primary">
                <header className="container">
                    <VotelyNav/>
                </header>
            </div>
            <div className="bg-white">
                <main className="container pt-3 pb-4 bg-white">
                    <VotelyRoutes/>
                    <ErrorToastContainer/>
                </main>
            </div>
            <div className="border-top">
                <footer className="container pt-2">
                    <p className="text-muted small">
                        Summer 2026, Web Technology Project (ICS), OTH Regensburg
                    </p>
                </footer>
            </div>
        </div>
    );
}