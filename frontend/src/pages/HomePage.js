import React from 'react';
import { Link } from 'react-router-dom';
import '../styles/HomePage.css';


const HomePage = () => {
    return (
        <div className="homepage-container">
            <div className="bg-hell">

                <div className="hero-section">
                    <h1>Teile Autos. Nicht Kosten.</h1>
                    <p>Willkommen bei <strong>Carcala Carsharing</strong> – deinem Carsharing-Service für flexible Mobilität in deiner Stadt.</p>
                    <Link to="/auth/registrierung" className="cta-button">
                        Jetzt registrieren
                    </Link>
                    <Link to="/tarife" className="cta-button">
                        Mehr zu unseren Tarifen
                    </Link>
                </div>

                <div className="WaveDivider">
                    <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 1440 320" preserveAspectRatio="xMidYMid slice" style={{ width: '100%', height: '100%' }}>
                        <path fill="#f5eedb" fill-opacity="1"
                        d="M0,32L60,42.7C120,53,240,75,360,96C480,117,600,139,720,128C840,117,960,75,1080,69.3C1200,64,1320,96,1380,112L1440,128L1440,320L1380,320C1320,320,1200,320,1080,320C960,320,840,320,720,320C600,320,480,320,360,320C240,320,120,320,60,320L0,320Z"
                        > </path>
                    </svg>
                </div>
            </div>

            <div className="bg-dunkel">
                <div className="features-section">
                    <h2>Warum Carcala?</h2>
                    <div className="features-grid">
                        <div className="feature-box">
                            <h3>Flexibel</h3>
                            <p>Nutze ein Auto, wann du es brauchst – ohne Verpflichtungen.</p>
                        </div>
                        <div className="feature-box">
                            <h3>Nachhaltig</h3>
                            <p>Weniger Autos = weniger CO₂. Teile dein Fahrzeug mit anderen.</p>
                        </div>
                        <div className="feature-box">
                            <h3>Einfach</h3>
                            <p>App öffnen, Auto buchen, losfahren – so einfach ist Carsharing.</p>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    );
};

export default HomePage;
