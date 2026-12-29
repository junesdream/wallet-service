# 💳 Wallet Service

*A small full-stack wallet demo with play money*

![Java](https://img.shields.io/badge/Java-21-ED8B00?logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.4-6DB33F?logo=springboot&logoColor=white)
![Spring Security](https://img.shields.io/badge/Spring%20Security-JWT-6DB33F?logo=springsecurity&logoColor=white)
![React](https://img.shields.io/badge/React-19-20232A?logo=react&logoColor=61DAFB)
![TypeScript](https://img.shields.io/badge/TypeScript-3178C6?logo=typescript&logoColor=white)
![Vite](https://img.shields.io/badge/Vite-646CFF?logo=vite&logoColor=white)

Register, log in, deposit and withdraw play money, and see your history. No real payments.

**[Live demo](https://wallet-service-rosy.vercel.app)** · **[Code](https://github.com/junesdream/wallet-service)** · **[Backend](https://junesdream-wallet-api.onrender.com/api/health)** (health check)

Click **Start demo** to get a throwaway account. The first request can take a minute or two because the free server sleeps when unused.

> Accounts and balances are kept in memory only and are gone after a restart.

## What it does

| Feature | What it does |
|---|---|
| Accounts | Register and log in; passwords are stored as BCrypt hashes, a login lasts two hours |
| Own wallet | Every new account starts with 1000 EUR play money and can only see its own wallet |
| Deposit and withdraw | Rejects invalid amounts and withdrawals above the balance |
| History | Lists all deposits and withdrawals, newest first |

## Tech stack

| Part | Technology | Runs on |
|---|---|---|
| Backend | Java 21, Spring Boot 3.4, Spring Security, JWT, Spring Data JPA, H2 (in memory) | Render: https://junesdream-wallet-api.onrender.com |
| Frontend | React 19, TypeScript, Vite, Axios | Vercel: https://wallet-service-rosy.vercel.app |
| CI | Backend tests and frontend build | GitHub Actions |

## Quick start

You need Java 21, Maven and Node.js 20.19 or newer.

```bash
# Terminal 1: backend on http://localhost:8080
cd wallet-backend
export JWT_SECRET=$(openssl rand -base64 32)
mvn spring-boot:run
```

```bash
# Terminal 2: frontend on http://localhost:5173
cd wallet-frontend
npm ci
npm run dev
```

Tests: `cd wallet-backend && mvn test`

## Configuration

| Variable | Meaning |
|---|---|
| `JWT_SECRET` | Signing key for the backend, at least 32 characters. Required, not stored in this repository. |
| `CORS_ORIGINS` | Allowed frontend addresses, comma-separated. Default: `http://localhost:5173` |
| `VITE_API_URL` | Backend address for the frontend, set in `wallet-frontend/.env.production`. Locally: `http://localhost:8080` |

## Known limits

- There is no rate limit on login and registration.
- Tokens cannot be revoked before they expire.

## Docs

| File | Content |
|---|---|
| [wallet-tests.http](wallet-backend/wallet-tests.http) | Example API requests, can be run in IntelliJ |
| [render.yaml](render.yaml) | Backend setup on Render, generates the JWT key there |
| [ci-pipeline.yml](.github/workflows/ci-pipeline.yml) | Tests and build on GitHub Actions |
| [LICENSE](LICENSE) | MIT |

**RainbowDev** ([@junesdream](https://github.com/junesdream)) – AI Engineering • Software & Full-Stack Development • Electronic Music