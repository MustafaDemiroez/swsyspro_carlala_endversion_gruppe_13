import React, {useState, useEffect} from "react";
import {useNavigate} from 'react-router-dom';
import {useAuth} from "../utils/AuthContext";
import axiosInstance from "../utils/axiosInstance";
import "../styles/CarReservationPage.css";
import ladeBild from '../assets/icon_small.PNG';
import Modal from '../components/modal';
import NewReservationForm from './NewReservationForm';
import NewCarPage from './NewCarPage';


const CarReservationPage = () => {
    const {role} = useAuth();
    const navigate = useNavigate();

    const [filter, setFilter] = useState({
        modell: "",
        kilometerStandWenigerAls: 200000,
        farbe: "",
        preisWenigerAls: 400,
        schaeden: "",
        sitzPlaetze: 0,
        marke: "",
        verfuegbar: true
    });

    const [cars, setCars] = useState([]);
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState("");
    const [selectedCarId, setSelectedCarId] = useState(null);

    const toggleVerfuegbarkeit = (fahrzeugId, newStatus) => {
        axiosInstance.put("/fahrzeug/verfuegbarkeit", null, {
            params: {
                fahrzeugId: fahrzeugId,
                verfuegbar: newStatus
            }
        })
            .then(response => {
                alert("Verfügbarkeit aktualisiert");
                fetchFilteredCars();
            })
            .catch(error => {
                console.error("Fehler beim Aktualisieren der Verfügbarkeit:", error);
                alert("Fehler beim Aktualisieren.");
            });
    };


    const [showNewCarModal, setShowNewCarModal] = useState(false);

    const filterPayload = {
        modell: filter.modell || "",
        kilometerStandWenigerAls: parseInt(filter.kilometerStandWenigerAls) || 200000,
        farbe: filter.farbe || "",
        preisWenigerAls: parseInt(filter.preisWenigerAls) || 1000,
        schaeden: filter.schaeden === "" ? null : filter.schaeden === "true",
        sitzPlaetze: parseInt(filter.sitzPlaetze) || 0,
        marke: filter.marke || ""
    };

    if (filter.verfuegbar !== null) {
        filterPayload.verfuegbar = filter.verfuegbar;
    }

    const fetchFilteredCars = () => {
        setLoading(true);
        setError("");
         axiosInstance.post("/fahrzeug/filter", filterPayload)
            .then(response => {
                setCars(response.data);
                setLoading(false);
            })
            .catch(err => {
                console.error(err);
                setError("Fehler beim Laden der Fahrzeuge.");
                setLoading(false);
            });
    };

    useEffect(() => {
        fetchFilteredCars();
    }, []);

    useEffect(() => {
        console.log("Cars:", cars);
    }, [cars]);

    const handleChange = (e) => {
        const {name, value} = e.target;
        setFilter({...filter, [e.target.name]: e.target.value});
    };

    const handleDelete = (fahrzeugId) => {
        if (window.confirm("Möchten Sie dieses Fahrzeug wirklich löschen?")) {
            axiosInstance.delete('/mitarbeiter/fahrzeuge/loeschen', {
                params: {fahrzeugId}
            })
                .then((response) => {
                    alert(response.data);
                    fetchFilteredCars();
                })
                .catch(err => {
                    console.error(err);
                    alert("Fehler beim Löschen des Fahrzeugs.");
                });
        }
    };

    return (
        <div className="car-reservation-container">

            <aside className="filter-panel">
                <h2>Filter</h2>
                <label>
                    Marke:
                    <input type="text" name="marke" value={filter.marke}
                           onChange={handleChange} placeholder="z. B. VW"/>
                </label>
                <label>
                    Modell:
                    <input type="text" name="modell" value={filter.modell}
                           onChange={handleChange} placeholder="z. B. Golf"/>
                </label>
                <label>
                    Max. Kilometerstand: {filter.kilometerStandWenigerAls} km
                    <input type="range" name="kilometerStandWenigerAls" min="0" max="200000" step="5000"
                           value={filter.kilometerStandWenigerAls} onChange={handleChange}/>
                </label>
                <label>
                    Farbe:
                    <input type="text" name="farbe" value={filter.farbe}
                           onChange={handleChange} placeholder="z. B. Rot"/>
                </label>
                <label>
                    Max. Preis: {filter.preisWenigerAls} €/Tag
                    <input type="range" name="preisWenigerAls" min="0" max="400" step="5"
                           value={filter.preisWenigerAls} onChange={handleChange}/>
                </label>
                <label>
                    Sitzplätze:
                    <input type="number" name="sitzPlaetze" min="0" max="10"
                           value={filter.sitzPlaetze} onChange={handleChange}/>
                </label>
                <label>
                    Schäden:
                    <select name="schaeden" value={filter.schaeden ?? ""} onChange={handleChange}>
                        <option value="">egal</option>
                        <option value="true">Ja</option>
                        <option value="false">Nein</option>
                    </select>
                </label>
                <button onClick={fetchFilteredCars} className="add-car-button" style={{marginTop: "20px"}}>
                    Filter anwenden
                </button>

                {role === "MITARBEITER" && (
                    <button
                        className="add-car-button"
                        onClick={() => setShowNewCarModal(true)}
                    >
                        Fahrzeug hinzufügen
                    </button>
                )}

                {role === "MITARBEITER" && (
                    <label>
                        Nur verfügbare Fahrzeuge:
                        <select
                            name="verfuegbar"
                            value={filter.verfuegbar === null ? "" : filter.verfuegbar.toString()}
                            onChange={(e) => {
                                const value = e.target.value;
                                let parsedValue = null;
                                if (value === "true") parsedValue = true;
                                else if (value === "false") parsedValue = false;
                                setFilter({...filter, verfuegbar: parsedValue});
                            }}
                        >
                            <option value="">Alle</option>
                            <option value="true">Nur verfügbare</option>
                            <option value="false">Nur nicht verfügbare</option>
                        </select>
                    </label>
                )}
            </aside>

            <main className="car-list">
                <h1>Verfügbare Fahrzeuge</h1>

                {loading && (
                    <div className="loading-container">
                        <img src={ladeBild} alt="Ladevorgang" className="spinner-image"/>
                        <p>Lade Fahrzeuge...</p>
                    </div>
                )}

                {error && <p style={{color: 'red'}}>{error}</p>}

                <div className="car-scroll-list">
                    {!loading && cars.length === 0 && <p>Keine Fahrzeuge gefunden.</p>}
                    {cars.map((car, index) => (
                        <div key={index} className="car-card">
                            <div className="car-card-content">

                                <img
                                    className="car-image"
                                    src={car.bildPfad ? `http://localhost:8080${car.bildPfad}` : "../assets/new-car-stock-photos.jpg"}
                                    alt={`${car.marke} ${car.modell}`}
                                />
                                <div className="car-info">

                                    {role === "MITARBEITER" && (
                                        <div style={{ marginTop: "10px" }}>
                                            <label>
                                                Verfügbar:
                                                <input
                                                    type="checkbox"
                                                    checked={car.verfuegbar}
                                                    onChange={() => toggleVerfuegbarkeit(car.fahrzeugId, !car.verfuegbar)}
                                                />
                                            </label>
                                        </div>
                                    )}

                                    <h3>{car.marke} {car.modell}</h3>
                                    <p>Sitzplätze: {car.sitzPlaetze}</p>
                                    <p>Preis: {car.preis} €/Tag</p>
                                    <p>Kilometerstand: {car.kilometerStand} km</p>
                                    <p>Farbe: {car.farbe}</p>
                                    <p>Schäden: {car.schaeden ? "Ja" : "Nein"}</p>
                                </div>
                            </div>
                            <div className="button-group">

                                {role === "MITARBEITER" ? (

                                    <button style={{padding: '12px'}} disabled title="Mitarbeiter können nicht reservieren">
                                        Reservierung gesperrt
                                    </button>

                                ) : role ? (

                                    <button style={{padding: '12px'}}
                                            onClick={() => setSelectedCarId(car.fahrzeugId)}>
                                        Jetzt reservieren
                                    </button>
                                ) : (

                                    <button style={{padding: '12px'}}
                                            onClick={() => navigate("/auth/registrierung")}>
                                        Jetzt registrieren!
                                    </button>
                                )}

                                {role === "MITARBEITER" && (
                                    <button className="delete-car-button"
                                            onClick={() => handleDelete(car.fahrzeugId)}>
                                        Fahrzeug löschen
                                    </button>
                                )}
                            </div>
                        </div>
                    ))}
                </div>
            </main>

            {selectedCarId && (
                <Modal onClose={() => setSelectedCarId(null)}>
                    <NewReservationForm
                        carId={selectedCarId}
                        onClose={(shouldReload) => {
                            setSelectedCarId(null);
                            if (shouldReload) {
                                fetchFilteredCars();
                            }
                        }}
                    />
                </Modal>
            )}

            {showNewCarModal && (
                <Modal onClose={() => setShowNewCarModal(false)}>
                    <NewCarPage onSuccess={() => {
                        setShowNewCarModal(false);
                        fetchFilteredCars();
                    }}/>
                </Modal>
            )}

        </div>
    );
};

export default CarReservationPage;
