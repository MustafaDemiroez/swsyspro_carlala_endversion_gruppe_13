import React, { useEffect, useState } from 'react';
import { useAuth } from '../utils/AuthContext';
import axiosInstance from '../utils/axiosInstance';
import '../styles/ProfilePage.css';

export default function ProfilePage(url, config) {
    const { token, logout } = useAuth();
    const [activeTab, setActiveTab] = useState('profile');

    const [userData, setUserData] = useState(null);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState(null);
    const [formData, setFormData] = useState({});
    const [passwords, setPasswords] = useState({ oldPassword: "", newPassword: "" });

    const [reservations, setReservations] = useState([]);
    const [reservationsLoading, setReservationsLoading] = useState(false);
    const [reservationsError, setReservationsError] = useState(null);
    const [editingReservation, setEditingReservation] = useState(null);
    const [modalData, setModalData] = useState({
        startDate: "",
        endDate: "",
        abholOrt: "",
        abgabeOrt: ""
    });

    useEffect(() => {
        if (!token) return;

        const fetchProfile = async () => {
            try {
                const response = await axiosInstance.get('/profil');
                setUserData(response.data);
                setFormData({
                    vorname: response.data.vorname || "",
                    nachname: response.data.nachname || "",
                    email: response.data.email || "",
                    telefonNr: response.data.telefonNr || "",
                    fuehrerscheinNr: response.data.fuehrerscheinNr || "",
                    persoNr: response.data.persoNr || ""
                });
            } catch (err) {
                console.error(err);
                setError(err.response?.data?.message || "Fehler beim Laden des Profils");
            } finally {
                setLoading(false);
            }
        };

        fetchProfile();
    }, [token]);

    const fetchReservations = async () => {
        setReservationsLoading(true);
        setReservationsError(null);
        try {
            let endpoint = '/reservierung';
            if (userData?.nutzerArt === 'MITARBEITER') {
                endpoint = '/mitarbeiter/reservierungen';
            }
            const response = await axiosInstance.get(endpoint);
            setReservations(response.data);
        } catch (err) {
            console.error(err);
            setReservationsError(err.response?.data?.message || "Fehler beim Laden der Reservierungen");
        } finally {
            setReservationsLoading(false);
        }
    };

    useEffect(() => {
        if (activeTab === 'reservations' && reservations.length === 0 && token) {
            fetchReservations();
        }
    }, [activeTab, token, userData]);

    const openEditModal = (reservation) => {
        setEditingReservation(reservation);
        setModalData({
            startDate: new Date(reservation.startZeit).toISOString().substring(0,10),
            endDate: new Date(reservation.endZeit).toISOString().substring(0,10),
            abholOrt: reservation.abholOrt,
            abgabeOrt: reservation.abgabeOrt
        });
    };

    const closeEditModal = () => {
        setEditingReservation(null);
        setModalData({});
    };

    const handleModalChange = (e) => {
        setModalData({ ...modalData, [e.target.name]: e.target.value });
    };

    const handleUpdateReservation = async () => {

        const now = new Date();

        if (new Date(modalData.startDate) < now.setHours(0, 0, 0, 0)) {
            alert("Das Startdatum darf nicht in der Vergangenheit liegen.");
            return;
        }

        if (new Date(modalData.startDate) >= new Date(modalData.endDate)) {
            alert("Das Startdatum muss vor dem Enddatum liegen.");
            return;
        }

        console.log(new Date(modalData.startDate).getTime()+
            new Date(modalData.endDate).getTime()+
            modalData.abholOrt+
            modalData.abgabeOrt+
            editingReservation.reservierungId);

        try {
            await axiosInstance.post(`/reservierung/update`, {
                reservierungsDaten: {
                    startZeit: new Date(modalData.startDate).getTime(),
                    endZeit: new Date(modalData.endDate).getTime(),
                    abholOrt: modalData.abholOrt,
                    abgabeOrt: modalData.abgabeOrt
                },
                reservierungId: editingReservation.reservierungId
            });
            alert("Reservierung aktualisiert!");
            setEditingReservation(null);
            fetchReservations();
        } catch (err) {
            console.error(err);
            alert("Fehler beim Aktualisieren.");
        }
    };

    const handleDeleteReservation = async (reservierungId) => {
        if (!window.confirm("Möchtest du diese Reservierung wirklich stornieren?")) return;
        try {
            const response = await axiosInstance.delete('/reservierung/loeschen', {
                headers: {
                    'Content-Type': 'application/json'
                },
                data: reservierungId
            });
            alert(response.data);
            await fetchReservations();
        } catch (err) {
            console.error(err);
            alert("Fehler beim Löschen.");
        }
    };

    const handleInputChange = (e) => {
        setFormData({ ...formData, [e.target.name]: e.target.value });
    };

    const handlePasswordChange = (e) => {
        setPasswords({ ...passwords, [e.target.name]: e.target.value });
    };

    const handleSaveChanges = async () => {
        if (!passwords.oldPassword) {
            alert("Bitte gib dein aktuelles Passwort ein, um Änderungen zu speichern.");
            return;
        }

        try {
            await axiosInstance.post('/profil/update', {
                passwortAlt: passwords.oldPassword,
                nutzerPasswort: passwords.newPassword || "",
                email: formData.email,
                vorname: formData.vorname,
                nachname: formData.nachname,
                telefonNr: formData.telefonNr,
                fuehrerscheinNr: formData.fuehrerscheinNr,
                persoNr: formData.persoNr
            });

            alert("Daten erfolgreich aktualisiert.");
            setPasswords({ oldPassword: "", newPassword: "" });
        } catch (err) {
            console.error(err);
            if (err.response.status === 403)
            {
                alert("Falsches Passwort. Bitte überprüfe dein aktuelles Passwort.");
            }
            else
            {
                alert("Fehler beim Speichern: " + (err.response.data?.message || `Server antwortete mit Status ${err.response.status}`));
            }

        }
    };

    const handleDeleteAccount = async () => {
        const firstConfirm = window.confirm("Bist du sicher, dass du dein Konto löschen möchtest?");
        if (!firstConfirm) return;

        try {
            await axiosInstance.delete('/profil/loeschen', {
                data: { passwort: passwords.oldPassword }
            });
            alert("Dein Konto wurde gelöscht.");
            logout();
        } catch (err) {
            console.error(err);
            if (err.response.status === 400)
            {
                alert("Falsches Passwort. Bitte überprüfe dein aktuelles Passwort.");
            }
            else if (err.response.status === 403)
            {
                alert("Falsches Passwort. Bitte überprüfe dein aktuelles Passwort.");
            }
            else {
                alert("Fehler beim Löschen des Kontos: " + (err.response?.data?.message || ""));
            }
        }
    };

    if (!token) {
        return (
                <div className="page-wrapper">
                      <div className="not-logged-in">
                        <h1>Du bist nicht eingeloggt</h1>
                        <p>Um dein Profil zu sehen, musst du dich erst anmelden.</p>
                        <a href="/auth/login">Jetzt einloggen</a>
                    </div>
                </div>
            );
    }

    if (loading) {
        return (
            <div className="page-wrapper">
                <div className="not-logged-in">
                    <h1>Laden</h1>
                    <p>Lade deine Profildaten...</p>
                </div>
            </div>
        );
    }

    if (error) {
        return (
            <div className="page-wrapper">
                <div className="not-logged-in">
                    <h1>Fehler</h1>
                    <p style={{ color: 'red' }}>{error}</p>
                </div>
            </div>
        );
    }

    return (
        <div className="profile-container">
            <div className="tab-header">
                <button
                    className={`tab-button ${activeTab === 'profile' ? 'active' : ''}`}
                    onClick={() => setActiveTab('profile')}
                >
                    Mein Profil
                </button>
                <button
                    className={`tab-button ${activeTab === 'reservations' ? 'active' : ''}`}
                    onClick={() => setActiveTab('reservations')}
                >
                    {userData.nutzerArt === 'MITARBEITER' ? 'Alle Reservierungen' : 'Meine Reservierungen'}{/*reservationTabLabel()*/}
                </button>
            </div>

            {activeTab === 'profile' && (
                <div className="profile-card">
                    <div className="profile-avatar">
                        <span>{userData.vorname?.charAt(0)}</span>
                    </div>

                    <div className="profile-form">
                        <div className="form-grid">
                            <label>Vorname:
                                <input name="vorname" value={formData.vorname} onChange={handleInputChange} />
                            </label>
                            <label>Nachname:
                                <input name="nachname" value={formData.nachname} onChange={handleInputChange} />
                            </label>
                            <label>E-Mail:
                                <input name="email" value={formData.email} onChange={handleInputChange} />
                            </label>
                            <label>Telefon:
                                <input name="telefonNr" value={formData.telefonNr} onChange={handleInputChange} />
                            </label>
                            <label>Führerschein Nr:
                                <input name="fuehrerscheinNr" value={formData.fuehrerscheinNr} onChange={handleInputChange} />
                            </label>
                            <label>Perso Nr:
                                <input name="persoNr" value={formData.persoNr} onChange={handleInputChange} />
                            </label>
                            <label>Altes Passwort:
                                <input type="password" name="oldPassword" value={passwords.oldPassword} onChange={handlePasswordChange} />
                            </label>
                            <label>Neues Passwort:
                                <input type="password" name="newPassword" value={passwords.newPassword} onChange={handlePasswordChange} />
                            </label>

                            <button onClick={handleSaveChanges}>Änderungen speichern</button>
                            <button onClick={handleDeleteAccount} style={{ background: 'red', color: 'white' }}>
                                Konto löschen
                            </button>
                            <button onClick={logout}>
                                Abmelden
                            </button>
                        </div>
                    </div>
                </div>
            )}

            {activeTab === 'reservations' && (
                <div className="reservations-placeholder">
                    {reservationsLoading && <p>Lade {userData?.nutzerArt === 'MITARBEITER' ? 'alle Reservierungen...' : 'deine Reservierungen...'}</p>}
                    {reservationsError && <p style={{ color: 'red' }}>Fehler: {reservationsError}</p>}
                    {!reservationsLoading && !reservationsError && (
                        <>
                            {userData.nutzerArt === 'MITARBEITER' ? (
                                reservations.length > 0 ? (
                                    reservations
                                        .filter((nutzer) => nutzer.nutzerArt !== 'MITARBEITER')
                                        .map((nutzer, nutzerIndex) => (
                                        <div key={nutzer.nutzerId} className="user-reservation-block">
                                            <h2>{nutzer.vorname} {nutzer.nachname} ({nutzer.email})</h2>
                                            {nutzer.nutzerReservierungsListe.length > 0 ? (
                                                nutzer.nutzerReservierungsListe.map((res, resIndex) => (
                                                    <div key={res.reservierungId} className="reservation-card">
                                                        <h4>Reservierung #{resIndex + 1}</h4>
                                                        <p><strong>Fahrzeug:</strong> {res.fahrzeug.marke} {res.fahrzeug.modell}</p>
                                                        <p><strong>Abholung:</strong> {res.abholOrt}</p>
                                                        <p><strong>Abgabe:</strong> {res.abgabeOrt}</p>
                                                        <p><strong>Von:</strong> {new Date(res.startZeit).toLocaleString()}</p>
                                                        <p><strong>Bis:</strong> {new Date(res.endZeit).toLocaleString()}</p>

                                                        <div className="reservation-actions">
                                                            <button style={{padding:"15px 10px"}}
                                                                    onClick={() => openEditModal({ ...res, fahrzeugId: res.fahrzeug.fahrzeugId })}>
                                                                Reservierung bearbeiten
                                                            </button>
                                                            <button style={{background: "red", color: "white", padding:"15px"}}
                                                                    onClick={() => handleDeleteReservation(res.reservierungId)}>
                                                                Reservierung stornieren
                                                            </button>
                                                        </div>
                                                    </div>
                                                ))
                                            ) : (
                                                <p>Keine Reservierungen.</p>
                                            )}
                                        </div>
                                    ))
                                ) : (
                                    <p>Es liegen aktuell keine Reservierungen vor.</p>
                                )
                            ) : (
                                reservations.map((res, index) => (
                                    <div key={index} className="reservation-card">
                                        <h3>Reservierung #{index + 1}</h3>
                                        <p><strong>Fahrzeug:</strong> {res.fahrzeug.marke} {res.fahrzeug.modell}</p>
                                        <p><strong>Abholung:</strong> {res.abholOrt}</p>
                                        <p><strong>Abgabe:</strong> {res.abgabeOrt}</p>
                                        <p><strong>Von:</strong> {new Date(res.startZeit).toLocaleString()}</p>
                                        <p><strong>Bis:</strong> {new Date(res.endZeit).toLocaleString()}</p>

                                        <div className="reservation-actions">
                                            <button style={{padding:"15px 10px"}}
                                                    onClick={() => openEditModal(res)}>Reservierung bearbeiten</button>
                                            <button style={{background: "red", color: "white", padding:"15px"}}
                                                    onClick={() => handleDeleteReservation(res.reservierungId)}>
                                                Reservierung stornieren
                                            </button>
                                        </div>
                                    </div>
                                ))
                            )}
                        </>
                    )}
                </div>
            )}

            {editingReservation && (
                <div className="modal-overlay">
                    <div className="modal-content">
                        <h2>Reservierung bearbeiten</h2>
                        <label>
                            Startdatum:
                            <input
                                type="date"
                                name="startDate"
                                value={modalData.startDate}
                                onChange={handleModalChange}
                            />
                        </label>
                        <label>
                            Enddatum:
                            <input
                                type="date"
                                name="endDate"
                                value={modalData.endDate}
                                onChange={handleModalChange}
                            />
                        </label>
                        <label>
                            Abholort:
                            <select
                                name="abholOrt"
                                value={modalData.abholOrt}
                                onChange={handleModalChange}
                            >
                                <option value="BREMEN">Bremen</option>
                                <option value="BERLIN">Berlin</option>
                                <option value="HANNOVER">Hannover</option>
                            </select>
                        </label>
                        <label>
                            Abgabeort:
                            <select
                                name="abgabeOrt"
                                value={modalData.abgabeOrt}
                                onChange={handleModalChange}
                            >
                                <option value="BREMEN">Bremen</option>
                                <option value="BERLIN">Berlin</option>
                                <option value="HANNOVER">Hannover</option>
                            </select>
                        </label>
                        <div className="modal-buttons">
                            <button onClick={handleUpdateReservation}>Speichern</button>
                            <button onClick={closeEditModal}>Abbrechen</button>
                        </div>
                    </div>
                </div>
            )}
        </div>
    );
}