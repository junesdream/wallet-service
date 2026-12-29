import { useCallback, useState } from 'react';
import { getToken, logout } from './api';
import Dashboard from './Dashboard';
import Login from './Login';

export default function App() {
    const [loggedIn, setLoggedIn] = useState(() => getToken() !== null);

    const handleLogout = useCallback(() => {
        logout();
        setLoggedIn(false);
    }, []);

    return (
        <main className="matrix-container">
            <div className="matrix-border">
                <h1>] WALLET.CORE [</h1>
                {loggedIn ? <Dashboard onLogout={handleLogout} /> : <Login onLogin={() => setLoggedIn(true)} />}
            </div>
        </main>
    );
}
