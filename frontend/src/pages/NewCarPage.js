import React, { useState } from "react";
import { useNavigate } from 'react-router-dom';
import axiosInstance from "../utils/axiosInstance";
import "../styles/NewCarPage.css";

const NewCarPage = ({ onSuccess, onClose }) => {
    const [formData, setFormData] = useState({
        verfuegbar: true,
        preis: 50,
        marke: "",
        modell: "",
        sitzPlaetze: 4,
        kilometerStand: 0,
        farbe: "",
        schaeden: false
    });

    const [imageFile, setImageFile] = useState(null);
    const [imagePreview, setImagePreview] = useState(null);

    const [successMessage, setSuccessMessage] = useState("");
    const [errorMessage, setErrorMessage] = useState("");

    const handleChange = (e) => {
        const { name, value, type, checked } = e.target;
        setFormData({
            ...formData,
            [name]: type === "checkbox" ? checked
                : (type === "number" ? parseInt(value, 10) : value)
        });
    };

    const handleSubmit = async (e) => {
        e.preventDefault();
        setSuccessMessage("");
        setErrorMessage("");

        try {
            let bildpfad = "";

            if (imageFile) {
                const imageData = new FormData();
                imageData.append("file", imageFile);

                const uploadResponse = await axiosInstance.post("/mitarbeiter/upload", imageData, {
                    headers: { 'Content-Type': 'multipart/form-data' }
                });

                console.log(uploadResponse.data);

                bildpfad = uploadResponse.data;
            }

            const fahrzeugData = {
                ...formData,
                bildpfad
            };

            console.log("Payload an Backend:", JSON.stringify(fahrzeugData, null, 2));

            await axiosInstance.post("/mitarbeiter/fahrzeuge", fahrzeugData);

            setSuccessMessage("Fahrzeug erfolgreich hinzugefügt!");
            setTimeout(() => {
                if (onSuccess) onSuccess();
            }, 1000);

        } catch (error) {
            console.error(error);
            setErrorMessage("Fehler beim Hinzufügen des Fahrzeugs.");
        }
    };

    return (
        <div className="new-car-container">
            <h1>Neues Fahrzeug eintragen</h1>

            <form onSubmit={handleSubmit} className="new-car-form">
                <label>
                    Preis:
                    <input type="number" name="preis" value={formData.preis} onChange={handleChange} required />
                </label>
                <label>
                    Marke:
                    <input type="text" name="marke" value={formData.marke} onChange={handleChange} required />
                </label>
                <label>
                    Modell:
                    <input type="text" name="modell" value={formData.modell} onChange={handleChange} required />
                </label>
                <label>
                    Sitzplätze:
                    <input type="number" name="sitzPlaetze" min="1" max="9" value={formData.sitzPlaetze} onChange={handleChange} required />
                </label>
                <label>
                    Kilometerstand:
                    <input type="number" name="kilometerStand" min="0" value={formData.kilometerStand} onChange={handleChange} required />
                </label>
                <label>
                    Farbe:
                    <input type="text" name="farbe" value={formData.farbe} onChange={handleChange} required />
                </label>

                <div
                    className="image-upload-dropzone"
                    onDragOver={(e) => e.preventDefault()}
                    onDrop={(e) => {
                        e.preventDefault();
                        const file = e.dataTransfer.files[0];
                        if (file) {
                            setImageFile(file);
                            setImagePreview(URL.createObjectURL(file));
                        }
                    }}
                >
                    <p>Bild hierher ziehen oder</p>
                    <input
                        type="file"
                        accept="image/*"
                        onChange={(e) => {
                            const file = e.target.files[0];
                            if (file) {
                                setImageFile(file);
                                setImagePreview(URL.createObjectURL(file));
                            }
                        }}
                    />
                    {imagePreview && (
                        <img src={imagePreview} alt="Vorschau" className="image-preview" />
                    )}
                </div>

                <label className="checkbox-label">
                    Schäden vorhanden?
                    <input type="checkbox" name="schaeden" checked={formData.schaeden} onChange={handleChange} />
                </label>
                <label className="checkbox-label">
                    Verfügbar?
                    <input type="checkbox" name="verfuegbar" checked={formData.verfuegbar} onChange={handleChange} />
                </label>

                <button type="submit" className="submit-button">Fahrzeug speichern</button>
            </form>

            {successMessage && <p className="success-message">{successMessage}</p>}
            {errorMessage && <p className="error-message">{errorMessage}</p>}
        </div>
    );
};

export default NewCarPage;
