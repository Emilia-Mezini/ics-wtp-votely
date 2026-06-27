import { StrictMode } from 'react';
import { createRoot } from 'react-dom/client';
import { BrowserRouter } from 'react-router';
import 'bootstrap/dist/css/bootstrap.min.css';
import 'bootstrap/dist/js/bootstrap.bundle.min.js';
import AuthContextProvider from './context/AuthContextProvider.jsx';
import ErrorContextProvider from './context/ErrorContextProvider.jsx';
import VotelyFrontend from './VotelyFrontend.jsx';
import './style/style.css';

createRoot(document.body).render(
    <StrictMode>
        <AuthContextProvider>
            <ErrorContextProvider>
                <BrowserRouter>
                    <VotelyFrontend />
                </BrowserRouter>
            </ErrorContextProvider>
        </AuthContextProvider>
    </StrictMode>
);