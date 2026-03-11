# Admin Enrich Async Implementation Plan

> **For Claude:** REQUIRED SUB-SKILL: Use superpowers:executing-plans to implement this plan task-by-task.

**Goal:** Convert the admin "补全缺失图片/作品" flow from a long synchronous request into an async job with status polling so the UI no longer hits 504 timeouts.

**Architecture:** Keep the existing enrich logic and external-source merge behavior intact. Wrap execution in a single-process background task manager inside the Spring service, expose start/status endpoints, and update the Vue admin page to poll task progress and render incremental results.

**Tech Stack:** Spring Boot, MyBatis-Plus, Vue 3, Element Plus, Docker Compose

---

### Task 1: Add async task response model

**Files:**
- Create: `backend/src/main/java/com/singer/vo/SingerEnrichTaskVO.java`

**Step 1: Define the response shape**

Create a VO that includes:
- `taskId`
- `status`
- `message`
- `limit`
- `totalRows`
- `processedRows`
- `currentSingerName`
- `startTime`
- `endTime`
- `result`

**Step 2: Keep payload compatible with current UI needs**

Use `SingerBatchImportResultVO` as the embedded result so counts and details can be reused directly in the frontend.

### Task 2: Add backend async task orchestration

**Files:**
- Modify: `backend/src/main/java/com/singer/service/AdminSingerSyncService.java`
- Modify: `backend/src/main/java/com/singer/service/impl/AdminSingerSyncServiceImpl.java`

**Step 1: Extend the service contract**

Add:
- `startEnrichMissingWorks(Integer limit)`
- `getEnrichTask(String taskId)`

**Step 2: Introduce task state management**

Inside `AdminSingerSyncServiceImpl`, add:
- a single-thread executor
- task storage keyed by `taskId`
- active task tracking so only one enrich job runs at a time

**Step 3: Extract reusable enrich processing**

Refactor the current synchronous loop into reusable helpers:
- query targets
- process each singer
- append progress detail rows
- update summary counts

**Step 4: Run the task in the background**

When `startEnrichMissingWorks` is called:
- normalize the limit
- return the current running task if one already exists
- otherwise create a new task
- submit background execution immediately

**Step 5: Provide status snapshots safely**

Return immutable task snapshots for polling requests so partial progress can be read while the job is still writing.

### Task 3: Switch controller endpoints to async mode

**Files:**
- Modify: `backend/src/main/java/com/singer/controller/AdminController.java`

**Step 1: Keep admin authorization unchanged**

Both start and status endpoints must call `ensureAdmin(request)`.

**Step 2: Replace the current blocking response**

Change `POST /api/admin/singer-sync/enrich-missing-works` to start a task and return task metadata instead of waiting for the whole batch result.

**Step 3: Add a polling endpoint**

Add `GET /api/admin/singer-sync/enrich-missing-works/{taskId}` to fetch current progress and final result.

### Task 4: Update the admin sync center UI

**Files:**
- Modify: `frontend/src/api/admin.js`
- Modify: `frontend/src/components/admin/AdminSingerSyncCenter.vue`

**Step 1: Update API wrappers**

Replace the old blocking enrich API with:
- start task
- get task status

**Step 2: Add task polling in the component**

When the user clicks the enrich button:
- start the task
- store `taskId`
- poll every few seconds until `COMPLETED` or `FAILED`

**Step 3: Render progress**

Show:
- running state
- processed/total
- updated/skipped/failed counts
- current singer being processed
- final detail table after completion

**Step 4: Clean up timers**

Stop polling on completion, failure, and component unmount.

### Task 5: Verify the end-to-end flow

**Files:**
- Modify: none

**Step 1: Frontend build**

Run: `cd frontend && npm run build`

Expected: build passes

**Step 2: Container build**

Run: `docker compose -p singer build backend frontend`

Expected: both images build successfully

**Step 3: Runtime verification**

Run:
- `docker compose -p singer up -d --force-recreate backend frontend`
- trigger the enrich task from the admin UI or API
- poll the new status endpoint

Expected:
- start request returns quickly
- no 504 on the browser request
- status moves from running to completed/failed
- counts and details appear in the admin page
