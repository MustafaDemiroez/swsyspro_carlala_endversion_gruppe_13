import React, { useState } from 'react';
import axios from '../utils/axiosInstance';
import { FaEye, FaEyeSlash } from 'react-icons/fa'; // <--- Icon Import
import '../styles/LoginPage.css';
import car from '../assets/new-car-stock-photos.jpg';

const LoginPage = () => {
    const [email, setEmail] = useState('');
    const [password, setPassword] = useState('');
    const [showPassword, setShowPassword] = useState(false);

    const handleSubmit = async (e) => {
        e.preventDefault();

        const loginData = {
            email: email,
            passwort: password,
        };

        try {
            const response = await axios.post('/auth/login', loginData, {
                headers: {
                    'Content-Type': 'application/json',
                },
                responseType: 'text',
            });

            const token = response.data;
            localStorage.setItem('jwtToken', token);
            console.log('Login erfolgreich. Token gespeichert:', token);
            window.location.href = '/profil';

        } catch (error) {
            console.error('Login fehlgeschlagen:', error);
            alert('Login fehlgeschlagen. Bitte überprüfe deine Eingaben.');
        }
    };

    return (
        <div className="login-container">
            <div className="login-content">
                <div className="login-box">
                    <h2 className="login-title">Login</h2>
                    <form onSubmit={handleSubmit} className="login-form">
                        <div className="form-group">
                            <label htmlFor="email">E-Mail</label>
                            <input
                                type="email"
                                id="email"
                                required
                                value={email}
                                onChange={(e) => setEmail(e.target.value)}
                                placeholder="name@example.com"
                            />
                        </div>

                        <div className="form-group password-group">
                            <label htmlFor="password">Passwort</label>
                            <div className="password-wrapper">
                                <input
                                    type={showPassword ? 'text' : 'password'}
                                    id="password"
                                    required
                                    value={password}
                                    onChange={(e) => setPassword(e.target.value)}
                                    placeholder="••••••••"
                                />
                                <button
                                    type="button"
                                    className="toggle-password"
                                    onClick={() => setShowPassword(!showPassword)}
                                    aria-label="Passwort anzeigen/verbergen"
                                >
                                    {showPassword ? <FaEyeSlash /> : <FaEye />}
                                </button>
                            </div>
                        </div>

                        <button type="submit" className="login-button">Einloggen</button>
                    </form>

                    <p className="register-link">
                        Noch keinen Account? <a href="/auth/registrierung">Registrieren</a>
                    </p>
                </div>

                <div className="login-rechts">
                    <img src={car} alt="" className="promo-image"/>
                    <h2> Egal, ob Gelegenheitsfahrer oder jeden Tag zu Arbeit </h2>
                    <h2> Wir haben den perfekten Tarif, der genau zu dir passt. Schau bei unseren <a href="/tarife">Tarifen</a> vorbei und finde
                     deinen Wunschtarif. </h2>
                </div>
            </div>
        </div>
    );
};

export default LoginPage;
