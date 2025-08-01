import { BrowserRouter as Router, Routes, Route } from 'react-router-dom';
import Header from './components/Header';
import HomePage from './pages/HomePage';
import LoginPage from './pages/LoginPage';
import CarReservationPage from './pages/CarReservationPage';
import RegistrationPage from './pages/RegistrationPage';
import Tarife from './pages/PlansPage';
import Profil from './pages/ProfilePage';
import NotFoundPage from './pages/NotFoundPage';
import NewReservationForm from './pages/NewReservationForm';
import NewCarPage from './pages/NewCarPage';


function App() {
    return (
        <Router>
            <Header/>
            <Routes>
                <Route path="/" element={<HomePage />} />
                <Route path="/auth/login" element={<LoginPage />} />
                <Route path="/auth/registrierung" element={<RegistrationPage />} />
                <Route path="/reservation" element={<CarReservationPage />} />

                <Route path="/tarife" element={<Tarife />} />
                <Route path="/profil" element={<Profil />} />
                <Route path="*" element={<NotFoundPage />} />
            </Routes>
        </Router>
    );
}

export default App;
