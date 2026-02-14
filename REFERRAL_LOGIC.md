# Referral system – logic (global)

## Overview

Sellers share a **referral link** (or code). When someone **registers** using that link and later **pays** for an order, the **referrer (seller)** earns a **commission** on that order. The commission **percentage is global**: one rate for the whole site, set in **Site Settings**.

---

## 1. Who uses referral?

- **Who shares the link:** Sellers (and store employees who use the seller dashboard). The referral page is in the seller sidebar; only users who can access the seller dashboard can use it.
- **Who gets referred:** New buyers who sign up with the link (`?ref=CODE` or `referralCode` in registration). They are linked to the referrer once, at registration.

---

## 2. Referral code

- **Who has a code:** Any user who opens the Referral page (in practice: sellers / dashboard users) gets a unique code the first time they request it.
- **Format:** `SHOP-XXXXXX` (e.g. `SHOP-A1B2C3`). Stored in `users.referral_code`, unique.
- **Linking at signup:** `POST /api/users/register` accepts optional `referralCode`. If the code exists, the new user’s `referred_by_id` is set to that referrer. Only this first registration counts.

---

## 3. When does the referrer earn?

- **Trigger:** An order is marked **PAID** (e.g. seller marks payment as PAID in the dashboard).
- **Condition:** The **buyer** of that order must have been referred: `order.user.referredBy != null`.
- **Action:**
  - One **ReferralEarning** is created: referrer = buyer’s `referredBy`, referred user = buyer, order = this order.
  - **Amount** = order total × **global commission rate** (see below).
  - **Status** = `PENDING` (until you implement payouts).
- **Idempotency:** At most one earning per order (checked by `order_transaction_id`).

---

## 4. Who sets the percentage? (global idea)

- **Where it’s stored:** One global value for the whole app: **Site Settings** key `referral_commission_percent`.
- **Who sets it:** Whoever can edit **Site Settings** (sellers in the seller dashboard: **Site Settings** tab). There is a **Referral Commission** field there: “Commission (%)”. That value is the global referral commission.
- **Default:** If the setting is missing or invalid, the backend uses **10%** (0.10).
- **Behaviour:** The value is a number 0–100 (e.g. `10` = 10%). It is read when recording an earning and when returning referral stats, so the Referral page always shows the current global rate.

**Summary:** The percentage is **global** and is **set in Site Settings** (seller dashboard → Site Settings → Referral Commission). It applies to every referral earning.

---

## 5. Backend flow (short)

| Step | What happens |
|------|----------------|
| 1 | Seller opens Referral page → frontend calls `GET /api/referral/code?userId=X` → backend returns or generates `referralCode` and saves it on the user. |
| 2 | New user registers with `referralCode` (e.g. from `?ref=CODE`) → backend sets `user.referredBy = referrer`. |
| 3 | Referred user places an order; later the seller marks it as PAID. |
| 4 | `OrderService.updatePaymentStatus(...)` saves the order, then calls `referralService.recordEarningForOrder(order)`. |
| 5 | `ReferralService` checks: order is PAID, buyer has `referredBy`. It reads the **global commission rate** from Site Settings (`referral_commission_percent`), then creates one `ReferralEarning` with amount = order total × rate. |
| 6 | Referrer calls `GET /api/referral/stats?userId=X` and `GET /api/referral/earnings?userId=X`; stats include the current global commission rate (e.g. `"10%"`). |

---

## 6. API endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/referral/code?userId=X` | Get or create the user’s referral code. |
| GET | `/api/referral/stats?userId=X` | Referral code, total earnings, referred count, **commission rate** (from global setting). |
| GET | `/api/referral/earnings?userId=X` | List referral earnings for that user (referrer). |
| POST | `/api/users/register` | Body may include `referralCode` to link the new user to a referrer. |

Site Settings (including `referral_commission_percent`) are read/updated via the existing **Site Settings** API and the **Site Settings** tab in the seller dashboard.

---

## 7. Database

- **users:** `referral_code` (unique), `referred_by_id` (FK to users).
- **referral_earning:** `referrer_id`, `referred_user_id`, `order_transaction_id`, `amount`, `status` (PENDING/PAID), `created_at`.
- **site_settings:** row with `setting_key = 'referral_commission_percent'`, `setting_value` = e.g. `"10"` (meaning 10%). Default is created by `DataInitializer` if missing.

---

## 8. Frontend (global idea)

- **Referral page:** Only for users who can access the seller dashboard. Shows the user’s referral code, link, stats, and earnings. The displayed commission rate comes from `/api/referral/stats` (which uses the global setting).
- **Site Settings:** “Referral Commission” field: number 0–100. Saving updates the global `referral_commission_percent` in Site Settings; all new referral earnings use this rate.

This is the full logic of the referral system with a **global commission percentage** set in Site Settings.
