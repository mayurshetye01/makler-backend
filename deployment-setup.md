# Makler App — Deployment Guide (Render + Neon)

**Stack:** Angular (Render Static Site) · Spring Boot (Render Web Service) · PostgreSQL (Neon)
**Cost:** $0 · Free · Two accounts (Render + Neon), both via GitHub SSO
**App URL:** https://app.traumimmobilien-projekt.de

> **Email:** Sent via [Resend](https://resend.com) HTTP API — no SMTP ports used, works on Render free tier.
> **Cold start prevention:** UptimeRobot pings the backend every 12 minutes to keep it warm.
> **PDF backup:** Agent is CC'd on every email sent — PDFs land in agent's inbox as a paper trail.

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

> **Important:** Add the **root domain** `traumimmobilien-projekt.de`, not a subdomain. Resend recommends subdomains for high-volume senders to protect domain reputation, but this does not apply at single-agent scale.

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
2. Backend  → deploy on Render, wire in DB + Resend + auth env vars
3. Frontend → create prod environment file, deploy on Render
4. CORS     → update backend env var with the frontend URL
5. Domain   → add custom domain app.traumimmobilien-projekt.de
6. UptimeRobot → set up keep-warm pinging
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
| `CORS_ALLOWED_ORIGINS` | `https://app.traumimmobilien-projekt.de` | Custom domain — update after Part 5 if not set up yet |
| `RESEND_API_KEY` | `re_xxxxxxxxxxxx` | From resend.com → API Keys |
| `MAIL_FROM` | `Traum Immobilien <info@traumimmobilien-projekt.de>` | Use after domain is verified in Resend. Also used as CC recipient in every email for PDF paper trail |
| `APP_USERNAME` | `agent` | Login username for the app |
| `APP_PASSWORD` | `••••••••` | Login password — choose a strong password |
| `JWT_SECRET` | `••••••••` | Min 32 chars — generate with `openssl rand -base64 32` |

> After adding all env vars, click **Save Changes** — Render triggers a redeploy automatically.

### 2d — Verify backend is running

Once the deploy shows **Live**, open:
```
https://makler-backend.onrender.com/health
```
You should get `OK` — the backend is running.

> **Note the backend URL** — you will need it in Part 3.

---

## Part 3 — Frontend on Render ~20 min

### 3a — Update the production environment file

Open `makler-frontend/src/environments/environment.prod.ts` and set the backend URL:

```typescript
export const environment = {
  production: true,
  baseApiUrl: 'https://makler-backend.onrender.com/api/v1',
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
   https://app.traumimmobilien-projekt.de
   ```
4. Click **Save Changes** — backend redeploys automatically

---

## Part 5 — Custom Domain ~5 min

### 5a — Add CNAME in your domain registrar

Go to your domain registrar → DNS settings → add:

| Type | Name | Value |
|---|---|---|
| CNAME | app | makler-frontend.onrender.com |

### 5b — Add custom domain in Render

1. Go to **Render → makler-frontend static site → Settings**
2. Scroll to **Custom Domains → Add Custom Domain**
3. Enter `app.traumimmobilien-projekt.de`
4. Click **Save** — Render verifies the CNAME and issues SSL certificate automatically

Once DNS propagates the app is accessible at:
```
https://app.traumimmobilien-projekt.de
```

> DNS propagation usually takes a few minutes but can take up to 48h.

---

## Part 6 — UptimeRobot (Cold Start Prevention) ~5 min

The free Render Web Service spins down after 15 min of inactivity. UptimeRobot keeps it warm by pinging every 12 minutes.

1. Go to **uptimerobot.com** → sign up free
2. Click **Add New Monitor**
3. Fill in:

   | Field | Value |
      |---|---|
   | **Monitor Type** | HTTP(s) |
   | **Friendly Name** | Makler Backend |
   | **URL** | `https://makler-backend.onrender.com/health` |
   | **Monitoring Method** | HEAD |
   | **Interval** | 12 minutes |

4. Click **Create Monitor** — status should turn green within a minute

> The `/health` endpoint handles both GET and HEAD requests. UptimeRobot free tier only supports HEAD — this is fine.

---

## Part 7 — Verify end-to-end

1. Open `https://app.traumimmobilien-projekt.de` in a browser
2. Log in with the credentials set in `APP_USERNAME` and `APP_PASSWORD`
3. Navigate to **Objekte** — the list should load (empty is fine)
4. Create a test property → check it appears in the list
5. Navigate to **Kaufabsichtserklärungen** → send a test document → verify agent receives a CC copy in inbox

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

## Cost Summary

| Service | Plan | Cost |
|---|---|---|
| Render Web Service (backend) | Free | $0 |
| Render Static Site (frontend) | Free | $0 |
| Neon PostgreSQL | Free | $0 |
| Resend | Free (3000 emails/month) | $0 |
| UptimeRobot | Free | $0 |
| **Total** | | **$0/month** |

---

## Troubleshooting

| Symptom | Likely cause | Fix |
|---|---|---|
| Backend deploy fails | Build error in Docker | Check Render build logs → fix compile error |
| `403` on all API calls | CORS misconfigured | Verify `CORS_ALLOWED_ORIGINS` matches frontend URL exactly (no trailing slash) |
| `500` on first request | DB connection failed | Double-check Neon JDBC URL includes `?sslmode=require` |
| Flyway error on boot | Migration already applied | Usually safe to ignore `already applied` warnings |
| Page 404 on refresh | SPA redirect missing | Add the `/*` → `/index.html` rewrite rule in Render static site settings |
| Email not sending | Wrong API key or unverified domain | Verify `RESEND_API_KEY` and that root domain `traumimmobilien-projekt.de` is verified in Resend (not a subdomain) |
| Agent not receiving CC | MAIL_FROM extraction issue | Verify the email service extracts the plain email address from `MAIL_FROM` correctly when setting CC |
| Frontend shows old data | Browser cache | Hard refresh (`Cmd+Shift+R`) or clear cache |
| Login fails | Wrong credentials | Verify `APP_USERNAME` and `APP_PASSWORD` env vars in Render backend |
| JWT errors | Weak or missing secret | Verify `JWT_SECRET` is set and is at least 32 characters |
| Cold start still happening | UptimeRobot misconfigured | Check monitor is green in UptimeRobot dashboard and interval is under 15 minutes |
| Custom domain not loading | DNS not propagated | Wait up to 48h or check CNAME record in registrar DNS settings |