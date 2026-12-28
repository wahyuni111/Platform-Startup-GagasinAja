# DESIGN.md — Gagasin.Aja LMS Design System

> Source of truth for Gagasin.Aja's visual language, derived directly from the official **Paket Layanan Gagasin.Aja (Pelatihan Esai Juara)** brand poster.
> Stack constraint: **Java Servlet/JSP + Pure CSS only** (no CSS/JS frameworks).

## Brand Identity
- **Name:** `gagasin.aja`
- **Tagline:** `GAGAS. BAHAS. TUNTAS.`
- **Audience:** Indonesian high school students (Pelajar SMA/SMK/MA) and university students (Mahasiswa) preparing for national and international scientific essay competitions.
- **Visual Direction:** Bright Editorial Academic Studio. Clean, trustworthy, energetic, and legible, balancing startup warmth (ivory paper ground, marigold accents) with scholarly rigor (deep navy typography, structured tables, disciplined spacing).
- **Dial:** `ENERGY 2 / RHYTHM 3 / MOTION 1`

## Color Tokens (WCAG AA Verified)
- **Canvas & Surfaces (Neutrals):**
  - `--bg-canvas`: `#FAF8F3` (warm ivory ground from poster)
  - `--bg-surface`: `#FFFFFF` (elevated pure white cards)
  - `--bg-subtle`: `#F2F5FA` (quiet inset panels, table stripes, hover tint)
  - `--border-subtle`: `#D5DFEE` (structural card dividers)
  - `--border-control`: `#7687A1` (form input borders, >= 3:1 non-text contrast on white)
- **Core Brand (Blue Family):**
  - `--navy`: `#0B2358` (primary headings, strong text, footer ground, table headers; 14.18:1 on ivory)
  - `--cobalt`: `#1652D8` (primary CTA, active states, Package 01 Proofreading; 6.50:1 with white)
  - `--cobalt-hover`: `#0F46C2` (hover state for primary CTA and links)
  - `--cobalt-tint`: `#EBF2FF` (quiet blue badge/highlight surface; `#0F46C2` text = 6.98:1)
- **Functional Secondary (Teal):**
  - `--teal`: `#0B7A6B` (Package 03 One on One, Tim mode, verified/completed status; 5.24:1 with white)
  - `--teal-hover`: `#085F53`
  - `--teal-tint`: `#E6F7F4` (`#085F53` text = 6.85:1)
- **Deliberate Accent (Marigold Gold — use sparingly at focal points only):**
  - `--gold`: `#F5B71A` (primary focal CTA on dark surfaces, Package 02 badge, tagline highlight; `#0B2358` ink = 8.36:1)
  - `--gold-hover`: `#E2A40E`
  - `--gold-tint`: `#FEF3C7` (`#92400E` text = 6.37:1)
- **Semantic States:**
  - `--text-primary`: `#0B2358`
  - `--text-muted`: `#52627A` (6.20:1 on white, 5.84:1 on ivory)
  - `--danger`: `#B91C1C` (on `--danger-tint`: `#FEF2F2`, 5.91:1)
  - `--success`: `#065F46` (on `--success-tint`: `#ECFDF5`)

## Typography
- **Display / Headings:** `'Outfit', system-ui, sans-serif` (bold geometric clarity echoing Gagasin.Aja poster titles)
- **Body / Interface:** `'Plus Jakarta Sans', system-ui, sans-serif` (high readability for Indonesian prose, forms, tables, and chat)
- **Code / Invoice IDs:** `ui-monospace, SFMono-Regular, Menlo, Consolas, monospace`
- **Scale:** Fluid `clamp()` headings; base body `16px`; form controls `>= 16px` to prevent iOS auto-zoom; line length <= 72ch for body copy.

## Radii & Elevation
- **Radius hierarchy:** `8px` (inputs, small buttons, badges), `12px` (buttons, alerts, table containers), `18px` (cards, modals), `14px 14px 14px 4px` (identity motif speech-bubble numbers `01/02/03`), `999px` (pill slogan/status tags only).
- **Elevation:** Flat by default with `1px solid var(--border-subtle)`. Subtle layered shadow only on primary interactive cards, sticky checkout bar, and modals. Zero cartoonish solid drop blocks, zero dot-grid wallpaper, zero full-page glassmorphism.

## Motion (Dial: MOTION 1)
- Purposeful hover/press/focus transitions (`150ms ease-out`) on interactive controls only.
- No scroll-hide reveal delays, no infinite floating or pulsing animations.
- Full `@media (prefers-reduced-motion: reduce)` override.

## Identity Motif
- Poster speech-bubble numbered badges (`01`, `02`, `03`) paired with clean tabular structure and the `GAGAS. BAHAS. TUNTAS.` navy pill anchor.
