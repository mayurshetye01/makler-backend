# Makler App — Deployment Guide (Render + Neon)

**Stack:** Angular (Render Static Site) · Spring Boot (Render Web Service) · PostgreSQL (Neon)  
**Cost:** Free · No credit card required · Two accounts (Render + Neon), both via GitHub SSO

> **Email:** Sent via [Resend](https://resend.com) HTTP API — no SMTP ports used, works on Render free tier.

---

## Prerequisites

- Both `makler-backend` and `makler-frontend` repos pushed to GitHub
- A **Resend** account for email sending — sign up at resend.com with GitHub (no phone, no card)
  - After signup → left sidebar → **API Keys** → **Create API Key** → give it any name → click **Add** → **copy the key immediately** (it is only shown once)
- **Resend domain verification** — required to send emails to real recipients (see Part 0 below)

---

## Part 0 — Resend Domain Verification ~10 min

> Without this, Resend only allows sending to your own account email address. Do this before deploying.

1. Go to **resend.com** → left sidebar → **Domains** → **Add Domain**
2. Enter `traumimmobilien-projekt.de` → click **Add**
3. Resend gives you **3 DNS records** to add:
   - 1 × TXT record (domain ownership proof)
   - 2 × TXT records (DKIM signing keys)
4. Log in to your domain registrar (GoDaddy, Namecheap, Cloudflare, etc.) → DNS settings → add all 3 records
5. Back in Resend → click **Verify DNS Records** — status turns green (usually within minutes, up to 48h depending on DNS TTL)

Once verified, you can send from `info@traumimmobilien-projekt.de` to any recipient.

> **While waiting for DNS:** you can still test by sending to your Resend account email — Resend allows that without domain verification.

---

## Overview — deploy in this order

```
1. Neon     → get the JDBC connection string
2. Backend  → deploy on Render, wire in DB + Resend env vars
3. Frontend → create prod environment file, deploy on Render
4. CORS     → update backend env var with the frontend URL
```

---

## Part 1 — Neon (PostgreSQL) ~15 min

1. Go to **neon.tech** → **Sign up with GitHub**
2. Click **New Project** → name it `traum-immobilien-projekt`
3. Choose region **EU Central (Frankfurt)** (closest to your users)
4. Once created, open the project → **Connection Details**
5. Switch the connection string format to **JDBC** — it looks like:
   ```
   jdbc:postgresql://ep-xxxx-xxxx.eu-central-1.aws.neon.tech/neondb?sslmode=require
   ```
6. Note down:
   - **JDBC URL** (the full string above)
   - **Username** (e.g. `neondb_owner`)
   - **Password**

> Flyway runs automatically on first backend boot and creates all tables. Nothing else to do here.

---

## Part 2 — Backend on Render ~30 min

### 2a — Add the Dockerfile to the repo

A `Dockerfile` is already present in the root of `makler-backend`.  
Commit and push it to GitHub if not already done:

```bash
git add Dockerfile
git commit -m "chore: add Dockerfile for Render deployment"
git push
```

### 2b — Create a Render Web Service

1. Go to **render.com** → **Sign up with GitHub**
2. Click **New +** → **Web Service**
3. Under **Source Code** → **Git Provider** tab → click **GitHub**
   - GitHub will ask you to authorize Render → click **Authorize Render**
   - Select **Only select repositories** → tick **makler-backend** and **makler-frontend** (add both now)
   - Click **Install & Authorize** → redirected back to Render
4. Your repos appear — click **makler-backend** → **Connect**
5. Fill in the settings:

   | Setting | Value |
   |---|---|
   | **Name** | `makler-backend` |
   | **Region** | Frankfurt (EU Central) |
   | **Environment** | Docker |
   | **Instance Type** | Free |
   | **Branch** | `main` |

6. Leave **Docker Command** blank (the `Dockerfile` ENTRYPOINT handles it)
7. Click **Create Web Service** — the first build starts immediately

### 2c — Set environment variables

Once the service is created, go to **Environment** tab and add these:

| Key | Value | Notes |
|---|---|---|
| `SPRING_DATASOURCE_URL` | `jdbc:postgresql://...?sslmode=require` | Full JDBC URL from Neon |
| `SPRING_DATASOURCE_USERNAME` | `neondb_owner` | From Neon |
| `SPRING_DATASOURCE_PASSWORD` | `••••••••` | From Neon |
| `SPRING_JPA_HIBERNATE_DDL_AUTO` | `none` | Let Flyway manage schema |
| `CORS_ALLOWED_ORIGINS` | `https://makler-frontend.onrender.com` | **Update in Part 4** after frontend is live |
| `RESEND_API_KEY` | `re_xxxxxxxxxxxx` | From resend.com → API Keys |
| `MAIL_FROM` | `Traum Immobilien <info@traumimmobilien-projekt.de>` | Use after domain is verified in Resend. Before verification, use `onboarding@resend.dev` (sends to your own email only) |

> After adding all env vars, click **Save Changes** — Render triggers a redeploy automatically.

### 2d — Verify backend is running

Once the deploy shows **Live**, open:
```
https://makler-backend.onrender.com/api/v1/properties
```
You should get an empty JSON array `[]` — the DB is connected and Flyway has run.

> **Note the backend URL** — you will need it in Part 3.

---

## Part 3 — Frontend on Render ~20 min

### 3a — Update the production environment file

Open `makler-frontend/src/environments/environment.prod.ts` and set the backend URL:

```typescript
export const environment = {
  production: true,
  baseApiUrl: 'https://makler-backend.onrender.com/api/v1',  // ← your Render backend URL
};
```

Commit and push:
```bash
git add src/environments/environment.prod.ts
git commit -m "chore: set production backend URL"
git push
```

### 3b — Create a Render Static Site

1. In Render, click **New +** → **Static Site**
2. Connect your **makler-frontend** GitHub repo
3. Fill in the settings:

   | Setting | Value |
   |---|---|
   | **Name** | `makler-frontend` |
   | **Branch** | `main` |
   | **Build Command** | `npm install && npm run build` |
   | **Publish Directory** | `dist/makler-frontend/browser` |

4. Click **Create Static Site** — the first build starts

### 3c — Add the SPA redirect rule

Angular handles routing client-side. Without this rule, refreshing any page returns a 404.

In the static site settings → **Redirects/Rewrites** tab → **Add Rule**:

| Field | Value |
|---|---|
| **Source** | `/*` |
| **Destination** | `/index.html` |
| **Action** | **Rewrite** (not Redirect) |

Click **Save**.

---

## Part 4 — Update CORS with the frontend URL ~2 min

1. Go back to the **makler-backend** service in Render
2. Open **Environment** tab
3. Update `CORS_ALLOWED_ORIGINS`:
   ```
   https://makler-frontend.onrender.com
   ```
4. Click **Save Changes** — backend redeploys automatically

---

## Part 5 — Verify end-to-end

1. Open `https://makler-frontend.onrender.com` in a browser
2. Navigate to **Objekte** — the list should load (empty is fine)
3. Create a test property → check it appears in the list
4. Navigate to **Kaufabsichtserklärungen** → send a test document to your own email

---

## Redeployment (future updates)

Both services auto-deploy on every `git push` to `main`. No manual steps required.

```bash
# Backend change
cd makler-backend && git push origin main   # Render rebuilds Docker image + redeploys

# Frontend change
cd makler-frontend && git push origin main  # Render runs npm build + redeploys
```

---

## Cold start note

The free Render Web Service **spins down after 15 min of inactivity**.  
The next request after idle takes ~30–60 seconds to wake up.

**To prevent this (optional):** Sign up at **uptimerobot.com** (free) → create an HTTP monitor  
pointing at `https://makler-backend.onrender.com/api/v1/properties` every **10 minutes**.  
This keeps the service warm at all times.

---

## Troubleshooting

| Symptom | Likely cause | Fix |
|---|---|---|
| Backend deploy fails | Build error in Docker | Check Render build logs → fix compile error |
| `403` on all API calls | CORS misconfigured | Verify `CORS_ALLOWED_ORIGINS` matches frontend URL exactly (no trailing slash) |
| `500` on first request | DB connection failed | Double-check Neon JDBC URL includes `?sslmode=require` |
| Flyway error on boot | Migration already applied | Usually safe to ignore `already applied` warnings |
| Page 404 on refresh | SPA redirect missing | Add the `/*` → `/index.html` rewrite rule in Render static site settings |
| Email not sending | Wrong API key | Verify `RESEND_API_KEY` env var is set correctly in Render; check Resend dashboard for send logs |
| Frontend shows old data | Browser cache | Hard refresh (`Cmd+Shift+R`) or clear cache |

