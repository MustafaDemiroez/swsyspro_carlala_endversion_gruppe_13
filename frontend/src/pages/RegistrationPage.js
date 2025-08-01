import axios from "axios";
import React, { useState } from 'react';
import { FaEye, FaEyeSlash } from 'react-icons/fa';
import '../styles/RegistrationPage.css';
import logo from '../assets/Carcala-Logo.jpg';

const RegistrationPage = () => {
    const [formData, setFormData] = useState({
        vorname: '',
        nachname: '',
        email: '',
        persoNr: '',
        fuehrerscheinNr: '',
        telefonNr: '',
        passwort: '',
        confirmPassword: '',
    });

    const [showPassword, setShowPassword] = useState(false);
    const [showConfirmPassword, setShowConfirmPassword] = useState(false);

    const handleChange = (e) => {
        const { name, value } = e.target;
        setFormData(prev => ({ ...prev, [name]: value }));
    };

    const handleSubmit = async (e) => {
        e.preventDefault();

        console.log('handleSubmit called');

        if (formData.passwort !== formData.confirmPassword)
        {
            alert("Passwörter stimmen nicht überein.");
            return;
        }

        try {
            const response = await axios.post('http://localhost:8080/auth/registrierung', {
                email: formData.email,
                passwort: formData.passwort,
                vorname: formData.vorname,
                nachname: formData.nachname,
                fuehrerscheinNr: formData.fuehrerscheinNr,
                persoNr: formData.persoNr,
                telefonNr: formData.telefonNr
            });

            console.log('Registrierung erfolgreich:', response.data);
            alert('Registrierung erfolgreich!');
        } catch (error) {
            console.error('Fehler bei der Registrierung:', error);
            if (error.response) {
                alert(`Fehler: ${error.response.data}`);
            } else {
                alert("Ein unerwarteter Fehler ist aufgetreten.");
            }
        }
    };

    return (
        <div className="registration-container">
            <div className="logo-box">
                <img src={logo} alt="" className="bigLogo"/>
                <h1> Noch keinen Account? </h1>
                <h2> Mit Carcalero Carcala kommst du überall hin zum besten Preis. Erstelle dir nur einen Account und du kannst sofort auf unser riesiges Netz aus
                    Fahrzeugen und Abholstationen zugreifen und bist immer und überall mobil. </h2>
            </div>

            <div className="registration-box">
                <h2 className="registration-title">Registrieren</h2>
                <div className="registration-order">
                    <form className="registration-form" onSubmit={handleSubmit}>
                        <div className="form-group">
                            <label htmlFor="vorname">Vorname</label>
                            <input
                                type="text"
                                id="vorname"
                                name="vorname"
                                value={formData.vorname}
                                onChange={handleChange}
                                required
                                placeholder="Max"
                            />
                        </div>

                        <div className="form-group">
                            <label htmlFor="nachname">Nachname</label>
                            <input
                                type="text"
                                id="nachname"
                                name="nachname"
                                value={formData.nachname}
                                onChange={handleChange}
                                required
                                placeholder="Mustermann"
                            />
                        </div>

                        <div className="form-group">
                            <label htmlFor="email">E-Mail</label>
                            <input
                                type="email"
                                id="email"
                                name="email"
                                value={formData.email}
                                onChange={handleChange}
                                required
                                placeholder="name@example.com"
                            />
                        </div>

                        <div className="form-group">
                            <label htmlFor="persoNr">Personalausweisnummer</label>
                            <input
                                type="text"
                                id="persoNr"
                                name="persoNr"
                                value={formData.persoNr}
                                onChange={handleChange}
                                required
                            />
                        </div>

                        <div className="form-group">
                            <label htmlFor="fuehrerscheinNr">Führerscheinausweisnummer</label>
                            <input
                                type="text"
                                id="fuehrerscheinNr"
                                name="fuehrerscheinNr"
                                value={formData.fuehrerscheinNr}
                                onChange={handleChange}
                                required
                            />
                        </div>

                        <div className="form-group">
                            <label htmlFor="telefonNr">Telefonnummer</label>
                            <input
                                type="tel"
                                id="telefonNr"
                                name="telefonNr"
                                value={formData.telefonNr}
                                onChange={handleChange}
                                required
                            />
                        </div>

                        <div className="form-group password-group">
                            <label htmlFor="passwort">Passwort</label>
                            <div className="password-wrapper">
                                <input
                                    type={showPassword ? 'text' : 'password'}
                                    id="passwort"
                                    name="passwort"
                                    value={formData.passwort}
                                    onChange={handleChange}
                                    required
                                    placeholder="••••••••"
                                />
                                <button
                                    type="button"
                                    className="toggle-password"
                                    onClick={() => setShowPassword(prev => !prev)}
                                    aria-label="Passwort anzeigen/verbergen"
                                >
                                    {showPassword ? <FaEyeSlash /> : <FaEye />}
                                </button>
                            </div>
                        </div>

                        <div className="form-group password-group">
                            <label htmlFor="confirmPassword">Passwort bestätigen</label>
                            <div className="password-wrapper">
                                <input
                                    type={showConfirmPassword ? 'text' : 'password'}
                                    id="confirmPassword"
                                    name="confirmPassword"
                                    value={formData.confirmPassword}
                                    onChange={handleChange}
                                    required
                                    placeholder="••••••••"
                                />
                                <button
                                    type="button"
                                    className="toggle-password"
                                    onClick={() => setShowConfirmPassword(prev => !prev)}
                                    aria-label="Passwort anzeigen/verbergen"
                                >
                                    {showConfirmPassword ? <FaEyeSlash /> : <FaEye />}
                                </button>
                            </div>
                        </div>
                        <button type="submit" className="registration-button" onClick={() => console.log("Button clicked")}>Registrieren</button>
                    </form>
                </div>
                <p className="login-link">
                    Bereits registriert? <a href="/auth/login">Zum Login</a>
                </p>
            </div>
        </div>
    );
};

export default RegistrationPage;
