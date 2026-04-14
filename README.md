# Zakat App

A production-ready, fully Dockerized Zakat calculation and tracking web application for individual Muslims.

## Features

- Track eligible wealth across multiple asset categories (Cash, Gold, Stocks, etc.)
- Multi-currency support with manual exchange rates (CAD, INR, etc.)
- Benchmark-based Zakat calculation using the Ramadan annual method
- Per-category hawl tracking (wealth held for a full lunar year)
- Optional advance payment on new wealth
- Pending Zakat rollover from previous years
- Dashboard with wealth breakdown charts
- Payment history tracking
- JWT-based authentication

## Tech Stack

**Frontend:** React 18, Vite, Tailwind CSS, React Router v6, Axios, React Hook Form, Recharts
**Backend:** Java 17, Spring Boot 3.x, Spring Security (JWT), Spring Data JPA, MySQL 8, MapStruct, Lombok
**Infrastructure:** Docker Compose, nginx

## Quick Start

### Prerequisites
- Docker & Docker Compose
- Git

### Setup

1. Clone and configure:
```bash
cp .env.example .env
# Edit .env with your values
```

2. Start all services:
```bash
docker compose up --build
```

3. Access the app:
- Frontend: http://localhost:3000
- Backend API: http://localhost:8080
- MySQL: localhost:3306

## Architecture

```
┌─────────────┐       ┌──────────────┐       ┌──────────┐
│  Frontend   │──────▶│   Backend    │──────▶│  MySQL 8 │
│ React+Vite  │       │ Spring Boot 3│       │  Docker  │
│  (nginx)    │◀──────│  + JWT Auth  │◀──────│  Volume  │
└─────────────┘       └──────────────┘       └──────────┘
```

## Zakat Calculation Method

This app uses the **benchmark method** aligned with the widely-used Ramadan annual approach:

1. **First year (Setup):** No Zakat is due. Your current wealth is recorded as the benchmark.
2. **Subsequent years:** Zakat is calculated on the **minimum** of current wealth vs. previous year's benchmark, per category.
3. **New wealth:** Becomes zakatable in the following year when it rolls into the benchmark.
4. **Advance payment:** Optional — you can choose to pay Zakat on new wealth too.
5. **Pending rollover:** Unpaid Zakat from previous years is added to the current year's obligation.

### Example Flow

| Year | Current Wealth | Benchmark | Zakatable | Zakat (2.5%) |
|------|---------------|-----------|-----------|-------------|
| 1447 (Setup) | ₹30,000 | — | ₹30,000 | ₹0 (first year) |
| 1448 | ₹50,000 | ₹30,000 | ₹30,000 | ₹750 |
| 1449 | ₹50,000 | ₹50,000 | ₹50,000 | ₹1,250 |

## Multi-Currency

- Each asset stores its original currency (e.g., CAD, INR)
- During Zakat calculation, you enter exchange rates for each currency to INR
- All Zakat calculations and payments are in INR
- Exchange rates are stored as snapshots per calculation for historical accuracy

## API Endpoints

| Method | Path | Auth | Description |
|--------|------|------|-------------|
| POST | `/api/auth/register` | No | Register new user |
| POST | `/api/auth/login` | No | Login, returns JWT |
| GET | `/api/auth/me` | Yes | Get current user |
| GET | `/api/categories` | Yes | List asset categories |
| POST | `/api/categories` | Yes | Create category |
| PUT | `/api/categories/{id}` | Yes | Update category |
| DELETE | `/api/categories/{id}` | Yes | Delete category |
| GET | `/api/assets` | Yes | List all assets |
| POST | `/api/assets` | Yes | Add new asset |
| PUT | `/api/assets/{id}` | Yes | Update asset |
| DELETE | `/api/assets/{id}` | Yes | Delete asset |
| POST | `/api/zakat/calculate` | Yes | Calculate Zakat |
| GET | `/api/zakat/history` | Yes | Zakat history |
| GET | `/api/zakat/current` | Yes | Latest calculation |
| GET | `/api/zakat/summary` | Yes | Full summary |
| POST | `/api/payments` | Yes | Record payment |
| GET | `/api/payments` | Yes | Payment history |
| GET | `/api/dashboard` | Yes | Dashboard data |

## Development

### Backend only
```bash
cd backend
mvn spring-boot:run
```

### Frontend only
```bash
cd frontend
npm install
npm run dev
```

## Future Enhancements

- **Flyway migrations**: Replace JPA auto-ddl with proper database versioning
- **Auto-fetch gold price**: Integrate with Mumbai gold rate API for Ramadan month averages
- **Auto-fetch exchange rates**: Integrate with exchange rate API
- **httpOnly cookies**: Move JWT from localStorage to httpOnly cookies for better security
- **Hijri date picker**: Native Hijri calendar integration
- **Export reports**: PDF/CSV export of Zakat history and payments
- **Multi-user households**: Family Zakat management
- **Notifications**: Ramadan Zakat reminders

## Security Notes

- JWT tokens are stored in localStorage for simplicity. For production, consider httpOnly cookies.
- Change the `JWT_SECRET` in `.env` to a strong, unique value.
- The default `NISAB_GOLD_PRICE_PER_GRAM` should be updated regularly.
