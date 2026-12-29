import { useCallback, useEffect, useState } from 'react';
import { changeBalance, errorText, isUnauthorized, loadWallet, type Transaction, type Wallet } from './api';

export default function Dashboard({ onLogout }: { onLogout: () => void }) {
    const [wallet, setWallet] = useState<Wallet | null>(null);
    const [history, setHistory] = useState<Transaction[]>([]);
    const [amount, setAmount] = useState('');
    const [error, setError] = useState('');
    const [busy, setBusy] = useState(false);

    const showError = useCallback((err: unknown) => {
        // Token expired, or the server restarted and its in-memory data is gone.
        if (isUnauthorized(err)) onLogout();
        else setError(errorText(err));
    }, [onLogout]);

    const refresh = useCallback(async () => {
        const data = await loadWallet();
        setWallet(data.wallet);
        setHistory(data.history);
    }, []);

    useEffect(() => {
        loadWallet().then((data) => {
            setWallet(data.wallet);
            setHistory(data.history);
        }).catch(showError);
    }, [showError]);

    const handleAction = async (action: 'deposit' | 'withdraw') => {
        if (!wallet || !amount) return;
        setBusy(true);
        setError('');
        try {
            await changeBalance(wallet.id, action, amount);
            setAmount('');
            await refresh();
        } catch (err) {
            showError(err);
        } finally {
            setBusy(false);
        }
    };

    return (
        <>
            {wallet ? (
                <>
                    <div className="user-row">
                        <span>USER: {wallet.ownerName}</span>
                        <button className="btn-link" onClick={onLogout}>LOGOUT</button>
                    </div>
                    <div className="matrix-card">
                        <p className="hint">AVAILABLE CREDITS:</p>
                        <p className="balance">{wallet.balance.toFixed(2)} {wallet.currency}</p>
                    </div>
                    <label htmlFor="amount">$ EXECUTE_TRANSACTION:</label>
                    <input id="amount" type="number" min="0.01" step="0.01" className="matrix-input" placeholder="0.00"
                           value={amount} onChange={(e) => setAmount(e.target.value)} />
                    <div className="actions">
                        <button className="btn-deposit" disabled={busy} onClick={() => handleAction('deposit')}>] DEPOSIT [</button>
                        <button className="btn-withdraw" disabled={busy} onClick={() => handleAction('withdraw')}>] WITHDRAW [</button>
                    </div>
                </>
            ) : !error && <p role="status">] LOADING... [</p>}

            {error && <p role="alert" className="error">ERROR: {error}</p>}

            {wallet && (
                <>
                    <h2>] SYSTEM_ACTIVITY.LOG [</h2>
                    <div className="log-container">
                        {history.length === 0 && <p className="hint">No transactions yet.</p>}
                        {history.map((t) => (
                            <div key={t.id} className="log-row">
                                <div>
                                    <div>{t.type}</div>
                                    <div className="hint">{new Date(t.timestamp).toLocaleString()}</div>
                                </div>
                                <strong className={t.type === 'WITHDRAW' ? 'error' : ''}>
                                    {t.type === 'DEPOSIT' ? '+' : '-'}{t.amount.toFixed(2)}
                                </strong>
                            </div>
                        ))}
                    </div>
                </>
            )}
        </>
    );
}
