import React from 'react';
import { Link } from 'react-router-dom';
import '../styles/Header.css';
import smallHeader from '../assets/icon_small.PNG';

const Header = () => {
    return (
        <header className="main-header">
            <div className="header-container">
                <div className="logo">
                    <Link to="/">
                        <img src={smallHeader} alt="" className="smallIcon"/>
                        <span>Carcala Carsharing</span>
                    </Link>
                </div>
                <nav className="nav-links">
                    <Link to="/">Start</Link>
                    <Link to="/auth/login">Login</Link>
                    <Link to="/auth/registrierung">Registrieren</Link>
                    <Link to="/reservation">Reservierungen</Link>
                    <Link to="/tarife">Tarife</Link>
                    <Link to="/profil">Profil</Link>
                </nav>
            </div>
        </header>
    );
};

export default Header;
