import { StrictMode } from 'react';
import { createRoot } from 'react-dom/client';
import 'bootstrap/dist/css/bootstrap.min.css';
import 'bootstrap/dist/js/bootstrap.bundle.min.js';
import VotelyFrontend from './VotelyFrontend.jsx';

createRoot(document.body).render(
    <StrictMode>
        <VotelyFrontend />
    </StrictMode>
);
