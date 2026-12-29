# Wallet Service

A small full-stack demo: register, log in, deposit and withdraw play money, and see the history.
No real payments.

- **Demo:** https://wallet-service-rosy.vercel.app ("Start demo" creates a throwaway account; the first request can take a minute or two because the free server sleeps)
- **Backend:** Java 21, Spring Boot 3.4, Spring Security, JWT, Spring Data JPA, H2
- **Frontend:** React 19, TypeScript, Vite, Axios
- **CI:** GitHub Actions runs the backend tests and the frontend build

## How it works

1. `POST /api/auth/register` stores the user with a BCrypt password hash and creates a wallet with 1000 EUR play money.
2. Register and login return a JWT that is valid for two hours. The frontend sends it in the `Authorization` header.
3. The backend takes the user from the token and only loads wallets that belong to this user. Any other wallet returns 404.
4. Balance and history entry are saved in one database transaction. A version column stops two parallel withdrawals from using the same balance.

| Method | Path | Login needed |
|---|---|---|
| POST | `/api/auth/register` | no |
| POST | `/api/auth/login` | no |
| GET | `/api/health` | no |
| GET | `/api/wallets` | yes |
| GET | `/api/wallets/{id}/history` | yes |
| PUT | `/api/wallets/{id}/deposit?amount=50.50` | yes |
| PUT | `/api/wallets/{id}/withdraw?amount=20` | yes |

## Run it locally

You need Java 21, Maven and Node.js 20.19 or newer.

```bash
# Backend on http://localhost:8080
cd wallet-backend
export JWT_SECRET=$(openssl rand -base64 32)
mvn spring-boot:run
```

```bash
# Frontend on http://localhost:5173
cd wallet-frontend
npm ci
npm run dev
```

Tests: `cd wallet-backend && mvn test`

## Configuration

| Variable | Where | Meaning |
|---|---|---|
| `JWT_SECRET` | backend | Signing key, at least 32 characters. Required, the app does not start without it. |
| `CORS_ORIGINS` | backend | Allowed frontend addresses, comma-separated. Default: `http://localhost:5173` |
| `VITE_API_URL` | frontend | Public backend address, set in `wallet-frontend/.env.production` |

`render.yaml` describes the backend for Render. Render generates `JWT_SECRET` itself, so the key is never in this repository.

## Known limits

- H2 runs in memory: accounts and balances are gone after a restart.
- There is no rate limit on login and registration.
- Tokens cannot be revoked before they expire.

## License

MIT, see [LICENSE](LICENSE).
