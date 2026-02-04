# Home Floating Deck Implementation Plan

> **For Claude:** REQUIRED SUB-SKILL: Use superpowers:executing-plans to implement this plan task-by-task.

**Goal:** Add a floating, swipeable recommendation card deck on the homepage that shows data-driven explanation tags and placeholder song/lyrics content.

**Architecture:** Create a self-contained Vue component that fetches candidate singers and manages swipe/like interactions. Embed it in the homepage banner layout with responsive styling. Reuse existing API endpoints and fallback logic to ensure data is always available.

**Tech Stack:** Vue 3 + Element Plus + SCSS.

---

### Task 1: Add the floating deck component shell

**Files:**
- Create: `frontend/src/components/HomeFloatingDeck.vue`
- Modify: `frontend/src/views/Home.vue`

**Step 1: Write the failing test**

No automated UI test harness exists for this project. Document manual verification instead.

**Step 2: Run test to verify it fails**

Skip (no tests). Prepare manual checks:
- Homepage shows a floating deck on desktop.
- Mobile layout stacks the deck below banner.

**Step 3: Write minimal implementation**

Create `HomeFloatingDeck.vue` with:
- Header text (“个性推荐”).
- A single placeholder card.
- Buttons for “喜欢/跳过”.

Embed the component in `Home.vue` within the banner area.

**Step 4: Run test to verify it passes**

Manual: open homepage and confirm the deck renders without console errors.

**Step 5: Commit**

```bash
git add frontend/src/components/HomeFloatingDeck.vue frontend/src/views/Home.vue
git commit -m "feat: add homepage floating deck shell"
```

---

### Task 2: Wire data fetching + fallback

**Files:**
- Modify: `frontend/src/components/HomeFloatingDeck.vue`

**Step 1: Write the failing test**

No automated tests; define manual check:
- When `/singers/random` returns data, cards render.
- If empty, fallback to `/recommend/hot`.

**Step 2: Run test to verify it fails**

Skip (manual only).

**Step 3: Write minimal implementation**

Add `onMounted` fetch:
- Primary: `GET /singers/random?limit=6`
- Fallback: `GET /recommend/hot?limit=6`

Normalize fields (name, avatar, genre, avgRating).

**Step 4: Run test to verify it passes**

Manual: verify cards render with either endpoint (simulate by toggling API).

**Step 5: Commit**

```bash
git add frontend/src/components/HomeFloatingDeck.vue
git commit -m "feat: load floating deck data with fallback"
```

---

### Task 3: Swipe/like interactions + explainability UI

**Files:**
- Modify: `frontend/src/components/HomeFloatingDeck.vue`

**Step 1: Write the failing test**

Manual criteria:
- Swipe right or like button triggers POST `/favorites/{id}` and advances card.
- Swipe left or skip button only advances card.
- Evidence tags and mini score bar render (with fallback labels).

**Step 2: Run test to verify it fails**

Skip (manual only).

**Step 3: Write minimal implementation**

Add:
- Pointer-based swipe handling (reuse logic from `PreferenceSetup.vue`).
- Buttons for like/skip.
- Evidence tags: use `singer.evidence` if present else fallback to `[相似用户, 同风格, 热门上升]`.
- Score mini-bar: derive from `singer.cfScore/contentScore/qualityScore` or fallback to fixed split.

**Step 4: Run test to verify it passes**

Manual: swipe left/right; confirm API is called on like and card advances.

**Step 5: Commit**

```bash
git add frontend/src/components/HomeFloatingDeck.vue
git commit -m "feat: add swipe interactions and explainability UI"
```

---

### Task 4: Add songs/lyrics placeholders + polish styling

**Files:**
- Modify: `frontend/src/components/HomeFloatingDeck.vue`
- Modify: `frontend/src/views/Home.vue`

**Step 1: Write the failing test**

Manual criteria:
- Each card shows “代表作/歌词” placeholder lines.
- Desktop layout floats to banner right; mobile stacks below banner.

**Step 2: Run test to verify it fails**

Skip (manual only).

**Step 3: Write minimal implementation**

Add placeholder text block to the card, and final SCSS:
- Glass surface, soft depth, glow.
- Highlight like/skip stamps.
- Responsive breakpoints for stacking.

**Step 4: Run test to verify it passes**

Manual: check desktop and mobile width; ensure no overflow or layout break.

**Step 5: Commit**

```bash
git add frontend/src/components/HomeFloatingDeck.vue frontend/src/views/Home.vue
git commit -m "feat: add placeholder content and polish floating deck layout"
```

---

## Manual Verification Checklist
- Home banner shows floating deck (desktop) and stacked card (mobile).
- Like calls favorites API; skip does not call API.
- Fallback data loads when primary source is empty.
- Evidence tags and mini score bar render in all cases.
- Placeholder “代表作/歌词” visible, ready for future API.
