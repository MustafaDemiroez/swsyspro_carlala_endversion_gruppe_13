import React from 'react';
import '../styles/NotFoundPage.css';

const NotFoundPage = () => {
    return (
        <div className="not-found-container">
            <h1>404</h1>
            <p>Die Seite konnte nicht gefunden werden.</p>
            <a href="/" className="home-link">Zurück zur Startseite</a>
        </div>
    );
};

export default NotFoundPage;
