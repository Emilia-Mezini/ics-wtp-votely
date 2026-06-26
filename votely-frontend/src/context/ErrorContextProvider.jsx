import {createContext, useContext, useEffect, useState} from "react";
import {registerErrorHandler} from "../api/VotelyApi.js";

const ErrorContext = createContext({visible: false, errorMessage: ""});

export function useErrorContext() {
    return useContext(ErrorContext);
}

export default function ErrorContextProvider({children}) {
    const [visible, setVisible] = useState(false)
    const [errorMessage, setErrorMessage] = useState(undefined);

    let currentTimeout = undefined;

    function showErrorMessage(message) {
        setErrorMessage(message);
        setVisible(true);
        if (currentTimeout) {
            clearTimeout(currentTimeout);
        }
        currentTimeout = setTimeout(() => {
            setVisible(false);
        }, 8000);
    }

    useEffect(() => {
        registerErrorHandler(showErrorMessage);
    }, []);

    return <ErrorContext value={{visible, errorMessage}}>
        {children}
    </ErrorContext>;
}