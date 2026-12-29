import axios from 'axios';

export interface Wallet {
    id: number;
    ownerName: string;
    balance: number;
    currency: string;
}

export interface Transaction {
    id: number;
    type: 'DEPOSIT' | 'WITHDRAW';
    amount: number;
    timestamp: string;
}

const TOKEN_KEY = 'wallet-token';

// VITE_API_URL is set in .env.production, locally the backend runs on port 8080.
const http = axios.create({
    baseURL: import.meta.env.VITE_API_URL ?? 'http://localhost:8080',
    timeout: 120_000,
});

http.interceptors.request.use((config) => {
    const token = getToken();
    if (token) config.headers.Authorization = `Bearer ${token}`;
    return config;
});

export const getToken = () => sessionStorage.getItem(TOKEN_KEY);
export const logout = () => sessionStorage.removeItem(TOKEN_KEY);

export async function authenticate(action: 'login' | 'register', username: string, password: string) {
    logout();
    const res = await http.post<{ token: string }>(`/api/auth/${action}`, { username, password });
    sessionStorage.setItem(TOKEN_KEY, res.data.token);
}

/** Creates a throwaway account, so visitors can try the app without signing up. */
export function startDemo() {
    const id = crypto.randomUUID();
    return authenticate('register', `demo-${id.slice(0, 8)}`, id);
}

export async function loadWallet() {
    const wallet = (await http.get<Wallet[]>('/api/wallets')).data[0];
    const history = (await http.get<Transaction[]>(`/api/wallets/${wallet.id}/history`)).data;
    return { wallet, history };
}

export async function changeBalance(id: number, action: 'deposit' | 'withdraw', amount: string) {
    await http.put(`/api/wallets/${id}/${action}`, null, { params: { amount } });
}

export const isUnauthorized = (err: unknown) => axios.isAxiosError(err) && err.response?.status === 401;

export function errorText(err: unknown): string {
    if (!axios.isAxiosError(err)) return 'Something went wrong';
    if (!err.response) return 'Server not reachable. Please try again in a minute.';
    return err.response.data?.error ?? `Request failed (${err.response.status})`;
}
