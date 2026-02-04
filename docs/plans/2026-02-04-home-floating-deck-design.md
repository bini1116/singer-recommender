# Home Floating Recommendation Deck Design

Date: 2026-02-04

## Background
We want the homepage to surface the recommendation logic in a way that feels data-driven and interactive, without forcing users to leave the landing experience. The current swipe setup is on `/preferences`; this change introduces a smaller, floating deck on the homepage itself.

## Goals
- Make recommendation logic visible and explainable at first glance.
- Add a lightweight like/skip interaction to build preference signals.
- Keep the homepage layout clean; the deck should feel like a floating accent.
- Support future expansion of songs/lyrics without redesigning the card.

## Non-goals
- Full preference onboarding on the homepage.
- Building a new recommendation algorithm.
- Persisting negative feedback (skip does not write back).

## UX Summary
- A compact card stack floats on the right side of the homepage banner.
- Users can swipe left/right or tap buttons for like/skip.
- Each card shows a “why recommended” tag and a mini score bar (CF/内容/热度).
- A small placeholder area shows “代表作/歌词” until real data is available.

## Layout & Placement
- Desktop: deck is pinned to the right side of the banner area, slightly overlapping the banner surface to feel “floating.”
- Mobile: deck becomes a single centered card below the banner, full-width with safe margins.

## Card Content
- Avatar (fallback initials), name, genre, rating.
- Evidence tags (example: 相似用户, 同风格, 热门上升).
- Score mini-bar: CF / 内容 / 热度 (3 segments).
- Placeholder for “代表作/歌词” (two lines, muted style).

## Interactions
- Swipe right = like (POST `/favorites/{id}`) then next card.
- Swipe left = skip (no writeback) then next card.
- Buttons provide an equivalent path for mouse/keyboard users.
- Like/skip stamps appear while dragging; subtle “lift” animation on card entry.

## Data Flow
- Primary source: `GET /api/singers/random?limit=6`.
- Fallback: `GET /api/recommend/hot?limit=6` (existing hot list).
- On like: `POST /api/favorites/{id}`.

## States & Errors
- Loading: skeleton card.
- Empty: show “暂无推荐” with refresh button.
- Error: toast + fallback to hot list.

## Future Extension
- Replace placeholder lines with real songs/lyrics once the API is available.
- Add click-through to singer detail page.

## Testing Checklist
- Card renders on desktop and mobile layouts.
- Swipe thresholds and button paths both work.
- Like request succeeds/fails gracefully.
- Empty and error states render correctly.
