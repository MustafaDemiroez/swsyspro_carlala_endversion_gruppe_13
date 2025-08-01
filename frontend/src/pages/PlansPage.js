import React, { useEffect, useState } from 'react';
import axiosInstance from '../utils/axiosInstance';
import { useAuth } from '../utils/AuthContext';
import '../styles/PlansPage.css';
import { useNavigate } from 'react-router-dom';

const PlansPage = () => {
    const navigate = useNavigate();
    const { role, currentTarif, setCurrentTarif } = useAuth();
    const [tarife, setTarife] = useState([]);

    const tarifTypen = ["BASIC", "KLASSIK", "PREMIUM"];
    const [newTarif, setNewTarif] = useState({
        tarifArt: '', tarifName: '', basisBetrag: '', studenZuschlag: '', kilometerZuschlag: ''
    });
    const [tarifToDelete, setTarifToDelete] = useState('');
    const [errorMessage, setErrorMessage] = useState('');

    useEffect(() => {
        fetchTarife();
    }, []);

    const fetchTarife = async () => {
        try {
            const res = await axiosInstance.get('/tarife/auswahl');
            setTarife(res.data);
        } catch (err) {
            console.error("Fehler beim Laden der Tarife:", err);
        }
    };

    const handleCreateTarif = async () => {

        if (!newTarif.tarifArt || !newTarif.tarifName || !newTarif.basisBetrag || !newTarif.studenZuschlag || !newTarif.kilometerZuschlag) {
            setErrorMessage("Bitte fülle alle Felder aus.");
            return;
        }
        try {
            await axiosInstance.post('/mitarbeiter/tarif/neu', newTarif);
            alert("Tarif erfolgreich erstellt.");
            fetchTarife();
            setNewTarif({ tarifArt: '', tarifName: '', basisBetrag: '', studenZuschlag: '', kilometerZuschlag: '' });
            setErrorMessage('');
        } catch (err) {
            console.error("Fehler beim Erstellen:", err);
            alert("Fehler beim Erstellen des Tarifs.");
        }
    };

    const handleDeleteTarif = async () => {
        try {
            await axiosInstance.delete('/mitarbeiter/tarif/loeschen', {
                data: {tarifArt: tarifToDelete}
            });
            alert("Tarif erfolgreich gelöscht.");
            fetchTarife();
            setTarifToDelete('');
        } catch (err) {
            console.error("Fehler beim Löschen:", err);
            alert("Fehler beim Löschen des Tarifs.");
        }
    };

    const handleSelectTarif = async (tarifArt) => {
        try {
            await axiosInstance.post('/tarife/auswahl', { tarifArt });
            alert(`Tarif ${tarifArt} wurde gewählt.`);
            const res = await axiosInstance.get('/profil');
            const profil = res.data;
            setCurrentTarif(profil.tarifArt || null);
        } catch (err) {
            console.error("Fehler beim Speichern des Tarifs:", err);
            alert("Fehler beim Speichern des Tarifs.");
        }
    };

    const tarifRank = { KLASSIK: 1, BASIC: 2, PREMIUM: 3 };

    const getButtonLabel = (tarifArt) => {
        if (currentTarif === tarifArt) return "Tarif gewählt";
        if (!currentTarif || !tarifRank[currentTarif]) return "Tarif auswählen";
        if (!tarifRank[tarifArt]) return "Tarif auswählen";

        return tarifRank[tarifArt] > tarifRank[currentTarif] ? "Tarif upgraden" : "Tarif wechseln";
    };

    return (
        <div className="plans-container">
            <h1 className="plans-title">Unsere Tarife</h1>
            <p className="plans-subtitle">Wähle den Tarif, der am besten zu deinem Fahrstil passt.</p>
            <div className="plans-grid">
                {tarife.map((tarif) => (
                    <div key={tarif.tarifId} className="plan-card">
                        <h2>{tarif.tarifName}</h2>
                        <p className="price">{(tarif.basisBetrag / 100).toFixed(2)} €/Monat</p>
                        <ul>
                            <li>Basisbetrag: {(tarif.basisBetrag / 100).toFixed(2)} €</li>
                            <li>Stunden: {(tarif.studenZuschlag / 100).toFixed(2)} €/h</li>
                            <li>Kilometer: {(tarif.kilometerZuschlag / 100).toFixed(2)} €/km</li>
                        </ul>
                        <button
                            className="plan-select-button"
                            onClick={() => {
                                if (!role) {
                                    navigate("/auth/registrierung");

                                } else if (role !== "MITARBEITER") {
                                    handleSelectTarif(tarif.tarifArt);
                                }
                            }}
                            disabled={role === "MITARBEITER" || currentTarif === tarif.tarifArt}
                        >
                            {!role
                                ? "Jetzt registrieren"
                                : currentTarif === tarif.tarifArt
                                    ? "Tarif gewählt"
                                    : getButtonLabel(tarif.tarifArt)
                            }
                        </button>
                    </div>
                ))}
            </div>

            {role === "MITARBEITER" && (
                <div className="plans-admin-section">
                    <h3>Mitarbeiterbereich</h3>
                    <div className="admin-form">

                        <h4>Tarif erstellen</h4>
                        {errorMessage && <p style={{ color: 'red' }}>{errorMessage}</p>}
                        <select value={newTarif.tarifArt}
                                onChange={e => setNewTarif({ ...newTarif, tarifArt: e.target.value })}>
                            <option value="">TarifArt auswählen</option>
                            {tarifTypen.map(typ => (
                                <option key={typ} value={typ}>{typ}</option>
                            ))}
                        </select>
                        <input type="text" placeholder="TarifName" value={newTarif.tarifName}
                               onChange={e => setNewTarif({ ...newTarif, tarifName: e.target.value })} />
                        <input type="number" placeholder="BasisBetrag (ct)" value={newTarif.basisBetrag}
                               onChange={e => setNewTarif({ ...newTarif, basisBetrag: e.target.value })} />
                        <input type="number" placeholder="StundenZuschlag (ct)" value={newTarif.studenZuschlag}
                               onChange={e => setNewTarif({ ...newTarif, studenZuschlag: e.target.value })} />
                        <input type="number" placeholder="KilometerZuschlag (ct)" value={newTarif.kilometerZuschlag}
                               onChange={e => setNewTarif({ ...newTarif, kilometerZuschlag: e.target.value })} />
                        <button className="admin-button create" onClick={handleCreateTarif}>Tarif erstellen</button>
                    </div>

                    <div className="admin-form">
                        <h4>Tarif löschen</h4>
                        <select style={{ gridColumn: '1 / -1' }} value={tarifToDelete} onChange={e => setTarifToDelete(e.target.value)}>
                            <option value="">Tarif auswählen</option>
                            {tarife.map(t => (
                                <option key={t.tarifId} value={t.tarifArt}>
                                    {t.tarifName} ({t.tarifArt})
                                </option>
                            ))}
                        </select>
                        <button className="admin-button delete" onClick={handleDeleteTarif}>Tarif löschen</button>
                    </div>
                </div>
            )}
        </div>
    );
};

export default PlansPage;
