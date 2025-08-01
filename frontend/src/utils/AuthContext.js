import React, { createContext, useContext, useState, useEffect } from 'react';
import jwt_decode from 'jwt-decode';
import axiosInstance from "./axiosInstance";

const TOKEN_KEY = 'jwtToken';

const AuthContext = createContext();

export const AuthProvider = ({ children }) => {
    const [token, setToken] = useState(null);
    const [role, setRole] = useState(null);
    const [currentTarif, setCurrentTarif] = useState(null);

    useEffect(() => {
        const savedToken = localStorage.getItem(TOKEN_KEY);
        if (savedToken) {
            updateAuthState(savedToken);
            axiosInstance.get('/profil')
                .then(res => {
                    // Profil enthält den Nutzer mit z.B. nutzer.tarifArt oder nutzer.tarif
                    const profil = res.data;
                    setCurrentTarif(profil.tarifArt || null);
                })
                .catch(err => {
                    console.error("Fehler beim Laden des Nutzerprofils:", err);
                });
        }
    }, []);

    const updateAuthState = (newToken) => {
        try {
            const decoded = jwt_decode(newToken);
            const currentTime = Date.now() / 1000;
            if (decoded.exp < currentTime) {
                console.log("Token abgelaufen.");
                logout();
                return;
            }
            setToken(newToken);
            setRole(decoded.nutzerArt || null);
            setCurrentTarif(decoded.tarifArt || null);
        } catch (e) {
            console.error("Fehler beim Dekodieren des Tokens:", e);
            logout();
        }
    };

    const login = (newToken) => {
        localStorage.setItem(TOKEN_KEY, newToken);
        updateAuthState(newToken);
    };

    const logout = () => {
        localStorage.removeItem(TOKEN_KEY);
        setToken(null);
        setRole(null);
        setCurrentTarif(null);
    };

    return (
        <AuthContext.Provider value={{ token, role, currentTarif, setCurrentTarif, login, logout }}>
            {children}
        </AuthContext.Provider>
    );
};

export const useAuth = () => useContext(AuthContext);
