import { useEffect, useState, type FormEvent } from 'react';
import { authenticate, errorText, startDemo } from './api';

export default function Login({ onLogin }: { onLogin: () => void }) {
    const [username, setUsername] = useState('');
    const [password, setPassword] = useState('');
    const [error, setError] = useState('');
    const [busy, setBusy] = useState(false);
    const [slow, setSlow] = useState(false);

    // The free server sleeps when unused. Tell visitors why the first request takes long.
    useEffect(() => {
        if (!busy) return;
        const timer = setTimeout(() => setSlow(true), 3000);
        return () => {
            clearTimeout(timer);
            setSlow(false);
        };
    }, [busy]);

    const run = async (request: () => Promise<void>) => {
        setBusy(true);
        setError('');
        try {
            await request();
            onLogin();
        } catch (err) {
            setError(errorText(err));
            setBusy(false);
        }
    };

    const submit = (e: FormEvent<HTMLFormElement>) => {
        e.preventDefault();
        const button = (e.nativeEvent as SubmitEvent).submitter as HTMLButtonElement | null;
        const action = button?.value === 'register' ? 'register' : 'login';
        void run(() => authenticate(action, username, password));
    };

    return (
        <>
            <p>Demo with play money. No real payments.</p>
            <button className="btn-deposit btn-wide" disabled={busy} onClick={() => run(startDemo)}>
                ] START DEMO [
            </button>
            <p className="hint">Or use your own account:</p>
            <form onSubmit={submit}>
                <label htmlFor="username">USERNAME</label>
                <input id="username" className="matrix-input" autoComplete="username" required
                       value={username} onChange={(e) => setUsername(e.target.value)} />
                <label htmlFor="password">PASSWORD (MIN. 8 CHARACTERS)</label>
                <input id="password" type="password" className="matrix-input" autoComplete="current-password" required
                       value={password} onChange={(e) => setPassword(e.target.value)} />
                <div className="actions">
                    <button className="btn-deposit" value="login" disabled={busy}>] LOGIN [</button>
                    <button className="btn-deposit" value="register" disabled={busy}>] REGISTER [</button>
                </div>
            </form>
            {slow && <p role="status">Server is waking up. This can take a minute or two...</p>}
            {error && <p role="alert" className="error">ERROR: {error}</p>}
        </>
    );
}
