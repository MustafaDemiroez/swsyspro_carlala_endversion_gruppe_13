import React, { useState, useEffect } from "react";
import { useParams } from "react-router-dom";
import axiosInstance from "../utils/axiosInstance";
import "../styles/NewReservation.css";

const NewReservationForm = ({ carId, onClose }) => {
    const [car, setCar] = useState(null);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState("");

    const [form, setForm] = useState({
        name: "",
        startDate: "",
        startTime: "08:00",
        endDate: "",
        endTime: "18:00",
        abholOrt: "BREMEN",
        abgabeOrt: "BREMEN"
    });

    useEffect(() => {

        axiosInstance.get(`/fahrzeug/${carId}`)
            .then(res => {
                setCar(res.data);
                setLoading(false);
            })
            .catch(err => {
                console.error(err);
                setError("Fahrzeug konnte nicht geladen werden.");
                setLoading(false);
            });

        axiosInstance.get('/profil')
            .then(res => {
                const nutzer = res.data;
                setForm(prev => ({
                    ...prev,
                    name: `${nutzer.vorname} ${nutzer.nachname}`
                }));
            })
            .catch(err => {
                console.error("Profil konnte nicht geladen werden:", err);
            });

    }, [carId]);

    const handleChange = (e) => {
        setForm({ ...form, [e.target.name]: e.target.value });
    };

    const handleSubmit = async (e) => {
        e.preventDefault();

        const startDateTime = new Date(`${form.startDate}T${form.startTime}`);
        const endDateTime = new Date(`${form.endDate}T${form.endTime}`);

        const now = new Date();

        if (new Date(form.startDate) < now.setHours(0, 0, 0, 0)) {
            alert("Das Startdatum darf nicht in der Vergangenheit liegen.");
            return;
        }

        if (new Date(form.startDate) >= new Date(form.endDate)) {
            alert("Das Startdatum muss vor dem Enddatum liegen.");
            return;
        }

        try {

            await axiosInstance.post('/reservierung/erstellen', {
                fahrzeugId: car.fahrzeugId,
                reservierungsDaten: {
                    startZeit: startDateTime.getTime(),
                    endZeit: endDateTime.getTime(),
                    abholOrt: form.abholOrt,
                    abgabeOrt: form.abgabeOrt
                }
            });

            alert(`Reservierung für ${car.marke} ${car.modell} wurde gespeichert!`);
            onClose(true);
        } catch (err) {
            console.error(err);
            alert("Fehler beim Reservieren: " + (err.response?.data?.message || "Unbekannter Fehler"));
        }
    };

    if (loading) return <p>Lade Fahrzeugdaten...</p>;
    if (error) return <p style={{ color: 'red' }}>{error}</p>;
    if (!car) return <p>Fahrzeug nicht gefunden.</p>;

    return (
        <div className="new-reservation">

            <h1>Reservierung für {car.marke} {car.modell}</h1>
            <p>Sitzplätze: {car.sitzPlaetze}</p>
            <p>Preis: {car.preis} €</p>
            <p>Kilometerstand: {car.kilometerStand} km</p>
            <p>Farbe: {car.farbe}</p>
            <p>Schäden: {car.schaeden ? "Ja" : "Nein"}</p>

            <form onSubmit={handleSubmit}>
                <label>
                    Dein Name:
                    <input
                        type="text"
                        name="name"
                        value={form.name}
                        onChange={handleChange}
                        required
                    />
                </label>
                <label>
                    Startdatum:
                    <input
                        type="date"
                        name="startDate"
                        value={form.startDate}
                        onChange={handleChange}
                        required
                    />
                </label>
                <label>
                    Startzeit:
                    <input
                        type="time"
                        name="startTime"
                        value={form.startTime}
                        onChange={handleChange}
                        required
                    />
                </label>
                <label>
                    Enddatum:
                    <input
                        type="date"
                        name="endDate"
                        value={form.endDate}
                        onChange={handleChange}
                        required
                    />
                </label>
                <label>
                    Endzeit:
                    <input
                        type="time"
                        name="endTime"
                        value={form.endTime}
                        onChange={handleChange}
                        required
                    />
                </label>
                <label>
                    Abholort:
                    <select
                        name="abholOrt"
                        value={form.abholOrt}
                        onChange={handleChange}
                        required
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
                        value={form.abgabeOrt}
                        onChange={handleChange}
                        required
                    >
                        <option value="BREMEN">Bremen</option>
                        <option value="BERLIN">Berlin</option>
                        <option value="HANNOVER">Hannover</option>
                    </select>
                </label>
                <button type="submit">Reservieren</button>
                <button type="button" onClick={onClose}>
                    Abbrechen
                </button>
            </form>
        </div>
    );
};

export default NewReservationForm;
