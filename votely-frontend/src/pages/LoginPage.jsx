import { useRef, useState } from "react";
import { useNavigate } from "react-router";
import { useAuthContext } from "../context/AuthContextProvider.jsx";
import { logIn, registerUser } from "../api/VotelyApi.js";

export default function LoginPage() {
    const { setAuth } = useAuthContext();
    const navigate = useNavigate();
    const [mode, setMode] = useState("login");

    const usernameRef = useRef(null);
    const passwordRef = useRef(null);

    async function handleLogin() {
        const username = usernameRef.current.value;
        const password = passwordRef.current.value;
        if (!username || !password) return;
        try {
            const user = await logIn({ username, password });
            setAuth({ loggedIn: true, username, password, roles: user.roles });
            navigate("/polls");
        } catch {
            // VotelyApi already triggered the error toast; nothing else to do here
        }
    }

    async function handleRegister() {
        const username = usernameRef.current.value;
        const password = passwordRef.current.value;
        if (!username || !password) return;
        try {
            await registerUser({ username, password, roles: ["USER"] });
            // After successful registration, log them in automatically
            const user = await logIn({ username, password });
            setAuth({ loggedIn: true, username, password, roles: user.roles });
            navigate("/polls");
        } catch {
            // Error already shown
        }
    }

    return (
        <article className="mx-auto" style={{ maxWidth: "400px" }}>
            <ul className="nav nav-tabs mb-3">
                <li className="nav-item">
                    <button
                        className={"nav-link " + (mode === "login" ? "active" : "")}
                        onClick={() => setMode("login")}>Log in</button>
                </li>
                <li className="nav-item">
                    <button
                        className={"nav-link " + (mode === "register" ? "active" : "")}
                        onClick={() => setMode("register")}>Register</button>
                </li>
            </ul>
            <div className="mb-3">
                <label htmlFor="username" className="form-label">Username</label>
                <input id="username" type="text" className="form-control" ref={usernameRef}/>
            </div>
            <div className="mb-3">
                <label htmlFor="password" className="form-label">Password</label>
                <input id="password" type="password" className="form-control" ref={passwordRef}/>
            </div>
            <div className="d-grid">
                {mode === "login"
                    ? <button className="btn btn-primary" onClick={handleLogin}>Log in</button>
                    : <button className="btn btn-primary" onClick={handleRegister}>Register</button>}
            </div>
        </article>
    );
}