# Envelope — Design Language (v2)

**Purpose of this document:** this is the base layer every screen in the app is built from. No screen should introduce a color, type size, radius, or spacing value that isn't defined here. If a new situation needs a token that doesn't exist yet, it gets added *here* first, then used elsewhere.

*This version folds in five reference screens: a dark balance/spending view, a light transaction-history view, a green wallet app (home + analytics), a transaction-detail modal, and an expense-reimbursement app (category tags + status list). The system below is not a copy of any one of them — it's the shared bone structure extracted and rebuilt around the product's actual thesis.*

---

## 0. Design Thesis

The product's whole idea is physical envelope budgeting brought into a digital, event-driven payment flow. The visual system should feel like **a ledger book and a cash envelope**, not a generic fintech dashboard. Three consequences:

1. **Numbers are typeset like a ledger** — tabular figures, a serif for hero totals, monospace for line-item amounts so decimals align down a column.
2. **Category cards reference the literal envelope** — a folded top edge and a rising fill level, instead of a generic progress bar. This is the app's one recurring signature element.
3. **Category identity vs. transaction state are visually separate systems.** Which envelope something belongs to (Food, Rent, Shopping...) gets its own color, independent from whether that action is confirmed, pending, or failed. Reference 5 (the expense app) conflates these — its colored category tags and its colored status words use overlapping hues. We deliberately split them into two distinct palettes so a glance at a red icon never gets confused with a "failed" status.

---

## 1. Color System

### 1.1 Semantic tokens (state — used everywhere, only these three meanings)

| Token | Hex | Meaning |
|---|---|---|
| `ledger` | `#1F6F54` | Funded / confirmed / credited / primary "Pay" actions |
| `ledger-tint` | `#173F32` dark · `#E4F0EA` light | Background behind ledger badges/text |
| `seal` | `#C99A3D` | Needs a decision — borrowed, pending, goal, review |
| `seal-tint` | `#3A2F16` dark · `#F7EDD6` light | Background behind seal badges/text |
| `rust` | `#C1503F` | Failed / overspent / destructive only |
| `rust-tint` | `#3A1E19` dark · `#F8E5E1` light | Background behind rust badges/text |

**Hard rule:** `seal` never means direction, `ledger`/`rust` never mean "attention" — each of the three has exactly one job across the whole app.

### 1.2 Surface tokens

| Token | Hex | Used for |
|---|---|---|
| `ink-950` | `#101014` | Dark base background |
| `ink-900` | `#18181D` | Dark surface (cards) |
| `ink-800` | `#212127` | Dark elevated surface (sheets, modals) |
| `ink-700` | `#2C2C33` | Dark dividers / input fields |
| `paper-50` | `#F7F4EC` | Light base background (warm paper, never pure white) |
| `paper-0` | `#FFFDF8` | Light surface (cards) |
| `paper-100` | `#EFEAE0` | Light dividers / input fields |
| `ink-text` | `#F4F2ED` dark · `#1B1B1F` light | Primary text |
| `ink-text-muted` | `#8D8D96` dark · `#8B8A82` light | Meta text — timestamps, captions |

### 1.3 Category identity palette (NEW — separate system from state colors)

Each envelope gets one fixed hue from this set, chosen specifically to sit far from `ledger` (155°), `seal` (40°), and `rust` (8°) on the wheel so identity never reads as state:

| Category (default) | Token | Hex |
|---|---|---|
| Food | `cat-clay` | `#B8734A` |
| Rent / Home | `cat-indigo` | `#5468C4` |
| Shopping | `cat-berry` | `#A9528F` |
| Fuel / Transport | `cat-slate` | `#3E8291` |
| Entertainment | `cat-violet` | `#7A5FB0` |
| Emergency | `cat-blue` | `#4C6FBF` |
| Other / custom | `cat-stone` | `#8A8578` |

Custom categories the user creates cycle through this palette in order. Icon avatars everywhere (list rows, chips, envelope cards) use `category-color @ 16% opacity` as the circular background and `category-color` full strength for the icon glyph — never a random per-instance color.

### 1.4 What NOT to do

- No terracotta-on-cream as the *primary* brand statement — it's the most overused AI-generated-design default. (Clay appears here only as one of seven muted category hues, in small icon chips, not as the dominant palette.)
- No pure `#000`/`#FFF` backgrounds.
- Never mix two semantic colors in one component at full saturation.
- Never let a category color and a semantic color appear adjacent at equal weight (e.g., don't put a `cat-clay` icon directly next to a `rust` badge without a tint step between them) — it reads as two status signals instead of one identity + one state.

---

## 2. Typography

| Role | Typeface | Notes |
|---|---|---|
| **Display / Hero numbers** | *Fraunces* (serif, variable weight) | Balance hero figure and screen-level headers only. |
| **UI / Body** | *Inter* | Labels, buttons, nav, descriptions. Full tabular-figure set. |
| **Ledger / Amounts** | *IBM Plex Mono* | Every rupee amount in a list — columns line up like a real ledger. |

### 2.1 Scale

| Token | Spec | Use |
|---|---|---|
| `display-hero` | 44px / Fraunces 500 | "Total Unallocated" figure |
| `display-section` | 24px / Fraunces 500 | Screen titles |
| `heading` | 18px / Inter 600 | Card / sheet titles |
| `body` | 15px / Inter 400 | Standard copy |
| `body-strong` | 15px / Inter 600 | Merchant/category names |
| `caption` | 13px / Inter 400 | Timestamps, helper text |
| `amount-lg` | 20px / Plex Mono 500 | Envelope balance |
| `amount-row` | 16px / Plex Mono 500 | Amount in a list row |
| `amount-decimal` | 65% of parent, baseline-aligned | Cents always set smaller: `₹8,822.` at full size, `89` at 65% — every amount in the app, no exceptions |

All amount type uses `font-variant-numeric: tabular-nums`, right-aligned.

---

## 3. Layout & Spacing

- Base unit 4px; all spacing is a multiple of 4.
- Screen margin 20px. Card radius 20px. Card padding 20px.
- List row height ≥ 64px (comfortable one-handed tap target).
- Primary actions live in the bottom 35% of the screen, never top-anchored.

---

## 4. The Signature Element: The Envelope Fold

Every place a budget category appears uses the same card shape — a die-cut diagonal fold at the top-left (8px), and a fill level styled as liquid rising inside the envelope outline (flat rectangle, no rounded track ends), not a generic progress bar:

```
+-------------------.
|\                   |
|  \    Food         |
|                     |
|  ###########....... |
|  ₹3,520 of ₹8,000  |
+---------------------+
```

Fill color is `cat-*` (the category's own identity color) at normal spend levels, shifting to `seal` above 85% spent as an early-warning cue, and `rust` if the envelope has gone negative (borrowed against and not yet repaid). This is the one place the system spends its boldness; every other surface stays flat and quiet on purpose.

---

## 5. Core Components

### 5.1 Balance Hero Card (dark surface)
`ink-900`, radius 24, 24px padding. Muted label, `display-hero` figure with the decimal rule, a segmented allocation bar beneath made of tinted `cat-*` segments (never an unrelated decorative gradient).

### 5.2 Envelope Card — see §4.

### 5.3 Transaction / Ledger Row
64px row. 40px circular avatar = `cat-*` tint background + line icon (or merchant initial). Two-line left stack: `body-strong` name, `caption` meta (time • envelope • inline status word if relevant, e.g. muted "Pending" in `seal`, no pill — pills are reserved for detail views, inline words keep dense lists calm, per reference 5's list style). Right-aligned `amount-row`: `ledger` green only for money credited back to an envelope (refund, correction); plain `ink-text` for a normal spend (spending isn't penalized visually); `rust` strikethrough-free red only if failed.

### 5.4 Status Badge (used in detail views/sheets, not list rows)
Pill, 8px radius less than card radius, tint background + full-strength text: `Confirmed` → ledger, `Pending`/`Borrowed`/`Needs Review` → seal, `Failed`/`Overspent` → rust.

### 5.5 Category Chip (NEW, from the expense-app reference)
Rounded-rect, 12px radius, `paper-0`/`ink-800` background, 1px `paper-100`/`ink-700` border. Left: 28px circular icon in `cat-* @16%` tint. Right: `body-strong` label. Used in the Category Picker grid and Envelope Detail header — never uses a semantic color, only category identity.

### 5.6 Buttons
- **Primary pill** — solid `ledger`, fully rounded (999px), `heading`-weight label, used for the single dominant action per screen ("Pay with UPI," "Confirm Borrow").
- **Secondary pill** — outline only, 1px border, transparent fill, fully rounded — paired *next to* a primary pill for a dual quick-action row (e.g. "Scan & Pay" + "Add Cash"), directly adapted from the wallet reference's Send/Request pair, restyled to the app's palette and never using two solid-fill pills side by side (one is always solid, one outline, to keep a single visual hierarchy).
- **Destructive text button** — `rust`, no fill, no border, used sparingly (Reverse, Delete Category).

### 5.7 Bottom Navigation (NEW)
Five slots. Four flat line-icon tabs (Home, History, Analytics, Settings); the active tab gets a soft `cat`-free neutral tinted pill behind the icon plus a 4px dot beneath it (adapted from the wallet reference). The center slot is **Scan** — a raised circular `ledger`-filled button, 56px, elevated 8px above the bar with a soft shadow, since scanning-to-pay is the app's single most important action and deserves a physically distinct affordance rather than competing as a fifth flat icon.

### 5.8 Transaction Detail Sheet (NEW, adapted from the Netflix-modal reference)
Bottom sheet, `ink-800`/`paper-0`, 24px top radius. Header row: `cat-*`-tinted circular icon or merchant mark, `heading` merchant name, `caption` envelope name as subtitle. Large signed amount directly beneath in `amount-lg`, sign+color per the row rule in §5.3 (spend = plain, refund = ledger, failed = rust). `caption` timestamp. A row of 2–3 outline pill quick actions (Split, Mark Recurring, Reverse — swapped in per context, never more than three). A "Details" section of label/value rows (Envelope, UPI app used, Transaction ID, Status badge). Where the reference used a map, this app instead shows a compact **reconciliation trail** — a 3-step mini timeline (Pending → Confirmed/Failed, with timestamps and source: SMS/App resume/Manual) — because location is meaningless for a UPI payment, but the resolution trail is exactly the kind of transparency this product is built to provide.

### 5.9 Breakdown / Summary Card (NEW, adapted from the expense-app reimbursement card)
Stacked label/value rows (`caption` label left, `amount-row` value right), a hairline divider, then a bold `Total` row in `amount-lg`. Used for the Weekly Bank Verification screen (computed vs. actual balance) and the Split Payment summary (per-envelope share vs. total bill).

### 5.10 Search & Filter Bar (NEW)
Rounded 14px input (`paper-100`/`ink-700` fill, no border), leading search icon, trailing sort + filter icon buttons. Used on Transaction History and Merchant Management only — not on budget-facing screens, to keep the envelope views free of list-chrome.

---

## 6. Motion

- **Balance-impact animation** — 350–400ms ease-out fill change whenever a payment, borrow, or allocation changes an envelope's level. This is the product's one protected motion moment (reinforcing budget impact before the UPI handoff) — everything else stays quiet so this doesn't get diluted.
- Screen transitions: 200ms slide/fade, no bounce or spring — calm ledger, not a playful consumer app.
- Reduced-motion setting: all animation collapses to an instant cross-fade.

---

## 7. Iconography

Line icons, 1.5px stroke, 20–24px. Solid fills only appear inside the circular avatar/chip backgrounds (category tint) — never as standalone filled glyphs elsewhere. Category icon set is fixed and curated (never emoji, never auto-generated), so every user's envelope grid reads consistently.

---

## 8. Accessibility Floor

- Minimum 4.5:1 contrast for `body`/`amount` text against its surface, in both modes, across every token pair above.
- Every color-coded state is paired with a text label or icon — never color alone.
- Tap targets ≥ 44×44px.
- `Inter` scales with system dynamic type; `Fraunces` hero figure caps scaling at 130% to protect the balance card layout.

---

This document is the single reference every screen in the 27-screen inventory should be built against. The accompanying visual style guide renders these tokens and components live.