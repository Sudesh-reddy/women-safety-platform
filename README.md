# SafeSphere

SafeSphere is a women safety alert and community support platform focused on fast emergency response, trusted support circles, incident reporting, and access to verified help centers.

## Stack

- Frontend: React with Vite
- Backend: Java 17 with Spring Boot

## Product Highlights

- One-tap SOS alert flow with location context and a chosen escalation level
- Email/password login and registration with persistent session tokens
- Persistent H2 database with seeded users, contacts, resources, groups, alerts, and reports
- Live location sharing and map visualization with alert hotspots and support resources
- Community support groups for local volunteers, NGOs, and campus safety teams
- Incident reporting for unsafe zones, harassment, and follow-up tracking
- Admin dashboard for alert moderation, report review, and platform metrics

## Project Structure

```text
women-safety-platform/
  frontend/
  backend/
```

## Run Frontend

```bash
cd frontend
npm install
npm run dev
```

The frontend expects the backend at `http://localhost:8080`.

## Run Backend

```bash
cd backend
mvn spring-boot:run
```

## Database

- Engine: H2 file database
- Path: `backend/data/safesphere-db`
- Console: `http://localhost:8080/h2-console`

## Demo Accounts

- User: `meera@safesphere.com` / `user123`
- Admin: `admin@safesphere.com` / `admin123`

## Suggested Next Improvements

- Upgrade session-token auth to JWT or Spring Security filters
- Migrate H2 to PostgreSQL or MySQL for production
- Add SMS, WhatsApp, email, or push notification delivery
- Add contact management, route planning, and volunteer dispatch workflows
- Support multilingual UI and accessibility-first flows
