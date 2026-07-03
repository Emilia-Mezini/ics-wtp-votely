import { currentAuth } from "../context/AuthContextProvider.jsx";

const ROOT = window.location.protocol + "//" + window.location.hostname + ":8080";

let errorHandler = null;

export function registerErrorHandler(handler) {
    errorHandler = handler;
}


export async function logIn(credentials) {
    return apiFetch(ROOT + "/users/current",
        { headers: authorizedAs(credentials) });
}

export async function registerUser(user) {
    return apiFetch(ROOT + "/users",
        { method: "POST", headers: json(), body: JSON.stringify(user) });
}

export async function getUsers() {
    return apiFetch(ROOT + "/users",
        { headers: authorized() });
}

export async function deleteUser(username) {
    return apiFetch(ROOT + "/users/" + username,
        { method: "DELETE", headers: authorized() });
}


export async function getMyPolls() {
    return apiFetch(ROOT + "/polls",
        { headers: authorized() });
}

export async function getPoll(id) {
    return apiFetch(ROOT + "/polls/" + id,
        { headers: authorized() });
}

export async function createPoll(poll) {
    return apiFetch(ROOT + "/polls",
        { method: "POST", headers: authorizedJson(), body: JSON.stringify(poll) });
}

export async function updatePoll(id, poll) {
    return apiFetch(ROOT + "/polls/" + id,
        { method: "PUT", headers: authorizedJson(), body: JSON.stringify(poll) });
}

export async function deletePoll(id) {
    return apiFetch(ROOT + "/polls/" + id,
        { method: "DELETE", headers: authorized() });
}
export async function getMyStatistics() {
    return apiFetch(ROOT + "/users/me/statistics",
        { headers: authorized() });
}

export async function finishPoll(id) {
    return apiFetch(ROOT + "/polls/" + id + "/finish",
        { method: "PUT", headers: authorized() });
}

export async function invitePoll(id, username) {
    return apiFetch(ROOT + "/polls/" + id + "/invite",
        { method: "POST", headers: authorizedJson(), body: JSON.stringify({ username }) });
}


export async function getPendingPolls() {
    return apiFetch(ROOT + "/polls/pending",
        { headers: authorized() });
}

export async function submitPoll(id, submission) {
    return apiFetch(ROOT + "/polls/" + id + "/submit",
        { method: "POST", headers: authorizedJson(), body: JSON.stringify(submission) });
}


export async function getIndividualResults(id) {
    return apiFetch(ROOT + "/polls/" + id + "/results/individual",
        { headers: authorized() });
}

export async function getAggregateResults(id) {
    return apiFetch(ROOT + "/polls/" + id + "/results/aggregate",
        { headers: authorized() });
}


function json() {
    return { "Content-Type": "application/json" };
}

function authorized() {
    return authorizedAs(currentAuth());
}

function authorizedJson() {
    return { ...authorized(), ...json() };
}

function authorizedAs(auth) {
    return { "Authorization": "Basic " + btoa(auth.username + ":" + auth.password) };
}

async function apiFetch(url, options) {
    try {
        const response = await fetch(url, options);
        if (!response.ok) {
            await extractError(response);
        }
        try {
            return await response.json();
        } catch {
            return {};
        }
    } catch (e) {
        console.error(e);
        if (errorHandler) {
            errorHandler(e.message);
        }
        throw e;
    }
}

async function extractError(response) {
    let message = "Error " + response.status;
    try {
        const serverError = await response.json();
        if (serverError.message) message = serverError.message;
        else if (serverError.error) message = serverError.error;
    } catch {
        // body wasn't JSON, keep status-based message
    }
    throw new Error(message);
}